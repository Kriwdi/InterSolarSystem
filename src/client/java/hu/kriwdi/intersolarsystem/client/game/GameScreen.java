package hu.kriwdi.intersolarsystem.client.game;

import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;

/**
 * Base of the played screens ({@link Minigames}): a ship panel with a title and a hint, a display area the game draws
 * in, held keys, a fixed 20-per-second game clock (the screen's tick), and sending the answer once.
 */
public abstract class GameScreen extends Screen {
	protected final Minigames.Open game;
	private final Component hint;
	private boolean sent;
	protected int ticks;
	/** Keys held now (by key code). */
	protected final java.util.Set<Integer> held = new java.util.HashSet<>();

	/** The screen on show (for the client game test). */
	public static GameScreen current;

	protected GameScreen(Minigames.Open game, Component title, Component hint) {
		super(title);
		this.game = game;
		this.hint = hint;
	}

	protected abstract int panelWidth();

	protected abstract int panelHeight();

	/** Draws the game inside the panel (below the header). */
	protected abstract void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial);

	/** One step of the game clock. */
	protected void step() {
	}

	protected int left() {
		return (width - panelWidth()) / 2;
	}

	protected int top() {
		return Math.max(0, (height - panelHeight()) / 2);
	}

	@Override
	protected void init() {
		current = this;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		ticks++;
		step();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		held.add(event.key());
		return super.keyPressed(event);
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		held.remove(event.key());
		return super.keyReleased(event);
	}

	protected boolean down(int key) {
		return held.contains(key);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		int l = left();
		int t = top();
		ShipPanel.panel(g, font, l, t, panelWidth(), panelHeight(), title, hint);
		draw(g, l + 8, t + 38, panelWidth() - 16, panelHeight() - 46, partial);
	}

	protected boolean sent() {
		return sent;
	}

	/** Sends the game's answer (once). */
	protected void send(List<Integer> values) {
		if (sent) {
			return;
		}
		sent = true;
		ClientPlayNetworking.send(new Minigames.Result(game.token(), List.copyOf(values)));
	}

	@Override
	public void removed() {
		super.removed();
		if (current == this) {
			current = null;
		}
	}

	/** A filled disc (row by row). */
	public static void disc(GuiGraphicsExtractor g, double cx, double cy, double r, int colour) {
		int r0 = (int) Math.ceil(r);
		for (int dy = -r0; dy <= r0; dy++) {
			double half = Math.sqrt(Math.max(0, r * r - dy * dy));
			if (half <= 0) {
				continue;
			}
			g.fill((int) Math.round(cx - half), (int) Math.round(cy + dy), (int) Math.round(cx + half),
					(int) Math.round(cy + dy) + 1, colour);
		}
	}

	/** A ring (annulus) drawn as dots, for zones. */
	public static void ring(GuiGraphicsExtractor g, double cx, double cy, double r, int colour, int dots) {
		for (int i = 0; i < dots; i++) {
			double a = i * Math.PI * 2 / dots;
			int x = (int) Math.round(cx + Math.cos(a) * r);
			int y = (int) Math.round(cy + Math.sin(a) * r);
			g.fill(x, y, x + 1, y + 1, colour);
		}
	}

	/** A shaded sphere: a disc lit from the upper left. */
	public static void sphere(GuiGraphicsExtractor g, double cx, double cy, double r, int colour) {
		int r0 = (int) Math.ceil(r);
		for (int dy = -r0; dy <= r0; dy++) {
			for (int dx = -r0; dx <= r0; dx++) {
				double d = (dx * dx + dy * dy) / (r * r);
				if (d > 1) {
					continue;
				}
				float light = (float) (1.15 - 0.35 * ((dx + dy) / (2 * r) + 0.5) - 0.25 * d);
				g.fill((int) cx + dx, (int) cy + dy, (int) cx + dx + 1, (int) cy + dy + 1, shade(colour, light));
			}
		}
	}

	public static int shade(int argb, float f) {
		int r = Math.min(255, Math.max(0, (int) ((argb >> 16 & 0xFF) * f)));
		int gr = Math.min(255, Math.max(0, (int) ((argb >> 8 & 0xFF) * f)));
		int b = Math.min(255, Math.max(0, (int) ((argb & 0xFF) * f)));
		return (argb & 0xFF000000) | r << 16 | gr << 8 | b;
	}

	/** A line of single pixels (Bresenham). */
	public static void line(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int colour) {
		int dx = Math.abs(x1 - x0);
		int dy = -Math.abs(y1 - y0);
		int sx = x0 < x1 ? 1 : -1;
		int sy = y0 < y1 ? 1 : -1;
		int err = dx + dy;
		for (int guard = 0; guard < 2000; guard++) {
			g.fill(x0, y0, x0 + 1, y0 + 1, colour);
			if (x0 == x1 && y0 == y1) {
				break;
			}
			int e2 = 2 * err;
			if (e2 >= dy) {
				err += dy;
				x0 += sx;
			}
			if (e2 <= dx) {
				err += dx;
				y0 += sy;
			}
		}
	}
}
