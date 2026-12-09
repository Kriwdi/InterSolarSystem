package hu.kriwdi.intersolarsystem.body;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The body's heat balance and the radiation rules, as pure numbers. */
class BodyModelTest {
	private static float after(int seconds, float ambient, float conductance) {
		float t = BodyState.NORMAL_TEMP;
		for (int i = 0; i < seconds; i++) {
			t = Climate.stepTemperature(t, ambient, conductance, 1.0F)[0];
		}
		return t;
	}

	@Test
	void roomTemperatureChangesNothing() {
		assertEquals(37.0F, after(3600, 21.0F, 1.0F), 1e-4);
	}

	@Test
	void frozenCityNightChillsTheUnclothedInMinutes() {
		assertTrue(after(30, -40.0F, 1.0F) > 35.0F, "not at once");
		assertTrue(after(120, -40.0F, 1.0F) < 35.0F, "hypothermia within two minutes");
		assertTrue(after(400, -40.0F, 1.0F) < 31.0F, "deadly after a few more");
	}

	@Test
	void leatherKeepsTheFrozenCityBearable() {
		float conductance = 1.0F - 4 * 0.15F;
		assertTrue(after(3600, -40.0F, conductance) > 36.0F);
	}

	@Test
	void middaySunOnTheSaltFlatsOverheats() {
		assertTrue(after(60, 64.0F, 1.0F) < 38.5F, "not at once");
		assertTrue(after(600, 64.0F, 1.0F) > 39.5F, "heat exhaustion within ten minutes");
	}

	@Test
	void shadeOnTheSaltFlatsIsSurvivable() {
		assertTrue(after(3600, 40.0F, 1.0F) < 38.5F);
	}

	@Test
	void mercuryDayCooksASuitWithoutHeatShield() {
		assertTrue(after(90, 430.0F, 0.3F) > 41.0F);
	}

	@Test
	void moonNightInASuitIsAThreatOnlyOverTime() {
		assertTrue(after(60, -150.0F, 0.3F) > 35.0F);
		assertTrue(after(900, -150.0F, 0.3F) < 33.0F);
	}

	@Test
	void temperatureStaysInItsRange() {
		assertTrue(after(10_000, 465.0F, 1.0F) <= 46.0F);
		assertTrue(after(10_000, -230.0F, 1.0F) >= 20.0F);
	}

	@Test
	void comfortBand() {
		assertEquals(0.0F, Climate.gap(15.0F));
		assertEquals(-5.0F, Climate.gap(5.0F));
		assertEquals(2.0F, Climate.gap(30.0F));
	}

	@Test
	void solarWindStaysInItsRangeAndVaries() {
		float min = 9;
		float max = 0;
		double sum = 0;
		for (long hour = 0; hour < 10_000; hour++) {
			float w = Exposure.solarWind(hour * 1000L);
			min = Math.min(min, w);
			max = Math.max(max, w);
			sum += w;
		}
		assertTrue(min >= 0.5F && max <= 2.0F);
		assertTrue(max > 1.8F && min < 0.55F, "both calm and gale hours");
		double mean = sum / 10_000;
		assertTrue(mean > 0.9 && mean < 1.2, "moderate on average: " + mean);
	}

	@Test
	void doseStages() {
		assertEquals(0, BodyState.stage(999.0F));
		assertEquals(1, BodyState.stage(1000.0F));
		assertEquals(2, BodyState.stage(2500.0F));
		assertEquals(3, BodyState.stage(4000.0F));
		assertEquals(4, BodyState.stage(BodyState.LETHAL_DOSE));
	}
}
