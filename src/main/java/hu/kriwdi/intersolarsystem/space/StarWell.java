package hu.kriwdi.intersolarsystem.space;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Helios' star well: the Sun pulls. The observatory hangs a long way out, where the pull is a whisper; fly sunward and
 * it grows with the inverse square of the distance, and so do the heat and the proton wind. Past {@link #WARN} the
 * suit's computer warns; past {@link #NO_RETURN} the pull is stronger than a suit's thrusters, and what is left is a
 * slow fall into the photosphere. The Sun's disc in the sky grows as it is approached ({@link #scale}).
 *
 * <p>The well's axis is the direction the Sun hangs in Helios' sky ({@link #AXIS_X}, {@link #AXIS_Z}); distances are
 * blocks to the photosphere, measured along it from {@link #SURFACE}.
 */
public final class StarWell {
	/** The Sun's direction in Helios' sky (a unit vector in x/z). */
	public static final double AXIS_X = 0.0;
	public static final double AXIS_Z = 1.0;
	/** Where the photosphere is, along the axis (blocks from the origin). */
	public static final double SURFACE = 1030.0;
	/** The observatory's distance from the photosphere: everything is scaled to it. */
	public static final double HOME = 1030.0;
	/** The pull at the observatory (blocks per tick per tick). */
	public static final double PULL_HOME = 0.0006;
	/** What a suit's thrusters (and a jump) can fight: past this pull there is no way back. */
	public static final double THRUST = 0.05;
	public static final double WARN = 380.0;
	public static final double NO_RETURN = HOME * Math.sqrt(PULL_HOME / THRUST);
	/** Where nothing survives. */
	public static final double BURN = 40.0;

	private StarWell() {
	}

	/** Blocks from the photosphere at a position. */
	public static double distance(double x, double z) {
		return Math.max(1.0, SURFACE - (x * AXIS_X + z * AXIS_Z));
	}

	/** The Sun's pull there (blocks per tick per tick), the inverse square of the distance. */
	public static double pull(double distance) {
		return Math.min(0.4, PULL_HOME * (HOME / distance) * (HOME / distance));
	}

	/** How much hotter and harsher than at the observatory (1 there, the inverse square sunward). */
	public static float intensity(double distance) {
		return (float) Math.min(400.0, (HOME / distance) * (HOME / distance));
	}

	/** The Sun's sprite size in the sky: its apparent width grows as 1/distance (capped, it fills the sky). */
	public static float scale(double distance) {
		return (float) Math.min(520.0, 150.0 * HOME / distance);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel sun = server.getLevel(Worlds.SUN.dimension());
			if (sun != null) {
				tick(sun);
			}
		});
	}

	private static void tick(ServerLevel level) {
		if (!level.dimension().equals(Worlds.SUN.dimension())) {
			return;
		}
		for (ServerPlayer p : level.players()) {
			if (p.isSpectator() || p.isCreative()) {
				continue;
			}
			double d = distance(p.getX(), p.getZ());
			double a = pull(d);
			// The pull is felt drifting free under the open sky (the station's decks hold you); applied in five-tick
			// steps so the client is not corrected every tick.
			if (level.getGameTime() % 5 == 0 && !p.onGround() && level.canSeeSky(p.blockPosition())) {
				p.push(new Vec3(AXIS_X * a * 5, 0, AXIS_Z * a * 5));
				p.syncVelocity = true;
			}
			if (level.getGameTime() % 40 == 0 && d < WARN) {
				String key = d < NO_RETURN ? "star_well.intersolarsystem.no_return" : "star_well.intersolarsystem.warning";
				p.sendOverlayMessage(Component.translatable(key, (int) d,
						String.format(java.util.Locale.ROOT, "%.1f", a * 400), (int) Math.max(0, d - NO_RETURN))
						.withStyle(d < NO_RETURN ? ChatFormatting.RED : ChatFormatting.GOLD));
			}
			if (d < NO_RETURN && level.getGameTime() % 20 == 0) {
				p.igniteForSeconds(4.0F);
				p.hurtServer(level, level.damageSources().inFire(), (float) Math.min(40.0, 2.0 * NO_RETURN / d));
			}
			if (d < BURN && p.isAlive()) {
				p.hurtServer(level, level.damageSources().lava(), 1000.0F);
			}
		}
	}
}
