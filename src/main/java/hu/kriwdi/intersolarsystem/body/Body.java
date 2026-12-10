package hu.kriwdi.intersolarsystem.body;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import hu.kriwdi.intersolarsystem.content.ModArmor;
import hu.kriwdi.intersolarsystem.core.Difficulty;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.core.ModSettings;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.PlanetHazards;
import hu.kriwdi.intersolarsystem.space.SpaceEnvironment;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * The body's slow dangers, worked out once a second for every player in survival:
 * <ul>
 * <li><b>Radiation dose</b> ({@link Exposure}): it adds up and only slowly leaves the body. From 1 Sv radiation
 * sickness (hunger, bouts of nausea), from 2.5 Sv weakness and a lower health maximum, from 4 Sv the body breaks
 * down, at 6 Sv it is lethal. Radioprotective tablets halve the uptake; Prussian blue and the ship's infirmary flush
 * it out.</li>
 * <li><b>Core temperature</b> ({@link Climate}): heat flows between the body and what it feels, against the body's
 * own regulation (shivering, sweating), which manages only so much. Below 35 °C hypothermia (slow, then weak, then
 * dying), above 38.5 °C heat stress (sweating away food, then weakness and dizziness, then heat stroke).</li>
 * <li><b>Weightlessness</b>: every minute afloat wastes muscle and bone; back in real gravity the body is slow and
 * weak until it recovers (three times as fast as it was lost), and bones break more easily. An exercise band slows
 * the loss.</li>
 * <li><b>Broken legs</b>: a hard fall can break one (slow, and no jumping); a splint makes it bearable and heal
 * faster.</li>
 * <li><b>Suit wear</b> ({@link SuitWear}).</li>
 * </ul>
 * The difficulty scales it all: easy halves the dose and spares weightlessness, realistic makes everything harsher.
 */
public final class Body {
	public static final AttachmentType<BodyState> STATE = AttachmentRegistry.create(ModIds.id("body"),
			b -> b.persistent(BodyState.CODEC).initializer(() -> BodyState.DEFAULT)
					.syncWith(BodyState.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

	public static final float LETHAL_DOSE = BodyState.LETHAL_DOSE;
	/** What the body clears by itself per second when nothing more is coming in, and with Prussian blue. */
	static final float NATURAL_CLEARANCE = 0.4F;
	static final float PURGE_CLEARANCE = 25.0F;
	public static final int DECONDITION_MILD = BodyState.DECONDITION_MILD;
	public static final int DECONDITION_SEVERE = BodyState.DECONDITION_SEVERE;
	static final int DECONDITION_MAX = 7200;
	/** A broken leg heals in 20 minutes, splinted in a quarter of the time left. */
	static final int FRACTURE_TIME = 1200;
	/** Suit wear per second outside (the suit lasts about three and a half hours of hard use). */
	static final float SUIT_WEAR = 0.00008F;

	private static final Identifier HEALTH_ID = ModIds.id("radiation_sickness");
	private static final Identifier JUMP_ID = ModIds.id("broken_leg");
	private static final Identifier ATROPHY_ID = ModIds.id("muscle_atrophy");
	private static final Identifier SEPSIS_ID = ModIds.id("infection");
	/** The worst stage each player has been told about (dose, cold, heat, weightlessness, so a warning comes once). */
	private static final Map<UUID, int[]> TOLD = new HashMap<>();

	private Body() {
	}

	public static void register() {
		MedicalItems.initialize();
		SuitWear.register();
		MedicalItems.register();
		ServerTickEvents.END_SERVER_TICK.register(Body::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			TOLD.clear();
			SuitWear.reset();
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			TOLD.remove(handler.player.getUUID());
			SuitWear.forget(handler.player.getUUID());
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (!(entity instanceof ServerPlayer player) || player.isCreative() || player.isSpectator() || blocked) {
				return;
			}
			if (damageTaken >= 1.0F && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
				SuitWear.wear(player, damageTaken * 0.004F);
			}
			if (source.is(DamageTypeTags.IS_FALL) && damageTaken >= 4.0F && player.isAlive()) {
				fall(player, damageTaken);
			}
			if (source.getEntity() instanceof hu.kriwdi.intersolarsystem.creature.RotHound && damageTaken >= 1.0F
					&& player.isAlive()) {
				Infection.bitten(player);
			}
		});
	}

	public static BodyState get(net.minecraft.world.entity.player.Player player) {
		return player.getAttachedOrElse(STATE, BodyState.DEFAULT);
	}

	/** Replaces the body state (the rules, tests and screenshots). */
	public static void set(ServerPlayer player, BodyState state) {
		player.setAttached(STATE, state);
	}

	public static Difficulty difficulty(MinecraftServer server) {
		return ModSettings.get(server).difficulty();
	}

	/** Multiplier on dose uptake by difficulty. */
	static float doseScale(Difficulty d) {
		return switch (d) {
			case EASY -> 0.5F;
			case NORMAL -> 1.0F;
			case REALISTIC -> 1.5F;
		};
	}

	/** Multiplier on heat flow by difficulty. */
	static float heatScale(Difficulty d) {
		return switch (d) {
			case EASY -> 0.6F;
			case NORMAL -> 1.0F;
			case REALISTIC -> 1.3F;
		};
	}

	private static void tick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		if (now % 20 != 7) {
			return;
		}
		Difficulty diff = difficulty(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.isCreative() || !player.isAlive()) {
				continue;
			}
			second(player, diff, now);
		}
	}

	private static void second(ServerPlayer player, Difficulty diff, long now) {
		ServerLevel level = (ServerLevel) player.level();
		BodyState s = get(player);
		ResourceKey<Level> dim = level.dimension();

		// Radiation.
		Exposure.Reading reading = Exposure.at(player, s, now);
		float rate = reading.rate() * doseScale(diff);
		float dose = s.dose() + rate;
		if (rate < 0.05F) {
			dose -= NATURAL_CLEARANCE;
		}
		if (s.purge() > 0) {
			dose -= PURGE_CLEARANCE;
		}
		dose = Math.max(0.0F, dose);

		// Heat.
		Climate.Feel feel = Climate.at(player, s, now);
		float[] heat = Climate.stepTemperature(s.temp(), feel.ambient(), feel.conductance(), heatScale(diff));

		// Weightlessness.
		int zeroG = s.zeroG();
		double gravity = SpaceEnvironment.gravityScale(dim);
		boolean weightless = Worlds.weightless(dim);
		if (weightless) {
			if (diff != Difficulty.EASY && (s.trained() <= 0 || now / 20 % 4 == 0)) {
				zeroG = Math.min(DECONDITION_MAX, zeroG + 1);
			}
		} else if (gravity >= 0.3) {
			zeroG = Math.max(0, zeroG - (player.isSprinting() ? 5 : 3));
		} else {
			zeroG = Math.max(0, zeroG - 1);
		}

		int fracture = Math.max(0, s.fracture() - (s.splinted() ? 4 : 1));
		BodyState next = new BodyState(dose, heat[0], zeroG, fracture, fracture > 0 && s.splinted(),
				Math.max(0, s.blocker() - 1), Math.max(0, s.purge() - 1), Math.max(0, s.trained() - 1),
				s.warmth() > 0 ? s.warmth() - 1 : s.warmth() < 0 ? s.warmth() + 1 : 0, rate,
				(byte) reading.source().ordinal(), heat[1], feel.ambient(), s.infection(), s.germ(), s.cure());
		set(player, next);

		// Infection (and its fever).
		float fever = Infection.second(player, level, next, diff, now);
		if (fever > 0.0F) {
			BodyState sick = get(player);
			if (sick.temp() < 40.5F) {
				set(player, new BodyState(sick.dose(), Math.min(40.5F, sick.temp() + fever), sick.zeroG(),
						sick.fracture(), sick.splinted(), sick.blocker(), sick.purge(), sick.trained(), sick.warmth(),
						sick.rate(), sick.source(), sick.trend() + fever, sick.ambient(), sick.infection(), sick.germ(),
						sick.cure()));
			}
		}

		effects(player, level, get(player), gravity, diff, now);

		// The suit.
		boolean vacuum = inVacuum(dim);
		if (vacuum && ModArmor.fullSuit(player)) {
			float wear = SUIT_WEAR;
			var far = Worlds.byDimension(dim);
			if (far.isPresent() && PlanetHazards.zone(far.get().body(), player.blockPosition().getY(),
					player.blockPosition().getZ(), level.canSeeSky(player.blockPosition().above()), level.isBrightOutside(),
					now) != PlanetHazards.Zone.NONE) {
				wear *= 2.5F;
			}
			if (player.isSprinting()) {
				wear *= 1.5F;
			}
			SuitWear.wear(player, wear * (diff == Difficulty.EASY ? 0.6F : diff == Difficulty.REALISTIC ? 1.4F : 1.0F));
		}
		SuitWear.tick(player, vacuum);
	}

	static boolean inVacuum(ResourceKey<Level> dim) {
		if (dim.equals(ShipDimensions.ORBIT) || dim.equals(ShipDimensions.MOON) || dim.equals(ShipDimensions.MARS)) {
			return true;
		}
		return Worlds.byDimension(dim).map(w -> !Worlds.breathable(w)).orElse(false);
	}

	private static void effects(ServerPlayer player, ServerLevel level, BodyState s, double gravity, Difficulty diff,
			long now) {
		int[] told = TOLD.computeIfAbsent(player.getUUID(), k -> new int[5]);

		// Radiation sickness.
		int stage = s.doseStage();
		if (stage >= 1) {
			effect(player, MobEffects.HUNGER, 0);
			if (player.getRandom().nextInt(stage >= 3 ? 30 : 90) == 0) {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 140, 0, false, false, true));
			}
		}
		if (stage >= 2) {
			effect(player, MobEffects.WEAKNESS, stage >= 3 ? 1 : 0);
		}
		if (stage >= 3) {
			effect(player, MobEffects.SLOWNESS, 0);
			if (now / 20 % 5 == 0) {
				player.hurtServer(level, source(level, PlanetHazards.RADIATION), 1.0F);
			}
		}
		if (stage >= 4) {
			player.hurtServer(level, source(level, PlanetHazards.RADIATION), 2.0F);
		}
		modifier(player, Attributes.MAX_HEALTH, HEALTH_ID, stage >= 3 ? -8.0 : stage >= 2 ? -4.0 : 0.0,
				AttributeModifier.Operation.ADD_VALUE);
		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
		told[0] = tell(player, told[0], stage, "dose");

		// Core temperature.
		float t = s.temp();
		int cold = t <= 28.0F ? 4 : t <= 31.0F ? 3 : t <= 33.0F ? 2 : t <= 35.0F ? 1 : 0;
		int hot = t >= 43.0F ? 4 : t >= 41.0F ? 3 : t >= 39.5F ? 2 : t >= 38.5F ? 1 : 0;
		if (cold >= 1) {
			effect(player, MobEffects.SLOWNESS, cold >= 2 ? 1 : 0);
			if (now / 20 % 3 == 0) {
				level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.25F,
						1.4F);
			}
		}
		if (cold >= 2) {
			effect(player, MobEffects.WEAKNESS, 0);
			effect(player, MobEffects.MINING_FATIGUE, 0);
		}
		if (cold >= 3 && (cold >= 4 || now / 20 % 2 == 0)) {
			player.hurtServer(level, source(level, PlanetHazards.FROSTBITE), cold >= 4 ? 2.0F : 1.0F);
		}
		if (hot >= 1) {
			// Sweating it out: the body burns through food and water.
			player.causeFoodExhaustion(hot >= 2 ? 0.5F : 0.25F);
		}
		if (hot >= 2) {
			effect(player, MobEffects.WEAKNESS, 0);
			effect(player, MobEffects.SLOWNESS, 0);
			if (player.getRandom().nextInt(40) == 0) {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, false, true));
			}
		}
		if (hot >= 3 && (hot >= 4 || now / 20 % 2 == 0)) {
			player.hurtServer(level, source(level, PlanetHazards.HEAT), hot >= 4 ? 2.0F : 1.0F);
		}
		told[1] = tell(player, told[1], cold, "cold");
		told[2] = tell(player, told[2], hot, "hot");

		// Weightlessness, felt once back in real gravity.
		int decon = gravity >= 0.6 ? s.deconditioning() : 0;
		if (decon >= 1) {
			effect(player, MobEffects.SLOWNESS, 0);
		}
		if (decon >= 2) {
			effect(player, MobEffects.WEAKNESS, 0);
			effect(player, MobEffects.MINING_FATIGUE, 0);
		}
		told[3] = tell(player, told[3], decon, "atrophy");
		modifier(player, Attributes.JUMP_STRENGTH, ATROPHY_ID, decon >= 2 ? -0.25 : decon >= 1 ? -0.12 : 0.0,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

		// Infection: told when it shows and as it worsens.
		int sick = s.infectionStage();
		if (sick > told[4] && sick > 0) {
			player.sendSystemMessage(Component.translatable("body.intersolarsystem."
					+ Infection.Germ.of(s.germ()).id() + "." + sick)
					.withStyle(sick >= 3 ? ChatFormatting.RED : ChatFormatting.GOLD));
		}
		told[4] = sick;
		modifier(player, Attributes.MAX_HEALTH, SEPSIS_ID, sick >= 4 ? -6.0 : 0.0, AttributeModifier.Operation.ADD_VALUE);

		// A broken leg.
		if (s.fracture() > 0 && !s.splinted()) {
			effect(player, MobEffects.SLOWNESS, 1);
		}
		modifier(player, Attributes.JUMP_STRENGTH, JUMP_ID, s.fracture() <= 0 ? 0.0 : s.splinted() ? -0.3 : -0.6,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		if (s.fracture() > 0 && player.isSprinting() && !s.splinted()) {
			player.setSprinting(false);
		}
	}

	/** A hard landing may break a leg (more likely the longer the body was weightless). */
	private static void fall(ServerPlayer player, float damage) {
		Difficulty diff = difficulty(player.level().getServer());
		BodyState s = get(player);
		if (s.fracture() > 0) {
			return;
		}
		float chance = (damage - 3.0F) * 0.12F + s.deconditioning() * 0.15F;
		chance *= diff == Difficulty.EASY ? 0.5F : diff == Difficulty.REALISTIC ? 1.4F : 1.0F;
		if (player.getRandom().nextFloat() >= chance) {
			return;
		}
		set(player, new BodyState(s.dose(), s.temp(), s.zeroG(), FRACTURE_TIME, false, s.blocker(), s.purge(),
				s.trained(), s.warmth(), s.rate(), s.source(), s.trend(), s.ambient(), s.infection(), s.germ(), s.cure()));
		player.level().playSound(null, player.blockPosition(), SoundEvents.SKELETON_HURT, SoundSource.PLAYERS, 1.0F, 0.6F);
		player.sendSystemMessage(Component.translatable("body.intersolarsystem.fracture").withStyle(ChatFormatting.RED));
	}

	/** Splints a broken leg (from a splint or the infirmary). Returns false when nothing is broken. */
	public static boolean splint(ServerPlayer player) {
		BodyState s = get(player);
		if (s.fracture() <= 0 || s.splinted()) {
			return false;
		}
		set(player, new BodyState(s.dose(), s.temp(), s.zeroG(), s.fracture(), true, s.blocker(), s.purge(),
				s.trained(), s.warmth(), s.rate(), s.source(), s.trend(), s.ambient(), s.infection(), s.germ(), s.cure()));
		return true;
	}

	/** Starts a decorporation treatment (seconds) and/or a radioprotective cover (seconds). */
	public static void dosing(ServerPlayer player, int purge, int blocker) {
		BodyState s = get(player);
		set(player, new BodyState(s.dose(), s.temp(), s.zeroG(), s.fracture(), s.splinted(),
				Math.max(s.blocker(), blocker), Math.max(s.purge(), purge), s.trained(), s.warmth(), s.rate(), s.source(),
				s.trend(), s.ambient(), s.infection(), s.germ(), s.cure()));
	}

	/** A burst of radiation (a flyby through a belt, a solar storm caught outside the shelter): mSv, halved by a tablet. */
	public static void irradiate(ServerPlayer player, float mSv) {
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		BodyState s = get(player);
		float taken = s.blocker() > 0 ? mSv * 0.5F : mSv;
		set(player, new BodyState(s.dose() + taken, s.temp(), s.zeroG(), s.fracture(), s.splinted(), s.blocker(),
				s.purge(), s.trained(), s.warmth(), s.rate(), s.source(), s.trend(), s.ambient(), s.infection(), s.germ(),
				s.cure()));
	}

	/** A heat pack (positive seconds) or cooling pack (negative). */
	public static void warmth(ServerPlayer player, int seconds) {
		BodyState s = get(player);
		set(player, new BodyState(s.dose(), s.temp(), s.zeroG(), s.fracture(), s.splinted(), s.blocker(), s.purge(),
				s.trained(), seconds, s.rate(), s.source(), s.trend(), s.ambient(), s.infection(), s.germ(), s.cure()));
	}

	/** An exercise session: weightlessness wears the body down at a quarter of the rate for a while. */
	public static void trained(ServerPlayer player, int seconds) {
		BodyState s = get(player);
		set(player, new BodyState(s.dose(), s.temp(), s.zeroG(), s.fracture(), s.splinted(), s.blocker(), s.purge(),
				Math.max(s.trained(), seconds), s.warmth(), s.rate(), s.source(), s.trend(), s.ambient(), s.infection(), s.germ(), s.cure()));
	}

	/**
	 * A workout on the treadmill or the resistance rig: protection against weightlessness for a while, and some of the
	 * weightless time already taken worked back out of the body.
	 */
	public static void exercise(ServerPlayer player, int seconds, int recover) {
		BodyState s = get(player);
		set(player, new BodyState(s.dose(), s.temp(), Math.max(0, s.zeroG() - recover), s.fracture(), s.splinted(),
				s.blocker(), s.purge(), Math.max(s.trained(), seconds), s.warmth(), s.rate(), s.source(), s.trend(),
				s.ambient(), s.infection(), s.germ(), s.cure()));
	}

	/**
	 * The infirmary: the medical cabinet splints a break and brings the temperature back; the hospital bed also
	 * flushes radiation (a long decorporation course) and works the weightless months out of the body.
	 */
	public static boolean treat(ServerPlayer player, boolean full) {
		BodyState s = get(player);
		boolean any = s.fracture() > 0 && !s.splinted() || Math.abs(s.temp() - BodyState.NORMAL_TEMP) > 0.5F
				|| s.germ() != 0 && s.cure() <= 0 || full && (s.dose() > 50.0F || s.zeroG() > 0 || s.fracture() > 0
						|| s.germ() != 0);
		if (!any) {
			return false;
		}
		set(player, new BodyState(s.dose(), BodyState.NORMAL_TEMP, full ? 0 : s.zeroG(),
				full ? 0 : s.fracture(), s.fracture() > 0, s.blocker(), full ? Math.max(s.purge(), 160) : s.purge(),
				s.trained(), 0, s.rate(), s.source(), 0.0F, s.ambient(), full ? 0.0F : s.infection(),
				full ? 0 : s.germ(), full ? 0 : s.germ() != 0 ? Math.max(s.cure(), Infection.COURSE) : s.cure()));
		return true;
	}

	private static int tell(ServerPlayer player, int before, int now, String kind) {
		if (now > before) {
			player.sendSystemMessage(Component.translatable("body.intersolarsystem." + kind + "." + now)
					.withStyle(now >= 3 ? ChatFormatting.RED : ChatFormatting.GOLD));
		} else if (now == 0 && before > 0) {
			player.sendSystemMessage(Component.translatable("body.intersolarsystem." + kind + ".over")
					.withStyle(ChatFormatting.GREEN));
		}
		return now;
	}

	public static void effect(ServerPlayer player, Holder<MobEffect> effect, int amplifier) {
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && (current.getAmplifier() > amplifier || current.getDuration() > 60
				&& current.getAmplifier() == amplifier)) {
			return;
		}
		player.addEffect(new MobEffectInstance(effect, 50, amplifier, true, false, true));
	}

	private static void modifier(ServerPlayer player, Holder<Attribute> attribute, Identifier id, double amount,
			AttributeModifier.Operation op) {
		AttributeInstance instance = player.getAttribute(attribute);
		if (instance == null) {
			return;
		}
		AttributeModifier current = instance.getModifier(id);
		if (amount == 0.0) {
			if (current != null) {
				instance.removeModifier(id);
			}
		} else if (current == null || current.amount() != amount) {
			instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
		}
	}

	static DamageSource source(ServerLevel level, ResourceKey<DamageType> key) {
		return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
	}
}
