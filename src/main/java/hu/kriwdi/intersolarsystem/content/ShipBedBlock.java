package hu.kriwdi.intersolarsystem.content;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The bunk and the hospital bed as real beds: two blocks long (foot and head, like a vanilla bed), slept in where the
 * world allows it (aboard the ships, in the Vael city; a sleep also sets where you wake after dying). Beds that
 * structures placed as one block before keep their one-block look ({@link #SINGLE}) and are slept in all the same.
 */
public class ShipBedBlock extends AbstractBedBlock {
	/** An old one-block bed (structures, earlier saves): no other half, never broken for the lack of one. */
	public static final BooleanProperty SINGLE = BooleanProperty.create("single");

	private final Map<Direction, VoxelShape> singleShapes = new EnumMap<>(Direction.class);
	private final Map<Direction, VoxelShape> halfShapes = new EnumMap<>(Direction.class);
	private final double[] singleBox;
	private final double height;

	public ShipBedBlock(Properties properties, double[] singleBox, double height) {
		super(properties);
		this.singleBox = singleBox;
		this.height = height;
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.FOOT)
				.setValue(OCCUPIED, false).setValue(SINGLE, true));
		for (Direction d : Direction.Plane.HORIZONTAL) {
			singleShapes.put(d, ShipFacingBlock.rotatedShape(d, singleBox));
			halfShapes.put(d, ShipFacingBlock.rotatedShape(d, new double[] {0, 0, 0, 16, height, 16}));
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SINGLE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		return state == null ? null : state.setValue(SINGLE, false);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return (state.getValue(SINGLE) ? singleShapes : halfShapes).get(state.getValue(FACING));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		if (state.getValue(SINGLE)) {
			return state;
		}
		return super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbour, random);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!state.getValue(SINGLE)) {
			return super.useWithoutItem(state, level, pos, player, hit);
		}
		// A one-block bed is its own head.
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(player instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS_SERVER;
		}
		if (state.getValue(OCCUPIED)) {
			sp.sendOverlayMessage(Component.translatable("block.minecraft.bed.occupied"));
			return InteractionResult.SUCCESS_SERVER;
		}
		sp.startSleepInBed(this, state, getBedRule(level, pos), pos).ifLeft(problem -> {
			if (problem.message() != null) {
				sp.sendOverlayMessage(problem.message());
			}
		});
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
		return EnvironmentAttributes.BED_RULE;
	}

	@Override
	protected InteractionResult destroyOnUse(BlockState state, Level level, BlockPos pos, Player player) {
		// No exploding bunks: where sleep is impossible the bed only says so.
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected void destroyOnLeave(Level level, BlockPos pos) {
	}
}
