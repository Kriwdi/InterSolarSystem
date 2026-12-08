package hu.kriwdi.intersolarsystem.worldgen;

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
 * The icy fields beyond Neptune, one chunk at a time: the Kuiper belt (red, frosted bodies, now and then two lobes
 * resting against each other like Arrokoth) and the Oort cloud (rare comet nuclei, a black crust over amorphous ice
 * and a core of primordial ice). One chunk in {@code rarity} holds a body; each stays within {@link #MAX_RADIUS} of a
 * centre inside its chunk, so it never reaches past the neighbours.
 */
public record IcyFieldFeature(BlockState crust, BlockState body, BlockState core, BlockState frost, int rarity,
		int minRadius, int maxRadius, float binaryChance) implements Feature {
	public static final MapCodec<IcyFieldFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BlockState.CODEC.fieldOf("crust").forGetter(IcyFieldFeature::crust),
			BlockState.CODEC.fieldOf("body").forGetter(IcyFieldFeature::body),
			BlockState.CODEC.fieldOf("core").forGetter(IcyFieldFeature::core),
			BlockState.CODEC.fieldOf("frost").forGetter(IcyFieldFeature::frost),
			Codec.intRange(1, 100).fieldOf("rarity").forGetter(IcyFieldFeature::rarity),
			Codec.intRange(1, 7).fieldOf("min_radius").forGetter(IcyFieldFeature::minRadius),
			Codec.intRange(1, 7).fieldOf("max_radius").forGetter(IcyFieldFeature::maxRadius),
			Codec.floatRange(0.0F, 1.0F).optionalFieldOf("binary_chance", 0.0F).forGetter(IcyFieldFeature::binaryChance)
	).apply(instance, IcyFieldFeature::new));
	public static final int MAX_RADIUS = 7;

	@Override
	public MapCodec<? extends Feature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		if (random.nextInt(rarity) != 0) {
			return false;
		}
		int baseX = origin.getX() & ~15;
		int baseZ = origin.getZ() & ~15;
		int cx = baseX + 4 + random.nextInt(8);
		int cz = baseZ + 4 + random.nextInt(8);
		int cy = level.getMinY() + 30 + random.nextInt(Math.max(1, level.getHeight() - 60));
		double r = minRadius + random.nextDouble() * (maxRadius - minRadius);
		if (random.nextFloat() < binaryChance) {
			// Two lobes touching: a big one and a smaller one beside it, along a random axis.
			double small = Math.max(minRadius, r * 0.65);
			double big = Math.min(r, MAX_RADIUS - small);
			big = Math.max(big, minRadius);
			int ax = random.nextBoolean() ? 1 : 0;
			int off = (int) Math.round((big + small) / 2.0);
			lobe(level, random, cx - ax * off / 2, cy, cz - (1 - ax) * off / 2, big);
			lobe(level, random, cx + ax * (off - off / 2), cy, cz + (1 - ax) * (off - off / 2), small);
		} else {
			lobe(level, random, cx, cy, cz, r);
		}
		return true;
	}

	private void lobe(WorldGenLevel level, RandomSource random, int cx, int cy, int cz, double r) {
		double ry = r * (0.7 + random.nextDouble() * 0.3);
		double rz = r * (0.8 + random.nextDouble() * 0.3);
		double phase = random.nextDouble() * 6.28;
		int reach = (int) Math.ceil(Math.max(r, Math.max(ry, rz)));
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dy = -reach; dy <= reach; dy++) {
				for (int dz = -reach; dz <= reach; dz++) {
					double lump = 1.0 + 0.15 * Math.sin(dx * 0.8 + phase) * Math.cos(dz * 0.7 + phase) * Math.sin(dy + phase);
					double d = (dx * dx) / (r * r) + (dy * dy) / (ry * ry) + (dz * dz) / (rz * rz);
					if (d > lump) {
						continue;
					}
					BlockState state;
					if (d < 0.25 && random.nextInt(3) != 0) {
						state = core;
					} else if (d > lump * 0.72) {
						// The outer shell; frost on the sun-facing top.
						state = dy > ry * 0.55 && random.nextInt(3) == 0 ? frost : crust;
					} else {
						state = body;
					}
					pos.set(cx + dx, cy + dy, cz + dz);
					level.setBlock(pos, state, 2);
				}
			}
		}
	}
}
