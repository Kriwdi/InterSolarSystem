package hu.kriwdi.intersolarsystem.science;

import java.util.Random;

/**
 * The growth cell, played on the screen and judged by its score. The melt cools for {@link #TICKS} ticks; the
 * temperature drifts on its own (gusts of the seeded noise, stronger as the crystal grows) and the heater (up) and the
 * cooling loop (down) push it. The band where the lattice grows clean narrows from {@link #BAND_START} to {@link
 * #BAND_END} degrees and its centre walks down with the melt. Quality: the share of ticks spent in the band, in percent.
 */
public final class CrystalRules {
	public static final int TICKS = 600;
	public static final double BAND_START = 14.0;
	public static final double BAND_END = 4.5;
	public static final double START_TEMP = 960.0;
	public static final double END_TEMP = 880.0;
	public static final double PUSH = 0.9;
	public static final int GOOD = 70;
	public static final int CRACKED = 40;

	private CrystalRules() {
	}

	public static double centre(int tick) {
		return START_TEMP + (END_TEMP - START_TEMP) * tick / (double) TICKS;
	}

	public static double halfBand(int tick, int labShare) {
		double w = BAND_START + (BAND_END - BAND_START) * tick / (double) TICKS;
		return w / 2 * (1.0 + 0.12 * labShare);
	}

	/** Drift for each tick: a slow wander plus gusts, stronger later; less with more power to the lab. */
	public static double[] drift(long seed, int labShare) {
		Random r = new Random(seed ^ 0xC2757L);
		double[] d = new double[TICKS];
		double wander = 0;
		double calm = 1.0 - 0.12 * labShare;
		for (int t = 0; t < TICKS; t++) {
			wander = wander * 0.96 + (r.nextDouble() - 0.5) * 0.35;
			double gust = r.nextInt(70) == 0 ? (r.nextBoolean() ? 1 : -1) * (2.0 + 3.0 * t / TICKS) : 0;
			// The melt cools by itself, but slower than the band moves: the cooling loop has to help.
			d[t] = (wander + gust) * calm + 0.6 * (centre(t) - centre(Math.max(0, t - 1)));
		}
		return d;
	}
}
