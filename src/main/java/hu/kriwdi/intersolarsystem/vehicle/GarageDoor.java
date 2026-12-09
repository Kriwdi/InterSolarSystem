package hu.kriwdi.intersolarsystem.vehicle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A roller garage door: build a wall of them (as wide and tall as the garage), click any one or power it with
 * redstone, and the whole door rolls up into its drum (open: no collision, only a thin drum strip shows at the top)
 * or down again. A door is every door block connected to the clicked one in its plane, up to {@link #MAX} blocks.
 */
public class GarageDoor extends HorizontalDirectionalBlock {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	/** The top course of the door: where the drum shows when it is rolled up. */
	public static final BooleanProperty TOP = BooleanProperty.create("top");
	static final int MAX = 96;
	private static final VoxelShape NS = Block.box(0, 0, 6.5, 16, 16, 9.5);
	private static final VoxelShape EW = Block.box(6.5, 0, 0, 9.5, 16, 16);
	private static final VoxelShape NS_OPEN = Block.box(0, 14, 6.5, 16, 16, 9.5);
	private static final VoxelShape EW_OPEN = Block.box(6.5, 14, 0, 9.5, 16, 16);

	public GarageDoor(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false)
				.setValue(POWERED, false).setValue(TOP, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, OPEN, POWERED, TOP);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
		// A door built upwards keeps its direction and state, so the wall reads as one door.
		Direction facing = below.getBlock() instanceof GarageDoor ? below.getValue(FACING)
				: context.getHorizontalDirection().getOpposite();
		boolean open = below.getBlock() instanceof GarageDoor && below.getValue(OPEN);
		return defaultBlockState().setValue(FACING, facing).setValue(OPEN, open)
				.setValue(TOP, !(context.getLevel().getBlockState(context.getClickedPos().above()).getBlock()
						instanceof GarageDoor));
	}

	@Override
	protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
			net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
			BlockState neighbourState, net.minecraft.util.RandomSource random) {
		if (direction == Direction.UP) {
			return state.setValue(TOP, !(neighbourState.getBlock() instanceof GarageDoor));
		}
		return state;
	}

	private static boolean ns(BlockState state) {
		return state.getValue(FACING).getAxis() == Direction.Axis.Z;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (state.getValue(OPEN)) {
			// Only the top course shows the drum; the rest of an open door is out of the way.
			return !state.getValue(TOP) ? Shapes.empty() : ns(state) ? NS_OPEN : EW_OPEN;
		}
		return ns(state) ? NS : EW;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(OPEN) ? Shapes.empty() : getShape(state, level, pos, context);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (level instanceof ServerLevel server) {
			set(server, pos, !state.getValue(OPEN));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation,
			boolean movedByPiston) {
		if (!(level instanceof ServerLevel server)) {
			return;
		}
		boolean powered = level.hasNeighborSignal(pos);
		if (powered != state.getValue(POWERED)) {
			level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
			if (powered != state.getValue(OPEN)) {
				set(server, pos, powered);
			}
		}
	}

	/** The connected door blocks in the plane of the door at {@code start}. */
	static List<BlockPos> door(Level level, BlockPos start) {
		BlockState first = level.getBlockState(start);
		Direction.Axis along = ns(first) ? Direction.Axis.X : Direction.Axis.Z;
		List<BlockPos> found = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(start);
		seen.add(start);
		while (!queue.isEmpty() && found.size() < MAX) {
			BlockPos p = queue.poll();
			BlockState s = level.getBlockState(p);
			if (!(s.getBlock() instanceof GarageDoor) || ns(s) != ns(first)) {
				continue;
			}
			found.add(p);
			for (BlockPos n : new BlockPos[] {p.above(), p.below(), p.relative(along, 1), p.relative(along, -1)}) {
				if (seen.add(n)) {
					queue.add(n);
				}
			}
		}
		return found;
	}

	private static void set(ServerLevel level, BlockPos at, boolean open) {
		List<BlockPos> door = door(level, at);
		for (BlockPos p : door) {
			BlockState s = level.getBlockState(p);
			if (s.getValue(OPEN) != open) {
				level.setBlock(p, s.setValue(OPEN, open), Block.UPDATE_ALL);
			}
		}
		level.playSound(null, at, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS,
				1.0F, 0.6F);
		level.playSound(null, at, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, 0.5F);
	}
}
