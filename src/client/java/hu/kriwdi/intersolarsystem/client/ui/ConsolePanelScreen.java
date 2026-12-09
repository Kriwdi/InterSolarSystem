package hu.kriwdi.intersolarsystem.client.ui;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;

/**
 * A console's panel ({@link ConsolePanel}): the title and subtitle in the panel's header, the lines in a sunken display
 * (scrolling when there are more than fit), the buttons along the bottom. Esc closes it.
 */
public class ConsolePanelScreen extends Screen {
	private static final int WIDTH = 300;
	private static final int LINE = 11;
	private static final int BAR_ROW = 14;
	private static final int[] TONES = {ShipPanel.TEXT, ShipPanel.GOOD, ShipPanel.WARN, ShipPanel.BAD, ShipPanel.HINT,
			0xFFFFC85A, 0xFF6FD3F0};

	private final ConsolePanel.Show panel;
	/** The lines laid out: wrapped text rows, each with the line it belongs to and whether it is that line's first. */
	private final List<Row> rows = new ArrayList<>();
	private int height2;
	private int viewHeight;
	private int scroll;

	private record Row(ConsolePanel.Line line, FormattedCharSequence text, boolean first, int height) {
	}

	/** The panel on screen (for the client game test). */
	public static ConsolePanelScreen current;

	public ConsolePanelScreen(ConsolePanel.Show panel) {
		super(panel.title());
		this.panel = panel;
	}

	public ConsolePanel.Show panel() {
		return panel;
	}

	@Override
	protected void init() {
		current = this;
		rows.clear();
		int textWidth = WIDTH - 20 - 12;
		for (ConsolePanel.Line line : panel.lines()) {
			int indent = (line.mark() > 0 ? 10 : 0) + (line.icon().isEmpty() ? 0 : 18);
			int width = line.max() > 0 ? textWidth - indent - 92 : textWidth - indent;
			List<FormattedCharSequence> split = line.text().getString().isEmpty() ? List.of(FormattedCharSequence.EMPTY)
					: font.split(line.text(), Math.max(40, width));
			for (int i = 0; i < split.size(); i++) {
				int h = i == 0 && (line.max() > 0 || !line.icon().isEmpty()) ? Math.max(LINE, BAR_ROW) : LINE;
				rows.add(new Row(line, split.get(i), i == 0, h));
			}
		}
		int content = rows.stream().mapToInt(Row::height).sum() + 6;
		int around = 38 + 12 + (panel.buttons().isEmpty() ? 8 : 30);
		viewHeight = Math.min(content, Math.max(60, Math.min(height, 380) - 8 - around));
		height2 = around + viewHeight;
	}

	private int left() {
		return (width - WIDTH) / 2;
	}

	private int top() {
		return Math.max(0, (height - height2) / 2);
	}

	private int viewY() {
		return top() + 38;
	}

	private int contentHeight() {
		return rows.stream().mapToInt(Row::height).sum() + 6;
	}

	private int buttonWidth() {
		int n = Math.max(1, panel.buttons().size());
		return Math.min(120, (WIDTH - 20 - (n - 1) * 6) / n);
	}

	/** Top-left corner of button {@code i}, the buttons right-aligned in a row. */
	private int[] buttonAt(int i) {
		int n = panel.buttons().size();
		int w = buttonWidth();
		int x = left() + WIDTH - 10 - n * w - (n - 1) * 6 + i * (w + 6);
		return new int[] {x, top() + height2 - 26};
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int max = Math.max(0, contentHeight() - viewHeight);
		scroll = Math.clamp(scroll - (int) (scrollY * LINE * 2), 0, max);
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (int i = 0; i < panel.buttons().size(); i++) {
			int[] at = buttonAt(i);
			if (ShipPanel.inside(event.x(), event.y(), at[0], at[1], buttonWidth(), 18)) {
				press(i);
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation() && panel.primary() >= 0) {
			press(panel.primary());
			return true;
		}
		if (event.isUp() || event.isDown()) {
			mouseScrolled(0, 0, 0, event.isUp() ? 1 : -1);
			return true;
		}
		return super.keyPressed(event);
	}

	/** Presses a button: the server runs its action; the panel closes (the action may open another screen). */
	public void press(int button) {
		ClientPlayNetworking.send(new ConsolePanel.Press(panel.id(), button));
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		int l = left();
		int t = top();
		ShipPanel.panel(g, font, l, t, WIDTH, height2, panel.title(),
				panel.subtitle().getString().isEmpty() ? null : panel.subtitle());
		int x = l + 10;
		int y = viewY();
		int w = WIDTH - 20;
		ShipPanel.display(g, x, y, w, viewHeight);
		boolean scrolls = contentHeight() > viewHeight;
		g.enableScissor(x, y, x + w, y + viewHeight);
		int cy = y + 3 - scroll;
		for (Row row : rows) {
			if (cy + row.height() >= y && cy <= y + viewHeight) {
				drawRow(g, font, row, x + 4, cy, w - 8 - (scrolls ? 6 : 0));
			}
			cy += row.height();
		}
		g.disableScissor();
		if (scrolls) {
			int trackX = x + w - 5;
			g.fill(trackX, y + 2, trackX + 3, y + viewHeight - 2, 0xFF1A2026);
			int track = viewHeight - 4;
			int thumb = Math.max(8, track * viewHeight / contentHeight());
			int thumbY = y + 2 + (track - thumb) * scroll / Math.max(1, contentHeight() - viewHeight);
			g.fill(trackX, thumbY, trackX + 3, thumbY + thumb, 0xFF5C8A72);
		}
		for (int i = 0; i < panel.buttons().size(); i++) {
			int[] at = buttonAt(i);
			boolean hover = ShipPanel.inside(mouseX, mouseY, at[0], at[1], buttonWidth(), 18);
			ShipPanel.button(g, font, at[0], at[1], buttonWidth(), 18, panel.buttons().get(i), hover,
					i == panel.primary() ? 0xFF2E6B47 : 0xFF3A4652);
		}
	}

	private static void drawRow(GuiGraphicsExtractor g, Font font, Row row, int x, int y, int w) {
		ConsolePanel.Line line = row.line();
		int colour = TONES[Math.clamp(line.tone(), 0, TONES.length - 1)];
		int tx = x;
		int ty = y + (row.height() - 8) / 2;
		if (line.mark() > 0) {
			if (row.first()) {
				g.text(font, line.mark() == 1 ? "✔" : "•", tx, ty, line.mark() == 1 ? ShipPanel.GOOD : ShipPanel.HINT);
			}
			tx += 10;
		}
		if (!line.icon().isEmpty()) {
			if (row.first()) {
				var item = BuiltInRegistries.ITEM.getValue(Identifier.parse(line.icon()));
				if (item != Items.AIR) {
					g.item(new ItemStack(item), tx, y + (row.height() - 16) / 2);
				}
			}
			tx += 18;
		}
		g.text(font, row.text(), tx, ty, colour);
		if (line.max() > 0 && row.first()) {
			// The bar on the right, with "have / need" on it.
			int bw = 86;
			int bx = x + w - bw;
			int by = y + (row.height() - 9) / 2;
			g.fill(bx, by, bx + bw, by + 9, 0xFF1A2026);
			int filled = (int) ((long) (bw - 2) * Math.min(line.value(), line.max()) / line.max());
			g.fill(bx + 1, by + 1, bx + 1 + filled, by + 8, line.value() >= line.max() ? 0xFF2E8B57 : 0xFFB08A2E);
			String count = line.value() + " / " + line.max();
			g.text(font, count, bx + (bw - font.width(count)) / 2, by + 1, ShipPanel.TEXT);
		}
	}
}
