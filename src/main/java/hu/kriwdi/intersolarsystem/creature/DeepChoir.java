package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Deep Choir: a leviathan of the black sea under Rime's ice, forty metres of pale, armoured body with rows of
 * lights along its flanks. It circles its stretch of the sea, singing; the song carries through the water and leaves a
 * swimmer half-blind and sick. Anything warm in the water it hunts: a pass at speed, a blow that can kill outright,
 * then a long turn for the next one. It will not leave the water. A resonator's pulse sends it away.
 */
public class DeepChoir extends Giant {
	private static final EntityDataAccessor<Boolean> DATA_SINGING = SynchedEntityData.defineId(DeepChoir.class,
			EntityDataSerializers.BOOLEAN);
	public static final int SONG_TICKS = 100;
	private static final double SONG_RANGE = 36.0;

	private @Nullable Vec3 home;
	private double orbit;
	private int song;
	private int nextSong = 300;
	private int pass;

	public DeepChoir(EntityType<? extends DeepChoir> type, Level level) {
		super(type, level);
		this.xpReward = 120;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 320.0).add(Attributes.ATTACK_DAMAGE, 15.0)
				.add(Attributes.ARMOR, 14.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.MOVEMENT_SPEED, 0.3);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_SINGING, false);
	}

	public boolean isSinging() {
		return entityData.get(DATA_SINGING);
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
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (home == null) {
			home = position();
			orbit = random.nextDouble() * Math.PI * 2;
		}
		if (!isInWater()) {
			// Beached on the ice or lifted into air: it thrashes back down.
			setNoGravity(false);
			return;
		}
		setNoGravity(true);
		Player prey = huntable(level);
		Vec3 goal;
		double speed;
		if (isDeterred()) {
			Vec3 away = position().subtract(deterredFrom).normalize();
			goal = position().add(away.scale(12)).add(0, -2, 0);
			speed = 0.55;
		} else if (prey != null && pass <= 0) {
			goal = prey.position().add(0, prey.getBbHeight() / 2, 0);
			speed = 0.5;
			if (distanceTo(prey) < 4.5) {
				doHurtTarget(level, prey);
				prey.push(getDeltaMovement().normalize().scale(1.6));
				playSound(SoundEvents.ELDER_GUARDIAN_HURT, 3.0F, 0.35F);
				pass = 80;
			}
		} else {
			// Circling home, rising and falling slowly.
			orbit += 0.008;
			goal = home.add(Math.cos(orbit) * 22, Math.sin(orbit * 2.7) * 3, Math.sin(orbit) * 22);
			speed = pass > 0 ? 0.45 : 0.22;
		}
		if (pass > 0) {
			pass--;
		}
		Vec3 to = goal.subtract(position());
		Vec3 want = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(speed);
		Vec3 v = getDeltaMovement().lerp(want, 0.06);
		setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 1e-4) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			setYRot(Mth.rotLerp(0.15F, getYRot(), yaw));
			yBodyRot = getYRot();
			yHeadRot = getYRot();
			setXRot((float) (-Mth.atan2(v.y, Math.sqrt(v.horizontalDistanceSqr())) * Mth.RAD_TO_DEG));
		}
		sing(level);
	}

	/** A player in the water within reach (it does not sense anyone up on the ice). */
	private @Nullable Player huntable(ServerLevel level) {
		Player best = null;
		double bestD = 40 * 40;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator() || !p.isInWater()) {
				continue;
			}
			double d = p.distanceToSqr(this);
			if (d < bestD) {
				bestD = d;
				best = p;
			}
		}
		return best;
	}

	private void sing(ServerLevel level) {
		if (song > 0) {
			song--;
			if (song % 20 == 0) {
				for (ServerPlayer p : level.players()) {
					if (p.isInWater() && p.distanceTo(this) < SONG_RANGE) {
						p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, true, true));
						p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160, 0, false, true, true));
					}
				}
			}
			if (song == 0) {
				entityData.set(DATA_SINGING, false);
			}
			return;
		}
		if (--nextSong <= 0) {
			song = SONG_TICKS;
			nextSong = 500 + random.nextInt(600);
			entityData.set(DATA_SINGING, true);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE,
					6.0F, 0.3F);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 4.0F,
					0.5F);
		}
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.ELDER_GUARDIAN_AMBIENT;
	}

	@Override
	protected float getSoundVolume() {
		return 4.0F;
	}

	@Override
	public float getVoicePitch() {
		return 0.3F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ELDER_GUARDIAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ELDER_GUARDIAN_DEATH;
	}
}
