package hu.kriwdi.intersolarsystem.client.game;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.science.VentRules;

/**
 * The vent drone, first person: a ray-cast view down the ducts (riveted walls, a grated floor, the drone's headlamp
 * falling off into the dark), the crawlers as sprites that come for the drone when they sense it. W/S (or up/down)
 * drive, A/D (or left/right) turn, space fires the stun bolt. Every crawler down, back to the panel: the drone climbs
 * out. The battery drains as it drives and fires; three hits and it is lost.
 */
public class VentDroneScreen extends GameScreen {
	private static final int W = 320;
	private static final int H = 228;
	private static final int VIEW_W = 300;
	private static final int VIEW_H = 150;
	private static final int COLUMN = 2;
	private static final double FOV = Math.toRadians(70);
	private static final double SPEED = 0.055;
	private static final double TURN = 0.075;
	private static final int FIRE_COOLDOWN = 8;
	private static final int FIRE_COST = 25;

	private static final class Crawler {
		double x;
		double y;
		final double homeX;
		final double homeY;
		boolean dead;
		int stun;
		int deathTicks;

		Crawler(double x, double y) {
			this.x = x;
			this.y = y;
			this.homeX = x;
			this.homeY = y;
		}
	}

	private final int[][] maze;
	private final List<Crawler> crawlers = new ArrayList<>();
	private final boolean[][] seen;
	private double px = 1.5;
	private double py = 1.5;
	private double angle;
	private int battery = VentRules.BATTERY;
	private int armour = VentRules.ARMOUR;
	private int cooldown;
	private int flash;
	private int hurt;
	private int killed;
	private boolean done;
	private boolean out;
	private boolean flat;
	private final double[] depth = new double[VIEW_W / COLUMN];

	public VentDroneScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.vent.title"),
				Component.translatable("screen.intersolarsystem.vent.hint"));
		maze = VentRules.maze(game.seed());
		seen = new boolean[VentRules.SIZE][VentRules.SIZE];
		for (int[] n : VentRules.nests(game.seed(), game.arg(1, 4))) {
			crawlers.add(new Crawler(n[0] + 0.5, n[1] + 0.5));
		}
		angle = maze[1][2] == 0 ? 0 : Math.PI / 2;
	}

	@Override
	protected int panelWidth() {
		return W;
	}

	@Override
	protected int panelHeight() {
		return H;
	}

	private boolean wall(double x, double y) {
		int cx = (int) Math.floor(x);
		int cy = (int) Math.floor(y);
		return cx < 0 || cy < 0 || cx >= VentRules.SIZE || cy >= VentRules.SIZE || maze[cy][cx] == VentRules.WALL;
	}

	private void move(double dx, double dy) {
		double r = 0.22;
		if (!wall(px + dx + Math.signum(dx) * r, py)) {
			px += dx;
		}
		if (!wall(px, py + dy + Math.signum(dy) * r)) {
			py += dy;
		}
	}

	@Override
	protected void step() {
		if (done) {
			return;
		}
		seen[(int) py][(int) px] = true;
		boolean moving = false;
		if (down(InputConstants.KEY_W) || down(InputConstants.KEY_UP)) {
			move(Math.cos(angle) * SPEED, Math.sin(angle) * SPEED);
			moving = true;
		}
		if (down(InputConstants.KEY_S) || down(InputConstants.KEY_DOWN)) {
			move(-Math.cos(angle) * SPEED * 0.6, -Math.sin(angle) * SPEED * 0.6);
			moving = true;
		}
		if (down(InputConstants.KEY_A) || down(InputConstants.KEY_LEFT)) {
			angle -= TURN;
		}
		if (down(InputConstants.KEY_D) || down(InputConstants.KEY_RIGHT)) {
			angle += TURN;
		}
		battery -= moving ? 1 : 0;
		if (ticks % 3 == 0) {
			battery--;
		}
		if (cooldown > 0) {
			cooldown--;
		}
		if (flash > 0) {
			flash--;
		}
		if (hurt > 0) {
			hurt--;
		}
		if (down(InputConstants.KEY_SPACE) && cooldown == 0 && battery > FIRE_COST) {
			fire();
		}
		crawl();
		if (killed == crawlers.size() && (int) px == 1 && (int) py == 1) {
			out = true;
			end();
		}
		if (battery <= 0 || armour <= 0) {
			flat = battery <= 0;
			battery = Math.max(0, battery);
			armour = flat ? 0 : armour;
			end();
		}
	}

	private void end() {
		if (!done) {
			done = true;
			send(List.of(killed, out ? 1 : 0, armour));
		}
	}

	/** For the client game test: the drone two ducts from the first crawler, facing it. */
	public void faceCrawlerForTest() {
		Crawler c = crawlers.get(0);
		int[][] d = VentRules.distances(maze, (int) c.x, (int) c.y);
		for (int y = 1; y < VentRules.SIZE - 1; y++) {
			for (int x = 1; x < VentRules.SIZE - 1; x++) {
				if (d[y][x] == 2 && ((int) c.x == x || (int) c.y == y)) {
					px = x + 0.5;
					py = y + 0.5;
					angle = Math.atan2(c.y - py, c.x - px);
					return;
				}
			}
		}
	}

	/** The stun bolt: the first crawler near the line of fire, nearer than the wall. */
	private void fire() {
		cooldown = FIRE_COOLDOWN;
		flash = 3;
		battery -= FIRE_COST;
		double wallDist = cast(angle)[0];
		Crawler best = null;
		double bestD = wallDist;
		for (Crawler c : crawlers) {
			if (c.dead) {
				continue;
			}
			double dx = c.x - px;
			double dy = c.y - py;
			double along = dx * Math.cos(angle) + dy * Math.sin(angle);
			double across = Math.abs(-dx * Math.sin(angle) + dy * Math.cos(angle));
			if (along > 0 && along < bestD && across < 0.3) {
				best = c;
				bestD = along;
			}
		}
		if (best != null) {
			best.dead = true;
			best.deathTicks = 12;
			killed++;
		}
	}

	/** The crawlers sense the drone within a few ducts and come for it along the maze. */
	private void crawl() {
		int[][] dist = VentRules.distances(maze, Math.clamp((int) px, 1, VentRules.SIZE - 2),
				Math.clamp((int) py, 1, VentRules.SIZE - 2));
		for (Crawler c : crawlers) {
			if (c.dead) {
				if (c.deathTicks > 0) {
					c.deathTicks--;
				}
				continue;
			}
			if (c.stun > 0) {
				c.stun--;
				continue;
			}
			int cx = (int) c.x;
			int cy = (int) c.y;
			int d = dist[cy][cx];
			if (d < 0 || d > 6) {
				continue;
			}
			double tx = px;
			double ty = py;
			if (d > 0) {
				// The neighbouring cell one step nearer.
				for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					int nx = cx + n[0];
					int ny = cy + n[1];
					if (dist[ny][nx] == d - 1) {
						tx = nx + 0.5;
						ty = ny + 0.5;
						break;
					}
				}
			}
			double dx = tx - c.x;
			double dy = ty - c.y;
			double len = Math.hypot(dx, dy);
			double speed = 0.032 + 0.004 * game.arg(0, 0);
			if (len > 0.001) {
				c.x += dx / len * Math.min(speed, len);
				c.y += dy / len * Math.min(speed, len);
			}
			if (Math.hypot(c.x - px, c.y - py) < 0.38) {
				armour--;
				hurt = 10;
				c.stun = 50;
				c.x = c.homeX;
				c.y = c.homeY;
			}
		}
	}

	/** DDA ray: distance to the wall, which side was hit (0: x, 1: y), and where along the wall (0..1). */
	private double[] cast(double a) {
		double dx = Math.cos(a);
		double dy = Math.sin(a);
		int mx = (int) px;
		int my = (int) py;
		double ddx = Math.abs(1 / (dx == 0 ? 1e-9 : dx));
		double ddy = Math.abs(1 / (dy == 0 ? 1e-9 : dy));
		int sx = dx < 0 ? -1 : 1;
		int sy = dy < 0 ? -1 : 1;
		double tx = (dx < 0 ? px - mx : mx + 1 - px) * ddx;
		double ty = (dy < 0 ? py - my : my + 1 - py) * ddy;
		int side = 0;
		for (int i = 0; i < 64; i++) {
			if (tx < ty) {
				tx += ddx;
				mx += sx;
				side = 0;
			} else {
				ty += ddy;
				my += sy;
				side = 1;
			}
			if (mx < 0 || my < 0 || mx >= VentRules.SIZE || my >= VentRules.SIZE || maze[my][mx] == VentRules.WALL) {
				break;
			}
		}
		double d = side == 0 ? tx - ddx : ty - ddy;
		double hit = side == 0 ? py + d * dy : px + d * dx;
		return new double[] {d, side, hit - Math.floor(hit)};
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
		end();
		super.onClose();
	}

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		int vx = x + (w - VIEW_W) / 2;
		int vy = y;
		int half = VIEW_H / 2;
		// Ceiling and grated floor, darker away from the lamp.
		for (int r = 0; r < half; r++) {
			float f = (float) r / half;
			g.fill(vx, vy + r, vx + VIEW_W, vy + r + 1, GameScreen.shade(0xFF20262C, 0.35F + 0.25F * (1 - f)));
			int floorRow = vy + VIEW_H - 1 - r;
			int c = GameScreen.shade(r % 4 == 0 ? 0xFF3A4046 : 0xFF2A3036, 0.3F + 0.7F * (1 - f));
			g.fill(vx, floorRow, vx + VIEW_W, floorRow + 1, c);
		}
		int cols = VIEW_W / COLUMN;
		for (int i = 0; i < cols; i++) {
			double a = angle - FOV / 2 + FOV * (i + 0.5) / cols;
			double[] hit = cast(a);
			double d = Math.max(0.05, hit[0] * Math.cos(a - angle));
			depth[i] = d;
			int lineH = (int) Math.min(VIEW_H * 3, VIEW_H / d * 0.9);
			int top = vy + half - lineH / 2;
			float light = (float) Math.clamp(1.25 / (0.6 + d * 0.55), 0.06, 1.0) * (hit[1] == 1 ? 0.8F : 1.0F);
			int base = 0xFF8D959C;
			double u = hit[2];
			if (Math.abs(u - 0.5) > 0.44) {
				base = 0xFF5C646B; // panel seams
			} else if ((int) (u * 8) % 4 == 0 && ((int) (u * 64) % 8 == 0)) {
				base = 0xFFC8CDD0; // rivets
			}
			int col = GameScreen.shade(base, light);
			int sx = vx + i * COLUMN;
			g.fill(sx, Math.max(vy, top), sx + COLUMN, Math.min(vy + VIEW_H, top + lineH), col);
			// A rust streak low on the wall.
			int streak = top + lineH * 3 / 4;
			if ((int) (u * 5) % 3 == 1 && streak > vy && streak < vy + VIEW_H) {
				g.fill(sx, streak, sx + COLUMN, Math.min(vy + VIEW_H, streak + Math.max(1, lineH / 12)),
						GameScreen.shade(0xFF7A4A2A, light));
			}
		}
		// The panel's light at the entrance (cell 1, 1): a green glow on the floor there.
		drawSprite(g, vx, vy, 1.5, 1.5, 0.25, 0xFF5DFA98, true);
		// The crawlers, far to near.
		List<Crawler> order = new ArrayList<>(crawlers);
		order.sort((p, q) -> Double.compare(Math.hypot(q.x - px, q.y - py), Math.hypot(p.x - px, p.y - py)));
		for (Crawler c : order) {
			if (c.dead && c.deathTicks <= 0) {
				continue;
			}
			drawSprite(g, vx, vy, c.x, c.y, c.dead ? 0.3 : 0.55, c.dead ? 0xFF6A2A8A : 0xFF3A1E4A, false);
		}
		// Crosshair, muzzle flash, hurt tint.
		int cx = vx + VIEW_W / 2;
		int cy = vy + half;
		g.fill(cx - 4, cy, cx - 1, cy + 1, 0xC0FFFFFF);
		g.fill(cx + 2, cy, cx + 5, cy + 1, 0xC0FFFFFF);
		g.fill(cx, cy - 4, cx + 1, cy - 1, 0xC0FFFFFF);
		g.fill(cx, cy + 2, cx + 1, cy + 5, 0xC0FFFFFF);
		if (flash > 0) {
			disc(g, cx, vy + VIEW_H - 8, 10 + flash * 3, 0x90A0E8FF);
		}
		if (hurt > 0) {
			g.fill(vx, vy, vx + VIEW_W, vy + VIEW_H, (hurt * 12) << 24 | 0xFF2020);
		}
		g.fill(vx - 1, vy - 1, vx + VIEW_W + 1, vy, 0xFF3A4048);
		g.fill(vx - 1, vy + VIEW_H, vx + VIEW_W + 1, vy + VIEW_H + 1, 0xFF3A4048);
		drawMap(g, vx + VIEW_W - 54, vy + 4);
		// The readouts.
		int ty = vy + VIEW_H + 6;
		g.fill(x, ty, x + 120, ty + 6, 0xFF1A1D20);
		g.fill(x, ty, x + 120 * Math.max(0, battery) / VentRules.BATTERY, ty + 6,
				battery < VentRules.BATTERY / 5 ? ShipPanel.BAD : 0xFF5DB8FA);
		for (int i = 0; i < VentRules.ARMOUR; i++) {
			g.fill(x + 130 + i * 10, ty, x + 137 + i * 10, ty + 6, i < armour ? ShipPanel.GOOD : 0xFF3A2020);
		}
		g.text(font, Component.translatable("screen.intersolarsystem.vent.status", killed, crawlers.size()), x + 170,
				ty - 1, ShipPanel.TEXT);
		Component line;
		if (done) {
			line = Component.translatable(out ? "screen.intersolarsystem.vent.out"
					: flat ? "screen.intersolarsystem.vent.aborted" : "screen.intersolarsystem.vent.lost");
		} else if (killed == crawlers.size()) {
			line = Component.translatable("screen.intersolarsystem.vent.return");
		} else {
			line = Component.translatable("screen.intersolarsystem.vent.keys");
		}
		g.text(font, line, x, ty + 12, done ? (out ? ShipPanel.GOOD : ShipPanel.BAD)
				: killed == crawlers.size() ? ShipPanel.WARN : ShipPanel.HINT);
	}

	/** A billboard at (sx, sy), clipped by the walls in front of it. */
	private void drawSprite(GuiGraphicsExtractor g, int vx, int vy, double sx, double sy, double size, int colour,
			boolean floorGlow) {
		double dx = sx - px;
		double dy = sy - py;
		double dist = Math.hypot(dx, dy);
		double rel = Math.atan2(dy, dx) - angle;
		while (rel > Math.PI) {
			rel -= Math.PI * 2;
		}
		while (rel < -Math.PI) {
			rel += Math.PI * 2;
		}
		if (Math.abs(rel) > FOV / 2 + 0.3 || dist < 0.15) {
			return;
		}
		double perp = dist * Math.cos(rel);
		int screenX = vx + (int) ((rel / FOV + 0.5) * VIEW_W);
		int sizePx = (int) (VIEW_H / perp * size);
		int half = VIEW_H / 2;
		int bottom = vy + half + (int) (VIEW_H / perp * 0.45);
		float light = (float) Math.clamp(1.4 / (0.6 + perp * 0.55), 0.1, 1.0);
		for (int cx = screenX - sizePx / 2; cx < screenX + sizePx / 2; cx++) {
			int col = (cx - vx) / COLUMN;
			if (col < 0 || col >= depth.length || depth[col] < perp) {
				continue;
			}
			double u = (cx - (screenX - sizePx / 2)) / (double) Math.max(1, sizePx);
			if (floorGlow) {
				int glowH = Math.max(1, sizePx / 6);
				g.fill(cx, bottom - glowH, cx + 1, bottom, 0x8000FF88 & 0x80FFFFFF | 0x60000000);
				continue;
			}
			// The crawler: a hunched body, legs, two glowing eyes.
			double body = Math.sqrt(Math.max(0, 1 - Math.pow((u - 0.5) * 2, 2)));
			int bh = (int) (sizePx * 0.55 * body);
			int top = bottom - (int) (sizePx * 0.25) - bh;
			g.fill(cx, top, cx + 1, bottom - (int) (sizePx * 0.25), GameScreen.shade(colour, light));
			if ((int) (u * 8 + ticks / 3) % 2 == 0 && u > 0.1 && u < 0.9) {
				g.fill(cx, bottom - (int) (sizePx * 0.25), cx + 1, bottom, GameScreen.shade(0xFF24122E, light));
			}
			if ((u > 0.3 && u < 0.4) || (u > 0.6 && u < 0.7)) {
				int ey = top + bh / 3;
				g.fill(cx, ey, cx + 1, ey + Math.max(1, sizePx / 14), 0xFFFFD24A);
			}
		}
	}

	/** The ducts mapped so far, the drone, the panel. */
	private void drawMap(GuiGraphicsExtractor g, int mx, int my) {
		int c = 4;
		g.fill(mx - 1, my - 1, mx + VentRules.SIZE * c + 1, my + VentRules.SIZE * c + 1, 0x90000000);
		for (int y = 0; y < VentRules.SIZE; y++) {
			for (int x = 0; x < VentRules.SIZE; x++) {
				if (maze[y][x] == 0 && seen[y][x]) {
					g.fill(mx + x * c, my + y * c, mx + x * c + c, my + y * c + c, 0xA0607080);
				}
			}
		}
		g.fill(mx + c, my + c, mx + 2 * c, my + 2 * c, 0xFF5DFA98);
		int dx = mx + (int) (px * c);
		int dy = my + (int) (py * c);
		g.fill(dx - 1, dy - 1, dx + 1, dy + 1, 0xFFFFFFFF);
	}
}
