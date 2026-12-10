package hu.kriwdi.intersolarsystem.client.game;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.science.SpectrumRules;

/**
 * The lab bench's spectrograph. Top: the sample's spectrum as the arc burns it (its elements' lines, shifted by the
 * drift, and a few stray lines that belong to nothing). Below: the reference lines of the elements switched on, shifted
 * by the slider. Match them: switch elements with the number keys or a click, slide with left and right (shift: fine),
 * Enter to write the analysis. The clock runs; the arc does not last.
 */
public class SpectrumScreen extends GameScreen {
	private static final int W = 380;
	private static final int H = 236;

	private final int share;
	private final int seconds;
	private final double[] stray;
	private int mask;
	private int shift;
	private int left;
	private boolean done;

	public SpectrumScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.spectrum.title"),
				Component.translatable("screen.intersolarsystem.spectrum.hint"));
		share = game.arg(1, 1);
		seconds = game.arg(2, SpectrumRules.BASE_SECONDS);
		stray = SpectrumRules.noise(game.seed(), SpectrumRules.noiseLines(share));
		left = seconds * 20;
	}

	@Override
	protected int panelWidth() {
		return W;
	}

	@Override
	protected int panelHeight() {
		return H;
	}

	@Override
	protected void step() {
		if (done) {
			return;
		}
		int step = down(InputConstants.KEY_LSHIFT) ? 1 : SpectrumRules.SHIFT_STEP_TENTHS;
		if (ticks % 2 == 0) {
			if (down(InputConstants.KEY_LEFT) || down(InputConstants.KEY_A)) {
				shift = Math.max(-SpectrumRules.MAX_SHIFT_TENTHS, shift - step);
			} else if (down(InputConstants.KEY_RIGHT) || down(InputConstants.KEY_D)) {
				shift = Math.min(SpectrumRules.MAX_SHIFT_TENTHS, shift + step);
			}
		}
		if (--left <= 0) {
			finish();
		}
	}

	private void finish() {
		if (!done) {
			done = true;
			send(List.of(mask, shift));
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		if (!done) {
			int[] keys = {InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3, InputConstants.KEY_4,
					InputConstants.KEY_5, InputConstants.KEY_6, InputConstants.KEY_7, InputConstants.KEY_8,
					InputConstants.KEY_9, InputConstants.KEY_0, InputConstants.KEY_MINUS, InputConstants.KEY_EQUALS};
			for (int i = 0; i < keys.length && i < SpectrumRules.ELEMENTS.length; i++) {
				if (key == keys[i]) {
					mask ^= 1 << i;
					return true;
				}
			}
			if (event.isConfirmation()) {
				finish();
				return true;
			}
		} else if (event.isConfirmation()) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (!done) {
			int x = left() + 8;
			int y = top() + 38 + 120;
			for (int i = 0; i < SpectrumRules.ELEMENTS.length; i++) {
				int bx = x + (i % 6) * 60;
				int by = y + (i / 6) * 18;
				if (ShipPanel.inside(event.x(), event.y(), bx, by, 56, 15)) {
					mask ^= 1 << i;
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		finish();
		super.onClose();
	}

	/** The colour of light at a wavelength (a rough visible ramp). */
	static int colour(double nm, float bright) {
		double r;
		double g;
		double b;
		if (nm < 440) {
			r = (440 - nm) / 60;
			g = 0;
			b = 1;
		} else if (nm < 490) {
			r = 0;
			g = (nm - 440) / 50;
			b = 1;
		} else if (nm < 510) {
			r = 0;
			g = 1;
			b = (510 - nm) / 20;
		} else if (nm < 580) {
			r = (nm - 510) / 70;
			g = 1;
			b = 0;
		} else if (nm < 645) {
			r = 1;
			g = (645 - nm) / 65;
			b = 0;
		} else {
			r = 1;
			g = 0;
			b = 0;
		}
		return 0xFF000000 | (int) (r * 255 * bright) << 16 | (int) (g * 255 * bright) << 8 | (int) (b * 255 * bright);
	}

	private static int px(double nm, int x, int w) {
		return x + (int) Math.round((nm - SpectrumRules.MIN_NM) / (SpectrumRules.MAX_NM - SpectrumRules.MIN_NM) * (w - 1));
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		int truth = game.arg(0, 0);
		double drift = SpectrumRules.shift(game.seed()) / 10.0;
		// The sample's spectrum: a dim rainbow, the lines bright, flickering a little in the arc.
		int sy = y + 12;
		g.text(font, Component.translatable("screen.intersolarsystem.spectrum.sample"), x, y, ShipPanel.HINT);
		for (int i = 0; i < w; i++) {
			double nm = SpectrumRules.MIN_NM + (SpectrumRules.MAX_NM - SpectrumRules.MIN_NM) * i / (w - 1);
			g.fill(x + i, sy, x + i + 1, sy + 34, colour(nm, 0.12F));
		}
		for (int e = 0; e < SpectrumRules.ELEMENTS.length; e++) {
			if ((truth & 1 << e) == 0) {
				continue;
			}
			for (double nm : SpectrumRules.ELEMENTS[e].lines()) {
				int lx = px(nm + drift, x, w);
				float flicker = 0.85F + 0.15F * (float) Math.sin((ticks + e * 7) * 0.7);
				g.fill(lx, sy, lx + 1, sy + 34, colour(nm + drift, flicker));
			}
		}
		for (double nm : stray) {
			int lx = px(nm, x, w);
			g.fill(lx, sy + 4, lx + 1, sy + 30, colour(nm, 0.55F));
		}
		// The reference: the chosen elements' lines, at the slider's shift.
		int ry = sy + 46;
		g.text(font, Component.translatable("screen.intersolarsystem.spectrum.reference",
				String.format(java.util.Locale.ROOT, "%+.1f", shift / 10.0)), x, ry - 10, ShipPanel.HINT);
		g.fill(x, ry, x + w, ry + 34, 0xFF101214);
		int hits = 0;
		int total = 0;
		for (int e = 0; e < SpectrumRules.ELEMENTS.length; e++) {
			if ((mask & 1 << e) == 0) {
				continue;
			}
			var el = SpectrumRules.ELEMENTS[e];
			for (double nm : el.lines()) {
				double at = nm + shift / 10.0;
				int lx = px(at, x, w);
				g.fill(lx, ry, lx + 1, ry + 34, el.colour());
				total++;
				if (onSample(at, truth, drift)) {
					hits++;
					g.fill(lx - 1, ry - 3, lx + 2, ry, ShipPanel.GOOD);
				}
			}
		}
		// Scale.
		for (int nm = 400; nm <= 700; nm += 50) {
			int lx = px(nm, x, w);
			g.fill(lx, ry + 35, lx + 1, ry + 38, ShipPanel.HINT);
			g.text(font, String.valueOf(nm), lx - 8, ry + 40, ShipPanel.HINT);
		}
		// The element switches.
		int by0 = y + 120;
		String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "="};
		for (int i = 0; i < SpectrumRules.ELEMENTS.length; i++) {
			var el = SpectrumRules.ELEMENTS[i];
			int bx = x + (i % 6) * 60;
			int by = by0 + (i / 6) * 18;
			boolean on = (mask & 1 << i) != 0;
			g.fill(bx, by, bx + 56, by + 15, on ? 0xFF2A3A30 : 0xFF1A1D20);
			g.fill(bx, by, bx + 3, by + 15, el.colour());
			g.text(font, keys[i] + "  " + el.symbol(), bx + 7, by + 4, on ? ShipPanel.GOOD : ShipPanel.TEXT);
		}
		int ty = by0 + 42;
		int pct = total == 0 ? 0 : 100 * hits / total;
		g.text(font, Component.translatable("screen.intersolarsystem.spectrum.match", pct, total), x, ty,
				pct >= 100 ? ShipPanel.GOOD : ShipPanel.TEXT);
		g.text(font, Component.translatable("screen.intersolarsystem.spectrum.time", Math.max(0, left / 20)), x + 200, ty,
				left < 200 ? ShipPanel.BAD : ShipPanel.TEXT);
		g.text(font, Component.translatable(done ? "screen.intersolarsystem.spectrum.sent"
				: "screen.intersolarsystem.spectrum.keys"), x, ty + 14, ShipPanel.HINT);
	}

	/** Whether a reference line at this wavelength lies on one of the sample's own lines. */
	private boolean onSample(double at, int truth, double drift) {
		for (int e = 0; e < SpectrumRules.ELEMENTS.length; e++) {
			if ((truth & 1 << e) == 0) {
				continue;
			}
			for (double nm : SpectrumRules.ELEMENTS[e].lines()) {
				if (Math.abs(nm + drift - at) <= 1.0) {
					return true;
				}
			}
		}
		for (double nm : stray) {
			if (Math.abs(nm - at) <= 1.0) {
				return true;
			}
		}
		return false;
	}
}
