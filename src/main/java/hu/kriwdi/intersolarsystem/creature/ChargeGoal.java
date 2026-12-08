package hu.kriwdi.intersolarsystem.creature;

import java.util.EnumSet;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Paw the ground, then run straight at where the target stood: a hit throws it back, a miss runs on until the run
 * ends, and a wall stops the charge (and, for the boar, stuns it). The direction is locked at the start, so stepping
 * aside is how one dodges it.
 */
public class ChargeGoal extends Goal {
	private final ChargingAnimal mob;
	private int timer;
	private int cooldown;
	private Vec3 direction = Vec3.ZERO;

	public ChargeGoal(ChargingAnimal mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		if (cooldown > 0) {
			cooldown--;
			return false;
		}
		LivingEntity target = mob.getTarget();
		if (target == null || !target.isAlive() || mob.isBaby() || !mob.onGround()) {
			return false;
		}
		double d = mob.distanceToSqr(target);
		return d > 9.0 && d < 256.0 && mob.hasLineOfSight(target);
	}

	@Override
	public boolean canContinueToUse() {
		return mob.chargePhase() != ChargingAnimal.IDLE && mob.isAlive();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		mob.getNavigation().stop();
		mob.setChargePhase(ChargingAnimal.WINDUP);
		timer = mob.windupTicks();
	}

	@Override
	public void stop() {
		mob.setChargePhase(ChargingAnimal.IDLE);
		cooldown = 50 + mob.getRandom().nextInt(50);
	}

	@Override
	public void tick() {
		if (!(mob.level() instanceof ServerLevel level)) {
			return;
		}
		LivingEntity target = mob.getTarget();
		switch (mob.chargePhase()) {
			case ChargingAnimal.WINDUP -> {
				if (target == null) {
					mob.setChargePhase(ChargingAnimal.IDLE);
					return;
				}
				mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
				faceTowards(target.position().subtract(mob.position()));
				if (timer % 5 == 0) {
					BlockState below = mob.getBlockStateOn();
					level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), mob.getX(), mob.getY() + 0.1,
							mob.getZ(), 6, 0.3, 0.05, 0.3, 0.05);
					mob.playSound(SoundEvents.GRAVEL_STEP, 0.6F, 0.7F + mob.getRandom().nextFloat() * 0.2F);
				}
				if (--timer <= 0) {
					Vec3 to = target.position().subtract(mob.position());
					direction = new Vec3(to.x, 0, to.z).normalize();
					mob.setChargePhase(ChargingAnimal.CHARGING);
					timer = 30;
					mob.playSound(mob instanceof AshRam ? CreatureSounds.RAM_AMBIENT : CreatureSounds.BOAR_CHARGE,
							1.2F, 0.9F + mob.getRandom().nextFloat() * 0.2F);
				}
			}
			case ChargingAnimal.CHARGING -> {
				faceTowards(direction);
				Vec3 dm = mob.getDeltaMovement();
				mob.setDeltaMovement(direction.x * mob.chargeSpeed(), dm.y, direction.z * mob.chargeSpeed());
				if (timer % 3 == 0) {
					level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.2, mob.getZ(), 2, 0.2, 0.05, 0.2,
							0.01);
				}
				for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class,
						mob.getBoundingBox().inflate(0.35).move(direction.scale(0.3)),
						e -> e != mob && e.isAlive() && e.getType() != mob.getType() && !e.isSpectator())) {
					DamageSource source = mob.damageSources().mobAttack(mob);
					if (hit.hurtServer(level, source, mob.chargeDamage())) {
						hit.knockback(mob.chargeKnockback(), -direction.x, -direction.z, source, mob.chargeDamage());
						hit.setDeltaMovement(hit.getDeltaMovement().add(0, 0.25, 0));
						hit.needsSync = true;
					}
					mob.playSound(mob instanceof AshRam ? CreatureSounds.RAM_HEADBUTT : SoundEvents.PLAYER_ATTACK_KNOCKBACK,
							1.0F, 1.0F);
					mob.onChargeHit();
					mob.setChargePhase(ChargingAnimal.IDLE);
					return;
				}
				if (mob.horizontalCollision) {
					mob.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.8F, 0.6F);
					level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(
							mob.blockPosition().offset((int) Math.round(direction.x), 0, (int) Math.round(direction.z)))),
							mob.getX() + direction.x * 0.6, mob.getY() + 0.5, mob.getZ() + direction.z * 0.6, 14, 0.2,
							0.3, 0.2, 0.1);
					if (mob.stunsOnWall()) {
						mob.setChargePhase(ChargingAnimal.STUNNED);
						timer = 45;
					} else {
						mob.setChargePhase(ChargingAnimal.IDLE);
					}
					mob.setDeltaMovement(direction.scale(-0.2).add(0, 0.2, 0));
					return;
				}
				if (--timer <= 0) {
					mob.setChargePhase(ChargingAnimal.IDLE);
				}
			}
			case ChargingAnimal.STUNNED -> {
				mob.getNavigation().stop();
				if (--timer <= 0) {
					mob.setChargePhase(ChargingAnimal.IDLE);
				}
			}
			default -> {
			}
		}
	}

	private void faceTowards(Vec3 to) {
		if (to.horizontalDistanceSqr() < 1.0E-4) {
			return;
		}
		float yaw = (float) (Math.atan2(to.z, to.x) * (180.0 / Math.PI)) - 90.0F;
		mob.setYRot(yaw);
		mob.yBodyRot = yaw;
		mob.yHeadRot = yaw;
	}
}
