package hu.kriwdi.intersolarsystem.content;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Spray paint on a wall, floor or ceiling: no block of its own to speak of, a picture lying on the face it was
 * sprayed on ({@link GraffitiBlockEntity}, drawn by the client). It flakes off with the surface under it.
 */
public class GraffitiBlock extends Block implements EntityBlock {
	/** The way the picture faces (away from the surface it is on). */
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

	static {
		SHAPES.put(Direction.NORTH, Block.box(0, 0, 15, 16, 16, 16));
		SHAPES.put(Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 1));
		SHAPES.put(Direction.EAST, Block.box(0, 0, 0, 1, 16, 16));
		SHAPES.put(Direction.WEST, Block.box(15, 0, 0, 16, 16, 16));
		SHAPES.put(Direction.UP, Block.box(0, 0, 0, 16, 1, 16));
		SHAPES.put(Direction.DOWN, Block.box(0, 15, 0, 16, 16, 16));
	}

	public GraffitiBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES.get(state.getValue(FACING));
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	/** Whether the surface a picture facing {@code facing} at {@code pos} would be sprayed on is solid there. */
	public static boolean surface(LevelReader level, BlockPos pos, Direction facing) {
		BlockPos behind = pos.relative(facing.getOpposite());
		return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return surface(level, pos, state.getValue(FACING));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		return direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)
				? Blocks.AIR.defaultBlockState() : state;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new GraffitiBlockEntity(pos, state);
	}
}
