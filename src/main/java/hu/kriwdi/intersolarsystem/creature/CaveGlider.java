package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * Cave glider: Hollow's membrane-winged flier, a ray as wide as a door that hangs from cavern roofs and glides through
 * the dark on the warm air from the deep. It hates light: a glider swoops at whoever carries a lamp into its cavern,
 * rakes and climbs away, and comes again until the light is gone or it is. In the dark it leaves people alone.
 */
public class CaveGlider extends Monster {
	private @Nullable Vec3 drift;
	private int climb;

	public CaveGlider(EntityType<? extends CaveGlider> type, Level level) {
		super(type, level);
		this.xpReward = 6;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.MOVEMENT_SPEED, 0.4)
				.add(Attributes.FLYING_SPEED, 0.6);
	}

	@Override
	public void travel(Vec3 input) {
		move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
		setDeltaMovement(getDeltaMovement().scale(0.96));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		ServerPlayer prey = null;
		double bestD = 28 * 28;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator() || p.distanceToSqr(this) > bestD) {
				continue;
			}
			// Light at the player (a lamp, a torch in hand lights the block) is what draws it.
			if (level.getBrightness(LightLayer.BLOCK, p.blockPosition().above()) >= 7 || p.isOnFire()) {
				bestD = p.distanceToSqr(this);
				prey = p;
			}
		}
		Vec3 goal;
		double speed;
		if (prey != null && climb <= 0) {
			goal = prey.position().add(0, prey.getBbHeight() * 0.7, 0);
			speed = 0.55;
			if (distanceToSqr(prey) < 2.0 * 2.0) {
				doHurtTarget(level, prey);
				climb = 50 + random.nextInt(40);
				playSound(SoundEvents.PHANTOM_BITE, 1.0F, 0.7F);
			}
		} else if (prey != null) {
			goal = prey.position().add(Math.cos(tickCount * 0.05) * 10, 8, Math.sin(tickCount * 0.05) * 10);
			speed = 0.35;
		} else {
			if (drift == null || random.nextInt(80) == 0 || drift.distanceToSqr(position()) < 3) {
				drift = position().add(random.nextInt(25) - 12, random.nextInt(9) - 4, random.nextInt(25) - 12);
			}
			goal = drift;
			speed = 0.18;
		}
		if (climb > 0) {
			climb--;
		}
		if (!level.getBlockState(BlockPos.containing(goal)).isAir()) {
			goal = goal.add(0, 2, 0);
		}
		Vec3 to = goal.subtract(position());
		Vec3 want = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(speed);
		Vec3 v = getDeltaMovement().lerp(want, 0.08);
		if (horizontalCollision) {
			v = v.add(0, 0.15, 0);
			drift = null;
		}
		setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 1e-4) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			setYRot(Mth.rotLerp(0.15F, getYRot(), yaw));
			yBodyRot = getYRot();
			yHeadRot = getYRot();
		}
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 64 * 64;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.PHANTOM_AMBIENT;
	}

	@Override
	protected float getSoundVolume() {
		return 0.5F;
	}

	@Override
	public float getVoicePitch() {
		return 0.6F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PHANTOM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PHANTOM_DEATH;
	}
}
