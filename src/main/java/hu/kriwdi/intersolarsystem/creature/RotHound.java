package hu.kriwdi.intersolarsystem.creature;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rot hound: what became of the dogs. Mangy, ribs showing, they hunt the night in packs. A pack that finds prey first
 * circles it at a distance, growling, then they rush in one after another and leap. At night a hound sometimes stops
 * and howls, and the pack answers.
 */
public class RotHound extends Monster {
	private static final EntityDataAccessor<Integer> DATA_HOWL = SynchedEntityData.defineId(RotHound.class,
			EntityDataSerializers.INT);
	public static final int HOWL_TICKS = 50;

	/** Ticks of circling left before rushing in (reset for every new target). */
	private int circling;
	private LivingEntity circled;

	public RotHound(EntityType<? extends RotHound> type, Level level) {
		super(type, level);
		this.xpReward = 5;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.33)
				.add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 28.0)
				.add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_HOWL, 0);
	}

	public int howlTicks() {
		return this.entityData.get(DATA_HOWL);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.42F));
		this.goalSelector.addGoal(2, new CircleGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.35, true));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Survivor.class, true));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, RustbackBoar.class, 40, true, false,
				(target, level) -> ((RustbackBoar) target).isBaby()));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		LivingEntity target = getTarget();
		if (target != circled) {
			circled = target;
			circling = 50 + random.nextInt(50);
			if (target != null) {
				// The pack hunts together: the others close by take the same prey.
				for (RotHound other : level.getEntitiesOfClass(RotHound.class, getBoundingBox().inflate(16),
						h -> h != this && h.getTarget() == null)) {
					other.setTarget(target);
				}
			}
		}
		int howl = howlTicks();
		if (howl > 0) {
			getNavigation().stop();
			entityData.set(DATA_HOWL, howl - 1);
		} else if (target == null && level.isDarkOutside() && random.nextInt(900) == 0) {
			howl(level);
		}
	}

	private void howl(ServerLevel level) {
		entityData.set(DATA_HOWL, HOWL_TICKS);
		playSound(CreatureSounds.HOUND_HOWL, 3.0F, 0.9F + random.nextFloat() * 0.2F);
		for (RotHound other : level.getEntitiesOfClass(RotHound.class, getBoundingBox().inflate(32),
				h -> h != this && h.howlTicks() == 0 && h.getTarget() == null)) {
			if (random.nextInt(2) == 0) {
				other.entityData.set(DATA_HOWL, HOWL_TICKS);
				other.playSound(CreatureSounds.HOUND_HOWL, 3.0F, 0.85F + random.nextFloat() * 0.3F);
			}
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			playSound(CreatureSounds.HOUND_AMBIENT, 0.6F, 1.3F);
		}
		return hit;
	}

	/** Some circling time left: a hound that bit already, or a lone hound, does not circle. */
	boolean wantsToCircle() {
		return circling > 0;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return CreatureSounds.HOUND_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.HOUND_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.HOUND_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.WOLF_STEP.value(), 0.15F, 1.0F);
	}

	/** Trot around the prey at six to eight blocks, growling, until the time is up or it comes too close. */
	static class CircleGoal extends Goal {
		private final RotHound hound;
		private float angle;
		private int direction;

		CircleGoal(RotHound hound) {
			this.hound = hound;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = hound.getTarget();
			if (target == null || !hound.wantsToCircle()) {
				return false;
			}
			double d = hound.distanceToSqr(target);
			return d > 9 && d < 20 * 20;
		}

		@Override
		public boolean canContinueToUse() {
			LivingEntity target = hound.getTarget();
			return target != null && hound.wantsToCircle() && hound.distanceToSqr(target) > 9;
		}

		@Override
		public void start() {
			LivingEntity target = hound.getTarget();
			angle = (float) Mth.atan2(hound.getZ() - target.getZ(), hound.getX() - target.getX());
			direction = hound.getRandom().nextBoolean() ? 1 : -1;
			hound.playSound(CreatureSounds.HOUND_AMBIENT, 1.0F, 0.7F);
		}

		@Override
		public void tick() {
			LivingEntity target = hound.getTarget();
			if (target == null) {
				return;
			}
			hound.circling--;
			hound.getLookControl().setLookAt(target, 30.0F, 30.0F);
			angle += 0.06F * direction;
			double r = 7.0;
			hound.getNavigation().moveTo(target.getX() + Mth.cos(angle) * r, target.getY(),
					target.getZ() + Mth.sin(angle) * r, 1.15);
			if (hound.getRandom().nextInt(40) == 0) {
				hound.playSound(CreatureSounds.HOUND_AMBIENT, 0.8F, 0.6F + hound.getRandom().nextFloat() * 0.2F);
			}
		}
	}
}
