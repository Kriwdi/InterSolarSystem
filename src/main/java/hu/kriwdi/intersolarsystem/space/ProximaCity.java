package hu.kriwdi.intersolarsystem.space;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The people of Redwell, the city of the Seed Sower's descendants on Proxima b (template:
 * tools/worldgen/proxima_city.py): villagers on its streets, who take their trades from the workstations in the houses
 * and sleep in their beds, iron golems to keep the gates, cats, and the animals in the paddocks. Spawned once, when the
 * city is placed.
 */
public final class ProximaCity {
	public static final String CITY = "proxima_b/redwell";
	/** The city wall's radius in the template. */
	private static final int RADIUS = 128;
	private static final int VILLAGERS = 120;
	private static final int GOLEMS = 10;
	private static final int CATS = 14;

	/** The levelled ground disc round the city in the template (R_GROUND), the air cut over it (CLEAR). */
	static final int R_GROUND = 136;
	static final int CLEAR = 20;
	/**
	 * The band beyond the disc over which the ground eases back into the land round it: at least this wide, and as
	 * wide as the land rises or falls round the city (up to {@link #SLOPE_MAX}), so a city set into a mountain sits in
	 * a broad bowl instead of a shaft.
	 */
	static final int SLOPE = 40;
	static final int SLOPE_MAX = 110;

	private ProximaCity() {
	}

	/**
	 * The height to set the city at: the median of the land over its whole footprint (a grid every 17 blocks), so
	 * that as little as possible is cut away or built up.
	 */
	public static BlockPos groundLevel(ServerLevel level, int x, int z) {
		java.util.List<Integer> ys = new java.util.ArrayList<>();
		for (int dx = -R_GROUND; dx <= R_GROUND; dx += 17) {
			for (int dz = -R_GROUND; dz <= R_GROUND; dz += 17) {
				if (dx * dx + dz * dz <= R_GROUND * R_GROUND) {
					ys.add(natural(level, x + dx, z + dz));
				}
			}
		}
		java.util.Collections.sort(ys);
		return new BlockPos(x, ys.get(ys.size() / 2), z);
	}

	/** The top natural block of a column (trees, plants and water left out). */
	public static int natural(ServerLevel level, int x, int z) {
		level.getChunk(x >> 4, z >> 4);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x,
				level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
		for (; pos.getY() > level.getMinY(); pos.move(0, -1, 0)) {
			BlockState st = level.getBlockState(pos);
			if (st.is(BlockTags.DIRT) || st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.SAND)
					|| st.is(Blocks.GRAVEL) || st.is(BlockTags.TERRACOTTA) || st.is(Blocks.CLAY)
					|| st.is(Blocks.SNOW_BLOCK) || st.is(Blocks.POWDER_SNOW) || st.is(Blocks.PACKED_ICE)
					|| st.is(Blocks.BLUE_ICE) || st.is(Blocks.CALCITE) || ore(st)) {
				return pos.getY();
			}
		}
		return level.getMinY();
	}

	/** Land, trees and plants: what may be cut away or filled round the city (never the city's own blocks). */
	static boolean wild(BlockState st) {
		return st.isAir() || st.is(BlockTags.DIRT) || st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.SAND)
				|| st.is(Blocks.GRAVEL) || st.is(BlockTags.TERRACOTTA) || st.is(Blocks.CLAY) || st.is(BlockTags.LOGS)
				|| st.is(BlockTags.LEAVES) || st.is(BlockTags.REPLACEABLE) || st.is(Blocks.SNOW_BLOCK)
				|| st.is(Blocks.WATER) || st.is(Blocks.ICE) || st.is(BlockTags.FLOWERS) || st.is(Blocks.SUGAR_CANE)
				|| st.is(Blocks.CACTUS) || st.is(Blocks.PUMPKIN) || st.is(Blocks.MELON) || st.is(Blocks.BAMBOO)
				|| st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.MUD) || mountain(st);
	}

	/** Ore of any kind (the mountains are full of it: left behind, it hangs in the air after the cut). */
	public static boolean ore(BlockState st) {
		String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
		return path.endsWith("_ore") || path.startsWith("infested_");
	}

	/** What else the land is made of in high and wild country: peaks, caves opened by the cut, their plants. */
	static boolean mountain(BlockState st) {
		if (ore(st)) {
			return true;
		}
		net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock());
		return id.getNamespace().equals("minecraft") && MOUNTAIN.contains(id.getPath());
	}

	private static final java.util.Set<String> MOUNTAIN = java.util.Set.of("calcite", "powder_snow", "packed_ice",
			"blue_ice", "snow", "dripstone_block", "pointed_dripstone", "amethyst_block", "budding_amethyst",
			"small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud", "amethyst_cluster", "smooth_basalt",
			"raw_iron_block", "raw_copper_block", "moss_carpet", "azalea", "flowering_azalea", "cave_vines",
			"cave_vines_plant", "big_dripleaf", "big_dripleaf_stem", "small_dripleaf", "hanging_roots", "spore_blossom",
			"glow_lichen", "cobweb", "sweet_berry_bush", "bee_nest", "brown_mushroom_block", "red_mushroom_block",
			"mushroom_stem", "lava", "rooted_dirt", "sculk", "sculk_vein", "pale_moss_block", "pale_moss_carpet",
			"pale_hanging_moss", "firefly_bush", "bush", "leaf_litter", "cactus_flower", "short_dry_grass",
			"tall_dry_grass", "wildflowers", "pink_petals");

	/**
	 * Sets the city into the land: under its ground disc the hollows are filled with stone down to the land, over it
	 * the hills (and trees) above the cut are taken away, and over a band round it the land eases from the city's
	 * level back to its own (smoothstep), so it sits neither on a plinth nor in a pit. {@code origin} is the
	 * template's centre at its grass level.
	 */
	public static void blend(ServerLevel level, BlockPos origin) {
		int oy = origin.getY();
		// How far the land round the city strays from its level: the band is that wide (at least SLOPE).
		int stray = 0;
		for (int i = 0; i < 32; i++) {
			double a = i * Math.PI / 16;
			for (int k = 1; k <= 3; k++) {
				int rr = R_GROUND + k * SLOPE_MAX / 3;
				int lx = origin.getX() + (int) Math.round(Math.cos(a) * rr);
				int lz = origin.getZ() + (int) Math.round(Math.sin(a) * rr);
				stray = Math.max(stray, Math.abs(natural(level, lx, lz) - oy));
			}
		}
		int slope = Math.max(SLOPE, Math.min(SLOPE_MAX, stray));
		int outer = R_GROUND + slope;
		// Every chunk round the work fully generated first: a neighbour still to decorate would later plant its trees
		// (with the dirt under them) on the land as it stood before the cut, left hanging in the air.
		for (int cx = (origin.getX() - outer - 32) >> 4; cx <= (origin.getX() + outer + 32) >> 4; cx++) {
			for (int cz = (origin.getZ() - outer - 32) >> 4; cz <= (origin.getZ() + outer + 32) >> 4; cz++) {
				level.getChunk(cx, cz);
			}
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState stone = Blocks.STONE.defaultBlockState();
		BlockState dirt = Blocks.DIRT.defaultBlockState();
		BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		int flags = net.minecraft.world.level.block.Block.UPDATE_CLIENTS;
		for (int dx = -outer; dx <= outer; dx++) {
			for (int dz = -outer; dz <= outer; dz++) {
				double r = Math.sqrt(dx * dx + dz * dz);
				if (r > outer) {
					continue;
				}
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				level.getChunk(x >> 4, z >> 4);
				int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
				if (r <= R_GROUND) {
					// Over the cut: the land (and trees) still standing above it.
					for (int y = oy + CLEAR + 1; y <= top; y++) {
						pos.set(x, y, z);
						BlockState st = level.getBlockState(pos);
						if (!st.isAir() && wild(st)) {
							level.setBlock(pos, air, flags);
						}
					}
					// Under the template's 7 layers: fill hollows down to the land.
					for (int y = oy - 8; y > oy - 80 && y > level.getMinY(); y--) {
						pos.set(x, y, z);
						BlockState st = level.getBlockState(pos);
						if (!st.isAir() && !st.canBeReplaced() && !st.is(Blocks.WATER)) {
							break;
						}
						level.setBlock(pos, stone, flags);
					}
					continue;
				}
				// The band: from the city's level at the disc's edge back to the land's own height.
				int land = natural(level, x, z);
				double t = (r - R_GROUND) / slope;
				double ease = t * t * (3 - 2 * t);
				int target = (int) Math.round(oy + (land - oy) * ease);
				if (target == land) {
					continue;
				}
				for (int y = Math.max(target + 1, level.getMinY()); y <= Math.max(top, land); y++) {
					pos.set(x, y, z);
					if (wild(level.getBlockState(pos))) {
						level.setBlock(pos, air, flags);
					}
				}
				for (int y = Math.min(land, target - 4); y <= target; y++) {
					pos.set(x, y, z);
					BlockState st = level.getBlockState(pos);
					if (wild(st)) {
						level.setBlock(pos, y == target ? grass : y >= target - 3 ? dirt : stone, flags);
					}
				}
			}
		}
	}

	/** {@code origin}: where the template's centre (the Landing Square) was placed, at ground level. */
	public static void populate(ServerLevel level, BlockPos origin) {
		RandomSource random = RandomSource.create(level.getSeed() ^ 0x5EED5L);
		spawn(level, origin, random, net.minecraft.world.entity.EntityTypes.VILLAGER, VILLAGERS);
		spawn(level, origin, random, net.minecraft.world.entity.EntityTypes.IRON_GOLEM, GOLEMS);
		spawn(level, origin, random, net.minecraft.world.entity.EntityTypes.CAT, CATS);
		// The three paddocks south-east of the circle (PADDOCKS in the template's script).
		penned(level, origin.offset(38, 1, 90), random, net.minecraft.world.entity.EntityTypes.COW, 5);
		penned(level, origin.offset(38, 1, 94), random, net.minecraft.world.entity.EntityTypes.CHICKEN, 6);
		penned(level, origin.offset(57, 1, 90), random, net.minecraft.world.entity.EntityTypes.PIG, 4);
		penned(level, origin.offset(57, 1, 94), random, net.minecraft.world.entity.EntityTypes.HORSE, 2);
		penned(level, origin.offset(89, 1, 51), random, net.minecraft.world.entity.EntityTypes.SHEEP, 6);
	}

	private static void spawn(ServerLevel level, BlockPos origin, RandomSource random, EntityType<? extends Mob> type,
			int count) {
		int placed = 0;
		for (int tries = 0; tries < count * 40 && placed < count; tries++) {
			double a = random.nextDouble() * Math.PI * 2;
			double r = 28 + random.nextDouble() * (RADIUS - 36);
			BlockPos ground = origin.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
			if (!street(level.getBlockState(ground)) || !level.getBlockState(ground.above()).isAir()
					|| !level.getBlockState(ground.above(2)).isAir()) {
				continue;
			}
			if (add(level, ground.above(), random, type)) {
				placed++;
			}
		}
	}

	private static void penned(ServerLevel level, BlockPos at, RandomSource random, EntityType<? extends Mob> type,
			int count) {
		for (int i = 0; i < count; i++) {
			add(level, at.offset(random.nextInt(5) - 2, 0, random.nextInt(3) - 1), random, type);
		}
	}

	private static boolean add(ServerLevel level, BlockPos at, RandomSource random, EntityType<? extends Mob> type) {
		Mob mob = type.create(level, EntitySpawnReason.STRUCTURE);
		if (mob == null) {
			return false;
		}
		mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
		mob.setPersistenceRequired();
		return level.addFreshEntity(mob);
	}

	private static boolean street(BlockState s) {
		return s.is(Blocks.STONE_BRICKS) || s.is(Blocks.POLISHED_ANDESITE) || s.is(Blocks.DIRT_PATH)
				|| s.is(Blocks.COBBLESTONE) || s.is(Blocks.MOSSY_COBBLESTONE) || s.is(Blocks.ANDESITE)
				|| s.is(Blocks.PACKED_MUD);
	}
}
