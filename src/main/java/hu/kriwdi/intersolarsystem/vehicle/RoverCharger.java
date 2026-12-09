package hu.kriwdi.intersolarsystem.vehicle;

import net.minecraft.server.level.ServerLevel;
import hu.kriwdi.intersolarsystem.salvage.Machines;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import hu.kriwdi.intersolarsystem.content.ModBlocks;

/**
 * The rover charging station: a post with a cable and a plug. A rover parked within {@link #REACH} blocks charges
 * fully in three minutes, as long as its power grid gives it 3 kW. Right click: the state of charge of the rovers in reach.
 */
public class RoverCharger extends HorizontalDirectionalBlock {
	public static final int REACH = 4;
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

	public static final Block CHARGER = ModBlocks.registerExternal("rover_charger", RoverCharger::new,
			BlockBehaviour.Properties.of().strength(2.5F, 6.0F).sound(SoundType.METAL)
					.lightLevel(s -> 6).noOcclusion());
	public static final Block GARAGE_DOOR = ModBlocks.registerExternal("garage_door", GarageDoor::new,
			BlockBehaviour.Properties.of().strength(3.0F, 8.0F).sound(SoundType.METAL).noOcclusion());

	public RoverCharger(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	static void initialize() {
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			Machines.enlist((ServerLevel) level, pos);
			if (!Machines.powered((ServerLevel) level, pos) && demand((ServerLevel) level, pos) > 0.0F) {
				sp.sendOverlayMessage(Component.translatable("rover.intersolarsystem.charger.no_power")
						.withStyle(ChatFormatting.GOLD));
				return InteractionResult.SUCCESS;
			}
			List<Rover> rovers = level.getEntitiesOfClass(Rover.class, new AABB(pos).inflate(REACH));
			if (rovers.isEmpty()) {
				sp.sendOverlayMessage(Component.translatable("rover.intersolarsystem.charger.none", REACH));
			} else {
				for (Rover rover : rovers) {
					sp.sendOverlayMessage(Component.translatable("rover.intersolarsystem.charger.state",
							rover.getName(), Math.round(rover.charge() * 100)).withStyle(ChatFormatting.AQUA));
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	/**
	 * How much a powered charging station within reach of a rover's position gives (0..1 of its full rate): it draws
	 * {@link #KW} from its power grid (cable, solar panels, an RTG, a battery bank or a generator).
	 */
	static float near(Level level, BlockPos at) {
		if (!(level instanceof ServerLevel server)) {
			return 0.0F;
		}
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		float best = 0.0F;
		for (int dx = -REACH; dx <= REACH; dx++) {
			for (int dz = -REACH; dz <= REACH; dz++) {
				for (int dy = -1; dy <= 2; dy++) {
					p.set(at.getX() + dx, at.getY() + dy, at.getZ() + dz);
					if (level.getBlockState(p).is(CHARGER)) {
						BlockPos found = p.immutable();
						Machines.enlist(server, found);
						best = Math.max(best, Machines.supplied(server, found));
					}
				}
			}
		}
		return best;
	}

	/** A station's draw while a rover in reach needs charge. */
	public static final float KW = 3.0F;

	public static float demand(ServerLevel level, BlockPos pos) {
		for (Rover r : level.getEntitiesOfClass(Rover.class, new AABB(pos).inflate(REACH))) {
			if (r.charge() < 0.999F) {
				return KW;
			}
		}
		return 0.0F;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
		if (level instanceof ServerLevel server) {
			Machines.enlist(server, pos);
		}
	}
}
