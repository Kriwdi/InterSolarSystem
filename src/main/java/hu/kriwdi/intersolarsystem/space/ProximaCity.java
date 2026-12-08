package hu.kriwdi.intersolarsystem.space;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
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

	private ProximaCity() {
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
