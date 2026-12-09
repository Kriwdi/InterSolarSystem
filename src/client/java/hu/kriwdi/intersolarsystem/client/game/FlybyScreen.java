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
import hu.kriwdi.intersolarsystem.spaceport.FlybyRules;

/**
 * The gravity-assist pass, top-down. First the aim: up and down move the approach line, the dotted path shows where
 * it goes and how far it turns; the destination's arrow shows the turn wanted. Enter commits, and the pass is flown
 * in real time: hold space to burn along the path (the deeper in the well, the more each burn is worth). Heat,
 * radiation and ring zones are drawn round the body.
 */
public class FlybyScreen extends GameScreen {
	private static final int W = 360;
	private static final int H = 270;
	private static final int STEPS_PER_TICK = 8;

	private enum Phase { AIM, FLY, DONE }

	private final FlybyRules.Body body;
	private final boolean sampler;
	private final double targetTurn;
	private double aim;
	private Phase phase = Phase.AIM;
	private List<double[]> predicted = new ArrayList<>();
	private FlybyRules.Outcome preview;
	private double[] ship;
	private int step;
	private int fuel = FlybyRules.FUEL_STEPS;
	private boolean burning;
	private final List<Integer> toggles = new ArrayList<>();
	private final List<double[]> trail = new ArrayList<>();
	private FlybyRules.Outcome result;
	private final long[] stars;

	public FlybyScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.flyby.title",
				Component.translatable("body.intersolarsystem." + FlybyRules.Body.values()[Math.clamp(game.arg(0, 1), 0,
						FlybyRules.Body.values().length - 1)].id)),
				Component.translatable("screen.intersolarsystem.flyby.hint"));
		body = FlybyRules.Body.values()[Math.clamp(game.arg(0, 1), 0, FlybyRules.Body.values().length - 1)];
		sampler = game.arg(1, 0) == 1;
		targetTurn = FlybyRules.targetTurn(game.seed());
		aim = 4.0;
		Random r = new Random(game.seed());
		stars = new long[90];
		for (int i = 0; i < stars.length; i++) {
			stars[i] = r.nextLong();
		}
		predict();
	}

	@Override
	protected int panelWidth() {
		return W;
	}

	@Override
	protected int panelHeight() {
		return H;
	}

	private void predict() {
		predicted = new ArrayList<>();
		double[] s = FlybyRules.start(aim);
		for (int i = 0; i < FlybyRules.MAX_STEPS; i++) {
			FlybyRules.step(s, body, false);
			if (i % 6 == 0) {
				predicted.add(new double[] {s[0], s[1]});
			}
			if (Math.hypot(s[0], s[1]) < 1.0 || i > 100 && FlybyRules.outside(s)) {
				break;
			}
		}
		preview = FlybyRules.simulate(body, aim, new int[0]);
	}

	@Override
	protected void step() {
		if (phase == Phase.AIM) {
			double speed = down(InputConstants.KEY_LSHIFT) ? 0.005 : 0.03;
			if (down(InputConstants.KEY_UP) || down(InputConstants.KEY_W)) {
				aim = Math.min(FlybyRules.MAX_AIM, aim + speed);
				predict();
			} else if (down(InputConstants.KEY_DOWN) || down(InputConstants.KEY_S)) {
				aim = Math.max(FlybyRules.MIN_AIM, aim - speed);
				predict();
			}
			return;
		}
		if (phase != Phase.FLY) {
			return;
		}
		for (int i = 0; i < STEPS_PER_TICK; i++) {
			boolean want = down(InputConstants.KEY_SPACE) && fuel > 0;
			if (want != burning) {
				if (toggles.size() < 32) {
					toggles.add(step);
					burning = want;
				}
			}
			if (burning && fuel > 0) {
				fuel--;
			}
			FlybyRules.step(ship, body, burning && fuel >= 0);
			step++;
			double r = Math.hypot(ship[0], ship[1]);
			if (step % 4 == 0) {
				trail.add(new double[] {ship[0], ship[1], burning ? 1 : 0});
			}
			if (r < 1.0 || step > 100 && FlybyRules.outside(ship) || step >= FlybyRules.MAX_STEPS) {
				finish();
				return;
			}
		}
	}

	private void finish() {
		phase = Phase.DONE;
		int[] t = toggles.stream().mapToInt(Integer::intValue).toArray();
		result = FlybyRules.simulate(body, aim, t);
		List<Integer> values = new ArrayList<>();
		values.add((int) Math.round(aim * 10000));
		values.addAll(toggles);
		send(values);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation()) {
			if (phase == Phase.AIM) {
				phase = Phase.FLY;
				ship = FlybyRules.start(aim);
				return true;
			}
			if (phase == Phase.DONE) {
				onClose();
				return true;
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		if (phase == Phase.FLY) {
			return; // no leaving the pass halfway
		}
		if (phase == Phase.AIM) {
			// Closing before the pass gives it up: the window stays open for another go.
			super.onClose();
			return;
		}
		super.onClose();
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		int viewH = h - 40;
		ShipPanel.display(g, x, y, w, viewH);
		g.enableScissor(x, y, x + w, y + viewH);
		for (long s : stars) {
			int sx = x + (int) Math.floorMod(s, (long) w);
			int sy = y + (int) Math.floorMod(s >> 20, (long) viewH);
			int b = 0x40 + (int) Math.floorMod(s >> 40, 0x90L);
			g.fill(sx, sy, sx + 1, sy + 1, 0xFF000000 | b << 16 | b << 8 | b);
		}
		double scale = viewH / (2 * FlybyRules.HALF + 1.0);
		double cx = x + w / 2.0 + 30;
		double cy = y + viewH / 2.0;
		// Zones, then the body.
		if (body.radTo > 0) {
			for (double r = body.radFrom; r < body.radTo; r += 0.25) {
				GameScreen.ring(g, cx, cy, r * scale, 0x6046E07A, (int) (r * scale * 2.5));
			}
		}
		if (body.ringTo > 0) {
			for (double r = body.ringFrom; r < body.ringTo; r += 0.08) {
				GameScreen.ring(g, cx, cy, r * scale, 0x90CDBF8E, (int) (r * scale * 4));
			}
		}
		for (double r = 1.0; r < body.heat; r += 0.05) {
			GameScreen.ring(g, cx, cy, r * scale, 0xA0FF7A30, (int) (r * scale * 5));
		}
		if (body == FlybyRules.Body.SUN) {
			GameScreen.disc(g, cx, cy, scale * 1.35, 0x30FFB040);
		}
		GameScreen.sphere(g, cx, cy, scale, body.colour);
		// The destination: the direction the ship should leave in.
		double ta = Math.toRadians(-targetTurn);
		for (int i = 2; i < 18; i += 2) {
			double r0 = i * 0.5;
			int px = (int) (cx + Math.cos(ta) * r0 * scale);
			int py = (int) (cy - Math.sin(ta) * r0 * scale);
			g.fill(px, py, px + 2, py + 2, 0xFFF2B233);
		}
		int ax = (int) (cx + Math.cos(ta) * 8.6 * scale);
		int ay = (int) (cy - Math.sin(ta) * 8.6 * scale);
		g.text(font, Component.translatable("screen.intersolarsystem.flyby.target"), ax - 20, ay + 4, ShipPanel.WARN);
		// The predicted path (aiming) or the flown trail.
		if (phase == Phase.AIM) {
			for (int i = 0; i < predicted.size(); i++) {
				double[] p = predicted.get(i);
				if (i % 2 == 0) {
					int px = (int) (cx + p[0] * scale);
					int py = (int) (cy - p[1] * scale);
					g.fill(px, py, px + 1, py + 1, 0xFF8FD0FF);
				}
			}
			int sx = (int) (cx - FlybyRules.HALF * scale);
			int sy = (int) (cy - aim * scale);
			g.fill(sx - 3, sy - 1, sx + 3, sy + 2, 0xFFFFFFFF);
		} else {
			for (double[] p : trail) {
				int px = (int) (cx + p[0] * scale);
				int py = (int) (cy - p[1] * scale);
				g.fill(px, py, px + 1, py + 1, p[2] > 0 ? 0xFFFF9A3C : 0xFF8FD0FF);
			}
			if (ship != null) {
				int px = (int) (cx + ship[0] * scale);
				int py = (int) (cy - ship[1] * scale);
				g.fill(px - 2, py - 2, px + 3, py + 3, 0xFFFFFFFF);
				if (burning && fuel > 0) {
					double v = Math.hypot(ship[2], ship[3]);
					int fx = (int) (px - ship[2] / v * 6);
					int fy = (int) (py + ship[3] / v * 6);
					GameScreen.line(g, px, py, fx, fy, 0xFFFF7A30);
				}
			}
		}
		g.disableScissor();
		// Readouts.
		int ty = y + viewH + 4;
		if (phase == Phase.AIM) {
			int tone = preview.crashed() ? ShipPanel.BAD : Math.abs(preview.turn() - targetTurn) < 6 ? ShipPanel.GOOD
					: ShipPanel.TEXT;
			g.text(font, Component.translatable("screen.intersolarsystem.flyby.aim", String.format("%.2f",
					preview.periapsis()), Math.round(preview.turn()), Math.round(targetTurn)), x, ty, tone);
			g.text(font, Component.translatable(preview.crashed() ? "screen.intersolarsystem.flyby.crash_warning"
					: hazardKey(preview)), x, ty + 11, preview.crashed() || !hazardKey(preview).endsWith("clear")
					? ShipPanel.WARN : ShipPanel.HINT);
			g.text(font, Component.translatable("screen.intersolarsystem.flyby.keys_aim"), x, ty + 22, ShipPanel.HINT);
		} else if (phase == Phase.FLY) {
			g.text(font, Component.translatable("screen.intersolarsystem.flyby.flying",
					String.format("%.2f", Math.hypot(ship[0], ship[1])),
					String.format("%.2f", Math.hypot(ship[2], ship[3]))), x, ty, ShipPanel.TEXT);
			g.fill(x, ty + 12, x + 120, ty + 18, 0xFF1A1D20);
			g.fill(x, ty + 12, x + 120 * fuel / FlybyRules.FUEL_STEPS, ty + 18, 0xFFFF9A3C);
			g.text(font, Component.translatable("screen.intersolarsystem.flyby.keys_fly"), x + 128, ty + 11,
					ShipPanel.HINT);
		} else if (result != null) {
			double saving = FlybyRules.saving(body, result, targetTurn);
			g.text(font, Component.translatable(result.crashed() ? "screen.intersolarsystem.flyby.crashed"
					: "screen.intersolarsystem.flyby.done", String.format("%.2f", result.periapsis()),
					Math.round(result.turn()), Math.round(targetTurn), Math.round(result.burnEfficiency() * 100),
					Math.round(saving * 100)), x, ty, result.crashed() ? ShipPanel.BAD : saving > 0.15 ? ShipPanel.GOOD
					: ShipPanel.WARN);
			if (body == FlybyRules.Body.SUN) {
				g.text(font, Component.translatable(sampler ? "screen.intersolarsystem.flyby.sampler"
						: "screen.intersolarsystem.flyby.no_sampler"), x, ty + 11, ShipPanel.HINT);
			}
			g.text(font, Component.translatable("screen.intersolarsystem.flyby.close"), x, ty + 22, ShipPanel.HINT);
		}
	}

	private String hazardKey(FlybyRules.Outcome o) {
		if (o.heat() > 0) {
			return body == FlybyRules.Body.SUN ? "screen.intersolarsystem.flyby.hazard_corona"
					: "screen.intersolarsystem.flyby.hazard_heat";
		}
		if (o.ring() > 0) {
			return "screen.intersolarsystem.flyby.hazard_ring";
		}
		if (o.rad() > 0) {
			return "screen.intersolarsystem.flyby.hazard_rad";
		}
		return "screen.intersolarsystem.flyby.hazard_clear";
	}
}
