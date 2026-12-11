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
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * Life round Alpha Centauri, spawned by hand near the players (these worlds have no natural spawning to speak of):
 * under Rime's ice, brine eels round a swimmer, Deep Choirs anywhere in the sea and an old resident under the Ice Well; in Hollow, cave gliders in the dark
 * caverns and the Burrower under anyone who walks there long enough. Nothing is born near a singing
 * {@link SonicDeterrentBlock}, nor on peaceful.
 */
public final class AlienSpawns {
	public static final int PERIOD = 200;
	/** One in so many checks (ten seconds each) brings a giant, if none is about: four to five minutes on average. */
	public static final int GIANT_CHANCE = 26;

	private AlienSpawns() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(AlienSpawns::tick);
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % PERIOD != 37) {
			return;
		}
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (p.isSpectator() || p.isCreative()) {
				continue;
			}
			ServerLevel level = p.level();
			if (level.getDifficulty() == Difficulty.PEACEFUL || SonicDeterrentBlock.near(level, p.blockPosition())) {
				continue;
			}
			if (level.dimension().equals(Worlds.RIME.dimension())) {
				rime(level, p);
			} else if (level.dimension().equals(Worlds.HOLLOW.dimension())) {
				hollow(level, p);
			}
		}
	}

	/** Where the old Choir lives: the water under the Ice Well (Rime's site at 0, 0). */
	public static final BlockPos ICE_WELL = new BlockPos(0, 0, 0);
	/** Players within this of the well (across the ice or under it) bring its resident out. */
	public static final int WELL_REACH = 160;

	private static void rime(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		boolean swimming = p.isInWater();
		if (swimming && count(level, p, BrineEel.class, 32) < 5 && r.nextInt(3) == 0) {
			int n = 2 + r.nextInt(2);
			BlockPos at = water(level, p.blockPosition(), 12, 20, r);
			for (int i = 0; at != null && i < n; i++) {
				spawn(level, Creatures.BRINE_EEL, at.offset(r.nextInt(3) - 1, r.nextInt(3) - 1, r.nextInt(3) - 1));
			}
		}
		// The resident under the Ice Well: always there once anyone comes near the well, whether or not they swim.
		double wx = p.getX() - ICE_WELL.getX();
		double wz = p.getZ() - ICE_WELL.getZ();
		if (wx * wx + wz * wz < WELL_REACH * WELL_REACH && resident(level) == null) {
			BlockPos at = sea(level, ICE_WELL, 16, 40, r);
			if (at != null) {
				DeepChoir choir = spawn(level, Creatures.DEEP_CHOIR, at);
				if (choir != null) {
					choir.makeResident(net.minecraft.world.phys.Vec3.atCenterOf(at));
				}
			}
		}
		// Wanderers: anywhere in the sea, for anyone in the water or below the ice (the sea runs under the whole moon).
		boolean under = swimming || !level.canSeeSky(p.blockPosition());
		if (under && count(level, p, DeepChoir.class, 128) == 0 && r.nextInt(GIANT_CHANCE) == 0) {
			BlockPos at = sea(level, p.blockPosition(), 40, 64, r);
			if (at != null) {
				spawn(level, Creatures.DEEP_CHOIR, at);
			}
		}
	}

	/** The Ice Well's resident, if it is loaded. */
	public static @Nullable DeepChoir resident(ServerLevel level) {
		for (DeepChoir c : level.getEntitiesOfClass(DeepChoir.class, new AABB(ICE_WELL).inflate(WELL_REACH + 64, 256, WELL_REACH + 64))) {
			if (c.isResident()) {
				return c;
			}
		}
		return null;
	}

	/**
	 * Open sea between {@code min} and {@code max} blocks out from {@code from} at any depth: each try picks a column
	 * and looks down it for three blocks of water in a row (the sea lies under twenty-odd blocks of ice).
	 */
	public static @Nullable BlockPos sea(ServerLevel level, BlockPos from, int min, int max, RandomSource r) {
		for (int i = 0; i < 24; i++) {
			BlockPos col = around(from, min, max, r);
			if (!level.isLoaded(col)) {
				continue;
			}
			java.util.List<BlockPos> found = new java.util.ArrayList<>();
			for (int y = level.getMinY() + 4; y < level.getMinY() + 120; y += 2) {
				BlockPos at = new BlockPos(col.getX(), y, col.getZ());
				if (level.getFluidState(at).is(FluidTags.WATER) && level.getFluidState(at.above()).is(FluidTags.WATER)
						&& level.getFluidState(at.above(2)).is(FluidTags.WATER)
						&& level.getFluidState(at.below()).is(FluidTags.WATER) && open(level, at) && open(level, at.above())) {
					found.add(at);
				}
			}
			if (!found.isEmpty()) {
				return found.get(r.nextInt(found.size()));
			}
		}
		return null;
	}

	/** Water all round a block (a swimmer this size is not wedged against the ice). */
	private static boolean open(ServerLevel level, BlockPos at) {
		for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			if (!level.getFluidState(at.relative(d)).is(FluidTags.WATER)) {
				return false;
			}
		}
		return true;
	}

	private static void hollow(ServerLevel level, ServerPlayer p) {
		RandomSource r = level.getRandom();
		boolean underground = !level.canSeeSky(p.blockPosition());
		if (underground && count(level, p, CaveGlider.class, 40) < 4 && r.nextInt(4) == 0) {
			BlockPos at = air(level, p.blockPosition(), 12, 24, r);
			if (at != null) {
				for (int i = 0; i < 1 + r.nextInt(2); i++) {
					spawn(level, Creatures.CAVE_GLIDER, at.above(i));
				}
			}
		}
		if (count(level, p, Burrower.class, 160) == 0 && r.nextInt(GIANT_CHANCE) == 0) {
			double a = r.nextDouble() * Math.PI * 2;
			BlockPos at = BlockPos.containing(p.getX() + Math.cos(a) * 44, Math.max(10, p.getY() - 12),
					p.getZ() + Math.sin(a) * 44);
			spawn(level, Creatures.BURROWER, at);
		}
	}

	private static int count(ServerLevel level, ServerPlayer p, Class<? extends Mob> kind, double radius) {
		return level.getEntitiesOfClass(kind, new AABB(p.blockPosition()).inflate(radius)).size();
	}

	/** Open water (two blocks of it, one above the other) between {@code min} and {@code max} blocks away. */
	private static @Nullable BlockPos water(ServerLevel level, BlockPos from, int min, int max, RandomSource r) {
		for (int i = 0; i < 16; i++) {
			BlockPos at = around(from, min, max, r).above(r.nextInt(13) - 6);
			if (level.isLoaded(at) && level.getFluidState(at).is(FluidTags.WATER)
					&& level.getFluidState(at.above()).is(FluidTags.WATER)) {
				return at;
			}
		}
		return null;
	}

	/** Dark air with room under a cavern roof, between {@code min} and {@code max} blocks away. */
	private static @Nullable BlockPos air(ServerLevel level, BlockPos from, int min, int max, RandomSource r) {
		for (int i = 0; i < 16; i++) {
			BlockPos at = around(from, min, max, r).above(2 + r.nextInt(8));
			if (level.isLoaded(at) && level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir()
					&& level.getBlockState(at.below()).isAir() && !level.canSeeSky(at)) {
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

	private static <T extends Mob> @Nullable T spawn(ServerLevel level, EntityType<T> type, BlockPos at) {
		T mob = type.create(level, EntitySpawnReason.NATURAL);
		if (mob != null) {
			mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
			level.addFreshEntity(mob);
		}
		return mob;
	}
}
