package hu.kriwdi.intersolarsystem.content;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A deck sign's block entity: it holds nothing (the label is in the block state), it is there to be rendered. */
public class DeckSignBlockEntity extends BlockEntity {
	public DeckSignBlockEntity(BlockPos pos, BlockState state) {
		super(UrbanBlocks.DECK_SIGN_ENTITY, pos, state);
	}
}
