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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Deep Choir: a leviathan of the black sea under Rime's ice, forty metres of pale armoured body, a lure of living
 * light hanging before its jaws, rows of lamps along its flanks and barbels trailing from its chin. It roams the whole
 * sea; one old animal keeps to the water under the Ice Well.
 * <p>
 * Its hunt is a sequence a swimmer can read and survive: it <b>sings</b> (the song leaves swimmers half-blind and sick,
 * and every warm body in the water lights up for it), it <b>stalks</b> (circling at twenty metres, its heartbeat
 * growing louder), then it <b>charges</b> in a straight line at a point it has fixed, which a swimmer who moves aside
 * at the last moment can dodge; after a pass it <b>turns</b> slowly, open to a counterattack, then goes round again.
 * It will not leave the water; a resonator's pulse sends it away.
 */
public class DeepChoir extends Giant {
	private static final EntityDataAccessor<Boolean> DATA_SINGING = SynchedEntityData.defineId(DeepChoir.class,
			EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(DeepChoir.class,
			EntityDataSerializers.INT);
	public static final int ROAM = 0;
	public static final int STALK = 1;
	public static final int CHARGE = 2;
	public static final int TURN = 3;
	public static final int SONG_TICKS = 100;
	private static final double SONG_RANGE = 40.0;
	private static final double SENSE = 48.0;
	private static final double CHARGE_SPEED = 0.95;

	private @Nullable Vec3 home;
	private boolean resident;
	private double orbit;
	private int song;
	private int nextSong = 300;
	private int modeTime;
	private Vec3 chargeAt = Vec3.ZERO;
	private Vec3 chargeDir = Vec3.ZERO;
	private boolean hit;
	/** How close the charge came to its prey (for the dodge). */
	private double closest;

	public DeepChoir(EntityType<? extends DeepChoir> type, Level level) {
		super(type, level);
		this.xpReward = 120;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 360.0).add(Attributes.ATTACK_DAMAGE, 16.0)
				.add(Attributes.ARMOR, 14.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.MOVEMENT_SPEED, 0.3);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_SINGING, false);
		entityData.define(DATA_MODE, ROAM);
	}

	public boolean isSinging() {
		return entityData.get(DATA_SINGING);
	}

	/** ROAM, STALK, CHARGE or TURN. */
	public int mode() {
		return entityData.get(DATA_MODE);
	}

	/** The old one under the Ice Well: it stays, and keeps to that water. */
	public void makeResident(Vec3 well) {
		resident = true;
		home = well;
		setPersistenceRequired();
	}

	public boolean isResident() {
		return resident;
	}

	private void setMode(int mode) {
		entityData.set(DATA_MODE, mode);
		modeTime = 0;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putBoolean("resident", resident);
		if (home != null) {
			out.putDouble("home_x", home.x);
			out.putDouble("home_y", home.y);
			out.putDouble("home_z", home.z);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		resident = in.getBooleanOr("resident", false);
		double hx = in.getDoubleOr("home_x", Double.NaN);
		if (!Double.isNaN(hx)) {
			home = new Vec3(hx, in.getDoubleOr("home_y", 0), in.getDoubleOr("home_z", 0));
		}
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
			if (mode() != ROAM) {
				setMode(ROAM);
			}
			return;
		}
		setNoGravity(true);
		modeTime++;
		Player prey = huntable(level);
		Vec3 goal;
		double speed;
		double turn = 0.06;
		int mode = mode();
		if (isDeterred()) {
			if (mode != ROAM) {
				setMode(ROAM);
			}
			Vec3 away = position().subtract(deterredFrom).normalize();
			goal = position().add(away.scale(12)).add(0, -2, 0);
			speed = 0.55;
		} else if (mode == CHARGE) {
			// Straight at the point it fixed, and on past it: it does not steer once it has begun.
			goal = position().add(chargeDir.scale(10));
			speed = CHARGE_SPEED;
			turn = 0.25;
			if (prey != null) {
				closest = Math.min(closest, distanceTo(prey));
			}
			if (prey != null && !hit && distanceTo(prey) < 4.5) {
				doHurtTarget(level, prey);
				prey.push(chargeDir.scale(1.8).add(0, 0.4, 0));
				prey.syncVelocity = true;
				prey.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2, false, true, true));
				playSound(SoundEvents.ELDER_GUARDIAN_HURT, 3.0F, 0.35F);
				hit = true;
			}
			if (modeTime > 60 || position().subtract(chargeAt).dot(chargeDir) > 10 || horizontalCollision) {
				// A pass that went by close and missed: whoever it was swam aside in time.
				if (!hit && prey instanceof ServerPlayer sp && closest < 7) {
					hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(sp, "giants/dodge");
				}
				setMode(TURN);
			}
		} else if (mode == TURN) {
			// The long, slow turn after a pass: the moment to strike it or to swim for the shaft.
			goal = position().add(getDeltaMovement().normalize().scale(6)).add(0, Math.sin(modeTime * 0.05), 0);
			speed = 0.12;
			turn = 0.03;
			if (modeTime > 80) {
				setMode(prey != null ? STALK : ROAM);
			}
		} else if (mode == STALK && prey != null) {
			// Circling the swimmer at its depth, closer and faster as it works up to a pass.
			double a = Math.atan2(getZ() - prey.getZ(), getX() - prey.getX()) + 0.05;
			double r = Math.max(14, 22 - modeTime * 0.05);
			goal = prey.position().add(Math.cos(a) * r, prey.getBbHeight() / 2, Math.sin(a) * r);
			speed = 0.32 + Math.min(0.2, modeTime * 0.002);
			if (modeTime % 40 == 0) {
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE,
						2.0F + modeTime / 60.0F, 0.45F);
			}
			if (modeTime > 70 + random.nextInt(4) * 20 && distanceTo(prey) < 30) {
				// Fix the point: where the swimmer will be a second from now.
				chargeAt = prey.position().add(prey.getDeltaMovement().scale(12)).add(0, prey.getBbHeight() / 2, 0);
				chargeDir = chargeAt.subtract(position()).normalize();
				hit = false;
				closest = Double.MAX_VALUE;
				setMode(CHARGE);
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE,
						4.0F, 0.4F);
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE,
						2.0F, 0.5F);
			}
		} else {
			if (mode != ROAM) {
				setMode(ROAM);
			}
			if (prey != null && modeTime > 40) {
				setMode(STALK);
			}
			// Circling home, rising and falling slowly; a wanderer drifts its home along as it goes.
			orbit += resident ? 0.006 : 0.008;
			double r = resident ? 26 : 22;
			goal = home.add(Math.cos(orbit) * r, Math.sin(orbit * 2.7) * 3, Math.sin(orbit) * r);
			speed = 0.22;
			if (!resident && random.nextInt(600) == 0) {
				home = home.add(random.nextGaussian() * 24, 0, random.nextGaussian() * 24);
			}
		}
		Vec3 to = goal.subtract(position());
		Vec3 want = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(speed);
		Vec3 v = getDeltaMovement().lerp(want, turn);
		setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 1e-4) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			setYRot(Mth.rotLerp(mode() == CHARGE ? 0.4F : 0.15F, getYRot(), yaw));
			yBodyRot = getYRot();
			yHeadRot = getYRot();
			setXRot((float) (-Mth.atan2(v.y, Math.sqrt(v.horizontalDistanceSqr())) * Mth.RAD_TO_DEG));
		}
		sing(level);
	}

	/** A player in the water within reach (it does not sense anyone up on the ice). */
	private @Nullable Player huntable(ServerLevel level) {
		Player best = null;
		double bestD = SENSE * SENSE;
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
						// The echo: every swimmer it heard is marked for it, and anyone watching sees them lit.
						p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false, true));
					}
				}
			}
			if (song == 0) {
				entityData.set(DATA_SINGING, false);
				if (mode() == ROAM && huntable(level) != null) {
					setMode(STALK);
				}
			}
			return;
		}
		if (mode() == CHARGE) {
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
	public boolean removeWhenFarAway(double distance) {
		return !resident && super.removeWhenFarAway(distance);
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
