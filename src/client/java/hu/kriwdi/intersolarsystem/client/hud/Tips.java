package hu.kriwdi.intersolarsystem.client.hud;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Every five minutes of play a short tip that fits where the player is: the dead Earth, the small ship, the
 * mothership, open space, a rocky world, a gas giant's clouds, an ice moon, the Proxima system. One in three is a
 * general one. Each context goes through its tips in turn, so nothing repeats until all were seen. Switched off
 * (and on) in the notification log (J), remembered with the other notification settings.
 */
public final class Tips {
	/** Five minutes of game ticks. */
	static final int INTERVAL = 6000;

	/** The tips per context: tip.intersolarsystem.&lt;context&gt;.1 .. n. */
	static final Map<String, Integer> COUNT = new LinkedHashMap<>();

	static {
		COUNT.put("general", 8);
		COUNT.put("earth", 7);
		COUNT.put("ship", 6);
		COUNT.put("mothership", 6);
		COUNT.put("space", 5);
		COUNT.put("rocky", 6);
		COUNT.put("gas", 4);
		COUNT.put("ice", 4);
		COUNT.put("proxima", 5);
		COUNT.put("deep", 4);
	}

	private static final Map<String, Integer> NEXT = new HashMap<>();
	private static int ticks;
	private static int shown;

	private Tips() {
	}

	public static void tick(Minecraft mc) {
		if (mc.level == null || mc.player == null || mc.isPaused()) {
			return;
		}
		if (++ticks < INTERVAL) {
			return;
		}
		if (mc.gui.screen() != null || !Notifications.tips()) {
			// Wait for the screen to close; with tips off, start the count again.
			if (!Notifications.tips()) {
				ticks = 0;
			}
			return;
		}
		ticks = 0;
		String context = shown % 3 == 2 ? "general" : context(mc.level.dimension().identifier().getPath());
		shown++;
		Notifications.push(Component.translatable(next(context)), Notifications.Level.TIP);
	}

	/** The next tip's key in a context, round and round. */
	static String next(String context) {
		int n = COUNT.getOrDefault(context, 0);
		if (n == 0) {
			context = "general";
			n = COUNT.get(context);
		}
		int i = NEXT.getOrDefault(context, 0);
		NEXT.put(context, (i + 1) % n);
		return "tip.intersolarsystem." + context + "." + (i + 1);
	}

	/** The tip context of a dimension (by its path; vanilla's overworld is the dead Earth). */
	static String context(String dim) {
		return switch (dim) {
			case "overworld", "the_nether", "the_end" -> "earth";
			case "ship_interior" -> "ship";
			case "mothership" -> "mothership";
			case "orbit", "asteroid_belt", "saturn_rings", "kuiper_belt", "oort_cloud", "sun" -> "space";
			case "jupiter", "saturn", "uranus", "neptune" -> "gas";
			case "europa", "enceladus", "rime" -> "ice";
			case "proxima_b", "proxima_c", "proxima_d", "umbra", "hollow", "nameless" -> "proxima";
			case "deep_1", "deep_2", "deep_3", "deep_4" -> "deep";
			default -> "rocky";
		};
	}

	public static void reset() {
		ticks = 0;
	}
}
