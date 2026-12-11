package hu.kriwdi.intersolarsystem.content;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The ship status wall: a screen three blocks wide and two high, hung on a wall (the block is its middle-bottom
 * cell). Aboard the mothership it shows where the ship is or where it is bound, the time left and the leg's progress,
 * each system's state and the open fault with what clears it, the drive and the modules; refreshed every two seconds.
 * Elsewhere it shows a "no link" screen.
 */
public class StatusDisplayBlock extends ShipFacingBlock implements EntityBlock {
	public StatusDisplayBlock(Properties properties) {
		super(properties, new double[] {0, 0, 14, 16, 16, 16});
	}

	/** Clicked: the full diagnostics panel (aboard the mothership), or what the screen is for. */
	@Override
	protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
			net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
		if (level instanceof net.minecraft.server.level.ServerLevel server
				&& player instanceof net.minecraft.server.level.ServerPlayer sp) {
			if (server.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP)) {
				hu.kriwdi.intersolarsystem.spaceport.Mothership.get(server.getServer()).diagnose(server, sp);
			} else {
				sp.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
						"status_display.intersolarsystem.no_link"));
			}
		}
		return net.minecraft.world.InteractionResult.SUCCESS;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new StatusDisplayBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide() || type != UrbanBlocks.STATUS_DISPLAY_ENTITY) {
			return null;
		}
		return (l, pos, st, be) -> ((StatusDisplayBlockEntity) be).serverTick(l);
	}
}
