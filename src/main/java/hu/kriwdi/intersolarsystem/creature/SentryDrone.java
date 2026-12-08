package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Sentry drone: a four-rotor military drone still guarding the ruin it was posted to. It patrols a few blocks above
 * the ground around its post with its turret sweeping; when it sees someone it beeps twice, locks on (the lens
 * flashes) and fires three-round bursts while circling at a distance. Damaged ones smoke and spark. Falls apart into
 * salvage.
 */
public class SentryDrone extends Monster {
	public static final int PATROL = 0;
	public static final int LOCKING = 1;
	public static final int FIRING = 2;

	private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(SentryDrone.class,
			EntityDataSerializers.INT);

	private @Nullable BlockPos post;
	private @Nullable Vec3 waypoint;
	private int modeTimer;
	private int shots;
	private float orbit;

	public SentryDrone(EntityType<? extends SentryDrone> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.xpReward = 8;
		this.orbit = random.nextFloat() * Mth.TWO_PI;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.ARMOR, 4.0)
				.add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.FLYING_SPEED, 0.5)
				.add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_MODE, PATROL);
	}

	public int mode() {
		return this.entityData.get(DATA_MODE);
	}

	private void setMode(int mode) {
		this.entityData.set(DATA_MODE, mode);
	}

	@Override
	protected void registerGoals() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Survivor.class, true));
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
			EntitySpawnReason reason, @Nullable SpawnGroupData groupData) {
		post = blockPosition();
		setPos(getX(), getY() + 2.5, getZ());
		return super.finalizeSpawn(level, difficulty, reason, groupData);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			float health = getHealth() / getMaxHealth();
			if (health < 0.5F && random.nextFloat() < 0.35F) {
				level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.4, getZ(), 0, 0.04, 0);
			}
			if (health < 0.25F && random.nextFloat() < 0.15F) {
				level().addParticle(ParticleTypes.ELECTRIC_SPARK, getRandomX(0.5), getY() + 0.3, getRandomZ(0.5),
						(random.nextDouble() - 0.5) * 0.3, 0.1, (random.nextDouble() - 0.5) * 0.3);
			}
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (post == null) {
			post = blockPosition();
		}
		LivingEntity target = getTarget();
		if (target != null && (!target.isAlive() || distanceToSqr(target) > 32 * 32
				|| target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
			setTarget(null);
			target = null;
		}
		Vec3 goal;
		if (target == null) {
			setMode(PATROL);
			if (waypoint == null || waypoint.distanceToSqr(position()) < 2.0 || random.nextInt(120) == 0
					|| horizontalCollision) {
				int x = post.getX() + random.nextInt(25) - 12;
				int z = post.getZ() + random.nextInt(25) - 12;
				int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
				waypoint = new Vec3(x + 0.5, ground + 3 + random.nextInt(4), z + 0.5);
			}
			goal = waypoint;
			if (tickCount % 60 == 0) {
				playSound(CreatureSounds.DRONE_AMBIENT, 0.6F, 1.0F);
			}
		} else {
			// Circle the target at seven blocks, three above its head.
			orbit += 0.025F;
			goal = target.position().add(Mth.cos(orbit) * 7, 3 + Mth.sin(orbit * 3) * 0.6, Mth.sin(orbit) * 7);
			getLookControl().setLookAt(target, 60.0F, 60.0F);
			fight(level, target);
		}
		Vec3 to = goal.subtract(position());
		double speed = target == null ? 0.18 : 0.3;
		Vec3 dm = getDeltaMovement();
		Vec3 wanted = to.lengthSqr() > 1 ? to.normalize().scale(speed) : to.scale(speed);
		if (horizontalCollision) {
			wanted = wanted.add(0, 0.2, 0);
		}
		setDeltaMovement(dm.add(wanted.subtract(dm).scale(0.12)));
		Vec3 face = target != null ? target.position().subtract(position()) : getDeltaMovement();
		if (face.horizontalDistanceSqr() > 1.0E-4) {
			float yaw = (float) (Mth.atan2(face.z, face.x) * (180.0 / Math.PI)) - 90.0F;
			setYRot(Mth.approachDegrees(getYRot(), yaw, 8.0F));
			yBodyRot = getYRot();
		}
	}

	private void fight(ServerLevel level, LivingEntity target) {
		boolean sees = hasLineOfSight(target);
		switch (mode()) {
			case PATROL -> {
				if (sees) {
					setMode(LOCKING);
					modeTimer = 24;
					playSound(CreatureSounds.DRONE_ALERT, 1.2F, 1.0F);
				}
			}
			case LOCKING -> {
				if (--modeTimer <= 0) {
					setMode(FIRING);
					shots = 3;
					modeTimer = 0;
				}
			}
			case FIRING -> {
				if (--modeTimer <= 0) {
					if (shots > 0 && sees) {
						fire(level, target);
						shots--;
						modeTimer = 4;
					} else {
						setMode(LOCKING);
						modeTimer = 40 + random.nextInt(30);
					}
				}
			}
			default -> setMode(PATROL);
		}
	}

	/** One shot: a hitscan ray with a little spread, a tracer of sparks, a hole in the target. */
	private void fire(ServerLevel level, LivingEntity target) {
		Vec3 from = position().add(0, 0.25, 0);
		Vec3 aim = target.getEyePosition().subtract(0, 0.4, 0).subtract(from).normalize();
		double spread = 0.06;
		aim = aim.add(random.triangle(0, spread), random.triangle(0, spread), random.triangle(0, spread)).normalize();
		Vec3 to = from.add(aim.scale(24));
		BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
				this));
		if (block.getType() != HitResult.Type.MISS) {
			to = block.getLocation();
		}
		var hit = target.getBoundingBox().inflate(0.2).clip(from, to);
		double length = to.distanceTo(from);
		for (double d = 0.8; d < length; d += 0.7) {
			Vec3 p = from.add(aim.scale(d));
			level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, from.x + aim.x * 0.6, from.y, from.z + aim.z * 0.6, 3, 0.05,
				0.05, 0.05, 0.05);
		playSound(CreatureSounds.DRONE_SHOT, 1.0F, 0.9F + random.nextFloat() * 0.2F);
		if (hit.isPresent()) {
			target.hurtServer(level, damageSources().mobProjectile(this, this), 2.0F);
		} else if (block.getType() != HitResult.Type.MISS) {
			level.sendParticles(ParticleTypes.SMOKE, to.x, to.y, to.z, 3, 0.05, 0.05, 0.05, 0.01);
		}
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 1, 0, 0, 0, 0);
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.3, getZ(), 20, 0.3, 0.3, 0.3, 0.2);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(),
					net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 1.4F);
		}
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		// A machine: no poison, no hunger, no regeneration.
		return effect.getEffect().value().isBeneficial() ? false : !effect.is(net.minecraft.world.effect.MobEffects.POISON)
				&& super.canBeAffected(effect);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (post != null) {
			output.store("Post", BlockPos.CODEC, post);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		post = input.read("Post", BlockPos.CODEC).orElse(null);
		setNoGravity(true);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.DRONE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.DRONE_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
	}
}
