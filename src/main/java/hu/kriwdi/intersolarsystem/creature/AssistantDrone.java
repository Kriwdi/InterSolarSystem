package hu.kriwdi.intersolarsystem.creature;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.body.Body;
import hu.kriwdi.intersolarsystem.body.BodyState;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;

/**
 * The assistant drone ("Pip"): a little helper built from salvage, bound to the one who switched it on. It hovers at
 * its owner's shoulder and
 *
 * <ul>
 * <li>lights the way: in the dark its lamp gives its owner night vision;</li>
 * <li>watches the body: radiation, heat and cold, air, wounds; it calls out a warning before they kill (at most once a
 * minute for each);</li>
 * <li>in collect mode, fetches loose items within eight blocks into its owner's pockets;</li>
 * <li>follows through doors and portals: it docks when its owner leaves the world, and is waiting in the next.</li>
 * </ul>
 *
 * It runs on a battery: one charge per half minute of work, a battery cell gives back fifty; flat, it sinks to the
 * ground and waits. Right-click: its panel; sneak-right-click by its owner: back into the pocket (battery kept).
 */
public class AssistantDrone extends PathfinderMob {
	public static final int FOLLOW = 0;
	public static final int STAY = 1;
	public static final int COLLECT = 2;
	public static final int MAX_BATTERY = 100;

	private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(AssistantDrone.class,
			EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_BATTERY = SynchedEntityData.defineId(AssistantDrone.class,
			EntityDataSerializers.INT);

	private @Nullable UUID owner;
	private final long[] lastWarning = new long[5];
	private float bob;
	/** Ticks of work since the last charge was used (its own count: tickCount is the level's to advance). */
	private int work;
	/** Ticks collecting waits (the owner's pockets were full). */
	private int resting;

	public AssistantDrone(EntityType<? extends AssistantDrone> type, Level level) {
		super(type, level);
		setNoGravity(true);
		bob = random.nextFloat() * Mth.TWO_PI;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.ARMOR, 2.0)
				.add(Attributes.FLYING_SPEED, 0.6).add(Attributes.MOVEMENT_SPEED, 0.3);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(DATA_MODE, FOLLOW);
		data.define(DATA_BATTERY, MAX_BATTERY);
	}

	public int mode() {
		return entityData.get(DATA_MODE);
	}

	public int battery() {
		return entityData.get(DATA_BATTERY);
	}

	void setMode(int mode) {
		entityData.set(DATA_MODE, mode);
	}

	void setBattery(int b) {
		entityData.set(DATA_BATTERY, Mth.clamp(b, 0, MAX_BATTERY));
	}

	public void bind(Player player) {
		owner = player.getUUID();
	}

	public @Nullable UUID owner() {
		return owner;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide() && battery() > 0 && random.nextInt(6) == 0) {
			level().addParticle(mode() == COLLECT ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ELECTRIC_SPARK,
					getX(), getY() - 0.1, getZ(), 0, -0.02, 0);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		ServerPlayer master = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
		if (master != null && !master.level().dimension().equals(level.dimension()) && master.isAlive()
				&& mode() != STAY && battery() > 0) {
			// Owner gone to another world: follow (a fresh drone there, the same one in all but the id).
			moveTo((ServerLevel) master.level(), master);
			return;
		}
		if (battery() <= 0) {
			setNoGravity(false);
			return;
		}
		setNoGravity(true);
		if (++work >= 600) {
			work = 0;
			setBattery(battery() - 1);
			if (battery() == 10 && master != null) {
				say(master, "battery_low", battery());
			}
		}
		Vec3 goal;
		bob += 0.08F;
		if (master == null || mode() == STAY) {
			goal = position().add(0, Mth.sin(bob) * 0.02, 0);
		} else {
			Vec3 look = master.getLookAngle();
			Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
			goal = master.position().add(side.scale(0.9)).add(look.scale(-0.4)).add(0, 1.9 + Mth.sin(bob) * 0.1, 0);
			if (distanceToSqr(master) > 32 * 32) {
				snapTo(master.getX(), master.getY() + 2, master.getZ(), getYRot(), 0);
			}
			getLookControl().setLookAt(master, 30.0F, 30.0F);
		}
		ItemEntity fetch = null;
		if (resting > 0) {
			resting--;
		}
		if (master != null && mode() == COLLECT && resting == 0) {
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, master.getBoundingBox().inflate(8.0))) {
				if (!item.hasPickUpDelay() && item.isAlive()) {
					fetch = item;
					break;
				}
			}
			if (fetch != null) {
				goal = fetch.position().add(0, 0.5, 0);
				if (distanceToSqr(fetch) < 1.5) {
					ItemStack stack = fetch.getItem().copy();
					int before = stack.getCount();
					if (master.getInventory().add(stack)) {
						fetch.discard();
					} else {
						fetch.setItem(stack);
					}
					if (stack.isEmpty() || stack.getCount() < before) {
						level.playSound(null, master.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.6F);
					}
					if (!stack.isEmpty()) {
						// Pockets full: say so once, then rest ten seconds before trying again.
						resting = 200;
						say(master, "pockets_full");
					}
				}
			}
		}
		Vec3 to = goal.subtract(position());
		double speed = fetch != null ? 0.35 : to.lengthSqr() > 9 ? 0.4 : 0.15;
		Vec3 wanted = to.lengthSqr() > 1 ? to.normalize().scale(speed) : to.scale(speed);
		Vec3 dm = getDeltaMovement();
		setDeltaMovement(dm.add(wanted.subtract(dm).scale(0.2)));
		if (master != null && work % 20 == 0) {
			care(level, master);
		}
	}

	/** Its lamp, and its eye on its owner's body. */
	private void care(ServerLevel level, ServerPlayer master) {
		BlockPos at = master.blockPosition();
		if (distanceToSqr(master) < 12 * 12) {
			int light = Math.max(level.getBrightness(LightLayer.BLOCK, at), level.getBrightness(LightLayer.SKY, at)
					- level.getSkyDarken());
			if (light < 5) {
				master.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
			}
		}
		BodyState body = Body.get(master);
		long now = level.getGameTime();
		if (body.rate() > 2.0F) {
			warn(master, now, 0, "radiation", String.format(java.util.Locale.ROOT, "%.1f", body.rate()));
		}
		if (body.temp() > 38.6F || body.temp() < 35.4F) {
			warn(master, now, 1, body.temp() > 37.0F ? "hot" : "cold", String.format(java.util.Locale.ROOT, "%.1f",
					body.temp()));
		}
		if (master.getAirSupply() < master.getMaxAirSupply() / 3) {
			warn(master, now, 2, "air", "");
		}
		if (master.getHealth() < 6.0F) {
			warn(master, now, 3, "wounded", "");
		}
		if (body.dose() > BodyState.LETHAL_DOSE * 0.5F) {
			warn(master, now, 4, "dose", String.format(java.util.Locale.ROOT, "%.0f", body.dose()));
		}
	}

	private void warn(ServerPlayer master, long now, int kind, String key, String value) {
		if (now - lastWarning[kind] < 1200) {
			return;
		}
		lastWarning[kind] = now;
		master.sendSystemMessage(Component.translatable("assistant.intersolarsystem.warn." + key, name(), value)
				.withStyle(ChatFormatting.YELLOW));
		level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.NEUTRAL, 0.8F, 1.6F);
	}

	private void say(ServerPlayer to, String key, Object... args) {
		Object[] all = new Object[args.length + 1];
		all[0] = name();
		System.arraycopy(args, 0, all, 1, args.length);
		to.sendSystemMessage(Component.translatable("assistant.intersolarsystem." + key, all).withStyle(ChatFormatting.AQUA));
	}

	Component name() {
		return getCustomName() != null ? getCustomName() : Component.translatable("assistant.intersolarsystem.pip");
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!(player instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.SUCCESS;
		}
		if (owner != null && !owner.equals(player.getUUID())) {
			sp.sendOverlayMessage(Component.translatable("assistant.intersolarsystem.not_yours"));
			return InteractionResult.SUCCESS;
		}
		if (owner == null) {
			bind(player);
		}
		ItemStack held = player.getItemInHand(hand);
		if (held.is(hu.kriwdi.intersolarsystem.content.ModItems.BATTERY_CELL) && battery() < MAX_BATTERY) {
			held.consume(1, player);
			setBattery(battery() + 50);
			level().playSound(null, blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 0.6F, 1.8F);
			say(sp, "charged", battery());
			return InteractionResult.SUCCESS;
		}
		if (player.isSecondaryUseActive()) {
			ItemStack item = new ItemStack(Creatures.ASSISTANT_DRONE_ITEM);
			CompoundTag tag = new CompoundTag();
			tag.putInt("battery", battery());
			tag.putFloat("health", getHealth());
			item.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
			if (getCustomName() != null) {
				item.set(DataComponents.CUSTOM_NAME, getCustomName());
			}
			if (!player.getInventory().add(item)) {
				spawnAtLocation((ServerLevel) level(), item);
			}
			discard();
			return InteractionResult.SUCCESS;
		}
		panel(sp);
		return InteractionResult.SUCCESS;
	}

	void panel(ServerPlayer player) {
		ConsolePanel p = ConsolePanel.of(name()).sub(Component.translatable("assistant.intersolarsystem.sub"));
		p.bar(Component.translatable("assistant.intersolarsystem.battery"), battery(), MAX_BATTERY,
				"intersolarsystem:battery_cell");
		p.bar(Component.translatable("assistant.intersolarsystem.hull"), Math.round(getHealth()),
				Math.round(getMaxHealth()));
		p.line(Tone.INFO, Component.translatable("assistant.intersolarsystem.mode." + mode()));
		BodyState body = Body.get(player);
		p.line(body.rate() > 2.0F ? Tone.WARN : Tone.TEXT, Component.translatable("assistant.intersolarsystem.report",
				String.format(java.util.Locale.ROOT, "%.1f", body.rate()),
				String.format(java.util.Locale.ROOT, "%.0f", body.dose()),
				String.format(java.util.Locale.ROOT, "%.1f", body.temp()),
				String.format(java.util.Locale.ROOT, "%.0f", body.ambient())));
		p.line(Tone.HINT, Component.translatable("assistant.intersolarsystem.hint"));
		p.primary(Component.translatable("assistant.intersolarsystem.button.follow"), () -> {
			setMode(FOLLOW);
			panel(player);
		});
		p.button(Component.translatable("assistant.intersolarsystem.button.stay"), () -> {
			setMode(STAY);
			panel(player);
		});
		p.button(Component.translatable("assistant.intersolarsystem.button.collect"), () -> {
			setMode(COLLECT);
			panel(player);
		});
		p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.getEntity() != null && source.getEntity().getUUID().equals(owner)) {
			return false;
		}
		if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.DROWN)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.CRAMMING)) {
			// A sealed machine that slips through gaps: no lungs to drown, no ribs to crush.
			return false;
		}
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && !isAlive() && owner != null) {
			ServerPlayer master = level.getServer().getPlayerList().getPlayer(owner);
			if (master != null) {
				master.sendSystemMessage(Component.translatable("assistant.intersolarsystem.lost", name())
						.withStyle(ChatFormatting.RED));
			}
		}
		return hurt;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		if (owner != null) {
			out.putString("Owner", owner.toString());
		}
		out.putInt("Mode", mode());
		out.putInt("Battery", battery());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		in.getString("Owner").ifPresent(s -> {
			try {
				owner = UUID.fromString(s);
			} catch (IllegalArgumentException e) {
				owner = null;
			}
		});
		setMode(in.getIntOr("Mode", FOLLOW));
		setBattery(in.getIntOr("Battery", MAX_BATTERY));
	}

	/**
	 * Follows its owner through a world change at once: the drone's chunk may stop ticking the moment its owner leaves,
	 * so it cannot be left to notice by itself.
	 */
	static void registerFollow() {
		net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(
				(player, origin, destination) -> {
					for (AssistantDrone drone : origin.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(
							AssistantDrone.class), d -> player.getUUID().equals(d.owner) && d.isAlive() && d.mode() != STAY && d.battery() > 0)) {
						drone.moveTo(destination, player);
					}
				});
	}

	/** A fresh drone beside the owner in their new world (the same one in all but the id); this one goes. */
	void moveTo(ServerLevel there, ServerPlayer master) {
		AssistantDrone copy = Creatures.ASSISTANT_DRONE.create(there, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		if (copy != null) {
			copy.owner = owner;
			copy.setMode(mode());
			copy.setBattery(battery());
			copy.setHealth(getHealth());
			copy.setCustomName(getCustomName());
			copy.snapTo(master.getX() + 1, master.getY() + 2, master.getZ(), 0, 0);
			there.addFreshEntity(copy);
		}
		discard();
	}

	/** Switches a drone on from its item at a spot (the item's battery and hull come with it). */
	public static @Nullable AssistantDrone deploy(ServerLevel level, Player player, Vec3 at, ItemStack stack) {
		AssistantDrone drone = Creatures.ASSISTANT_DRONE.create(level, net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
		if (drone == null) {
			return null;
		}
		drone.bind(player);
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data != null) {
			CompoundTag tag = data.copyTag();
			drone.setBattery(tag.getIntOr("battery", MAX_BATTERY));
			drone.setHealth(tag.getFloatOr("health", drone.getMaxHealth()));
		}
		if (stack.get(DataComponents.CUSTOM_NAME) != null) {
			drone.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
		}
		drone.snapTo(at.x, at.y + 1.0, at.z, player.getYRot(), 0);
		level.addFreshEntity(drone);
		level.playSound(null, drone.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 0.5F, 2.0F);
		if (player instanceof ServerPlayer sp) {
			ModAdvancements.award(sp, "shiplife/assistant");
			drone.say(sp, "hello");
		}
		return drone;
	}

	/** The drone's item: use it on a block to switch the drone on there. */
	public static class DroneItem extends net.minecraft.world.item.Item {
		public DroneItem(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
			if (context.getLevel() instanceof ServerLevel level && context.getPlayer() != null) {
				Vec3 at = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
				if (deploy(level, context.getPlayer(), at, context.getItemInHand()) != null) {
					context.getItemInHand().consume(1, context.getPlayer());
				}
			}
			return InteractionResult.SUCCESS;
		}
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {
	}
}
