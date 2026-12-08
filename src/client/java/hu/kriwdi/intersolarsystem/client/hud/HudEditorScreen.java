package hu.kriwdi.intersolarsystem.client.hud;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * Drag a HUD piece to move it, scroll over it to resize it, right-click it to hide or show it. The real HUD keeps
 * drawing under this screen (no blur), so the pieces move live; a piece with nothing to show right now gets a
 * placeholder box.
 */
public class HudEditorScreen extends Screen {
	private static final int SNAP = 4;
	private final Screen parent;
	private HudLayout.Slot dragging;
	private double grabX;
	private double grabY;
	private int startDx;
	private int startDy;

	public HudEditorScreen(Screen parent) {
		super(Component.translatable("hud.intersolarsystem.editor"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int cx = width / 2;
		int y = height / 2 + 30;
		addRenderableWidget(Button.builder(Component.translatable("hud.intersolarsystem.reset"), b -> {
			for (HudLayout.Slot slot : HudLayout.slots()) {
				slot.reset();
			}
			HudLayout.save();
		}).bounds(cx - 102, y, 100, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
				.bounds(cx + 2, y, 100, 20).build());
	}

	@Override
	public void onClose() {
		HudLayout.save();
		minecraft.setScreenAndShow(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		// No blur, no dimming: the HUD under this screen is what is being edited.
	}

	private HudLayout.Slot at(double mx, double my) {
		HudLayout.Slot hit = null;
		for (HudLayout.Slot slot : HudLayout.slots()) {
			HudLayout.Box b = slot.placed(width, height);
			if (mx >= b.x() && mx < b.x() + b.w() && my >= b.y() && my < b.y() + b.h()) {
				hit = slot;
			}
		}
		return hit;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		HudLayout.Slot hover = dragging != null ? dragging : at(mouseX, mouseY);
		for (HudLayout.Slot slot : HudLayout.slots()) {
			HudLayout.Box b = slot.placed(width, height);
			boolean on = slot == hover;
			int edge = !slot.visible ? 0xA0FF5555 : on ? 0xFFFFFFFF : 0x90FFFFFF;
			if (!slot.visible || !slot.live()) {
				g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), slot.visible ? 0x40303A48 : 0x40551111);
			} else if (on) {
				g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), 0x20FFFFFF);
			}
			g.outline(b.x(), b.y(), b.w(), b.h(), edge);
			Component name = Component.translatable("hud.intersolarsystem.slot." + slot.key);
			if (!slot.visible) {
				name = Component.translatable("hud.intersolarsystem.hidden", name);
			}
			int lw = font.width(name) + 4;
			int ly = b.y() >= 11 ? b.y() - 10 : b.y() + b.h() + 1;
			g.fill(b.x(), ly, b.x() + lw, ly + 10, 0xC0000000);
			g.text(font, name, b.x() + 2, ly + 1, slot.visible ? 0xFFFFFFFF : 0xFFFF8888, false);
		}
		int cx = width / 2;
		int y = height / 2 - 30;
		g.fill(cx - 130, y - 6, cx + 130, y + 54, 0xC0101418);
		g.outline(cx - 130, y - 6, 260, 60, 0x50FFFFFF);
		g.centeredText(font, title.copy().withStyle(ChatFormatting.BOLD), cx, y, 0xFF4FC3F7);
		g.centeredText(font, Component.translatable("hud.intersolarsystem.help1"), cx, y + 14, 0xFFD0D6DE);
		g.centeredText(font, Component.translatable("hud.intersolarsystem.help2"), cx, y + 26, 0xFFD0D6DE);
		if (hover != null) {
			String info = Math.round(hover.scale * 100) + "%";
			g.centeredText(font, Component.translatable("hud.intersolarsystem.slot." + hover.key)
					.append(" • " + info), cx, y + 40, 0xFFF2B233);
		}
		super.extractRenderState(g, mouseX, mouseY, partial);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		HudLayout.Slot slot = at(event.x(), event.y());
		if (slot == null) {
			return false;
		}
		if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			slot.visible = !slot.visible;
			return true;
		}
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			dragging = slot;
			grabX = event.x();
			grabY = event.y();
			startDx = slot.dx;
			startDy = slot.dy;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) {
			return super.mouseDragged(event, dx, dy);
		}
		HudLayout.Box base = dragging.base(width, height);
		int w = Math.round(base.w() * dragging.scale);
		int h = Math.round(base.h() * dragging.scale);
		int nx = base.x() + startDx + (int) Math.round(event.x() - grabX);
		int ny = base.y() + startDy + (int) Math.round(event.y() - grabY);
		// Keep it on screen, and let it click onto the screen edges.
		nx = Math.clamp(nx, 0, Math.max(0, width - w));
		ny = Math.clamp(ny, 0, Math.max(0, height - h));
		if (nx < SNAP) {
			nx = 0;
		} else if (nx > width - w - SNAP) {
			nx = width - w;
		}
		if (ny < SNAP) {
			ny = 0;
		} else if (ny > height - h - SNAP) {
			ny = height - h;
		}
		dragging.dx = nx - base.x();
		dragging.dy = ny - base.y();
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (dragging != null) {
			dragging = null;
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double sx, double sy) {
		HudLayout.Slot slot = at(x, y);
		if (slot == null || sy == 0) {
			return false;
		}
		slot.scale = Math.clamp(Math.round((slot.scale + (sy > 0 ? 0.1F : -0.1F)) * 10) / 10.0F, 0.5F, 2.0F);
		return true;
	}

	/** For the client game test: move a piece without a mouse. */
	public static void place(String key, int dx, int dy, float scale) {
		HudLayout.Slot slot = HudLayout.slot(key);
		if (slot != null) {
			slot.dx = dx;
			slot.dy = dy;
			slot.scale = scale;
		}
	}
}
