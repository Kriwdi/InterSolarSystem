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
 * Pályafutár (orbit courier), an arcade cartridge: a courier pod round a small world, real gravity, a thruster and
 * a fuel tank. Parcels wait on beacons at every height; burn prograde to climb, retrograde to drop, and slip past them.
 * Each delivery tops the tank up a little; a crash or an escape ends the shift, as does the clock.
 */
public class OrbitCourierScreen extends GameScreen {
	private static final int W = 320;
	private static final int H = 236;
	private static final int FIELD_H = 170;
	private static final double GM = 90.0;
	private static final double PLANET = 18.0;
	private static final int TIME = 20 * 120;
	private static final double FUEL = 600.0;

	private final Random random;
	private final List<double[]> beacons = new ArrayList<>();
	private final List<double[]> trail = new ArrayList<>();
	private final int best;
	private double x = 0;
	private double y = -60;
	private double vx;
	private double vy;
	private double heading;
	private double fuel = FUEL;
	private int delivered;
	private int score;
	private boolean thrusting;
	private boolean over;
	private String why = "time";
	private int flash;

	public OrbitCourierScreen(Minigames.Open game) {
		super(game, Component.translatable("arcade.intersolarsystem.game.orbit_courier"),
				Component.translatable("screen.intersolarsystem.arcade.orbit.hint"));
		random = new Random(game.seed());
		best = game.arg(0, 0);
		vx = Math.sqrt(GM / 60.0);
		heading = 0;
		for (int i = 0; i < 3; i++) {
			beacons.add(beacon());
		}
	}

	private double[] beacon() {
		double r = 32 + random.nextDouble() * 64;
		double a = random.nextDouble() * Math.PI * 2;
		return new double[] {Math.cos(a) * r, Math.sin(a) * r, 0};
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
		if (over) {
			return;
		}
		if (down(InputConstants.KEY_LEFT) || down(InputConstants.KEY_A)) {
			heading -= 0.09;
		}
		if (down(InputConstants.KEY_RIGHT) || down(InputConstants.KEY_D)) {
			heading += 0.09;
		}
		thrusting = (down(InputConstants.KEY_UP) || down(InputConstants.KEY_W)) && fuel > 0;
		for (int sub = 0; sub < 4; sub++) {
			double r2 = x * x + y * y;
			double r = Math.sqrt(r2);
			double ax = -GM * x / (r2 * r);
			double ay = -GM * y / (r2 * r);
			if (thrusting) {
				ax += Math.cos(heading) * 0.012;
				ay += Math.sin(heading) * 0.012;
			}
			vx += ax * 0.25;
			vy += ay * 0.25;
			x += vx * 0.25;
			y += vy * 0.25;
		}
		if (thrusting) {
			fuel -= 1;
		}
		if (ticks % 3 == 0) {
			trail.add(new double[] {x, y});
			if (trail.size() > 60) {
				trail.remove(0);
			}
		}
		for (double[] b : beacons) {
			b[2]++;
			if (Math.hypot(b[0] - x, b[1] - y) < 6) {
				delivered++;
				score += 100 + (int) (Math.hypot(b[0], b[1])) + (int) (fuel / 10);
				fuel = Math.min(FUEL, fuel + 90);
				double[] n = beacon();
				b[0] = n[0];
				b[1] = n[1];
				b[2] = 0;
				flash = 8;
			}
		}
		if (flash > 0) {
			flash--;
		}
		double r = Math.hypot(x, y);
		if (r < PLANET + 2) {
			end("crash");
		} else if (r > 160) {
			end("escape");
		} else if (ticks >= TIME) {
			end("time");
		}
	}

	private void end(String reason) {
		over = true;
		why = reason;
		if (!reason.equals("crash")) {
			score += (int) fuel / 4;
		}
		send(List.of(score));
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
			send(List.of(score));
		}
		super.onClose();
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int px, int py, int w, int h, float partial) {
		int cx = px + w / 2;
		int cy = py + FIELD_H / 2;
		g.fill(px, py, px + w, py + FIELD_H, 0xFF04060B);
		Random stars = new Random(7);
		for (int i = 0; i < 70; i++) {
			int sx = px + stars.nextInt(w);
			int sy = py + stars.nextInt(FIELD_H);
			g.fill(sx, sy, sx + 1, sy + 1, 0xFF8090A8);
		}
		g.enableScissor(px, py, px + w, py + FIELD_H);
		// The world: banded, lit from the left.
		for (int k = 0; k < 6; k++) {
			disc(g, cx, cy, PLANET - k * 2.5, GameScreen.shade(0xFF3F76A8, 0.55F + k * 0.1F));
		}
		g.fill(cx - 12, cy - 3, cx + 10, cy - 2, 0x406AB0E0);
		g.fill(cx - 14, cy + 5, cx + 13, cy + 6, 0x406AB0E0);
		// The predicted path: a few hundred steps ahead.
		double sx = x;
		double sy = y;
		double svx = vx;
		double svy = vy;
		for (int i = 0; i < 360; i++) {
			double r2 = sx * sx + sy * sy;
			double r = Math.sqrt(r2);
			if (r < PLANET || r > 170) {
				break;
			}
			svx += -GM * sx / (r2 * r);
			svy += -GM * sy / (r2 * r);
			sx += svx;
			sy += svy;
			if (i % 4 == 0) {
				g.fill(cx + (int) sx, cy + (int) sy, cx + (int) sx + 1, cy + (int) sy + 1, 0x705DB8FA);
			}
		}
		for (double[] t : trail) {
			g.fill(cx + (int) t[0], cy + (int) t[1], cx + (int) t[0] + 1, cy + (int) t[1] + 1, 0x60F2B233);
		}
		for (double[] b : beacons) {
			int bx = cx + (int) b[0];
			int by = cy + (int) b[1];
			ring(g, bx, by, 5 + (ticks / 4) % 3, 0xFF5DFA98, 12);
			g.fill(bx - 1, by - 1, bx + 2, by + 2, 0xFFE6E2D6);
		}
		// The courier pod.
		int ox = cx + (int) x;
		int oy = cy + (int) y;
		line(g, ox, oy, ox + (int) (Math.cos(heading) * 6), oy + (int) (Math.sin(heading) * 6), 0xFFE6E2D6);
		disc(g, ox, oy, 2.5, over && why.equals("crash") ? ShipPanel.BAD : 0xFFF2B233);
		if (thrusting) {
			int fx = ox - (int) (Math.cos(heading) * (5 + ticks % 3));
			int fy = oy - (int) (Math.sin(heading) * (5 + ticks % 3));
			disc(g, fx, fy, 1.8, 0xFFFF8A3C);
		}
		if (flash > 0) {
			ring(g, ox, oy, 10 - flash, 0xFF5DFA98, 16);
		}
		g.disableScissor();
		g.fill(px, py + FIELD_H, px + w, py + FIELD_H + 1, 0xFF3A4048);
		int ty = py + FIELD_H + 5;
		g.fill(px, ty, px + 100, ty + 6, 0xFF1A1D20);
		g.fill(px, ty, px + (int) (100 * Math.max(0, fuel) / FUEL), ty + 6, fuel < FUEL / 5 ? ShipPanel.BAD : 0xFFF2B233);
		double speed = Math.hypot(vx, vy);
		g.text(font, Component.translatable("screen.intersolarsystem.arcade.orbit.status", score, delivered,
				Math.max(0, (TIME - ticks) / 20), String.format(java.util.Locale.ROOT, "%.2f", speed)), px + 106, ty - 1,
				ShipPanel.TEXT);
		Component line = over ? Component.translatable("screen.intersolarsystem.arcade.over." + why, score)
				: Component.translatable("screen.intersolarsystem.arcade.orbit.keys", best);
		g.text(font, line, px, ty + 12, over ? (score > best ? ShipPanel.GOOD : ShipPanel.WARN) : ShipPanel.HINT);
	}
}
