package hu.kriwdi.intersolarsystem.spaceport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FlybyRulesTest {
	@Test
	void lowerPassTurnsHarder() {
		var high = FlybyRules.simulate(FlybyRules.Body.JUPITER, 5.0, new int[0]);
		var low = FlybyRules.simulate(FlybyRules.Body.JUPITER, 3.0, new int[0]);
		assertFalse(high.crashed());
		assertFalse(low.crashed());
		assertTrue(low.turn() > high.turn(), low.turn() + " vs " + high.turn());
		assertTrue(low.periapsis() < high.periapsis());
	}

	@Test
	void everyTargetTurnCanBeAimedFor() {
		for (FlybyRules.Body body : FlybyRules.Body.values()) {
			for (double turn = 62; turn <= 92; turn += 10) {
				double aim = FlybyRules.aimFor(body, turn);
				var o = FlybyRules.simulate(body, aim, new int[0]);
				assertFalse(o.crashed(), body + " " + turn);
				assertEquals(turn, o.turn(), 3.0, body + " aim " + aim);
			}
		}
	}

	@Test
	void burningDeepIsWorthMore() {
		double aim = FlybyRules.aimFor(FlybyRules.Body.SUN, 80);
		var plain = FlybyRules.simulate(FlybyRules.Body.SUN, aim, new int[0]);
		// Find the periapsis step, then burn around it versus at the very start.
		int peri = 0;
		double best = Double.MAX_VALUE;
		double[] s = FlybyRules.start(aim);
		for (int i = 0; i < FlybyRules.MAX_STEPS; i++) {
			FlybyRules.step(s, FlybyRules.Body.SUN, false);
			double r = Math.hypot(s[0], s[1]);
			if (r < best) {
				best = r;
				peri = i;
			}
		}
		var deep = FlybyRules.simulate(FlybyRules.Body.SUN, aim, new int[] {peri - 75, peri + 75});
		var early = FlybyRules.simulate(FlybyRules.Body.SUN, aim, new int[] {0, 150});
		assertTrue(deep.burnEfficiency() > early.burnEfficiency() + 0.1,
				deep.burnEfficiency() + " vs " + early.burnEfficiency());
		double target = plain.turn();
		assertTrue(FlybyRules.saving(FlybyRules.Body.SUN, plain, target) >= 0.09);
	}

	@Test
	void aimingIntoTheBodyCrashes() {
		assertTrue(FlybyRules.simulate(FlybyRules.Body.VENUS, FlybyRules.MIN_AIM, new int[0]).crashed());
		assertEquals(0.0, FlybyRules.saving(FlybyRules.Body.VENUS,
				FlybyRules.simulate(FlybyRules.Body.VENUS, FlybyRules.MIN_AIM, new int[0]), 80));
	}
}
