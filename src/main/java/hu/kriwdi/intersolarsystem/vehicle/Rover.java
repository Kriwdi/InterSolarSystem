package hu.kriwdi.intersolarsystem.vehicle;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.space.SpaceEnvironment;

/**
 * A drivable rover: the scout (two seats side by side, four wheels) and the hauler (two rows of two, six wheels, a
 * cargo bed). Driven like a car: W/S throttle and reverse, A/D steer (only while rolling), space brakes; it climbs
 * single blocks, falls as lightly as the world it is on, and keeps rolling down slopes it cannot hold.
 *
 * <p>As with a boat, the driver's client moves it and the server takes the positions it sends; without a driver the
 * server lets it coast to a stop.
 */
public class Rover extends VehicleEntity {
	/** Seats in blocks (x to the left, z forward), driver first; the speeds in blocks per tick. */
	public enum Kind {
		SCOUT(new double[][] {{0.42, -0.1}, {-0.42, -0.1}}, 0.62, 0.026, 4.2F, 0.92),
		HAULER(new double[][] {{0.45, 0.55}, {-0.45, 0.55}, {0.45, -0.45}, {-0.45, -0.45}}, 0.52, 0.02, 3.2F, 1.0);

		final double[][] seats;
		final double maxSpeed;
		final double acceleration;
		final float turnRate;
		final double seatHeight;

		Kind(double[][] seats, double maxSpeed, double acceleration, float turnRate, double seatHeight) {
			this.seats = seats;
			this.maxSpeed = maxSpeed;
			this.acceleration = acceleration;
			this.turnRate = turnRate;
			this.seatHeight = seatHeight;
		}

		public int seatCount() {
			return seats.length;
		}
	}

	private static final EntityDataAccessor<Float> DATA_SPEED = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.FLOAT);
	private static final double GRAVITY = 0.08;

	private final Kind kind;
	private boolean inputLeft;
	private boolean inputRight;
	private boolean inputUp;
	private boolean inputDown;
	private boolean inputBrake;
	/** Signed speed along the heading, blocks per tick. */
	private double speed;
	private float deltaRotation;
	private int engineSound;
	private @Nullable Vec3 lastPos;
	/** Client only: how far the wheels have turned (radians) and the steering angle, for the renderer. */
	public float wheelRot;
	public float wheelRotO;
	public float steer;
	public float steerO;

	public Rover(EntityType<? extends Rover> type, Level level, Kind kind) {
		super(type, level);
		this.kind = kind;
		this.blocksBuilding = true;
	}

	public Kind kind() {
		return kind;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_SPEED, 0.0F);
	}

	@Override
	protected Item getDropItem() {
		return kind == Kind.SCOUT ? Rovers.SCOUT_ROVER_ITEM : Rovers.HAULER_ROVER_ITEM;
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(getDropItem());
	}

	@Override
	protected InterpolationHandler createInterpolationHandler() {
		return LinearInterpolationHandler.create(this, 3);
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		return true;
	}

	@Override
	public boolean canCollideWith(Entity entity) {
		return (entity.canBeCollidedWith(this) || entity.isPushable()) && !isPassengerOfSameVehicle(entity);
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public float maxUpStep() {
		return 1.1F;
	}

	@Override
	protected double getDefaultGravity() {
		return GRAVITY * SpaceEnvironment.gravityScale(level().dimension());
	}

	public void setInput(boolean left, boolean right, boolean up, boolean down, boolean brake) {
		this.inputLeft = left;
		this.inputRight = right;
		this.inputUp = up;
		this.inputDown = down;
		this.inputBrake = brake;
	}

	/** Signed speed as the driver last sent it (blocks per tick), for every client's wheels and gauges. */
	public float syncedSpeed() {
		return entityData.get(DATA_SPEED);
	}

	@Override
	public void tick() {
		if (getHurtTime() > 0) {
			setHurtTime(getHurtTime() - 1);
		}
		if (getDamage() > 0.0F) {
			setDamage(getDamage() - 1.0F);
		}
		super.tick();
		if (isLocalInstanceAuthoritative()) {
			drive();
			move(MoverType.SELF, getDeltaMovement());
			if (horizontalCollision) {
				// Hit a wall (or a step higher than a block): the rover stops dead instead of grinding along it.
				speed *= 0.3;
			}
		} else {
			setDeltaMovement(Vec3.ZERO);
			deltaRotation = 0.0F;
		}
		applyEffectsFromBlocks();
		if (level().isClientSide()) {
			animateWheels();
		} else {
			measureSpeed();
			engineNoise();
			pushOthers();
		}
	}

	/** Throttle, brakes, steering and gravity, run where the rover is simulated. */
	private void drive() {
		boolean driven = getControllingPassenger() instanceof Player;
		if (!driven) {
			setInput(false, false, false, false, false);
		}
		double gravityScale = SpaceEnvironment.gravityScale(level().dimension());
		// Less weight, less grip: on the Moon the rover skids where it would hold on Earth.
		double grip = onGround() ? Mth.clamp(0.35 + gravityScale * 0.65, 0.35, 1.0) : 0.05;
		if (inputUp) {
			speed += kind.acceleration * grip;
		} else if (inputDown) {
			speed -= (speed > 0.02 ? kind.acceleration * 2.0 : kind.acceleration * 0.7) * grip;
		} else {
			speed *= onGround() ? 0.965 : 0.995;
		}
		if (inputBrake) {
			speed *= 1.0 - 0.18 * grip;
		}
		if (isInWater()) {
			speed *= 0.85;
		}
		speed = Mth.clamp(speed, -kind.maxSpeed * 0.35, kind.maxSpeed);
		if (Math.abs(speed) < 0.002 && !inputUp && !inputDown) {
			speed = 0.0;
		}
		// Steering bites with speed (no turning on the spot), a little less at full speed.
		float steering = (inputLeft ? -1.0F : 0.0F) + (inputRight ? 1.0F : 0.0F);
		double rolling = Math.min(1.0, Math.abs(speed) / 0.12) * (1.0 - 0.35 * Math.abs(speed) / kind.maxSpeed);
		deltaRotation = (float) (steering * kind.turnRate * rolling * Math.signum(speed) * (0.5 + grip * 0.5));
		setYRot(getYRot() + deltaRotation);
		Vec3 forward = new Vec3(0.0, 0.0, 1.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
		Vec3 motion = getDeltaMovement();
		double vy = motion.y - getGravity();
		if (onGround() && vy < 0) {
			vy = Math.max(vy, -0.2);
		}
		if (isInWater()) {
			vy = Math.max(vy * 0.8, -0.1);
		}
		// Sideways slide dies out with grip; on the ground the rover goes where it points.
		Vec3 side = new Vec3(motion.x, 0.0, motion.z).subtract(forward.scale(forward.dot(new Vec3(motion.x, 0.0, motion.z))));
		Vec3 horizontal = forward.scale(speed).add(side.scale(1.0 - grip));
		setDeltaMovement(horizontal.x, vy, horizontal.z);
	}

	private void animateWheels() {
		wheelRotO = wheelRot;
		steerO = steer;
		float v = isLocalInstanceAuthoritative() ? (float) speed : syncedSpeed();
		wheelRot += v / 0.32F;
		float yawChange = Mth.wrapDegrees(getYRot() - yRotO);
		steer += (Mth.clamp(yawChange / kind.turnRate, -1.0F, 1.0F) * 0.45F * Math.signum(v == 0 ? 1 : v) - steer) * 0.35F;
	}

	private void engineNoise() {
		float v = Math.abs(syncedSpeed());
		if (v < 0.02F || --engineSound > 0) {
			return;
		}
		engineSound = 14;
		level().playSound(null, getX(), getY(), getZ(), SoundEvents.MINECART_RIDING, SoundSource.NEUTRAL,
				0.12F + v * 0.4F, 0.55F + v * 0.9F);
	}

	/** Shoves mobs and players it runs into (it does not pick them up like a boat). */
	private void pushOthers() {
		List<Entity> entities = level().getEntities(this, getBoundingBox().inflate(0.2, -0.01, 0.2),
				e -> e.isPushable() && !e.isPassengerOfSameVehicle(this) && !hasPassenger(e));
		for (Entity entity : entities) {
			push(entity);
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		InteractionResult result = super.interact(player, hand, location);
		if (result != InteractionResult.PASS) {
			return result;
		}
		if (player.isSecondaryUseActive()) {
			return InteractionResult.PASS;
		}
		if (!level().isClientSide()) {
			return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return getPassengers().size() < kind.seatCount();
	}

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		int index = Math.max(0, getPassengers().indexOf(passenger));
		double[] seat = kind.seats[Math.min(index, kind.seats.length - 1)];
		return new Vec3(seat[0], kind.seatHeight - 0.35, seat[1]).yRot(-getYRot() * Mth.DEG_TO_RAD);
	}

	@Override
	protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
		super.positionRider(passenger, moveFunction);
		if (passenger.isLocalInstanceAuthoritative()) {
			passenger.setYRot(passenger.getYRot() + deltaRotation);
			passenger.setYHeadRot(passenger.getYHeadRot() + deltaRotation);
		}
		clampRotation(passenger);
	}

	private float clampRotation(Entity passenger) {
		passenger.setYBodyRot(getYRot());
		if (passenger instanceof Mob mob) {
			passenger.setYRot(getYRot());
			mob.clampHeadRotationToBody();
			return 0.0F;
		}
		float delta = Mth.wrapDegrees(passenger.getYRot() - getYRot());
		float clamped = Mth.clamp(delta, -105.0F, 105.0F);
		passenger.setYRot(passenger.getYRot() + clamped - delta);
		return clamped - delta;
	}

	@Override
	public void onPassengerTurned(Entity passenger) {
		passenger.yRotO += clampRotation(passenger);
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		// Out on the side of the seat, else anywhere free around the rover.
		int index = Math.max(0, getPassengers().indexOf(passenger));
		double side = kind.seats[Math.min(index, kind.seats.length - 1)][0] >= 0 ? 1.0 : -1.0;
		for (double s : new double[] {side, -side}) {
			Vec3 out = new Vec3(s * (getBbWidth() * 0.5 + 0.7), 0.0, 0.0).yRot(-getYRot() * Mth.DEG_TO_RAD)
					.add(position());
			for (int dy = 1; dy >= -1; dy--) {
				BlockPos pos = BlockPos.containing(out.x, getY() + dy, out.z);
				double floor = level().getBlockFloorHeight(pos);
				if (DismountHelper.isBlockFloorValid(floor)) {
					Vec3 target = new Vec3(out.x, pos.getY() + floor, out.z);
					if (DismountHelper.canDismountTo(level(), target, passenger, passenger.getPose())) {
						return target;
					}
				}
			}
		}
		return super.getDismountLocationForPassenger(passenger);
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
		if (onGround) {
			resetFallDistance();
		} else if (ya < 0.0) {
			fallDistance -= (float) ya;
		}
	}

	/**
	 * The server's view of the speed (the driver's client moves the rover): how far it went along its heading since
	 * the last tick, smoothed, synced for the other clients' wheels and the engine sound.
	 */
	private void measureSpeed() {
		if (lastPos == null) {
			lastPos = position();
		}
		Vec3 forward = new Vec3(0.0, 0.0, 1.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
		double moved = Mth.clamp(position().subtract(lastPos).dot(forward), -kind.maxSpeed, kind.maxSpeed * 1.5);
		lastPos = position();
		float current = syncedSpeed();
		float next = current + (float) (moved - current) * 0.5F;
		if (Math.abs(next - current) > 0.004F || (next == 0.0F) != (current == 0.0F)) {
			entityData.set(DATA_SPEED, Math.abs(next) < 0.003F ? 0.0F : next);
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}
}
