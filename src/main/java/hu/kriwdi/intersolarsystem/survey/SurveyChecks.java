package hu.kriwdi.intersolarsystem.survey;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import net.fabricmc.fabric.api.entity.FakePlayer;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.lore.LoreItems;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * Smoke test of the holomap, the scanner and the lost expeditions (see core.SmokeTest): charting and its save, the
 * scanner's targets and grouping, the expeditions' plans, building and downloading one whole expedition, the markers
 * and the player's marks.
 */
public final class SurveyChecks {
	private SurveyChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		ServerLevel earth = server.getLevel(Level.OVERWORLD);
		FakePlayer p = FakePlayer.get(earth);
		String summary = "";
		try {
			summary = run(server, earth, p, bad);
		} catch (RuntimeException e) {
			bad.append(" threw ").append(e);
			log.error("survey check", e);
		}
		Expeditions.State st = Expeditions.State.get(server);
		st.found.remove(p.getUUID());
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] survey:{}", bad);
		} else {
			log.info("[SMOKETEST] survey OK: {}", summary);
		}
	}

	private static String run(MinecraftServer server, ServerLevel earth, FakePlayer p, StringBuilder bad) {
		// Charting: the ground round spawn, a sample that is not blank, the save.
		BlockPos spawn = earth.getRespawnData().pos();
		earth.getChunk(spawn);
		int fresh = Charts.chartAround(earth, spawn, 1);
		Charts charts = Charts.of(earth);
		byte[] cell = charts.cell(net.minecraft.world.level.ChunkPos.pack(spawn.getX() >> 4, spawn.getZ() >> 4));
		boolean blank = true;
		for (int i = 0; cell != null && i < cell.length; i++) {
			blank &= cell[i] == 0;
		}
		if (cell == null || blank) {
			bad.append(" chart(").append(fresh).append(')');
		}
		var saved = Charts.CODEC.encodeStart(NbtOps.INSTANCE, charts).getOrThrow();
		Charts back = Charts.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
		if (back.size() != charts.size() || cell != null && back.cell(net.minecraft.world.level.ChunkPos.pack(
				spawn.getX() >> 4, spawn.getZ() >> 4))[5] != cell[5]) {
			bad.append(" chart-codec");
		}
		// The scanner: what it looks for, and a vein of titanium (both kinds) read as one deposit.
		if (!Scanner.target(ModBlocks.TITANIUM_ORE.defaultBlockState()) || Scanner.target(Blocks.STONE
				.defaultBlockState()) || !Scanner.target(Blocks.ANCIENT_DEBRIS.defaultBlockState())) {
			bad.append(" targets");
		}
		BlockPos at = new BlockPos(spawn.getX() + 40, earth.getMinY() + 20, spawn.getZ() + 40);
		earth.getChunk(at);
		for (int dx = -6; dx <= 6; dx++) {
			for (int dy = -6; dy <= 6; dy++) {
				for (int dz = -6; dz <= 6; dz++) {
					earth.setBlock(at.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2);
				}
			}
		}
		for (int i = 0; i < 6; i++) { // 0..5, a gap, then deepslate at 7 (still one vein)
			earth.setBlock(at.offset(i, 0, 0), ModBlocks.TITANIUM_ORE.defaultBlockState(), 2);
		}
		earth.setBlock(at.offset(7, 0, 0), ModBlocks.DEEPSLATE_TITANIUM_ORE.defaultBlockState(), 2);
		earth.setBlock(at.offset(0, 0, 5), ModBlocks.URANINITE_ORE.defaultBlockState(), 2);
		List<Scanner.Deposit> deposits = Scanner.scan(earth, at, 9);
		Scanner.Deposit ti = deposits.stream().filter(d -> d.key().endsWith(":titanium_ore")).findFirst()
				.orElse(null);
		if (ti == null || ti.count() != 7 || deposits.stream().noneMatch(d -> d.key().endsWith("uraninite_ore"))) {
			bad.append(" scan(").append(deposits.size()).append(ti == null ? "" : "," + ti.count()).append(')');
		}
		// The expeditions: plans inside their worlds' borders, the legs the right length.
		for (Expeditions.Expedition e : Expeditions.ALL) {
			ServerLevel level = server.getLevel(e.dimension());
			if (level == null) {
				bad.append(" no-world:").append(e.id());
				continue;
			}
			int border = (int) level.getWorldBorder().getSize();
			int[] prev = Expeditions.origin(e);
			for (int s = 0; s < Expeditions.SITES; s++) {
				int[] q = Expeditions.plan(level, e, s);
				double leg = Math.hypot(q[0] - prev[0], q[1] - prev[1]);
				if (Math.abs(q[0]) > border / 2 - 100 || Math.abs(q[1]) > border / 2 - 100 || leg < 150
						|| leg > 600) {
					bad.append(" plan:").append(e.id()).append(s).append('@').append(q[0]).append(',').append(q[1]);
				}
				prev = q;
			}
		}
		// One whole expedition: SELENE-4 on the Moon, built, its markers, then downloaded site by site.
		Expeditions.Expedition selene = Expeditions.ALL.get(0);
		ServerLevel moon = server.getLevel(ShipDimensions.MOON);
		Expeditions.State st = Expeditions.State.get(server);
		st.found.remove(p.getUUID());
		FakePlayer mp = FakePlayer.get(moon);
		List<SurveyPayloads.Marker> before = new ArrayList<>();
		Expeditions.markers(mp, moon, before);
		if (before.stream().noneMatch(m -> m.kind() == HoloMap.SIGNAL)) {
			bad.append(" no-signal");
		}
		StringBuilder sites = new StringBuilder();
		for (int s = 0; s < Expeditions.SITES; s++) {
			BlockPos b = Expeditions.ensure(moon, selene, s);
			sites.append(' ').append(b.toShortString().replace(" ", ""));
			if (!moon.getBlockState(b).is(Survey.TRANSPONDER)) {
				bad.append(" beacon").append(s).append('@').append(b.toShortString());
				continue;
			}
			Expeditions.download(moon, b, mp);
		}
		int bits = st.found(mp.getUUID());
		if (!Expeditions.complete(bits, selene)) {
			bad.append(" not-complete:").append(bits);
		}
		boolean tape = false;
		boolean patch = false;
		int tags = 0;
		for (ItemStack s : mp.getInventory()) {
			tape |= s.is(ModItems.DATA_TAPE) && LoreItems.id(s).equals("exp_selene4_2");
			patch |= s.is(Survey.MISSION_PATCH);
			tags += s.is(Survey.CREW_TAG) ? 1 : 0;
		}
		if (!tape || !patch || tags != 3) {
			bad.append(" rewards(").append(tape).append(',').append(patch).append(',').append(tags).append(')');
		}
		List<SurveyPayloads.Marker> after = new ArrayList<>();
		Expeditions.markers(mp, moon, after);
		if (after.stream().filter(m -> m.kind() == HoloMap.EXPEDITION).count() != 3) {
			bad.append(" found-markers");
		}
		// The shelter's radio set (where the tape plays) and its locker.
		BlockPos shelter = st.beacon(selene, 2);
		boolean radio = false;
		boolean chest = false;
		for (BlockPos q : BlockPos.betweenClosed(shelter.offset(-10, -2, -10), shelter.offset(10, 4, 10))) {
			radio |= moon.getBlockState(q).is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.RADIO_SET);
			chest |= moon.getBlockState(q).is(Blocks.CHEST);
		}
		if (!radio || !chest) {
			bad.append(" shelter(").append(radio).append(',').append(chest).append(')');
		}
		// Titan: the gondola stands above the methane seas.
		Expeditions.Expedition kraken = Expeditions.ALL.get(3);
		ServerLevel titan = server.getLevel(kraken.dimension());
		BlockPos gondola = Expeditions.ensure(titan, kraken, 0);
		if (gondola.getY() <= hu.kriwdi.intersolarsystem.space.Worlds.TITAN_SEA) {
			bad.append(" kraken-wet@").append(gondola.toShortString());
		}
		// Marks: a waypoint, a deposit, the moon's markers with them; the save.
		SurveyMarks.Entry marks = SurveyMarks.of(mp);
		String world = HoloMap.world(moon);
		marks.waypoints.removeIf(w -> w.world().equals(world));
		marks.waypoints.add(new SurveyMarks.Waypoint(world, 10, 20, marks.freeLetter(world)));
		SurveyMarks.deposit(mp, new SurveyMarks.Deposit(world, 1, 2, 3, "intersolarsystem:ilmenite_ore", 5,
				moon.getGameTime()));
		List<SurveyPayloads.Marker> all = HoloMap.markers(mp, moon, "moon");
		if (all.stream().noneMatch(m -> m.kind() == HoloMap.WAYPOINT) || all.stream().noneMatch(m -> m.kind()
				== HoloMap.DEPOSIT) || all.stream().noneMatch(m -> m.kind() == HoloMap.SITE)) {
			bad.append(" markers");
		}
		var savedMarks = SurveyMarks.CODEC.encodeStart(NbtOps.INSTANCE, SurveyMarks.get(server)).getOrThrow();
		SurveyMarks.CODEC.parse(NbtOps.INSTANCE, savedMarks).getOrThrow();
		var savedExp = Expeditions.State.CODEC.encodeStart(NbtOps.INSTANCE, st).getOrThrow();
		if (Expeditions.State.CODEC.parse(NbtOps.INSTANCE, savedExp).getOrThrow().found(mp.getUUID()) != bits) {
			bad.append(" exp-codec");
		}
		marks.waypoints.removeIf(w -> w.world().equals(world));
		marks.deposits.clear();
		st.found.remove(mp.getUUID());
		st.setDirty();
		return charts.size() + " chunks charted at spawn, scan " + deposits.size() + " deposits (titanium "
				+ (ti == null ? 0 : ti.count()) + "), " + Expeditions.ALL.size()
				+ " expeditions planned, SELENE-4 built at" + sites + " and completed, Kraken gondola at y " + gondola.getY()
				+ ", " + all.size() + " moon markers";
	}
}
