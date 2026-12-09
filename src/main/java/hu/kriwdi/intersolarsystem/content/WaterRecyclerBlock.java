package hu.kriwdi.intersolarsystem.content;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import hu.kriwdi.intersolarsystem.ship.ShipLife;
import hu.kriwdi.intersolarsystem.ship.ShipLifePanels;

/**
 * The water recycler: its level is the membrane's condition (recycler membranes top it up). Water poured in fills the
 * ship's tank: clean water canisters and buckets, ice and snow; polluted water only through a working membrane, which
 * it wears. A click with an empty hand shows the tank and the air.
 */
public class WaterRecyclerBlock extends ShipMachineBlock {
	public WaterRecyclerBlock(Properties properties) {
		super(properties, 8, s -> s.is(ModItems.RECYCLER_MEMBRANE), 4, "water_recycler", SoundEvents.ARMOR_EQUIP_IRON.value(),
				new double[] {1, 0, 2, 15, 15, 14});
	}

	/** Centilitres of water an item gives (0: not water). */
	public static int waterOf(ItemStack stack) {
		if (stack.is(ModItems.CLEAN_WATER_CANISTER) || stack.is(Items.WATER_BUCKET)) {
			return 1000;
		}
		if (stack.is(ModItems.POLLUTED_WATER_CANISTER)) {
			return 900;
		}
		if (stack.is(Items.BLUE_ICE)) {
			return 3000;
		}
		if (stack.is(Items.PACKED_ICE)) {
			return 1800;
		}
		if (stack.is(Items.ICE)) {
			return 900;
		}
		if (stack.is(Items.SNOW_BLOCK)) {
			return 400;
		}
		return 0;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		int water = waterOf(stack);
		if (water <= 0) {
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		}
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		boolean polluted = stack.is(ModItems.POLLUTED_WATER_CANISTER);
		if (polluted && state.getValue(LEVEL) <= 0) {
			serverPlayer.sendOverlayMessage(Component.translatable("message.intersolarsystem.life.no_membrane"));
			return InteractionResult.SUCCESS_SERVER;
		}
		ShipLife life = ShipLife.get(serverPlayer.level().getServer());
		if (life.water() >= ShipLife.TANK) {
			serverPlayer.sendOverlayMessage(Component.translatable("message.intersolarsystem.life.tank_full"));
			return InteractionResult.SUCCESS_SERVER;
		}
		life.fill(water);
		if (polluted && life.wear(1000)) {
			level.setBlock(pos, state.setValue(LEVEL, state.getValue(LEVEL) - 1), Block.UPDATE_ALL);
		}
		ItemStack empty = stack.is(Items.WATER_BUCKET) ? new ItemStack(Items.BUCKET)
				: stack.is(ModItems.CLEAN_WATER_CANISTER) || polluted ? new ItemStack(ModItems.WATER_CANISTER) : ItemStack.EMPTY;
		if (empty.isEmpty()) {
			stack.consume(1, serverPlayer);
		} else {
			serverPlayer.setItemInHand(hand, ItemUtils.createFilledResult(stack, serverPlayer, empty));
		}
		level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
		serverPlayer.sendOverlayMessage(Component.translatable("message.intersolarsystem.life.tank",
				life.water() / 100, ShipLife.TANK / 100));
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer serverPlayer) {
			ShipLifePanels.life(serverPlayer);
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}
}
