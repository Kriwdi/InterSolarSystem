package hu.kriwdi.intersolarsystem.client.progress;

import java.util.List;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import hu.kriwdi.intersolarsystem.client.hud.HudEditorScreen;
import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.progress.ObjectivesPayload.Entry;

/** The journal: every chapter on the left, its objectives on the right. */
public class ObjectivesScreen extends Screen {
	private static final int PANEL = 0xF0101418;
	private static final int EDGE = 0x50FFFFFF;
	private static final int TEXT = 0xFFF2F4F7;
	private static final int DIM = 0xFFA9B4C2;
	private static final int LOCKED = 0xFF5C6670;
	private static final int DONE = 0xFF66BB6A;
	private static final int SIDE = 112;
	private static final int ROW = 18;

	private int selected = -1;
	private int scroll;
	private int contentHeight;

	public ObjectivesScreen() {
		super(Component.translatable("objective.intersolarsystem.journal"));
	}

	private int panelW() {
		return Math.min(380, width - 20);
	}

	private int panelH() {
		return Math.min(240, height - 20);
	}

	private int left() {
		return (width - panelW()) / 2;
	}

	private int top() {
		return (height - panelH()) / 2;
	}

	@Override
	protected void init() {
		List<Map.Entry<String, List<Entry>>> chapters = ClientObjectives.chapters();
		if (selected < 0 || selected >= chapters.size()) {
			selected = 0;
			Entry main = ClientObjectives.current(ClientObjectives.MAIN);
			for (int i = 0; i < chapters.size(); i++) {
				if (main != null && chapters.get(i).getKey().equals(main.chapter())) {
					selected = i;
				}
			}
		}
		int by = top() + panelH() - 24;
		int bw = (panelW() - SIDE - 24) / 2;
		int bx = left() + SIDE + 12;
		addRenderableWidget(Button.builder(Component.translatable("objective.intersolarsystem.hud_editor"),
				b -> minecraft.setScreenAndShow(new HudEditorScreen(this))).bounds(bx, by, bw, 18).build());
		HudLayout.Slot card = HudLayout.slot("objectives");
		addRenderableWidget(Button.builder(panelLabel(card), b -> {
			if (card != null) {
				card.visible = !card.visible;
				HudLayout.save();
				b.setMessage(panelLabel(card));
			}
		}).bounds(bx + bw + 4, by, bw, 18).build());
	}

	private static Component panelLabel(HudLayout.Slot card) {
		boolean on = card == null || card.visible;
		return Component.translatable(on ? "objective.intersolarsystem.panel_on" : "objective.intersolarsystem.panel_off");
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static boolean locked(List<Entry> list) {
		for (Entry e : list) {
			if (e.state() != 0) {
				return false;
			}
		}
		return true;
	}

	private static int doneIn(List<Entry> list) {
		int n = 0;
		for (Entry e : list) {
			if (e.state() == 2) {
				n++;
			}
		}
		return n;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		int x = left();
		int y = top();
		int w = panelW();
		int h = panelH();
		g.fill(x, y, x + w, y + h, PANEL);
		g.outline(x, y, w, h, EDGE);
		g.fillGradient(x + 1, y + 1, x + w - 1, y + 24, 0x304FC3F7, 0x00000000);
		g.text(font, title.copy().withStyle(ChatFormatting.BOLD), x + 10, y + 8, TEXT, true);
		String totals = ClientObjectives.done(ClientObjectives.MAIN) + "/" + ClientObjectives.count(ClientObjectives.MAIN);
		Component sum = Component.translatable("objective.intersolarsystem.journal.total", totals);
		g.text(font, sum, x + w - 10 - font.width(sum), y + 8, DIM, false);

		List<Map.Entry<String, List<Entry>>> chapters = ClientObjectives.chapters();
		if (chapters.isEmpty()) {
			g.centeredText(font, Component.translatable("objective.intersolarsystem.journal.empty"), x + w / 2,
					y + h / 2, DIM);
			super.extractRenderState(g, mouseX, mouseY, partial);
			return;
		}
		// Chapter list.
		int cy = y + 28;
		g.fill(x + SIDE, y + 26, x + SIDE + 1, y + h - 6, 0x30FFFFFF);
		for (int i = 0; i < chapters.size(); i++) {
			List<Entry> list = chapters.get(i).getValue();
			boolean lock = locked(list);
			int accent = ClientObjectives.accent(list.getFirst().track());
			boolean hover = mouseX >= x + 4 && mouseX < x + SIDE - 2 && mouseY >= cy && mouseY < cy + ROW - 2;
			if (i == selected) {
				g.fill(x + 4, cy, x + SIDE - 2, cy + ROW - 2, 0x30FFFFFF);
				g.fill(x + 4, cy, x + 6, cy + ROW - 2, accent);
			} else if (hover) {
				g.fill(x + 4, cy, x + SIDE - 2, cy + ROW - 2, 0x18FFFFFF);
			}
			Component name = lock ? Component.translatable("objective.intersolarsystem.chapter.locked")
					: Component.translatable(ClientObjectives.chapter(chapters.get(i).getKey()));
			String name2 = font.plainSubstrByWidth(name.getString(), SIDE - 40);
			g.text(font, name2, x + 10, cy + 4, lock ? LOCKED : TEXT, false);
			String count = doneIn(list) + "/" + list.size();
			int done = doneIn(list) == list.size() ? DONE : DIM;
			g.text(font, count, x + SIDE - 6 - font.width(count), cy + 4, lock ? LOCKED : done, false);
			cy += ROW;
		}

		// Objectives of the chosen chapter.
		List<Entry> list = chapters.get(Math.min(selected, chapters.size() - 1)).getValue();
		int px = x + SIDE + 10;
		int pw = w - SIDE - 20;
		int top = y + 28;
		int bottom = y + h - 30;
		g.enableScissor(x + SIDE + 2, top, x + w - 2, bottom);
		int oy = top - scroll;
		for (Entry e : list) {
			oy += entry(g, e, px, oy, pw);
		}
		contentHeight = oy + scroll - top;
		g.disableScissor();
		if (contentHeight > bottom - top) {
			int track = bottom - top;
			int knob = Math.max(12, track * track / contentHeight);
			int ky = top + (track - knob) * scroll / Math.max(1, contentHeight - track);
			g.fill(x + w - 5, ky, x + w - 3, ky + knob, 0x60FFFFFF);
		}
		super.extractRenderState(g, mouseX, mouseY, partial);
	}

	private int entry(GuiGraphicsExtractor g, Entry e, int x, int y, int width) {
		int accent = ClientObjectives.accent(e.track());
		if (e.state() == 0) {
			g.fill(x, y + 3, x + 6, y + 9, LOCKED);
			g.text(font, Component.translatable("objective.intersolarsystem.unknown"), x + 12, y + 2, LOCKED, false);
			return 16;
		}
		boolean done = e.state() == 2;
		if (done) {
			g.text(font, "✔", x, y + 2, DONE, false);
		} else {
			g.fill(x, y + 2, x + 7, y + 9, accent);
			g.fill(x + 1, y + 3, x + 6, y + 8, 0xFF101418);
			g.fill(x + 2, y + 4, x + 5, y + 7, accent);
		}
		g.text(font, Component.translatable(ClientObjectives.title(e)).withStyle(done ? ChatFormatting.STRIKETHROUGH
				: ChatFormatting.BOLD), x + 12, y + 2, done ? DIM : TEXT, false);
		int h = 13;
		List<FormattedCharSequence> lines = font.split(Component.translatable(ClientObjectives.description(e)),
				width - 12);
		for (FormattedCharSequence line : lines) {
			g.text(font, line, x + 12, y + h, done ? LOCKED : DIM, false);
			h += font.lineHeight + 1;
		}
		if (!done && e.goal() > 1) {
			ObjectivesHud.progress(g, font, x + 12, y + h + 1, width - 12, e.progress(), e.goal(), accent);
			h += 8;
		}
		return h + 7;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() != ShipPanel.LEFT_BUTTON) {
			return false;
		}
		int cy = top() + 28;
		List<Map.Entry<String, List<Entry>>> chapters = ClientObjectives.chapters();
		for (int i = 0; i < chapters.size(); i++) {
			if (event.x() >= left() + 4 && event.x() < left() + SIDE - 2 && event.y() >= cy && event.y() < cy + ROW - 2) {
				if (!locked(chapters.get(i).getValue())) {
					selected = i;
					scroll = 0;
				}
				return true;
			}
			cy += ROW;
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double sx, double sy) {
		int view = panelH() - 58;
		scroll = (int) Math.clamp(scroll - sy * 12, 0, Math.max(0, contentHeight - view));
		return true;
	}

	/** For the client game test: pick a chapter by its id. */
	public void select(String chapter) {
		List<Map.Entry<String, List<Entry>>> chapters = ClientObjectives.chapters();
		for (int i = 0; i < chapters.size(); i++) {
			if (chapters.get(i).getKey().equals(chapter)) {
				selected = i;
				scroll = 0;
			}
		}
	}
}
