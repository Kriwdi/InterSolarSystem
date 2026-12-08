package hu.kriwdi.intersolarsystem.content;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import hu.kriwdi.intersolarsystem.spaceport.SpaceCrane;

/**
 * The mothership's add-on controls (see {@link SpaceCrane}): the space crane console in the hangar, which takes the
 * materials and builds the modules on the hull, and the observatory telescope in the dome.
 */
public class SpaceCraneBlock extends ShipFacingBlock {
	public enum Role { CRANE, TELESCOPE }

	private final Role role;

	public SpaceCraneBlock(Properties properties, Role role, double[]... boxes) {
		super(properties, boxes);
		this.role = role;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		if (role != Role.CRANE || hand != InteractionHand.MAIN_HAND || stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
			SpaceCrane.get(serverLevel.getServer()).console(serverLevel, pos, serverPlayer, stack);
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
			if (role == Role.CRANE) {
				SpaceCrane.get(serverLevel.getServer()).console(serverLevel, pos, serverPlayer, ItemStack.EMPTY);
			} else {
				SpaceCrane.telescope(serverLevel, pos, serverPlayer);
			}
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}
}
