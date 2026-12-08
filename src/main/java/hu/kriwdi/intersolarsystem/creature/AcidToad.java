package hu.kriwdi.intersolarsystem.creature;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Acid toad: a fat, warty swamp toad that moves in long hops and keeps its distance. It inflates the glowing sacs at
 * its throat and spits a glob of acid (poison) at anything that comes within a dozen blocks; up close it hops away.
 * Its acid gland is worth having.
 */
public class AcidToad extends Monster {
	private static final EntityDataAccessor<Integer> DATA_SPIT = SynchedEntityData.defineId(AcidToad.class,
			EntityDataSerializers.INT);
	public static final int SPIT_WINDUP = 16;

	public AcidToad(EntityType<? extends AcidToad> type, Level level) {
		super(type, level);
		this.moveControl = new HopMoveControl(this);
		this.xpReward = 4;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.SAFE_FALL_DISTANCE, 6.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_SPIT, 0);
	}

	/** Ticks left of the throat inflating before the spit (0: not spitting). */
	public int spitCharge() {
		return this.entityData.get(DATA_SPIT);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new SpitGoal(this));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0, 40));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return CreatureSounds.TOAD_AMBIENT;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.TOAD_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.TOAD_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
	}

	/** Moves only in hops: waits on the ground, then leaps towards where the path wants it. */
	static class HopMoveControl extends MoveControl<AcidToad> {
		private int hopDelay;

		HopMoveControl(AcidToad toad) {
			super(toad);
		}

		@Override
		public void tick() {
			if (this.operation != MoveControl.Operation.MOVE_TO) {
				this.mob.setZza(0.0F);
				return;
			}
			double dx = this.wantedX - this.mob.getX();
			double dz = this.wantedZ - this.mob.getZ();
			if (dx * dx + dz * dz < 0.04) {
				this.operation = MoveControl.Operation.WAIT;
				this.mob.setZza(0.0F);
				return;
			}
			float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
			this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 30.0F));
			this.mob.yBodyRot = this.mob.getYRot();
			if (this.mob.onGround()) {
				this.mob.setSpeed(0.0F);
				this.mob.setZza(0.0F);
				if (--hopDelay <= 0 && this.mob.spitCharge() == 0) {
					hopDelay = 10 + this.mob.getRandom().nextInt(12);
					double speed = 0.32 * this.speedModifier;
					float rad = this.mob.getYRot() * ((float) Math.PI / 180.0F);
					this.mob.setDeltaMovement(-Mth.sin(rad) * speed, 0.45 + 0.05 * this.speedModifier,
							Mth.cos(rad) * speed);
					this.mob.playSound(net.minecraft.sounds.SoundEvents.SLIME_JUMP_SMALL, 0.4F, 0.8F);
				}
			}
			this.operation = MoveControl.Operation.WAIT;
		}
	}

	/** Inflate, then spit; hops back when the target is too close. */
	static class SpitGoal extends Goal {
		private final AcidToad toad;
		private int cooldown;

		SpitGoal(AcidToad toad) {
			this.toad = toad;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = toad.getTarget();
			return target != null && target.isAlive() && toad.distanceToSqr(target) < 14 * 14;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void stop() {
			toad.entityData.set(DATA_SPIT, 0);
		}

		@Override
		public void tick() {
			LivingEntity target = toad.getTarget();
			if (target == null) {
				return;
			}
			toad.getLookControl().setLookAt(target, 30.0F, 30.0F);
			double d = toad.distanceToSqr(target);
			int charge = toad.spitCharge();
			if (charge > 0) {
				toad.getNavigation().stop();
				float yaw = (float) (Mth.atan2(target.getZ() - toad.getZ(), target.getX() - toad.getX())
						* (180.0 / Math.PI)) - 90.0F;
				toad.setYRot(yaw);
				toad.yBodyRot = yaw;
				if (charge == 1 && toad.hasLineOfSight(target)) {
					spit(target);
				}
				toad.entityData.set(DATA_SPIT, charge - 1);
				return;
			}
			if (d < 16) {
				// Too close: hop away from the target.
				Vec3 away = toad.position().subtract(target.position()).normalize().scale(5);
				toad.getNavigation().moveTo(toad.getX() + away.x, toad.getY(), toad.getZ() + away.z, 1.3);
			} else if (d > 10 * 10 || !toad.hasLineOfSight(target)) {
				toad.getNavigation().moveTo(target, 1.0);
			} else {
				toad.getNavigation().stop();
			}
			if (--cooldown <= 0 && d < 12 * 12 && d > 4 && toad.hasLineOfSight(target) && toad.onGround()) {
				toad.entityData.set(DATA_SPIT, SPIT_WINDUP);
				cooldown = 40 + toad.getRandom().nextInt(30);
			}
		}

		private void spit(LivingEntity target) {
			if (!(toad.level() instanceof ServerLevel level)) {
				return;
			}
			AcidGlob glob = new AcidGlob(level, toad, new ItemStack(CreatureItems.ACID_GLOB));
			double dx = target.getX() - toad.getX();
			double dy = target.getY(0.4) - glob.getY();
			double dz = target.getZ() - toad.getZ();
			double horizontal = Math.sqrt(dx * dx + dz * dz);
			glob.shoot(dx, dy + horizontal * 0.18, dz, 1.0F, 6.0F);
			level.addFreshEntity(glob);
			toad.playSound(CreatureSounds.TOAD_SPIT, 1.0F, 0.9F + toad.getRandom().nextFloat() * 0.2F);
		}
	}
}
