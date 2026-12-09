package hu.kriwdi.intersolarsystem.spaceport;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.travel.CelestialBody;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;

/**
 * Gravity assists on the mothership's long legs. A leg that crosses Jupiter's orbit can swing by Jupiter; one past
 * Saturn's, by Saturn; a leg to Mercury, by Venus; a leg out of (or into) the Sun's system dives past the Sun. Once,
 * between a fifth and seven tenths of the way, the pilot flies the pass at the helm ({@link FlybyRules}): a good pass
 * cuts up to two fifths off the rest of the leg; a low one scorches the hull, soaks the crew in radiation or runs
 * through Saturn's rings. A dive through the Sun's corona with a corona sampler aboard brings back solar plasma
 * crystals.
 */
public final class Flyby {
	public static final double WINDOW_FROM = 0.2;
	public static final double WINDOW_TO = 0.7;

	private Flyby() {
	}

	private static double days(String station) {
		String body = station.endsWith("_orbit") ? station.substring(0, station.length() - "_orbit".length()) : station;
		if (body.equals("earth") || body.equals("moon")) {
			return 0;
		}
		return SolarSystem.byId(body).map(CelestialBody::transferDays).orElse(0.0);
	}

	/** The body a leg can swing by, or null. */
	public static FlybyRules.Body assistFor(String from, String to) {
		double a = days(from);
		double b = days(to);
		double lo = Math.min(a, b);
		double hi = Math.max(a, b);
		double jupiter = SolarSystem.byId("jupiter").map(CelestialBody::transferDays).orElse(2190.0);
		double saturn = SolarSystem.byId("saturn").map(CelestialBody::transferDays).orElse(2500.0);
		if (hi >= 20000 && lo < 20000) {
			return FlybyRules.Body.SUN;
		}
		if (to.startsWith("sun") || from.startsWith("sun")) {
			return null;
		}
		if (lo < jupiter && hi > jupiter) {
			return FlybyRules.Body.JUPITER;
		}
		if (lo < saturn && hi > saturn && lo >= jupiter) {
			return FlybyRules.Body.SATURN;
		}
		if (to.startsWith("mercury") || from.startsWith("mercury")) {
			return FlybyRules.Body.VENUS;
		}
		return null;
	}

	/** The helm's lines while travelling: the assist on offer, its window, or that it was flown. */
	static void helmLines(MinecraftServer server, Mothership ship, ConsolePanel panel, ServerPlayer player, long now) {
		FlybyRules.Body body = assistFor(ship.location(), ship.target());
		if (body == null) {
			return;
		}
		Component name = Component.translatable("body.intersolarsystem." + body.id);
		double p = ship.progress(now);
		if (ship.assistDone()) {
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("flyby.intersolarsystem.done", name));
		} else if (p < 0) {
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("flyby.intersolarsystem.unknown", name));
		} else if (p < WINDOW_FROM) {
			panel.line(ConsolePanel.Tone.INFO, Component.translatable("flyby.intersolarsystem.soon", name,
					Math.round((WINDOW_FROM - p) * 100)));
		} else if (p <= WINDOW_TO) {
			panel.line(ConsolePanel.Tone.GOOD, Component.translatable("flyby.intersolarsystem.open", name));
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("flyby.intersolarsystem.how"));
			panel.primary(Component.translatable("flyby.intersolarsystem.fly", name), () -> fly(server, player));
		} else {
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("flyby.intersolarsystem.missed", name));
		}
	}

	/** Opens the flyby for the pilot (checked again: the window may have closed while the panel was open). */
	static void fly(MinecraftServer server, ServerPlayer player) {
		Mothership ship = Mothership.get(server);
		long now = server.overworld().getGameTime();
		FlybyRules.Body body = assistFor(ship.location(), ship.target());
		double p = ship.progress(now);
		if (body == null || ship.assistDone() || p < WINDOW_FROM || p > WINDOW_TO
				|| !player.level().dimension().equals(ShipDimensions.MOTHERSHIP)) {
			return;
		}
		long seed = now ^ ship.target().hashCode() * 31L;
		boolean sampler = has(player, ModItems.CORONA_SAMPLER);
		Minigames.open(player, "flyby", seed, List.of(body.ordinal(), sampler ? 1 : 0),
				(who, s, args, values) -> finish(server, who, body, s, values));
	}

	private static boolean has(ServerPlayer player, net.minecraft.world.item.Item item) {
		return player.getInventory().contains(new ItemStack(item));
	}

	/** Flies the pass again from the pilot's inputs and applies what came of it. */
	static FlybyRules.Outcome finish(MinecraftServer server, ServerPlayer player, FlybyRules.Body body, long seed,
			List<Integer> values) {
		Mothership ship = Mothership.get(server);
		long now = server.overworld().getGameTime();
		if (values.isEmpty() || ship.assistDone() || ship.target().isEmpty()) {
			return null;
		}
		double aim = values.get(0) / 10000.0;
		int[] toggles = values.subList(1, Math.min(values.size(), 33)).stream().mapToInt(Integer::intValue)
				.filter(v -> v >= 0 && v < FlybyRules.MAX_STEPS).toArray();
		FlybyRules.Outcome o = FlybyRules.simulate(body, aim, toggles);
		double target = FlybyRules.targetTurn(seed);
		double saving = FlybyRules.saving(body, o, target);
		ship.markAssist();
		long rest = Math.max(0, ship.arrival() - now);
		long cut = Math.round(rest * saving);
		ship.shorten(cut, now);
		Component name = Component.translatable("body.intersolarsystem." + body.id);
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		List<Component> report = new ArrayList<>();
		if (o.crashed()) {
			report.add(Component.translatable("flyby.intersolarsystem.crashed", name).withStyle(ChatFormatting.RED));
			ship.breakDown(server, "power");
		} else {
			report.add(Component.translatable("flyby.intersolarsystem.result", name,
					String.format("%.2f", o.periapsis()), Math.round(o.turn()), Math.round(target),
					Math.round(o.burnEfficiency() * 100), Math.max(0, cut / 1200)).withStyle(saving > 0.15
							? ChatFormatting.GREEN : ChatFormatting.YELLOW));
		}
		boolean shielded = SpaceCrane.has(server, SpaceCrane.Module.SHIELDING);
		if (o.heat() > 0.05) {
			report.add(Component.translatable(body == FlybyRules.Body.SUN ? "flyby.intersolarsystem.corona_heat"
					: "flyby.intersolarsystem.aerobrake", name).withStyle(ChatFormatting.GOLD));
			ship.breakDown(server, "coolant");
		}
		if (o.ring() > 0.1 && space != null && space.getRandom().nextDouble() < Math.min(0.9, o.ring())) {
			report.add(Component.translatable("flyby.intersolarsystem.ring_hit").withStyle(ChatFormatting.GOLD));
			ship.breakDown(server, "air");
		}
		float dose = (float) (o.rad() * body.radStrength * (shielded ? 0.4 : 1.0) + (o.crashed() ? 150 : 0));
		if (dose >= 1 && space != null) {
			report.add(Component.translatable("flyby.intersolarsystem.dose", Math.round(dose))
					.withStyle(ChatFormatting.GOLD));
			for (ServerPlayer p : space.players()) {
				hu.kriwdi.intersolarsystem.body.Body.irradiate(p, dose);
			}
		}
		if (body == FlybyRules.Body.SUN && !o.crashed() && o.periapsis() < 2.2) {
			ItemStack sampler = find(player, ModItems.CORONA_SAMPLER);
			if (!sampler.isEmpty()) {
				int crystals = 1 + (int) Math.floor((2.2 - o.periapsis()) * 2.5);
				ItemStack loot = new ItemStack(ModItems.SOLAR_PLASMA_CRYSTAL, crystals);
				if (!player.getInventory().add(loot)) {
					player.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player.level(), player.getX(),
							player.getY(), player.getZ(), loot));
				}
				sampler.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
				report.add(Component.translatable("flyby.intersolarsystem.sampled", crystals)
						.withStyle(ChatFormatting.AQUA));
			} else {
				report.add(Component.translatable("flyby.intersolarsystem.no_sampler").withStyle(ChatFormatting.GRAY));
			}
		}
		for (Component line : report) {
			Mothership.broadcast(server, line);
		}
		if (space != null) {
			space.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F,
					o.crashed() ? 0.5F : 1.4F);
		}
		hu.kriwdi.intersolarsystem.progress.ShipLog.record(server, o.crashed() ? "flyby_abort" : "flyby",
				"@body.intersolarsystem." + body.id, String.valueOf(Math.round(saving * 100)));
		return o;
	}

	private static ItemStack find(ServerPlayer player, net.minecraft.world.item.Item item) {
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(item)) {
				return inv.getItem(i);
			}
		}
		return ItemStack.EMPTY;
	}
}
