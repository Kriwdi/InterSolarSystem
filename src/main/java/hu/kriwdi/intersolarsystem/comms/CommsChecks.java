package hu.kriwdi.intersolarsystem.comms;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.server.MinecraftServer;

/**
 * Smoke test of the light delay (the Moon a second and a bit, Mars minutes really and about a minute felt, Proxima
 * years really and a few minutes felt; moons of one planet close) and of the worlds' music (every world's dimension
 * type names a music event, and every event's tracks are in the jar).
 */
public final class CommsChecks {
	private CommsChecks() {
	}

	static final String[] WORLDS = {"orbit", "ship_interior", "moon", "mars", "venus", "mercury", "asteroid_belt",
			"ceres", "jupiter", "io", "europa", "ganymede", "callisto", "saturn", "saturn_rings", "titan", "enceladus",
			"uranus", "miranda", "titania", "neptune", "triton", "nameless", "pluto", "charon", "kuiper_belt",
			"oort_cloud", "proxima_b", "proxima_c", "proxima_d", "umbra"};
	static final String[] EARTH = {"ash_desert", "dried_seabed", "petrified_forest", "irradiated_crater",
			"frozen_megalopolis", "acid_swamp", "junk_mountains", "salt_flats", "deep_canyons", "oasis",
			"abandoned_farmland", "oil_field"};

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		long t = server.overworld().getGameTime();
		double moon = CommsDelay.lightSeconds("earth", "moon", t);
		if (moon < 1.2 || moon > 1.4 || Math.abs(CommsDelay.felt(moon) - moon) > 1e-9) {
			bad.append(" moon=").append(moon);
		}
		double minMars = Double.MAX_VALUE;
		double maxMars = 0;
		for (long k = 0; k < 800; k++) {
			// Over a whole synodic period (780 days): Mars from about 3 to 22 light-minutes.
			double s = CommsDelay.lightSeconds("earth", "mars", k * hu.kriwdi.intersolarsystem.travel.TravelMath
					.REAL_DAY_TICKS);
			minMars = Math.min(minMars, s);
			maxMars = Math.max(maxMars, s);
		}
		if (minMars < 150 || minMars > 300 || maxMars < 1150 || maxMars > 1400) {
			bad.append(" mars=").append(Math.round(minMars)).append("..").append(Math.round(maxMars));
		}
		double feltMars = CommsDelay.felt(CommsDelay.lightSeconds("earth", "mars", t));
		double proxima = CommsDelay.lightSeconds("earth", "proxima_b", t);
		double feltProxima = CommsDelay.felt(proxima);
		if (feltMars < 30 || feltMars > 90 || proxima < 1.2e8 || proxima > 1.5e8 || feltProxima < 150
				|| feltProxima > 260) {
			bad.append(" felt(").append(Math.round(feltMars)).append(',').append(Math.round(feltProxima)).append(')');
		}
		double moons = CommsDelay.lightSeconds("io", "europa", t);
		double cd = CommsDelay.lightSeconds("proxima_c", "proxima_d", t);
		if (moons > 6 || moons <= 0 || cd < 100 || cd > 1000 || !CommsDelay.root("ceres").equals("asteroid_belt")
				|| !CommsDelay.root("earth_orbit").equals("earth") || !CommsDelay.root("titan").equals("saturn")) {
			bad.append(" local(").append(moons).append(',').append(Math.round(cd)).append(')');
		}
		// The music: the events every world names, and their tracks.
		Set<String> events = new HashSet<>();
		for (String w : WORLDS) {
			String ev = music("/data/intersolarsystem/dimension_type/" + w + ".json");
			if (ev == null) {
				bad.append(" no-music:").append(w);
			} else {
				events.add(ev);
			}
		}
		for (String b : EARTH) {
			String ev = music("/data/intersolarsystem/worldgen/biome/" + b + ".json");
			if (ev == null) {
				bad.append(" no-music:").append(b);
			} else {
				events.add(ev);
			}
		}
		JsonObject sounds = json("/assets/intersolarsystem/sounds.json");
		int tracks = 0;
		for (String ev : events) {
			String key = ev.substring(ev.indexOf(':') + 1);
			if (sounds == null || !sounds.has(key)) {
				bad.append(" no-event:").append(key);
				continue;
			}
			for (var s : sounds.getAsJsonObject(key).getAsJsonArray("sounds")) {
				String name = s.getAsJsonObject().get("name").getAsString();
				String path = "/assets/intersolarsystem/sounds/" + name.substring(name.indexOf(':') + 1) + ".ogg";
				if (CommsChecks.class.getResource(path) == null) {
					bad.append(" no-track:").append(path);
				}
				tracks++;
			}
		}
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] comms and music:{}", bad);
		} else {
			log.info("[SMOKETEST] comms and music OK: Moon {} s, Mars {}..{} light-s (felt now {} s), Proxima {} years "
					+ "(felt {} s); {} music events, {} tracks", String.format(java.util.Locale.ROOT, "%.2f", moon),
					Math.round(minMars), Math.round(maxMars), Math.round(feltMars),
					String.format(java.util.Locale.ROOT, "%.2f", proxima / 3.156e7), Math.round(feltProxima),
					events.size(), tracks);
		}
	}

	private static JsonObject json(String path) {
		try (InputStream in = CommsChecks.class.getResourceAsStream(path)) {
			return in == null ? null : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
					.getAsJsonObject();
		} catch (Exception e) {
			return null;
		}
	}

	private static String music(String path) {
		JsonObject o = json(path);
		if (o == null || !o.has("attributes")) {
			return null;
		}
		JsonObject a = o.getAsJsonObject("attributes");
		if (!a.has("minecraft:audio/background_music")) {
			return null;
		}
		return a.getAsJsonObject("minecraft:audio/background_music").getAsJsonObject("default").get("sound")
				.getAsString();
	}
}
