package hu.kriwdi.intersolarsystem.client.game;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.gui.screens.Screen;

import hu.kriwdi.intersolarsystem.core.Minigames;

/** Opens the screen of a game the server started, by its kind. */
public final class MinigameClient {
	private static final Map<String, Function<Minigames.Open, Screen>> SCREENS = new HashMap<>();

	private MinigameClient() {
	}

	public static void add(String kind, Function<Minigames.Open, Screen> screen) {
		SCREENS.put(kind, screen);
	}

	public static void register() {
		add("flyby", FlybyScreen::new);
		add("spectrum", SpectrumScreen::new);
		add("crystal", CrystalScreen::new);
		add("telescope", TelescopeScreen::new);
		add("skyview", SkyViewerScreen::new);
		add("vent_drone", VentDroneScreen::new);
		add("workout", WorkoutScreen::new);
		add("arcade_orbit_courier", OrbitCourierScreen::new);
		add("arcade_wreck_runner", WreckRunnerScreen::new);
		add("arcade_hull_patcher", HullPatcherScreen::new);
		ClientPlayNetworking.registerGlobalReceiver(Minigames.Open.TYPE, (payload, context) -> context.client().execute(() -> {
			Function<Minigames.Open, Screen> make = SCREENS.get(payload.kind());
			if (make != null) {
				context.client().setScreenAndShow(make.apply(payload));
			}
		}));
	}
}
