package hu.kriwdi.intersolarsystem.vehicle;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ModItems;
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
		/** Light and quick; a 9-slot locker behind the seats; about 25 minutes flat out on a charge. */
		SCOUT(new double[][] {{0.42, -0.1}, {-0.42, -0.1}}, 0.62, 0.026, 4.2F, 0.92, 1, 25.0, false),
		/** Slower, a 27-slot cargo bed, about 20 minutes flat out, and a solar roof that charges it by day. */
		HAULER(new double[][] {{0.45, 0.55}, {-0.45, 0.55}, {0.45, -0.45}, {-0.45, -0.45}}, 0.52, 0.02, 3.2F, 1.0, 3,
				20.0, true);

		final double[][] seats;
		final double maxSpeed;
		final double acceleration;
		final float turnRate;
		final double seatHeight;
		final int cargoRows;
		/** Minutes of driving at full speed on a full battery. */
		final double range;
		final boolean solarRoof;

		Kind(double[][] seats, double maxSpeed, double acceleration, float turnRate, double seatHeight, int cargoRows,
				double range, boolean solarRoof) {
			this.seats = seats;
			this.maxSpeed = maxSpeed;
			this.acceleration = acceleration;
			this.turnRate = turnRate;
			this.seatHeight = seatHeight;
			this.cargoRows = cargoRows;
			this.range = range;
			this.solarRoof = solarRoof;
		}

		public int cargoSlots() {
			return cargoRows * 9;
		}

		public boolean solarRoof() {
			return solarRoof;
		}

		public int seatCount() {
			return seats.length;
		}
	}

	private static final EntityDataAccessor<Float> DATA_SPEED = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DATA_CHARGE = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> DATA_LIGHTS = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.BOOLEAN);
	/** Fitted attachments: 1 the drill, 2 the winch. */
	private static final EntityDataAccessor<Byte> DATA_GEAR = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<Boolean> DATA_DRILLING = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_TOWING = SynchedEntityData.defineId(Rover.class,
			EntityDataSerializers.BOOLEAN);
	public static final int GEAR_DRILL = 1;
	public static final int GEAR_WINCH = 2;
	/** Battery draw of a drill at work: a quarter of an hour on a full charge. */
	private static final double DRILL_DRAW = 1.0 / (15 * 60 * 20);
	private static final double GRAVITY = 0.08;
	/** Battery draw of the headlights: an hour on a full charge. */
	private static final double LIGHT_DRAW = 1.0 / (60 * 60 * 20);
	/** The hauler's solar roof: a full charge in 40 minutes of full sun. */
	private static final double SOLAR_CHARGE = 1.0 / (40 * 60 * 20);
	/** A charging station: a full charge in three minutes. */
	public static final double STATION_CHARGE = 1.0 / (3 * 60 * 20);
	/** A battery cell plugged in by hand. */
	public static final float CELL_CHARGE = 0.35F;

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
	private final SimpleContainer cargo;
	/** Server only: where the headlights' light blocks are now (removed again when they move or go out). */
	private final List<BlockPos> lit = new ArrayList<>();
	private int hornCooldown;
	private boolean warnedFlat;
	private @Nullable BlockPos drillAt;
	private float drillProgress;
	private java.util.@Nullable UUID towed;
	/** Client only: how far the wheels have turned (radians) and the steering angle, for the renderer. */
	public float wheelRot;
	public float wheelRotO;
	public float steer;
	public float steerO;

	public Rover(EntityType<? extends Rover> type, Level level, Kind kind) {
		super(type, level);
		this.kind = kind;
		this.blocksBuilding = true;
		this.cargo = new SimpleContainer(kind.cargoSlots()) {
			@Override
			public boolean stillValid(Player player) {
				return Rover.this.isAlive() && player.distanceToSqr(Rover.this) < 64.0;
			}
		};
	}

	public Kind kind() {
		return kind;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_SPEED, 0.0F);
		builder.define(DATA_CHARGE, 1.0F);
		builder.define(DATA_LIGHTS, false);
		builder.define(DATA_GEAR, (byte) 0);
		builder.define(DATA_DRILLING, false);
		builder.define(DATA_TOWING, false);
	}

	public boolean has(int gear) {
		return (entityData.get(DATA_GEAR) & gear) != 0;
	}

	public boolean drilling() {
		return entityData.get(DATA_DRILLING);
	}

	public boolean towing() {
		return entityData.get(DATA_TOWING);
	}

	/** Battery charge, 0..1. */
	public float charge() {
		return entityData.get(DATA_CHARGE);
	}

	public void setCharge(float charge) {
		entityData.set(DATA_CHARGE, Mth.clamp(charge, 0.0F, 1.0F));
	}

	public boolean lightsOn() {
		return entityData.get(DATA_LIGHTS);
	}

	public SimpleContainer cargo() {
		return cargo;
	}

	/** How many cargo slots hold something (for the driver's display). */
	public int cargoUsed() {
		int n = 0;
		for (int i = 0; i < cargo.getContainerSize(); i++) {
			if (!cargo.getItem(i).isEmpty()) {
				n++;
			}
		}
		return n;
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
			battery();
			if (tickCount % 4 == 0) {
				headlights((ServerLevel) level());
			}
			if (drilling()) {
				drill((ServerLevel) level());
			}
			if (towing()) {
				tow((ServerLevel) level());
			}
			if (hornCooldown > 0) {
				hornCooldown--;
			}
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
		boolean powered = charge() > 0.0F;
		if (inputUp && powered) {
			speed += kind.acceleration * grip;
		} else if (inputDown && powered) {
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
		if (Math.abs(speed) < 0.002 && !(powered && (inputUp || inputDown))) {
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
		ItemStack held = player.getItemInHand(hand);
		if (held.is(ModItems.BATTERY_CELL) && charge() < 0.99F) {
			if (!level().isClientSide()) {
				setCharge(charge() + CELL_CHARGE);
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
				}
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 0.6F,
						1.6F);
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("rover.intersolarsystem.charged",
							Math.round(charge() * 100)).withStyle(ChatFormatting.GREEN));
				}
			}
			return InteractionResult.SUCCESS;
		}
		int fit = held.is(Rovers.ROVER_DRILL) ? GEAR_DRILL : held.is(Rovers.ROVER_WINCH) ? GEAR_WINCH : 0;
		if (fit != 0) {
			if (!level().isClientSide() && player instanceof ServerPlayer sp) {
				if (has(fit)) {
					sp.sendOverlayMessage(Component.translatable("rover.intersolarsystem.gear.already"));
				} else {
					entityData.set(DATA_GEAR, (byte) (entityData.get(DATA_GEAR) | fit));
					if (!player.getAbilities().instabuild) {
						held.shrink(1);
					}
					level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.5F, 1.4F);
					sp.sendOverlayMessage(Component.translatable("rover.intersolarsystem.gear.fitted."
							+ (fit == GEAR_DRILL ? "drill" : "winch")).withStyle(ChatFormatting.GREEN));
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (held.is(ModItems.MULTITOOL) && player.isSecondaryUseActive() && entityData.get(DATA_GEAR) != 0) {
			// Unbolting the attachments.
			if (!level().isClientSide() && level() instanceof ServerLevel server) {
				if (has(GEAR_DRILL)) {
					spawnAtLocation(server, new ItemStack(Rovers.ROVER_DRILL));
				}
				if (has(GEAR_WINCH)) {
					spawnAtLocation(server, new ItemStack(Rovers.ROVER_WINCH));
				}
				entityData.set(DATA_GEAR, (byte) 0);
				entityData.set(DATA_DRILLING, false);
				entityData.set(DATA_TOWING, false);
				towed = null;
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.5F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		if (player.isSecondaryUseActive()) {
			// Crouching: open the cargo bed (or the scout's locker).
			if (!level().isClientSide()) {
				player.openMenu(new SimpleMenuProvider((id, inventory, p) -> kind.cargoRows == 3
						? ChestMenu.threeRows(id, inventory, cargo)
						: new ChestMenu(MenuType.GENERIC_9x1, id, inventory, cargo, 1),
						Component.translatable("rover.intersolarsystem.cargo." + kind.name().toLowerCase(java.util.Locale.ROOT))));
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.CHEST_OPEN, SoundSource.NEUTRAL, 0.5F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		}
		if (!level().isClientSide()) {
			return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS;
	}

	/** The driver's switches, from {@link RoverControls}. */
	void control(ServerPlayer player, RoverControls.Action action) {
		switch (action) {
			case LIGHTS -> {
				boolean on = !lightsOn();
				if (on && charge() <= 0.0F) {
					player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.flat"));
					return;
				}
				entityData.set(DATA_LIGHTS, on);
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.LEVER_CLICK, SoundSource.NEUTRAL, 0.5F,
						on ? 1.4F : 1.0F);
				if (!on) {
					clearLights((ServerLevel) level());
				}
			}
			case DRILL -> {
				if (!has(GEAR_DRILL)) {
					player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.gear.none.drill"));
					return;
				}
				boolean on = !drilling() && charge() > 0.0F;
				if (on && !drillAllowed()) {
					player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.drill.not_here"));
					return;
				}
				entityData.set(DATA_DRILLING, on);
				stopDrill((ServerLevel) level());
				level().playSound(null, getX(), getY(), getZ(), on ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT,
						SoundSource.NEUTRAL, 0.6F, 0.8F);
			}
			case TOW -> {
				if (!has(GEAR_WINCH)) {
					player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.gear.none.winch"));
					return;
				}
				if (towing()) {
					entityData.set(DATA_TOWING, false);
					towed = null;
					player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.tow.off"));
				} else {
					Rover target = null;
					double best = 10.0 * 10.0;
					for (Rover other : level().getEntitiesOfClass(Rover.class, getBoundingBox().inflate(10.0))) {
						double d = other.distanceToSqr(this);
						if (other != this && !other.isVehicle() && d < best) {
							best = d;
							target = other;
						}
					}
					if (target == null) {
						player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.tow.none"));
						return;
					}
					towed = target.getUUID();
					entityData.set(DATA_TOWING, true);
					player.sendOverlayMessage(Component.translatable("rover.intersolarsystem.tow.on")
							.withStyle(ChatFormatting.GREEN));
				}
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 0.8F, 0.7F);
			}
			case HORN -> {
				if (hornCooldown > 0 || charge() <= 0.0F) {
					return;
				}
				hornCooldown = 12;
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BASS, SoundSource.NEUTRAL, 2.5F,
						0.72F);
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_DIDGERIDOO, SoundSource.NEUTRAL,
						2.0F, 0.9F);
				level().gameEvent(player, net.minecraft.world.level.gameevent.GameEvent.INSTRUMENT_PLAY, position());
			}
		}
	}

	/** Server: the battery runs down as the rover drives and lights its way; the solar roof and stations charge it. */
	private void battery() {
		double draw = Math.abs(syncedSpeed()) / kind.maxSpeed / (kind.range * 60 * 20);
		if (lightsOn()) {
			draw += LIGHT_DRAW;
		}
		if (drillAt != null) {
			draw += DRILL_DRAW;
		}
		double gain = 0.0;
		if (kind.solarRoof && level().canSeeSky(blockPosition().above(2))) {
			gain += SOLAR_CHARGE * hu.kriwdi.intersolarsystem.body.Climate.daylight(level());
		}
		if (tickCount % 20 == 0 && RoverCharger.near(level(), blockPosition())) {
			gain += STATION_CHARGE * 20;
		}
		float before = charge();
		float after = (float) Mth.clamp(before - draw + gain, 0.0, 1.0);
		if (Math.abs(after - before) > 1e-7) {
			setCharge(after);
		}
		if (after <= 0.0F && before > 0.0F) {
			entityData.set(DATA_LIGHTS, false);
			entityData.set(DATA_DRILLING, false);
			stopDrill((ServerLevel) level());
			clearLights((ServerLevel) level());
			if (getControllingPassenger() instanceof ServerPlayer driver && !warnedFlat) {
				driver.sendSystemMessage(Component.translatable("rover.intersolarsystem.flat")
						.withStyle(ChatFormatting.GOLD));
			}
			warnedFlat = true;
		} else if (after > 0.05F) {
			warnedFlat = false;
		}
	}

	/** Test hook (smoke test): fits gear and runs the drill for some ticks. */
	void testDrill(ServerLevel level, int ticks) {
		entityData.set(DATA_GEAR, (byte) (entityData.get(DATA_GEAR) | GEAR_DRILL));
		entityData.set(DATA_DRILLING, true);
		for (int i = 0; i < ticks && drilling(); i++) {
			tickCount++;
			drill(level);
		}
		entityData.set(DATA_DRILLING, false);
	}

	private boolean drillAllowed() {
		var dim = level().dimension();
		return !dim.equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.INTERIOR)
				&& !dim.equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
	}

	/**
	 * Server: the drill on the front bumper bores through what is in the way, one block at a time (bumper height and
	 * the course above, as wide as the rover), harder rock taking longer; what it cuts goes into the cargo (or onto
	 * the ground when it is full). Never bedrock or anything unbreakable, nothing with contents, no fluids.
	 */
	private void drill(ServerLevel level) {
		if (charge() <= 0.0F || !drillAllowed()) {
			entityData.set(DATA_DRILLING, false);
			stopDrill(level);
			return;
		}
		if (drillAt == null || !drillable(level, drillAt)) {
			stopDrill(level);
			drillAt = nextDrillTarget(level);
			if (drillAt == null) {
				return;
			}
		}
		BlockState state = level.getBlockState(drillAt);
		float hardness = state.getDestroySpeed(level, drillAt);
		drillProgress += 1.0F / (8.0F + hardness * 14.0F);
		level.destroyBlockProgress(getId(), drillAt, Math.min(9, (int) (drillProgress * 10.0F)));
		if (tickCount % 5 == 0) {
			level.playSound(null, drillAt, state.getSoundType().getHitSound(), SoundSource.BLOCKS, 0.6F, 0.7F);
			level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(
					net.minecraft.core.particles.ParticleTypes.BLOCK, state), drillAt.getX() + 0.5, drillAt.getY() + 0.5,
					drillAt.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
		}
		if (drillProgress >= 1.0F) {
			java.util.List<ItemStack> drops = Block.getDrops(state, level, drillAt, null);
			level.destroyBlock(drillAt, false, this);
			for (ItemStack drop : drops) {
				ItemStack left = cargo.addItem(drop);
				if (!left.isEmpty()) {
					spawnAtLocation(level, left);
				}
			}
			stopDrill(level);
		}
	}

	private @Nullable BlockPos nextDrillTarget(ServerLevel level) {
		Vec3 forward = new Vec3(0.0, 0.0, 1.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
		Vec3 left = new Vec3(1.0, 0.0, 0.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
		double reach = getBbWidth() * 0.5 + 0.7;
		int half = 1;
		for (int dy = 0; dy <= 1; dy++) {
			for (int side = 0; side <= half * 2; side++) {
				int offset = side == 0 ? 0 : side % 2 == 1 ? (side + 1) / 2 : -(side / 2);
				Vec3 at = position().add(forward.scale(reach)).add(left.scale(offset * 0.9)).add(0.0, 0.5 + dy, 0.0);
				BlockPos pos = BlockPos.containing(at);
				if (drillable(level, pos)) {
					return pos;
				}
			}
		}
		return null;
	}

	private static boolean drillable(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		float hardness = state.getDestroySpeed(level, pos);
		return !state.isAir() && hardness >= 0.0F && hardness < 40.0F && !state.hasBlockEntity()
				&& state.getFluidState().isEmpty() && !state.is(Blocks.LIGHT);
	}

	private void stopDrill(ServerLevel level) {
		if (drillAt != null) {
			level.destroyBlockProgress(getId(), drillAt, -1);
		}
		drillAt = null;
		drillProgress = 0.0F;
	}

	/**
	 * Server: the winch's cable holds another rover a few blocks behind this one and drags it along (it follows on
	 * its own wheels, turning to trail); the cable snaps if it is pulled over a cliff or the two get too far apart.
	 */
	private void tow(ServerLevel level) {
		Entity entity = towed == null ? null : level.getEntity(towed);
		if (!(entity instanceof Rover other) || !other.isAlive() || other.isVehicle() || other.distanceToSqr(this) > 20 * 20) {
			entityData.set(DATA_TOWING, false);
			towed = null;
			if (getControllingPassenger() instanceof ServerPlayer driver) {
				driver.sendOverlayMessage(Component.translatable("rover.intersolarsystem.tow.lost"));
			}
			return;
		}
		Vec3 back = new Vec3(0.0, 0.0, -1.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
		double length = getBbWidth() * 0.5 + other.getBbWidth() * 0.5 + 1.6;
		Vec3 hitch = position().add(back.scale(getBbWidth() * 0.5));
		Vec3 offset = other.position().subtract(hitch);
		double distance = Math.sqrt(offset.x * offset.x + offset.z * offset.z);
		if (distance > length) {
			Vec3 pull = new Vec3(-offset.x, 0.0, -offset.z).normalize().scale(Math.min(0.8, distance - length));
			other.move(MoverType.SELF, pull);
			float yaw = (float) (Mth.atan2(-offset.x, offset.z) * Mth.RAD_TO_DEG);
			other.setYRot(Mth.approachDegrees(other.getYRot(), yaw + 180.0F, 6.0F));
		}
		if (tickCount % 4 == 0) {
			Vec3 a = hitch.add(0.0, 0.6, 0.0);
			Vec3 b = other.position().add(0.0, 0.6, 0.0);
			for (int i = 1; i < 6; i++) {
				Vec3 p = a.lerp(b, i / 6.0);
				level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x303030, 0.6F), p.x, p.y, p.z, 1,
						0.0, 0.0, 0.0, 0.0);
			}
		}
	}

	/**
	 * Server: the headlights light the way with invisible light blocks in the air ahead (and a dimmer one at the
	 * cabin), moved as the rover moves and removed when they go out; only ever placed into air.
	 */
	private void headlights(ServerLevel level) {
		if (!lightsOn()) {
			if (!lit.isEmpty()) {
				clearLights(level);
			}
			return;
		}
		Vec3 forward = new Vec3(0.0, 0.0, 1.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
		List<BlockPos> want = new ArrayList<>();
		List<Integer> levels = new ArrayList<>();
		double[][] spots = {{0.0, 9}, {5.0, 15}, {10.0, 13}};
		for (double[] spot : spots) {
			Vec3 at = position().add(forward.scale(spot[0])).add(0.0, 1.0, 0.0);
			BlockPos pos = BlockPos.containing(at);
			for (int dy = 0; dy <= 2; dy++) {
				BlockPos p = pos.above(dy);
				if (level.isLoaded(p) && (level.getBlockState(p).isAir() || lit.contains(p)
						&& level.getBlockState(p).is(Blocks.LIGHT))) {
					want.add(p);
					levels.add((int) spot[1]);
					break;
				}
			}
		}
		for (BlockPos old : List.copyOf(lit)) {
			if (!want.contains(old)) {
				removeLight(level, old);
				lit.remove(old);
			}
		}
		for (int i = 0; i < want.size(); i++) {
			BlockPos p = want.get(i);
			var state = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, levels.get(i));
			if (!level.getBlockState(p).equals(state)) {
				level.setBlock(p, state, Block.UPDATE_CLIENTS);
			}
			if (!lit.contains(p)) {
				lit.add(p);
			}
		}
	}

	private static void removeLight(ServerLevel level, BlockPos pos) {
		if (level.isLoaded(pos) && level.getBlockState(pos).is(Blocks.LIGHT)) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	private void clearLights(ServerLevel level) {
		for (BlockPos pos : lit) {
			removeLight(level, pos);
		}
		lit.clear();
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if (level() instanceof ServerLevel server) {
			clearLights(server);
			stopDrill(server);
		}
		super.remove(reason);
	}

	@Override
	protected void destroy(ServerLevel level, DamageSource source) {
		// The cargo spills out; the rover drops as an item that keeps its charge.
		for (int i = 0; i < cargo.getContainerSize(); i++) {
			ItemStack stack = cargo.removeItemNoUpdate(i);
			if (!stack.isEmpty()) {
				spawnAtLocation(level, stack);
			}
		}
		if (has(GEAR_DRILL)) {
			spawnAtLocation(level, new ItemStack(Rovers.ROVER_DRILL));
		}
		if (has(GEAR_WINCH)) {
			spawnAtLocation(level, new ItemStack(Rovers.ROVER_WINCH));
		}
		stopDrill(level);
		kill(level);
		if (level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.ENTITY_DROPS)) {
			ItemStack drop = new ItemStack(getDropItem());
			drop.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, getCustomName());
			Rovers.storeCharge(drop, charge());
			spawnAtLocation(level, drop);
		}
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
		output.putFloat("charge", charge());
		output.putBoolean("lights", lightsOn());
		output.putByte("gear", entityData.get(DATA_GEAR));
		NonNullList<ItemStack> items = NonNullList.withSize(cargo.getContainerSize(), ItemStack.EMPTY);
		for (int i = 0; i < items.size(); i++) {
			items.set(i, cargo.getItem(i));
		}
		ContainerHelper.saveAllItems(output, items);
		// The light blocks still standing, so a reload can clear them.
		output.store("lit", com.mojang.serialization.Codec.LONG.listOf(), lit.stream().map(BlockPos::asLong).toList());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		setCharge(input.getFloatOr("charge", 1.0F));
		entityData.set(DATA_LIGHTS, input.getBooleanOr("lights", false));
		entityData.set(DATA_GEAR, input.getByteOr("gear", (byte) 0));
		NonNullList<ItemStack> items = NonNullList.withSize(cargo.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		for (int i = 0; i < items.size(); i++) {
			cargo.setItem(i, items.get(i));
		}
		input.read("lit", com.mojang.serialization.Codec.LONG.listOf()).ifPresent(a -> {
			lit.clear();
			for (long l : a) {
				lit.add(BlockPos.of(l));
			}
		});
	}
}
