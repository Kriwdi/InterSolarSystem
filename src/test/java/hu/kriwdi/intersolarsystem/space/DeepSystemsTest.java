package hu.kriwdi.intersolarsystem.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class DeepSystemsTest {
	@Test
	void theSameSeedDrawsTheSameFieldAndAnotherSeedAnother() {
		assertEquals(DeepSystems.generate(42L), DeepSystems.generate(42L));
		int differ = 0;
		for (long seed = 1; seed <= 20; seed++) {
			if (!DeepSystems.generate(seed).get(0).star().equals(DeepSystems.generate(seed + 100).get(0).star())) {
				differ++;
			}
		}
		assertTrue(differ > 15, "names hardly change with the seed: " + differ);
	}

	@Test
	void everySystemIsSensible() {
		for (long seed = -50; seed <= 50; seed++) {
			List<DeepSystems.System> all = DeepSystems.generate(seed * 7919L);
			assertEquals(DeepSystems.IDS.length, all.size());
			Set<String> worlds = new HashSet<>();
			double last = 0;
			for (int i = 0; i < all.size(); i++) {
				DeepSystems.System s = all.get(i);
				assertEquals(DeepSystems.IDS[i], s.id());
				assertTrue(worlds.add(s.world()), "two worlds named " + s.world());
				assertTrue(s.world().length() >= 4 && s.star().length() >= 4, s.toString());
				assertTrue(s.lightYears() > 5 && s.lightYears() < 15, s.toString());
				assertTrue(s.lightYears() > last, "the deep field is listed nearest first");
				last = s.lightYears();
				assertTrue(s.dec() >= -90 && s.dec() <= 90 && s.ra() >= 0 && s.ra() < 360, s.toString());
				assertTrue("FGKMD".indexOf(s.cls()) >= 0, s.toString());
			}
		}
	}

	@Test
	void theTableSurvivesTheTripToTheClient() {
		List<DeepSystems.System> all = DeepSystems.generate(123456789L);
		assertEquals(all, DeepSystems.decode(DeepSystems.encode(all)));
		assertTrue(DeepSystems.encode(all).length() < 2048);
	}

	@Test
	void theHazardsBite() {
		for (long seed = 0; seed < 40; seed++) {
			DeepSystems.accept(DeepSystems.encode(DeepSystems.generate(seed)));
			for (DeepSystems.System s : DeepSystems.all()) {
				float noon = DeepSystems.temperature(s.id(), true, 1.0F, 70);
				float night = DeepSystems.temperature(s.id(), true, 0.0F, 70);
				float inside = DeepSystems.temperature(s.id(), false, 0.5F, 70);
				assertTrue(noon >= night, s.toString());
				assertTrue(inside > -31 && inside < 31, "shelter should be bearable: " + s);
				switch (s.hazard()) {
					case HEAT -> assertTrue(noon > 120, "a heat world's noon is deadly: " + s);
					case COLD -> assertTrue(night < -120, "a cold world's night is deadly: " + s);
					case RADIATION -> assertTrue(DeepSystems.radiation(s.id(), true, true) > 10, s.toString());
					case FLARES -> assertNotEquals(PlanetHazards.Zone.SUN_HEAT,
							DeepSystems.zone(s.id(), true, true, 0L));
				}
				assertEquals(0.0F, DeepSystems.radiation(s.id(), false, true));
			}
		}
	}
}
