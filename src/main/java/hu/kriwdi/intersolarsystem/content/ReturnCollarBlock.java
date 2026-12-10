package hu.kriwdi.intersolarsystem.content;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The docking collar the mothership clamps onto a derelict it brought alongside: used, it takes you back through the
 * tube to the hangar deck.
 */
public class ReturnCollarBlock extends Block {
	public ReturnCollarBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			hu.kriwdi.intersolarsystem.spaceport.Mothership.board(sp);
			sp.sendSystemMessage(Component.translatable("voyage.intersolarsystem.collar").withStyle(ChatFormatting.GRAY));
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}
}
