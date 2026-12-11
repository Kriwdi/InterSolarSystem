package hu.kriwdi.intersolarsystem.client.sky;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipFlightPhase;
import hu.kriwdi.intersolarsystem.ship.ShipViewPayload;

/**
 * What the crew sees out of the ship's viewports, and how the ship shakes and sounds. The interior is its own
 * dimension, so its sky is painted to match where the ship really is: dusty sky and ground on Earth, the grey Moon
 * with the Earth above it, the Earth below in orbit; during a journey the ground drops away, the planet shrinks, the
 * destination grows and the stars drift past. The server only says which phase the ship is in and how far along it is.
 */
public final class ShipView {
	/** One frame's scene. Colours are 0xRRGGBB; a ceiling of -1 means open sky. */
	public record Scene(int ceiling, int ground, float groundDepth, float stars, float starAngle, Body earth,
			Body moon, float shake, String groundTexture) {
		Scene(int ceiling, int ground, float groundDepth, float stars, float starAngle, Body earth, Body moon,
				float shake) {
			this(ceiling, ground, groundDepth, stars, starAngle, earth, moon, shake, "");
		}
	}

	/** Height of the eye above the painted ground when the ship stands on it. */
	public static final float LANDED_DEPTH = 6.0F;

	/**
	 * A body on the sky. With pitch 0 the roll alone places it in the north-south plane: 0 is straight up, negative
	 * rolls towards the south (where the bridge viewport looks), -90 is the southern horizon, 180 straight down.
	 * Positive pitch moves it to the west. scale: sprite half-size at distance 100.
	 */
	public record Body(float pitch, float roll, float scale, int phase) {
	}

	private static final int EARTH_SKY = 0xB9AD9C;
	private static final int EARTH_GROUND = 0x5E5244;
	private static final int MOON_GROUND = 0x8D8B86;
	private static final int MARS_SKY = 0xD9A57A;
	private static final int MARS_GROUND = 0xA4552F;
	/** In orbit: the planet fills the view ahead and below the bow. */
	private static final Body EARTH_BELOW = new Body(0.0F, -150.0F, 170.0F, 0);
	/** On the Moon: the Earth hangs above the southern horizon, in front of the bridge. */
	private static final Body EARTH_FROM_MOON = new Body(0.0F, -50.0F, 38.0F, 0);
	private static final Body MOON_AHEAD = new Body(0.0F, -60.0F, 30.0F, 0);

	/** The Earth-Moon system; anything else is interplanetary. */
	private static final java.util.Set<String> LOCAL = java.util.Set.of("earth", "earth_orbit", "moon");
	private static ShipViewPayload last;
	private static long receivedTick;
	private static long clientTicks;
	private static ShipFlightPhase lastPhase = ShipFlightPhase.LANDED;

	private ShipView() {
	}

	public static void accept(ShipViewPayload payload) {
		last = payload;
		receivedTick = clientTicks;
	}

	public static void clear() {
		last = null;
	}

	private static boolean inShip() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level != null && minecraft.level.dimension().equals(ShipDimensions.INTERIOR) && last != null;
	}

	public static boolean active() {
		return inShip();
	}

	private static ShipFlightPhase phase() {
		ShipFlightPhase[] all = ShipFlightPhase.values();
		return last.phase() >= 0 && last.phase() < all.length ? all[last.phase()] : ShipFlightPhase.LANDED;
	}

	/** Ticks left in the current phase, counted down locally between packets. */
	private static float remaining(float partialTick) {
		return Math.max(0.0F, last.remainingTicks() - (clientTicks - receivedTick) - partialTick);
	}

	/** 0 at the start of the phase, 1 at its end. */
	private static float progress(float partialTick) {
		if (last.totalTicks() <= 0) {
			return 1.0F;
		}
		return Mth.clamp(1.0F - remaining(partialTick) / last.totalTicks(), 0.0F, 1.0F);
	}

	private static Scene place(String id) {
		return place(id, last.groundFrom());
	}

	/** The scene at a place, with the painted ground of the biome the ship stands on. */
	private static Scene place(String id, String ground) {
		return switch (id) {
			case "moon" -> new Scene(-1, MOON_GROUND, LANDED_DEPTH, 1.0F, 0.0F, EARTH_FROM_MOON, null, 0.0F, "moon");
			case "mars" -> new Scene(MARS_SKY, MARS_GROUND, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F, "mars");
			case "mothership", "asteroid_belt" -> new Scene(-1, -1, 0.0F, 1.0F, 0.0F, null, null, 0.0F);
			// Venus and Jupiter: a cloud deck below and a coloured sky (the ship sets down on a floating station).
			case "venus" -> new Scene(0xC88A46, 0xD8B074, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "jupiter" -> new Scene(0x7A92C0, 0xD8C49A, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "mercury" -> new Scene(-1, 0x7D7A76, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "ceres" -> new Scene(-1, 0x55504A, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "io" -> new Scene(-1, 0xD8C24A, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "europa" -> new Scene(-1, 0xC9C2B4, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "ganymede" -> new Scene(-1, 0x6E6255, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "callisto" -> new Scene(-1, 0x3A332B, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "saturn" -> new Scene(0xD8C48E, 0xE8D6A8, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "saturn_rings" -> new Scene(-1, -1, 0.0F, 1.0F, 0.0F, null, null, 0.0F);
			case "titan" -> new Scene(0xB88A3C, 0x8F5A28, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "enceladus" -> new Scene(-1, 0xEEF5F9, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "uranus" -> new Scene(0x8FD8DC, 0xB8EEF0, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "miranda" -> new Scene(-1, 0x92979C, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "titania" -> new Scene(-1, 0x807B74, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "neptune" -> new Scene(0x3A5AC0, 0x5A7AD8, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "triton" -> new Scene(-1, 0xA5A88F, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "nameless" -> new Scene(-1, 0x46423E, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "pluto" -> new Scene(-1, 0xD9C3A0, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "charon" -> new Scene(-1, 0x8C8580, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "proxima_b" -> new Scene(0xA08CC8, 0x4E8A3A, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "proxima_c" -> new Scene(0x4A2C30, 0xA06A3A, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "proxima_d" -> new Scene(-1, 0x56261A, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "umbra" -> new Scene(-1, 0x3A3448, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "sun" -> new Scene(-1, -1, 0.0F, 1.0F, 0.0F, null, null, 0.0F);
			case "rime" -> new Scene(-1, 0xC8DCE6, LANDED_DEPTH, 1.0F, 0.0F, null, null, 0.0F);
			case "hollow" -> new Scene(0x2A1C26, 0x4A3E40, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "deep_1" -> new Scene(0xC8683A, 0xA0502C, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "deep_2" -> new Scene(0x5AB8D0, 0xD8C890, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "deep_3" -> new Scene(0x2A1C1C, 0x4A3A30, LANDED_DEPTH, 0.3F, 0.0F, null, null, 0.0F);
			case "deep_4" -> new Scene(0x8A6AD0, 0x4A7A3A, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F);
			case "kuiper_belt", "oort_cloud" -> new Scene(-1, -1, 0.0F, 1.0F, 0.0F, null, null, 0.0F);
			case "earth_orbit" -> new Scene(-1, -1, 0.0F, 1.0F, 0.0F, EARTH_BELOW, null, 0.0F);
			case "earth" -> new Scene(EARTH_SKY, EARTH_GROUND, LANDED_DEPTH, 0.0F, 0.0F, null, null, 0.0F,
					ground.isEmpty() ? "ash_desert" : ground);
			default -> new Scene(-1, -1, 0.0F, 1.0F, 0.0F, null, null, 0.0F);
		};
	}

	/** Whether the ship is in its cruise (free flight between bodies): dust streaks past the bow. */
	public static boolean cruising() {
		return last != null && phase() == ShipFlightPhase.FLIGHT;
	}

	public static Scene scene(float partialTick) {
		ShipFlightPhase phase = phase();
		float time = clientTicks + partialTick;
		switch (phase) {
			case TAKEOFF -> {
				Scene base = place(last.from());
				float left = remaining(partialTick);
				float shake = left < 60.0F ? 0.15F + 0.5F * (1.0F - left / 60.0F) : 0.04F;
				return with(base, shake, base.starAngle());
			}
			case FLIGHT -> {
				return flight(progress(partialTick), time);
			}
			case LANDING -> {
				float p = progress(partialTick);
				boolean arriving = !last.to().isEmpty();
				Scene end = arriving ? place(destination(last.to()), last.groundTo()) : place(last.from());
				float depth = end.ground() == -1 ? 0.0F : LANDED_DEPTH + 1500.0F * (1.0F - p) * (1.0F - p);
				int ceiling = end.ceiling() == -1 || p < 0.6F ? -1 : end.ceiling();
				return new Scene(ceiling, end.ground(), depth, ceiling == -1 ? 1.0F : 0.0F, time * 0.05F, end.earth(),
						end.moon(), 0.25F * (1.0F - p) + 0.12F, end.groundTexture());
			}
			default -> {
				return place(last.from());
			}
		}
	}

	/** Where a journey's target leaves the ship ("earth_orbit" docks, "moon" lands, "earth" lands, others fly by). */
	private static String destination(String target) {
		return switch (target) {
			case "moon", "earth_orbit", "earth", "mars", "mothership" -> target;
			default -> hu.kriwdi.intersolarsystem.space.Worlds.byBody(target).isPresent() ? target : last.from();
		};
	}

	private static Scene flight(float p, float time) {
		String from = last.from();
		String to = last.to();
		float shake = p < 0.08F ? 0.5F * (1.0F - p / 0.08F) + 0.06F : 0.05F;
		float starAngle = time * 0.4F;
		boolean fromSurface = !"earth_orbit".equals(from) && !"mothership".equals(from) && !"asteroid_belt".equals(from);
		// First part: the ground falls away and the sky turns black.
		if (fromSurface && p < 0.25F) {
			Scene base = place(from);
			float q = p / 0.25F;
			int ceiling = base.ceiling() == -1 ? -1 : lerpColour(base.ceiling(), 0x000000, Math.min(1.0F, q * 1.6F));
			return new Scene(q > 0.6F ? -1 : ceiling, base.ground(), LANDED_DEPTH + 3000.0F * q * q,
					Math.min(1.0F, q * 1.5F), starAngle, base.earth(), null, shake, base.groundTexture());
		}
		if ("earth_orbit".equals(to) || "earth".equals(to) && "earth_orbit".equals(from)) {
			return new Scene(-1, -1, 0.0F, 1.0F, starAngle, EARTH_BELOW, null, shake);
		}
		// Deep space: Earth shrinks behind, the Moon (if that is the target) grows ahead.
		float leg = fromSurface ? (p - 0.25F) / 0.75F : p;
		Body earth;
		Body moon = null;
		if (far(from) || far(to)) {
			// Interplanetary: the planet left behind shrinks to a point; the stars and the Milky Way do the rest.
			earth = "earth".equals(from) || "earth_orbit".equals(from)
					? new Body(0.0F, -150.0F + 30.0F * leg, 170.0F * (1.0F - leg) * (1.0F - leg) + 3.0F, 0) : null;
		} else if ("moon".equals(from)) {
			// Leaving the Moon: it sinks away below the bow, the Earth grows ahead.
			earth = new Body(0.0F, -60.0F, 38.0F + 132.0F * leg * leg, 0);
			moon = new Body(0.0F, -150.0F, 60.0F * (1.0F - leg) + 4.0F, 0);
		} else {
			// Leaving the Earth: it shrinks below the bow; the Moon (if that is the target) grows ahead.
			earth = new Body(0.0F, -150.0F + 30.0F * leg, 170.0F * (1.0F - leg) * (1.0F - leg) + 8.0F, 0);
			if ("moon".equals(to)) {
				moon = new Body(0.0F, MOON_AHEAD.roll(), 4.0F + 90.0F * leg * leg, 0);
			}
		}
		return new Scene(-1, -1, 0.0F, 1.0F, starAngle, earth, moon, shake);
	}

	/** Beyond the Earth-Moon system (the mothership goes either way, so it counts as neither). */
	private static boolean far(String place) {
		return !LOCAL.contains(place) && !"mothership".equals(place);
	}

	private static Scene with(Scene s, float shake, float starAngle) {
		return new Scene(s.ceiling(), s.ground(), s.groundDepth(), s.stars(), starAngle, s.earth(), s.moon(), shake,
				s.groundTexture());
	}

	private static int lerpColour(int a, int b, float t) {
		int r = (int) Mth.lerp(t, (a >> 16) & 0xFF, (b >> 16) & 0xFF);
		int g = (int) Mth.lerp(t, (a >> 8) & 0xFF, (b >> 8) & 0xFF);
		int bl = (int) Mth.lerp(t, a & 0xFF, b & 0xFF);
		return (r << 16) | (g << 8) | bl;
	}

	/** Shake strength now (0 none): the camera trembles by about this many degrees. */
	public static float shake(float partialTick) {
		return inShip() ? scene(partialTick).shake() + ClientManeuver.jolt() : 0.0F;
	}

	public static long ticks() {
		return clientTicks;
	}

	public static float time(float partialTick) {
		return clientTicks + partialTick;
	}

	/** Client tick: count time and play the ship's sounds (countdown beeps, engine roar, the hum of the drive). */
	public static void tick(Minecraft minecraft) {
		clientTicks++;
		ClientManeuver.tick();
		if (!inShip() || minecraft.player == null) {
			lastPhase = ShipFlightPhase.LANDED;
			return;
		}
		ShipFlightPhase phase = phase();
		float left = remaining(0.0F);
		if (phase == ShipFlightPhase.TAKEOFF && left <= 100 && ((int) left) % 20 == 0) {
			play(minecraft, SoundEvents.NOTE_BLOCK_PLING.value(), 0.8F, left <= 20 ? 2.0F : 1.2F);
		}
		boolean burning = phase == ShipFlightPhase.TAKEOFF && left < 60
				|| phase == ShipFlightPhase.FLIGHT && progress(0.0F) < 0.1F
				|| phase == ShipFlightPhase.LANDING;
		if (burning && clientTicks % 6 == 0) {
			play(minecraft, SoundEvents.BLAZE_BURN, 0.6F, 0.5F);
		}
		if (phase == ShipFlightPhase.FLIGHT && clientTicks % 50 == 0) {
			play(minecraft, SoundEvents.BEACON_AMBIENT, 0.7F, 0.6F);
		}
		if (phase != lastPhase && phase == ShipFlightPhase.FLIGHT) {
			play(minecraft, SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 0.6F);
		}
		lastPhase = phase;
	}

	private static void play(Minecraft minecraft, SoundEvent sound, float volume, float pitch) {
		minecraft.level.playLocalSound(minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), sound,
				SoundSource.AMBIENT, volume, pitch, false);
	}
}
