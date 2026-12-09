package hu.kriwdi.intersolarsystem.ship;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ShipWearHullTest {
	@Test
	void capsuleWearsAsBefore() {
		assertEquals(ShipWear.forTransition(ShipFlightPhase.LANDING, ShipFlightKind.NORMAL),
				ShipWear.forTransition(ShipFlightPhase.LANDING, ShipFlightKind.NORMAL, ShipHullClass.RESCUE_CAPSULE));
	}

	@Test
	void wingsChangeTheirSubsystems() {
		Map<ShipSubsystem, Integer> base = ShipWear.forTransition(ShipFlightPhase.LANDING, ShipFlightKind.NORMAL);
		Map<ShipSubsystem, Integer> cargo = ShipWear.forTransition(ShipFlightPhase.LANDING, ShipFlightKind.NORMAL,
				ShipHullClass.CARGO_MINER);
		assertEquals(base.get(ShipSubsystem.HULL_ARMOR) / 2, cargo.get(ShipSubsystem.HULL_ARMOR));
		assertEquals(base.get(ShipSubsystem.ENGINE), cargo.get(ShipSubsystem.ENGINE));
		assertFalse(ShipWear.forTransition(ShipFlightPhase.LANDING, ShipFlightKind.NORMAL,
				ShipHullClass.RESEARCH_VESSEL).containsKey(ShipSubsystem.LIFE_SUPPORT));
		Map<ShipSubsystem, Integer> scout = ShipWear.forTransition(ShipFlightPhase.LANDING, ShipFlightKind.NORMAL,
				ShipHullClass.SCOUT);
		assertEquals(base.get(ShipSubsystem.NAVIGATION_COMMS) / 2, scout.get(ShipSubsystem.NAVIGATION_COMMS));
		assertEquals(base.get(ShipSubsystem.STABILIZER) / 2, scout.get(ShipSubsystem.STABILIZER));
	}
}
