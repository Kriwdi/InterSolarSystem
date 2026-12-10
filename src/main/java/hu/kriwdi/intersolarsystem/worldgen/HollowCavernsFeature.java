package hu.kriwdi.intersolarsystem.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Hollow, the cave world round Alpha Centauri B: the crust under its plains is honeycombed by caverns (two octaves of
 * 3D value noise, carved where they are dense), floored with cave moss and glowcaps, glowcaps and singing crystal
 * hanging from the roofs. Through them run the burrows of the giant worms: round tunnels five blocks across along
 * ridges of a slow 2D noise, each at its own depth, floored with silt; where the ground sags (sinkholes) the caverns
 * open to the sky. Everything is a pure function of the world seed and the position, so chunk borders line up.
 */
public record HollowCavernsFeature(BlockState moss, BlockState glow, BlockState crystal, BlockState silt, int floorY,
		int roof) implements Feature {
	public static final MapCodec<HollowCavernsFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BlockState.CODEC.fieldOf("moss").forGetter(HollowCavernsFeature::moss),
			BlockState.CODEC.fieldOf("glow").forGetter(HollowCavernsFeature::glow),
			BlockState.CODEC.fieldOf("crystal").forGetter(HollowCavernsFeature::crystal),
			BlockState.CODEC.fieldOf("silt").forGetter(HollowCavernsFeature::silt),
			Codec.INT.fieldOf("floor_y").forGetter(HollowCavernsFeature::floorY),
			Codec.intRange(2, 60).fieldOf("roof").forGetter(HollowCavernsFeature::roof)
	).apply(instance, HollowCavernsFeature::new));
	/** Burrow depths (y of the tube's axis) and how wide one is. */
	private static final int[] BURROWS = {30, 52, 74};
	private static final double BURROW_RADIUS = 2.6;

	@Override
	public MapCodec<? extends Feature> codec() {
		return CODEC;
	}

	/** Whether a block is cavern (air) here: the caverns' noise, or a worm's burrow. */
	public static boolean hollow(long seed, int x, int y, int z) {
		return cavern(seed, x, y, z) || burrow(seed, x, y, z) >= 0;
	}

	static boolean cavern(long seed, int x, int y, int z) {
		double big = value3(seed, x / 34.0, y / 18.0, z / 34.0);
		double small = value3(seed ^ 0x51F1L, x / 11.0, y / 7.0, z / 11.0);
		double d = 0.72 * big + 0.28 * small;
		// Fewer and smaller caverns near the bottom and right under the crust.
		double band = Math.min(1.0, Math.min(y - 6, 96 - y) / 18.0);
		return d > 0.62 + 0.25 * (1.0 - Math.max(0.0, band));
	}

	/** The burrow a block lies in (index into the depths), or -1. */
	static int burrow(long seed, int x, int y, int z) {
		for (int i = 0; i < BURROWS.length; i++) {
			int axis = BURROWS[i] + (int) Math.round(6 * (CloudDeckFeature.noise(seed ^ (31L * i), x, z, 90.0) - 0.5));
			if (Math.abs(y - axis) > BURROW_RADIUS + 0.5) {
				continue;
			}
			double ridge = Math.abs(CloudDeckFeature.noise(seed ^ (0xB0B0L + i), x, z, 120.0) - 0.5);
			// Distance from the ridge line in blocks, roughly: the noise changes ~1/120 per block.
			double across = ridge * 120.0 / 1.6;
			double dy = y - axis;
			if (across * across + dy * dy <= BURROW_RADIUS * BURROW_RADIUS) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int baseX = origin.getX() & ~15;
		int baseZ = origin.getZ() & ~15;
		long seed = level.getSeed() ^ 0x401L;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState air = Blocks.CAVE_AIR.defaultBlockState();
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = baseX + dx;
				int z = baseZ + dz;
				int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
				boolean sinkhole = CloudDeckFeature.noise(seed ^ 0x5151L, x, z, 70.0) > 0.8;
				int top = sinkhole ? surface + 1 : surface - roof;
				boolean[] open = new boolean[top + 2];
				for (int y = floorY; y < top; y++) {
					open[y] = hollow(seed, x, y, z) || (sinkhole && y >= surface - roof - 6);
				}
				for (int y = floorY; y < top; y++) {
					if (!open[y]) {
						continue;
					}
					pos.set(x, y, z);
					level.setBlock(pos, air, 2);
				}
				// Dress the floors and roofs of this column.
				for (int y = floorY + 1; y < top; y++) {
					if (open[y] && !open[y - 1]) {
						pos.set(x, y - 1, z);
						boolean worm = burrow(seed, x, y, z) >= 0;
						level.setBlock(pos, worm ? silt : moss, 2);
						if (!worm && y + 1 < top && open[y + 1] && random.nextInt(9) == 0) {
							pos.set(x, y, z);
							level.setBlock(pos, glow, 2);
						}
					}
					if (open[y] && y + 1 < top && !open[y + 1]) {
						int roll = random.nextInt(40);
						if (roll < 2) {
							for (int k = 0; k < 1 + random.nextInt(3) && open[y - k]; k++) {
								pos.set(x, y - k, z);
								level.setBlock(pos, crystal, 2);
							}
						} else if (roll < 5) {
							pos.set(x, y + 1, z);
							level.setBlock(pos, glow, 2);
						}
					}
				}
			}
		}
		return true;
	}

	/** Smooth 3D value noise, 0..1. */
	static double value3(long seed, double x, double y, double z) {
		long ix = (long) Math.floor(x);
		long iy = (long) Math.floor(y);
		long iz = (long) Math.floor(z);
		double fx = smooth(x - ix);
		double fy = smooth(y - iy);
		double fz = smooth(z - iz);
		double c000 = hash(seed, ix, iy, iz), c100 = hash(seed, ix + 1, iy, iz);
		double c010 = hash(seed, ix, iy + 1, iz), c110 = hash(seed, ix + 1, iy + 1, iz);
		double c001 = hash(seed, ix, iy, iz + 1), c101 = hash(seed, ix + 1, iy, iz + 1);
		double c011 = hash(seed, ix, iy + 1, iz + 1), c111 = hash(seed, ix + 1, iy + 1, iz + 1);
		double a = lerp(lerp(c000, c100, fx), lerp(c010, c110, fx), fy);
		double b = lerp(lerp(c001, c101, fx), lerp(c011, c111, fx), fy);
		return lerp(a, b, fz);
	}

	private static double smooth(double t) {
		return t * t * (3 - 2 * t);
	}

	private static double lerp(double a, double b, double t) {
		return a + (b - a) * t;
	}

	private static double hash(long seed, long x, long y, long z) {
		long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (h >>> 11) * 0x1.0p-53;
	}
}
