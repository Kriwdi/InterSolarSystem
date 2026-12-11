package hu.kriwdi.intersolarsystem.science;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class SkyCatalogTest {
	@Test
	void everyTargetHasItsOwnIdAndIsSomewhereSensible() {
		Set<String> ids = new HashSet<>();
		for (SkyCatalog.Target t : SkyCatalog.TARGETS) {
			assertTrue(ids.add(t.id()), t.id());
			for (SkyCatalog.Observer o : SkyCatalog.Observer.values()) {
				double[] s = SkyCatalog.seen(t, o, 123);
				if (s == null) {
					continue;
				}
				for (double v : s) {
					assertTrue(Double.isFinite(v), t.id() + " from " + o);
				}
				assertTrue(s[0] >= -1 && s[0] <= 361 && s[1] >= -90 && s[1] <= 90, t.id() + " from " + o);
				assertTrue(s[3] >= 0 && s[3] <= 1, t.id() + " phase from " + o);
			}
		}
		assertEquals(SkyCatalog.TARGETS.size(), ids.size());
	}

	@Test
	void theSolarSystemFadesFromAnotherStar() {
		SkyCatalog.Target jupiter = SkyCatalog.TARGETS.get(SkyCatalog.index("jupiter"));
		assertNotNull(SkyCatalog.seen(jupiter, SkyCatalog.Observer.EARTH, 10));
		assertNull(SkyCatalog.seen(jupiter, SkyCatalog.Observer.PROXIMA, 10));
		assertNull(SkyCatalog.seen(jupiter, SkyCatalog.Observer.JUPITER, 10));
		// From Proxima the Sun is a star in Cassiopeia, and Umbra fills a good part of the sky.
		double[] sun = SkyCatalog.seen(SkyCatalog.TARGETS.get(SkyCatalog.index("sun")), SkyCatalog.Observer.PROXIMA, 10);
		assertTrue(SkyCatalog.separation(sun[0], sun[1], 14, 60) < 25);
		double[] umbra = SkyCatalog.seen(SkyCatalog.TARGETS.get(SkyCatalog.index("umbra")), SkyCatalog.Observer.PROXIMA, 10);
		assertTrue(umbra[2] > 5);
	}

	@Test
	void jupitersMoonsLineUpBesideIt() {
		double[] j = SkyCatalog.seen(SkyCatalog.TARGETS.get(SkyCatalog.index("jupiter")), SkyCatalog.Observer.EARTH, 40);
		for (String moon : new String[] {"io", "europa", "ganymede", "callisto"}) {
			double[] m = SkyCatalog.seen(SkyCatalog.TARGETS.get(SkyCatalog.index(moon)), SkyCatalog.Observer.EARTH, 40);
			double sep = SkyCatalog.separation(j[0], j[1], m[0], m[1]);
			assertTrue(sep < 0.3, moon + " " + sep);
		}
		// Jupiter's disc is a fraction of an arcminute: a point until the viewer is zoomed right in.
		assertTrue(j[2] > 0.003 && j[2] < 0.02, "jupiter size " + j[2]);
	}

	@Test
	void venusShowsPhases() {
		SkyCatalog.Target venus = SkyCatalog.TARGETS.get(SkyCatalog.index("venus"));
		double lo = 1;
		double hi = 0;
		for (int day = 0; day < 600; day += 10) {
			double lit = SkyCatalog.seen(venus, SkyCatalog.Observer.EARTH, day)[3];
			lo = Math.min(lo, lit);
			hi = Math.max(hi, lit);
		}
		assertTrue(lo < 0.2 && hi > 0.8, lo + " .. " + hi);
	}

	@Test
	void placesMapToObservers() {
		assertEquals(SkyCatalog.Observer.SATURN, SkyCatalog.observerOf("saturn_rings"));
		assertEquals(SkyCatalog.Observer.JUPITER, SkyCatalog.observerOf("europa"));
		assertEquals(SkyCatalog.Observer.PROXIMA, SkyCatalog.observerOf("umbra_orbit"));
		assertEquals(SkyCatalog.Observer.EARTH, SkyCatalog.observerOf("moon_orbit"));
	}
}
