package hu.kriwdi.intersolarsystem.comms;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipNavigation;
import hu.kriwdi.intersolarsystem.ship.ShipState;
import hu.kriwdi.intersolarsystem.ship.ShipStateAccess;
import hu.kriwdi.intersolarsystem.ship.ShipTravel;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;
import hu.kriwdi.intersolarsystem.travel.TravelMath;

/**
 * Light takes time. Chat between players on different worlds is held back by the light time between them, with the
 * planets where they are on their orbits now (circular orbits, advancing with the game's travel clock): the Moon a
 * second and a bit, Mars around a minute, the outer planets two, Proxima three and a half.
 *
 * <p>The real delays (Mars 3 to 22 minutes, Proxima four years) are compressed so a conversation can still happen:
 * up to 4 s as it is, beyond that logarithmically ({@link #felt}). Players on the same world, or the same ship, hear
 * each other at once; the sender is told when the message will arrive.
 */
public final class CommsDelay {
	private CommsDelay() {
	}

	/** Light-seconds in an astronomical unit. */
	static final double LIGHT_SECONDS_PER_AU = 499.005;
	/** Proxima Centauri from the Sun, in AU. */
	static final double PROXIMA_AU = 268_770;

	/** An orbit: semi-major axis (AU), period (years), phase at time 0 (radians), and whether it goes round Proxima. */
	record Orbit(double au, double years, double phase, boolean proxima) {
	}

	/** The worlds that move on their own orbits (a moon goes with its planet; see {@link #MOONS}). */
	static final Map<String, Orbit> ORBITS = Map.ofEntries(
			Map.entry("mercury", new Orbit(0.387, 0.241, 4.40, false)),
			Map.entry("venus", new Orbit(0.723, 0.615, 3.18, false)),
			Map.entry("earth", new Orbit(1.0, 1.0, 1.75, false)),
			Map.entry("mars", new Orbit(1.524, 1.881, 6.20, false)),
			Map.entry("asteroid_belt", new Orbit(2.7, 4.44, 0.70, false)),
			Map.entry("jupiter", new Orbit(5.203, 11.86, 0.60, false)),
			Map.entry("saturn", new Orbit(9.537, 29.46, 0.87, false)),
			Map.entry("uranus", new Orbit(19.19, 84.01, 5.47, false)),
			Map.entry("neptune", new Orbit(30.07, 164.8, 5.31, false)),
			Map.entry("pluto", new Orbit(39.48, 247.9, 4.17, false)),
			Map.entry("kuiper_belt", new Orbit(45.0, 302.0, 2.10, false)),
			Map.entry("oort_cloud", new Orbit(2_000.0, 89_000.0, 3.80, false)),
			Map.entry("proxima_d", new Orbit(0.029, 0.0140, 1.0, true)),
			Map.entry("proxima_b", new Orbit(0.049, 0.0307, 2.5, true)),
			Map.entry("proxima_c", new Orbit(1.49, 5.21, 4.0, true)),
			Map.entry("umbra", new Orbit(42.0, 210.0, 0.4, true)),
			Map.entry("sun", new Orbit(0.12, 0.04, 2.0, false)),
			// Alpha Centauri is 0.2 light years from Proxima: from Earth, about as far.
			Map.entry("rime", new Orbit(1.3, 1.4, 0.8, true)),
			// The deep field: two to three times as far as Proxima, each in its own direction.
			Map.entry("deep_1", new Orbit(110_000, 1e6, 0.6, true)),
			Map.entry("deep_2", new Orbit(190_000, 1e6, 2.1, true)),
			Map.entry("deep_3", new Orbit(270_000, 1e6, 3.7, true)),
			Map.entry("deep_4", new Orbit(350_000, 1e6, 5.0, true)),
			Map.entry("hollow", new Orbit(0.9, 0.85, 3.1, true)));

	/** Moons (and orbits, rings) from their planet, in light-seconds. */
	static final Map<String, Double> MOONS = Map.ofEntries(
			Map.entry("earth_orbit", 0.002), Map.entry("moon", 1.28), Map.entry("ceres", 0.9),
			Map.entry("io", 1.41), Map.entry("europa", 2.24), Map.entry("ganymede", 3.57), Map.entry("callisto", 6.28),
			Map.entry("saturn_rings", 0.4), Map.entry("enceladus", 0.79), Map.entry("titan", 4.08),
			Map.entry("miranda", 0.43), Map.entry("titania", 1.46), Map.entry("triton", 1.18),
			Map.entry("nameless", 0.6), Map.entry("charon", 0.065));

	/** Messages on their way: the tick they arrive, to whom, what. */
	record Pending(long at, UUID to, Component line) {
	}

	private static final List<Pending> PENDING = new ArrayList<>();

	public static void register() {
		ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(CommsDelay::chat);
		ServerTickEvents.END_SERVER_TICK.register(CommsDelay::tick);
		ServerLifecycle.register(PENDING::clear);
		CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(Commands
				.literal("iss").then(Commands.literal("comms").executes(c -> status(c.getSource())))));
	}

	// ---- where a player is

	/** The place a player talks from: their world's body; in the ship, where it is landed; aboard the mothership, its
	 * station's body. */
	public static String place(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		var dim = player.level().dimension();
		if (dim.equals(ShipDimensions.INTERIOR)) {
			ShipState state = ShipStateAccess.get(server);
			return ShipNavigation.placeOf(state.landingSite().map(ShipState.LandingSite::dimension)
					.orElse(ShipTravel.OVERWORLD));
		}
		if (dim.equals(ShipDimensions.OUTPOST)) {
			String site = hu.kriwdi.intersolarsystem.spaceport.Stations.siteAt(player.blockPosition());
			return site.isEmpty() || site.equals("earth_orbit") ? "earth_orbit" : site.replace("_orbit", "");
		}
		if (dim.equals(ShipDimensions.MOTHERSHIP)) {
			String station = hu.kriwdi.intersolarsystem.spaceport.Mothership.get(server).station();
			if (station == null || station.isEmpty()) {
				return "earth_orbit";
			}
			return station.equals("earth_orbit") ? station : station.replace("_orbit", "");
		}
		return ShipNavigation.placeOf(dim.identifier().toString());
	}

	/**
	 * How far from the Sun a place is (AU; a mothership station by its body): Proxima's and Alpha Centauri's worlds are
	 * interstellar, the Oort cloud deep.
	 */
	public static double sunDistance(String place) {
		String body = place.endsWith("_orbit") && !place.equals("earth_orbit") ? place.replace("_orbit", "") : place;
		if (body.equals("earth_orbit") || body.equals("moon")) {
			return 1.0;
		}
		Orbit o = ORBITS.get(root(body));
		if (o == null) {
			return 1.0;
		}
		return o.proxima() ? PROXIMA_AU : o.au();
	}

	/** The body whose orbit a place moves on ("moon" goes with "earth"). */
	static String root(String place) {
		String p = place;
		for (int guard = 0; guard < 4; guard++) {
			if (ORBITS.containsKey(p)) {
				return p;
			}
			String next = SolarSystem.byId(p).flatMap(b -> b.parent()).orElse(null);
			if (next == null) {
				break;
			}
			p = next;
		}
		return ORBITS.containsKey(p) ? p : "earth";
	}

	/** Where a body is (AU, in the plane), the Sun at the origin; Proxima's worlds round a star far along x. */
	static double[] position(String root, long gameTime) {
		Orbit o = ORBITS.getOrDefault(root, ORBITS.get("earth"));
		double days = (double) gameTime / TravelMath.REAL_DAY_TICKS;
		double angle = o.phase() + 2 * Math.PI * days / (o.years() * 365.25);
		double x = o.au() * Math.cos(angle);
		double y = o.au() * Math.sin(angle);
		return new double[] {o.proxima() ? x + PROXIMA_AU : x, y};
	}

	/** The real one-way light time between two places, in seconds. */
	public static double lightSeconds(String a, String b, long gameTime) {
		if (a.equals(b)) {
			return 0;
		}
		String ra = root(a);
		String rb = root(b);
		if (ra.equals(rb)) {
			// Two places round one planet: the moons' distances (a body to its own moon, or moon to moon, roughly).
			double da = a.equals(ra) ? 0 : MOONS.getOrDefault(a, 1.0);
			double db = b.equals(rb) ? 0 : MOONS.getOrDefault(b, 1.0);
			return Math.abs(da - db) < 1e-6 ? Math.max(da, db) * 0.5 : Math.abs(da - db) + Math.min(da, db) * 0.5;
		}
		double[] pa = position(ra, gameTime);
		double[] pb = position(rb, gameTime);
		double au = Math.hypot(pa[0] - pb[0], pa[1] - pb[1]);
		return au * LIGHT_SECONDS_PER_AU + MOONS.getOrDefault(a, 0.0) + MOONS.getOrDefault(b, 0.0);
	}

	/** The delay a conversation is held back by: as it is up to 4 s, beyond that logarithmic (Mars about a minute,
	 * Neptune under two, Proxima three and a half). */
	public static double felt(double lightSeconds) {
		return lightSeconds <= 4 ? lightSeconds : 4 + 12 * Math.log(lightSeconds / 4);
	}

	public static double delay(ServerPlayer from, ServerPlayer to) {
		if (from.level().dimension().equals(to.level().dimension()) && !from.level().dimension().equals(
				ShipDimensions.INTERIOR)) {
			return 0;
		}
		return felt(lightSeconds(place(from), place(to), from.level().getGameTime()));
	}

	// ---- chat

	private static boolean chat(PlayerChatMessage message, ServerPlayer sender, net.minecraft.network.chat.ChatType.Bound params) {
		MinecraftServer server = sender.level().getServer();
		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		boolean far = false;
		for (ServerPlayer p : players) {
			if (p != sender && delay(sender, p) >= 0.25) {
				far = true;
				break;
			}
		}
		if (!far) {
			return true;
		}
		Component line = Component.translatable("chat.type.text", sender.getDisplayName(), message.decoratedContent());
		String from = place(sender);
		long now = server.getTickCount();
		List<Component> arrivals = new ArrayList<>();
		double longest = 0;
		for (ServerPlayer p : players) {
			double d = p == sender ? 0 : delay(sender, p);
			if (d < 0.25) {
				p.sendSystemMessage(line);
				continue;
			}
			long ticks = Math.round(d * 20);
			MutableComponent stamped = Component.translatable("comms.intersolarsystem.received",
					Component.translatable("body.intersolarsystem." + from), seconds(d))
					.withStyle(ChatFormatting.DARK_GRAY).append(" ").append(line);
			synchronized (PENDING) {
				PENDING.add(new Pending(now + ticks, p.getUUID(), stamped));
			}
			if (d > longest) {
				longest = d;
			}
			if (arrivals.size() < 4) {
				arrivals.add(Component.translatable("comms.intersolarsystem.leg", p.getDisplayName(),
						Component.translatable("body.intersolarsystem." + place(p)), seconds(d)));
			}
		}
		MutableComponent note = Component.translatable("comms.intersolarsystem.sent").withStyle(ChatFormatting.GRAY);
		for (int i = 0; i < arrivals.size(); i++) {
			note.append(i == 0 ? " " : ", ").append(arrivals.get(i));
		}
		sender.sendSystemMessage(note);
		server.sendSystemMessage(Component.literal("[comms +" + Math.round(longest) + "s] ").append(line));
		return false;
	}

	static Component seconds(double s) {
		if (s < 10) {
			return Component.literal(String.format(java.util.Locale.ROOT, "%.1f", s));
		}
		return Component.literal(Long.toString(Math.round(s)));
	}

	private static void tick(MinecraftServer server) {
		if (PENDING.isEmpty()) {
			return;
		}
		long now = server.getTickCount();
		synchronized (PENDING) {
			Iterator<Pending> it = PENDING.iterator();
			while (it.hasNext()) {
				Pending p = it.next();
				if (p.at() > now) {
					continue;
				}
				it.remove();
				ServerPlayer to = server.getPlayerList().getPlayer(p.to());
				if (to != null) {
					to.sendSystemMessage(p.line());
					to.level().playSound(null, to.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(),
							SoundSource.PLAYERS, 0.25F, 1.6F);
				}
			}
		}
	}

	/** Messages still on their way (tests). */
	public static int pending() {
		return PENDING.size();
	}

	// ---- the command

	private static int status(CommandSourceStack source) {
		ServerPlayer self = source.getPlayer();
		MinecraftServer server = source.getServer();
		if (self == null) {
			return 0;
		}
		String here = place(self);
		source.sendSuccess(() -> Component.translatable("comms.intersolarsystem.here",
				Component.translatable("body.intersolarsystem." + here)).withStyle(ChatFormatting.AQUA), false);
		int n = 0;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (p == self) {
				continue;
			}
			double light = lightSeconds(here, place(p), self.level().getGameTime());
			double d = delay(self, p);
			n++;
			source.sendSuccess(() -> Component.translatable("comms.intersolarsystem.row", p.getDisplayName(),
					Component.translatable("body.intersolarsystem." + place(p)), seconds(d), real(light))
					.withStyle(ChatFormatting.GRAY), false);
		}
		// And the worlds themselves, for planning: home, and the places one is likely to talk to.
		for (String target : new String[] {"earth", "moon", "mars", "jupiter", "saturn", "neptune", "proxima_b"}) {
			if (target.equals(here)) {
				continue;
			}
			double light = lightSeconds(here, target, self.level().getGameTime());
			source.sendSuccess(() -> Component.translatable("comms.intersolarsystem.world",
					Component.translatable("body.intersolarsystem." + target), seconds(felt(light)), real(light))
					.withStyle(ChatFormatting.DARK_GRAY), false);
		}
		return Math.max(1, n);
	}

	/** A real light time, readably: seconds, minutes, hours, days or years. */
	static Component real(double s) {
		if (s < 120) {
			return Component.translatable("comms.intersolarsystem.real_s", seconds(s));
		}
		if (s < 7200) {
			return Component.translatable("comms.intersolarsystem.real_m", Math.round(s / 60));
		}
		if (s < 172_800) {
			return Component.translatable("comms.intersolarsystem.real_h", Math.round(s / 3600));
		}
		if (s < 3.15e7) {
			return Component.translatable("comms.intersolarsystem.real_d", Math.round(s / 86_400));
		}
		return Component.translatable("comms.intersolarsystem.real_y",
				String.format(java.util.Locale.ROOT, "%.1f", s / 3.156e7));
	}

	/** Clears the queue when the server stops. */
	static final class ServerLifecycle {
		static void register(Runnable clear) {
			net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(s -> clear.run());
		}
	}
}
