package hu.kriwdi.intersolarsystem.client.weather;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;

import hu.kriwdi.intersolarsystem.weather.EarthWeather;
import hu.kriwdi.intersolarsystem.weather.Front;

/**
 * What the dead Earth's weather looks and sounds like: the fog closes in and takes the front's colour (less so under
 * a roof), and around the player the rain falls, the ash and the snow drive sideways on the wind, the fallout dust
 * sinks. All eased in and out so a front rolls in rather than switching on.
 */
public final class WeatherClient {
	private static final DustParticleOptions ASH = new DustParticleOptions(0x6E5E4E, 2.2F);
	private static final DustParticleOptions FALLOUT = new DustParticleOptions(0xA8C060, 1.4F);
	private static final DustParticleOptions ACID = new DustParticleOptions(0x9DB04A, 0.8F);

	/** The front being shown (kept while fading out) and its eased strength and roof cover. */
	private static Front shown = Front.CLEAR;
	private static float strength;
	private static float previous;
	private static float outdoors = 1.0F;
	private static int soundCooldown;

	private WeatherClient() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client));
	}

	/** The front shown now and how strongly (for the body panel). */
	public static Front front() {
		return strength > 0.02F ? shown : Front.CLEAR;
	}

	public static float strength() {
		return strength;
	}

	private static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		previous = strength;
		if (player == null || level == null || !level.dimension().equals(Level.OVERWORLD)) {
			strength = 0.0F;
			previous = 0.0F;
			shown = Front.CLEAR;
			return;
		}
		EarthWeather.Feel feel = player.getAttachedOrElse(EarthWeather.FEEL, EarthWeather.Feel.NONE);
		Front target = feel.kind();
		float want = target == Front.CLEAR ? 0.0F : feel.strength();
		if (target != Front.CLEAR && target != shown) {
			if (strength <= 0.02F) {
				shown = target;
			} else {
				want = 0.0F;
			}
		}
		// About five seconds to come or go fully (the server's own ramp is half a minute on top).
		strength += Mth.clamp(want - strength, -0.01F, 0.01F);
		outdoors += Mth.clamp((feel.open() ? 1.0F : 0.0F) - outdoors, -0.05F, 0.05F);
		if (strength <= 0.0F || mc.isPaused()) {
			return;
		}
		particles(level, player, level.getRandom());
		sound(level, player);
	}

	private static void particles(ClientLevel level, LocalPlayer player, RandomSource random) {
		long time = level.getGameTime();
		// The wind turns slowly over the day.
		float heading = (time % 24000L) / 24000.0F * Mth.TWO_PI * 2.0F;
		double wx = Mth.cos(heading);
		double wz = Mth.sin(heading);
		int count = switch (shown) {
			case ACID_RAIN -> 46;
			case ASH_STORM -> 40;
			case BLIZZARD -> 55;
			case FALLOUT -> 14;
			default -> 0;
		};
		count = Math.round(count * strength);
		for (int i = 0; i < count; i++) {
			double x = player.getX() + (random.nextDouble() - 0.5) * 26.0;
			double z = player.getZ() + (random.nextDouble() - 0.5) * 26.0;
			double y = player.getY() + (random.nextDouble() - 0.3) * 12.0;
			int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
			if (y < ground) {
				// Under a roof or inside rock: the weather stays outside.
				if (ground > player.getY() + 1.5) {
					continue;
				}
				y = ground + random.nextDouble() * 4.0;
			}
			switch (shown) {
				case ACID_RAIN -> {
					level.addParticle(ParticleTypes.FALLING_WATER, x, y + 4.0, z, 0.0, 0.0, 0.0);
					if (random.nextInt(4) == 0) {
						level.addParticle(ACID, x, ground + 0.1, z, 0.0, 0.02, 0.0);
					}
					if (random.nextInt(14) == 0) {
						level.addParticle(ParticleTypes.SMOKE, x, ground + 0.1, z, 0.0, 0.03, 0.0);
					}
				}
				case ASH_STORM -> {
					double speed = 0.35 + random.nextDouble() * 0.35;
					level.addParticle(random.nextBoolean() ? ASH : ParticleTypes.WHITE_ASH, x - wx * 6, y, z - wz * 6,
							wx * speed, -0.01, wz * speed);
					if (random.nextInt(3) == 0) {
						level.addParticle(ParticleTypes.ASH, x, y, z, wx * 0.2, 0.0, wz * 0.2);
					}
				}
				case BLIZZARD -> {
					double speed = 0.45 + random.nextDouble() * 0.4;
					level.addParticle(ParticleTypes.SNOWFLAKE, x - wx * 8, y + 2.0, z - wz * 8, wx * speed, -0.12,
							wz * speed);
				}
				case FALLOUT -> level.addParticle(FALLOUT, x, y + 3.0, z, wx * 0.03, -0.03, wz * 0.03);
				default -> {
				}
			}
		}
	}

	private static void sound(ClientLevel level, LocalPlayer player) {
		if (--soundCooldown > 0) {
			return;
		}
		float volume = strength * (0.25F + 0.55F * outdoors);
		switch (shown) {
			case ACID_RAIN -> {
				level.playLocalSound(player.getX(), player.getY() + 2.0, player.getZ(),
						outdoors > 0.5F ? SoundEvents.WEATHER_RAIN : SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER,
						volume * 0.6F, 0.8F, false);
				soundCooldown = 12;
			}
			case ASH_STORM, BLIZZARD -> {
				level.playLocalSound(player.getX(), player.getY() + 1.0, player.getZ(), SoundEvents.ELYTRA_FLYING,
						SoundSource.WEATHER, volume * 0.35F, shown == Front.BLIZZARD ? 0.65F : 0.45F, false);
				soundCooldown = 90;
			}
			case FALLOUT -> {
				// Somebody's dosimeter is going off (the cloud is silent; the instruments are not).
				if (level.getRandom().nextInt(3) == 0) {
					level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.UI_BUTTON_CLICK.value(),
							SoundSource.AMBIENT, 0.08F * strength, 2.0F, false);
				}
				soundCooldown = 2 + level.getRandom().nextInt(6);
			}
			default -> soundCooldown = 20;
		}
	}

	/** Pulls the fog in and tints it with the front (FogRendererMixin). */
	public static void fog(FogData fog, Camera camera, float partial) {
		float s = Mth.lerp(partial, previous, strength);
		if (s <= 0.005F || shown == Front.CLEAR || camera.getFluidInCamera() != FogType.NONE) {
			return;
		}
		float k = s * (0.4F + 0.6F * outdoors);
		float end = Mth.lerp(k, fog.environmentalEnd, Math.min(fog.environmentalEnd, shown.sight));
		fog.environmentalStart = Mth.lerp(k, fog.environmentalStart, Math.min(fog.environmentalStart, end * 0.05F));
		fog.environmentalEnd = end;
		fog.skyEnd = Math.min(fog.skyEnd, Mth.lerp(k, fog.skyEnd, end));
		fog.cloudEnd = Math.min(fog.cloudEnd, Mth.lerp(k, fog.cloudEnd, end));
		float r = ((shown.colour >> 16) & 0xFF) / 255.0F;
		float g = ((shown.colour >> 8) & 0xFF) / 255.0F;
		float b = (shown.colour & 0xFF) / 255.0F;
		// Keep the day's brightness: a storm at night is dark.
		float light = Math.max(fog.color.x(), Math.max(fog.color.y(), fog.color.z()));
		float scale = Mth.clamp(light * 1.15F, 0.08F, 1.0F);
		fog.color.set(Mth.lerp(k, fog.color.x(), r * scale), Mth.lerp(k, fog.color.y(), g * scale),
				Mth.lerp(k, fog.color.z(), b * scale), fog.color.w());
	}
}
