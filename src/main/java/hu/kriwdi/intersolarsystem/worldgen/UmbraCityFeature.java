package hu.kriwdi.intersolarsystem.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import hu.kriwdi.intersolarsystem.content.VaelBlocks;

/**
 * Umbra, the Vael city: a deck some 1300 blocks across round the Halo station ({@code vael_sites.py}, the core),
 * built chunk by chunk from a fixed plan so every column knows what stands on it.
 *
 * <p>The deck is cut by a street grid into 64-block cells; every fourth line is an avenue with a maglev track
 * carried overhead. Each lot holds one thing, chosen from its cell's hash and how far out it is (the tallest towers
 * in a ring a few hundred blocks out, lower habitats and parks towards the rim): glass skyscrapers with setbacks,
 * lit floor bands, lobbies, a ladder shaft, crowns and antennas or a roof pad; habitat blocks with balconies and roof
 * gardens; parks with glowing trees and a pond; data centres full of server racks; landing fields; energy yards with
 * crystal pylons; vaulted market halls. A wedge to the north stays open: the Reach, where the collector looks at the
 * black hole. Glass railings run round the rim and the Reach.
 */
public final class UmbraCityFeature implements Feature {
	public static final UmbraCityFeature INSTANCE = new UmbraCityFeature();
	public static final MapCodec<UmbraCityFeature> CODEC = MapCodec.unit(INSTANCE);

	public static final int DECK = 100;
	/** The station's own deck ends here; the city starts just outside it. */
	public static final double CORE = 118.6;
	public static final double RIM = 640.0;
	static final int CELL = 64;

	private UmbraCityFeature() {
	}

	@Override
	public MapCodec<? extends Feature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		build(level, origin.getX() >> 4, origin.getZ() >> 4, true);
		return true;
	}

	/** Builds one chunk of the city ({@code people}: also the Vael in its parks and halls, at world generation). */
	public static void build(WorldGenLevel level, int chunkX, int chunkZ, boolean people) {
		long seed = level.getSeed() ^ 0x0B5A1L;
		Placer p = new Placer(level);
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				column(p, seed, (chunkX << 4) + dx, (chunkZ << 4) + dz);
			}
		}
		if (people) {
			people(level, seed, chunkX, chunkZ);
		}
	}

	// ------------------------------------------------------------------ the plan

	/** Whether (x, z) is city deck: outside the core, inside the rim, out of the Reach. */
	static boolean deck(long seed, double x, double z) {
		double r = Math.hypot(x, z);
		if (r < CORE || r > rim(seed, x, z)) {
			return false;
		}
		return !reach(x, z);
	}

	/** The rim, a little wavy so the city's edge is not a perfect circle. */
	static double rim(long seed, double x, double z) {
		double a = Math.atan2(z, x);
		return RIM + 28 * Math.sin(a * 5 + 1.3) + 16 * Math.sin(a * 11);
	}

	/** The Reach: the open wedge north of the core, towards the black hole. */
	static boolean reach(double x, double z) {
		return z < 0 && Math.abs(x) < -z * 0.26 + 30;
	}

	/** Street width on the grid line starting cell {@code c}: avenues every fourth line. */
	static int street(int c) {
		return Math.floorMod(c, 4) == 0 ? 16 : 10;
	}

	enum Lot {
		TOWER, HABITAT, PARK, DATA, PADS, ENERGY, MARKET
	}

	static Lot lot(long seed, int cx, int cz) {
		double h = LunarTerrain.hash(seed ^ 0x10L, cx, cz);
		double r = Math.hypot(cx * CELL + 32, cz * CELL + 32);
		double downtown = Math.exp(-Math.pow((r - 300) / 180.0, 2));
		double tower = 0.12 + 0.42 * downtown;
		if (h < tower) {
			return Lot.TOWER;
		}
		h = (h - tower) / (1 - tower);
		if (h < 0.30) {
			return Lot.HABITAT;
		}
		if (h < 0.48) {
			return Lot.PARK;
		}
		if (h < 0.60) {
			return Lot.DATA;
		}
		if (h < 0.71) {
			return Lot.PADS;
		}
		if (h < 0.82) {
			return Lot.ENERGY;
		}
		if (h < 0.92) {
			return Lot.MARKET;
		}
		return Lot.TOWER;
	}

	// ------------------------------------------------------------------ one column

	private static void column(Placer p, long seed, int x, int z) {
		if (!deck(seed, x, z)) {
			// Railings where the deck meets the Reach or the void at the rim are placed from the deck side. Beyond
			// the rim: the bridges and the Ring.
			ring(p, seed, x, z);
			return;
		}
		double r = Math.hypot(x, z);
		boolean edge = !deck(seed, x + 1, z) || !deck(seed, x - 1, z) || !deck(seed, x, z + 1) || !deck(seed, x, z - 1);
		boolean coreSide = Math.hypot(x, z) < CORE + 1.5;
		// The hull: thicker inwards, lit underneath in a grid.
		int depth = 3 + (int) Math.max(0, (RIM - r) / 120);
		for (int y = DECK - depth; y < DECK; y++) {
			p.set(x, y, z, y == DECK - depth && Math.floorMod(x, 12) == 0 && Math.floorMod(z, 12) == 0
					? VaelBlocks.VAEL_LIGHT.defaultBlockState() : VaelBlocks.VAEL_HULL.defaultBlockState());
		}
		if (edge && !coreSide) {
			p.set(x, DECK, z, VaelBlocks.VAEL_TRIM.defaultBlockState());
			p.set(x, DECK + 1, z, VaelBlocks.VAEL_GLASS.defaultBlockState());
			p.set(x, DECK + 2, z, VaelBlocks.VAEL_GLASS.defaultBlockState());
			return;
		}
		int cx = Math.floorDiv(x, CELL);
		int cz = Math.floorDiv(z, CELL);
		int u = Math.floorMod(x, CELL);
		int v = Math.floorMod(z, CELL);
		int sx = street(cx);
		int sz = street(cz);
		if (u < sx || v < sz) {
			street(p, seed, x, z, u, v, sx, sz, cx, cz);
			return;
		}
		// Inside the lot: [sx, CELL) x [sz, CELL).
		int lu = u - sx;
		int lv = v - sz;
		int w = CELL - sx;
		int d = CELL - sz;
		// A lot cut by the rim or the Reach becomes a park, which can be cut anywhere.
		Lot kind = lot(seed, cx, cz);
		int x0 = cx * CELL + sx;
		int z0 = cz * CELL + sz;
		if (kind != Lot.PARK && !(deck(seed, x0, z0) && deck(seed, x0 + w - 1, z0) && deck(seed, x0, z0 + d - 1)
				&& deck(seed, x0 + w - 1, z0 + d - 1))) {
			kind = Lot.PARK;
		}
		double h = LunarTerrain.hash(seed ^ 0x20L, cx, cz);
		// A sidewalk ring round every lot.
		if (lu < 2 || lv < 2 || lu >= w - 2 || lv >= d - 2) {
			p.set(x, DECK, z, VaelBlocks.VAEL_FLOOR.defaultBlockState());
			if ((lu == 0 || lv == 0) && (lu + lv) % 12 == 6) {
				lamp(p, x, z);
			}
			return;
		}
		lu -= 2;
		lv -= 2;
		w -= 4;
		d -= 4;
		switch (kind) {
			case TOWER -> tower(p, seed, x, z, lu, lv, w, d, h, r);
			case HABITAT -> habitat(p, seed, x, z, lu, lv, w, d, h);
			case PARK -> park(p, seed, x, z, lu, lv, w, d, cx, cz);
			case DATA -> dataCentre(p, x, z, lu, lv, w, d, h);
			case PADS -> pads(p, x, z, lu, lv, w, d);
			case ENERGY -> energy(p, x, z, lu, lv, w, d);
			case MARKET -> market(p, x, z, lu, lv, w, d, h);
		}
	}

	// ------------------------------------------------------------------ the Ring

	/** The walkable ring round the whole city, a stretch of the Vael's innermost ring round Umbra. */
	public static final double RING_IN = 920.0;
	public static final int RING_WIDTH = 64;
	/** The bridges out to it (degrees: clear of the Reach and of the wrecks round the rim, vael.VaelWrecks). */
	static final double[] SPOKES = {57, 185, 245, 300};

	static boolean onRing(double x, double z) {
		double r = Math.hypot(x, z);
		return r >= RING_IN && r < RING_IN + RING_WIDTH;
	}

	/** Which bridge (x, z) is on, and how far across it (-1: none). */
	static double bridge(long seed, double x, double z) {
		double r = Math.hypot(x, z);
		if (r < CORE + 200 || r >= RING_IN + 1) {
			return -1;
		}
		double a = Math.toDegrees(Math.atan2(z, x));
		for (double spoke : SPOKES) {
			double da = Math.toRadians(((a - spoke) % 360 + 540) % 360 - 180);
			double across = Math.abs(Math.sin(da) * r);
			if (Math.cos(da) > 0 && across <= 4.5) {
				return across;
			}
		}
		return -1;
	}

	private static void ring(Placer p, long seed, int x, int z) {
		double r = Math.hypot(x, z);
		double across = bridge(seed, x, z);
		if (across >= 0 && !onRing(x, z)) {
			// A bridge: a slab, lit edges, glass rails, lamps every so often.
			p.set(x, DECK - 1, z, VaelBlocks.VAEL_HULL.defaultBlockState());
			if (across > 3.6) {
				p.set(x, DECK, z, VaelBlocks.VAEL_TRIM.defaultBlockState());
				p.set(x, DECK + 1, z, VaelBlocks.VAEL_GLASS.defaultBlockState());
				p.set(x, DECK + 2, z, VaelBlocks.VAEL_GLASS.defaultBlockState());
			} else {
				p.set(x, DECK, z, across < 0.6 && Math.floorMod((int) r, 6) < 2 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
						: VaelBlocks.VAEL_FLOOR.defaultBlockState());
			}
			if (across > 2.6 && across <= 3.6 && Math.floorMod((int) r, 24) == 0) {
				lamp(p, x, z);
			}
			return;
		}
		if (!onRing(x, z)) {
			return;
		}
		int d = (int) (r - RING_IN);
		double angle = Math.atan2(z, x);
		int s = (int) Math.floor((angle + Math.PI) * RING_IN);
		// The slab, lit underneath.
		for (int y = DECK - 4; y < DECK; y++) {
			p.set(x, y, z, y == DECK - 4 && Math.floorMod(s, 10) == 0 && d % 8 == 4
					? VaelBlocks.VAEL_LIGHT.defaultBlockState() : VaelBlocks.VAEL_HULL.defaultBlockState());
		}
		boolean spokeEnd = across >= 0;
		if (d == 0 && !spokeEnd) {
			// The inner parapet: the city and the black hole beyond it.
			p.set(x, DECK, z, VaelBlocks.VAEL_TRIM.defaultBlockState());
			for (int y = DECK + 1; y <= DECK + 3; y++) {
				p.set(x, y, z, VaelBlocks.VAEL_GLASS.defaultBlockState());
			}
		} else if (d < 18) {
			promenade(p, x, z, d, s);
		} else if (d < 56) {
			arcology(p, seed, x, z, d - 18, s);
		} else if (d < 58) {
			p.set(x, DECK, z, VaelBlocks.VAEL_FLOOR.defaultBlockState());
		} else {
			// The outer shield wall, with a lit band every few metres.
			for (int y = DECK; y <= DECK + 40; y++) {
				p.set(x, y, z, y % 6 == 0 && d == 58 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
						: VaelBlocks.VAEL_HULL.defaultBlockState());
			}
		}
		// The ribs: every 48 blocks along the ring an arch springs from the parapet over to the shield wall.
		if (Math.floorMod(s, 48) < 2 && d < 60) {
			int top = DECK + 6 + (int) Math.round(52 * Math.sin(Math.PI * (d + 1) / 61.0));
			p.set(x, top, z, VaelBlocks.VAEL_PILLAR.defaultBlockState());
			p.set(x, top + 1, z, Math.floorMod(s, 48) == 0 && d % 4 == 0 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
					: VaelBlocks.VAEL_TRIM.defaultBlockState());
			if (d < 2) {
				for (int y = DECK + 4; y < top; y++) {
					p.set(x, y, z, VaelBlocks.VAEL_PILLAR.defaultBlockState());
				}
			}
		}
	}

	/** The promenade along the inside of the Ring: a lit centre line, planters with glowing trees, benches. */
	private static void promenade(Placer p, int x, int z, int d, int s) {
		int along = Math.floorMod(s, 24);
		BlockState floor = VaelBlocks.VAEL_FLOOR.defaultBlockState();
		if (d == 9 && Math.floorMod(s, 6) < 3) {
			floor = VaelBlocks.VAEL_LIGHT.defaultBlockState();
		} else if (d == 1 || d == 17) {
			floor = VaelBlocks.VAEL_TRIM.defaultBlockState();
		}
		p.set(x, DECK, z, floor);
		boolean planter = along >= 9 && along <= 14 && d >= 3 && d <= 6;
		if (planter) {
			boolean rim = along == 9 || along == 14 || d == 3 || d == 6;
			p.set(x, DECK + 1, z, rim ? VaelBlocks.VAEL_TRIM.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
			if (!rim && along == 11 && d == 4) {
				for (int y = DECK + 2; y <= DECK + 5; y++) {
					p.set(x, y, z, Blocks.STRIPPED_WARPED_STEM.defaultBlockState());
				}
				for (int dx = -2; dx <= 2; dx++) {
					for (int dz = -2; dz <= 2; dz++) {
						if (Math.abs(dx) + Math.abs(dz) <= 3 && (dx != 0 || dz != 0)) {
							p.set(x + dx, DECK + 6, z + dz, Blocks.WARPED_WART_BLOCK.defaultBlockState());
						}
					}
				}
				p.set(x, DECK + 6, z, Blocks.SHROOMLIGHT.defaultBlockState());
				p.set(x, DECK + 7, z, Blocks.WARPED_WART_BLOCK.defaultBlockState());
			} else if (!rim && (along + d) % 3 == 0) {
				p.set(x, DECK + 2, z, Blocks.FLOWERING_AZALEA.defaultBlockState());
			}
		} else if (d == 14 && along == 3) {
			lamp(p, x, z);
		}
	}

	/** The arcology along the Ring: blocks 36 deep separated by plazas, glass to the inside, floors every four. */
	private static void arcology(Placer p, long seed, int x, int z, int e, int s) {
		int segment = Math.floorDiv(s, 40);
		int u = Math.floorMod(s, 40);
		p.set(x, DECK, z, VaelBlocks.VAEL_FLOOR.defaultBlockState());
		if (u < 5 || e < 2 || e > 35) {
			// A plaza between blocks, with a light in its middle.
			if (u == 2 && e == 18) {
				p.set(x, DECK, z, VaelBlocks.VAEL_LIGHT.defaultBlockState());
			}
			return;
		}
		double h = LunarTerrain.hash(seed ^ 0x77L, segment, 3);
		int height = 16 + (int) (h * 28);
		height -= height % 4;
		BlockState[] f = FACADES[(int) (h * 1000) % FACADES.length];
		boolean wallU = u == 5 || u == 39;
		boolean wallE = e == 2 || e == 35;
		for (int y = 1; y <= height; y++) {
			BlockState b;
			if (wallU || wallE) {
				boolean door = e == 2 && y <= 3 && u >= 20 && u <= 23;
				if (door) {
					b = Blocks.AIR.defaultBlockState();
				} else if (wallU && wallE) {
					b = VaelBlocks.VAEL_PILLAR.defaultBlockState();
				} else if (y % 4 == 0) {
					b = f[2];
				} else if ((wallE ? u : e) % 4 == 0) {
					b = f[1];
				} else {
					b = f[0];
				}
			} else if (y == height) {
				b = VaelBlocks.VAEL_PANEL.defaultBlockState();
			} else if (y % 4 == 0) {
				b = u == 22 && e == 18 ? Blocks.AIR.defaultBlockState() : VaelBlocks.VAEL_FLOOR.defaultBlockState();
			} else if (u == 22 && e == 18) {
				b = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
			} else if (u == 22 && e == 19) {
				b = VaelBlocks.VAEL_HULL.defaultBlockState();
			} else if (y % 4 == 3 && u % 6 == 2 && e % 6 == 2) {
				b = VaelBlocks.VAEL_LIGHT.defaultBlockState();
			} else {
				b = Blocks.AIR.defaultBlockState();
			}
			p.set(x, DECK + y, z, b);
		}
	}

	private static void street(Placer p, long seed, int x, int z, int u, int v, int sx, int sz, int cx, int cz) {
		boolean alongX = v < sz && u >= sx;   // a street running along x (the band is in z)
		boolean alongZ = u < sx && v >= sz;
		int across = alongX ? v : alongZ ? u : -1;
		int width = alongX ? sz : alongZ ? sx : 0;
		BlockState road = Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState();
		if (across >= 0) {
			int along = alongX ? x : z;
			if (across == 0 || across == width - 1) {
				road = VaelBlocks.VAEL_TRIM.defaultBlockState();
			} else if ((across == width / 2 || across == width / 2 - 1) && width == 10 && Math.floorMod(along, 8) < 4) {
				road = Blocks.CONCRETE.pick(DyeColor.WHITE).defaultBlockState();
			} else if (width == 16 && (across == 4 || across == 11) && Math.floorMod(along, 6) < 3) {
				road = Blocks.CONCRETE.pick(DyeColor.YELLOW).defaultBlockState();
			}
		} else {
			// The crossing: a zebra pattern round a light.
			road = (u + v) % 4 < 2 ? Blocks.CONCRETE.pick(DyeColor.GRAY).defaultBlockState() : Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState();
			if (u == sx / 2 && v == sz / 2) {
				road = VaelBlocks.VAEL_LIGHT.defaultBlockState();
			}
		}
		p.set(x, DECK, z, road);
		// The maglev over the avenues: a track on pillars, its rail lit; it runs on through the crossings.
		boolean trackX = sz == 16 && v < sz && v >= 6 && v <= 9;
		boolean trackZ = sx == 16 && u < sx && u >= 6 && u <= 9;
		if (trackX || trackZ) {
			int along = trackX ? x : z;
			int a = trackX ? v : u;
			boolean crossing = u < sx && v < sz;
			int ty = DECK + 14;
			boolean side = (a == 6 || a == 9) && !(crossing && trackX && trackZ);
			p.set(x, ty, z, VaelBlocks.VAEL_HULL.defaultBlockState());
			if (side && !crossing) {
				p.set(x, ty + 1, z, VaelBlocks.VAEL_TRIM.defaultBlockState());
				p.set(x, ty + 2, z, VaelBlocks.VAEL_GLASS.defaultBlockState());
			} else if (Math.floorMod(along, 3) == 0) {
				p.set(x, ty + 1, z, VaelBlocks.VAEL_LIGHT.defaultBlockState());
			}
			if (!crossing && Math.floorMod(along, 32) == 0 && (a == 7 || a == 8)) {
				for (int y = DECK + 1; y < ty; y++) {
					p.set(x, y, z, VaelBlocks.VAEL_PILLAR.defaultBlockState());
				}
			}
		}
	}

	private static void lamp(Placer p, int x, int z) {
		for (int y = DECK + 1; y <= DECK + 5; y++) {
			p.set(x, y, z, VaelBlocks.VAEL_PILLAR.defaultBlockState());
		}
		p.set(x, DECK + 6, z, VaelBlocks.VAEL_LIGHT.defaultBlockState());
	}

	// ------------------------------------------------------------------ towers

	private static final BlockState[][] FACADES = {
			// glass, mullion, band
			{Blocks.STAINED_GLASS.pick(DyeColor.LIGHT_BLUE).defaultBlockState(), Blocks.CONCRETE.pick(DyeColor.WHITE).defaultBlockState(),
					VaelBlocks.VAEL_TRIM.defaultBlockState()},
			{Blocks.STAINED_GLASS.pick(DyeColor.CYAN).defaultBlockState(), VaelBlocks.VAEL_PANEL.defaultBlockState(),
					Blocks.SEA_LANTERN.defaultBlockState()},
			{Blocks.STAINED_GLASS.pick(DyeColor.BLACK).defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
					VaelBlocks.VAEL_LIGHT.defaultBlockState()},
			{VaelBlocks.VAEL_GLASS.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
					Blocks.QUARTZ_PILLAR.defaultBlockState()},
			{Blocks.STAINED_GLASS.pick(DyeColor.GRAY).defaultBlockState(), Blocks.CONCRETE.pick(DyeColor.LIGHT_GRAY).defaultBlockState(),
					Blocks.OCHRE_FROGLIGHT.defaultBlockState()},
			{Blocks.STAINED_GLASS.pick(DyeColor.BLUE).defaultBlockState(), Blocks.PRISMARINE_BRICKS.defaultBlockState(),
					VaelBlocks.VAEL_TRIM.defaultBlockState()},
	};

	private static void tower(Placer p, long seed, int x, int z, int u, int v, int w, int d, double h, double r) {
		double downtown = Math.exp(-Math.pow((r - 300) / 180.0, 2));
		int margin = 2 + (int) (h * 7);
		int fw = w - 2 * margin;
		int fd = d - 2 * margin;
		int bu = u - margin;
		int bv = v - margin;
		plaza(p, x, z, u, v);
		if (bu < 0 || bv < 0 || bu >= fw || bv >= fd) {
			return;
		}
		int height = 44 + (int) (downtown * 110 * (0.55 + 0.45 * LunarTerrain.hash(seed ^ 0x30L, (int) (h * 1e6), 7)));
		height -= height % 4;
		BlockState[] f = FACADES[(int) (h * 1000) % FACADES.length];
		int e = Math.min(Math.min(bu, bv), Math.min(fw - 1 - bu, fd - 1 - bv));
		// Setbacks: the first tier is the full footprint, then 4 in, then 8 in, each shorter.
		int[] tops = {(int) (height * 0.55), (int) (height * 0.82), height};
		int[] insets = {0, 4, 8};
		boolean slim = Math.min(fw, fd) < 22;
		int top = 0;
		for (int t = 0; t < 3; t++) {
			if (e >= insets[t] && (!slim || t == 0)) {
				top = slim ? height : tops[t];
			}
		}
		top -= top % 4;
		int mu = fw / 2;
		int mv = fd / 2;
		for (int y = 1; y <= top; y++) {
			int tier = slim ? 0 : y <= tops[0] ? 0 : y <= tops[1] ? 1 : 2;
			int in = insets[tier];
			if (e < in) {
				continue;
			}
			BlockState s;
			boolean wall = e == in;
			boolean cornerPost = wall && (Math.min(bu, fw - 1 - bu) == in && Math.min(bv, fd - 1 - bv) == in);
			if (wall) {
				int along = Math.min(bu, fw - 1 - bu) == in ? bv : bu;
				boolean lobby = y <= 3 && (Math.abs(bu - mu) <= 1 || Math.abs(bv - mv) <= 1) && tier == 0;
				if (lobby) {
					s = Blocks.AIR.defaultBlockState();
				} else if (cornerPost) {
					s = VaelBlocks.VAEL_PILLAR.defaultBlockState();
				} else if (y % 4 == 0) {
					s = f[2];
				} else if (along % 4 == 0) {
					s = f[1];
				} else {
					s = f[0];
				}
			} else if (bu == mu && bv == mv) {
				s = y % 4 == 0 && y < top ? Blocks.AIR.defaultBlockState()
						: Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
			} else if (bu == mu && bv == mv + 1) {
				s = VaelBlocks.VAEL_HULL.defaultBlockState();
			} else if (y % 4 == 0) {
				s = VaelBlocks.VAEL_FLOOR.defaultBlockState();
			} else if (y % 4 == 3 && bu % 6 == 3 && bv % 6 == 3) {
				s = VaelBlocks.VAEL_LIGHT.defaultBlockState();
			} else {
				if ((y % 4 == 1 || y % 4 == 2) && Math.abs(bu - mu) > 1 && Math.abs(bv - mv) > 1) {
					int inset = in;
					furnish(p, seed, x, DECK + y, z, bu, bv, y / 4, h < 0.5 ? Use.OFFICE : Use.MIXED,
							(a, b) -> Math.min(Math.min(a, b), Math.min(fw - 1 - a, fd - 1 - b)) > inset);
				}
				continue;
			}
			p.set(x, DECK + y, z, s);
		}
		// The roof of this column's tier.
		int roofY = DECK + top + 1;
		int tier = slim ? 0 : top >= tops[2] - 3 ? 2 : top >= tops[1] - 3 ? 1 : 0;
		boolean rim = e == insets[tier] || (tier < 2 && e == insets[tier]);
		p.set(x, roofY, z, rim && (bu + bv) % 3 == 0 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
				: rim ? VaelBlocks.VAEL_TRIM.defaultBlockState() : VaelBlocks.VAEL_HULL.defaultBlockState());
		if (top == height || (slim && top > 0)) {
			// The crown: an antenna mast, or a landing pad on the flat roofs of half the towers.
			if (h < 0.5) {
				if (bu == mu && bv == mv) {
					int mast = 8 + (int) (h * 30);
					for (int y = 1; y <= mast; y++) {
						p.set(x, roofY + y, z, y == mast ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
								: Blocks.END_ROD.defaultBlockState());
					}
				}
			} else if (!rim) {
				int du = Math.abs(bu - mu);
				int dv = Math.abs(bv - mv);
				int ring = Math.max(du, dv);
				if (ring == 4 || (du <= 1 && dv <= 3) && ring <= 3 || (dv == 0 && du <= 2)) {
					p.set(x, roofY, z, Blocks.CONCRETE.pick(DyeColor.YELLOW).defaultBlockState());
				}
			}
		}
	}

	/** The paved forecourt round a building. */
	private static void plaza(Placer p, int x, int z, int u, int v) {
		p.set(x, DECK, z, (u + v) % 2 == 0 ? Blocks.SMOOTH_STONE.defaultBlockState()
				: Blocks.POLISHED_ANDESITE.defaultBlockState());
		if (u % 9 == 4 && v % 9 == 4) {
			p.set(x, DECK, z, VaelBlocks.LUMEN_SOIL.defaultBlockState());
			p.set(x, DECK + 1, z, VaelBlocks.GLOW_FROND.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ interiors

	/** What the rooms of a building are mostly used for. */
	enum Use {
		OFFICE, MIXED, HOME
	}

	/** Whether a column (in the building's own coordinates) is open floor, not wall or out of the building. */
	interface Inside {
		boolean test(int bu, int bv);
	}

	private static final DyeColor[] CARPETS = {DyeColor.CYAN, DyeColor.PURPLE, DyeColor.LIGHT_BLUE, DyeColor.GRAY,
			DyeColor.MAGENTA, DyeColor.BLUE, DyeColor.WHITE, DyeColor.GREEN};
	private static final net.minecraft.world.level.block.Block[] POTS = {Blocks.POTTED_FERN, Blocks.POTTED_AZALEA,
			Blocks.POTTED_FLOWERING_AZALEA, Blocks.POTTED_BLUE_ORCHID, Blocks.POTTED_ALLIUM, Blocks.POTTED_BAMBOO,
			Blocks.POTTED_CACTUS, Blocks.POTTED_LILY_OF_THE_VALLEY};

	/**
	 * Furniture for one column of an interior floor, {@code y} the block over the floor or the one above that. The
	 * floor is cut into 6 x 6 rooms (a corridor of one block round each); each room is, by its hash, an apartment (a
	 * bed, a chest, a barrel, a workbench, plants, a rug), an office (a desk and chair, bookshelves, a lectern, a
	 * filing chest), a lounge (sofas round a rug, plants), a lab (a brewing stand, a cauldron, benches, a chest of
	 * samples) or a storeroom (barrels and chests). Chests are filled from the city's loot tables.
	 */
	private static void furnish(Placer p, long seed, int x, int y, int z, int bu, int bv, int floor, Use use,
			Inside inside) {
		int a = Math.floorMod(bu, 6);
		int b = Math.floorMod(bv, 6);
		if (a == 0 || a == 5 || b == 0 || b == 5) {
			return;
		}
		int ci = Math.floorDiv(bu, 6);
		int cj = Math.floorDiv(bv, 6);
		// The whole room must be inside, or it stays empty (no beds half in a wall).
		if (!inside.test(ci * 6 + 1, cj * 6 + 1) || !inside.test(ci * 6 + 4, cj * 6 + 4)
				|| !inside.test(ci * 6 + 1, cj * 6 + 4) || !inside.test(ci * 6 + 4, cj * 6 + 1)) {
			return;
		}
		long room = seed ^ (floor * 0x9E3779B97F4A7C15L);
		double h = LunarTerrain.hash(room, ci + (x - bu) * 7L, cj + (z - bv) * 13L);
		int kind = switch (use) {
			case OFFICE -> h < 0.45 ? 1 : h < 0.6 ? 2 : h < 0.75 ? 3 : h < 0.88 ? 0 : 4;
			case MIXED -> h < 0.4 ? 0 : h < 0.6 ? 1 : h < 0.75 ? 2 : h < 0.88 ? 3 : 4;
			case HOME -> h < 0.65 ? 0 : h < 0.82 ? 2 : h < 0.92 ? 4 : 3;
		};
		boolean low = (y - DECK) % 4 == 1;
		DyeColor colour = CARPETS[(int) (h * 1000) % CARPETS.length];
		BlockState pot = POTS[(int) (h * 7919) % POTS.length].defaultBlockState();
		switch (kind) {
			case 0 -> { // apartment
				if (low) {
					if (a == 1 && (b == 1 || b == 2)) {
						p.set(x, y, z, Blocks.BED.pick(colour).defaultBlockState()
								.setValue(net.minecraft.world.level.block.BedBlock.FACING, Direction.NORTH)
								.setValue(net.minecraft.world.level.block.BedBlock.PART, b == 1
										? net.minecraft.world.level.block.state.properties.BedPart.HEAD
										: net.minecraft.world.level.block.state.properties.BedPart.FOOT));
					} else if (a == 4 && b == 1) {
						p.chest(x, y, z, Direction.SOUTH, "umbra_apartment", room ^ bu ^ ((long) bv << 20));
					} else if (a == 4 && b == 2) {
						p.set(x, y, z, Blocks.BARREL.defaultBlockState());
					} else if (a == 1 && b == 4) {
						p.set(x, y, z, Blocks.CRAFTING_TABLE.defaultBlockState());
					} else if (a == 4 && b == 4) {
						p.set(x, y, z, Blocks.SMOKER.defaultBlockState());
					} else if ((a == 2 || a == 3) && (b == 3 || b == 4)) {
						p.set(x, y, z, Blocks.CARPET.pick(colour).defaultBlockState());
					}
				} else if (a == 4 && b == 2) {
					p.set(x, y, z, pot);
				}
			}
			case 1 -> { // office
				if (low) {
					if ((a == 2 || a == 3) && b == 2) {
						p.set(x, y, z, Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState().setValue(
								net.minecraft.world.level.block.SlabBlock.TYPE,
								net.minecraft.world.level.block.state.properties.SlabType.TOP));
					} else if ((a == 2 || a == 3) && b == 3) {
						p.set(x, y, z, Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(
								net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH));
					} else if (b == 4 && a <= 3) {
						p.set(x, y, z, Blocks.BOOKSHELF.defaultBlockState());
					} else if (a == 4 && b == 4) {
						p.chest(x, y, z, Direction.NORTH, "umbra_office", room ^ bu ^ ((long) bv << 20));
					} else if (a == 4 && b == 1) {
						p.set(x, y, z, Blocks.LECTERN.defaultBlockState());
					}
				} else if (b == 4 && a <= 3) {
					p.set(x, y, z, a == 2 ? pot : Blocks.BOOKSHELF.defaultBlockState());
				} else if (a == 3 && b == 2) {
					p.set(x, y, z, Blocks.CANDLE.defaultBlockState()
							.setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
				}
			}
			case 2 -> { // lounge
				if (low) {
					if (a == 1 && b >= 2 && b <= 3) {
						p.set(x, y, z, Blocks.WARPED_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.WEST));
					} else if (a == 4 && b >= 2 && b <= 3) {
						p.set(x, y, z, Blocks.WARPED_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.EAST));
					} else if ((a == 2 || a == 3) && (b == 2 || b == 3)) {
						p.set(x, y, z, Blocks.CARPET.pick(colour).defaultBlockState());
					} else if ((a == 1 || a == 4) && (b == 1 || b == 4)) {
						p.set(x, y, z, Blocks.FLOWERING_AZALEA.defaultBlockState());
					}
				}
			}
			case 3 -> { // lab
				if (low) {
					if (b == 1 && a <= 3) {
						p.set(x, y, z, Blocks.CONCRETE.pick(DyeColor.WHITE).defaultBlockState());
					} else if (a == 4 && b == 1) {
						p.chest(x, y, z, Direction.SOUTH, "umbra_lab", room ^ bu ^ ((long) bv << 20));
					} else if (a == 1 && b == 4) {
						p.set(x, y, z, Blocks.CAULDRON.defaultBlockState());
					} else if (a == 4 && b == 4) {
						p.set(x, y, z, Blocks.SMITHING_TABLE.defaultBlockState());
					}
				} else if (b == 1 && a == 2) {
					p.set(x, y, z, Blocks.BREWING_STAND.defaultBlockState());
				} else if (b == 1 && a == 1) {
					p.set(x, y, z, VaelBlocks.FLARE_CRYSTAL.defaultBlockState());
				} else if (b == 1 && a == 3) {
					p.set(x, y, z, pot);
				}
			}
			default -> { // storeroom
				if ((a + b) % 2 == 0 && (low || a == b)) {
					if (low && (a == 1 && b == 1 || a == 4 && b == 4)) {
						p.chest(x, y, z, Direction.EAST, "umbra_storage", room ^ bu ^ ((long) bv << 20));
					} else {
						p.set(x, y, z, Blocks.BARREL.defaultBlockState());
					}
				}
			}
		}
	}

	// ------------------------------------------------------------------ habitats

	private static void habitat(Placer p, long seed, int x, int z, int u, int v, int w, int d, double h) {
		plaza(p, x, z, u, v);
		int m = 4;
		int bu = u - m;
		int bv = v - m;
		int fw = w - 2 * m;
		int fd = d - 2 * m;
		int height = 16 + (int) (h * 5) * 4;
		BlockState wallBlock = new BlockState[] {Blocks.CONCRETE.pick(DyeColor.WHITE).defaultBlockState(),
				Blocks.CONCRETE.pick(DyeColor.LIGHT_GRAY).defaultBlockState(), VaelBlocks.VAEL_PANEL.defaultBlockState(),
				Blocks.SMOOTH_SANDSTONE.defaultBlockState()}[(int) (h * 400) % 4];
		// A courtyard in the middle of the block.
		boolean court = bu >= 8 && bv >= 8 && bu < fw - 8 && bv < fd - 8;
		int e = Math.min(Math.min(bu, bv), Math.min(fw - 1 - bu, fd - 1 - bv));
		if (bu >= -1 && bv >= -1 && bu <= fw && bv <= fd && e == -1) {
			// Balconies: a slab ledge and a glass rail on every floor.
			for (int y = 4; y < height; y += 4) {
				p.set(x, DECK + y, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState());
				p.set(x, DECK + y + 1, z, Blocks.GLASS.defaultBlockState());
			}
			return;
		}
		if (e < 0) {
			return;
		}
		if (court) {
			int ce = Math.min(Math.min(bu - 8, bv - 8), Math.min(fw - 9 - bu, fd - 9 - bv));
			p.set(x, DECK, z, VaelBlocks.LUMEN_MOSS.defaultBlockState());
			if (ce == 3 && (bu + bv) % 2 == 0) {
				p.set(x, DECK + 1, z, VaelBlocks.GLOW_FROND.defaultBlockState());
			}
			return;
		}
		boolean inner = bu == 7 || bv == 7 || bu == fw - 8 || bv == fd - 8;
		boolean wall = e == 0 || (inner && e >= 7);
		int mu = fw / 2;
		for (int y = 1; y <= height; y++) {
			BlockState s;
			if (wall) {
				boolean door = y <= 2 && e == 0 && (Math.abs(bu - mu) == 0 || Math.abs(bv - fd / 2) == 0);
				int along = (bu == 0 || bu == fw - 1 || bu == 7 || bu == fw - 8) ? bv : bu;
				s = door ? Blocks.AIR.defaultBlockState() : y % 4 == 0 ? wallBlock
						: (y % 4 == 2 || y % 4 == 3) && along % 3 != 0 ? Blocks.GLASS.defaultBlockState() : wallBlock;
			} else if (bu == 2 && bv == 2) {
				s = y % 4 == 0 ? Blocks.AIR.defaultBlockState()
						: Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
			} else if (y % 4 == 0) {
				s = VaelBlocks.VAEL_FLOOR.defaultBlockState();
			} else if (y % 4 == 3 && (bu + bv) % 5 == 0) {
				s = VaelBlocks.VAEL_LIGHT.defaultBlockState();
			} else {
				if ((y % 4 == 1 || y % 4 == 2) && (bu > 3 || bv > 3) && Math.abs(bu - mu) > 0
						&& Math.abs(bv - fd / 2) > 0) {
					int w0 = fw;
					int d0 = fd;
					furnish(p, seed ^ 0x77L, x, DECK + y, z, bu, bv, y / 4, Use.HOME, (a, b) -> {
						int ee = Math.min(Math.min(a, b), Math.min(w0 - 1 - a, d0 - 1 - b));
						boolean courtyard = a >= 7 && b >= 7 && a < w0 - 7 && b < d0 - 7;
						return ee > 0 && !courtyard && a != 7 && b != 7 && a != w0 - 8 && b != d0 - 8;
					});
				}
				continue;
			}
			p.set(x, DECK + y, z, s);
		}
		if (bu == 2 && bv == 1) {
			for (int y = 1; y <= height; y++) {
				p.set(x, DECK + y, z, wallBlock);
			}
		}
		// The roof garden.
		p.set(x, DECK + height + 1, z, e == 0 ? VaelBlocks.VAEL_TRIM.defaultBlockState()
				: VaelBlocks.LUMEN_MOSS.defaultBlockState());
		if (e == 0) {
			p.set(x, DECK + height + 2, z, Blocks.GLASS.defaultBlockState());
		} else if ((bu * 7 + bv * 3) % 11 == 0) {
			p.set(x, DECK + height + 2, z, VaelBlocks.GLOW_FROND.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ parks

	private static void park(Placer p, long seed, int x, int z, int u, int v, int w, int d, int cx, int cz) {
		int mu = w / 2;
		int mv = d / 2;
		double dc = Math.hypot(u - mu, v - mv);
		BlockState ground = VaelBlocks.LUMEN_MOSS.defaultBlockState();
		// Paths: a cross and a ring.
		if (Math.abs(u - mu) <= 1 || Math.abs(v - mv) <= 1 || Math.abs(dc - 14) < 1.2) {
			ground = Blocks.POLISHED_DIORITE.defaultBlockState();
		}
		// The pond in the middle, the fountain pillar in it.
		if (dc < 7.5) {
			p.set(x, DECK - 1, z, VaelBlocks.VAEL_HULL.defaultBlockState());
			if (dc < 1) {
				for (int y = 0; y <= 6; y++) {
					p.set(x, DECK + y, z, y == 6 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
							: Blocks.PRISMARINE_BRICKS.defaultBlockState());
				}
			} else {
				p.set(x, DECK, z, dc > 6.5 ? VaelBlocks.VAEL_TRIM.defaultBlockState() : Blocks.WATER.defaultBlockState());
			}
			return;
		}
		p.set(x, DECK, z, ground);
		if (ground.is(Blocks.POLISHED_DIORITE)) {
			if (Math.abs(dc - 14) < 1.2 && (u + v) % 9 == 0) {
				lamp(p, x, z);
			}
			return;
		}
		// Glow trees on a jittered grid: a pillar trunk and a ball of flowering azalea and leaves.
		int gx = Math.floorDiv(u, 11);
		int gz = Math.floorDiv(v, 11);
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				int tx = (gx + a) * 11 + 3 + (int) (LunarTerrain.hash(seed ^ 0x51L, cx * 16 + gx + a, cz * 16 + gz + b) * 5);
				int tz = (gz + b) * 11 + 3 + (int) (LunarTerrain.hash(seed ^ 0x52L, cx * 16 + gx + a, cz * 16 + gz + b) * 5);
				if (Math.hypot(tx - mu, tz - mv) < 10 || Math.abs(tx - mu) <= 2 || Math.abs(tz - mv) <= 2) {
					continue;
				}
				int trunk = 5 + (tx + tz) % 3;
				if (u == tx && v == tz) {
					for (int y = 1; y <= trunk; y++) {
						p.set(x, DECK + y, z, Blocks.STRIPPED_CHERRY_LOG.defaultBlockState()
								.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
					}
				}
				double dd = Math.hypot(u - tx, v - tz);
				if (dd <= 3.2) {
					int cy = trunk + 1;
					int half = (int) Math.round(Math.sqrt(Math.max(0, 3.2 * 3.2 - dd * dd)) * 0.8);
					for (int y = cy - half; y <= cy + half; y++) {
						if (!(u == tx && v == tz && y <= trunk)) {
							p.set(x, DECK + y, z, ((u + y + v) % 3 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES
									: Blocks.CHERRY_LEAVES).defaultBlockState()
									.setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
						}
					}
				}
			}
		}
		if (p.get(x, DECK + 1, z).isAir() && (u * 5 + v * 3) % 7 == 0) {
			p.set(x, DECK + 1, z, VaelBlocks.GLOW_FROND.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ data centres

	private static void dataCentre(Placer p, int x, int z, int u, int v, int w, int d, double h) {
		plaza(p, x, z, u, v);
		int m = 3;
		int bu = u - m;
		int bv = v - m;
		int fw = w - 2 * m;
		int fd = d - 2 * m;
		if (bu < 0 || bv < 0 || bu >= fw || bv >= fd) {
			return;
		}
		int height = 12;
		int e = Math.min(Math.min(bu, bv), Math.min(fw - 1 - bu, fd - 1 - bv));
		for (int y = 1; y <= height; y++) {
			BlockState s;
			if (e == 0) {
				boolean door = y <= 3 && Math.abs(bu - fw / 2) <= 1;
				s = door ? Blocks.AIR.defaultBlockState() : y % 4 == 2 && (bu + bv) % 2 == 0
						? Blocks.STAINED_GLASS.pick(DyeColor.GRAY).defaultBlockState() : y == height ? VaelBlocks.VAEL_TRIM.defaultBlockState()
						: Blocks.CONCRETE.pick(DyeColor.GRAY).defaultBlockState();
			} else if (bu % 4 == 2 && bv == 2 && y == 1) {
				// At each rack row's end a locker of spares.
				p.chest(x, DECK + y, z, Direction.NORTH, "umbra_datacentre", (long) (h * 1e9) + bu);
				continue;
			} else if (bu % 4 == 2 && bv > 2 && bv < fd - 3 && y <= 4) {
				// Rows of server racks, their lights blinking blue and green.
				s = y == 4 ? Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState()
						: (bv + y) % 3 == 0 ? Blocks.STAINED_GLASS.pick(DyeColor.LIME).defaultBlockState()
						: (bv + y) % 3 == 1 ? Blocks.STAINED_GLASS.pick(DyeColor.CYAN).defaultBlockState()
						: Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState();
			} else if (y == height - 1 && bu % 5 == 2 && bv % 5 == 2) {
				s = VaelBlocks.VAEL_LIGHT.defaultBlockState();
			} else {
				continue;
			}
			p.set(x, DECK + y, z, s);
		}
		p.set(x, DECK + height, z, e == 0 ? VaelBlocks.VAEL_TRIM.defaultBlockState()
				: Blocks.CONCRETE.pick(DyeColor.GRAY).defaultBlockState());
		// Cooling units on the roof.
		if (e > 1 && bu % 6 < 3 && bv % 6 < 3) {
			p.set(x, DECK + height + 1, z, Blocks.IRON_BLOCK.defaultBlockState());
			p.set(x, DECK + height + 2, z, bu % 6 == 1 && bv % 6 == 1 ? Blocks.END_ROD.defaultBlockState()
					: Blocks.IRON_TRAPDOOR.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ landing fields

	private static void pads(Placer p, int x, int z, int u, int v, int w, int d) {
		p.set(x, DECK, z, Blocks.CONCRETE.pick(DyeColor.GRAY).defaultBlockState());
		int[][] centres = {{w / 4, d / 4}, {3 * w / 4, d / 4}, {w / 4, 3 * d / 4}, {3 * w / 4, 3 * d / 4}};
		for (int[] c : centres) {
			double dc = Math.hypot(u - c[0], v - c[1]);
			if (dc < 9.5) {
				BlockState s = dc > 8.5 ? (Math.floorMod((int) Math.toDegrees(Math.atan2(v - c[1], u - c[0])), 30) < 8
						? VaelBlocks.VAEL_LIGHT.defaultBlockState() : Blocks.CONCRETE.pick(DyeColor.YELLOW).defaultBlockState())
						: dc > 7 ? Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState()
						: (Math.abs(u - c[0]) <= 1 && Math.abs(v - c[1]) <= 4) || (Math.abs(v - c[1]) <= 1 && dc < 1.5)
						? Blocks.CONCRETE.pick(DyeColor.WHITE).defaultBlockState() : Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState();
				p.set(x, DECK, z, s);
				return;
			}
		}
		// The control tower between the pads.
		int du = Math.abs(u - w / 2);
		int dv = Math.abs(v - d / 2);
		if (du <= 2 && dv <= 2) {
			for (int y = 1; y <= 16; y++) {
				boolean wall = du == 2 || dv == 2;
				BlockState s = y >= 13 ? (wall ? Blocks.STAINED_GLASS.pick(DyeColor.LIGHT_BLUE).defaultBlockState() : null)
						: wall ? (y <= 2 && du == 0 ? null : VaelBlocks.VAEL_PANEL.defaultBlockState())
						: du == 0 && dv == 0 ? Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH)
						: du == 0 && v - d / 2 == 1 ? VaelBlocks.VAEL_HULL.defaultBlockState() : null;
				if (s != null) {
					p.set(x, DECK + y, z, s);
				}
			}
			p.set(x, DECK + 12, z, VaelBlocks.VAEL_FLOOR.defaultBlockState());
			if (du == 1 && v - d / 2 == -1) {
				p.chest(x, DECK + 1, z, Direction.SOUTH, "umbra_hangar", (long) x * 31 + z);
			}
			p.set(x, DECK + 17, z, du == 0 && dv == 0 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
					: VaelBlocks.VAEL_TRIM.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ energy yards

	private static void energy(Placer p, int x, int z, int u, int v, int w, int d) {
		p.set(x, DECK, z, (u / 3 + v / 3) % 2 == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
				: VaelBlocks.VAEL_FLOOR.defaultBlockState());
		// Pylons in a grid: a pillar, a crystal ring near the top, a crystal at the tip.
		int pu = Math.floorMod(u - 5, 12);
		int pv = Math.floorMod(v - 5, 12);
		if (pu == 0 && pv == 0) {
			for (int y = 1; y <= 22; y++) {
				p.set(x, DECK + y, z, y == 22 ? VaelBlocks.FLARE_CRYSTAL.defaultBlockState()
						: VaelBlocks.VAEL_PILLAR.defaultBlockState());
			}
		} else if (Math.max(Math.abs(pu > 6 ? pu - 12 : pu), Math.abs(pv > 6 ? pv - 12 : pv)) == 1) {
			p.set(x, DECK + 18, z, VaelBlocks.VAEL_TRIM.defaultBlockState());
			p.set(x, DECK + 1, z, Blocks.SEA_LANTERN.defaultBlockState());
		} else if ((pu == 0 || pv == 0) && (u + v) % 2 == 0) {
			// Cables between the pylons, lying in the floor, glowing.
			p.set(x, DECK, z, VaelBlocks.VAEL_LIGHT.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ market halls

	private static void market(Placer p, int x, int z, int u, int v, int w, int d, double h) {
		p.set(x, DECK, z, (u + v) % 2 == 0 ? Blocks.SMOOTH_QUARTZ.defaultBlockState()
				: Blocks.POLISHED_DIORITE.defaultBlockState());
		int m = 2;
		int bu = u - m;
		int bv = v - m;
		int fw = w - 2 * m;
		int fd = d - 2 * m;
		if (bu < 0 || bv < 0 || bu >= fw || bv >= fd) {
			return;
		}
		// A barrel vault of glass on ribs, along the longer side.
		double t = Math.sin(Math.PI * (bv + 0.5) / fd);
		int roof = 7 + (int) Math.round(9 * t);
		boolean end = bu == 0 || bu == fw - 1;
		boolean side = bv == 0 || bv == fd - 1;
		for (int y = 1; y <= roof; y++) {
			BlockState s = null;
			if (y == roof) {
				s = bu % 6 == 0 ? VaelBlocks.VAEL_TRIM.defaultBlockState() : VaelBlocks.VAEL_GLASS.defaultBlockState();
			} else if (end) {
				boolean door = y <= 4 && Math.abs(bv - fd / 2) <= 2;
				s = door ? null : bv % 4 == 0 ? VaelBlocks.VAEL_PILLAR.defaultBlockState()
						: VaelBlocks.VAEL_GLASS.defaultBlockState();
			} else if (side && y <= 6) {
				s = bu % 6 == 0 ? VaelBlocks.VAEL_PILLAR.defaultBlockState()
						: y <= 1 ? VaelBlocks.VAEL_PANEL.defaultBlockState() : VaelBlocks.VAEL_GLASS.defaultBlockState();
			}
			if (s != null) {
				p.set(x, DECK + y, z, s);
			}
		}
		// Stalls: counters and canopies in rows, lights hanging over the aisle.
		int su = Math.floorMod(bu - 3, 8);
		int sv = Math.floorMod(bv - 3, 9);
		if (!end && !side && su < 4 && sv < 4 && bv > 2 && bv < fd - 3 && bu > 2 && bu < fw - 3) {
			boolean counter = su == 0 || su == 3 || sv == 0 || sv == 3;
			if (counter && su == 1 && sv == 0) {
				// The stall's stock, behind the counter.
				p.set(x, DECK + 1, z, Blocks.BARREL.defaultBlockState());
				p.loot(x, DECK + 1, z, "umbra_market", (long) (h * 1e9) + bu * 31L + bv);
			} else if (counter) {
				p.set(x, DECK + 1, z, VaelBlocks.VAEL_PANEL.defaultBlockState());
				if ((su == 0 || su == 3) && (sv == 0 || sv == 3)) {
					p.set(x, DECK + 2, z, VaelBlocks.VAEL_PILLAR.defaultBlockState());
					p.set(x, DECK + 3, z, VaelBlocks.VAEL_PILLAR.defaultBlockState());
				}
			}
			p.set(x, DECK + 4, z, new BlockState[] {Blocks.WOOL.pick(DyeColor.RED).defaultBlockState(),
					Blocks.WOOL.pick(DyeColor.CYAN).defaultBlockState(), Blocks.WOOL.pick(DyeColor.YELLOW).defaultBlockState(),
					Blocks.WOOL.pick(DyeColor.PURPLE).defaultBlockState()}[Math.floorMod(Math.floorDiv(bu - 3, 8) + Math.floorDiv(bv - 3, 9), 4)]);
		} else if (!end && !side && bu % 8 == 7 && bv % 6 == 0) {
			p.set(x, DECK + 6, z, VaelBlocks.VAEL_LIGHT.defaultBlockState());
		}
	}

	// ------------------------------------------------------------------ people

	/** A few Vael in the city's parks and market halls, at the lot's centre when it lies in this chunk. */
	private static void people(WorldGenLevel level, long seed, int chunkX, int chunkZ) {
		int x = (chunkX << 4) + 8;
		int z = (chunkZ << 4) + 8;
		int cx = Math.floorDiv(x, CELL);
		int cz = Math.floorDiv(z, CELL);
		int ox = cx * CELL + street(cx) + (CELL - street(cx)) / 2;
		int oz = cz * CELL + street(cz) + (CELL - street(cz)) / 2;
		if (ox >> 4 != chunkX || oz >> 4 != chunkZ || !deck(seed, ox, oz)) {
			return;
		}
		Lot kind = lot(seed, cx, cz);
		int count = kind == Lot.MARKET ? 3 : kind == Lot.PARK ? 2 : kind == Lot.TOWER ? 1 : 0;
		var server = level.getLevel();
		for (int i = 0; i < count; i++) {
			var vael = hu.kriwdi.intersolarsystem.creature.Creatures.VAEL.create(server, EntitySpawnReason.STRUCTURE);
			if (vael == null) {
				return;
			}
			BlockPos at = new BlockPos(ox + 10 + i * 3, DECK + 1, oz + 10 - i * 2);
			vael.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, i * 120.0F, 0.0F);
			vael.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
			vael.setRole((int) (LunarTerrain.hash(seed ^ 0x60L, cx * 4 + i, cz) * hu.kriwdi.intersolarsystem.creature.Vael.ROLES.length));
			vael.setHomeTo(at, 20);
			vael.setPersistenceRequired();
			level.addFreshEntity(vael);
		}
	}

	/** Writes blocks without updates, remembering nothing: the city is decided column by column. */
	private record Placer(WorldGenLevel level) {
		void set(int x, int y, int z, BlockState s) {
			level.setBlock(new BlockPos(x, y, z), s, 2);
		}

		/** Loot for the container already standing here. */
		void loot(int x, int y, int z, String loot, long seed) {
			net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(seed),
					new BlockPos(x, y, z), net.minecraft.resources.ResourceKey.create(
							net.minecraft.core.registries.Registries.LOOT_TABLE,
							hu.kriwdi.intersolarsystem.core.ModIds.id("chests/" + loot)));
		}

		/** A chest filled from {@code chests/<loot>} when first opened. */
		void chest(int x, int y, int z, Direction facing, String loot, long seed) {
			BlockPos pos = new BlockPos(x, y, z);
			level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING,
					facing), 2);
			net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(seed), pos,
					net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
							hu.kriwdi.intersolarsystem.core.ModIds.id("chests/" + loot)));
		}

		BlockState get(int x, int y, int z) {
			return level.getBlockState(new BlockPos(x, y, z));
		}
	}
}
