package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rustback boar: a bristly, scarred wild pig of the ash deserts and dead forests. Herds graze on whatever grows; a
 * player who walks right up to an adult gets three warning grunts, then a charge. Hurting one turns the whole herd.
 * It can be bred with potatoes, carrots or beetroot.
 */
public class RustbackBoar extends ChargingAnimal {
	/** Seconds a player has stood too close (one grunt per second; the third one is the last). */
	private int warnings;

	public RustbackBoar(EntityType<? extends RustbackBoar> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 18.0).add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.ATTACK_KNOCKBACK, 1.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.FOLLOW_RANGE, 20.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.4) {
			@Override
			public boolean canUse() {
				return isBaby() && super.canUse();
			}
		});
		this.goalSelector.addGoal(2, new ChargeGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.3, true));
		this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(5, new TemptGoal(this, 1.15, this::isFood, false));
		this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (tickCount % 20 != 0 || isBaby()) {
			return;
		}
		if (getTarget() != null) {
			// Calms down once the target is far away or gone.
			if (!getTarget().isAlive() || distanceToSqr(getTarget()) > 24 * 24) {
				setTarget(null);
			}
			return;
		}
		Player near = level.getNearestPlayer(this, 4.0);
		if (near != null && !near.isShiftKeyDown() && !near.isCreative() && !near.isSpectator()
				&& !isFood(near.getMainHandItem())) {
			warnings++;
			playSound(CreatureSounds.BOAR_AMBIENT, 1.2F, 0.7F);
			getLookControl().setLookAt(near);
			if (warnings >= 3) {
				setTarget(near);
				warnings = 0;
			}
		} else {
			warnings = 0;
		}
	}

	@Override
	public float chargeDamage() {
		return 6.0F;
	}

	@Override
	public double chargeKnockback() {
		return 1.4;
	}

	@Override
	public double chargeSpeed() {
		return 0.42;
	}

	@Override
	public int windupTicks() {
		return 22;
	}

	@Override
	public boolean stunsOnWall() {
		return true;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.POTATO) || stack.is(Items.CARROT) || stack.is(Items.BEETROOT);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return Creatures.RUSTBACK_BOAR.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return CreatureSounds.BOAR_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.BOAR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.BOAR_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(net.minecraft.sounds.SoundEvents.PIG_STEP.value(), 0.15F, 0.8F);
	}
}
