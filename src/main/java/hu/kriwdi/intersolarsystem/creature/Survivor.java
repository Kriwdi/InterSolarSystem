package hu.kriwdi.intersolarsystem.creature;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import hu.kriwdi.intersolarsystem.content.ModItems;

/**
 * Survivor: one of the last people on the dead Earth, in a patched coat and a gas mask, carrying a hatchet. Keeps out
 * of the drones' way, fights off hounds and crawlers, and does not start trouble. Talk to one with an empty hand; hand
 * over food or clean water and they give something salvaged back (a few times, then they need a while).
 */
public class Survivor extends PathfinderMob {
	public static final int NAMES = 12;
	public static final int LINES = 12;
	private static final List<Item> WANTS = List.of(CreatureItems.COOKED_BOAR_MEAT, CreatureItems.COOKED_RAM_MEAT,
			Items.BREAD, Items.APPLE, Items.BAKED_POTATO, Items.CARROT, Items.POTATO, ModItems.CLEAN_WATER_CANISTER);

	private int name;
	private int trades;
	private int restock;
	private int talkCooldown;

	public Survivor(EntityType<? extends Survivor> type, Level level) {
		super(type, level);
		this.name = random.nextInt(NAMES);
		this.trades = 2 + random.nextInt(3);
		this.xpReward = 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 20.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.3) {
			@Override
			public boolean canUse() {
				return getHealth() < getMaxHealth() * 0.35F && super.canUse();
			}
		});
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, SentryDrone.class, 14.0F, 1.0, 1.3));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		// A camp's people go for anyone who has made enemies of the camp.
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
				(target, level) -> hu.kriwdi.intersolarsystem.camp.Camps.hostileTo(this, target)));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, RotHound.class, 10, true, false, null));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ScrapCrawler.class, 10, true, false,
				null));
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
			EntitySpawnReason reason, @Nullable SpawnGroupData groupData) {
		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
		setDropChance(EquipmentSlot.MAINHAND, 0.0F);
		return super.finalizeSpawn(level, difficulty, reason, groupData);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (talkCooldown > 0) {
			talkCooldown--;
		}
		if (trades < 3 && ++restock > 3000) {
			restock = 0;
			trades++;
		}
		if (getTarget() instanceof Player p && (!p.isAlive() || distanceToSqr(p) > 20 * 20)) {
			setTarget(null);
		}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (getTarget() == player) {
			return InteractionResult.PASS;
		}
		if (!(level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		ItemStack stack = player.getItemInHand(hand);
		getLookControl().setLookAt(player);
		if (WANTS.contains(stack.getItem())) {
			if (trades <= 0) {
				say(player, Component.translatable("creature.intersolarsystem.survivor.no_trade"));
				return InteractionResult.SUCCESS;
			}
			stack.consume(1, player);
			trades--;
			ItemStack gift = gift();
			say(player, Component.translatable("creature.intersolarsystem.survivor.trade", gift.getHoverName()));
			var dropped = spawnAtLocation(level, gift, 1.0F);
			if (dropped != null) {
				dropped.setDeltaMovement(player.position().subtract(position()).normalize().scale(0.25).add(0, 0.2, 0));
			}
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getEyeY() + 0.3, getZ(), 5, 0.3, 0.2, 0.3, 0);
			return InteractionResult.SUCCESS;
		}
		if (stack.isEmpty() && talkCooldown <= 0) {
			talkCooldown = 40;
			say(player, Component.translatable("creature.intersolarsystem.survivor.line" + random.nextInt(LINES)));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	private void say(Player player, Component text) {
		playSound(CreatureSounds.SURVIVOR_TALK, 1.0F, 0.85F + (name % 4) * 0.08F);
		player.sendSystemMessage(Component.literal("<")
				.append(Component.translatable("creature.intersolarsystem.survivor.name" + name))
				.append("> ").withStyle(ChatFormatting.GOLD).append(text.copy().withStyle(ChatFormatting.WHITE)));
	}

	/** What a survivor has to spare: mostly salvage, sometimes something precious. */
	private ItemStack gift() {
		int roll = random.nextInt(100);
		if (roll < 30) {
			return new ItemStack(ModItems.SCRAP_METAL, 3 + random.nextInt(4));
		} else if (roll < 50) {
			return new ItemStack(ModItems.SALVAGED_WIRING, 2 + random.nextInt(3));
		} else if (roll < 65) {
			return new ItemStack(ModItems.SALVAGED_CIRCUIT, 1 + random.nextInt(2));
		} else if (roll < 77) {
			return new ItemStack(ModItems.SEALANT, 2);
		} else if (roll < 87) {
			return new ItemStack(ModItems.REPAIR_KIT);
		} else if (roll < 95) {
			return new ItemStack(ModItems.BATTERY_CELL);
		}
		return new ItemStack(ModItems.OXYGEN_CANISTER);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("SurvivorName", name);
		output.putInt("Trades", trades);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		name = Math.floorMod(input.getIntOr("SurvivorName", name), NAMES);
		trades = input.getIntOr("Trades", trades);
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.SURVIVOR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.SURVIVOR_DEATH;
	}
}
