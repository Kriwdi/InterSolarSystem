package hu.kriwdi.intersolarsystem.science;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ScienceRulesTest {
	@Test
	void alienSamplesCarryTheVaelElement() {
		assertTrue((SpectrumRules.composition("singing_crystal_shard") & 1 << SpectrumRules.VAEL) != 0);
		assertEquals(0, SpectrumRules.composition("biosample") & 1 << SpectrumRules.VAEL);
		// Unknown samples get two or three Earth elements, always the same.
		int m = SpectrumRules.composition("some_rock");
		assertEquals(m, SpectrumRules.composition("some_rock"));
		assertTrue(Integer.bitCount(m) >= 2 && Integer.bitCount(m) <= 3);
		assertEquals(0, m & 1 << SpectrumRules.VAEL);
	}

	@Test
	void gradingNeedsTheRightElementsAndRewardsTheDrift() {
		int truth = SpectrumRules.composition("biosample");
		int shift = SpectrumRules.shift(42L);
		assertTrue(Math.abs(shift) <= SpectrumRules.MAX_SHIFT_TENTHS);
		assertEquals(2, SpectrumRules.grade(truth, shift + 5, truth, shift));
		assertEquals(1, SpectrumRules.grade(truth, shift + 40, truth, shift));
		assertEquals(0, SpectrumRules.grade(truth ^ 1 << 9, shift, truth, shift));
	}

	@Test
	void theMoverIsTheFindAndSloppyPlatesFlicker() {
		long seed = 1234L;
		int mover = ScopeRules.mover(seed);
		assertTrue(ScopeRules.found(seed, mover));
		assertTrue(!ScopeRules.found(seed, (mover + 1) % ScopeRules.OBJECTS));
		assertEquals(0, ScopeRules.falseFlickers(0.01, 0.7));
		assertTrue(ScopeRules.falseFlickers(0.3, 0.95) > 2);
		double[] t = ScopeRules.target(seed);
		assertTrue(Math.hypot(t[0], t[1]) > ScopeRules.AIM_RADIUS * 4);
		assertTrue(Math.abs(t[0]) <= ScopeRules.SKY / 2 && Math.abs(t[1]) <= ScopeRules.SKY / 2);
	}

	@Test
	void aSteadyHandGrowsAClearCrystal() {
		// An ideal controller (it sees the drift as it comes) stays in the band; doing nothing drifts out.
		double[] drift = CrystalRules.drift(99L, 1);
		double ideal = CrystalRules.START_TEMP;
		double idle = CrystalRules.START_TEMP;
		int good = 0;
		int lazy = 0;
		for (int t = 0; t < CrystalRules.TICKS; t++) {
			ideal += drift[t];
			double off = ideal - CrystalRules.centre(t);
			ideal -= Math.clamp(off, -CrystalRules.PUSH, CrystalRules.PUSH);
			idle += drift[t];
			if (Math.abs(ideal - CrystalRules.centre(t)) <= CrystalRules.halfBand(t, 1)) {
				good++;
			}
			if (Math.abs(idle - CrystalRules.centre(t)) <= CrystalRules.halfBand(t, 1)) {
				lazy++;
			}
		}
		assertTrue(100 * good / CrystalRules.TICKS >= CrystalRules.GOOD, "ideal " + good);
		assertTrue(100 * lazy / CrystalRules.TICKS < CrystalRules.GOOD, "idle " + lazy);
		assertNotEquals(good, lazy);
	}
}
