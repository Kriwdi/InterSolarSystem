package hu.kriwdi.intersolarsystem.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;

import hu.kriwdi.intersolarsystem.content.ModBlocks;

/**
 * A weather station: barometer, anemometer and a radio receiver for the old satellite feeds that still work. Right
 * click for the forecast: the front out there now and the next one, to the minute.
 */
public final class WeatherStation extends Block {
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

	public static final Block BLOCK = ModBlocks.registerExternal("weather_station", WeatherStation::new,
			BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 3)
					.requiresCorrectToolForDrops());

	public WeatherStation(BlockBehaviour.Properties properties) {
		super(properties);
	}

	public static void initialize() {
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			if (!level.dimension().equals(Level.OVERWORLD)) {
				sp.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
						"weather.intersolarsystem.forecast.no_feed"));
			} else {
				sp.sendSystemMessage(EarthWeather.forecast(sp.level().getServer()));
			}
			level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6F, 1.3F);
		}
		return InteractionResult.SUCCESS;
	}
}
