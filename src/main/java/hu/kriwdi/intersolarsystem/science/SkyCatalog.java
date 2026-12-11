package hu.kriwdi.intersolarsystem.science;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The sky the telescope's viewer shows (shared by the server, which checks and rewards photos, and the client, which
 * draws it). Positions are right ascension and declination in degrees, as on a star chart; the Sun, the planets and
 * their moons move along the ecliptic with the days and depend on where the telescope is ({@link Observer}). Sizes
 * are true angular sizes, so a planet is a point until the viewer zooms right in and the moons of Jupiter line up
 * beside it; the deep sky (galaxies, nebulae, clusters) is the real catalogue's, Andromeda six Moons wide.
 */
public final class SkyCatalog {
	private SkyCatalog() {
	}

	private static final double OBLIQUITY = Math.toRadians(23.44);
	/** Kilometres in an astronomical unit. */
	private static final double AU_KM = 1.496e8;

	public enum Kind { STAR, PLANET, MOON, GALAXY, NEBULA, CLUSTER, BLACK_HOLE }

	/** Where the telescope is: its distance from the Sun (AU) and, past Neptune, a fixed direction. */
	public enum Observer {
		EARTH("earth", 1.0), VENUS("venus", 0.72), MERCURY("mercury", 0.39), MARS("mars", 1.52), BELT("ceres", 2.77),
		JUPITER("jupiter", 5.2), SATURN("saturn", 9.54), URANUS("uranus", 19.2), NEPTUNE("neptune", 30.1),
		KUIPER("pluto", 39.5), OORT("oort", 2000.0), SUN("sun", 0.05), PROXIMA("proxima", 0.0), ALPHA("alpha", 0.0);

		public final String body;
		public final double au;

		Observer(String body, double au) {
			this.body = body;
			this.au = au;
		}

		/** Round another star: the Sun's planets are lost to sight, and the Sun is a star among the others. */
		public boolean interstellar() {
			return this == PROXIMA || this == ALPHA;
		}
	}

	/**
	 * One thing to look at. {@code ra}/{@code dec}: fixed position (ignored for bodies of the Solar System);
	 * {@code size}: apparent diameter in degrees (for fixed things); {@code zoom}: the widest field (degrees) at which
	 * it can be photographed; {@code colour}: ARGB; {@code planet}: for planets and moons, the body's id;
	 * {@code radiusKm}: its radius.
	 */
	public record Target(String id, Kind kind, double ra, double dec, double size, double zoom, int colour, String planet,
			double radiusKm, double elongation) {
	}

	/** A planet's orbit: distance (AU), period (days) and where it was on day 0 (degrees). */
	private record Orbit(String id, double au, double period, double phase, double radiusKm, int colour) {
	}

	private static final List<Orbit> PLANETS = List.of(
			new Orbit("mercury", 0.387, 88.0, 252, 2440, 0xFFB8B0A6),
			new Orbit("venus", 0.723, 224.7, 182, 6052, 0xFFF4E8C0),
			new Orbit("earth", 1.0, 365.25, 100, 6371, 0xFF5A8CE0),
			new Orbit("mars", 1.524, 687.0, 355, 3390, 0xFFE0703C),
			new Orbit("jupiter", 5.203, 4333, 34, 69911, 0xFFE2C49A),
			new Orbit("saturn", 9.537, 10759, 50, 58232, 0xFFE8D49C),
			new Orbit("uranus", 19.19, 30687, 314, 25362, 0xFF9FDFE4),
			new Orbit("neptune", 30.07, 60190, 304, 24622, 0xFF4F7EE8),
			new Orbit("pluto", 39.48, 90560, 238, 1188, 0xFFD8C0A0));

	/** Moons: the planet, the distance from it (km), the period (days), radius (km) and colour. */
	private record MoonOrbit(String id, String planet, double km, double period, double radiusKm, int colour) {
	}

	private static final List<MoonOrbit> MOONS = List.of(
			new MoonOrbit("moon", "earth", 384400, 27.3, 1737, 0xFFCFCFC8),
			new MoonOrbit("io", "jupiter", 421700, 1.77, 1822, 0xFFF0D860),
			new MoonOrbit("europa", "jupiter", 671000, 3.55, 1561, 0xFFE8E0D0),
			new MoonOrbit("ganymede", "jupiter", 1070000, 7.15, 2634, 0xFFB8AC9C),
			new MoonOrbit("callisto", "jupiter", 1883000, 16.7, 2410, 0xFF7A6E62),
			new MoonOrbit("titan", "saturn", 1221870, 15.9, 2575, 0xFFE0A050),
			new MoonOrbit("enceladus", "saturn", 238000, 1.37, 252, 0xFFF8FCFF),
			new MoonOrbit("miranda", "uranus", 129900, 1.41, 236, 0xFFC0C4C8),
			new MoonOrbit("titania", "uranus", 436300, 8.71, 789, 0xFFC8C0B8),
			new MoonOrbit("triton", "neptune", 354800, 5.88, 1353, 0xFFE8D8D8),
			new MoonOrbit("charon", "pluto", 19600, 6.39, 606, 0xFFA8A4A0));

	/** The fixed sky: stars worth a name, the galaxies, nebulae and clusters, and two black holes. */
	private static final List<Target> FIXED = List.of(
			star("sirius", 101.29, -16.72, 0xFFDCE8FF),
			star("betelgeuse", 88.79, 7.41, 0xFFFF9A5A),
			star("rigel", 78.63, -8.20, 0xFFC8DCFF),
			star("vega", 279.23, 38.78, 0xFFE8F0FF),
			star("polaris", 37.95, 89.26, 0xFFFFF6E0),
			star("antares", 247.35, -26.43, 0xFFFF7A4A),
			star("deneb", 310.36, 45.28, 0xFFF0F4FF),
			star("alpha_centauri", 219.90, -60.83, 0xFFFFF0C8),
			star("proxima_centauri", 217.43, -62.68, 0xFFFF5A3A),
			new Target("andromeda", Kind.GALAXY, 10.68, 41.27, 3.2, 24.0, 0xFFE8DCC8, "", 0, 0.32),
			new Target("triangulum", Kind.GALAXY, 23.46, 30.66, 1.1, 8.0, 0xFFC8D0E8, "", 0, 0.6),
			new Target("large_magellanic_cloud", Kind.GALAXY, 80.89, -69.76, 10.0, 45.0, 0xFFD8D8E8, "", 0, 0.55),
			new Target("small_magellanic_cloud", Kind.GALAXY, 13.19, -72.83, 5.0, 30.0, 0xFFD0D4E4, "", 0, 0.5),
			new Target("whirlpool", Kind.GALAXY, 202.47, 47.20, 0.19, 2.0, 0xFFC8D4F0, "", 0, 0.8),
			new Target("sombrero", Kind.GALAXY, 189.99, -11.62, 0.15, 1.6, 0xFFF0E0C8, "", 0, 0.38),
			new Target("orion_nebula", Kind.NEBULA, 83.82, -5.39, 1.1, 10.0, 0xFFFF7AA8, "", 0, 0.8),
			new Target("carina_nebula", Kind.NEBULA, 161.27, -59.87, 2.0, 16.0, 0xFFFF6A7A, "", 0, 0.7),
			new Target("crab_nebula", Kind.NEBULA, 83.63, 22.01, 0.12, 1.4, 0xFFFFB07A, "", 0, 0.7),
			new Target("ring_nebula", Kind.NEBULA, 283.40, 33.03, 0.05, 0.8, 0xFF7AE0C8, "", 0, 0.85),
			new Target("pleiades", Kind.CLUSTER, 56.75, 24.12, 1.8, 14.0, 0xFFB8D0FF, "", 0, 1.0),
			new Target("omega_centauri", Kind.CLUSTER, 201.70, -47.48, 0.6, 6.0, 0xFFFFF0D0, "", 0, 1.0),
			new Target("galactic_centre", Kind.BLACK_HOLE, 266.42, -29.01, 0.4, 4.0, 0xFFFFD8A0, "", 0, 1.0),
			// Umbra: a hair beside Alpha Centauri from home, a tiny ring of bent starlight at the highest zoom;
			// from Proxima, half a sky of lensing.
			new Target("umbra", Kind.BLACK_HOLE, 220.6, -61.6, 0.004, 0.6, 0xFFFFE8C0, "", 0, 1.0));

	private static Target star(String id, double ra, double dec, int colour) {
		return new Target(id, Kind.STAR, ra, dec, 0.0, 30.0, colour, "", 0, 1.0);
	}

	/** Every target, in a fixed order (an index into this list is what a photo sends). */
	public static final List<Target> TARGETS;

	static {
		List<Target> all = new ArrayList<>(FIXED);
		all.add(new Target("sun", Kind.STAR, 0, 0, 0.53, 90.0, 0xFFFFF4D0, "sun", 696000, 1.0));
		for (Orbit o : PLANETS) {
			all.add(new Target(o.id(), Kind.PLANET, 0, 0, 0, 0, o.colour(), o.id(), o.radiusKm(), 1.0));
		}
		for (MoonOrbit m : MOONS) {
			all.add(new Target(m.id(), Kind.MOON, 0, 0, 0, 0, m.colour(), m.planet(), m.radiusKm(), 1.0));
		}
		// The deep field's stars: where they stand comes from the seed (DeepSystems), so only the slot is fixed here.
		for (String id : hu.kriwdi.intersolarsystem.space.DeepSystems.IDS) {
			all.add(new Target(id, Kind.STAR, 0, 0, 0.0, 4.0, 0xFFFFE0C0, "", 0, 1.0));
		}
		TARGETS = List.copyOf(all);
	}

	public static int index(String id) {
		for (int i = 0; i < TARGETS.size(); i++) {
			if (TARGETS.get(i).id().equals(id)) {
				return i;
			}
		}
		return -1;
	}

	/** Which observer a place (a world's body or a mothership station) is. */
	public static Observer observerOf(String place) {
		String p = place == null ? "" : place;
		if (p.startsWith("proxima") || p.startsWith("umbra")) {
			return Observer.PROXIMA;
		}
		if (p.startsWith("rime") || p.startsWith("hollow") || p.startsWith("alpha")) {
			return Observer.ALPHA;
		}
		if (p.startsWith("venus")) {
			return Observer.VENUS;
		}
		if (p.startsWith("mercury")) {
			return Observer.MERCURY;
		}
		if (p.startsWith("sun")) {
			return Observer.SUN;
		}
		if (p.startsWith("mars")) {
			return Observer.MARS;
		}
		if (p.startsWith("asteroid") || p.startsWith("ceres")) {
			return Observer.BELT;
		}
		if (p.startsWith("jupiter") || p.equals("io") || p.equals("europa") || p.equals("ganymede") || p.equals("callisto")) {
			return Observer.JUPITER;
		}
		if (p.startsWith("saturn") || p.equals("titan") || p.equals("enceladus")) {
			return Observer.SATURN;
		}
		if (p.startsWith("uranus") || p.equals("miranda") || p.equals("titania")) {
			return Observer.URANUS;
		}
		if (p.startsWith("neptune") || p.equals("triton") || p.equals("nameless")) {
			return Observer.NEPTUNE;
		}
		if (p.startsWith("pluto") || p.equals("charon") || p.startsWith("kuiper")) {
			return Observer.KUIPER;
		}
		if (p.startsWith("oort")) {
			return Observer.OORT;
		}
		return Observer.EARTH;
	}

	// ---------------------------------------------------------------- where things are

	/** A body's heliocentric position (AU, ecliptic x/y) on a day. */
	static double[] helio(String id, double day) {
		for (Orbit o : PLANETS) {
			if (o.id().equals(id)) {
				double a = Math.toRadians(o.phase()) + 2 * Math.PI * day / o.period();
				return new double[] {o.au() * Math.cos(a), o.au() * Math.sin(a)};
			}
		}
		return new double[] {0, 0};
	}

	/** Where the observer is (AU): on its planet's orbit, or for the far places at a fixed point. */
	static double[] observerPos(Observer o, double day) {
		return switch (o) {
			case EARTH, VENUS, MERCURY, MARS, JUPITER, SATURN, URANUS, NEPTUNE -> {
				double[] p = helio(o.body, day);
				// The mothership keeps a little way off the planet: enough to see it as a disc, not to sit inside it.
				yield p;
			}
			case BELT -> {
				double a = Math.toRadians(80) + 2 * Math.PI * day / 1680.0;
				yield new double[] {2.77 * Math.cos(a), 2.77 * Math.sin(a)};
			}
			case KUIPER -> helio("pluto", day);
			case OORT -> new double[] {1400, -1400};
			case SUN -> new double[] {0.05, 0};
			default -> new double[] {0, 0};
		};
	}

	/** Ecliptic longitude/latitude (radians) to right ascension/declination (degrees). */
	static double[] equatorial(double lon, double lat) {
		double x = Math.cos(lat) * Math.cos(lon);
		double y = Math.cos(lat) * Math.sin(lon);
		double z = Math.sin(lat);
		double ye = y * Math.cos(OBLIQUITY) - z * Math.sin(OBLIQUITY);
		double ze = y * Math.sin(OBLIQUITY) + z * Math.cos(OBLIQUITY);
		double ra = Math.toDegrees(Math.atan2(ye, x));
		return new double[] {ra < 0 ? ra + 360 : ra, Math.toDegrees(Math.asin(Math.clamp(ze, -1, 1)))};
	}

	/**
	 * Where a target is seen from the observer on a day: {ra, dec, apparent diameter (degrees), lit fraction 0..1,
	 * position angle of the lit side (radians, 0 = towards +ra), brightness 0..1}. {@code null} when it cannot be seen
	 * from there (the Sun's planets from another star, the planet the observer is at).
	 */
	public static double[] seen(Target t, Observer o, double day) {
		if (hu.kriwdi.intersolarsystem.space.DeepSystems.is(t.id())) {
			// Faint stars lost in the glare of nearer ones from home; round another star, a telescope picks them out.
			if (!o.interstellar()) {
				return null;
			}
			var s = hu.kriwdi.intersolarsystem.space.DeepSystems.of(t.id());
			return new double[] {s.ra(), s.dec(), 0.0, 1, 0, 0.3};
		}
		if (t.kind() != Kind.PLANET && t.kind() != Kind.MOON && !t.id().equals("sun")) {
			if (t.id().equals("umbra") && o.interstellar()) {
				// From Proxima the black hole is near: a dark disc ringed by bent light, far off Alpha Centauri.
				return new double[] {150.0, -42.0, 14.0, 1, 0, 1};
			}
			if (t.id().equals("alpha_centauri") && o.interstellar()) {
				return new double[] {o == Observer.ALPHA ? 300.0 : 120.0, -30.0, 0.0, 1, 0, 1};
			}
			if (t.id().equals("proxima_centauri") && o.interstellar()) {
				return o == Observer.PROXIMA ? null : new double[] {330.0, 12.0, 0.0, 1, 0, 0.5};
			}
			return new double[] {t.ra(), t.dec(), t.size(), 1, 0, 1};
		}
		if (t.id().equals("sun")) {
			if (o.interstellar()) {
				// Home, a yellow star in Cassiopeia.
				return new double[] {39.9, 60.8, 0.0, 1, 0, 0.8};
			}
			double[] op = observerPos(o, day);
			double r = Math.max(0.02, Math.hypot(op[0], op[1]));
			double[] eq = equatorial(Math.atan2(-op[1], -op[0]), 0);
			return new double[] {eq[0], eq[1], Math.toDegrees(2 * Math.atan(696000 / (r * AU_KM))), 1, 0, 1};
		}
		if (o.interstellar()) {
			return null;
		}
		String planet = t.kind() == Kind.PLANET ? t.id() : t.planet();
		if (planet.equals(o.body) && t.kind() == Kind.PLANET) {
			return null;
		}
		double[] op = observerPos(o, day);
		double[] pp = helio(planet, day);
		double dx = pp[0] - op[0];
		double dy = pp[1] - op[1];
		double distAu = Math.hypot(dx, dy);
		if (planet.equals(o.body)) {
			// The observer's own planet's moons, seen from the mothership's orbit: close, wide apart.
			distAu = 0.004;
			dx = -op[0];
			dy = -op[1];
		}
		double lon = Math.atan2(dy, dx);
		double lat = Math.toRadians(planet.equals("pluto") ? 3.0 * Math.sin(day / 900.0) : 0.6 * Math.sin(lon * 3));
		double km = distAu * AU_KM;
		// Phase: the angle Sun-body-observer.
		double sunDir = Math.atan2(-pp[1], -pp[0]);
		double toObs = Math.atan2(-dy, -dx);
		double phaseAngle = Math.abs(Math.atan2(Math.sin(sunDir - toObs), Math.cos(sunDir - toObs)));
		double lit = (1 + Math.cos(phaseAngle)) / 2;
		double[] eq = equatorial(lon, lat);
		if (t.kind() == Kind.MOON) {
			MoonOrbit m = MOONS.stream().filter(mo -> mo.id().equals(t.id())).findFirst().orElseThrow();
			double a = 2 * Math.PI * day / m.period() + t.id().hashCode() % 7;
			// Seen nearly edge-on: the moons line up along the planet's equator.
			double off = Math.toDegrees(m.km() / km);
			eq = new double[] {eq[0] + off * Math.cos(a) / Math.max(0.2, Math.cos(Math.toRadians(eq[1]))),
					eq[1] + off * Math.sin(a) * 0.12, 0};
		}
		// The lit side faces the Sun: the position angle on the sky towards the Sun (approximately along the ecliptic).
		double side = Math.sin(sunDir - lon) >= 0 ? 0 : Math.PI;
		double size = Math.toDegrees(2 * Math.atan(t.radiusKm() / km));
		double bright = Math.clamp(0.25 + 0.75 * lit, 0, 1);
		return new double[] {eq[0], eq[1], size, lit, side, bright};
	}

	/** The widest field a target can be photographed at: deep sky by its catalogue entry, bodies by their size. */
	public static double zoomFor(Target t, double[] seen) {
		if (t.kind() == Kind.PLANET || t.kind() == Kind.MOON) {
			// A planet must show as a disc a few pixels wide; a moon must stand apart from its planet.
			return Math.clamp(seen[2] * 40, 0.15, 30);
		}
		if (t.id().equals("sun")) {
			return 90;
		}
		if (t.id().equals("umbra") && seen[2] > 1) {
			return 90;
		}
		return t.zoom();
	}

	/** Angular distance (degrees) between two points on the sky. */
	public static double separation(double ra1, double dec1, double ra2, double dec2) {
		double a = Math.toRadians(ra1);
		double b = Math.toRadians(dec1);
		double c = Math.toRadians(ra2);
		double d = Math.toRadians(dec2);
		double cos = Math.sin(b) * Math.sin(d) + Math.cos(b) * Math.cos(d) * Math.cos(a - c);
		return Math.toDegrees(Math.acos(Math.clamp(cos, -1, 1)));
	}

	// ---------------------------------------------------------------- the background

	/** Constellation figures: pairs of points (ra, dec) joined by lines. */
	public static final double[][][] FIGURES = {
			// Orion
			{{88.79, 7.41}, {81.28, 6.35}}, {{88.79, 7.41}, {85.19, -1.94}}, {{81.28, 6.35}, {83.00, -0.30}},
			{{85.19, -1.94}, {84.05, -1.20}}, {{84.05, -1.20}, {83.00, -0.30}}, {{85.19, -1.94}, {86.94, -9.67}},
			{{83.00, -0.30}, {78.63, -8.20}},
			// The Plough
			{{165.93, 61.75}, {165.46, 56.38}}, {{165.46, 56.38}, {178.46, 53.69}}, {{178.46, 53.69}, {183.86, 57.03}},
			{{183.86, 57.03}, {165.93, 61.75}}, {{183.86, 57.03}, {193.51, 55.96}}, {{193.51, 55.96}, {200.98, 54.93}},
			{{200.98, 54.93}, {206.89, 49.31}},
			// Cassiopeia
			{{2.29, 59.15}, {10.13, 56.54}}, {{10.13, 56.54}, {14.18, 60.72}}, {{14.18, 60.72}, {21.45, 60.24}},
			{{21.45, 60.24}, {28.60, 63.67}},
			// The Southern Cross and its pointers
			{{186.65, -63.10}, {187.79, -57.11}}, {{191.93, -59.69}, {183.79, -58.75}},
			{{219.90, -60.83}, {210.96, -60.37}},
			// Cygnus
			{{310.36, 45.28}, {305.56, 40.26}}, {{305.56, 40.26}, {292.68, 27.96}}, {{311.55, 33.97}, {305.56, 40.26}},
			{{305.56, 40.26}, {296.24, 45.13}},
			// Scorpius
			{{241.36, -19.81}, {240.08, -22.62}}, {{240.08, -22.62}, {239.71, -26.11}}, {{240.08, -22.62}, {247.35, -26.43}},
			{{247.35, -26.43}, {248.97, -28.22}}, {{248.97, -28.22}, {252.54, -34.29}}, {{252.54, -34.29}, {253.08, -38.05}},
			{{253.08, -38.05}, {253.65, -42.36}}, {{253.65, -42.36}, {258.04, -43.24}}, {{258.04, -43.24}, {264.33, -43.00}},
			{{264.33, -43.00}, {266.90, -40.13}}, {{266.90, -40.13}, {265.62, -39.03}}, {{265.62, -39.03}, {263.40, -37.10}},
	};

	/** Names of the constellations at the first point of their figure, for labels: {ra, dec}. */
	public static final String[] FIGURE_NAMES = {"orion", "plough", "cassiopeia", "crux", "cygnus", "scorpius"};
	public static final double[][] FIGURE_LABELS = {{84, 12}, {185, 64}, {14, 66}, {188, -66}, {304, 50}, {256, -46}};

	/**
	 * The background stars: {ra, dec, magnitude 0..1 where 1 is brightest, colour}. Fixed for every world, so the
	 * constellations are always where they belong.
	 */
	public static double[][] backgroundStars(int count) {
		Random r = new Random(0x51C5L);
		double[][] out = new double[count][];
		for (int i = 0; i < count; i++) {
			double ra = r.nextDouble() * 360;
			double dec = Math.toDegrees(Math.asin(r.nextDouble() * 2 - 1));
			double mag = Math.pow(r.nextDouble(), 3.2);
			int tint = r.nextInt(10);
			double colour = tint < 2 ? 0xFFFFC8A0 : tint < 4 ? 0xFFC8D8FF : 0xFFF4F4FF;
			out[i] = new double[] {ra, dec, mag, colour};
		}
		return out;
	}

	/**
	 * The Milky Way's glow: points scattered about the galactic plane, thickest towards the centre in Sagittarius.
	 * {ra, dec, brightness 0..1}.
	 */
	public static double[][] milkyWay(int count) {
		Random r = new Random(0x6A1AL);
		double[][] out = new double[count][];
		// The galactic pole and the centre's direction, as unit vectors in equatorial coordinates.
		double[] pole = unit(192.86, 27.13);
		double[] centre = unit(266.40, -28.94);
		double[] third = cross(pole, centre);
		for (int i = 0; i < count; i++) {
			double l = r.nextDouble() * 2 * Math.PI;
			double spread = Math.abs(Math.cos(l / 2));
			double b = r.nextGaussian() * Math.toRadians(3 + 7 * spread);
			double cx = Math.cos(b) * Math.cos(l);
			double cy = Math.cos(b) * Math.sin(l);
			double cz = Math.sin(b);
			double x = centre[0] * cx + third[0] * cy + pole[0] * cz;
			double y = centre[1] * cx + third[1] * cy + pole[1] * cz;
			double z = centre[2] * cx + third[2] * cy + pole[2] * cz;
			double ra = Math.toDegrees(Math.atan2(y, x));
			double dec = Math.toDegrees(Math.asin(Math.clamp(z, -1, 1)));
			out[i] = new double[] {ra < 0 ? ra + 360 : ra, dec, 0.25 + 0.75 * Math.pow(spread, 3) * r.nextDouble()};
		}
		return out;
	}

	static double[] unit(double ra, double dec) {
		double a = Math.toRadians(ra);
		double d = Math.toRadians(dec);
		return new double[] {Math.cos(d) * Math.cos(a), Math.cos(d) * Math.sin(a), Math.sin(d)};
	}

	private static double[] cross(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}
}
