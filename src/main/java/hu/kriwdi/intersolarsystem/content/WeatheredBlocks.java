package hu.kriwdi.intersolarsystem.content;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Worn variants of the materials the structures are built of (tools/art/make_weathering_assets.py): the processor
 * lists earth_weathering and space_wear mix them in when a structure is placed, so a wall is not one texture.
 */
public final class WeatheredBlocks {
	private WeatheredBlocks() {
	}

	private static BlockBehaviour.Properties concrete(MapColor colour) {
		return BlockBehaviour.Properties.of().mapColor(colour).strength(1.5F, 6.0F).sound(SoundType.STONE);
	}

	public static final Block WEATHERED_CONCRETE = ModBlocks.registerExternal("weathered_concrete", Block::new,
			concrete(MapColor.COLOR_LIGHT_GRAY));
	public static final Block STREAKED_CONCRETE = ModBlocks.registerExternal("streaked_concrete", Block::new,
			concrete(MapColor.COLOR_LIGHT_GRAY));
	public static final Block WORN_GRAY_CONCRETE = ModBlocks.registerExternal("worn_gray_concrete", Block::new,
			concrete(MapColor.COLOR_GRAY));
	public static final Block STAINED_WHITE_CONCRETE = ModBlocks.registerExternal("stained_white_concrete",
			Block::new, concrete(MapColor.SNOW));
	public static final Block WEATHERED_BRICKS = ModBlocks.registerExternal("weathered_bricks", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.8F, 6.0F).sound(SoundType.STONE));
	public static final Block ROTTEN_PLANKS = ModBlocks.registerExternal("rotten_planks", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2F, 2.0F).sound(SoundType.WOOD)
					.ignitedByLava());
	public static final Block DUSTY_GLASS = ModBlocks.registerExternal("dusty_glass", TransparentBlock::new,
			BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.GLASS).noOcclusion()
					.isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
					.isSuffocating((s, l, p) -> false));
	public static final Block SCORCHED_HULL = ModBlocks.registerExternal("scorched_hull", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 8.0F).sound(SoundType.METAL));

	public static void initialize() {
	}

	/** Smoke test: both processor lists load, and the Moon's Ark colony came out with some of its hull scorched. */
	public static void check(net.minecraft.server.MinecraftServer server, org.slf4j.Logger log) {
		var lists = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.PROCESSOR_LIST);
		int earth = lists.get(hu.kriwdi.intersolarsystem.core.ModIds.id("earth_weathering")).map(h -> h.value().list()
				.size()).orElse(0);
		int space = lists.get(hu.kriwdi.intersolarsystem.core.ModIds.id("space_wear")).map(h -> h.value().list()
				.size()).orElse(0);
		var at = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get("moon/ark1_colony");
		var moon = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON);
		int hull = 0;
		int scorched = 0;
		if (at != null && moon != null) {
			for (var p : net.minecraft.core.BlockPos.betweenClosed(at.offset(-70, -12, -70), at.offset(70, 36, 70))) {
				var st = moon.getBlockState(p);
				hull += st.is(ModBlocks.STATION_HULL) ? 1 : 0;
				scorched += st.is(SCORCHED_HULL) ? 1 : 0;
			}
		}
		double share = hull + scorched == 0 ? 0 : (double) scorched / (hull + scorched);
		if (earth == 0 || space == 0 || at == null || share < 0.05 || share > 0.2) {
			log.error("[SMOKETEST-FAIL] weathering: lists {}/{} ark {} hull {} scorched {}", earth, space, at, hull,
					scorched);
		} else {
			log.info("[SMOKETEST] weathering OK: processor lists earth {} / space {}, Ark colony hull {} plates, {}% "
					+ "scorched", earth, space, hull + scorched, Math.round(share * 100));
		}
	}
}
