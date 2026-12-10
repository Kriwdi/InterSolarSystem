package hu.kriwdi.intersolarsystem.science;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.spaceport.Mothership;
import hu.kriwdi.intersolarsystem.travel.Discoveries;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;

/**
 * An observing run at a telescope (the mothership's observation deck, or Helios' coronagraph). What there is to find
 * depends on where the telescope is: from Helios, the Sun's spots (a sunspot survey for the log the crew kept to the
 * end); from Neptune's orbit, while it is still unnamed, the dark moon nobody catalogued; from Proxima, until they are
 * found, the planets of Alpha Centauri; anywhere else, a small body among the stars for the catalogue. A find is
 * worth something once per place and day; the discoveries once ever.
 */
public final class Observatory {
	/** Ticks between rewarded runs of one player at one place. */
	public static final long COOLDOWN = 24_000L;
	private static final Map<UUID, Map<String, Long>> LAST = new HashMap<>();

	private Observatory() {
	}

	/** What a run here would look for. */
	public static ScopeRules.Kind kindHere(ServerPlayer player) {
		var world = Worlds.byDimension(player.level().dimension());
		if (world.isPresent() && world.get().body().equals("sun")) {
			return ScopeRules.Kind.SUNSPOTS;
		}
		String station = Mothership.get(player.level().getServer()).station();
		if ((station.equals("neptune_orbit")) && SolarSystem.hidden("nameless")
				&& !SolarSystem.discovered().contains("nameless")) {
			return ScopeRules.Kind.MOON;
		}
		if ((station.startsWith("proxima") || station.equals("umbra_orbit")) && !SolarSystem.discovered().contains("rime")) {
			return ScopeRules.Kind.ALPHA;
		}
		return ScopeRules.Kind.SURVEY;
	}

	private static String place(ServerPlayer player) {
		var world = Worlds.byDimension(player.level().dimension());
		return world.map(w -> w.body()).orElseGet(() -> Mothership.get(player.level().getServer()).station());
	}

	public static void observe(ServerLevel level, ServerPlayer player) {
		if (Minigames.playing(player)) {
			return;
		}
		ScopeRules.Kind kind = kindHere(player);
		long seed = player.getRandom().nextLong();
		level.playSound(null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
		String place = place(player);
		Minigames.open(player, "telescope", seed, List.of(kind.ordinal()),
				(p, s, args, values) -> finish(p, s, kind, place, values));
	}

	static void finish(ServerPlayer player, long seed, ScopeRules.Kind kind, String place, List<Integer> values) {
		int picked = values.isEmpty() ? -1 : values.get(0);
		MinecraftServer server = player.level().getServer();
		if (!ScopeRules.found(seed, picked)) {
			player.sendSystemMessage(Component.translatable("scope.intersolarsystem.miss").withStyle(ChatFormatting.RED));
			return;
		}
		switch (kind) {
			case MOON -> {
				Discoveries.discover(server, "nameless");
				ShipLog.record(server, "scope_moon");
				LabBench.xp(player, 60);
				return;
			}
			case ALPHA -> {
				Discoveries.discover(server, "rime");
				Discoveries.discover(server, "hollow");
				ShipLog.record(server, "scope_alpha");
				LabBench.xp(player, 60);
				return;
			}
			default -> {
			}
		}
		long now = server.overworld().getGameTime();
		Map<String, Long> mine = LAST.computeIfAbsent(player.getUUID(), u -> new HashMap<>());
		Long last = mine.get(place);
		if (last != null && now - last < COOLDOWN) {
			player.sendSystemMessage(Component.translatable("scope.intersolarsystem.again").withStyle(ChatFormatting.GRAY));
			return;
		}
		mine.put(place, now);
		if (kind == ScopeRules.Kind.SUNSPOTS) {
			int group = 42 + (int) Math.floorMod(seed, 300L);
			ShipLog.record(server, "scope_sunspot", String.valueOf(group));
			player.sendSystemMessage(Component.translatable("scope.intersolarsystem.sunspot", group)
					.withStyle(ChatFormatting.GOLD));
			LabBench.xp(player, 30);
		} else {
			String name = designation(seed, now);
			ShipLog.record(server, "scope_find", name, "@mothership.intersolarsystem.place." + place);
			player.sendSystemMessage(Component.translatable("scope.intersolarsystem.found", name)
					.withStyle(ChatFormatting.AQUA));
			LabBench.xp(player, 20);
		}
	}

	/** A minor-planet style designation: year, half-month letter, order letter, number. */
	static String designation(long seed, long now) {
		String letters = "ABCDEFGHJKLMNOPQRSTUVWXY";
		int year = 2240 + (int) (now / 24_000L / 365L);
		return year + " " + letters.charAt((int) Math.floorMod(seed, 24L)) + letters.charAt((int) Math.floorMod(seed >> 8, 24L))
				+ (1 + Math.floorMod(seed >> 16, 99L));
	}
}
