package hu.kriwdi.intersolarsystem.client.game;

import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.science.ScopeRules;

/**
 * The telescope's observing run (see {@link ScopeRules}): slew the field onto the target's mark (arrows, shift for
 * fine), focus (up and down, Enter to lock), expose (hold space, release in the band), then blink the two plates and
 * click the one object that moved (or Tab through them and Enter). Helios' coronagraph shows the Sun's disc and its
 * spots instead of stars.
 */
public class TelescopeScreen extends GameScreen {
	private static final int W = 320;
	private static final int H = 232;
	private static final int FIELD = 150;
	private static final int BLINK = 12;

	private enum Phase { AIM, FOCUS, EXPOSE, BLINK, DONE }

	private final ScopeRules.Kind kind;
	private final double[] target;
	private final double bestFocus;
	private final double[][] objects;
	private final double[] motion;
	private final int mover;
	private final long[] sky;
	private Phase phase = Phase.AIM;
	private double vx;
	private double vy;
	private double focus = 0.5;
	private double exposure;
	private boolean exposing;
	private int[] flickers = new int[0];
	private int selected = -1;
	private int picked = -1;

	public TelescopeScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.scope.title"),
				Component.translatable("screen.intersolarsystem.scope.hint"));
		kind = ScopeRules.Kind.values()[Math.clamp(game.arg(0, 0), 0, ScopeRules.Kind.values().length - 1)];
		target = ScopeRules.target(game.seed());
		bestFocus = ScopeRules.bestFocus(game.seed());
		objects = ScopeRules.objects(game.seed());
		motion = ScopeRules.motion(game.seed());
		mover = ScopeRules.mover(game.seed());
		Random r = new Random(game.seed() ^ 0x5CA1L);
		sky = new long[420];
		for (int i = 0; i < sky.length; i++) {
			sky[i] = r.nextLong();
		}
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
		switch (phase) {
			case AIM -> {
				double speed = down(InputConstants.KEY_LSHIFT) ? 0.004 : 0.018;
				if (down(InputConstants.KEY_LEFT) || down(InputConstants.KEY_A)) {
					vx -= speed;
				}
				if (down(InputConstants.KEY_RIGHT) || down(InputConstants.KEY_D)) {
					vx += speed;
				}
				if (down(InputConstants.KEY_UP) || down(InputConstants.KEY_W)) {
					vy -= speed;
				}
				if (down(InputConstants.KEY_DOWN) || down(InputConstants.KEY_S)) {
					vy += speed;
				}
				double half = ScopeRules.SKY / 2;
				vx = Math.clamp(vx, -half, half);
				vy = Math.clamp(vy, -half, half);
				if (Math.hypot(target[0] - vx, target[1] - vy) < ScopeRules.AIM_RADIUS) {
					phase = Phase.FOCUS;
				}
			}
			case FOCUS -> {
				double speed = down(InputConstants.KEY_LSHIFT) ? 0.002 : 0.008;
				if (down(InputConstants.KEY_UP) || down(InputConstants.KEY_W)) {
					focus = Math.min(1, focus + speed);
				}
				if (down(InputConstants.KEY_DOWN) || down(InputConstants.KEY_S)) {
					focus = Math.max(0, focus - speed);
				}
			}
			case EXPOSE -> {
				if (down(InputConstants.KEY_SPACE)) {
					exposing = true;
					exposure = Math.min(1.0, exposure + 0.009);
					if (exposure >= 1.0) {
						develop();
					}
				} else if (exposing) {
					develop();
				}
			}
			default -> {
			}
		}
	}

	/** For the screenshots: aimed, focused, exposed well, on the blink. */
	public void skipToBlinkForTest() {
		focus = bestFocus;
		exposure = 0.7;
		develop();
	}

	/** The plates are taken: a sloppy setup adds false flickers to the blink. */
	private void develop() {
		phase = Phase.BLINK;
		int n = ScopeRules.falseFlickers(Math.abs(focus - bestFocus), exposure);
		Random r = new Random(game.seed() ^ 0xF11CL);
		flickers = new int[n];
		for (int i = 0; i < n; i++) {
			int k;
			do {
				k = r.nextInt(ScopeRules.OBJECTS);
			} while (k == mover);
			flickers[i] = k;
		}
	}

	private void pick(int index) {
		if (phase != Phase.BLINK || index < 0) {
			return;
		}
		picked = index;
		phase = Phase.DONE;
		send(List.of(index));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (phase == Phase.FOCUS && event.isConfirmation()) {
			phase = Phase.EXPOSE;
			return true;
		}
		if (phase == Phase.BLINK) {
			if (event.key() == InputConstants.KEY_TAB) {
				selected = (selected + 1) % ScopeRules.OBJECTS;
				return true;
			}
			if (event.isConfirmation()) {
				pick(selected);
				return true;
			}
		}
		if (phase == Phase.DONE && event.isConfirmation()) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (phase == Phase.BLINK) {
			int fx = fieldX();
			int fy = fieldY();
			double best = 12 * 12;
			int found = -1;
			for (int i = 0; i < objects.length; i++) {
				double[] p = plate(i, false);
				double dx = event.x() - (fx + p[0] * FIELD);
				double dy = event.y() - (fy + p[1] * FIELD);
				double d = dx * dx + dy * dy;
				if (d < best) {
					best = d;
					found = i;
				}
			}
			if (found >= 0) {
				pick(found);
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		if (phase != Phase.DONE) {
			phase = Phase.DONE;
			send(List.of(-1));
		}
		super.onClose();
	}

	private int fieldX() {
		return left() + (W - FIELD) / 2;
	}

	private int fieldY() {
		return top() + 38;
	}

	/** Where object i is on the plate shown now (the second plate has the mover moved). */
	private double[] plate(int i, boolean second) {
		double[] o = objects[i];
		if (second && i == mover) {
			return new double[] {o[0] + motion[0], o[1] + motion[1], o[2]};
		}
		return o;
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		int fx = fieldX();
		int fy = fieldY();
		g.fill(fx - 1, fy - 1, fx + FIELD + 1, fy + FIELD + 1, 0xFF3A4048);
		g.fill(fx, fy, fx + FIELD, fy + FIELD, 0xFF020306);
		g.enableScissor(fx, fy, fx + FIELD, fy + FIELD);
		double blur = phase == Phase.AIM ? 0.0 : Math.abs(focus - bestFocus);
		if (phase == Phase.AIM) {
			drawSky(g, fx, fy);
		} else if (phase == Phase.FOCUS || phase == Phase.EXPOSE) {
			drawPlate(g, fx, fy, false, blur, phase == Phase.EXPOSE ? exposure : 0.6);
		} else {
			boolean second = (ticks / BLINK) % 2 == 1;
			drawPlate(g, fx, fy, second, blur, exposure);
		}
		g.disableScissor();
		// The reticle.
		int cx = fx + FIELD / 2;
		int cy = fy + FIELD / 2;
		g.fill(cx - 8, cy, cx - 3, cy + 1, 0x80FF5A3C);
		g.fill(cx + 4, cy, cx + 9, cy + 1, 0x80FF5A3C);
		g.fill(cx, cy - 8, cx + 1, cy - 3, 0x80FF5A3C);
		g.fill(cx, cy + 4, cx + 1, cy + 9, 0x80FF5A3C);
		int ty = fy + FIELD + 6;
		switch (phase) {
			case AIM -> {
				double d = Math.hypot(target[0] - vx, target[1] - vy);
				g.text(font, Component.translatable("screen.intersolarsystem.scope.aim",
						String.format(java.util.Locale.ROOT, "%.2f", d)), x, ty, ShipPanel.TEXT);
				g.text(font, Component.translatable("screen.intersolarsystem.scope.keys_aim"), x, ty + 12, ShipPanel.HINT);
			}
			case FOCUS -> {
				g.text(font, Component.translatable("screen.intersolarsystem.scope.focus",
						String.format(java.util.Locale.ROOT, "%.3f", focus)), x, ty, ShipPanel.TEXT);
				g.text(font, Component.translatable("screen.intersolarsystem.scope.keys_focus"), x, ty + 12, ShipPanel.HINT);
			}
			case EXPOSE -> {
				int bw = w - 4;
				g.fill(x, ty, x + bw, ty + 8, 0xFF1A1D20);
				g.fill(x + (int) (bw * ScopeRules.EXPOSE_LOW), ty, x + (int) (bw * ScopeRules.EXPOSE_HIGH), ty + 8, 0xFF1E3A2A);
				g.fill(x, ty + 2, x + (int) (bw * exposure), ty + 6, exposure > ScopeRules.EXPOSE_HIGH ? ShipPanel.BAD
						: ShipPanel.WARN);
				g.text(font, Component.translatable("screen.intersolarsystem.scope.keys_expose"), x, ty + 12, ShipPanel.HINT);
			}
			case BLINK -> {
				g.text(font, Component.translatable(kind == ScopeRules.Kind.SUNSPOTS ? "screen.intersolarsystem.scope.blink_sun"
						: "screen.intersolarsystem.scope.blink"), x, ty, ShipPanel.TEXT);
				g.text(font, Component.translatable("screen.intersolarsystem.scope.keys_blink"), x, ty + 12, ShipPanel.HINT);
			}
			case DONE -> {
				boolean ok = picked == mover;
				g.text(font, Component.translatable(ok ? "screen.intersolarsystem.scope.found"
						: "screen.intersolarsystem.scope.missed"), x, ty, ok ? ShipPanel.GOOD : ShipPanel.BAD);
				g.text(font, Component.translatable("screen.intersolarsystem.scope.close"), x, ty + 12, ShipPanel.HINT);
			}
		}
	}

	/** Slewing: the wide sky, and the target's mark where the catalogue puts it. */
	private void drawSky(GuiGraphicsExtractor g, int fx, int fy) {
		for (long s : sky) {
			double sx = ((s & 0xFFFF) / 65535.0 - 0.5) * (ScopeRules.SKY + 1);
			double sy = (((s >> 16) & 0xFFFF) / 65535.0 - 0.5) * (ScopeRules.SKY + 1);
			int b = 90 + (int) ((s >>> 40) & 0x7F);
			int px = fx + (int) ((sx - vx + 0.5) * FIELD);
			int py = fy + (int) ((sy - vy + 0.5) * FIELD);
			g.fill(px, py, px + 1, py + 1, 0xFF000000 | b << 16 | b << 8 | Math.min(255, b + 30));
		}
		int tx = fx + (int) ((target[0] - vx + 0.5) * FIELD);
		int ty = fy + (int) ((target[1] - vy + 0.5) * FIELD);
		ring(g, tx, ty, 7, 0xFFF2B233, 24);
		if (kind == ScopeRules.Kind.SUNSPOTS) {
			disc(g, fx + (0 - vx + 0.5) * FIELD, fy + (0 - vy + 0.5) * FIELD, FIELD * 0.9, 0x30FFB040);
		}
	}

	private void drawPlate(GuiGraphicsExtractor g, int fx, int fy, boolean second, double blur, double exp) {
		boolean sun = kind == ScopeRules.Kind.SUNSPOTS;
		float gain = (float) Math.clamp(exp / 0.7, 0.15, 1.6);
		if (sun) {
			// The photosphere, darker towards the limb, mottled with granulation.
			double r0 = FIELD * 0.62;
			for (int k = 0; k <= 10; k++) {
				double f = 1.0 - k / 10.0;
				float limb = (float) (0.45 + 0.55 * Math.sqrt(1.0 - f * f));
				disc(g, fx + FIELD / 2.0, fy + FIELD / 2.0, r0 * f + 0.5,
						GameScreen.shade(0xFFFFB050, Math.min(1.2F, gain * limb)));
			}
			for (long s0 : sky) {
				int gx = fx + (int) ((s0 & 0xFFFF) / 65535.0 * FIELD);
				int gy = fy + (int) (((s0 >> 16) & 0xFFFF) / 65535.0 * FIELD);
				if (Math.hypot(gx - fx - FIELD / 2.0, gy - fy - FIELD / 2.0) < r0 - 3) {
					g.fill(gx, gy, gx + 2, gy + 1, GameScreen.shade(0xFFFFC870, Math.min(1.2F, gain)));
				}
			}
		}
		double radius = 1.0 + blur * 40;
		for (int i = 0; i < objects.length; i++) {
			double[] p = plate(i, second);
			double bright = p[2];
			for (int f : flickers) {
				if (f == i && second) {
					bright *= 0.35;
				}
			}
			int px = fx + (int) (p[0] * FIELD);
			int py = fy + (int) (p[1] * FIELD);
			if (sun) {
				double size = 1.5 + bright * 3 + blur * 10;
				disc(g, px, py, size * 1.8, GameScreen.shade(0xFFB0601C, Math.min(1.2F, gain)));
				disc(g, px, py, size, 0xFF2A1408);
			} else {
				int b = (int) Math.min(255, 255 * bright * gain / Math.max(1.0, radius * 0.6));
				int c = 0xFF000000 | b << 16 | b << 8 | Math.min(255, b + 20);
				if (radius <= 1.5) {
					g.fill(px, py, px + 2, py + 2, c);
				} else {
					disc(g, px, py, radius, c);
				}
			}
			if (i == selected && phase == Phase.BLINK) {
				ring(g, px, py, 6, 0xFF5DFA98, 16);
			}
		}
		if (exp > ScopeRules.EXPOSE_HIGH && !sun) {
			// Overexposed: the sky fogs.
			g.fill(fx, fy, fx + FIELD, fy + FIELD, (int) (Math.min(1.0, (exp - ScopeRules.EXPOSE_HIGH) * 3) * 90) << 24
					| 0x506070);
		}
	}
}
