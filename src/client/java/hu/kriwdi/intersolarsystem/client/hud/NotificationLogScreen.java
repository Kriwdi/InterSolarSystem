package hu.kriwdi.intersolarsystem.client.hud;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The last thirty notifications, newest first, with how long ago each came. */
public class NotificationLogScreen extends Screen {
	private static final int PANEL = 0xF0101418;
	private static final int EDGE = 0x50FFFFFF;
	private static final int TEXT = 0xFFF2F4F7;
	private static final int DIM = 0xFFA9B4C2;

	private int scroll;
	private int contentHeight;

	public NotificationLogScreen() {
		super(Component.translatable("notification.intersolarsystem.log"));
	}

	private int panelW() {
		return Math.min(320, width - 20);
	}

	private int panelH() {
		return Math.min(230, height - 20);
	}

	private int left() {
		return (width - panelW()) / 2;
	}

	private int top() {
		return (height - panelH()) / 2;
	}

	@Override
	protected void init() {
		int by = top() + panelH() - 24;
		int bw = (panelW() - 32) / 3;
		addRenderableWidget(Button.builder(soundLabel(), b -> {
			Notifications.toggleSound();
			b.setMessage(soundLabel());
		}).bounds(left() + 8, by, bw, 18).build());
		addRenderableWidget(Button.builder(popupLabel(), b -> {
			Notifications.togglePopups();
			b.setMessage(popupLabel());
		}).bounds(left() + 16 + bw, by, bw, 18).build());
		addRenderableWidget(Button.builder(tipLabel(), b -> {
			Notifications.toggleTips();
			b.setMessage(tipLabel());
		}).bounds(left() + 24 + 2 * bw, by, bw, 18).build());
	}

	private static Component tipLabel() {
		return Component.translatable(Notifications.tips() ? "notification.intersolarsystem.tips_on"
				: "notification.intersolarsystem.tips_off");
	}

	private static Component soundLabel() {
		return Component.translatable(Notifications.sound() ? "notification.intersolarsystem.sound_on"
				: "notification.intersolarsystem.sound_off");
	}

	private static Component popupLabel() {
		return Component.translatable(Notifications.popups() ? "notification.intersolarsystem.popups_on"
				: "notification.intersolarsystem.popups_off");
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	static Component ago(long millis) {
		long s = Math.max(0, millis / 1000);
		if (s < 60) {
			return Component.translatable("notification.intersolarsystem.ago_s", s);
		}
		if (s < 3600) {
			return Component.translatable("notification.intersolarsystem.ago_m", s / 60);
		}
		return Component.translatable("notification.intersolarsystem.ago_h", s / 3600);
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
		List<Notifications.Note> notes = Notifications.log();
		Component count = Component.translatable("notification.intersolarsystem.count", notes.size());
		g.text(font, count, x + w - 10 - font.width(count), y + 8, DIM, false);
		int viewTop = y + 26;
		int viewH = h - 26 - 30;
		if (notes.isEmpty()) {
			g.centeredText(font, Component.translatable("notification.intersolarsystem.empty"), x + w / 2,
					viewTop + viewH / 2 - 4, DIM);
			super.extractRenderState(g, mouseX, mouseY, partial);
			return;
		}
		g.enableScissor(x + 1, viewTop, x + w - 1, viewTop + viewH);
		long now = System.currentTimeMillis();
		int cy = viewTop + 2 - scroll;
		int textW = w - 40;
		int total = 0;
		for (Notifications.Note n : notes) {
			List<FormattedCharSequence> lines = font.split(n.text, textW);
			int rowH = 14 + lines.size() * 10;
			g.fill(x + 6, cy, x + w - 6, cy + rowH - 2, 0x40000000);
			g.fill(x + 6, cy, x + 8, cy + rowH - 2, n.level.accent);
			g.text(font, Component.literal(n.level.glyph).withStyle(ChatFormatting.BOLD), x + 12, cy + 3,
					n.level.accent, true);
			Component when = ago(now - n.created);
			if (n.count() > 1) {
				when = Component.literal("×" + n.count() + "  ").append(when);
			}
			g.pose().pushMatrix();
			g.pose().translate(x + w - 10 - font.width(when) * 0.75F, cy + 3);
			g.pose().scale(0.75F, 0.75F);
			g.text(font, when, 0, 0, DIM, false);
			g.pose().popMatrix();
			int ty = cy + 11;
			for (FormattedCharSequence line : lines) {
				g.text(font, line, x + 22, ty, TEXT, false);
				ty += 10;
			}
			cy += rowH;
			total += rowH;
		}
		g.disableScissor();
		contentHeight = total + 4;
		if (contentHeight > viewH) {
			int barH = Math.max(12, viewH * viewH / contentHeight);
			int barY = viewTop + (viewH - barH) * scroll / Math.max(1, contentHeight - viewH);
			g.fill(x + w - 4, barY, x + w - 2, barY + barH, 0x80FFFFFF);
		}
		super.extractRenderState(g, mouseX, mouseY, partial);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double sx, double sy) {
		int view = panelH() - 56;
		scroll = (int) Math.clamp(scroll - sy * 14, 0, Math.max(0, contentHeight - view));
		return true;
	}
}
