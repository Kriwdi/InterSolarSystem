package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.body.SuitWear;
import hu.kriwdi.intersolarsystem.ship.ShipState;
import hu.kriwdi.intersolarsystem.ship.ShipStateAccess;
import hu.kriwdi.intersolarsystem.ship.ShipSubsystem;

/**
 * The acid mist swarm of Venus's upper clouds: tens of thousands of floating motes, each a droplet of sulphuric acid in
 * a skin of something alive, that move as one. The swarm takes shapes: a loose sphere as it drifts, a ring round
 * whatever it has found, a slow spiral, then an arrowhead as it dives through. Inside it a suit's seams are eaten
 * (wear, fast) and skin burns; parked near a landed ship it etches the hull armour. Blades and arrows only thin it a
 * little; a sonic pulse breaks it up entirely, the motes scatter and drift, and it takes a long time to come together.
 */
public class AcidSwarm extends Giant {
	private static final EntityDataAccessor<Integer> DATA_SHAPE = SynchedEntityData.defineId(AcidSwarm.class,
			EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_MOTES = SynchedEntityData.defineId(AcidSwarm.class,
			EntityDataSerializers.INT);
	public static final int SPHERE = 0;
	public static final int RING = 1;
	public static final int SPIRAL = 2;
	public static final int ARROW = 3;
	public static final int SCATTERED = 4;
	public static final int MAX_MOTES = 160;
	private static final double SENSE = 36.0;

	private @Nullable Vec3 home;
	private int shapeTime;
	private Vec3 diveDir = Vec3.ZERO;
	private int etch;

	public AcidSwarm(EntityType<? extends AcidSwarm> type, Level level) {
		super(type, level);
		this.xpReward = 40;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.ATTACK_DAMAGE, 2.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.3);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_SHAPE, SPHERE);
		entityData.define(DATA_MOTES, MAX_MOTES);
	}

	public int shape() {
		return entityData.get(DATA_SHAPE);
	}

	/** How many motes the renderer draws: thinned as it is hurt. */
	public int motes() {
		return entityData.get(DATA_MOTES);
	}

	private void setShape(int shape) {
		if (shape() != shape) {
			entityData.set(DATA_SHAPE, shape);
			shapeTime = 0;
		}
	}

	@Override
	public void travel(Vec3 input) {
		move(MoverType.SELF, getDeltaMovement());
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (home == null) {
			home = position();
		}
		shapeTime++;
		entityData.set(DATA_MOTES, Math.max(24, Math.round(MAX_MOTES * getHealth() / getMaxHealth())));
		Player prey = prey(level);
		Vec3 goal;
		double speed;
		if (isDeterred()) {
			setShape(SCATTERED);
			goal = position().add(position().subtract(deterredFrom).normalize().scale(8)).add(0, 1, 0);
			speed = 0.25;
		} else if (shape() == SCATTERED && shapeTime < 200) {
			// Coming back together, slowly.
			goal = position();
			speed = 0.0;
		} else if (prey == null) {
			setShape(SPHERE);
			double a = tickCount * 0.004 + getId();
			goal = home.add(Math.cos(a) * 20, Math.sin(a * 1.7) * 4, Math.sin(a) * 20);
			speed = 0.12;
		} else if (shape() == ARROW) {
			goal = position().add(diveDir.scale(6));
			speed = 0.6;
			if (shapeTime > 40) {
				setShape(RING);
			}
		} else if (shape() == RING || shape() == SPIRAL) {
			// Round the prey, closing, then the dive.
			double a = Math.atan2(getZ() - prey.getZ(), getX() - prey.getX()) + 0.08;
			double r = shape() == RING ? 9 : 5;
			goal = prey.position().add(Math.cos(a) * r, 1.5, Math.sin(a) * r);
			speed = 0.3;
			if (shapeTime > 80) {
				if (shape() == RING) {
					setShape(SPIRAL);
				} else {
					diveDir = prey.position().add(0, 1, 0).subtract(position()).normalize();
					setShape(ARROW);
					level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEEHIVE_WORK, SoundSource.HOSTILE, 3.0F,
							0.5F);
				}
			}
		} else {
			setShape(RING);
			goal = prey.position().add(0, 2, 0);
			speed = 0.3;
		}
		Vec3 to = goal.subtract(position());
		Vec3 want = to.lengthSqr() < 1e-3 ? Vec3.ZERO : to.normalize().scale(speed);
		setDeltaMovement(getDeltaMovement().lerp(want, shape() == ARROW ? 0.3 : 0.08));
		Vec3 v = getDeltaMovement();
		if (v.horizontalDistanceSqr() > 1e-4) {
			setYRot((float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F);
			yBodyRot = getYRot();
		}
		if (shape() != SCATTERED && tickCount % 10 == 0) {
			corrode(level);
		}
		if (tickCount % 40 == 0) {
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEEHIVE_WORK, SoundSource.HOSTILE, 1.2F, 0.3F);
		}
	}

	/** Inside the swarm: suits wear fast, skin burns; near the landed ship, the hull armour is etched. */
	private void corrode(ServerLevel level) {
		double r = shape() == ARROW ? 3.0 : 4.0;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator() || p.distanceTo(this) > r) {
				continue;
			}
			SuitWear.wear(p, 0.008F);
			p.hurtServer(level, damageSources().mobAttack(this), shape() == ARROW ? 3.0F : 1.0F);
			p.sendOverlayMessage(Component.translatable("creature.intersolarsystem.acid_swarm.corroding")
					.withStyle(net.minecraft.ChatFormatting.YELLOW));
			level.sendParticles(ParticleTypes.SNEEZE, p.getX(), p.getY() + 1, p.getZ(), 6, 0.4, 0.6, 0.4, 0.01);
		}
		if (++etch % 10 != 0) {
			return;
		}
		ShipState state = ShipStateAccess.get(level.getServer());
		state.landingSite().ifPresent(site -> {
			if (site.dimension().equals(level.dimension().identifier().toString())
					&& position().distanceTo(new Vec3(site.x(), site.y(), site.z())) < 18) {
				state.setCondition(ShipSubsystem.HULL_ARMOR, state.condition(ShipSubsystem.HULL_ARMOR) - 1);
				for (ServerPlayer p : level.players()) {
					if (p.distanceTo(this) < 48) {
						p.sendOverlayMessage(Component.translatable("creature.intersolarsystem.acid_swarm.hull",
								state.condition(ShipSubsystem.HULL_ARMOR)).withStyle(net.minecraft.ChatFormatting.GOLD));
					}
				}
			}
		});
	}

	private @Nullable Player prey(ServerLevel level) {
		Player best = null;
		double bestD = SENSE * SENSE;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator()) {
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

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (shape() == SCATTERED) {
			return false;
		}
		// A blade or an arrow passes through a cloud: only a little of it is lost.
		boolean projectile = source.getDirectEntity() != source.getEntity();
		return super.hurtServer(level, source, projectile ? amount * 0.25F : amount * 0.6F);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.BEEHIVE_EXIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.BEEHIVE_SHEAR;
	}
}
