package hu.kriwdi.intersolarsystem.client.game;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;

/**
 * A workout as a rhythm: beats slide along a track to the line. On the treadmill every beat is a stride (A for the left
 * foot, D for the right, in turn); on the rig every beat is a pull (space). The pace climbs through the session and a
 * body wasted by weightlessness has less slack in its timing. Hits keep the heart in its zone; misses and stumbles
 * spoil the set.
 */
public class WorkoutScreen extends GameScreen {
	private static final int W = 320;
	private static final int H = 220;
	private static final int BEATS = 28;
	private static final int LEAD = 50;

	private final int kind;
	private final int slack;
	private final int[] beatAt = new int[BEATS];
	private final int[] hit = new int[BEATS];
	private int start = 30;
	private int score;
	private int stumbles;
	private int lastHit = -100;
	private int lastMiss = -100;
	private int heart = 90;
	private boolean done;

	public WorkoutScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.workout.title." + game.arg(0, 0)),
				Component.translatable("screen.intersolarsystem.workout.hint." + game.arg(0, 0)));
		kind = game.arg(0, 0);
		slack = Math.max(2, 4 - game.arg(1, 0));
		int t = start + LEAD;
		for (int i = 0; i < BEATS; i++) {
			beatAt[i] = t;
			t += Math.max(8, 16 - i / 4);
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

	/** Which key a beat wants: space on the rig, A/D in turn on the treadmill. */
	private int keyFor(int beat) {
		return kind == 1 ? InputConstants.KEY_SPACE : beat % 2 == 0 ? InputConstants.KEY_A : InputConstants.KEY_D;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (done) {
			if (event.isConfirmation()) {
				onClose();
				return true;
			}
			return super.keyPressed(event);
		}
		int key = event.key();
		if (key == InputConstants.KEY_A || key == InputConstants.KEY_D || key == InputConstants.KEY_SPACE) {
			press(key);
			return true;
		}
		return super.keyPressed(event);
	}

	private void press(int key) {
		int best = -1;
		int bestD = Integer.MAX_VALUE;
		for (int i = 0; i < BEATS; i++) {
			if (hit[i] != 0) {
				continue;
			}
			int d = Math.abs(beatAt[i] - ticks);
			if (d < bestD) {
				bestD = d;
				best = i;
			}
		}
		if (best >= 0 && bestD <= slack && keyFor(best) == key) {
			hit[best] = bestD <= 1 ? 2 : 1;
			score += bestD <= 1 ? 4 : 3;
			lastHit = ticks;
		} else {
			stumbles++;
			lastMiss = ticks;
		}
	}

	@Override
	protected void step() {
		if (done) {
			return;
		}
		for (int i = 0; i < BEATS; i++) {
			if (hit[i] == 0 && ticks > beatAt[i] + slack) {
				hit[i] = -1;
				lastMiss = ticks;
			}
		}
		int target = 95 + (int) (60.0 * Math.min(1.0, (ticks - start) / 400.0)) + (ticks - lastMiss < 20 ? 15 : 0);
		heart += Integer.signum(target - heart);
		if (ticks > beatAt[BEATS - 1] + slack + 10) {
			done = true;
			send(List.of(quality()));
		}
	}

	/** 0..100: the share of the best possible score, less a little per stumble. */
	private int quality() {
		return Math.clamp(Math.round(100.0F * score / (BEATS * 4) - stumbles * 2), 0, 100);
	}

	@Override
	public void onClose() {
		if (!done) {
			done = true;
			int played = 0;
			for (int i = 0; i < BEATS; i++) {
				played += hit[i] != 0 ? 1 : 0;
			}
			send(List.of(played < 4 ? -1 : quality() * played / BEATS));
		}
		super.onClose();
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		// The scene: the treadmill's belt and runner, or the rig's weight stack.
		int sx = x;
		int sy = y;
		int sw = w;
		int sh = 90;
		g.fill(sx, sy, sx + sw, sy + sh, 0xFF15181B);
		g.fill(sx, sy + sh - 1, sx + sw, sy + sh, 0xFF3A4048);
		float t = ticks + partial;
		int recent = ticks - lastHit;
		if (kind == 0) {
			int beltY = sy + sh - 22;
			g.fill(sx + 30, beltY, sx + sw - 30, beltY + 8, 0xFF26282B);
			int offset = (int) (t * 2.2) % 12;
			for (int bx = sx + 30 - offset; bx < sx + sw - 30; bx += 12) {
				if (bx >= sx + 30) {
					g.fill(bx, beltY + 1, bx + 2, beltY + 7, 0xFF3C3F44);
				}
			}
			g.fill(sx + 28, beltY + 8, sx + sw - 28, beltY + 12, 0xFF5C646B);
			g.fill(sx + sw - 70, beltY - 40, sx + sw - 66, beltY, 0xFF8D959C);
			g.fill(sx + sw - 90, beltY - 42, sx + sw - 60, beltY - 36, 0xFF2B2F33);
			g.fill(sx + sw - 86, beltY - 41, sx + sw - 64, beltY - 37, 0xFF1F5A44);
			// Harness bungees from the ceiling.
			int cx = sx + sw / 2;
			g.fill(cx - 12, sy, cx - 11, beltY - 36, 0xFF6A6F74);
			g.fill(cx + 11, sy, cx + 12, beltY - 36, 0xFF6A6F74);
			runner(g, cx, beltY, t);
		} else {
			int cx = sx + sw / 2;
			int base = sy + sh - 8;
			g.fill(cx - 50, sy + 6, cx - 44, base, 0xFF5C646B);
			g.fill(cx + 44, sy + 6, cx + 50, base, 0xFF5C646B);
			g.fill(cx - 50, sy + 6, cx + 50, sy + 10, 0xFF5C646B);
			double lift = recent < 12 ? Math.sin(Math.PI * recent / 12.0) : 0.0;
			int top = base - 30 - (int) (lift * 30);
			for (int i = 0; i < 6; i++) {
				g.fill(cx - 20, top + i * 5, cx + 20, top + i * 5 + 4, i % 2 == 0 ? 0xFF3A3F44 : 0xFF33373C);
			}
			g.fill(cx - 1, sy + 10, cx + 1, top, 0xFFC8CDD0);
			g.fill(cx - 46, base, cx + 46, base + 4, 0xFF2B2F33);
		}
		// Heart rate and the zone.
		int hy = sy + 6;
		boolean zone = heart >= 120 && heart <= 165;
		g.text(font, Component.translatable("screen.intersolarsystem.workout.heart", heart), sx + 6, hy,
				zone ? ShipPanel.GOOD : heart > 165 ? ShipPanel.BAD : ShipPanel.TEXT);
		int beat = (ticks * heart / 60) % 20;
		disc(g, sx + 4 + font.width(Component.translatable("screen.intersolarsystem.workout.heart", heart)) + 8, hy + 4,
				beat < 4 ? 3.5 : 2.5, 0xFFFF5A5A);

		// The beat track.
		int ty = sy + sh + 8;
		int lineX = x + 40;
		g.fill(x, ty, x + w, ty + 26, 0xFF101214);
		g.fill(lineX - 1, ty, lineX + 1, ty + 26, recent < 4 ? ShipPanel.GOOD : ticks - lastMiss < 4 ? ShipPanel.BAD
				: 0xFFE6E2D6);
		for (int i = 0; i < BEATS; i++) {
			int bx = lineX + (int) ((beatAt[i] - t) * 4);
			if (bx < x || bx > x + w - 6) {
				continue;
			}
			int colour = hit[i] == 2 ? ShipPanel.GOOD : hit[i] == 1 ? 0xFF9AD8B0 : hit[i] < 0 ? 0xFF6A2A2A
					: kind == 1 ? 0xFF5DB8FA : i % 2 == 0 ? 0xFFF2B233 : 0xFFC08AFF;
			int row = kind == 1 ? 8 : i % 2 == 0 ? 2 : 14;
			g.fill(bx - 5, ty + row, bx + 6, ty + row + 10, colour);
			if (kind == 0 && hit[i] == 0) {
				g.text(font, i % 2 == 0 ? "A" : "D", bx - 2, ty + row + 1, 0xFF101214, false);
			}
		}
		// The readouts.
		int ry = ty + 34;
		int hits = 0;
		int left = 0;
		for (int i = 0; i < BEATS; i++) {
			hits += hit[i] > 0 ? 1 : 0;
			left += hit[i] == 0 ? 1 : 0;
		}
		g.text(font, Component.translatable("screen.intersolarsystem.workout.status", hits, BEATS, left, stumbles), x,
				ry, ShipPanel.TEXT);
		Component line = done ? Component.translatable("screen.intersolarsystem.workout.done", quality())
				: ticks < start + LEAD - 20 ? Component.translatable("screen.intersolarsystem.workout.ready")
						: Component.translatable("screen.intersolarsystem.workout.keys." + kind);
		g.text(font, line, x, ry + 12, done ? ShipPanel.GOOD : ShipPanel.HINT);
	}

	/** A side-on runner on the belt, legs and arms swinging with the stride. */
	private void runner(GuiGraphicsExtractor g, int cx, int beltY, float t) {
		double phase = t * 0.45;
		int hip = beltY - 18;
		int body = 0xFFE6E2D6;
		int suit = 0xFF5DB8FA;
		line(g, cx, hip, cx + 2, hip - 16, suit);
		disc(g, cx + 3, hip - 21, 4, body);
		for (int side = 0; side < 2; side++) {
			double a = Math.sin(phase + side * Math.PI) * 0.7;
			int kx = cx + (int) (Math.sin(a) * 9);
			int ky = hip + (int) (Math.cos(a) * 9);
			int fx = kx + (int) (Math.sin(a - 0.6) * 9);
			int fy = Math.min(beltY, ky + (int) (Math.cos(a - 0.6) * 9));
			int c = side == 0 ? suit : GameScreen.shade(suit, 0.7F);
			line(g, cx, hip, kx, ky, c);
			line(g, kx, ky, fx, fy, c);
			double b = -Math.sin(phase + side * Math.PI) * 0.8;
			int ex = cx + 2 + (int) (Math.sin(b) * 7);
			int ey = hip - 13 + (int) (Math.cos(b) * 7);
			line(g, cx + 2, hip - 13, ex, ey, c);
			line(g, ex, ey, ex + 5, ey - 3, c);
		}
	}
}
