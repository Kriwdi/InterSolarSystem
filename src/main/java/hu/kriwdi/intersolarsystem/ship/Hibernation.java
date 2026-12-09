package hu.kriwdi.intersolarsystem.ship;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Hibernation pods (see the full rules further down this class once written). */
public final class Hibernation {
	public static final double SPEEDUP = 3.0;

	private Hibernation() {
	}

	public static boolean asleep(ServerPlayer player) {
		return false;
	}

	public static boolean allAsleep(MinecraftServer server) {
		return false;
	}
}
