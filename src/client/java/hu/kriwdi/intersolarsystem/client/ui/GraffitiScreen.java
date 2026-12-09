package hu.kriwdi.intersolarsystem.client.ui;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.content.Graffiti;
import hu.kriwdi.intersolarsystem.content.GraffitiBlockEntity;

/**
 * The spray can's drawing panel: a {@value GraffitiBlockEntity#SIZE}-pixel square canvas, the fifteen colours and
 * the bare wall (eraser), three brush sizes. Left button paints, right button erases; Spray sends the picture.
 */
public class GraffitiScreen extends Screen {
	private static final int N = GraffitiBlockEntity.SIZE;
	private static final int SWATCH = 14;
	/** Tests: the screen open now. */
	public static GraffitiScreen current;

	private final Graffiti.Open target;
	private final byte[] pixels = new byte[N * N];
	private int colour = 4;
	private int brush = 1;
	private int cell;
	private int painting = -1;

	public GraffitiScreen(Graffiti.Open target) {
		super(Component.translatable("screen.intersolarsystem.graffiti"));
		this.target = target;
		String art = target.art();
		for (int i = 0; i < pixels.length && i < art.length(); i++) {
			pixels[i] = (byte) Math.max(0, Character.digit(art.charAt(i), 16));
		}
		current = this;
	}

	@Override
	protected void init() {
		cell = Math.clamp((height - 100) / N, 3, 9);
	}

	private int canvasSize() {
		return N * cell;
	}

	private int panelWidth() {
		return canvasSize() + 20 + 2 * SWATCH + 16;
	}

	private int panelHeight() {
		return canvasSize() + 40 + 34;
	}

	private int left() {
		return (width - panelWidth()) / 2;
	}

	private int top() {
		return (height - panelHeight()) / 2;
	}

	private int canvasX() {
		return left() + 10;
	}

	private int canvasY() {
		return top() + 36;
	}

	private int paletteX() {
		return canvasX() + canvasSize() + 10;
	}

	private static final String[] BUTTONS = {"brush", "clear", "cancel", "spray"};

	private int[] buttonAt(int i) {
		int w = (panelWidth() - 20 - 3 * 4) / 4;
		return new int[] {left() + 10 + i * (w + 4), top() + panelHeight() - 26, w};
	}

	/** The picture as the server stores it. */
	public String art() {
		StringBuilder sb = new StringBuilder(pixels.length);
		for (byte p : pixels) {
			sb.append(Character.forDigit(p & 15, 16));
		}
		return sb.toString();
	}

	/** Tests: paints one pixel. */
	public void dab(int x, int y, int c) {
		if (x >= 0 && y >= 0 && x < N && y < N) {
			pixels[y * N + x] = (byte) c;
		}
	}

	private void paintAt(double mx, double my, int c) {
		int px = (int) Math.floor((mx - canvasX()) / cell);
		int py = (int) Math.floor((my - canvasY()) / cell);
		int r = brush - 1;
		for (int dx = -r; dx <= r; dx++) {
			for (int dy = -r; dy <= r; dy++) {
				if (dx * dx + dy * dy <= r * r + r) {
					dab(px + dx, py + dy, c);
				}
			}
		}
	}

	private boolean onCanvas(double mx, double my) {
		return ShipPanel.inside(mx, my, canvasX(), canvasY(), canvasSize(), canvasSize());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		if (onCanvas(mx, my)) {
			painting = event.button() == 1 ? 0 : colour;
			paintAt(mx, my, painting);
			return true;
		}
		for (int i = 0; i < GraffitiBlockEntity.PALETTE.length; i++) {
			int sx = paletteX() + (i % 2) * (SWATCH + 2);
			int sy = canvasY() + (i / 2) * (SWATCH + 2);
			if (ShipPanel.inside(mx, my, sx, sy, SWATCH, SWATCH)) {
				colour = i;
				return true;
			}
		}
		for (int i = 0; i < BUTTONS.length; i++) {
			int[] b = buttonAt(i);
			if (ShipPanel.inside(mx, my, b[0], b[1], b[2], 18)) {
				press(i);
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (painting >= 0 && onCanvas(event.x(), event.y())) {
			paintAt(event.x(), event.y(), painting);
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		painting = -1;
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation()) {
			press(3);
			return true;
		}
		return super.keyPressed(event);
	}

	public void press(int button) {
		switch (button) {
			case 0 -> brush = brush % 3 + 1;
			case 1 -> java.util.Arrays.fill(pixels, (byte) 0);
			case 2 -> onClose();
			default -> {
				ClientPlayNetworking.send(new Graffiti.Paint(target.pos(), target.face(), art()));
				onClose();
			}
		}
	}

	@Override
	public void onClose() {
		current = null;
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		int l = left();
		int t = top();
		ShipPanel.panel(g, font, l, t, panelWidth(), panelHeight(), title,
				Component.translatable("screen.intersolarsystem.graffiti.hint"));
		int cx = canvasX();
		int cy = canvasY();
		int size = canvasSize();
		ShipPanel.display(g, cx, cy, size, size);
		// The wall: a faint concrete check under the paint.
		for (int y = 0; y < N; y++) {
			for (int x = 0; x < N; x++) {
				int p = pixels[y * N + x];
				int c = p == 0 ? ((x / 4 + y / 4) % 2 == 0 ? 0xFF3A3D42 : 0xFF33363B) : GraffitiBlockEntity.PALETTE[p];
				g.fill(cx + x * cell, cy + y * cell, cx + (x + 1) * cell, cy + (y + 1) * cell, c);
			}
		}
		if (onCanvas(mouseX, mouseY)) {
			int px = (mouseX - cx) / cell;
			int py = (mouseY - cy) / cell;
			int r = brush - 1;
			g.fill(cx + (px - r) * cell, cy + (py - r) * cell, cx + (px + r + 1) * cell, cy + (py + r + 1) * cell,
					0x40FFFFFF);
		}
		for (int i = 0; i < GraffitiBlockEntity.PALETTE.length; i++) {
			int sx = paletteX() + (i % 2) * (SWATCH + 2);
			int sy = cy + (i / 2) * (SWATCH + 2);
			g.fill(sx - 1, sy - 1, sx + SWATCH + 1, sy + SWATCH + 1, i == colour ? 0xFFFFFFFF : 0xFF101317);
			if (i == 0) {
				g.fill(sx, sy, sx + SWATCH, sy + SWATCH, 0xFF3A3D42);
				g.text(font, "✕", sx + 3, sy + 3, ShipPanel.HINT);
			} else {
				g.fill(sx, sy, sx + SWATCH, sy + SWATCH, GraffitiBlockEntity.PALETTE[i]);
			}
		}
		for (int i = 0; i < BUTTONS.length; i++) {
			int[] b = buttonAt(i);
			Component label = i == 0 ? Component.translatable("screen.intersolarsystem.graffiti.brush", brush)
					: Component.translatable("screen.intersolarsystem.graffiti." + BUTTONS[i]);
			ShipPanel.button(g, font, b[0], b[1], b[2], 18, label,
					ShipPanel.inside(mouseX, mouseY, b[0], b[1], b[2], 18), i == 3 ? 0xFF2E6B3E : 0xFF39414A);
		}
	}
}
