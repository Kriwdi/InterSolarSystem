package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.worldgen.CloudDeckFeature;

/**
 * The Solar System's giants, spawned by hand near the players like the life round Alpha Centauri ({@link AlienSpawns}):
 * sky whales over the cloud decks of Jupiter and Saturn, the sulphur colossus on Io, ice-light medusae in swarms under
 * Europa's ice, dune traps under Titan's dunes and the acid mist swarm in Venus's upper clouds. Nothing comes near a
 * singing {@link SonicDeterrentBlock}; on peaceful only the whales.
 */
public final class SolarGiants {
	public static final int PERIOD = 200;
	/** The upper atmosphere of Venus starts here (the cloud city's deck is at 200). */
	public static final int VENUS_HIGH = 150;
	/** Whales cruise this far over the ammonia deck at least. */
	public static final int WHALE_FLOOR = CloudDeckFeature.AMMONIA_Y + 10;

	private SolarGiants() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(SolarGiants::tick);
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % PERIOD != 113) {
			return;
		}
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (p.isSpectator() || p.isCreative()) {
				continue;
			}
			ServerLevel level = p.level();
			if (SonicDeterrentBlock.near(level, p.blockPosition())) {
				continue;
			}
			var dim = level.dimension();
			boolean peaceful = level.getDifficulty() == Difficulty.PEACEFUL;
			if (dim.equals(Worlds.JUPITER.dimension()) || dim.equals(Worlds.SATURN.dimension())) {
				whales(level, p);
			} else if (peaceful) {
				continue;
			} else if (dim.equals(Worlds.IO.dimension())) {
				colossus(level, p);
			} else if (dim.equals(Worlds.EUROPA.dimension())) {
				medusae(level, p);
			} else if (dim.equals(Worlds.TITAN.dimension())) {
				traps(level, p);
			} else if (dim.equals(Worlds.VENUS.dimension())) {
				swarm(level, p);
			}
		}
	}

	private static void whales(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		if (p.getY() < CloudDeckFeature.AMMONIA_Y - 20 || count(level, p, SkyWhale.class, 200) >= 2
				|| r.nextInt(AlienSpawns.GIANT_CHANCE / 2) != 0) {
			return;
		}
		BlockPos at = sky(level, p.blockPosition(), 50, 90, WHALE_FLOOR, r);
		if (at != null) {
			spawn(level, Creatures.SKY_WHALE, at);
		}
	}

	private static void colossus(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		if (!level.canSeeSky(p.blockPosition()) || count(level, p, SulfurColossus.class, 200) > 0
				|| r.nextInt(AlienSpawns.GIANT_CHANCE) != 0) {
			return;
		}
		BlockPos at = ground(level, p.blockPosition(), 40, 60, r);
		if (at != null) {
			spawn(level, Creatures.SULFUR_COLOSSUS, at);
		}
	}

	private static void medusae(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		if (!p.isInWater() || count(level, p, IceMedusa.class, 48) >= 8 || r.nextInt(4) != 0) {
			return;
		}
		BlockPos at = AlienSpawns.sea(level, p.blockPosition(), 16, 28, r);
		if (at == null) {
			return;
		}
		int n = 5 + r.nextInt(4);
		for (int i = 0; i < n; i++) {
			IceMedusa m = spawn(level, Creatures.ICE_MEDUSA, at.offset(r.nextInt(5) - 2, r.nextInt(3) - 1,
					r.nextInt(5) - 2));
			if (m != null) {
				m.setPhase(i * 5);
			}
		}
	}

	private static void traps(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		if (!p.onGround() || !level.canSeeSky(p.blockPosition()) || count(level, p, DuneTrap.class, 64) >= 3
				|| r.nextInt(6) != 0) {
			return;
		}
		for (int i = 0; i < 12; i++) {
			BlockPos col = around(p.blockPosition(), 16, 40, r);
			if (!level.isLoaded(col)) {
				continue;
			}
			BlockPos top = surface(level, col).below();
			if (DuneTrap.loose(level.getBlockState(top)) && DuneTrap.loose(level.getBlockState(top.below()))) {
				DuneTrap trap = Creatures.DUNE_TRAP.create(level, EntitySpawnReason.NATURAL);
				if (trap != null) {
					trap.snapTo(top.getX() + 0.5, top.getY() - 0.6, top.getZ() + 0.5, r.nextFloat() * 360, 0);
					level.addFreshEntity(trap);
				}
				return;
			}
		}
	}

	private static void swarm(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		if (p.getY() < VENUS_HIGH || count(level, p, AcidSwarm.class, 160) > 0
				|| r.nextInt(AlienSpawns.GIANT_CHANCE) != 0) {
			return;
		}
		BlockPos at = sky(level, p.blockPosition(), 40, 60, VENUS_HIGH, r);
		if (at != null) {
			spawn(level, Creatures.ACID_SWARM, at);
		}
	}

	/** Open air (a block of room every way) between {@code min} and {@code max} out, no lower than {@code floor}. */
	public static @Nullable BlockPos sky(ServerLevel level, BlockPos from, int min, int max, int floor, RandomSource r) {
		for (int i = 0; i < 16; i++) {
			BlockPos at = around(from, min, max, r).above(r.nextInt(25) - 8);
			if (at.getY() < floor) {
				at = at.atY(floor + r.nextInt(8));
			}
			if (level.isLoaded(at) && level.getBlockState(at).isAir() && level.getBlockState(at.above(2)).isAir()
					&& level.getBlockState(at.below(2)).isAir() && level.getBlockState(at.east(3)).isAir()
					&& level.getBlockState(at.west(3)).isAir()) {
				return at;
			}
		}
		return null;
	}

	/**
	 * The first open block over the ground of a column. The moons' terrain is laid down by features, and their chunks
	 * can carry an empty heightmap: then the column is scanned from the sky down.
	 */
	public static BlockPos surface(ServerLevel level, BlockPos col) {
		BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col);
		if (at.getY() > level.getMinY() + 1) {
			return at;
		}
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(col.getX(), Math.min(level.getMaxY(), 320), col.getZ());
		while (m.getY() > level.getMinY() && level.getBlockState(m).isAir()) {
			m.move(0, -1, 0);
		}
		return m.above().immutable();
	}

	/** The surface (dry, under the open sky) between {@code min} and {@code max} out. */
	public static @Nullable BlockPos ground(ServerLevel level, BlockPos from, int min, int max, RandomSource r) {
		for (int i = 0; i < 16; i++) {
			BlockPos col = around(from, min, max, r);
			if (!level.isLoaded(col)) {
				continue;
			}
			BlockPos at = surface(level, col);
			if (!level.getFluidState(at).is(FluidTags.LAVA) && !level.getFluidState(at.below()).is(FluidTags.LAVA)
					&& level.getBlockState(at.below()).isSolidRender()) {
				return at;
			}
		}
		return null;
	}

	private static BlockPos around(BlockPos from, int min, int max, RandomSource r) {
		double a = r.nextDouble() * Math.PI * 2;
		double d = min + r.nextDouble() * (max - min);
		return from.offset((int) (Math.cos(a) * d), 0, (int) (Math.sin(a) * d));
	}

	private static int count(ServerLevel level, ServerPlayer p, Class<? extends Mob> kind, double radius) {
		return level.getEntitiesOfClass(kind, new AABB(p.blockPosition()).inflate(radius)).size();
	}

	private static <T extends Mob> @Nullable T spawn(ServerLevel level, EntityType<T> type, BlockPos at) {
		T mob = type.create(level, EntitySpawnReason.NATURAL);
		if (mob != null) {
			mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
			level.addFreshEntity(mob);
		}
		return mob;
	}
}
