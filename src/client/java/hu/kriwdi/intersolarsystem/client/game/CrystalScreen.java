package hu.kriwdi.intersolarsystem.client.game;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.science.CrystalRules;

/**
 * The growth cell: a strip chart of the melt's temperature against the band where the crystal grows clean. Hold up to
 * heat, down to cool; the band narrows and walks down, gusts of the convection push the melt off it. The crystal is
 * drawn growing below, cloudy where the run left the band. Closing before the start gives the shards back; after it,
 * the run counts as it stands.
 */
public class CrystalScreen extends GameScreen {
	private static final int W = 340;
	private static final int H = 230;
	private static final int COUNTDOWN = 40;

	private final int share;
	private final double[] drift;
	private final double[] history = new double[CrystalRules.TICKS];
	private final boolean[] good = new boolean[CrystalRules.TICKS];
	private double temp = CrystalRules.START_TEMP;
	private int t = -COUNTDOWN;
	private int inBand;
	private boolean done;

	public CrystalScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.crystal.title"),
				Component.translatable("screen.intersolarsystem.crystal.hint"));
		share = game.arg(0, 1);
		drift = CrystalRules.drift(game.seed(), share);
	}

	@Override
	protected int panelWidth() {
		return W;
	}

	@Override
	protected int panelHeight() {
		return H;
	}

	private int quality() {
		return Math.max(0, t) == 0 ? 0 : 100 * inBand / Math.min(CrystalRules.TICKS, t);
	}

	@Override
	protected void step() {
		if (done) {
			return;
		}
		if (t < 0) {
			t++;
			return;
		}
		if (down(InputConstants.KEY_UP) || down(InputConstants.KEY_W)) {
			temp += CrystalRules.PUSH;
		}
		if (down(InputConstants.KEY_DOWN) || down(InputConstants.KEY_S)) {
			temp -= CrystalRules.PUSH;
		}
		temp += drift[t];
		history[t] = temp;
		good[t] = Math.abs(temp - CrystalRules.centre(t)) <= CrystalRules.halfBand(t, share);
		if (good[t]) {
			inBand++;
		}
		t++;
		if (t >= CrystalRules.TICKS) {
			done = true;
			send(List.of(quality()));
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (done && event.isConfirmation()) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		if (!done) {
			done = true;
			// Before the start: cancelled (the shards stay); after it: the run as it stands.
			send(List.of(t <= 0 ? -1 : quality() * Math.min(CrystalRules.TICKS, t) / CrystalRules.TICKS));
		}
		super.onClose();
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		int ch = 110;
		g.fill(x, y, x + w, y + ch, 0xFF0E1012);
		double lo = CrystalRules.END_TEMP - 25;
		double hi = CrystalRules.START_TEMP + 25;
		java.util.function.DoubleToIntFunction ty = v -> y + ch - 1 - (int) Math.round((v - lo) / (hi - lo) * (ch - 1));
		// The band, over the whole run.
		for (int i = 0; i < w; i++) {
			int tick = i * CrystalRules.TICKS / w;
			double c = CrystalRules.centre(tick);
			double b = CrystalRules.halfBand(tick, share);
			int top = Math.max(y, ty.applyAsInt(c + b));
			int bot = Math.min(y + ch, ty.applyAsInt(c - b) + 1);
			g.fill(x + i, top, x + i + 1, bot, tick < Math.max(0, t) ? 0xFF1E3A2A : 0xFF16261C);
		}
		// The melt so far.
		for (int i = 0; i < Math.max(0, t) && i < CrystalRules.TICKS; i++) {
			int px = x + i * w / CrystalRules.TICKS;
			int py = Math.clamp(ty.applyAsInt(history[i]), y, y + ch - 1);
			g.fill(px, py, px + 1, py + 2, good[i] ? ShipPanel.GOOD : ShipPanel.BAD);
		}
		// The crystal: a prism growing left to right, clear where the run was good.
		int cy = y + ch + 10;
		g.fill(x, cy, x + w, cy + 26, 0xFF141618);
		for (int i = 0; i < Math.max(0, t) && i < CrystalRules.TICKS; i++) {
			int px = x + 4 + i * (w - 8) / CrystalRules.TICKS;
			int c = good[i] ? 0xFFC8B0FF : 0xFF6A5A70;
			g.fill(px, cy + 4 + (i % 3 == 0 ? 1 : 0), px + 1, cy + 22, c);
		}
		int ty0 = cy + 34;
		if (t < 0) {
			g.text(font, Component.translatable("screen.intersolarsystem.crystal.countdown", (-t + 19) / 20), x, ty0,
					ShipPanel.WARN);
		} else {
			double off = temp - CrystalRules.centre(Math.min(t, CrystalRules.TICKS - 1));
			g.text(font, Component.translatable("screen.intersolarsystem.crystal.status",
					String.format(java.util.Locale.ROOT, "%.0f", temp), String.format(java.util.Locale.ROOT, "%+.1f", off),
					quality()), x, ty0, ShipPanel.TEXT);
		}
		g.text(font, Component.translatable(done ? "screen.intersolarsystem.crystal.done"
				: "screen.intersolarsystem.crystal.keys", quality()), x, ty0 + 14, done
				? (quality() >= CrystalRules.GOOD ? ShipPanel.GOOD : ShipPanel.WARN) : ShipPanel.HINT);
	}
}
