package hu.kriwdi.intersolarsystem.space;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The deep field: four uncharted star systems past Alpha Centauri, one world each (dimensions deep_1..deep_4, their
 * ground from tools/worldgen/make_deep.py). What every save's deep field holds is drawn from the world seed: the star's
 * name and class, how far it is, where it stands in the sky, the world's name and the hazard that makes it hard.
 *
 * <p>The slots keep their character (the ember world is always hot and red, the tide world wet, the rust world
 * dim and cratered, the garden world green); the seed picks the rest. They are hidden in the catalogue until a
 * telescope round another star photographs them ({@code science.SkyView}): from home they are lost in the glare
 * of nearer stars. The server sends the table to every player as they join; the client puts the names into the
 * language table, so the same {@code body.intersolarsystem.deep_N} key reads the seed's name everywhere.
 */
public final class DeepSystems {
	public static final String[] IDS = {"deep_1", "deep_2", "deep_3", "deep_4"};

	/** What makes a deep world hard. */
	public enum Hazard {
		/** A hot star close in: the open ground cooks by day. */
		HEAT,
		/** A young star that flares: warning, then a storm of protons out in the open. */
		FLARES,
		/** A strong field round the world: belts of radiation over all its open ground. */
		RADIATION,
		/** A dim star far off: bitter cold, worse at night. */
		COLD;

		public String key() {
			return "deep.intersolarsystem.hazard." + name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * One system. {@code star}/{@code world}: names; {@code cls}: spectral class letter (K, M, G, F) or D (a white
	 * dwarf); {@code lightYears} from the Sun; {@code ra}/{@code dec}: where it stands in Proxima's sky (degrees);
	 * {@code colour}: the star's colour; {@code hazard}; {@code moons}: the world's moon count (flavour).
	 */
	public record System(String id, String star, String world, char cls, double lightYears, double ra, double dec,
			int colour, Hazard hazard, int moons) {
	}

	private static final String[] START = {"Ka", "Ve", "Or", "Ty", "Sa", "Ne", "Ar", "Il", "Mo", "Zu", "Hes", "Dra", "Cel",
			"Va", "Ul", "Re", "Tha", "Ix", "Lo", "Me", "Pyr", "Sel", "Os", "En"};
	private static final String[] MIDDLE = {"ra", "le", "mi", "do", "ru", "the", "ni", "va", "lo", "ce", "sa", "ri", "ta",
			"no", "pha", ""};
	private static final String[] END = {"x", "n", "s", "th", "ra", "ris", "nos", "lia", "ne", "ron", "dar", "mir",
			"tis", "vel", "on", "a"};
	private static final String[] CATALOGUE = {"HD", "GJ", "LHS", "HIP", "Ross", "Wolf", "LP"};

	/** Each slot's possible star classes and hazards (the world's character fixes them loosely). */
	private static final char[][] CLASSES = {{'K', 'M', 'K'}, {'F', 'G', 'G'}, {'M', 'D', 'M'}, {'K', 'G', 'K'}};
	private static final Hazard[][] HAZARDS = {{Hazard.HEAT, Hazard.FLARES}, {Hazard.FLARES, Hazard.RADIATION},
			{Hazard.COLD, Hazard.RADIATION}, {Hazard.RADIATION, Hazard.COLD}};

	private static volatile List<System> systems = generate(0L);

	private DeepSystems() {
	}

	/** The deep field a seed draws. */
	public static List<System> generate(long seed) {
		Random rnd = new Random(seed ^ 0x5EED_DEE9L);
		List<System> out = new ArrayList<>();
		java.util.Set<String> used = new java.util.HashSet<>();
		for (int i = 0; i < IDS.length; i++) {
			String name;
			do {
				name = START[rnd.nextInt(START.length)] + MIDDLE[rnd.nextInt(MIDDLE.length)] + END[rnd.nextInt(END.length)];
			} while (name.length() < 4 || !used.add(name));
			String star = rnd.nextInt(3) == 0
					? CATALOGUE[rnd.nextInt(CATALOGUE.length)] + " " + (100 + rnd.nextInt(9800))
					: name;
			// The world: the star's name with its letter, or (round a catalogue star) a name of its own.
			String world = star.equals(name) ? name + " " + (char) ('b' + rnd.nextInt(3)) : name;
			char cls = CLASSES[i][rnd.nextInt(CLASSES[i].length)];
			double ly = Math.round((5.2 + i * 2.3 + rnd.nextDouble() * 2.0) * 100) / 100.0;
			// Spread round Proxima's sky, away from the black hole's lens and Alpha Centauri.
			double ra = (40 + i * 85 + rnd.nextDouble() * 50) % 360;
			double dec = -50 + rnd.nextDouble() * 100;
			int colour = switch (cls) {
				case 'F' -> 0xFFF4F4FF;
				case 'G' -> 0xFFFFF2C8;
				case 'K' -> 0xFFFFC890;
				case 'M' -> 0xFFFF8A60;
				default -> 0xFFD8E4FF;
			};
			Hazard hazard = HAZARDS[i][rnd.nextInt(HAZARDS[i].length)];
			out.add(new System(IDS[i], star, world, cls, ly, ra, dec, colour, hazard, rnd.nextInt(4)));
		}
		return List.copyOf(out);
	}

	public static List<System> all() {
		return systems;
	}

	public static boolean is(String body) {
		return body.startsWith("deep_");
	}

	public static System of(String body) {
		for (System s : systems) {
			if (s.id().equals(body)) {
				return s;
			}
		}
		return systems.get(0);
	}

	/** The client's copy, from the server's table. */
	public static void accept(String encoded) {
		List<System> got = decode(encoded);
		if (got.size() == IDS.length) {
			systems = got;
		}
	}

	// ---- Hazards (PlanetHazards, Climate and Exposure ask here).

	/** The hazard zone on a deep world (see {@link PlanetHazards#zone}). */
	public static PlanetHazards.Zone zone(String body, boolean open, boolean sunlit, long time) {
		System s = of(body);
		return switch (s.hazard()) {
			case HEAT -> open && sunlit ? PlanetHazards.Zone.SUN_HEAT : PlanetHazards.Zone.NONE;
			case FLARES -> {
				int f = PlanetHazards.deepFlare(time, body.hashCode());
				if (f == 2) {
					yield open ? PlanetHazards.Zone.FLARE : PlanetHazards.Zone.FLARE_WARNING;
				}
				yield f == 1 ? PlanetHazards.Zone.FLARE_WARNING : PlanetHazards.Zone.NONE;
			}
			case RADIATION -> open ? PlanetHazards.Zone.RADIATION : PlanetHazards.Zone.NONE;
			case COLD -> open ? sunlit ? PlanetHazards.Zone.CRYO_COLD : PlanetHazards.Zone.EXTREME_COLD
					: PlanetHazards.Zone.NONE;
		};
	}

	/** The open-air temperature (degrees C), by day and night, from the slot, the star and the hazard. */
	public static float temperature(String body, boolean open, float daylight, int y) {
		System s = of(body);
		float day;
		float night;
		switch (s.id()) {
			case "deep_1" -> {
				day = 70;
				night = 15;
			}
			case "deep_2" -> {
				day = 34;
				night = 22;
			}
			case "deep_3" -> {
				day = -40;
				night = -95;
			}
			default -> {
				day = 18;
				night = -6;
			}
		}
		float star = switch (s.cls()) {
			case 'F' -> 12;
			case 'G' -> 4;
			case 'K' -> 0;
			case 'M' -> -10;
			default -> -25;
		};
		if (s.hazard() == Hazard.HEAT) {
			day += 120;
		}
		if (s.hazard() == Hazard.COLD) {
			day -= 60;
			night -= 130;
		}
		if (!open) {
			return Math.max(-30.0F, Math.min(30.0F, (day + night) / 2 + star));
		}
		return night + (day - night) * daylight + star;
	}

	/** The dose rate (mSv per minute, as {@code body.Exposure} counts) out in the open. */
	public static float radiation(String body, boolean open, boolean day) {
		System s = of(body);
		if (!open) {
			return 0.0F;
		}
		return switch (s.hazard()) {
			case RADIATION -> 22.0F;
			case FLARES -> day ? 1.2F : 0.2F;
			case HEAT -> day ? 0.8F : 0.1F;
			case COLD -> 0.15F;
		};
	}

	// ---- The table, to the clients.

	public record Sync(String data) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<Sync> TYPE = new CustomPacketPayload.Type<>(ModIds.id("deep_systems"));
		public static final StreamCodec<ByteBuf, Sync> CODEC = ByteBufCodecs.stringUtf8(2048).map(Sync::new, Sync::data);

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static String encode(List<System> list) {
		StringBuilder b = new StringBuilder();
		for (System s : list) {
			if (!b.isEmpty()) {
				b.append(';');
			}
			b.append(String.join("|", s.id(), s.star().replace('|', ' ').replace(';', ' '),
					s.world().replace('|', ' ').replace(';', ' '), String.valueOf(s.cls()),
					String.valueOf(s.lightYears()), String.valueOf(s.ra()), String.valueOf(s.dec()),
					Integer.toHexString(s.colour()), s.hazard().name(), String.valueOf(s.moons())));
		}
		return b.toString();
	}

	public static List<System> decode(String data) {
		List<System> out = new ArrayList<>();
		for (String row : data.split(";")) {
			String[] f = row.split("\\|");
			if (f.length != 10) {
				continue;
			}
			try {
				out.add(new System(f[0], f[1], f[2], f[3].charAt(0), Double.parseDouble(f[4]), Double.parseDouble(f[5]),
						Double.parseDouble(f[6]), (int) Long.parseLong(f[7], 16), Hazard.valueOf(f[8]),
						Integer.parseInt(f[9])));
			} catch (RuntimeException e) {
				// A bad row: skipped (the table keeps its old value if any is missing).
			}
		}
		return out;
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(Sync.TYPE, Sync.CODEC);
		ServerLifecycleEvents.SERVER_STARTED.register(DeepSystems::start);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerPlayNetworking.send(handler.player,
				new Sync(encode(systems))));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 100 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				if (is(player.level().dimension().identifier().getPath()) && player.onGround()) {
					hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "sky/deep_landfall");
				}
			}
		});
	}

	private static void start(MinecraftServer server) {
		systems = generate(server.overworld().getSeed());
	}
}
