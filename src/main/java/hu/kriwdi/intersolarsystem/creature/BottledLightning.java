package hu.kriwdi.intersolarsystem.creature;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import hu.kriwdi.intersolarsystem.survival.SurvivalRules;

/**
 * A sky whale's charge milked into a bottle (see {@link SkyWhale}). Drunk (helmet off), it is a jolt (two hearts) and a
 * minute of speed and haste after it, the nerves still ringing.
 */
public class BottledLightning extends Item {
	public BottledLightning(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (SurvivalRules.helmetOn(player)) {
			if (player instanceof ServerPlayer sp) {
				sp.sendOverlayMessage(Component.translatable("body.intersolarsystem.helmet_blocks_medicine"));
			}
			return InteractionResult.FAIL;
		}
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 24;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.DRINK;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (level instanceof ServerLevel server) {
			entity.hurtServer(server, entity.damageSources().lightningBolt(), 4.0F);
			entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 1));
			entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 1200, 1));
			server.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TRIDENT_THUNDER.value(),
					SoundSource.PLAYERS, 0.8F, 1.8F);
		}
		if (entity instanceof Player player && player.hasInfiniteMaterials()) {
			return stack;
		}
		stack.shrink(1);
		if (stack.isEmpty()) {
			return new ItemStack(Items.GLASS_BOTTLE);
		}
		if (entity instanceof Player player) {
			player.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE),
					net.minecraft.util.Prediction.SERVER_ONLY);
		}
		return stack;
	}
}
