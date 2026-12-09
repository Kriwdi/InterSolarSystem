package hu.kriwdi.intersolarsystem.camp;

import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import hu.kriwdi.intersolarsystem.gear.Codex;

/** Smoke test of the survivor camps and the radio on a running server (see core.SmokeTest). */
public final class CampChecks {
	private CampChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		for (String item : new String[] {"field_radio", "camp_board"}) {
			if (Codex.madeFrom(server, "intersolarsystem:" + item).isEmpty()) {
				bad.append(" no recipe for ").append(item);
			}
		}
		for (Camps.Offer o : Camps.OFFERS) {
			if (o.costItem() == net.minecraft.world.item.Items.AIR || o.resultItem() == net.minecraft.world.item.Items.AIR) {
				bad.append(" bad offer ").append(o);
			}
		}
		for (var list : java.util.List.of(Camps.DELIVERIES, Camps.CULLS, Camps.REWARDS)) {
			for (String[] e : list) {
				var id = net.minecraft.resources.Identifier.parse(e[0]);
				if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)
						&& !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
					bad.append(" unknown ").append(e[0]);
				}
			}
		}
		// Reputation tiers.
		if (Camp.tier(-50) != -1 || Camp.tier(0) != 0 || Camp.tier(Camp.KNOWN) != 1 || Camp.tier(Camp.TRUSTED) != 2
				|| Camp.tier(Camp.FAMILY) != 3) {
			bad.append(" tiers");
		}
		for (int cx = -40; cx < 40; cx += 7) {
			int n = Camps.nameForChunk(cx, cx * 3 - 5);
			if (n < 0 || n >= Camp.NAMES) {
				bad.append(" name ").append(n);
			}
		}
		// A board's camp: set up once, with jobs and stock, and it survives a save.
		ServerLevel earth = server.overworld();
		BlockPos board = new BlockPos(7000, 120, 7000);
		earth.setBlock(board, CampBoard.BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		Camp camp = Camps.camp(earth, board);
		if (camp != Camps.camp(earth, board) || camp.quests.size() != 3 || camp.stock.size() != Camps.OFFERS.size()
				|| camp.nextRaid <= earth.getGameTime()) {
			bad.append(" camp setup ").append(camp.quests.size()).append('/').append(camp.stock.size());
		}
		if (Camps.near(server, board.east(10), 40).orElse(null) != camp) {
			bad.append(" near");
		}
		var saved = Camp.CODEC.encodeStart(NbtOps.INSTANCE, camp).getOrThrow();
		Camp back = Camp.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
		if (!back.board.equals(board) || back.quests.size() != 3 || back.name != camp.name) {
			bad.append(" codec");
		}
		// The missing scout's trail and a numbers cache.
		BlockPos pack = Camps.scoutSite(earth, new BlockPos(7100, 0, 7000));
		boolean tags = earth.getBlockEntity(pack) instanceof BarrelBlockEntity b
				&& b.getItem(4).is(CampItems.SCOUT_TAGS);
		BlockPos chest = Radio.dig(earth, new BlockPos(7000, 0, 7100));
		boolean chestOk = earth.getBlockEntity(chest) instanceof ChestBlockEntity c && c.getLootTable() != null;
		boolean cache = chestOk
				&& earth.getBlockState(chest.above(5)).is(Blocks.LIGHTNING_ROD.weathering().weathered());
		if (!tags || !cache) {
			bad.append(" scout ").append(tags).append(" cache ").append(chestOk).append('/').append(cache);
		}
		// The dial.
		if (Radio.scan(Radio.MIN) != Radio.EMERGENCY || Radio.scan(Radio.VAEL) != Radio.EMERGENCY
				|| Radio.nearestStation(970) != Radio.CAMP || !Radio.spell(-1205).equals("− 1 2 0 5")) {
			bad.append(" dial");
		}
		Camps.get(server).clearForTest();
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] camps:{}", bad);
		} else {
			log.info("[SMOKETEST] camps OK: {} offers, tiers, board setup and save, scout trail, numbers cache, dial",
					Camps.OFFERS.size());
		}
	}
}
