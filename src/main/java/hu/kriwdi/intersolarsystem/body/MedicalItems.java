package hu.kriwdi.intersolarsystem.body;

import java.util.function.Function;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.survival.SurvivalRules;

/**
 * The medicine cabinet. Pills and bandages need the helmet off (a sealed suit has no way in); the auto-injector, the
 * splint and the heat and cooling packs work through the suit's ports and pockets.
 */
public final class MedicalItems {
	public enum Kind {
		/** Bandages, antiseptic, a dose of painkillers: stops bleeding, heals a little and keeps healing. */
		MEDKIT(60, ItemUseAnimation.BRUSH, false),
		/** Holds a broken leg: walking is bearable again and the bone heals four times as fast. */
		SPLINT(80, ItemUseAnimation.BRUSH, true),
		/** Potassium iodide: half the radiation is taken up for ten minutes. */
		IODINE_TABLETS(24, ItemUseAnimation.EAT, false),
		/** Prussian blue: binds the radioactive dust the body took in and flushes it out (90 seconds). */
		PRUSSIAN_BLUE(32, ItemUseAnimation.EAT, false),
		/** Emergency auto-injector through the suit port: a short flush and a short cover at once. */
		RAD_INJECTOR(16, ItemUseAnimation.BOW, true),
		/**
		 * Antibiotics: clears poison, nausea and the sickness from bad food and dirty water, and a five-minute course
		 * drives back an infection (and keeps a new one off meanwhile).
		 */
		ANTIBIOTICS(32, ItemUseAnimation.EAT, false),
		/** Iron powder that rusts: two minutes of warmth inside the suit. */
		HEAT_PACK(30, ItemUseAnimation.BRUSH, true),
		/** Ammonium nitrate and water: two minutes of cool. */
		COOLING_PACK(30, ItemUseAnimation.BRUSH, true),
		/** Resistance band: a hard workout keeps weightlessness from wasting the body (twenty minutes). */
		EXERCISE_BAND(100, ItemUseAnimation.BOW, true);

		final int ticks;
		final ItemUseAnimation animation;
		/** Usable with the helmet on. */
		final boolean throughSuit;

		Kind(int ticks, ItemUseAnimation animation, boolean throughSuit) {
			this.ticks = ticks;
			this.animation = animation;
			this.throughSuit = throughSuit;
		}

		public String id() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static final Item MEDKIT = register(Kind.MEDKIT, new Item.Properties().stacksTo(8));
	public static final Item SPLINT = register(Kind.SPLINT, new Item.Properties().stacksTo(4));
	public static final Item IODINE_TABLETS = register(Kind.IODINE_TABLETS, new Item.Properties().stacksTo(16));
	public static final Item PRUSSIAN_BLUE = register(Kind.PRUSSIAN_BLUE, new Item.Properties().stacksTo(16));
	public static final Item RAD_INJECTOR = register(Kind.RAD_INJECTOR, new Item.Properties().stacksTo(8));
	public static final Item ANTIBIOTICS = register(Kind.ANTIBIOTICS, new Item.Properties().stacksTo(16));
	public static final Item HEAT_PACK = register(Kind.HEAT_PACK, new Item.Properties().stacksTo(16));
	public static final Item COOLING_PACK = register(Kind.COOLING_PACK, new Item.Properties().stacksTo(16));
	public static final Item EXERCISE_BAND = register(Kind.EXERCISE_BAND, new Item.Properties().durability(64));
	/**
	 * A half-mask with a spore filter, worn on the head: keeps ashlung out while the filter lasts (one point a second
	 * of breathing spores, about a quarter of an hour of storm).
	 */
	public static final Item RESPIRATOR = registerPlain("respirator", Item::new, new Item.Properties().durability(900)
			.component(net.minecraft.core.component.DataComponents.EQUIPPABLE,
					net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.HEAD)
							.setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).build()));
	/** Shows the exact dose and dose rate on the body panel while carried; right click for a full reading. */
	public static final Item DOSIMETER = registerPlain("dosimeter", DosimeterItem::new, new Item.Properties().stacksTo(1));

	private MedicalItems() {
	}

	private static Item register(Kind kind, Item.Properties properties) {
		return registerPlain(kind.id(), p -> new MedicalItem(p, kind), properties);
	}

	private static Item registerPlain(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	/** Loads the class, which registers the items. */
	static void initialize() {
	}

	static void register() {
	}

	/** Whether the player carries a dosimeter (anywhere in the inventory). */
	public static boolean carriesDosimeter(Player player) {
		return player.getInventory().contains(new ItemStack(DOSIMETER));
	}

	/** A medicine: held right click to take it. */
	public static final class MedicalItem extends Item {
		private final Kind kind;

		MedicalItem(Item.Properties properties, Kind kind) {
			super(properties);
			this.kind = kind;
		}

		public Kind kind() {
			return kind;
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (!kind.throughSuit && SurvivalRules.helmetOn(player)) {
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("body.intersolarsystem.helmet_blocks_medicine")
							.withStyle(ChatFormatting.GOLD));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide() && player instanceof ServerPlayer sp && !useful(sp)) {
				sp.sendOverlayMessage(Component.translatable("body.intersolarsystem.no_need." + kind.id()));
				return InteractionResult.FAIL;
			}
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		@Override
		public int getUseDuration(ItemStack stack, LivingEntity user) {
			return kind.ticks;
		}

		@Override
		public ItemUseAnimation getUseAnimation(ItemStack stack) {
			return kind.animation;
		}

		/** Whether taking it now would do anything (no wasting a splint without a break). */
		private boolean useful(ServerPlayer player) {
			BodyState s = Body.get(player);
			return switch (kind) {
				case MEDKIT -> player.getHealth() < player.getMaxHealth() || player.hasEffect(MobEffects.POISON);
				case SPLINT -> s.fracture() > 0 && !s.splinted();
				case ANTIBIOTICS -> s.germ() != 0 || player.hasEffect(MobEffects.POISON) || player.hasEffect(MobEffects.NAUSEA)
						|| player.hasEffect(MobEffects.HUNGER) || player.hasEffect(MobEffects.WITHER);
				default -> true;
			};
		}

		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
			if (!(entity instanceof ServerPlayer player)) {
				return stack;
			}
			SoundEvent sound = SoundEvents.ARMOR_EQUIP_LEATHER.value();
			String done = "body.intersolarsystem.used." + kind.id();
			switch (kind) {
				case MEDKIT -> {
					player.heal(6.0F);
					player.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.REGENERATION, 200, 0));
					player.removeEffect(MobEffects.POISON);
				}
				case SPLINT -> {
					if (!Body.splint(player)) {
						return stack;
					}
					sound = SoundEvents.WOOD_PLACE;
				}
				case IODINE_TABLETS -> {
					Body.dosing(player, 0, 600);
					sound = SoundEvents.GENERIC_EAT.value();
				}
				case PRUSSIAN_BLUE -> {
					Body.dosing(player, 90, 0);
					sound = SoundEvents.GENERIC_EAT.value();
				}
				case RAD_INJECTOR -> {
					Body.dosing(player, 45, 180);
					sound = SoundEvents.BREWING_STAND_BREW;
				}
				case ANTIBIOTICS -> {
					player.removeEffect(MobEffects.POISON);
					player.removeEffect(MobEffects.NAUSEA);
					player.removeEffect(MobEffects.HUNGER);
					player.removeEffect(MobEffects.WITHER);
					Infection.treat(player, Infection.COURSE);
					sound = SoundEvents.GENERIC_EAT.value();
				}
				case HEAT_PACK -> Body.warmth(player, 120);
				case COOLING_PACK -> Body.warmth(player, -120);
				case EXERCISE_BAND -> {
					Body.trained(player, 1200);
					player.causeFoodExhaustion(6.0F);
					sound = SoundEvents.PLAYER_ATTACK_SWEEP;
				}
			}
			level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.8F, 1.0F);
			player.sendOverlayMessage(Component.translatable(done).withStyle(ChatFormatting.GREEN));
			player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
			if (kind == Kind.EXERCISE_BAND) {
				stack.hurtAndBreak(1, player, player.getUsedItemHand());
			} else if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			return stack;
		}
	}

	/** The dosimeter: right click for a reading. */
	public static final class DosimeterItem extends Item {
		DosimeterItem(Item.Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer sp) {
				BodyState s = Body.get(sp);
				Exposure.Source source = Exposure.Source.values()[Math.max(0, Math.min(Exposure.Source.values().length - 1,
						s.source()))];
				sp.sendSystemMessage(Component.translatable("body.intersolarsystem.dosimeter",
						String.format(java.util.Locale.ROOT, "%.0f", s.dose()),
						String.format(java.util.Locale.ROOT, "%.2f", s.rate()),
						Component.translatable(source.key()),
						Component.translatable("body.intersolarsystem.stage." + s.doseStage()))
						.withStyle(ChatFormatting.YELLOW));
				level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS,
						0.5F, 1.8F);
			}
			return InteractionResult.SUCCESS;
		}
	}
}
