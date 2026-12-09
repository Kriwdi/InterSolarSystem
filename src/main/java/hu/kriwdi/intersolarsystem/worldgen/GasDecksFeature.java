package hu.kriwdi.intersolarsystem.worldgen;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * The cloud decks of Saturn, Uranus and Neptune, at Jupiter's heights ({@link CloudDeckFeature}) but each in its own
 * colours: a high haze deck, a middle deck and the deep water clouds, whose underside grows crystals ({@code
 * underside}: metallic hydrogen on Saturn, the diamonds that rain down inside the ice giants).
 *
 * <ul>
 * <li>{@code storm}: an oval storm (Neptune's Great Dark Spot) where the middle deck turns {@code storm_block} and
 * towers up, with a clear eye in the middle.</li>
 * <li>{@code hexagon}: Saturn's north polar hexagon, a six-sided jet stream: a towering wall of {@code storm_block}
 * along a hexagon of radius {@code storm_rx} round the storm centre, calm decks inside it and the polar vortex, a
 * hole through every deck, at its heart.</li>
 * </ul>
 * Band width ({@code bands}, blocks) sets how wide the light zones and dark belts are.
 *
 * <p>{@code weather} makes the decks less flat and less uniform ({@link Weather}): the middle deck takes its block
 * from a palette band by band (zones and belts, their edges wavy), deck tops billow, small vortices dot the bands,
 * thunderheads tower up from the water clouds through every deck with lightning glowing inside and an anvil on top,
 * and thin wisps of haze drift high above.
 *
 * <p>{@code volume} fills the sky between the decks ({@link #billows}): heaps of cumulus rising off each deck, fall
 * streaks hanging under them, in the colours of the height they float at, so the air is full rather than three flat
 * sheets. {@code deep}: the murky haze below the water clouds, thicker the deeper you go, with the underside
 * crystals grown in its lumps.
 */
public record GasDecksFeature(BlockState high, BlockState middle, BlockState low, BlockState stormBlock,
		BlockState underside, int undersideRarity, int stormX, int stormZ, int stormRx, int stormRz, boolean hexagon,
		double bands, Optional<Weather> weather) implements Feature {
	/**
	 * {@code belts}: the middle deck's palette, one block per band in turn; {@code high_alt}: patches in the high deck;
	 * {@code vortex}/{@code vortex_rim}: small oval storms (one in {@code vortex_chance} of 256-block cells);
	 * {@code tower}/{@code lightning}: thunderheads (one in {@code tower_chance} of 160-block cells); {@code haze}:
	 * wisps above the high deck. Nothing of it within {@code calm} blocks of the origin (the aerostat).
	 */
	public record Weather(List<BlockState> belts, Optional<BlockState> highAlt, Optional<BlockState> vortex,
			Optional<BlockState> vortexRim, double vortexChance, Optional<BlockState> tower,
			Optional<BlockState> lightning, double towerChance, Optional<BlockState> haze, int calm, boolean volume,
			Optional<BlockState> deep) {
		public static final Codec<Weather> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				BlockState.CODEC.listOf().fieldOf("belts").forGetter(Weather::belts),
				BlockState.CODEC.optionalFieldOf("high_alt").forGetter(Weather::highAlt),
				BlockState.CODEC.optionalFieldOf("vortex").forGetter(Weather::vortex),
				BlockState.CODEC.optionalFieldOf("vortex_rim").forGetter(Weather::vortexRim),
				Codec.doubleRange(0.0, 1.0).optionalFieldOf("vortex_chance", 0.0).forGetter(Weather::vortexChance),
				BlockState.CODEC.optionalFieldOf("tower").forGetter(Weather::tower),
				BlockState.CODEC.optionalFieldOf("lightning").forGetter(Weather::lightning),
				Codec.doubleRange(0.0, 1.0).optionalFieldOf("tower_chance", 0.0).forGetter(Weather::towerChance),
				BlockState.CODEC.optionalFieldOf("haze").forGetter(Weather::haze),
				Codec.intRange(0, 10_000).optionalFieldOf("calm", 320).forGetter(Weather::calm),
				Codec.BOOL.optionalFieldOf("volume", false).forGetter(Weather::volume),
				BlockState.CODEC.optionalFieldOf("deep").forGetter(Weather::deep)
		).apply(instance, Weather::new));
	}

	public static final MapCodec<GasDecksFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BlockState.CODEC.fieldOf("high").forGetter(GasDecksFeature::high),
			BlockState.CODEC.fieldOf("middle").forGetter(GasDecksFeature::middle),
			BlockState.CODEC.fieldOf("low").forGetter(GasDecksFeature::low),
			BlockState.CODEC.fieldOf("storm_block").forGetter(GasDecksFeature::stormBlock),
			BlockState.CODEC.fieldOf("underside").forGetter(GasDecksFeature::underside),
			Codec.intRange(1, 100_000).fieldOf("underside_rarity").forGetter(GasDecksFeature::undersideRarity),
			Codec.INT.fieldOf("storm_x").forGetter(GasDecksFeature::stormX),
			Codec.INT.fieldOf("storm_z").forGetter(GasDecksFeature::stormZ),
			Codec.intRange(1, 20_000).fieldOf("storm_rx").forGetter(GasDecksFeature::stormRx),
			Codec.intRange(1, 20_000).fieldOf("storm_rz").forGetter(GasDecksFeature::stormRz),
			Codec.BOOL.optionalFieldOf("hexagon", false).forGetter(GasDecksFeature::hexagon),
			Codec.doubleRange(10.0, 1000.0).optionalFieldOf("bands", 90.0).forGetter(GasDecksFeature::bands),
			Weather.CODEC.optionalFieldOf("weather").forGetter(GasDecksFeature::weather)
	).apply(instance, GasDecksFeature::new));

	/** Half the thickness of the hexagon's wall, and the polar vortex's radius. */
	static final int HEX_WALL = 18;
	static final int VORTEX = 70;

	@Override
	public MapCodec<? extends Feature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int baseX = origin.getX() & ~15;
		int baseZ = origin.getZ() & ~15;
		long seed = level.getSeed() ^ high.hashCode();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = baseX + dx;
				int z = baseZ + dz;
				double band = 0.5 + 0.5 * Math.sin(z / bands);
				int sx = x - stormX;
				int sz = z - stormZ;
				if (hexagon) {
					double h = hexDistance(sx, sz);
					if (Math.hypot(sx, sz) < VORTEX) {
						// The polar vortex: a clear hole straight down through every deck.
						continue;
					}
					if (Math.abs(h - stormRx) < HEX_WALL) {
						double wall = 1.0 - Math.abs(h - stormRx) / HEX_WALL;
						column(level, pos, x, z, CloudDeckFeature.SULFIDE_Y + (int) (34 * wall), 6 + (int) (16 * wall),
								stormBlock);
						deck(level, pos, x, z, CloudDeckFeature.WATER_Y, CloudDeckFeature.noise(seed ^ 0xA7L, x, z, 45.0),
								0.32, 8, low, null, random);
						continue;
					}
				} else {
					double spot = Math.pow(sx / (double) stormRx, 2) + Math.pow(sz / (double) stormRz, 2);
					if (spot < 1.0) {
						// The storm: the middle deck towers up in a dark oval, a clear eye at its heart.
						if (spot > 0.06) {
							column(level, pos, x, z, CloudDeckFeature.SULFIDE_Y + (int) (30 * (1 - spot)),
									4 + (int) (10 * (1 - spot)), stormBlock);
						}
						deck(level, pos, x, z, CloudDeckFeature.WATER_Y, CloudDeckFeature.noise(seed ^ 0xA7L, x, z, 45.0),
								0.32, 8, low, underside, random);
						continue;
					}
				}
				if (weather.isEmpty()) {
					deck(level, pos, x, z, CloudDeckFeature.AMMONIA_Y, CloudDeckFeature.noise(seed, x, z, 70.0),
							0.48 - 0.12 * band, 4, high, null, random);
					deck(level, pos, x, z, CloudDeckFeature.SULFIDE_Y, CloudDeckFeature.noise(seed ^ 0x51L, x, z, 55.0),
							0.40 - 0.1 * (1 - band), 6, middle, null, random);
					deck(level, pos, x, z, CloudDeckFeature.WATER_Y, CloudDeckFeature.noise(seed ^ 0xA7L, x, z, 45.0),
							0.32, 8, low, underside, random);
					continue;
				}
				Weather w = weather.get();
				// Billowing tops: each deck's centre rises and sinks a few blocks.
				int lift = (int) Math.round((CloudDeckFeature.noise(seed ^ 0x3C1L, x, z, 28.0) - 0.5) * 10);
				BlockState top = w.highAlt().isPresent() && CloudDeckFeature.noise(seed ^ 0x77L, x, z, 40.0) > 0.62
						? w.highAlt().get() : high;
				deck(level, pos, x, z, CloudDeckFeature.AMMONIA_Y + lift / 2, CloudDeckFeature.noise(seed, x, z, 70.0),
						0.48 - 0.12 * band, 5, top, null, random);
				// Zones and belts: the band index follows z, its edges pushed about by noise into waves and eddies.
				double wavy = z + 40.0 * (CloudDeckFeature.noise(seed ^ 0x99L, x, z, 120.0) - 0.5)
						+ 14.0 * Math.sin(x / 60.0 + z / 300.0);
				int index = Math.floorMod((int) Math.floor(wavy / (bands * Math.PI / 2)), w.belts().size());
				double phase = wavy / (bands * Math.PI / 2) - Math.floor(wavy / (bands * Math.PI / 2));
				BlockState belt = w.belts().get(index);
				if (w.volume()) {
					// Festoons: near a band's edge, tongues of the neighbouring band reach in.
					double edge = Math.min(phase, 1 - phase);
					double tongue = CloudDeckFeature.noise(seed ^ 0x5EL, x, z * 3, 18.0);
					if (edge < 0.18 && tongue > 0.45 + edge * 2.2) {
						belt = w.belts().get(Math.floorMod(index + (phase < 0.5 ? -1 : 1), w.belts().size()));
					}
				}
				deck(level, pos, x, z, CloudDeckFeature.SULFIDE_Y + lift,
						CloudDeckFeature.noise(seed ^ 0x51L, x, z, 55.0), (w.volume() ? 0.22 : 0.34) - 0.1 * (1 - band),
						w.volume() ? 12 : 9, belt, null, random);
				deck(level, pos, x, z, CloudDeckFeature.WATER_Y + lift / 2,
						CloudDeckFeature.noise(seed ^ 0xA7L, x, z, 45.0), 0.32, 8, low, underside, random);
				if (w.haze().isPresent()) {
					double wisp = CloudDeckFeature.noise(seed ^ 0xD3L, x / 6, z, 9.0);
					if (wisp > 0.78) {
						pos.set(x, CloudDeckFeature.AMMONIA_Y + 18 + (int) ((wisp - 0.78) * 30), z);
						level.setBlock(pos, w.haze().get(), 2);
					}
				}
				if (w.volume()) {
					billows(level, pos, x, z, seed, belt, w);
				}
				if (w.deep().isPresent()) {
					deep(level, pos, x, z, seed, w.deep().get(), random);
				}
				if (Math.abs(x) < w.calm() && Math.abs(z) < w.calm()) {
					continue;
				}
				vortex(level, pos, x, z, seed, w);
				thunderhead(level, pos, x, z, seed, w, random);
			}
		}
		return true;
	}

	/** Small oval storms, one per lucky 256-block cell: a smooth raised oval with a rim of another colour. */
	private void vortex(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, long seed, Weather w) {
		if (w.vortex().isEmpty() || w.vortexChance() <= 0) {
			return;
		}
		int cx = Math.floorDiv(x, 256);
		int cz = Math.floorDiv(z, 256);
		if (LunarTerrain.hash(seed ^ 0xB0L, cx, cz) >= w.vortexChance()) {
			return;
		}
		int ox = cx * 256 + 60 + (int) (LunarTerrain.hash(seed ^ 0xB1L, cx, cz) * 136);
		int oz = cz * 256 + 60 + (int) (LunarTerrain.hash(seed ^ 0xB2L, cx, cz) * 136);
		double rx = 16 + LunarTerrain.hash(seed ^ 0xB3L, cx, cz) * 34;
		double rz = rx * (0.45 + 0.2 * LunarTerrain.hash(seed ^ 0xB4L, cx, cz));
		double d = Math.pow((x - ox) / rx, 2) + Math.pow((z - oz) / rz, 2);
		if (d >= 1.0) {
			return;
		}
		// A spiral arm in the rim colour, the rest the oval's own.
		double angle = Math.atan2((z - oz) / rz, (x - ox) / rx);
		boolean arm = d > 0.35 && Math.sin(angle * 2 + Math.sqrt(d) * 9) > 0.55;
		BlockState cloud = arm || d > 0.82 ? w.vortexRim().orElse(w.vortex().get()) : w.vortex().get();
		int thick = 3 + (int) (5 * (1 - d));
		column(level, pos, x, z, CloudDeckFeature.SULFIDE_Y + 4 + (int) (4 * (1 - d)), thick, cloud);
	}

	/**
	 * Thunderheads: a column rising from the water clouds through every deck, wider at the base, with lightning
	 * glowing in its core, spreading into a flat anvil above the high deck.
	 */
	private void thunderhead(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, long seed, Weather w,
			RandomSource random) {
		if (w.tower().isEmpty() || w.towerChance() <= 0) {
			return;
		}
		int cx = Math.floorDiv(x, 160);
		int cz = Math.floorDiv(z, 160);
		if (LunarTerrain.hash(seed ^ 0xC0L, cx, cz) >= w.towerChance()) {
			return;
		}
		int ox = cx * 160 + 40 + (int) (LunarTerrain.hash(seed ^ 0xC1L, cx, cz) * 80);
		int oz = cz * 160 + 40 + (int) (LunarTerrain.hash(seed ^ 0xC2L, cx, cz) * 80);
		double r0 = 8 + LunarTerrain.hash(seed ^ 0xC3L, cx, cz) * 8;
		double dist = Math.hypot(x - ox, z - oz);
		int base = CloudDeckFeature.WATER_Y;
		int peak = CloudDeckFeature.AMMONIA_Y + 12;
		int anvil = peak - 4;
		double wobble = 2.5 * (CloudDeckFeature.noise(seed ^ 0xC4L, x, z, 7.0) - 0.5);
		// The anvil: a thin, wide sheet under the top.
		if (dist < r0 * 3.2 + wobble * 3) {
			column(level, pos, x, z, anvil, dist < r0 * 2 ? 6 : 3, w.tower().get());
		}
		for (int y = base; y < anvil; y++) {
			double t = (y - base) / (double) (anvil - base);
			double r = r0 * (1.15 - 0.45 * t) + wobble;
			if (dist < r) {
				pos.set(x, y, z);
				boolean core = dist < r * 0.45 && w.lightning().isPresent() && random.nextInt(9) == 0;
				level.setBlock(pos, core ? w.lightning().get() : w.tower().get(), 2);
			}
		}
	}

	/**
	 * Cumulus heaps between the decks: 3D noise, strongest just above each deck so the heaps grow off it and thin out
	 * upward, plus fall streaks (virga) hanging a few blocks under the decks. Kept off the aerostat's open air.
	 */
	private void billows(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, long seed, BlockState belt,
			Weather w) {
		if (Math.abs(x) < 48 && Math.abs(z) < 48) {
			return;
		}
		// Where the heaps gather: a slow horizontal field, so some regions boil and others are clear.
		double field = CloudDeckFeature.noise(seed ^ 0xE1L, x, z, 140.0);
		if (field < 0.35) {
			return;
		}
		double lean = (field - 0.35) / 0.65;
		int top = CloudDeckFeature.AMMONIA_Y + 26;
		for (int y = CloudDeckFeature.WATER_Y + 6; y < top; y++) {
			double profile = Math.max(rise(y - CloudDeckFeature.WATER_Y, 46), Math.max(
					rise(y - CloudDeckFeature.SULFIDE_Y, 52), rise(y - CloudDeckFeature.AMMONIA_Y, 24)));
			if (profile <= 0.05) {
				continue;
			}
			double n = noise3(seed ^ 0xE2L, x / 19.0, y / 11.0, z / 19.0) * 0.72
					+ noise3(seed ^ 0xE3L, x / 6.5, y / 5.0, z / 6.5) * 0.28;
			if (n * profile * (0.55 + 0.6 * lean) < 0.42) {
				continue;
			}
			pos.set(x, y, z);
			if (!level.getBlockState(pos).isAir()) {
				continue;
			}
			BlockState cloud = y >= CloudDeckFeature.AMMONIA_Y - 12 ? w.highAlt().orElse(high)
					: y >= CloudDeckFeature.SULFIDE_Y - 6 ? (n > 0.8 ? w.highAlt().orElse(high) : belt) : low;
			level.setBlock(pos, cloud, 2);
		}
		// Fall streaks: thin curtains hanging under the middle deck where it is thick.
		double streak = CloudDeckFeature.noise(seed ^ 0xE4L, x, z / 4, 6.0);
		if (streak > 0.74) {
			int len = 3 + (int) ((streak - 0.74) * 60);
			for (int y = CloudDeckFeature.SULFIDE_Y - 8; y > CloudDeckFeature.SULFIDE_Y - 8 - len; y--) {
				pos.set(x, y, z);
				if (level.getBlockState(pos).isAir()) {
					level.setBlock(pos, w.haze().orElse(belt), 2);
				}
			}
		}
	}

	/** 0 under the deck, 1 just above it, fading to 0 by {@code height} blocks above. */
	private static double rise(int above, int height) {
		if (above < 2 || above > height) {
			return 0.0;
		}
		return 1.0 - (above - 2) / (double) (height - 2);
	}

	/** The murk under the water clouds: lumpy haze, denser with depth, crystals grown inside the lumps. */
	private void deep(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, long seed, BlockState murk,
			RandomSource random) {
		int ceiling = CloudDeckFeature.WATER_Y - 14;
		for (int y = 22; y < ceiling; y++) {
			double depth = (ceiling - y) / (double) (ceiling - 22);
			double n = noise3(seed ^ 0xF1L, x / 24.0, y / 9.0, z / 24.0);
			if (n < 0.66 - 0.28 * depth) {
				continue;
			}
			pos.set(x, y, z);
			boolean crystal = n > 0.86 && random.nextInt(14) == 0;
			level.setBlock(pos, crystal ? underside : murk, 2);
		}
	}

	/** Smooth 3D value noise, 0..1. */
	static double noise3(long seed, double x, double y, double z) {
		long ix = (long) Math.floor(x);
		long iy = (long) Math.floor(y);
		long iz = (long) Math.floor(z);
		double fx = smooth(x - ix);
		double fy = smooth(y - iy);
		double fz = smooth(z - iz);
		double c0 = lerp(fz, lerp(fx, h3(seed, ix, iy, iz), h3(seed, ix + 1, iy, iz)),
				lerp(fx, h3(seed, ix, iy, iz + 1), h3(seed, ix + 1, iy, iz + 1)));
		double c1 = lerp(fz, lerp(fx, h3(seed, ix, iy + 1, iz), h3(seed, ix + 1, iy + 1, iz)),
				lerp(fx, h3(seed, ix, iy + 1, iz + 1), h3(seed, ix + 1, iy + 1, iz + 1)));
		return lerp(fy, c0, c1);
	}

	private static double smooth(double t) {
		return t * t * (3 - 2 * t);
	}

	private static double lerp(double t, double a, double b) {
		return a + (b - a) * t;
	}

	private static double h3(long seed, long x, long y, long z) {
		return LunarTerrain.hash(seed + y * 0x632BE59BD9B4E019L, x, z);
	}

	/** Distance in the hexagon's own metric (a regular hexagon of "radius" r is the set where this equals r). */
	static double hexDistance(int x, int z) {
		double best = 0.0;
		for (int i = 0; i < 3; i++) {
			double a = Math.PI / 6 + i * Math.PI / 3;
			best = Math.max(best, Math.abs(x * Math.cos(a) + z * Math.sin(a)));
		}
		return best;
	}

	private static void column(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int centre, int thick,
			BlockState cloud) {
		int bottom = centre - thick / 2;
		for (int y = bottom; y < bottom + thick; y++) {
			pos.set(x, y, z);
			level.setBlock(pos, cloud, 2);
		}
	}

	private void deck(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int centre, double n, double cut,
			int maxThick, BlockState cloud, BlockState crystals, RandomSource random) {
		if (n <= cut) {
			return;
		}
		int thick = 1 + (int) Math.round((n - cut) / (1.0 - cut) * maxThick);
		int bottom = centre - thick / 2;
		for (int y = bottom; y < bottom + thick; y++) {
			pos.set(x, y, z);
			level.setBlock(pos, cloud, 2);
		}
		if (crystals != null && random.nextInt(undersideRarity) == 0) {
			pos.set(x, bottom - 1, z);
			level.setBlock(pos, crystals, 2);
		}
	}
}
