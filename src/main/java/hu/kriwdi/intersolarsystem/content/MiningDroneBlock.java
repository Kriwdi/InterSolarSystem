package hu.kriwdi.intersolarsystem.content;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * An old mining drone. Found broken: a repair kit puts it right, battery cells charge it (four steps each, eight at
 * most). Charged, it digs now and then (on random ticks) an ore within reach (seven blocks across, six down) and
 * puts what it dug into a container beside or under it, or sets it down on top of itself; every ore costs a step of
 * charge.
 */
public class MiningDroneBlock extends ShipFacingBlock {
	public static final BooleanProperty REPAIRED = BooleanProperty.create("repaired");
	public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 8);
	public static final int REACH = 3;
	public static final int DEPTH = 6;

	public MiningDroneBlock(Properties properties, double[]... boxes) {
		super(properties, boxes);
		registerDefaultState(defaultBlockState().setValue(REPAIRED, false).setValue(CHARGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(REPAIRED, CHARGE);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(REPAIRED) && state.getValue(CHARGE) > 0;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		dig(state, level, pos, random);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		boolean kit = stack.is(ModItems.REPAIR_KIT);
		boolean cell = stack.is(ModItems.BATTERY_CELL);
		if (!kit && !cell) {
			return stack.isEmpty() ? InteractionResult.TRY_WITH_EMPTY_HAND : InteractionResult.PASS;
		}
		if (!(player instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		if (kit) {
			if (state.getValue(REPAIRED)) {
				sp.sendOverlayMessage(Component.translatable("message.intersolarsystem.drone.already_repaired"));
				return InteractionResult.SUCCESS_SERVER;
			}
			level.setBlock(pos, state.setValue(REPAIRED, true), Block.UPDATE_ALL);
			stack.consume(1, sp);
			level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.4F);
			sp.sendOverlayMessage(Component.translatable("message.intersolarsystem.drone.repaired")
					.withStyle(ChatFormatting.GREEN));
			return InteractionResult.SUCCESS_SERVER;
		}
		if (!state.getValue(REPAIRED)) {
			sp.sendOverlayMessage(Component.translatable("message.intersolarsystem.drone.broken"));
			return InteractionResult.SUCCESS_SERVER;
		}
		int charge = state.getValue(CHARGE);
		if (charge >= 8) {
			sp.sendOverlayMessage(Component.translatable("message.intersolarsystem.drone.status", charge, 8));
			return InteractionResult.SUCCESS_SERVER;
		}
		int next = Math.min(8, charge + 4);
		level.setBlock(pos, state.setValue(CHARGE, next), Block.UPDATE_ALL);
		stack.consume(1, sp);
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.4F, 1.8F);
		sp.sendOverlayMessage(Component.translatable("message.intersolarsystem.drone.status", next, 8));
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			sp.sendOverlayMessage(state.getValue(REPAIRED)
					? Component.translatable("message.intersolarsystem.drone.status", state.getValue(CHARGE), 8)
					: Component.translatable("message.intersolarsystem.drone.broken"));
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}

	public static boolean isOre(BlockState state) {
		return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().endsWith("_ore");
	}

	/** One dig: a few tries at a random spot within reach; true if an ore was dug. Public for the smoke test. */
	public static boolean dig(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(REPAIRED) || state.getValue(CHARGE) <= 0) {
			return false;
		}
		BlockPos found = null;
		// Many tries, nearest first-ish: a random column, scanned down.
		for (int i = 0; i < 24 && found == null; i++) {
			int dx = random.nextInt(REACH * 2 + 1) - REACH;
			int dz = random.nextInt(REACH * 2 + 1) - REACH;
			for (int dy = 0; dy >= -DEPTH; dy--) {
				BlockPos p = pos.offset(dx, dy, dz);
				if (!p.equals(pos) && isOre(level.getBlockState(p))) {
					found = p;
					break;
				}
			}
		}
		if (found == null) {
			return false;
		}
		BlockState ore = level.getBlockState(found);
		var drops = Block.getDrops(ore, level, found, null);
		level.destroyBlock(found, false);
		for (ItemStack drop : drops) {
			ItemStack rest = store(level, pos, drop);
			if (!rest.isEmpty()) {
				level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, rest));
			}
		}
		level.setBlock(pos, state.setValue(CHARGE, state.getValue(CHARGE) - 1), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 0.7F);
		level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 6, 0.2, 0.1,
				0.2, 0.01);
		return true;
	}

	private static ItemStack store(ServerLevel level, BlockPos pos, ItemStack stack) {
		for (Direction d : new Direction[] {Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH,
				Direction.WEST, Direction.UP}) {
			Container c = HopperBlockEntity.getContainerAt(level, pos.relative(d));
			if (c != null) {
				stack = HopperBlockEntity.addItem(null, c, stack, d.getOpposite());
				if (stack.isEmpty()) {
					return stack;
				}
			}
		}
		return stack;
	}
}
