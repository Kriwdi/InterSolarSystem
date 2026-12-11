package hu.kriwdi.intersolarsystem.client.gear;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.gear.GearPayloads;

/**
 * The codex: three tabs (items, worlds, creatures), a list on the left with what has been found ("???" for the rest)
 * and the chosen entry on the right. A researched item shows what it is made from, what it goes into and what it
 * smelts into; a discovered one only that the lab bench would tell more.
 */
public class CodexScreen extends Screen {
	private static final int PANEL = 0xF0121016;
	private static final int EDGE = 0x50FFFFFF;
	private static final int TEXT = 0xFFF2F4F7;
	private static final int DIM = 0xFFA9B4C2;
	private static final int LOCKED = 0xFF5C6670;
	private static final int ACCENT = 0xFF7FD8E8;
	private static final int GOLD = 0xFFE8C46A;
	private static final int SIDE = 150;
	private static final int ROW = 18;
	private static final String[] TABS = {"item", "world", "creature", "log"};

	private List<GearPayloads.Entry> entries;
	private int tab;
	private String selected;
	private int listScroll;
	private int detailScroll;
	private int detailHeight;

	public CodexScreen(GearPayloads.Codex codex) {
		super(Component.translatable("item.intersolarsystem.codex"));
		this.entries = codex.entries();
	}

	public void update(GearPayloads.Codex codex) {
		this.entries = codex.entries();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int panelW() {
		return Math.min(420, width - 16);
	}

	private int panelH() {
		return Math.min(250, height - 16);
	}

	private int left() {
		return (width - panelW()) / 2;
	}

	private int top() {
		return (height - panelH()) / 2;
	}

	private List<GearPayloads.Entry> shown() {
		List<GearPayloads.Entry> out = new ArrayList<>();
		for (GearPayloads.Entry e : entries) {
			if (e.key().startsWith(TABS[tab] + ":")) {
				out.add(e);
			}
		}
		// Found first (researched, then discovered), each in book order; the unknown at the end.
		out.sort((a, b) -> Integer.compare(b.state() == 0 ? 0 : 1, a.state() == 0 ? 0 : 1));
		return out;
	}

	private Component tabLabel(int i) {
		int found = 0;
		int all = 0;
		for (GearPayloads.Entry e : entries) {
			if (e.key().startsWith(TABS[i] + ":")) {
				all++;
				found += e.state() > 0 ? 1 : 0;
			}
		}
		return Component.translatable("codex.intersolarsystem.tab." + TABS[i], found, all);
	}

	private GearPayloads.Entry current() {
		for (GearPayloads.Entry e : entries) {
			if (e.key().equals(selected)) {
				return e;
			}
		}
		return null;
	}

	static String id(String key) {
		return key.substring(key.indexOf(':') + 1);
	}

	static ItemStack icon(String key) {
		String id = id(key);
		if (key.startsWith("item:")) {
			return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).map(ItemStack::new).orElse(ItemStack.EMPTY);
		}
		if (key.startsWith("log:")) {
			return new ItemStack(Items.WRITABLE_BOOK);
		}
		if (key.startsWith("creature:")) {
			return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id + "_spawn_egg")).map(ItemStack::new)
					.orElse(new ItemStack(Items.SPYGLASS));
		}
		return ItemStack.EMPTY;
	}

	static Component name(String key) {
		String id = id(key);
		if (key.startsWith("item:")) {
			return icon(key).getHoverName();
		}
		if (key.startsWith("world:")) {
			return Component.translatable("body.intersolarsystem." + id);
		}
		if (key.startsWith("log:")) {
			return Component.translatable("codex.intersolarsystem.log_entry", Integer.parseInt(id) + 1);
		}
		return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(id)).map(t -> t.getDescription())
				.orElse(Component.literal(id));
	}

	/** A world's little disc: a colour from its name, shaded. */
	private static void planet(GuiGraphicsExtractor g, String key, int x, int y, int size, boolean known) {
		int h = id(key).hashCode();
		int base = known ? 0xFF000000 | (0x50 + (h & 0x7F)) << 16 | (0x50 + (h >> 8 & 0x7F)) << 8 | (0x60 + (h >> 16 & 0x7F))
				: 0xFF3A4048;
		float r = size / 2f;
		for (int dy = 0; dy < size; dy++) {
			for (int dx = 0; dx < size; dx++) {
				float fx = dx + 0.5f - r;
				float fy = dy + 0.5f - r;
				float d = (fx * fx + fy * fy) / (r * r);
				if (d <= 1) {
					float light = 1.15f - 0.45f * ((fx + fy) / (2 * r) + 0.5f) - 0.15f * d;
					g.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, shade(base, light));
				}
			}
		}
	}

	private static int shade(int argb, float f) {
		int r = Math.min(255, (int) ((argb >> 16 & 0xFF) * f));
		int gr = Math.min(255, (int) ((argb >> 8 & 0xFF) * f));
		int b = Math.min(255, (int) ((argb & 0xFF) * f));
		return 0xFF000000 | r << 16 | gr << 8 | b;
	}

	private void drawIcon(GuiGraphicsExtractor g, GearPayloads.Entry e, int x, int y) {
		if (e.key().startsWith("world:")) {
			planet(g, e.key(), x + 2, y + 2, 12, e.state() > 0);
		} else if (e.state() == 0) {
			g.fill(x + 2, y + 2, x + 14, y + 14, 0xFF2A3038);
			g.text(font, "?", x + 6, y + 4, LOCKED, false);
		} else {
			g.item(icon(e.key()), x, y);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		int x = left();
		int y = top();
		int w = panelW();
		int h = panelH();
		g.fill(x, y, x + w, y + h, PANEL);
		g.outline(x, y, w, h, EDGE);
		g.fillGradient(x + 1, y + 1, x + w - 1, y + 24, 0x30E8C46A, 0x00000000);
		g.text(font, title.copy().withStyle(ChatFormatting.BOLD), x + 10, y + 8, GOLD, true);

		// Tabs, with how much of each is found.
		int tx = x + w - 8;
		for (int i = TABS.length - 1; i >= 0; i--) {
			Component label = tabLabel(i);
			int tw = font.width(label) + 12;
			tx -= tw;
			boolean on = i == tab;
			boolean hover = mouseX >= tx && mouseX < tx + tw - 2 && mouseY >= y + 4 && mouseY < y + 20;
			g.fill(tx, y + 4, tx + tw - 2, y + 20, on ? 0x40E8C46A : hover ? 0x20FFFFFF : 0x10FFFFFF);
			if (on) {
				g.fill(tx, y + 19, tx + tw - 2, y + 20, GOLD);
			}
			g.text(font, label, tx + 5, y + 8, on ? TEXT : DIM, false);
		}

		// The list.
		List<GearPayloads.Entry> list = shown();
		int listTop = y + 26;
		int listBottom = y + h - 6;
		int visible = (listBottom - listTop) / ROW;
		listScroll = Math.clamp(listScroll, 0, Math.max(0, list.size() - visible));
		g.fill(x + SIDE, listTop, x + SIDE + 1, listBottom, 0x30FFFFFF);
		for (int i = 0; i < visible && i + listScroll < list.size(); i++) {
			GearPayloads.Entry e = list.get(i + listScroll);
			int cy = listTop + i * ROW;
			boolean sel = e.key().equals(selected);
			boolean hover = mouseX >= x + 4 && mouseX < x + SIDE - 4 && mouseY >= cy && mouseY < cy + ROW - 1;
			if (sel) {
				g.fill(x + 4, cy, x + SIDE - 4, cy + ROW - 1, 0x30FFFFFF);
				g.fill(x + 4, cy, x + 6, cy + ROW - 1, GOLD);
			} else if (hover && e.state() > 0) {
				g.fill(x + 4, cy, x + SIDE - 4, cy + ROW - 1, 0x18FFFFFF);
			}
			drawIcon(g, e, x + 8, cy);
			Component label = e.state() == 0 ? Component.literal("???") : name(e.key());
			String clipped = font.plainSubstrByWidth(label.getString(), SIDE - 44);
			g.text(font, clipped, x + 28, cy + 5, e.state() == 0 ? LOCKED : TEXT, false);
			if (e.state() == 2) {
				g.text(font, "✦", x + SIDE - 14, cy + 5, ACCENT, false);
			}
		}
		if (list.size() > visible) {
			int track = listBottom - listTop;
			int knob = Math.max(10, track * visible / list.size());
			int ky = listTop + (track - knob) * listScroll / Math.max(1, list.size() - visible);
			g.fill(x + SIDE - 3, ky, x + SIDE - 1, ky + knob, 0x60FFFFFF);
		}

		// The entry.
		GearPayloads.Entry e = current();
		int dx = x + SIDE + 10;
		int dw = w - SIDE - 20;
		if (e == null) {
			g.centeredText(font, Component.translatable("codex.intersolarsystem.pick"), dx + dw / 2, y + h / 2,
					LOCKED);
			return;
		}
		g.enableScissor(x + SIDE + 2, listTop, x + w - 2, listBottom);
		int cy = listTop + 4 - detailScroll;
		if (e.key().startsWith("world:")) {
			planet(g, e.key(), dx, cy, 24, true);
		} else {
			g.pose().pushMatrix();
			g.pose().translate(dx, cy);
			g.pose().scale(1.5f, 1.5f);
			g.item(icon(e.key()), 0, 0);
			g.pose().popMatrix();
		}
		g.text(font, name(e.key()).copy().withStyle(ChatFormatting.BOLD), dx + 30, cy + 3, TEXT, false);
		g.text(font, Component.translatable(e.state() == 2 ? "codex.intersolarsystem.state.researched"
				: "codex.intersolarsystem.state.discovered"), dx + 30, cy + 14, e.state() == 2 ? ACCENT : DIM, false);
		cy += 32;
		List<Hover> hovers = new ArrayList<>();
		if (e.key().startsWith("item:") && minecraft.player != null) {
			List<Component> lines = icon(e.key()).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(
					minecraft.level), minecraft.player, TooltipFlag.NORMAL);
			for (int i = 1; i < lines.size(); i++) {
				cy = wrapped(g, lines.get(i), dx, cy, dw, DIM);
			}
			cy += 4;
		}
		if (e.state() < 2) {
			cy = wrapped(g, Component.translatable("codex.intersolarsystem.hint."
					+ e.key().substring(0, e.key().indexOf(':'))), dx, cy, dw, LOCKED);
			// A creature seen but not yet studied: the bestiary pages watching it has opened.
			if (!e.facts().isEmpty()) {
				cy += 4;
				for (Component page : e.facts()) {
					cy = wrapped(g, page, dx, cy, dw, TEXT);
				}
			}
		} else {
			for (Component fact : e.facts()) {
				boolean plain = fact.getStyle().isBold() || fact.getStyle().getColor() != null
						|| e.key().startsWith("creature:") && fact.getContents() instanceof
								net.minecraft.network.chat.contents.TranslatableContents t
								&& t.getKey().startsWith("bestiary.");
				cy = wrapped(g, plain ? fact : Component.literal("• ").append(fact), dx, cy, dw, TEXT);
			}
			// What it is for beyond the recipes (kits, fuels, machines), where the codex has a note.
			String use = "codex.intersolarsystem.use." + e.key().substring(e.key().lastIndexOf(':') + 1);
			if (e.key().startsWith("item:" + hu.kriwdi.intersolarsystem.core.ModIds.MOD_ID + ":")
					&& net.minecraft.locale.Language.getInstance().has(use)) {
				cy = wrapped(g, Component.translatable("codex.intersolarsystem.use").withStyle(ChatFormatting.BOLD), dx,
						cy, dw, ACCENT);
				cy = wrapped(g, Component.translatable(use), dx, cy, dw, TEXT) + 4;
			}
			cy = itemRow(g, hovers, Component.translatable("codex.intersolarsystem.made_from"), e.madeFrom(), dx, cy, dw);
			if (!e.smelt().isEmpty()) {
				cy = itemRow(g, hovers, Component.translatable("codex.intersolarsystem.smelts"), List.of(e.smelt()), dx,
						cy, dw);
			}
			cy = itemRow(g, hovers, Component.translatable("codex.intersolarsystem.used_in"), e.usedIn(), dx, cy, dw);
			if (e.key().startsWith("item:") && e.madeFrom().isEmpty() && e.usedIn().isEmpty() && e.smelt().isEmpty()
					&& !net.minecraft.locale.Language.getInstance().has(use)) {
				cy = wrapped(g, Component.translatable("codex.intersolarsystem.no_recipes"), dx, cy, dw, LOCKED);
			}
		}
		detailHeight = cy + detailScroll - listTop;
		g.disableScissor();
		for (Hover hv : hovers) {
			if (mouseX >= hv.x && mouseX < hv.x + 16 && mouseY >= hv.y && mouseY < hv.y + 16 && mouseY >= listTop
					&& mouseY < listBottom) {
				g.setTooltipForNextFrame(font, hv.stack, mouseX, mouseY);
			}
		}
	}

	private record Hover(ItemStack stack, int x, int y) {
	}

	private int wrapped(GuiGraphicsExtractor g, Component text, int x, int y, int w, int color) {
		for (FormattedCharSequence line : font.split(text, w)) {
			g.text(font, line, x, y, color, false);
			y += 10;
		}
		return y + 1;
	}

	private int itemRow(GuiGraphicsExtractor g, List<Hover> hovers, Component label, List<String> ids, int x, int y,
			int w) {
		if (ids.isEmpty()) {
			return y;
		}
		y += 4;
		g.text(font, label.copy().withStyle(ChatFormatting.BOLD), x, y, GOLD, false);
		y += 11;
		int perRow = Math.max(1, w / 18);
		for (int i = 0; i < ids.size(); i++) {
			Item item = BuiltInRegistries.ITEM.getOptional(Identifier.parse(ids.get(i))).orElse(Items.BARRIER);
			ItemStack stack = new ItemStack(item);
			int ix = x + i % perRow * 18;
			int iy = y + i / perRow * 18;
			g.fill(ix, iy, ix + 17, iy + 17, 0x20FFFFFF);
			g.item(stack, ix, iy);
			hovers.add(new Hover(stack, ix, iy));
		}
		return y + ((ids.size() - 1) / perRow + 1) * 18 + 2;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() != ShipPanel.LEFT_BUTTON) {
			return false;
		}
		int x = left();
		int y = top();
		int tx = x + panelW() - 8;
		for (int i = TABS.length - 1; i >= 0; i--) {
			int tw = font.width(tabLabel(i)) + 12;
			tx -= tw;
			if (event.x() >= tx && event.x() < tx + tw - 2 && event.y() >= y + 4 && event.y() < y + 20) {
				tab = i;
				listScroll = 0;
				return true;
			}
		}
		List<GearPayloads.Entry> list = shown();
		int row = (int) ((event.y() - (y + 26)) / ROW);
		if (event.x() >= x + 4 && event.x() < x + SIDE - 4 && event.y() >= y + 26 && row >= 0
				&& row + listScroll < list.size()) {
			GearPayloads.Entry e = list.get(row + listScroll);
			if (e.state() > 0) {
				selected = e.key();
				detailScroll = 0;
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sx, double sy) {
		if (mx < left() + SIDE) {
			listScroll -= (int) Math.signum(sy) * 2;
		} else {
			int view = panelH() - 32;
			detailScroll = (int) Math.clamp(detailScroll - sy * 12, 0, Math.max(0, detailHeight - view));
		}
		return true;
	}

	/** For the client game test: show a tab and an entry. */
	public void show(int tab, String key) {
		this.tab = tab;
		this.selected = key;
	}
}
