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

/**
 * Burokfoltozó (hull patcher), an arcade cartridge: micrometeoroids pepper a hull section. Every hole leaks, and a
 * hole left alone tears wider (a wide tear takes two patches). Click a hole (or steer with the arrows and press
 * space) to slap a patch on. Pressure falls with every open hole and creeps back when the hull is whole; at zero the
 * section is lost. The storm thickens.
 */
public class HullPatcherScreen extends GameScreen {
	private static final int W = 320;
	private static final int H = 236;
	private static final int COLS = 8;
	private static final int ROWS = 5;
	private static final int CELL = 30;

	private final Random random;
	private final int[][] hole = new int[ROWS][COLS];
	private final int[][] age = new int[ROWS][COLS];
	private final int[][] patched = new int[ROWS][COLS];
	private final int best;
	private double pressure = 100.0;
	private int patches;
	private int cursorX = COLS / 2;
	private int cursorY = ROWS / 2;
	private boolean over;
	private int streak;
	private int shake;

	public HullPatcherScreen(Minigames.Open game) {
		super(game, Component.translatable("arcade.intersolarsystem.game.hull_patcher"),
				Component.translatable("screen.intersolarsystem.arcade.hull.hint"));
		random = new Random(game.seed());
		best = game.arg(0, 0);
		// The first strikes are already in when the shift starts.
		hole[1 + random.nextInt(3)][random.nextInt(COLS)] = 1;
		hole[random.nextInt(ROWS)][random.nextInt(COLS)] = 2;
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
		return patches * 10 + ticks / 20 * 2 + streak;
	}

	private int gridX() {
		return left() + 8 + (W - 16 - COLS * CELL) / 2;
	}

	private int gridY() {
		return top() + 38;
	}

	@Override
	protected void step() {
		if (over) {
			return;
		}
		double rate = 0.025 + ticks / 20.0 * 0.0012;
		if (random.nextDouble() < rate) {
			int x = random.nextInt(COLS);
			int y = random.nextInt(ROWS);
			if (hole[y][x] == 0) {
				hole[y][x] = 1;
				age[y][x] = 0;
				shake = 4;
			}
		}
		int open = 0;
		for (int y = 0; y < ROWS; y++) {
			for (int x = 0; x < COLS; x++) {
				if (patched[y][x] > 0) {
					patched[y][x]--;
				}
				if (hole[y][x] > 0) {
					age[y][x]++;
					if (age[y][x] > 90 && hole[y][x] < 3) {
						hole[y][x]++;
						age[y][x] = 0;
					}
					open += hole[y][x];
				}
			}
		}
		pressure += open == 0 ? 0.08 : -open * 0.045;
		pressure = Math.min(100.0, pressure);
		if (shake > 0) {
			shake--;
		}
		if (pressure <= 0) {
			pressure = 0;
			over = true;
			send(List.of(score()));
		}
	}

	private void patch(int x, int y) {
		if (over || x < 0 || y < 0 || x >= COLS || y >= ROWS) {
			return;
		}
		if (hole[y][x] > 0) {
			// A wide tear (3) takes two patches: it drops to a crack first.
			hole[y][x] = hole[y][x] == 3 ? 1 : 0;
			age[y][x] = 0;
			patched[y][x] = 30;
			patches++;
			streak++;
		} else {
			streak = 0;
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int x = (int) Math.floor((event.x() - gridX()) / CELL);
		int y = (int) Math.floor((event.y() - gridY()) / CELL);
		if (x >= 0 && y >= 0 && x < COLS && y < ROWS) {
			cursorX = x;
			cursorY = y;
			patch(x, y);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (over) {
			if (event.isConfirmation()) {
				onClose();
				return true;
			}
			return super.keyPressed(event);
		}
		switch (event.key()) {
			case InputConstants.KEY_LEFT, InputConstants.KEY_A -> cursorX = Math.max(0, cursorX - 1);
			case InputConstants.KEY_RIGHT, InputConstants.KEY_D -> cursorX = Math.min(COLS - 1, cursorX + 1);
			case InputConstants.KEY_UP, InputConstants.KEY_W -> cursorY = Math.max(0, cursorY - 1);
			case InputConstants.KEY_DOWN, InputConstants.KEY_S -> cursorY = Math.min(ROWS - 1, cursorY + 1);
			case InputConstants.KEY_SPACE -> patch(cursorX, cursorY);
			default -> {
				return super.keyPressed(event);
			}
		}
		return true;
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
		int gx = gridX() + (shake > 0 ? (ticks % 2 == 0 ? 1 : -1) : 0);
		int gy = gridY();
		for (int y = 0; y < ROWS; y++) {
			for (int x = 0; x < COLS; x++) {
				int cx = gx + x * CELL;
				int cy = gy + y * CELL;
				int plate = (x + y) % 2 == 0 ? 0xFF8D959C : 0xFF858D94;
				g.fill(cx, cy, cx + CELL, cy + CELL, plate);
				g.fill(cx, cy, cx + CELL, cy + 1, 0xFFA8B0B6);
				g.fill(cx, cy + CELL - 1, cx + CELL, cy + CELL, 0xFF5C646B);
				g.fill(cx + 2, cy + 2, cx + 3, cy + 3, 0xFFC8CDD0);
				g.fill(cx + CELL - 3, cy + 2, cx + CELL - 2, cy + 3, 0xFFC8CDD0);
				g.fill(cx + 2, cy + CELL - 3, cx + 3, cy + CELL - 2, 0xFFC8CDD0);
				g.fill(cx + CELL - 3, cy + CELL - 3, cx + CELL - 2, cy + CELL - 2, 0xFFC8CDD0);
				int mx = cx + CELL / 2;
				int my = cy + CELL / 2;
				if (hole[y][x] > 0) {
					double r = 2.5 + hole[y][x] * 2.8;
					disc(g, mx, my, r + 1.5, 0xFF3A2A20);
					disc(g, mx, my, r, 0xFF020306);
					// Air venting: frost streaks out of the hole.
					int len = 4 + hole[y][x] * 3 + ticks % 3;
					g.fill(mx - 1, my - (int) r - len, mx + 1, my - (int) r, 0x80D8F0FF);
					if (hole[y][x] == 3) {
						line(g, mx - (int) r, my, mx - (int) r - 6, my + 4, 0xFF020306);
						line(g, mx + (int) r, my - 2, mx + (int) r + 7, my - 6, 0xFF020306);
					}
					if ((ticks / 5) % 2 == 0) {
						ring(g, mx, my, r + 3, 0xFFFF5A3C, 10);
					}
				} else if (patched[y][x] > 0) {
					g.fill(mx - 6, my - 6, mx + 6, my + 6, 0xFFD9A521);
					g.fill(mx - 5, my - 5, mx + 5, my + 5, 0xFFE8C24A);
				}
			}
		}
		// Cursor.
		int ccx = gx + cursorX * CELL;
		int ccy = gy + cursorY * CELL;
		g.fill(ccx, ccy, ccx + CELL, ccy + 1, 0xFF5DFA98);
		g.fill(ccx, ccy + CELL - 1, ccx + CELL, ccy + CELL, 0xFF5DFA98);
		g.fill(ccx, ccy, ccx + 1, ccy + CELL, 0xFF5DFA98);
		g.fill(ccx + CELL - 1, ccy, ccx + CELL, ccy + CELL, 0xFF5DFA98);
		// Pressure and the score.
		int ty = gy + ROWS * CELL + 6;
		g.fill(px, ty, px + 120, ty + 6, 0xFF1A1D20);
		g.fill(px, ty, px + (int) (120 * pressure / 100.0), ty + 6, pressure < 30 ? ShipPanel.BAD
				: pressure < 60 ? ShipPanel.WARN : ShipPanel.GOOD);
		g.text(font, Component.translatable("screen.intersolarsystem.arcade.hull.status", score(), patches,
				(int) pressure), px + 126, ty - 1, ShipPanel.TEXT);
		Component line = over ? Component.translatable("screen.intersolarsystem.arcade.over.breach", score())
				: Component.translatable("screen.intersolarsystem.arcade.hull.keys", best);
		g.text(font, line, px, ty + 12, over ? (score() > best ? ShipPanel.GOOD : ShipPanel.WARN) : ShipPanel.HINT);
	}
}
