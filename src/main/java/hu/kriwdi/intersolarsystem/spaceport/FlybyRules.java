package hu.kriwdi.intersolarsystem.spaceport;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * The physics of a gravity-assist flyby, shared by the client's screen (which flies it) and the server (which flies
 * it again from the pilot's inputs and decides the outcome). A flat, top-down picture in units of the body's radius:
 * the ship comes in from the left at speed 1 with an aim offset {@code b} above the body; gravity bends its path
 * clockwise; holding the burn pushes it along its velocity while the fuel lasts (a burn deep in the well is worth more:
 * the Oberth effect). The turn needed to leave towards the destination is given; a lower pass turns harder but
 * crosses the body's hazards: atmosphere or corona (heat), radiation belts (dose), Saturn's rings (debris).
 */
public final class FlybyRules {
	public enum Body {
		// mu, heat zone, radiation zone (from, to), radiation strength (mSv per time unit), ring zone, strength, colour
		SUN("sun", 3.6, 2.0, 1.0, 3.6, 90, 0, 0, 1.0, 0xFFFFC24A),
		JUPITER("jupiter", 3.6, 1.08, 1.3, 3.2, 140, 0, 0, 0.9, 0xFFD9A273),
		SATURN("saturn", 3.2, 1.10, 1.1, 2.0, 25, 1.25, 2.3, 0.75, 0xFFE8D39A),
		VENUS("venus", 2.4, 1.22, 0, 0, 0, 0, 0, 0.55, 0xFFE6C287);

		public final String id;
		public final double mu;
		public final double heat;
		public final double radFrom;
		public final double radTo;
		public final double radStrength;
		public final double ringFrom;
		public final double ringTo;
		public final double strength;
		public final int colour;

		Body(String id, double mu, double heat, double radFrom, double radTo, double radStrength, double ringFrom,
				double ringTo, double strength, int colour) {
			this.id = id;
			this.mu = mu;
			this.heat = heat;
			this.radFrom = radFrom;
			this.radTo = radTo;
			this.radStrength = radStrength;
			this.ringFrom = ringFrom;
			this.ringTo = ringTo;
			this.strength = strength;
			this.colour = colour;
		}

		public static Body of(String id) {
			for (Body b : values()) {
				if (b.id.equals(id)) {
					return b;
				}
			}
			return JUPITER;
		}
	}

	public static final double HALF = 8.5;
	public static final double DT = 0.01;
	public static final double ACCEL = 0.6;
	/** Steps of burning the tanks allow. */
	public static final int FUEL_STEPS = 150;
	public static final int MAX_STEPS = 6000;
	public static final double MIN_AIM = 0.4;
	public static final double MAX_AIM = 7.0;

	/** What a flown pass came to. {@code turn}: degrees the path was bent (clockwise positive). */
	public record Outcome(double periapsis, double turn, double burnGain, double burnMax, double heat, double rad,
			double ring, boolean crashed, int steps) {
		/** How well the burns were placed, 0..1 (energy gained against burning all fuel at the deepest point). */
		public double burnEfficiency() {
			return burnMax <= 0 ? 0 : Math.clamp(burnGain / burnMax, 0.0, 1.0);
		}
	}

	private FlybyRules() {
	}

	/** The turn the destination needs (degrees), from the flight's seed: 62 to 92. */
	public static double targetTurn(long seed) {
		return 62 + new SplittableRandom(seed ^ 0x5EEDF1B7L).nextDouble() * 30;
	}

	/** Ship state: x, y, vx, vy. */
	public static double[] start(double aim) {
		return new double[] {-HALF, Math.clamp(aim, MIN_AIM, MAX_AIM), 1.0, 0.0};
	}

	/** One step (semi-implicit Euler); returns the energy the burn added. */
	public static double step(double[] s, Body body, boolean burn) {
		double r2 = s[0] * s[0] + s[1] * s[1];
		double r = Math.sqrt(r2);
		double a = -body.mu / (r2 * r);
		s[2] += a * s[0] * DT;
		s[3] += a * s[1] * DT;
		double gained = 0;
		if (burn) {
			double v = Math.hypot(s[2], s[3]);
			if (v > 1e-6) {
				s[2] += s[2] / v * ACCEL * DT;
				s[3] += s[3] / v * ACCEL * DT;
				gained = v * ACCEL * DT;
			}
		}
		s[0] += s[2] * DT;
		s[1] += s[3] * DT;
		return gained;
	}

	public static boolean outside(double[] s) {
		return Math.abs(s[0]) > HALF + 1.5 || Math.abs(s[1]) > HALF + 1.5;
	}

	/**
	 * Flies a pass: {@code toggles} are the step numbers where the burn switches on, off, on... (the pilot's key),
	 * cut off when the fuel runs out.
	 */
	public static Outcome simulate(Body body, double aim, int[] toggles) {
		int[] sorted = toggles.clone();
		Arrays.sort(sorted);
		double[] s = start(aim);
		double periapsis = Double.MAX_VALUE;
		double gain = 0;
		double heat = 0;
		double rad = 0;
		double ring = 0;
		int fuel = FUEL_STEPS;
		int next = 0;
		boolean burning = false;
		boolean crashed = false;
		int steps = 0;
		for (; steps < MAX_STEPS; steps++) {
			while (next < sorted.length && sorted[next] <= steps) {
				burning = !burning;
				next++;
			}
			boolean burn = burning && fuel > 0;
			if (burn) {
				fuel--;
			}
			gain += step(s, body, burn);
			double r = Math.hypot(s[0], s[1]);
			periapsis = Math.min(periapsis, r);
			if (r < 1.0) {
				crashed = true;
				break;
			}
			if (r < body.heat) {
				heat += DT;
			}
			if (r >= body.radFrom && r < body.radTo) {
				rad += DT;
			}
			if (r >= body.ringFrom && r < body.ringTo) {
				ring += DT;
			}
			if (steps > 100 && outside(s)) {
				break;
			}
		}
		double turn = -Math.toDegrees(Math.atan2(s[3], s[2]));
		// The best a burn could do: all of it at the deepest safe point (1.2 radii).
		double vp = Math.sqrt(1.0 + 2 * body.mu / 1.2);
		double max = FUEL_STEPS * ACCEL * DT * vp;
		return new Outcome(periapsis, turn, gain, max, heat, rad, ring, crashed, steps);
	}

	/** The share of the rest of the leg a pass saves: aim, depth and the burn, times the body's pull. */
	public static double saving(Body body, Outcome o, double targetTurn) {
		if (o.crashed()) {
			return 0;
		}
		double aim = Math.max(0, 1 - Math.abs(o.turn() - targetTurn) / 35.0);
		double depth = Math.clamp((3.5 - o.periapsis()) / 2.5, 0.0, 1.0);
		return body.strength * aim * (0.10 + 0.18 * depth + 0.12 * o.burnEfficiency());
	}

	/** The aim offset that gives a turn (no burn), found by bisection: for tests and the screen's hint. */
	public static double aimFor(Body body, double turn) {
		double lo = MIN_AIM;
		double hi = MAX_AIM;
		for (int i = 0; i < 40; i++) {
			double mid = (lo + hi) / 2;
			Outcome o = simulate(body, mid, new int[0]);
			if (o.crashed() || o.turn() > turn) {
				lo = mid;
			} else {
				hi = mid;
			}
		}
		return (lo + hi) / 2;
	}
}
