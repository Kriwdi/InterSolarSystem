package hu.kriwdi.intersolarsystem.client.weather;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.weather.Forecaster;

/**
 * The storm forecaster's countdown: a small chip at the top of the screen while one is carried or near. Amber with
 * the time to the next danger of this world, red (pulsing) while it is on, grey when the sky is quiet. The seconds
 * count down between the server's updates.
 */
public final class ForecastHud implements HudElement {
	private static final int W = 176;
	private static Forecaster.Payload last;
	private static long receivedAt;

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Forecaster.Payload.TYPE, (payload, context) -> context.client()
				.execute(() -> {
					last = payload.state() < 0 ? null : payload;
					receivedAt = System.currentTimeMillis();
				}));
		HudLayout.add("forecast", ModIds.id("forecast"), new ForecastHud(),
				(w, h) -> new HudLayout.Box((w - W) / 2, 3, W, 14), ForecastHud::live);
	}

	static boolean live() {
		return last != null && System.currentTimeMillis() - receivedAt < 4000;
	}

	public static void clear() {
		last = null;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (!live() || mc.player == null) {
			return;
		}
		Forecaster.Payload p = last;
		int elapsed = (int) ((System.currentTimeMillis() - receivedAt) / 1000);
		Forecaster.Payload shown = new Forecaster.Payload(p.hazard(), p.state(), Math.max(0, p.seconds() - elapsed));
		Font font = mc.font;
		Component text = Component.literal(p.state() == 0 ? "☀ " : "⚠ ").append(Forecaster.line(shown));
		int w = Math.min(W, font.width(text) + 12);
		int x = (g.guiWidth() - w) / 2;
		int y = 3;
		boolean pulse = p.state() == 2 && (System.currentTimeMillis() / 400) % 2 == 0;
		int edge = p.state() == 2 ? (pulse ? 0xFFEF5350 : 0xFFB71C1C) : p.state() == 1 ? 0xFFFFB74D : 0xFF607D8B;
		g.fill(x, y, x + w, y + 13, 0xC0101418);
		g.fill(x, y + 12, x + w, y + 13, edge);
		int colour = p.state() == 2 ? 0xFFFFCDD2 : p.state() == 1 ? 0xFFFFE0B2 : 0xFFB0BEC5;
		g.text(font, text, x + 6, y + 3, colour, false);
	}
}
