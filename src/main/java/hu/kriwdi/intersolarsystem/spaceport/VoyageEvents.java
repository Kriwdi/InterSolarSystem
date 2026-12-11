package hu.kriwdi.intersolarsystem.spaceport;

import java.util.List;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.comms.CommsDelay;
import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * What happens on the mothership's long legs. Once a minute the voyage may throw something at the crew; how likely and
 * what depends on where the ship is along the leg: the inner system is quiet and sunny (flares, storms), the asteroid
 * belt and the Kuiper belt are full of grit, deep space is empty except for what drifted there and the things that
 * crawl into a ship's ducts.
 *
 * <ul>
 * <li>micrometeors, solar flare, drift, systems: the old events (a fault half the time, the shielding module helps);</li>
 * <li>solar storm: a minute's warning, then half a minute of protons: everyone not in the shielded core (the hub, where
 * the spokes meet) takes a heavy dose;</li>
 * <li>distress call: a cabin adrift, its controller still calling. The passenger is long dead; the log and the cargo are
 * not. The helm can bring it alongside and board it;</li>
 * <li>vent crawlers: something got into the ducts (a fault the helm clears only with the vent drone).</li>
 * </ul>
 */
public final class VoyageEvents {
	public enum Region {
		INNER(0.08, Map.of("solar_flare", 4, "solar_storm", 3, "systems", 2, "drift", 1, "micrometeors", 1, "vents", 1)),
		BELT(0.30, Map.of("micrometeors", 5, "distress", 2, "systems", 2, "drift", 1, "vents", 2, "solar_storm", 1)),
		GIANTS(0.12, Map.of("micrometeors", 2, "systems", 2, "drift", 2, "vents", 2, "distress", 1, "solar_storm", 1)),
		KUIPER(0.25, Map.of("micrometeors", 3, "distress", 3, "vents", 2, "systems", 2, "drift", 1)),
		DEEP(0.28, Map.of("distress", 3, "vents", 3, "systems", 2, "drift", 2, "micrometeors", 1, "solar_storm", 1));

		/** Chance of an event each minute of the leg. */
		public final double chance;
		final Map<String, Integer> weights;

		Region(double chance, Map<String, Integer> weights) {
			this.chance = chance;
			this.weights = weights;
		}

		public static Region at(double au) {
			return au < 2.1 ? INNER : au < 3.6 ? BELT : au < 35 ? GIANTS : au < 90 ? KUIPER : DEEP;
		}
	}

	/** A storm: warning first, then the protons. */
	public static final int STORM_WARNING = 1200;
	public static final int STORM_LENGTH = 600;
	/** mSv a second outside the core (times 0.4 with the shielding module). */
	public static final float STORM_DOSE = 20.0F;
	/** The core: this close to the hub's centre (blocks). */
	public static final double SHELTER_RADIUS = 11.0;
	/** Where the derelict is brought alongside, from the mothership's origin. */
	public static final BlockPos CABIN_OFFSET = new BlockPos(420, 10, 0);
	public static final int DISTRESS_LOGS = 5;
	public static final int FIRST_DISTRESS_LOG = 54;

	private static long stormStart = -1;
	private static boolean cabinWaiting;
	private static boolean cabinBuilt;

	private VoyageEvents() {
	}

	public static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
			stormStart = -1;
			cabinWaiting = false;
			cabinBuilt = false;
		});
	}

	/** How far from the Sun the leg has the ship now (AU, log-interpolated between the two ends). */
	public static double au(String from, String to, double progress) {
		double a = Math.max(0.3, CommsDelay.sunDistance(from));
		double b = Math.max(0.3, CommsDelay.sunDistance(to));
		double p = Math.clamp(progress, 0.0, 1.0);
		return Math.exp(Math.log(a) + (Math.log(b) - Math.log(a)) * p);
	}

	public static String pick(Region region, double roll) {
		int total = region.weights.values().stream().mapToInt(Integer::intValue).sum();
		double t = roll * total;
		for (var e : region.weights.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
			t -= e.getValue();
			if (t < 0) {
				return e.getKey();
			}
		}
		return "drift";
	}

	/** While the ship holds for a fault the storm still blows. */
	static void stormOnly(MinecraftServer server, long now) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space != null) {
			storm(server, space, now);
		}
	}

	/** Every tick of a leg (the mothership has a target and no open fault). */
	static void tick(MinecraftServer server, Mothership m, long now) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return;
		}
		storm(server, space, now);
		if (now % 1200 != 600 || m.arrival() - now < 600) {
			return;
		}
		Region region = Region.at(au(m.location(), m.target(), m.progress(now)));
		if (space.getRandom().nextDouble() >= region.chance || space.players().isEmpty()) {
			return;
		}
		start(server, space, m, pick(region, space.getRandom().nextDouble()), now);
	}

	/** Starts an event (the smoke test calls it directly). */
	public static void start(MinecraftServer server, ServerLevel space, Mothership m, String event, long now) {
		switch (event) {
			case "solar_storm" -> {
				if (stormStart >= 0) {
					return;
				}
				stormStart = now;
				Mothership.broadcast(server, Component.translatable("voyage.intersolarsystem.storm_warning",
						STORM_WARNING / 20).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
				alarm(space);
				ShipLog.record(server, "storm");
			}
			case "distress" -> distress(server, space);
			case "vents" -> {
				Mothership.broadcast(server, Component.translatable("voyage.intersolarsystem.vents")
						.withStyle(ChatFormatting.GOLD));
				m.breakDown(server, "vents");
			}
			default -> classic(server, space, m, event);
		}
	}

	private static void classic(MinecraftServer server, ServerLevel space, Mothership m, String event) {
		Mothership.broadcast(server, Component.translatable("mothership.intersolarsystem.event." + event)
				.withStyle(ChatFormatting.GOLD));
		boolean shielded = SpaceCrane.has(server, SpaceCrane.Module.SHIELDING)
				&& (event.equals("micrometeors") || event.equals("solar_flare"));
		if (shielded) {
			Mothership.broadcast(server, Component.translatable("space_crane.intersolarsystem.shielded")
					.withStyle(ChatFormatting.AQUA));
		}
		if (!event.equals("drift") && !shielded && space.getRandom().nextFloat() < 0.5F) {
			List<String> faults = SpaceCrane.has(server, SpaceCrane.Module.WING) ? List.of("coolant", "air")
					: List.of("coolant", "power", "air");
			// With a crew of two or more, now and then the worst: a reactor coolant breach that takes two to seal.
			boolean crew = space.players().size() >= 2;
			m.breakDown(server, crew && space.getRandom().nextFloat() < 0.3F ? "reactor"
					: faults.get(space.getRandom().nextInt(faults.size())));
			alarm(space);
		}
	}

	private static void alarm(ServerLevel space) {
		space.players().forEach(p -> space.playSound(null, p.blockPosition(),
				hu.kriwdi.intersolarsystem.content.ModSounds.OXYGEN_ALARM, SoundSource.PLAYERS, 0.8F, 0.6F));
	}

	/** Whether a player aboard is in the shielded core. */
	public static boolean sheltered(ServerPlayer player) {
		Vec3 hub = Mothership.hangar();
		Vec3 at = player.position();
		return Math.hypot(at.x - hub.x, at.z - hub.z) <= SHELTER_RADIUS && Math.abs(at.y - hub.y) <= 6;
	}

	public static boolean stormWarning(long now) {
		return stormStart >= 0 && now - stormStart < STORM_WARNING;
	}

	/** Whether a boarded derelict is still clamped alongside (until the ship arrives). */
	public static boolean cabinAlongside() {
		return cabinBuilt;
	}

	/** Ticks until the storm breaks (during the warning) or blows over (during the storm); 0 when there is none. */
	public static long stormLeft(long now) {
		if (stormStart < 0) {
			return 0;
		}
		long breaks = stormStart + STORM_WARNING;
		return now < breaks ? breaks - now : Math.max(0, breaks + STORM_LENGTH - now);
	}

	public static boolean storming(long now) {
		return stormStart >= 0 && now - stormStart >= STORM_WARNING && now - stormStart < STORM_WARNING + STORM_LENGTH;
	}

	private static void storm(MinecraftServer server, ServerLevel space, long now) {
		if (stormStart < 0) {
			return;
		}
		long t = now - stormStart;
		if (t == STORM_WARNING / 2) {
			Mothership.broadcast(server, Component.translatable("voyage.intersolarsystem.storm_soon", STORM_WARNING / 40)
					.withStyle(ChatFormatting.GOLD));
		}
		if (t == STORM_WARNING) {
			Mothership.broadcast(server, Component.translatable("voyage.intersolarsystem.storm_now")
					.withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
			alarm(space);
		}
		if (storming(now) && now % 20 == 0) {
			float dose = STORM_DOSE * (SpaceCrane.has(server, SpaceCrane.Module.SHIELDING) ? 0.4F : 1.0F);
			for (ServerPlayer p : space.players()) {
				if (!sheltered(p)) {
					hu.kriwdi.intersolarsystem.body.Body.irradiate(p, dose);
					if (now % 100 == 0) {
						p.sendOverlayMessage(Component.translatable("voyage.intersolarsystem.storm_exposed")
								.withStyle(ChatFormatting.RED));
					}
				}
			}
		}
		if (t >= STORM_WARNING + STORM_LENGTH) {
			stormStart = -1;
			Mothership.broadcast(server, Component.translatable("voyage.intersolarsystem.storm_over")
					.withStyle(ChatFormatting.GREEN));
		}
	}

	// ---------------------------------------------------------------- the derelict

	private static void distress(MinecraftServer server, ServerLevel space) {
		cabinWaiting = true;
		Mothership.broadcast(server, Component.translatable("voyage.intersolarsystem.distress")
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		ShipLog.record(server, "distress");
	}

	/** Whether a derelict waits to be brought alongside (the helm offers it). */
	public static boolean cabinWaiting() {
		return cabinWaiting;
	}

	/** The helm brings the cabin alongside and the player crosses to it. */
	public static void board(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return;
		}
		BlockPos at = Mothership.ORIGIN.offset(CABIN_OFFSET);
		if (cabinWaiting) {
			cabinWaiting = false;
			cabinBuilt = true;
			buildCabin(space, at, FIRST_DISTRESS_LOG + space.getRandom().nextInt(DISTRESS_LOGS));
		}
		player.teleport(new net.minecraft.world.level.portal.TeleportTransition(space, Vec3.atBottomCenterOf(at.offset(0, 1, 2)),
				Vec3.ZERO, 180.0F, 0.0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
		player.sendSystemMessage(Component.translatable("voyage.intersolarsystem.boarded").withStyle(ChatFormatting.GRAY));
	}

	/**
	 * A one-room escape cabin: hull, a window, its blinking beacon, the controller's terminal with the log, a seat with
	 * the passenger, a locker, and the collar back to the mothership.
	 */
	public static void buildCabin(ServerLevel space, BlockPos c, int log) {
		BlockState hull = ModBlocks.STATION_HULL.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int x = -5; x <= 5; x++) {
			for (int y = -2; y <= 6; y++) {
				for (int z = -5; z <= 5; z++) {
					BlockPos p = c.offset(x, y, z);
					boolean wall = Math.abs(x) == 4 || Math.abs(z) == 4 || y == 0 || y == 5;
					boolean inside = Math.abs(x) <= 4 && Math.abs(z) <= 4 && y >= 0 && y <= 5;
					space.setBlock(p, inside && wall ? hull : air, 2);
				}
			}
		}
		space.setBlock(c.offset(0, 3, -4), ModBlocks.STATION_GLASS.defaultBlockState(), 2);
		space.setBlock(c.offset(1, 3, -4), ModBlocks.STATION_GLASS.defaultBlockState(), 2);
		space.setBlock(c.offset(0, 5, 0), ModBlocks.STATION_LIGHT.defaultBlockState(), 2);
		space.setBlock(c.offset(0, 6, 0), net.minecraft.world.level.block.Blocks.REDSTONE_LAMP.defaultBlockState()
				.setValue(BlockStateProperties.LIT, true), 2);
		BlockState terminal = ModBlocks.DATA_TERMINAL.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
				.setValue(hu.kriwdi.intersolarsystem.content.DataTerminalBlock.LOG, log);
		space.setBlock(c.offset(-1, 1, -3), terminal, 2);
		space.setBlock(c.offset(1, 1, -3), UrbanBlocks.CRYO_POD.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 2);
		// The pod kept its sleeper alive longer than anything else aboard; it has almost nothing left.
		hu.kriwdi.intersolarsystem.ship.Hibernation.Pods.get(space.getServer()).set(space.dimension(), c.offset(1, 1, -3),
				4 + space.getRandom().nextInt(8));
		var skeleton = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
				hu.kriwdi.intersolarsystem.core.ModIds.id("skeleton_sitting"));
		if (skeleton != Blocks.AIR) {
			BlockState s = skeleton.defaultBlockState();
			if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
				s = s.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
			}
			space.setBlock(c.offset(-2, 1, -2), s, 2);
		}
		BlockPos chest = c.offset(3, 1, 2);
		space.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 2);
		if (space.getBlockEntity(chest) instanceof ChestBlockEntity box) {
			box.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
					hu.kriwdi.intersolarsystem.core.ModIds.id("chests/distress_cabin")), space.getRandom().nextLong());
		}
		space.setBlock(c.offset(0, 1, 3), ModBlocks.RETURN_COLLAR.defaultBlockState(), 2);
		space.setBlock(c.offset(0, 2, 3), Blocks.AIR.defaultBlockState(), 2);
	}
}
