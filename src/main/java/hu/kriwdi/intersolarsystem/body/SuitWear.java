package hu.kriwdi.intersolarsystem.body;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.player.UseItemCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.space.VacuumBreathing;

/**
 * The space suit wears out: every hour outside scuffs it, harsh places and hits wear it faster. Its integrity (kept
 * apart from the oxygen tank, which is the suit's durability bar) is 100% when new. Below {@link #FAILING} the seams
 * start to give: the suit springs leaks by itself, and its heat shield and radiation shielding work only in part. A
 * repair kit (right click while wearing the suit) patches it up by {@link #KIT_REPAIR}.
 */
public final class SuitWear {
	public static final float FAILING = 0.3F;
	public static final float KIT_REPAIR = 0.35F;
	private static final String KEY = "integrity";
	/** Wear piling up between writes to the suit (one write every few seconds, not every tick). */
	private static final Map<UUID, Float> PENDING = new HashMap<>();

	private SuitWear() {
	}

	public static float integrity(ItemStack suit) {
		CustomData data = suit.get(DataComponents.CUSTOM_DATA);
		return data == null ? 1.0F : Math.max(0.0F, Math.min(1.0F, data.copyTag().getFloatOr(KEY, 1.0F)));
	}

	public static void set(ItemStack suit, float integrity) {
		CustomData data = suit.get(DataComponents.CUSTOM_DATA);
		CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
		float v = Math.max(0.0F, Math.min(1.0F, integrity));
		if (v >= 1.0F) {
			tag.remove(KEY);
		} else {
			tag.putFloat(KEY, v);
		}
		CustomData.set(DataComponents.CUSTOM_DATA, suit, tag);
	}

	/** Adds wear to the worn suit (written to the item once enough has piled up). */
	public static void wear(ServerPlayer player, float amount) {
		ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
		if (suit.getItem() != ModItems.SPACE_SUIT || amount <= 0.0F) {
			return;
		}
		float pending = PENDING.getOrDefault(player.getUUID(), 0.0F) + amount;
		if (pending >= 0.002F) {
			float before = integrity(suit);
			float after = before - pending;
			set(suit, after);
			pending = 0.0F;
			if (before >= FAILING && after < FAILING) {
				player.sendSystemMessage(Component.translatable("body.intersolarsystem.suit_failing")
						.withStyle(ChatFormatting.GOLD));
			}
		}
		PENDING.put(player.getUUID(), pending);
	}

	/** Once a second: a failing suit springs leaks. */
	static void tick(ServerPlayer player, boolean inVacuum) {
		ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
		if (suit.getItem() != ModItems.SPACE_SUIT || !inVacuum) {
			return;
		}
		float integrity = integrity(suit);
		if (integrity < FAILING && !VacuumBreathing.leaking(suit)
				&& player.getRandom().nextFloat() < (FAILING - integrity) * 0.012F) {
			VacuumBreathing.puncture(player);
		}
	}

	static void forget(UUID id) {
		PENDING.remove(id);
	}

	static void reset() {
		PENDING.clear();
	}

	static void register() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack held = player.getItemInHand(hand);
			ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
			if (!held.is(ModItems.REPAIR_KIT) || suit.getItem() != ModItems.SPACE_SUIT || integrity(suit) >= 0.999F) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				set(suit, integrity(suit) + KIT_REPAIR);
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
				}
				level.playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.7F,
						1.2F);
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("body.intersolarsystem.suit_repaired",
							Math.round(100 * integrity(suit))).withStyle(ChatFormatting.GREEN));
				}
			}
			return InteractionResult.SUCCESS;
		});
	}
}
