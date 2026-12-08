package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.OuterBlocks;
import hu.kriwdi.intersolarsystem.content.VaelBlocks;
import hu.kriwdi.intersolarsystem.vael.VaelItems;

/**
 * A Vael: one of the old people of the station round Umbra, tall and slender, lilac-grey, with large dark eyes. They
 * trade in graviton chips. Five roles, each with its own goods:
 * <ul>
 * <li>provisioner: food and garden plants; buys Earth food and biosamples;
 * <li>artificer: buys flare shards, cryo pearls and the giants' rare ices; sells the singularity lens, metals;
 * <li>archivist: changes emeralds for chips and back, buys books, sells experience and name tags;
 * <li>builder: their building blocks;
 * <li>concierge: the habitat key to a suite on the station, beds.
 * </ul>
 */
public class Vael extends AbstractVillager {
	public static final String[] ROLES = {"provisioner", "artificer", "archivist", "builder", "concierge"};
	private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(Vael.class,
			EntityDataSerializers.INT);
	private static final int MANY = 9999;

	public Vael(EntityType<? extends Vael> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.45)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ROLE, 0);
	}

	public int role() {
		return Math.floorMod(entityData.get(ROLE), ROLES.length);
	}

	public void setRole(int role) {
		entityData.set(ROLE, Math.floorMod(role, ROLES.length));
		offers = null;
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
			EntitySpawnReason reason, @Nullable SpawnGroupData data) {
		if (reason != EntitySpawnReason.STRUCTURE) {
			setRole(random.nextInt(ROLES.length));
		}
		return super.finalizeSpawn(level, difficulty, reason, data);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 0.6));
		goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
		goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35));
		goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.3));
		goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0F, 1.0F));
		goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
	}

	@Override
	protected Component getTypeName() {
		return Component.translatable("entity.intersolarsystem.vael." + ROLES[role()]);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return null;
	}

	@Override
	public boolean showProgressBar() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (held.is(VaelItems.VAEL_SPAWN_EGG) || !isAlive() || isTrading() || isBaby()) {
			return super.mobInteract(player, hand);
		}
		if (!level().isClientSide()) {
			if (getOffers().isEmpty()) {
				return InteractionResult.CONSUME;
			}
			setTradingPlayer(player);
			openTradingScreen(player, getDisplayName(), 1);
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		MerchantOffers o = getOffers();
		Item chip = VaelItems.GRAVITON_CHIP;
		switch (ROLES[role()]) {
			case "provisioner" -> {
				sell(o, chip, 1, VaelItems.LUMEN_FRUIT, 4);
				sell(o, chip, 1, VaelBlocks.GLOW_FROND, 3);
				sell(o, chip, 1, VaelBlocks.LUMEN_SOIL, 8);
				sell(o, chip, 1, VaelBlocks.LUMEN_MOSS, 8);
				sell(o, chip, 2, Items.COOKED_SALMON, 6);
				buy(o, Items.BREAD, 10, chip, 1);
				buy(o, Items.APPLE, 12, chip, 1);
				buy(o, Items.HONEY_BOTTLE, 4, chip, 1);
				buy(o, hu.kriwdi.intersolarsystem.content.ModItems.BIOSAMPLE, 1, chip, 3);
			}
			case "artificer" -> {
				buy(o, VaelItems.FLARE_SHARD, 4, chip, 1);
				buy(o, VaelItems.CRYO_PEARL, 2, chip, 1);
				buy(o, OuterBlocks.DEUTERIUM_ICE, 4, chip, 1);
				buy(o, OuterBlocks.DIAMOND_HAIL, 2, chip, 1);
				buy(o, ModItems.IRIDIUM_INGOT, 2, chip, 1);
				sell(o, chip, 1, Items.IRON_INGOT, 4);
				sell(o, chip, 4, Items.DIAMOND, 1);
				sell(o, chip, 2, ModItems.OXYGEN_CANISTER, 4);
				sell(o, chip, 16, VaelItems.SINGULARITY_LENS, 1);
			}
			case "archivist" -> {
				buy(o, Items.EMERALD, 6, chip, 1);
				sell(o, chip, 1, Items.EMERALD, 4);
				buy(o, Items.BOOK, 4, chip, 1);
				buy(o, Items.WRITTEN_BOOK, 1, chip, 2);
				sell(o, chip, 2, Items.EXPERIENCE_BOTTLE, 4);
				sell(o, chip, 3, Items.NAME_TAG, 1);
				sell(o, chip, 2, Items.ENDER_PEARL, 1);
			}
			case "builder" -> {
				sell(o, chip, 1, VaelBlocks.VAEL_HULL, 16);
				sell(o, chip, 1, VaelBlocks.VAEL_PANEL, 16);
				sell(o, chip, 1, VaelBlocks.VAEL_FLOOR, 16);
				sell(o, chip, 1, VaelBlocks.VAEL_TRIM, 8);
				sell(o, chip, 1, VaelBlocks.VAEL_LIGHT, 8);
				sell(o, chip, 1, VaelBlocks.VAEL_GLASS, 12);
				sell(o, chip, 1, VaelBlocks.VAEL_PILLAR, 8);
			}
			default -> {
				sell(o, chip, 20, VaelItems.HABITAT_KEY, 1);
				sell(o, chip, 1, Items.BED.lightBlue(), 1);
				sell(o, chip, 1, Items.CHEST, 2);
				sell(o, chip, 3, VaelBlocks.HABITAT_CONSOLE, 1);
			}
		}
	}

	private static void sell(MerchantOffers o, Item price, int count, ItemLike what, int amount) {
		o.add(new MerchantOffer(new ItemCost(price, count), new ItemStack(what, amount), MANY, 2, 0.0F));
	}

	private static void buy(MerchantOffers o, ItemLike what, int amount, Item price, int count) {
		o.add(new MerchantOffer(new ItemCost(what, amount), new ItemStack(price, count), MANY, 2, 0.0F));
	}

	@Override
	protected void rewardTradeXp(MerchantOffer offer) {
		if (level() instanceof ServerLevel sl) {
			hu.kriwdi.intersolarsystem.progress.Objectives.mark(sl.getServer(), "vael_trade");
			if (getTradingPlayer() instanceof net.minecraft.server.level.ServerPlayer sp) {
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(sp, "vael/trade");
			}
		}
		if (offer.shouldRewardExp() && level() instanceof ServerLevel serverLevel) {
			ExperienceOrb.award(serverLevel, position().add(0, 0.5, 0), 3 + random.nextInt(4));
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Role", role());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setRole(input.getIntOr("Role", 0));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.AMETHYST_BLOCK_CHIME;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ALLAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ALLAY_DEATH;
	}

	@Override
	protected SoundEvent getTradeUpdatedSound(boolean validTrade) {
		return validTrade ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.AMETHYST_BLOCK_HIT;
	}

	@Override
	public SoundEvent getNotifyTradeSound() {
		return SoundEvents.AMETHYST_BLOCK_CHIME;
	}

	@Override
	public float getVoicePitch() {
		return 0.7F + random.nextFloat() * 0.1F;
	}
}
