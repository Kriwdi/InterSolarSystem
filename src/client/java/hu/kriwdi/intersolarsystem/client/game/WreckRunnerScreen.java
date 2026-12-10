package hu.kriwdi.intersolarsystem.client.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;

/**
 * Roncsfutó (wreck runner), an arcade cartridge: a salvage sled threads the length of a broken hull. The hull spins,
 * so everything drifts to the floor; space fires the lift jet. Bulkheads with a gap, loose girders tumbling past, and
 * scrap worth grabbing. Faster the further in.
 */
public class WreckRunnerScreen extends GameScreen {
	private static final int W = 320;
	private static final int H = 236;
	private static final int FIELD_H = 170;
	private static final int SLED_X = 60;

	private final Random random;
	private final List<double[]> walls = new ArrayList<>();
	private final List<double[]> girders = new ArrayList<>();
	private final List<double[]> scrap = new ArrayList<>();
	private final int best;
	private double sledY = FIELD_H / 2.0;
	private double vy;
	private double speed = 1.6;
	private double distance;
	private int collected;
	private boolean over;
	private int sparks;

	public WreckRunnerScreen(Minigames.Open game) {
		super(game, Component.translatable("arcade.intersolarsystem.game.wreck_runner"),
				Component.translatable("screen.intersolarsystem.arcade.wreck.hint"));
		random = new Random(game.seed());
		best = game.arg(0, 0);
		walls.add(new double[] {W, 60, 70});
	}

	@Override
	protected int panelWidth() {
		return W;
	}

	@Override
	protected int panelHeight() {
		return H;
	}

	private int score() {
		return (int) (distance / 10) + collected * 25;
	}

	@Override
	protected void step() {
		if (over || ticks < 40) {
			return;
		}
		boolean jet = down(InputConstants.KEY_SPACE) || down(InputConstants.KEY_UP) || down(InputConstants.KEY_W);
		vy += jet ? -0.32 : 0.16;
		vy = Math.clamp(vy, -3.2, 3.2);
		sledY += vy;
		speed = Math.min(4.2, 1.6 + distance / 4000.0);
		distance += speed;
		for (double[] w : walls) {
			w[0] -= speed;
		}
		for (double[] gd : girders) {
			gd[0] -= speed * 1.2;
			gd[1] += gd[2];
			gd[3] += gd[4];
			if (gd[1] < 8 || gd[1] > FIELD_H - 8) {
				gd[2] = -gd[2];
			}
		}
		for (double[] s : scrap) {
			s[0] -= speed;
		}
		walls.removeIf(w -> w[0] < -20);
		girders.removeIf(gd -> gd[0] < -30);
		scrap.removeIf(s -> s[0] < -10);
		double lastX = walls.isEmpty() ? 0 : walls.get(walls.size() - 1)[0];
		if (lastX < W - 130 + random.nextInt(40)) {
			int gap = Math.max(44, 74 - (int) (distance / 600));
			int gapY = 20 + random.nextInt(FIELD_H - 40 - gap);
			walls.add(new double[] {W + 10, gapY, gap});
			if (random.nextInt(3) > 0) {
				scrap.add(new double[] {W + 10, gapY + gap / 2.0});
			}
		}
		if (random.nextInt(Math.max(30, 120 - (int) (distance / 200))) == 0) {
			girders.add(new double[] {W + 20, 10 + random.nextInt(FIELD_H - 20), random.nextDouble() * 1.2 - 0.6, 0,
					random.nextDouble() * 0.2 - 0.1});
		}
		// Collisions: the floor and ceiling, a bulkhead outside its gap, a girder, scrap to pick up.
		if (sledY < 4 || sledY > FIELD_H - 4) {
			crash();
			return;
		}
		for (double[] w : walls) {
			if (Math.abs(w[0] + 5 - SLED_X) < 10 && (sledY - 4 < w[1] || sledY + 4 > w[1] + w[2])) {
				crash();
				return;
			}
		}
		for (double[] gd : girders) {
			// A girder: a rotating bar 26 long. Distance from the sled to the segment.
			double ax = gd[0] - Math.cos(gd[3]) * 13;
			double ay = gd[1] - Math.sin(gd[3]) * 13;
			double bx = gd[0] + Math.cos(gd[3]) * 13;
			double by = gd[1] + Math.sin(gd[3]) * 13;
			double t = Math.clamp(((SLED_X - ax) * (bx - ax) + (sledY - ay) * (by - ay)) / (26.0 * 26.0), 0, 1);
			if (Math.hypot(ax + t * (bx - ax) - SLED_X, ay + t * (by - ay) - sledY) < 5) {
				crash();
				return;
			}
		}
		for (double[] s : scrap) {
			if (s[1] > -1000 && Math.hypot(s[0] - SLED_X, s[1] - sledY) < 9) {
				collected++;
				s[1] = -10000;
				sparks = 6;
			}
		}
		if (sparks > 0) {
			sparks--;
		}
	}

	private void crash() {
		over = true;
		send(List.of(score()));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (over && event.isConfirmation()) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		if (!over) {
			over = true;
			send(List.of(score()));
		}
		super.onClose();
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int px, int py, int w, int h, float partial) {
		g.fill(px, py, px + w, py + FIELD_H, 0xFF101317);
		g.enableScissor(px, py, px + w, py + FIELD_H);
		// Parallax: far ribs, then near ribs.
		int far = (int) (distance * 0.3) % 40;
		for (int rx = -far; rx < w; rx += 40) {
			g.fill(px + rx, py, px + rx + 6, py + FIELD_H, 0xFF181C21);
		}
		int near = (int) (distance * 0.7) % 64;
		for (int rx = -near; rx < w; rx += 64) {
			g.fill(px + rx, py, px + rx + 3, py + FIELD_H, 0xFF22272D);
			g.fill(px + rx - 10, py + FIELD_H / 2, px + rx + 13, py + FIELD_H / 2 + 2, 0xFF22272D);
		}
		// Floor and ceiling plating with hazard stripes.
		g.fill(px, py, px + w, py + 4, 0xFF3A3F44);
		g.fill(px, py + FIELD_H - 4, px + w, py + FIELD_H, 0xFF3A3F44);
		int stripe = (int) distance % 12;
		for (int sx = -stripe; sx < w; sx += 12) {
			g.fill(px + sx, py + FIELD_H - 4, px + sx + 6, py + FIELD_H - 2, 0xFFD9A521);
		}
		for (double[] wl : walls) {
			int wx = px + (int) wl[0];
			g.fill(wx, py, wx + 10, py + (int) wl[1], 0xFF5C646B);
			g.fill(wx, py + (int) (wl[1] + wl[2]), wx + 10, py + FIELD_H, 0xFF5C646B);
			g.fill(wx + 1, py + (int) wl[1] - 3, wx + 9, py + (int) wl[1], 0xFFD9A521);
			g.fill(wx + 1, py + (int) (wl[1] + wl[2]), wx + 9, py + (int) (wl[1] + wl[2]) + 3, 0xFFD9A521);
			if ((ticks / 6) % 2 == 0) {
				g.fill(wx + 4, py + (int) wl[1] - 8, wx + 6, py + (int) wl[1] - 6, 0xFFFF5A3C);
			}
		}
		for (double[] gd : girders) {
			int ax = px + (int) (gd[0] - Math.cos(gd[3]) * 13);
			int ay = py + (int) (gd[1] - Math.sin(gd[3]) * 13);
			int bx = px + (int) (gd[0] + Math.cos(gd[3]) * 13);
			int by = py + (int) (gd[1] + Math.sin(gd[3]) * 13);
			line(g, ax, ay, bx, by, 0xFF8D959C);
			line(g, ax, ay + 1, bx, by + 1, 0xFF5C646B);
		}
		for (double[] s : scrap) {
			if (s[1] > -1000) {
				int sx = px + (int) s[0];
				int sy = py + (int) s[1];
				disc(g, sx, sy, 3, (ticks / 4) % 2 == 0 ? 0xFFF2B233 : 0xFFE0A020);
			}
		}
		// The sled.
		int sy = py + (int) sledY;
		int sx = px + SLED_X;
		g.fill(sx - 7, sy - 3, sx + 6, sy + 3, over ? ShipPanel.BAD : 0xFFE6E2D6);
		g.fill(sx + 2, sy - 2, sx + 5, sy, 0xFF5DB8FA);
		if (!over && (down(InputConstants.KEY_SPACE) || down(InputConstants.KEY_UP) || down(InputConstants.KEY_W))) {
			disc(g, sx - 2, sy + 5 + ticks % 2, 2, 0xFFFF8A3C);
		}
		if (sparks > 0) {
			ring(g, sx, sy, 12 - sparks, 0xFFF2B233, 10);
		}
		g.disableScissor();
		int ty = py + FIELD_H + 5;
		g.text(font, Component.translatable("screen.intersolarsystem.arcade.wreck.status", score(),
				(int) (distance / 10), collected), px, ty, ShipPanel.TEXT);
		Component line = over ? Component.translatable("screen.intersolarsystem.arcade.over.crash", score())
				: ticks < 40 ? Component.translatable("screen.intersolarsystem.workout.ready")
						: Component.translatable("screen.intersolarsystem.arcade.wreck.keys", best);
		g.text(font, line, px, ty + 12, over ? (score() > best ? ShipPanel.GOOD : ShipPanel.WARN) : ShipPanel.HINT);
	}
}
