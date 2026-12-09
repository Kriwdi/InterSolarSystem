package hu.kriwdi.intersolarsystem.client.progress;

import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.progress.ObjectivesPayload.Entry;

/** The objective card (top right) and the "objective complete" banner (top centre). */
public final class ObjectivesHud {
	public static final int WIDTH = 172;
	private static final int PAD = 6;
	private static final int BG = 0xC0101418;
	private static final int BG_EDGE = 0x40FFFFFF;
	private static final int TEXT = 0xFFF2F4F7;
	private static final int DIM = 0xFFA9B4C2;
	private static final int BAR_BG = 0xFF2A313A;

	/** Height of the card as last drawn (the editor's box follows it). */
	private static int lastHeight = 80;

	private ObjectivesHud() {
	}

	public static HudLayout.Box cardBox(int w, int h) {
		// Under the helmet's readouts when a helmet is worn (they sit on the right of the visor).
		int y = Math.max(56, hu.kriwdi.intersolarsystem.client.HelmetHudElement.readoutBottom(w, h));
		return new HudLayout.Box(w - WIDTH - 6, Math.min(y, Math.max(4, h - lastHeight - 60)), WIDTH, lastHeight);
	}

	public static HudLayout.Box bannerBox(int w, int h) {
		return new HudLayout.Box(w / 2 - 110, 34, 220, 34);
	}

	public static boolean cardLive() {
		return ClientObjectives.known() && !hu.kriwdi.intersolarsystem.client.sky.ClientManeuver.active();
	}

	/** The card: the main objective in full, the open side tracks as one line each. */
	public static final class Card implements HudElement {
		@Override
		public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || !cardLive()) {
				return;
			}
			HudLayout.Box box = cardBox(g.guiWidth(), g.guiHeight());
			draw(g, mc.font, box.x(), box.y());
		}
	}

	public static int draw(GuiGraphicsExtractor g, Font font, int x, int y) {
		Entry main = ClientObjectives.current(ClientObjectives.MAIN);
		int inner = WIDTH - 2 * PAD - 3;
		int accent = ClientObjectives.accent(ClientObjectives.MAIN);

		Component chapter;
		Component title;
		List<FormattedCharSequence> desc;
		if (main != null) {
			chapter = Component.translatable(ClientObjectives.chapter(main.chapter()));
			title = Component.translatable(ClientObjectives.title(main)).withStyle(ChatFormatting.BOLD);
			desc = font.split(Component.translatable(ClientObjectives.description(main)), inner);
		} else {
			chapter = Component.translatable("objective.intersolarsystem.chapter.free");
			title = Component.translatable("objective.intersolarsystem.all_done").withStyle(ChatFormatting.BOLD);
			desc = font.split(Component.translatable("objective.intersolarsystem.all_done.desc"), inner);
		}
		if (desc.size() > 4) {
			desc = desc.subList(0, 4);
		}
		boolean bar = main != null && main.goal() > 1;

		Entry ship = ClientObjectives.current(ClientObjectives.SHIP);
		Entry vael = ClientObjectives.current(ClientObjectives.VAEL);
		int sideRows = (ship != null ? 1 : 0) + (vael != null ? 1 : 0);

		int h = PAD + 7 + 2 + font.lineHeight + 2 + desc.size() * (font.lineHeight + 1) + (bar ? 8 : 0)
				+ (sideRows > 0 ? 5 + sideRows * (font.lineHeight + 3) : 0) + PAD;
		lastHeight = h;
		g.fill(x, y, x + WIDTH, y + h, BG);
		g.outline(x, y, WIDTH, h, BG_EDGE);
		g.fill(x, y, x + 2, y + h, accent);

		int tx = x + PAD + 2;
		int ty = y + PAD;
		// Small caps-like header: chapter on the left, main-track progress on the right.
		small(g, font, chapter.copy().withStyle(ChatFormatting.BOLD), tx, ty, accent);
		String count = ClientObjectives.done(ClientObjectives.MAIN) + "/" + ClientObjectives.count(ClientObjectives.MAIN);
		small(g, font, Component.literal(count), x + WIDTH - PAD - Math.round(font.width(count) * 0.75F), ty, DIM);
		ty += 9;
		g.text(font, title, tx, ty, TEXT, true);
		ty += font.lineHeight + 2;
		for (FormattedCharSequence line : desc) {
			g.text(font, line, tx, ty, DIM, false);
			ty += font.lineHeight + 1;
		}
		if (bar) {
			ty += 2;
			progress(g, font, tx, ty, inner, main.progress(), main.goal(), accent);
			ty += 6;
		}
		if (sideRows > 0) {
			ty += 2;
			g.fill(tx, ty, x + WIDTH - PAD, ty + 1, 0x30FFFFFF);
			ty += 3;
			for (Entry side : new Entry[] {ship, vael}) {
				if (side == null) {
					continue;
				}
				int a = ClientObjectives.accent(side.track());
				g.fill(tx, ty + 2, tx + 4, ty + 6, a);
				Component label = Component.translatable(ClientObjectives.title(side));
				String tail = side.goal() > 1 ? "  " + side.progress() + "/" + side.goal() : "";
				String text = font.plainSubstrByWidth(label.getString() + tail, inner - 8);
				g.text(font, Component.literal(text), tx + 8, ty, TEXT, false);
				ty += font.lineHeight + 3;
			}
		}
		return h;
	}

	static void small(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int colour) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(0.75F, 0.75F);
		g.text(font, text, 0, 0, colour, false);
		g.pose().popMatrix();
	}

	static void progress(GuiGraphicsExtractor g, Font font, int x, int y, int width, int value, int goal, int accent) {
		String label = value + "/" + goal;
		int barW = width - Math.round(font.width(label) * 0.75F) - 4;
		g.fill(x, y + 1, x + barW, y + 4, BAR_BG);
		int filled = goal <= 0 ? 0 : Math.round(barW * Math.min(1.0F, value / (float) goal));
		g.fill(x, y + 1, x + filled, y + 4, accent);
		small(g, font, Component.literal(label), x + barW + 4, y, DIM);
	}

	/** Slides in from the top, holds, fades. */
	public static final class Banner implements HudElement {
		@Override
		public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
			Minecraft mc = Minecraft.getInstance();
			ClientObjectives.Banner b = ClientObjectives.banner();
			if (b == null) {
				return;
			}
			float t = (System.currentTimeMillis() - b.since()) / (float) ClientObjectives.BANNER_MS;
			float in = Math.min(1.0F, t * 8.0F);
			float out = t > 0.85F ? (1.0F - t) / 0.15F : 1.0F;
			float alpha = Math.clamp(Math.min(in, out), 0.0F, 1.0F);
			int a = Math.max(8, Math.round(alpha * 255));
			HudLayout.Box box = bannerBox(g.guiWidth(), g.guiHeight());
			int y = box.y() - Math.round((1.0F - in) * 12);
			int accent = ClientObjectives.accent(b.entry().track());
			Font font = mc.font;
			g.fill(box.x(), y, box.x() + box.w(), y + box.h(), (Math.round(alpha * 0xD0) << 24) | 0x101418);
			g.fill(box.x(), y + box.h() - 2, box.x() + box.w(), y + box.h(), (a << 24) | (accent & 0xFFFFFF));
			int cx = box.x() + box.w() / 2;
			Component head = Component.translatable("objective.intersolarsystem.banner").withStyle(ChatFormatting.BOLD);
			g.pose().pushMatrix();
			g.pose().translate(cx, y + 5);
			g.pose().scale(0.75F, 0.75F);
			g.centeredText(font, head, 0, 0, (a << 24) | (accent & 0xFFFFFF));
			g.pose().popMatrix();
			g.centeredText(font, Component.translatable(ClientObjectives.title(b.entry())).withStyle(ChatFormatting.BOLD),
					cx, y + 17, (a << 24) | 0xFFFFFF);
		}
	}
}
