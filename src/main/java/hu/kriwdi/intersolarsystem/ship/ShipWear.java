package hu.kriwdi.intersolarsystem.ship;

import java.util.EnumMap;
import java.util.Map;

/** How much each subsystem wears out at a flight phase change. Kept in one place so balancing is easy. */
public final class ShipWear {
	private ShipWear() {
	}

	/** A test hop wears the ship half as much (rounded up) as a real flight. */
	public static Map<ShipSubsystem, Integer> forTransition(ShipFlightPhase to, ShipFlightKind kind) {
		Map<ShipSubsystem, Integer> wear = forTransition(to);
		if (kind == ShipFlightKind.TEST) {
			wear.replaceAll((subsystem, amount) -> (amount + 1) / 2);
		}
		return wear;
	}

	/**
	 * The wear of a ship of the given class: the wing changes it a little. The cargo miner's reinforced bay halves
	 * hull wear, the research vessel's greenhouse keeps the air (no life-support wear), and the scout's observation
	 * deck halves navigation and stabilizer wear.
	 */
	public static Map<ShipSubsystem, Integer> forTransition(ShipFlightPhase to, ShipFlightKind kind,
			ShipHullClass hull) {
		Map<ShipSubsystem, Integer> wear = forTransition(to, kind);
		switch (hull) {
			case CARGO_MINER -> wear.computeIfPresent(ShipSubsystem.HULL_ARMOR, (s, a) -> a / 2);
			case RESEARCH_VESSEL -> wear.remove(ShipSubsystem.LIFE_SUPPORT);
			case SCOUT -> {
				wear.computeIfPresent(ShipSubsystem.NAVIGATION_COMMS, (s, a) -> a / 2);
				wear.computeIfPresent(ShipSubsystem.STABILIZER, (s, a) -> a / 2);
			}
			default -> {
			}
		}
		wear.values().removeIf(a -> a <= 0);
		return wear;
	}

	/** Positive amounts to subtract, per subsystem, when the ship switches to {@code to}. */
	public static Map<ShipSubsystem, Integer> forTransition(ShipFlightPhase to) {
		Map<ShipSubsystem, Integer> wear = new EnumMap<>(ShipSubsystem.class);
		switch (to) {
			case FLIGHT -> {
				wear.put(ShipSubsystem.ENGINE, 4);
				wear.put(ShipSubsystem.LANDING_LAUNCH, 4);
				wear.put(ShipSubsystem.FUEL_ENERGY, 3);
			}
			case LANDING -> {
				wear.put(ShipSubsystem.ENGINE, 4);
				wear.put(ShipSubsystem.FUEL_ENERGY, 6);
				wear.put(ShipSubsystem.STABILIZER, 3);
				wear.put(ShipSubsystem.HULL_ARMOR, 2);
				wear.put(ShipSubsystem.NAVIGATION_COMMS, 2);
				wear.put(ShipSubsystem.LIFE_SUPPORT, 2);
			}
			case LANDED -> {
				wear.put(ShipSubsystem.LANDING_LAUNCH, 5);
				wear.put(ShipSubsystem.STABILIZER, 3);
				wear.put(ShipSubsystem.HULL_ARMOR, 2);
			}
			case TAKEOFF -> {
			}
		}
		return wear;
	}
}
