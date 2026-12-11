package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The sky whale of the gas giants: a gas-bag the size of a house drifting over the cloud decks of Jupiter and Saturn,
 * a fringe of feeding tendrils under it and two rows of lightning sacs along its flanks. It has no quarrel with anyone.
 * It soaks charge out of the storms; when the sacs are full (they glow brighter and brighter) it lets it go as a ring of
 * lightning round itself, and anything that hurts it gets the whole charge at once.
 * <p>
 * Its back is broad and rough: a player can climb on (use it; up to four ride) and be carried across the deck, and a
 * rider with an empty bottle can milk a charged sac for bottled lightning. Sneak to climb off, over the clouds.
 */
public class SkyWhale extends Giant {
	private static final EntityDataAccessor<Integer> DATA_CHARGE = SynchedEntityData.defineId(SkyWhale.class,
			EntityDataSerializers.INT);
	public static final int FULL = 100;
	/** Where riders sit along the spine, front to back (model space, blocks from the centre). */
	private static final double[] SEATS = {-2.2, -0.7, 0.8, 2.3};
	/** The whale keeps to this band over the deck it was born over. */
	private static final double CRUISE = 14.0;

	private @Nullable Vec3 home;
	private double heading;
	private double cruiseY;
	private int nextDischarge;

	public SkyWhale(EntityType<? extends SkyWhale> type, Level level) {
		super(type, level);
		this.xpReward = 40;
		setNoGravity(true);
		this.heading = random.nextDouble() * Math.PI * 2;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 240.0).add(Attributes.ARMOR, 4.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0)
				.add(Attributes.MOVEMENT_SPEED, 0.15).add(Attributes.FLYING_SPEED, 0.15);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_CHARGE, 0);
	}

	/** 0 to {@link #FULL}: how full the lightning sacs are (they glow with it). */
	public int charge() {
		return entityData.get(DATA_CHARGE);
	}

	public void setCharge(int charge) {
		entityData.set(DATA_CHARGE, Mth.clamp(charge, 0, FULL));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("charge", charge());
		out.putDouble("cruise_y", cruiseY);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		setCharge(in.getIntOr("charge", 0));
		cruiseY = in.getDoubleOr("cruise_y", 0.0);
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state,
			BlockPos pos) {
	}

	@Override
	public void travel(Vec3 input) {
		move(MoverType.SELF, getDeltaMovement());
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (home == null) {
			home = position();
		}
		if (cruiseY == 0.0) {
			cruiseY = getY();
		}
		// Drift: a slow heading that wanders, pulled back towards home if it strays far; a long swell up and down.
		heading += (random.nextDouble() - 0.5) * 0.02;
		Vec3 off = position().subtract(home);
		if (off.horizontalDistanceSqr() > 120 * 120) {
			double back = Math.atan2(-off.z, -off.x);
			heading = Mth.lerp(0.02, heading, heading + Mth.wrapDegrees((back - heading) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD);
		}
		double speed = isDeterred() ? 0.35 : 0.12;
		if (isDeterred()) {
			Vec3 away = position().subtract(deterredFrom);
			heading = Math.atan2(away.z, away.x);
		}
		double swell = Math.sin(tickCount * 0.01) * CRUISE * 0.3;
		double dy = Mth.clamp((cruiseY + swell - getY()) * 0.02, -0.05, 0.05);
		Vec3 want = new Vec3(Math.cos(heading) * speed, dy, Math.sin(heading) * speed);
		Vec3 v = getDeltaMovement().lerp(want, 0.03);
		if (horizontalCollision) {
			heading += Math.PI * 0.5;
			v = v.add(0, 0.05, 0);
		}
		setDeltaMovement(v);
		if (v.horizontalDistanceSqr() > 1e-5) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			setYRot(Mth.rotLerp(0.03F, getYRot(), yaw));
			yBodyRot = getYRot();
			yHeadRot = getYRot();
		}
		// The sacs fill: faster when the deck below is stormy (the weather of the gas giants is always some storm).
		if (tickCount % 20 == 0) {
			setCharge(charge() + 1 + (level.isThundering() ? 2 : 0));
		}
		if (charge() >= FULL && --nextDischarge <= 0) {
			discharge(level, null);
		}
		if (charge() > 70 && tickCount % 10 == 0) {
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + getBbHeight() * 0.4, getZ(), 6,
					getBbWidth() * 0.4, getBbHeight() * 0.3, getBbWidth() * 0.4, 0.05);
		}
		if (tickCount % 160 == 0) {
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.NEUTRAL, 3.0F,
					0.2F + random.nextFloat() * 0.1F);
		}
	}

	/**
	 * Lets the charge go: a ring of bolts round the whale (its riders are spared; it learned not to burn its back), or,
	 * at an attacker, all of it on them.
	 */
	public void discharge(ServerLevel level, @Nullable Entity at) {
		int bolts = at != null ? 2 : 3 + random.nextInt(3);
		for (int i = 0; i < bolts; i++) {
			Vec3 p;
			if (at != null) {
				p = at.position();
			} else {
				double a = random.nextDouble() * Math.PI * 2;
				double d = 6 + random.nextDouble() * 8;
				p = position().add(Math.cos(a) * d, -2 - random.nextDouble() * 6, Math.sin(a) * d);
			}
			LightningBolt bolt = net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
			if (bolt != null) {
				bolt.snapTo(p.x, p.y, p.z);
				bolt.setVisualOnly(false);
				level.addFreshEntity(bolt);
			}
		}
		setCharge(at != null ? charge() / 3 : 10);
		nextDischarge = 40 + random.nextInt(80);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) {
			return false;
		}
		boolean hurt = super.hurtServer(level, source, amount);
		Entity attacker = source.getEntity();
		if (hurt && attacker != null && !hasPassenger(attacker) && charge() > 20) {
			discharge(level, attacker);
		}
		if (hurt) {
			cruiseY += 6;
		}
		return hurt;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (held.is(Items.GLASS_BOTTLE) && (hasPassenger(player) || distanceTo(player) < 6)) {
			if (!(level() instanceof ServerLevel level)) {
				return InteractionResult.SUCCESS;
			}
			if (charge() < 40) {
				player.sendOverlayMessage(Component.translatable("creature.intersolarsystem.sky_whale.flat"));
				return InteractionResult.CONSUME;
			}
			setCharge(charge() - 40);
			held.consume(1, player);
			ItemStack bottle = new ItemStack(CreatureItems.BOTTLED_LIGHTNING);
			player.getInventory().placeItemBackInInventory(bottle, net.minecraft.util.Prediction.SERVER_ONLY);
			player.hurtServer(level, damageSources().lightningBolt(), 2.0F);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 1.0F,
					1.6F);
			return InteractionResult.CONSUME;
		}
		if (!player.isSecondaryUseActive() && getPassengers().size() < SEATS.length && !hasPassenger(player)) {
			if (!level().isClientSide()) {
				player.startRiding(this);
				player.sendOverlayMessage(Component.translatable("creature.intersolarsystem.sky_whale.aboard"));
				if (player instanceof ServerPlayer sp) {
					hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(sp, "giants/whale_rider");
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return passenger instanceof Player && getPassengers().size() < SEATS.length;
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		int seat = Math.max(0, getPassengers().indexOf(passenger));
		return new Vec3(seat % 2 == 0 ? 0.5 : -0.5, dimensions.height() * 0.92, SEATS[seat]).yRot(
				-getYRot() * Mth.DEG_TO_RAD);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return !isVehicle() && super.removeWhenFarAway(distance);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ELDER_GUARDIAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ELDER_GUARDIAN_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 3.0F;
	}

	@Override
	public float getVoicePitch() {
		return 0.25F;
	}
}
