package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Brine eel: a pale, glowing-finned eel of Rime's sea, as long as a man. Eels come in small knots to anything that
 * moves in the water, nip and dart off, and come again; one is a nuisance, four are a danger to a diver short of
 * air. Out of water they flop and die. They follow the Deep Choir's song.
 */
public class BrineEel extends Monster {
	private @Nullable Vec3 drift;
	private int retreat;

	public BrineEel(EntityType<? extends BrineEel> type, Level level) {
		super(type, level);
		this.xpReward = 4;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.MOVEMENT_SPEED, 0.4);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public void travel(Vec3 input) {
		if (isInWater()) {
			move(MoverType.SELF, getDeltaMovement());
		} else {
			super.travel(input);
		}
	}

	@Override
	public void baseTick() {
		super.baseTick();
		if (!isInWater() && isAlive() && tickCount % 20 == 0 && level() instanceof ServerLevel sl) {
			hurtServer(sl, damageSources().dryOut(), 2.0F);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		setNoGravity(isInWater());
		if (!isInWater()) {
			return;
		}
		ServerPlayer prey = null;
		double bestD = 20 * 20;
		for (ServerPlayer p : level.players()) {
			if (!p.isCreative() && !p.isSpectator() && p.isInWater() && p.distanceToSqr(this) < bestD) {
				bestD = p.distanceToSqr(this);
				prey = p;
			}
		}
		Vec3 goal;
		double speed;
		if (prey != null && retreat <= 0) {
			goal = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
			speed = 0.42;
			if (distanceToSqr(prey) < 1.8 * 1.8) {
				doHurtTarget(level, prey);
				retreat = 30 + random.nextInt(30);
			}
		} else if (prey != null) {
			goal = position().add(position().subtract(prey.position()).normalize().scale(6));
			speed = 0.35;
		} else {
			if (drift == null || random.nextInt(60) == 0 || drift.distanceToSqr(position()) < 2) {
				drift = position().add(random.nextInt(17) - 8, random.nextInt(7) - 3, random.nextInt(17) - 8);
			}
			goal = drift;
			speed = 0.12;
		}
		if (retreat > 0) {
			retreat--;
		}
		Vec3 to = goal.subtract(position());
		Vec3 want = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(speed);
		// A sideways wiggle: eels swim in S-curves.
		Vec3 side = new Vec3(-want.z, 0, want.x).scale(Math.sin(tickCount * 0.45) * 0.6);
		Vec3 v = getDeltaMovement().lerp(want.add(side), 0.15);
		setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 1e-4) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			setYRot(Mth.rotLerp(0.3F, getYRot(), yaw));
			yBodyRot = getYRot();
			yHeadRot = getYRot();
		}
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 64 * 64;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return isInWater() ? SoundEvents.GUARDIAN_AMBIENT : SoundEvents.GUARDIAN_AMBIENT_LAND;
	}

	@Override
	protected float getSoundVolume() {
		return 0.4F;
	}

	@Override
	public float getVoicePitch() {
		return 1.6F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.GUARDIAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.GUARDIAN_DEATH;
	}
}
