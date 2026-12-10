package hu.kriwdi.intersolarsystem.science;

import java.util.Random;

/**
 * The telescope's observing run, shared by the server and the screen. Four steps: aim (the target's mark lies somewhere
 * off the field; slew the view onto it), focus (the stars swell into discs away from the best focus), expose (hold
 * the shutter; release with the histogram's peak in the band), blink (two plates of the same field, taken hours
 * apart, flicker one after the other; the one object that moved is the find). A blurred or badly exposed plate adds
 * flicker that is only noise, so the blink is harder after a sloppy setup.
 *
 * <p>Kinds: SURVEY (an asteroid or comet among the stars), SUNSPOTS (Helios: the Sun's disc, a spot that grew),
 * MOON (from Neptune: the moon nobody names), ALPHA (from Proxima: a planet of Alpha Centauri).
 */
public final class ScopeRules {
	public enum Kind { SURVEY, SUNSPOTS, MOON, ALPHA }

	/** Objects on a plate; the field is 1 x 1, the sky to slew round is FIELD x FIELD fields. */
	public static final int OBJECTS = 14;
	public static final double SKY = 3.0;
	/** Aimed when the target is this close to the field's centre (field units). */
	public static final double AIM_RADIUS = 0.06;
	/** The exposure band (fraction of full well) and the focus tolerance that make a clean plate. */
	public static final double EXPOSE_LOW = 0.58;
	public static final double EXPOSE_HIGH = 0.82;
	public static final double FOCUS_GOOD = 0.06;

	private ScopeRules() {
	}

	/** Where the target lies on the sky (x, y), away from the start (the centre, 0, 0). */
	public static double[] target(long seed) {
		Random r = new Random(seed ^ 0xA1L);
		double a = r.nextDouble() * Math.PI * 2;
		double d = 0.6 + r.nextDouble() * (SKY / 2 - 0.8);
		return new double[] {Math.cos(a) * d, Math.sin(a) * d};
	}

	public static double bestFocus(long seed) {
		return 0.2 + new Random(seed ^ 0xF0CL).nextDouble() * 0.6;
	}

	/** The objects on the plate: x, y (0..1), brightness (0..1); and on the second plate the mover is moved. */
	public static double[][] objects(long seed) {
		Random r = new Random(seed ^ 0x0B1L);
		double[][] o = new double[OBJECTS][];
		for (int i = 0; i < OBJECTS; i++) {
			o[i] = new double[] {0.08 + r.nextDouble() * 0.84, 0.08 + r.nextDouble() * 0.84, 0.35 + r.nextDouble() * 0.65};
		}
		return o;
	}

	public static int mover(long seed) {
		return new Random(seed ^ 0x307EL).nextInt(OBJECTS);
	}

	/** How far (and which way) the mover moved between the plates. */
	public static double[] motion(long seed) {
		Random r = new Random(seed ^ 0x307FL);
		double a = r.nextDouble() * Math.PI * 2;
		double d = 0.025 + r.nextDouble() * 0.02;
		return new double[] {Math.cos(a) * d, Math.sin(a) * d};
	}

	/** False flickers on the blink from a poor setup (0: clean). */
	public static int falseFlickers(double focusError, double exposure) {
		int n = 0;
		if (focusError > FOCUS_GOOD) {
			n += 1 + (int) (focusError / 0.08);
		}
		if (exposure < EXPOSE_LOW || exposure > EXPOSE_HIGH) {
			n += 2;
		}
		return Math.min(6, n);
	}

	/** Whether the pick is the find. */
	public static boolean found(long seed, int picked) {
		return picked == mover(seed);
	}
}
