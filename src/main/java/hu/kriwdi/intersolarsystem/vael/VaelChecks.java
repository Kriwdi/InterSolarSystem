package hu.kriwdi.intersolarsystem.vael;

import org.slf4j.Logger;

import net.fabricmc.fabric.api.entity.FakePlayer;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import hu.kriwdi.intersolarsystem.creature.Creatures;
import hu.kriwdi.intersolarsystem.creature.Vael;
import hu.kriwdi.intersolarsystem.salvage.PowerGrid;
import hu.kriwdi.intersolarsystem.space.SuitModules;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.vael.VaelStanding.Tier;

/**
 * Smoke test of the Vael standing and tongue (see core.SmokeTest), with a fake player: the tiers, hearing and
 * learning, lessons, prices, the trade cap, gifts, requests, a wreck and its socket, the Tessaral's reactor, a
 * penthouse and its lift, the singularity cell on the grid, the Vael weave, and the save.
 */
public final class VaelChecks {
	private VaelChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		ServerLevel umbra = server.getLevel(Worlds.UMBRA.dimension());
		if (umbra == null) {
			log.error("[SMOKETEST-FAIL] vael: no Umbra");
			return;
		}
		FakePlayer p = FakePlayer.get(umbra);
		VaelStanding.forget(p);
		try {
			run(server, umbra, p, bad);
		} catch (RuntimeException e) {
			bad.append(" threw ").append(e);
			log.error("vael check", e);
		}
		VaelStanding.forget(p);
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] vael:{}", bad);
		} else {
			log.info("[SMOKETEST] vael OK: {} words, {} phrases, tiers, hearing, lessons, prices, gifts, requests, "
					+ "wreck socket, reactor, penthouse lift, singularity cell, weave, save",
					VaelTongue.WORDS.size(), VaelTongue.PHRASES.size());
		}
	}

	private static void run(MinecraftServer server, ServerLevel umbra, FakePlayer p, StringBuilder bad) {
		// The glyphs: one to a letter.
		if (!VaelTongue.glyphs("sha").equals("⌇⊑⏃") || VaelTongue.GLYPHS.codePointCount(0, VaelTongue.GLYPHS.length())
				!= 26) {
			bad.append(" glyphs");
		}
		// Tiers.
		int[][] tiers = {{0, Tier.STRANGER.ordinal()}, {-5, Tier.STRANGER.ordinal()}, {-31, Tier.OUTCAST.ordinal()},
				{20, Tier.VISITOR.ordinal()}, {60, Tier.GUEST.ordinal()}, {140, Tier.FRIEND.ordinal()},
				{300, Tier.FRIEND.ordinal()}};
		for (int[] t : tiers) {
			VaelStanding.set(p, t[0]);
			if (VaelStanding.tier(p).ordinal() != t[1]) {
				bad.append(" tier@").append(t[0]).append('=').append(VaelStanding.tier(p));
			}
		}
		VaelStanding.stage(p, VaelStanding.KIN_STAGE);
		if (VaelStanding.tier(p) != Tier.KIN || !VaelTongue.understands(VaelStanding.of(p), "council")) {
			bad.append(" kin");
		}
		// Hearing: a Stranger learns the plainest words by ear, not the harder ones.
		VaelStanding.forget(p);
		if (VaelTongue.understands(VaelStanding.of(p), "greet.0")) {
			bad.append(" stranger understands");
		}
		for (int i = 0; i < VaelTongue.HEARINGS; i++) {
			VaelTongue.say(p, "greet.2", true);
		}
		VaelStanding.Entry e = VaelStanding.of(p);
		if (!e.learned().contains("sha") || !e.learned().contains("ren") || e.learned().contains("senn")
				|| e.heard("senn") != VaelTongue.HEARINGS) {
			bad.append(" hearing ").append(e.learned()).append(" senn ").append(e.heard("senn"));
		}
		if (!VaelTongue.understands(e, "greet.0")) {
			bad.append(" greet.0 after hearing");
		}
		// At Guest the grade-3 word is clear; and a word heard enough is learnt at the next hearing once allowed.
		VaelStanding.set(p, 60);
		if (!VaelTongue.understands(VaelStanding.of(p), "greet.2")) {
			bad.append(" guest greet.2");
		}
		// Lessons: within one grade above the tier.
		VaelStanding.set(p, 20);
		var taught = VaelTongue.teach(p, 3, umbra.getRandom());
		if (taught.size() != 3 || taught.stream().anyMatch(w -> w.grade() > 2)) {
			bad.append(" lesson ").append(taught);
		}
		// Prices fall as standing rises.
		float last = 9;
		for (int rep : new int[] {-50, -10, 0, 20, 60, 140}) {
			VaelStanding.set(p, rep);
			float f = VaelRelations.priceFactor(VaelStanding.of(p));
			if (f > last) {
				bad.append(" price@").append(rep);
			}
			last = f;
		}
		// Trading: a point each, six a day.
		VaelStanding.set(p, 0);
		for (int i = 0; i < 10; i++) {
			VaelRelations.traded(p);
		}
		if (VaelStanding.of(p).rep() != VaelStanding.TRADE_CAP) {
			bad.append(" trade cap ").append(VaelStanding.of(p).rep());
		}
		// Gifts: an artificer values flare shards double, their own fruit not at all.
		Vael artificer = Creatures.VAEL.create(umbra, EntitySpawnReason.COMMAND);
		if (artificer != null) {
			artificer.setRole(1);
			if (VaelPanels.worth(new ItemStack(VaelItems.FLARE_SHARD), artificer) != 2
					|| VaelPanels.worth(new ItemStack(VaelItems.LUMEN_FRUIT), artificer) != 0
					|| VaelPanels.worth(new ItemStack(Items.MUSIC_DISC_CAT), artificer) != 5) {
				bad.append(" gift worth");
			}
			artificer.setRole(Vael.WARDEN);
			if (!artificer.isWarden() || !artificer.roleName().equals("warden")) {
				bad.append(" warden role");
			}
			artificer.discard();
		}
		// Requests: three different ones a day, all real items.
		var today = VaelPanels.today(p);
		if (today.size() != 3 || today.stream().map(VaelPanels.Request::item).distinct().count() != 3
				|| today.stream().anyMatch(r -> r.item() == Items.AIR)) {
			bad.append(" requests");
		}
		// The wrecks: fixed by the seed, out past the rim, the Tessaral furthest.
		for (int i = 0; i <= VaelWrecks.TESSARAL; i++) {
			VaelWrecks.Site s = VaelWrecks.site(umbra, i);
			double r = Math.hypot(s.centre().getX(), s.centre().getZ());
			if (!s.equals(VaelWrecks.site(umbra, i)) || r < 660 || (i == VaelWrecks.TESSARAL) != (r > 800)) {
				bad.append(" site ").append(i).append('@').append((int) r);
			}
		}
		VaelWrecks.ensure(umbra, 0);
		BlockPos socket = VaelWrecks.site(umbra, 0).socket();
		if (!umbra.getBlockState(socket).is(VaelTech.CORE_SOCKET)) {
			bad.append(" socket missing");
		}
		VaelWrecks.draw(umbra, socket, p);
		VaelWrecks.draw(umbra, socket, p);
		if (VaelPanels.count(p, VaelTech.DATA_CORE) != 1 || (VaelStanding.of(p).found() & 1) == 0) {
			bad.append(" core drawn ").append(VaelPanels.count(p, VaelTech.DATA_CORE));
		}
		BlockPos reactor = VaelWrecks.site(umbra, VaelWrecks.TESSARAL).reactor();
		if (VaelWrecks.leak(umbra, reactor) < 2.5F || VaelWrecks.leak(umbra, BlockPos.ZERO.above(101)) != 0.0F
				|| VaelWrecks.leak(server.overworld(), reactor) != 0.0F) {
			bad.append(" reactor");
		}
		if (!VaelRelations.onStation(umbra, new BlockPos(0, 101, 50)) || VaelRelations.onStation(umbra,
				VaelWrecks.site(umbra, 0).centre())) {
			bad.append(" station bounds");
		}
		// A penthouse and its lift.
		if (VaelPenthouse.towers().size() != 10) {
			bad.append(" towers ").append(VaelPenthouse.towers().size());
		}
		VaelPenthouse.Tower t = VaelPenthouse.grant(umbra, p);
		if (!umbra.getBlockState(t.lobbyLift()).is(VaelTech.LIFT) || !umbra.getBlockState(t.roofLift()).is(
				VaelTech.LIFT) || VaelStanding.of(p).penthouseTower() != t.index()) {
			bad.append(" penthouse");
		}
		VaelPenthouse.ride(umbra, t.lobbyLift(), p);
		if (Math.abs(p.getY() - t.roof()) > 0.5) {
			bad.append(" lift ").append(p.getY()).append('/').append(t.roof());
		}
		if (VaelPenthouse.free(umbra).index() == t.index()) {
			bad.append(" tower reused");
		}
		// The singularity cell on the grid; the weave fits both modules.
		if (PowerGrid.role(VaelTech.SINGULARITY_CELL.defaultBlockState()) != PowerGrid.Role.SINGULARITY
				|| !SuitModules.VAEL.equals(SuitModules.moduleOf(VaelTech.VAEL_WEAVE))) {
			bad.append(" cell/weave");
		}
		// The save.
		var saved = VaelStanding.CODEC.encodeStart(NbtOps.INSTANCE, VaelStanding.get(server)).getOrThrow();
		VaelStanding back = VaelStanding.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
		VaelStanding.Entry again = back.all().get(p.getUUID());
		if (again == null || again.rep() != VaelStanding.of(p).rep() || again.found() != VaelStanding.of(p).found()
				|| !again.learned().equals(VaelStanding.of(p).learned()) || again.penthouseTower() != t.index()) {
			bad.append(" codec");
		}
	}
}
