package hu.kriwdi.intersolarsystem.content;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Vael's building blocks (their station round Umbra and their outposts on Proxima c and d), the lumen soil and
 * moss of their gardens with the glow fronds that grow there, the habitat console of their suites, and the two
 * resources they buy from the Proxima worlds: flare crystal (Proxima d) and cryo pearl ice (Proxima c). Assets:
 * tools/art/make_vael_assets.py.
 */
public final class VaelBlocks {
	public static final Block VAEL_HULL = metal("vael_hull", 0);
	public static final Block VAEL_PANEL = metal("vael_panel", 0);
	public static final Block VAEL_TRIM = metal("vael_trim", 7);
	public static final Block VAEL_LIGHT = ModBlocks.registerExternal("vael_light", Block::new,
			BlockBehaviour.Properties.of().strength(1.5F, 6.0F).sound(SoundType.GLASS).lightLevel(s -> 15));
	public static final Block VAEL_FLOOR = metal("vael_floor", 0);
	public static final Block VAEL_GLASS = ModBlocks.registerExternal("vael_glass", TransparentBlock::new,
			BlockBehaviour.Properties.of().strength(1.5F, 12.0F).sound(SoundType.GLASS).noOcclusion()
					.isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false)
					.isSuffocating((s, l, p) -> false));
	public static final Block VAEL_PILLAR = ModBlocks.registerExternal("vael_pillar", RotatedPillarBlock::new,
			BlockBehaviour.Properties.of().strength(3.0F, 12.0F).sound(SoundType.NETHERITE_BLOCK)
					.requiresCorrectToolForDrops());
	public static final Block LUMEN_SOIL = ModBlocks.registerExternal("lumen_soil", Block::new,
			BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.ROOTED_DIRT).lightLevel(s -> 4));
	public static final Block LUMEN_MOSS = ModBlocks.registerExternal("lumen_moss", Block::new,
			BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.MOSS).lightLevel(s -> 6));
	public static final Block GLOW_FROND = ModBlocks.registerExternal("glow_frond", GlowFrondBlock::new,
			BlockBehaviour.Properties.of().instabreak().noCollision().sound(SoundType.GRASS).lightLevel(s -> 10)
					.offsetType(BlockBehaviour.OffsetType.XZ));
	public static final Block FLARE_CRYSTAL = ModBlocks.registerExternal("flare_crystal", Block::new,
			BlockBehaviour.Properties.of().strength(2.0F, 6.0F).sound(SoundType.AMETHYST).lightLevel(s -> 8)
					.requiresCorrectToolForDrops());
	public static final Block CRYO_PEARL_ICE = ModBlocks.registerExternal("cryo_pearl_ice", Block::new,
			BlockBehaviour.Properties.of().strength(1.6F, 3.0F).sound(SoundType.GLASS).friction(0.98F)
					.requiresCorrectToolForDrops());
	public static final Block HABITAT_CONSOLE = ModBlocks.registerExternal("habitat_console", HabitatConsoleBlock::new,
			BlockBehaviour.Properties.of().strength(3.0F, 1200.0F).sound(SoundType.METAL).lightLevel(s -> 5));

	private VaelBlocks() {
	}

	private static Block metal(String name, int light) {
		return ModBlocks.registerExternal(name, Block::new, BlockBehaviour.Properties.of().strength(3.0F, 12.0F)
				.sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().lightLevel(s -> light));
	}

	public static void initialize() {
	}
}
