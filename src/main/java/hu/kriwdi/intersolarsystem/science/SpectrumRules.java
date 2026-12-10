package hu.kriwdi.intersolarsystem.science;

import java.util.Map;
import java.util.Random;

/**
 * The lab bench's spectrum matching, shared by the server (what a sample is made of, whether an answer is right) and
 * the screen (what the spectrograph shows). A sample burned in the bench's arc gives a line spectrum: each element its
 * own bright lines (real visible wavelengths, 380-720 nm), the whole pattern shifted by the instrument's drift. The
 * player switches reference elements on until their lines lie on the sample's, and slides the shift until they match.
 * Alien samples carry a line set no Earth table has: the Vael's element, "Ψ".
 */
public final class SpectrumRules {
	public static final double MIN_NM = 380.0;
	public static final double MAX_NM = 720.0;
	/** How far the drift can be, either way (nm), and the step of the slider (tenths of nm). */
	public static final int MAX_SHIFT_TENTHS = 100;
	public static final int SHIFT_STEP_TENTHS = 5;
	/** An answer within this of the true shift counts as exact (tenths of nm). */
	public static final int SHIFT_TOLERANCE_TENTHS = 10;
	/** Seconds to answer at the bench (more with the lab's power share). */
	public static final int BASE_SECONDS = 90;

	public record Element(String symbol, int colour, double[] lines) {
	}

	public static final Element[] ELEMENTS = {
			new Element("H", 0xFFFF6A6A, new double[] {656.3, 486.1, 434.0, 410.2}),
			new Element("He", 0xFFFFE36A, new double[] {587.6, 447.1, 667.8, 501.6}),
			new Element("C", 0xFF9AD0FF, new double[] {426.7, 658.0, 538.0}),
			new Element("N", 0xFF8AFFC0, new double[] {500.5, 568.0, 648.2, 410.9}),
			new Element("O", 0xFF6AE0FF, new double[] {615.8, 645.4, 700.2, 533.1}),
			new Element("Na", 0xFFFFB04A, new double[] {589.0, 589.6, 568.8}),
			new Element("Mg", 0xFFB0FF6A, new double[] {518.4, 517.3, 383.8, 470.3}),
			new Element("Si", 0xFFD0B0FF, new double[] {634.7, 637.1, 390.6, 505.6}),
			new Element("S", 0xFFF0F06A, new double[] {545.4, 564.0, 550.9, 453.2}),
			new Element("Fe", 0xFFFF8A4A, new double[] {438.4, 527.0, 495.8, 404.6, 440.5}),
			new Element("Ni", 0xFFC0C0C0, new double[] {508.0, 547.7, 471.4}),
			new Element("Ψ", 0xFFE07AFF, new double[] {412.0, 602.0, 690.0, 474.5}),
	};
	public static final int VAEL = ELEMENTS.length - 1;

	/** Known compositions by item path (bit i = ELEMENTS[i]); other samples get one from their name. */
	private static final Map<String, int[]> KNOWN = Map.ofEntries(
			Map.entry("biosample", new int[] {0, 2, 3, 4}),
			Map.entry("reef_polyp", new int[] {0, 2, 4, 5}),
			Map.entry("singing_crystal_shard", new int[] {7, 4, 11}),
			Map.entry("solar_plasma_crystal", new int[] {0, 1, 9}),
			Map.entry("tholin_resin", new int[] {0, 2, 3}),
			Map.entry("flare_crystal", new int[] {7, 4, 9}),
			Map.entry("cryo_pearl_ice", new int[] {0, 4, 3}),
			Map.entry("nickel_iron_ore", new int[] {9, 10}),
			Map.entry("sulfur_crust", new int[] {8, 4}),
			Map.entry("europa_salt", new int[] {5, 6, 8, 4}),
			Map.entry("graviton_chip", new int[] {7, 11}),
			Map.entry("amorphous_ice", new int[] {0, 4}),
			Map.entry("primordial_ice", new int[] {0, 4, 2, 3}),
			Map.entry("living_soil", new int[] {2, 3, 4, 7}));

	private SpectrumRules() {
	}

	public static int composition(String itemPath) {
		int[] known = KNOWN.get(itemPath);
		int mask = 0;
		if (known != null) {
			for (int i : known) {
				mask |= 1 << i;
			}
			return mask;
		}
		Random r = new Random(itemPath.hashCode() * 31L + 7);
		int n = 2 + r.nextInt(2);
		while (Integer.bitCount(mask) < n) {
			mask |= 1 << r.nextInt(VAEL);
		}
		return mask;
	}

	/** The instrument's drift for this run, in tenths of nm (a multiple of the slider's step). */
	public static int shift(long seed) {
		Random r = new Random(seed ^ 0x5EC7L);
		int steps = MAX_SHIFT_TENTHS / SHIFT_STEP_TENTHS;
		return (r.nextInt(2 * steps + 1) - steps) * SHIFT_STEP_TENTHS;
	}

	/** Stray lines the spectrograph shows that belong to nothing (fewer with more power to the lab). */
	public static double[] noise(long seed, int count) {
		Random r = new Random(seed ^ 0x401EL);
		double[] out = new double[count];
		for (int i = 0; i < count; i++) {
			out[i] = MIN_NM + 10 + r.nextDouble() * (MAX_NM - MIN_NM - 20);
		}
		return out;
	}

	public static int noiseLines(int labShare) {
		return Math.max(1, 7 - 2 * labShare);
	}

	/** 2: exact; 1: the right elements, the drift off; 0: wrong. */
	public static int grade(int mask, int shiftTenths, int trueMask, int trueShiftTenths) {
		if (mask != trueMask) {
			return 0;
		}
		return Math.abs(shiftTenths - trueShiftTenths) <= SHIFT_TOLERANCE_TENTHS ? 2 : 1;
	}
}
