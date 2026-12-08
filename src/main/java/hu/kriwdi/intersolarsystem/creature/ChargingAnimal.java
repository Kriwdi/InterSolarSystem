package hu.kriwdi.intersolarsystem.creature;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/**
 * A herd animal that defends itself with a charge (see {@link ChargeGoal}): the boar and the ram. The phase of the
 * charge is synced, so the model can lower the head while pawing the ground, gallop and stagger after hitting a wall.
 */
public abstract class ChargingAnimal extends Animal {
	public static final byte IDLE = 0;
	public static final byte WINDUP = 1;
	public static final byte CHARGING = 2;
	public static final byte STUNNED = 3;

	private static final EntityDataAccessor<Byte> DATA_CHARGE = SynchedEntityData.defineId(ChargingAnimal.class,
			EntityDataSerializers.BYTE);

	/** Client: ticks since the phase last changed, for smooth head and leg poses. */
	public int phaseTicks;
	private byte lastPhase;

	protected ChargingAnimal(EntityType<? extends ChargingAnimal> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_CHARGE, IDLE);
	}

	public byte chargePhase() {
		return this.entityData.get(DATA_CHARGE);
	}

	public void setChargePhase(byte phase) {
		this.entityData.set(DATA_CHARGE, phase);
	}

	@Override
	public void tick() {
		super.tick();
		byte phase = chargePhase();
		if (phase != lastPhase) {
			lastPhase = phase;
			phaseTicks = 0;
		} else {
			phaseTicks++;
		}
		if (level().isClientSide() && phase == STUNNED && tickCount % 4 == 0) {
			// Stars over the head of a boar that ran into a wall.
			level().addParticle(net.minecraft.core.particles.ParticleTypes.CRIT, getX(), getEyeY() + 0.4, getZ(),
					(random.nextDouble() - 0.5) * 0.2, 0.05, (random.nextDouble() - 0.5) * 0.2);
		}
	}

	/** Damage and knock-back of a charge that connects. */
	public abstract float chargeDamage();

	public abstract double chargeKnockback();

	/** Blocks per tick while charging. */
	public abstract double chargeSpeed();

	/** Ticks of pawing the ground before the run. */
	public abstract int windupTicks();

	/** Whether running into a wall stuns it for a moment. */
	public abstract boolean stunsOnWall();

	/** Called when a charge hit something (the ram backs off after one blow). */
	protected void onChargeHit() {
	}
}
