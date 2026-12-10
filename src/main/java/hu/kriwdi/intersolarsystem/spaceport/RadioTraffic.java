package hu.kriwdi.intersolarsystem.spaceport;

import java.util.Locale;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.ship.Hibernation;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * What the mothership's receiver picks up on a long leg: mission control, the camps on Earth, miners in the belt, old
 * probes still talking, and, far out, transmissions that left home years ago. Each comes tagged with how long it was
 * on its way (the real light time from Earth to where the ship is). Sleepers miss them; the log keeps them.
 */
public final class RadioTraffic {
	/** How often the receiver is checked, and the chance something is there. */
	public static final int PERIOD = 6000;
	public static final double CHANCE = 0.6;
	/** Messages per region (radio.intersolarsystem.msg.REGION.N). */
	public static final int PER_REGION = 5;
	public static final double LIGHT_SECONDS_PER_AU = 499.0;

	private RadioTraffic() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(RadioTraffic::tick);
	}

	/** Light time as people say it: seconds, minutes, hours, days, years. */
	public static Component age(double seconds) {
		if (seconds < 90) {
			return Component.translatable("radio.intersolarsystem.age.s", Math.max(1, Math.round(seconds)));
		}
		if (seconds < 5400) {
			return Component.translatable("radio.intersolarsystem.age.min", Math.round(seconds / 60));
		}
		if (seconds < 172_800) {
			return Component.translatable("radio.intersolarsystem.age.h", Math.round(seconds / 3600));
		}
		if (seconds < 31_557_600L * 2) {
			return Component.translatable("radio.intersolarsystem.age.d", Math.round(seconds / 86_400));
		}
		return Component.translatable("radio.intersolarsystem.age.y",
				String.format(Locale.ROOT, "%.1f", seconds / 31_557_600.0));
	}

	private static void tick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		if (now % PERIOD != 3000) {
			return;
		}
		Mothership m = Mothership.get(server);
		if (m.target().isEmpty()) {
			return;
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null || space.getRandom().nextDouble() > CHANCE) {
			return;
		}
		double au = VoyageEvents.au(m.location(), m.target(), Math.max(0, m.progress(now)));
		VoyageEvents.Region region = VoyageEvents.Region.at(au);
		int n = space.getRandom().nextInt(PER_REGION);
		send(server, space, region, n, Math.max(1.0, au - 1.0) * LIGHT_SECONDS_PER_AU);
	}

	static void send(MinecraftServer server, ServerLevel space, VoyageEvents.Region region, int n, double seconds) {
		String key = "radio.intersolarsystem.msg." + region.name().toLowerCase(Locale.ROOT) + "." + n;
		Component head = Component.translatable("radio.intersolarsystem.head", age(seconds))
				.withStyle(ChatFormatting.DARK_AQUA);
		for (ServerPlayer p : space.players()) {
			if (!Hibernation.asleep(p)) {
				p.sendSystemMessage(head);
				p.sendSystemMessage(Component.translatable(key).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
			}
		}
		ShipLog.record(server, "radio", "@" + key);
	}
}
