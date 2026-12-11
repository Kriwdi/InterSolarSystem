package hu.kriwdi.intersolarsystem.progress;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Grants the advancements that no vanilla trigger can see (tools/progress/make_advancements.py writes them with
 * {@code minecraft:impossible} criteria): a world objective done, a log read, a suite claimed, a Vael trade...
 */
public final class ModAdvancements {
	private ModAdvancements() {
	}

	/** Every criterion of {@code intersolarsystem:<path>}. */
	public static void award(ServerPlayer player, String path) {
		AdvancementHolder holder = holder(player, path);
		if (holder == null) {
			return;
		}
		AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
		if (progress.isDone()) {
			return;
		}
		java.util.List<String> remaining = new java.util.ArrayList<>();
		progress.getRemainingCriteria().forEach(remaining::add);
		for (String criterion : remaining) {
			player.getAdvancements().award(holder, criterion);
		}
	}

	/** One criterion of {@code intersolarsystem:<path>}. */
	public static void award(ServerPlayer player, String path, String criterion) {
		AdvancementHolder holder = holder(player, path);
		if (holder != null) {
			player.getAdvancements().award(holder, criterion);
		}
	}

	/** The reactor breach sealed by two: everyone aboard the mothership shares it. */
	public static void coopRepair(net.minecraft.server.MinecraftServer server) {
		var space = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
		if (space != null) {
			for (ServerPlayer p : space.players()) {
				award(p, "shiplife/fix_fault");
				award(p, "shiplife/coop");
			}
		}
	}

	public static boolean done(ServerPlayer player, String path) {
		AdvancementHolder holder = holder(player, path);
		return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
	}

	private static AdvancementHolder holder(ServerPlayer player, String path) {
		return player.level().getServer().getAdvancements().get(ModIds.id(path));
	}

	/** A data terminal was read. */
	public static void readLog(ServerPlayer player, int log) {
		switch (log) {
			case 45 -> award(player, "redwell/seeder");
			case 47 -> award(player, "redwell/bell_tower");
			case 50 -> award(player, "vael/observatory");
			default -> {
			}
		}
	}

	/** A suite on the Halo is the player's now. */
	public static void claimedSuite(ServerPlayer player) {
		award(player, "vael/root");
		award(player, "story/two_worlds", "halo");
	}
}
