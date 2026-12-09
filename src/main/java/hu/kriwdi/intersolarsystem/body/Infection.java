package hu.kriwdi.intersolarsystem.body;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.content.ModArmor;
import hu.kriwdi.intersolarsystem.core.Difficulty;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The dead Earth's sicknesses:
 * <ul>
 * <li><b>Ashlung</b>: the spores of the dead soil (the plague that emptied the cities). Breathed in during an ash
 * storm, from the acid swamp's air, or coughed out by a sick companion. Weeks in the old world, here half an hour:
 * a cough, then breathlessness (no sprinting, slower), then the lungs fail.</li>
 * <li><b>Wound fever</b>: a rot hound's bite festers. Faster, with a high fever (the core temperature climbs, see
 * {@link Climate}), weakness, then blood poisoning.</li>
 * </ul>
 * A well-fed body fights back (a third of infections never take hold, and they progress slower); a starving one
 * gives in.
 * An antibiotics course (five minutes) drives it back, the infirmary's cabinet starts one, the hospital bed cures it.
 * A sealed suit or a respirator keeps the spores out; the suit also turns a bite.
 */
public final class Infection {
	public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
			ModIds.id("infection"));
	/** An antibiotics course, in seconds, and how much infection it clears per second. */
	public static final int COURSE = 300;
	static final float CURE_RATE = 0.45F;

	public enum Germ {
		NONE(0.0F), ASHLUNG(0.055F), WOUND(0.09F);

		/** Progress per second, untreated, on a normal diet. */
		final float growth;

		Germ(float growth) {
			this.growth = growth;
		}

		public String id() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}

		public static Germ of(byte ordinal) {
			return ordinal <= 0 || ordinal >= values().length ? NONE : values()[ordinal];
		}
	}

	private Infection() {
	}

	/** Whether the airways are sealed against spores: a full suit, or a respirator with filter left. */
	public static boolean airSealed(ServerPlayer player) {
		if (ModArmor.fullSuit(player)
				|| hu.kriwdi.intersolarsystem.habitat.Habitats.pressurized(player.level(), player.blockPosition())) {
			return true;
		}
		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		return head.is(MedicalItems.RESPIRATOR) && head.getDamageValue() < head.getMaxDamage() - 1;
	}

	/** Breathing spores this second: the respirator's filter clogs, an unprotected body may catch ashlung. */
	public static void breathe(ServerPlayer player, float chance) {
		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		if (ModArmor.fullSuit(player)) {
			return;
		}
		if (head.is(MedicalItems.RESPIRATOR) && head.getDamageValue() < head.getMaxDamage() - 1) {
			head.hurtAndBreak(1, player, EquipmentSlot.HEAD);
			return;
		}
		Difficulty diff = Body.difficulty(player.level().getServer());
		float scaled = chance * (diff == Difficulty.EASY ? 0.4F : diff == Difficulty.REALISTIC ? 1.5F : 1.0F);
		if (player.getRandom().nextFloat() < scaled) {
			infect(player, Germ.ASHLUNG);
		}
	}

	/** A rot hound's bite: a quarter of them fester (a sealed suit is torn instead). */
	public static void bitten(ServerPlayer player) {
		if (ModArmor.fullSuit(player)) {
			SuitWear.wear(player, 0.01F);
			return;
		}
		Difficulty diff = Body.difficulty(player.level().getServer());
		float chance = diff == Difficulty.EASY ? 0.12F : diff == Difficulty.REALISTIC ? 0.35F : 0.25F;
		if (player.getRandom().nextFloat() < chance) {
			infect(player, Germ.WOUND);
		}
	}

	/** Starts an infection unless one is already running (a course of antibiotics also protects). */
	public static boolean infect(ServerPlayer player, Germ germ) {
		BodyState s = Body.get(player);
		if (s.germ() != 0 || s.cure() > 0 || germ == Germ.NONE) {
			return false;
		}
		// A well-fed body fights off a third of what gets in.
		if (player.getFoodData().getFoodLevel() >= 17 && player.getRandom().nextFloat() < 0.35F) {
			return false;
		}
		Body.set(player, s.withInfection(1.0F, (byte) germ.ordinal(), 0));
		return true;
	}

	/** Starts (or tops up) an antibiotics course. */
	public static void treat(ServerPlayer player, int seconds) {
		BodyState s = Body.get(player);
		Body.set(player, s.withInfection(s.infection(), s.germ(), Math.max(s.cure(), seconds)));
	}

	/** Clears any infection (the hospital bed). */
	public static void cure(ServerPlayer player) {
		BodyState s = Body.get(player);
		Body.set(player, s.withInfection(0.0F, (byte) 0, 0));
	}

	/**
	 * One second of the infection: {infection, germ, cure} after it. {@code food} is the food level (0-20),
	 * {@code scale} the difficulty's speed.
	 */
	public static float[] step(float infection, byte germ, int cure, int food, float scale) {
		Germ g = Germ.of(germ);
		if (g == Germ.NONE) {
			return new float[] {0.0F, 0.0F, Math.max(0, cure - 1)};
		}
		float next = infection;
		if (cure > 0) {
			next -= CURE_RATE;
		} else {
			float diet = food >= 17 ? 0.7F : food <= 6 ? 1.5F : 1.0F;
			next += g.growth * diet * scale;
		}
		if (next <= 0.0F) {
			return new float[] {0.0F, 0.0F, Math.max(0, cure - 1)};
		}
		return new float[] {Math.min(100.0F, next), germ, Math.max(0, cure - 1)};
	}

	/** Advances the infection and plays out its symptoms. Returns the fever (°C a second to add to the core). */
	static float second(ServerPlayer player, ServerLevel level, BodyState s, Difficulty diff, long now) {
		Germ g = Germ.of(s.germ());
		if (g == Germ.NONE && s.cure() <= 0) {
			return 0.0F;
		}
		float scale = diff == Difficulty.EASY ? 0.6F : diff == Difficulty.REALISTIC ? 1.35F : 1.0F;
		float[] next = step(s.infection(), s.germ(), s.cure(), player.getFoodData().getFoodLevel(), scale);
		Body.set(player, s.withInfection(next[0], (byte) next[1], (int) next[2]));
		if (g != Germ.NONE && next[1] == 0.0F) {
			player.sendSystemMessage(Component.translatable("body.intersolarsystem.infection.over")
					.withStyle(ChatFormatting.GREEN));
			return 0.0F;
		}
		int stage = BodyState.infectionStage((byte) next[1], next[0]);
		float fever = 0.0F;
		if (g == Germ.ASHLUNG) {
			if (stage >= 1 && player.getRandom().nextInt(stage >= 3 ? 6 : 14) == 0) {
				cough(player, level);
			}
			if (stage >= 2) {
				Body.effect(player, MobEffects.SLOWNESS, stage >= 3 ? 1 : 0);
				player.causeFoodExhaustion(0.2F);
				if (player.isSprinting()) {
					player.setSprinting(false);
				}
			}
			if (stage >= 3) {
				Body.effect(player, MobEffects.WEAKNESS, 0);
				Body.effect(player, MobEffects.MINING_FATIGUE, 0);
			}
		} else if (g == Germ.WOUND) {
			if (stage >= 1) {
				Body.effect(player, MobEffects.HUNGER, 0);
				fever = stage >= 3 ? 0.06F : 0.035F;
			}
			if (stage >= 2) {
				Body.effect(player, MobEffects.WEAKNESS, stage >= 3 ? 1 : 0);
				if (player.getRandom().nextInt(50) == 0) {
					player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, false, true));
				}
			}
		}
		if (stage >= 3 && now / 20 % (stage >= 4 ? 2 : 4) == 0) {
			player.hurtServer(level, Body.source(level, DAMAGE), 1.0F);
		}
		return fever;
	}

	/** A coughing fit; anyone close by without a mask may catch it. */
	private static void cough(ServerPlayer player, ServerLevel level) {
		level.playSound(null, player.blockPosition(), SoundEvents.PANDA_SNEEZE, SoundSource.PLAYERS, 0.7F,
				0.55F + player.getRandom().nextFloat() * 0.15F);
		var look = player.getLookAngle();
		level.sendParticles(ParticleTypes.SPIT, player.getX() + look.x * 0.4, player.getEyeY() - 0.15,
				player.getZ() + look.z * 0.4, 4, 0.1, 0.05, 0.1, 0.02);
		player.causeFoodExhaustion(0.3F);
		for (ServerPlayer other : level.players()) {
			if (other != player && !other.isCreative() && !other.isSpectator() && other.distanceToSqr(player) < 16.0
					&& !airSealed(other) && other.getRandom().nextFloat() < 0.06F) {
				infect(other, Germ.ASHLUNG);
			}
		}
	}
}
