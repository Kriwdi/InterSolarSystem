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

import hu.kriwdi.intersolarsystem.spaceport.ResearchShip;

/**
 * The research ship's controls (see {@link ResearchShip}): the hangar console that has it built and docks it, the helm
 * aboard that flies it, and the survey scanner that maps the sites around it.
 */
public class ResearchShipBlock extends ShipFacingBlock {
	public enum Role { HANGAR, HELM, SCANNER }

	private final Role role;

	public ResearchShipBlock(Properties properties, Role role, double[]... boxes) {
		super(properties, boxes);
		this.role = role;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		// Only the hangar console takes an item (the kit); the others answer the empty hand whatever is held.
		if (role != Role.HANGAR || hand != InteractionHand.MAIN_HAND || stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
			use(serverLevel, pos, serverPlayer, stack);
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
			use(serverLevel, pos, serverPlayer, ItemStack.EMPTY);
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}

	private void use(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
		switch (role) {
			case HANGAR -> ResearchShip.get(level.getServer()).hangarConsole(level, pos, player, held);
			case HELM -> ResearchShip.get(level.getServer()).helm(level, pos, player);
			case SCANNER -> ResearchShip.scan(level, pos, player);
		}
	}
}
