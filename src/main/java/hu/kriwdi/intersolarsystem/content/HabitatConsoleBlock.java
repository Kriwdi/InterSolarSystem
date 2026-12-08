package hu.kriwdi.intersolarsystem.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

import hu.kriwdi.intersolarsystem.vael.UmbraHomes;
import hu.kriwdi.intersolarsystem.vael.VaelItems;

/**
 * The console by the door of a suite on the Vael station. Free suites take a habitat key (the concierge sells them):
 * the suite becomes yours, you wake up there after a death, and its console opens and shuts the suite's door for you
 * (iron doors within a few blocks). Someone else's console tells you whose it is.
 */
public class HabitatConsoleBlock extends HorizontalDirectionalBlock {
	public static final BooleanProperty CLAIMED = BooleanProperty.create("claimed");
	private static final int DOOR_REACH = 5;

	public HabitatConsoleBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CLAIMED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, CLAIMED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		if (stack.getItem() != VaelItems.HABITAT_KEY) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		UmbraHomes homes = UmbraHomes.get(serverLevel.getServer());
		if (state.getValue(CLAIMED) || homes.owner(serverLevel, pos).isPresent()) {
			return useWithoutItem(state, level, pos, player, hit);
		}
		homes.claim(serverLevel, pos, serverPlayer);
		level.setBlock(pos, state.setValue(CLAIMED, true), Block.UPDATE_ALL);
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		BlockPos bed = pos.relative(state.getValue(FACING));
		serverPlayer.setRespawnPosition(new ServerPlayer.RespawnConfig(
				net.minecraft.world.level.storage.LevelData.RespawnData.of(level.dimension(), bed,
						state.getValue(FACING).toYRot(), 0.0F), true), false);
		level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.7F, 1.4F);
		serverPlayer.sendSystemMessage(Component.translatable("message.intersolarsystem.habitat.claimed"));
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		var owner = UmbraHomes.get(serverLevel.getServer()).owner(serverLevel, pos);
		if (owner.isEmpty()) {
			serverPlayer.sendSystemMessage(Component.translatable("message.intersolarsystem.habitat.free"));
			return InteractionResult.SUCCESS_SERVER;
		}
		if (!owner.get().uuid().equals(player.getUUID())) {
			serverPlayer.sendSystemMessage(Component.translatable("message.intersolarsystem.habitat.taken",
					owner.get().name()));
			return InteractionResult.SUCCESS_SERVER;
		}
		boolean opened = false;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-DOOR_REACH, -2, -DOOR_REACH),
				pos.offset(DOOR_REACH, 2, DOOR_REACH))) {
			BlockState s = level.getBlockState(p);
			if (s.getBlock() instanceof DoorBlock door && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)
					== DoubleBlockHalf.LOWER) {
				boolean open = !s.getValue(DoorBlock.OPEN);
				door.setOpen(player, level, s, p.immutable(), open);
				opened |= open;
			}
		}
		serverPlayer.sendSystemMessage(Component.translatable(opened ? "message.intersolarsystem.habitat.opened"
				: "message.intersolarsystem.habitat.closed"));
		return InteractionResult.SUCCESS_SERVER;
	}
}
