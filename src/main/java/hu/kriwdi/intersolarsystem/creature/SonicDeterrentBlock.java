package hu.kriwdi.intersolarsystem.creature;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;

/**
 * The sonic deterrent: a resonator crystal in a horn of plating, set by a base or a landed ship. Charged, it sends a
 * pulse every two seconds at the pitch the giants cannot bear: within {@link #RADIUS} blocks they turn and go, and
 * none of them (nor the eels and gliders) is born within {@link #QUIET} blocks while it sings. A resonator crystal
 * is six steps of charge, a choir pearl twelve; a step lasts about five minutes.
 */
public class SonicDeterrentBlock extends ShipFacingBlock {
	public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 12);
	public static final double RADIUS = 48;
	public static final double QUIET = 64;
	public static final int PERIOD = 40;
	/** Average pulses per step of charge (40 ticks each: about five minutes). */
	public static final int PULSES_PER_STEP = 150;

	/** The deterrents singing now, per dimension, with the game time of their last pulse (see {@link #near}). */
	private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> ACTIVE = new HashMap<>();

	public SonicDeterrentBlock(Properties properties) {
		super(properties, new double[] {3, 0, 3, 13, 14, 13});
		registerDefaultState(defaultBlockState().setValue(CHARGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(CHARGE);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide()) {
			level.scheduleTick(pos, this, PERIOD);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.scheduleTick(pos, this, PERIOD);
		int charge = state.getValue(CHARGE);
		Map<BlockPos, Long> here = ACTIVE.computeIfAbsent(level.dimension(), k -> new HashMap<>());
		if (charge <= 0) {
			here.remove(pos);
			return;
		}
		here.put(pos.immutable(), level.getGameTime());
		Vec3 at = Vec3.atCenterOf(pos);
		Giant.scare(level, at, RADIUS, 200);
		level.sendParticles(ParticleTypes.NOTE, at.x, at.y + 0.7, at.z, 1, 0.1, 0.1, 0.1, 0.4);
		if (random.nextInt(3) == 0) {
			level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.5F, 0.5F);
		}
		if (random.nextInt(PULSES_PER_STEP) == 0) {
			level.setBlock(pos, state.setValue(CHARGE, charge - 1), Block.UPDATE_ALL);
			if (charge == 1) {
				level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.7F);
				here.remove(pos);
			}
		}
	}

	/** Whether a charged deterrent sang within the last few pulses within {@link #QUIET} of {@code pos}. */
	public static boolean near(ServerLevel level, BlockPos pos) {
		Map<BlockPos, Long> here = ACTIVE.get(level.dimension());
		if (here == null || here.isEmpty()) {
			return false;
		}
		long now = level.getGameTime();
		here.values().removeIf(t -> now - t > PERIOD * 4L);
		for (BlockPos p : here.keySet()) {
			if (p.distSqr(pos) < QUIET * QUIET) {
				return true;
			}
		}
		return false;
	}

	/** How many steps of charge an item gives, or 0. */
	public static int fuel(ItemStack stack) {
		if (stack.is(ModItems.RESONATOR_CRYSTAL)) {
			return 6;
		}
		return stack.is(CreatureItems.CHOIR_PEARL) ? 12 : stack.is(CreatureItems.LIGHTNING_GLAND) ? 6 : 0;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		int fuel = fuel(stack);
		if (fuel == 0) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!(player instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		int charge = state.getValue(CHARGE);
		if (charge + fuel > 12) {
			sp.sendOverlayMessage(Component.translatable("block.intersolarsystem.sonic_deterrent.full")
					.withStyle(ChatFormatting.YELLOW));
			return InteractionResult.SUCCESS_SERVER;
		}
		stack.consume(1, sp);
		level.setBlock(pos, state.setValue(CHARGE, charge + fuel), Block.UPDATE_ALL);
		level.scheduleTick(pos, this, 2);
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 0.6F);
		report(sp, charge + fuel);
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			report(sp, state.getValue(CHARGE));
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}

	private static void report(ServerPlayer player, int charge) {
		if (charge <= 0) {
			player.sendOverlayMessage(Component.translatable("block.intersolarsystem.sonic_deterrent.empty")
					.withStyle(ChatFormatting.RED));
		} else {
			player.sendOverlayMessage(Component.translatable("block.intersolarsystem.sonic_deterrent.charge", charge,
					charge * 5).withStyle(ChatFormatting.AQUA));
		}
	}
}
