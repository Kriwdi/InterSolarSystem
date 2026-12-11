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
		// A long description goes small (three quarters) rather than being cut: up to nine small lines.
		boolean smallDesc = desc.size() > 5;
		if (smallDesc) {
			Component full = main != null ? Component.translatable(ClientObjectives.description(main))
					: Component.translatable("objective.intersolarsystem.all_done.desc");
			desc = font.split(full, Math.round(inner / 0.75F));
			if (desc.size() > 9) {
				desc = desc.subList(0, 9);
			}
		}
		int descLine = smallDesc ? 7 : font.lineHeight + 1;
		// The title wraps to two lines rather than running out of the card.
		List<FormattedCharSequence> titleLines = font.split(title, inner);
		if (titleLines.size() > 2) {
			titleLines = titleLines.subList(0, 2);
		}
		boolean bar = main != null && main.goal() > 1;

		// The side tracks running in parallel: up to four, each title wrapped to two small lines (never cut).
		List<Entry> sides = new java.util.ArrayList<>();
		for (int t : ClientObjectives.SIDE) {
			Entry e = ClientObjectives.current(t);
			if (e != null && sides.size() < 4) {
				sides.add(e);
			}
		}
		int sideW = Math.round((inner - 8) / 0.75F);
		List<List<FormattedCharSequence>> sideLines = new java.util.ArrayList<>();
		int sideH = 0;
		for (Entry side : sides) {
			Component label = Component.translatable(ClientObjectives.title(side));
			if (side.goal() > 1) {
				label = label.copy().append(Component.literal("  " + side.progress() + "/" + side.goal())
						.withStyle(ChatFormatting.GRAY));
			}
			List<FormattedCharSequence> lines = font.split(label, sideW);
			if (lines.size() > 2) {
				lines = lines.subList(0, 2);
			}
			sideLines.add(lines);
			sideH += lines.size() * 7 + 3;
		}

		int h = PAD + 7 + 2 + titleLines.size() * (font.lineHeight + 1) + 1 + desc.size() * descLine + (bar ? 8 : 0)
				+ (sides.isEmpty() ? 0 : 5 + sideH) + PAD;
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
		for (FormattedCharSequence line : titleLines) {
			g.text(font, line, tx, ty, TEXT, true);
			ty += font.lineHeight + 1;
		}
		ty += 1;
		for (FormattedCharSequence line : desc) {
			if (smallDesc) {
				g.pose().pushMatrix();
				g.pose().translate(tx, ty);
				g.pose().scale(0.75F, 0.75F);
				g.text(font, line, 0, 0, DIM, false);
				g.pose().popMatrix();
			} else {
				g.text(font, line, tx, ty, DIM, false);
			}
			ty += descLine;
		}
		if (bar) {
			ty += 2;
			progress(g, font, tx, ty, inner, main.progress(), main.goal(), accent);
			ty += 6;
		}
		if (!sides.isEmpty()) {
			ty += 2;
			g.fill(tx, ty, x + WIDTH - PAD, ty + 1, 0x30FFFFFF);
			ty += 3;
			for (int i = 0; i < sides.size(); i++) {
				int a = ClientObjectives.accent(sides.get(i).track());
				g.fill(tx, ty + 1, tx + 4, ty + 5, a);
				for (FormattedCharSequence line : sideLines.get(i)) {
					g.pose().pushMatrix();
					g.pose().translate(tx + 8, ty);
					g.pose().scale(0.75F, 0.75F);
					g.text(font, line, 0, 0, TEXT, false);
					g.pose().popMatrix();
					ty += 7;
				}
				ty += 3;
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
