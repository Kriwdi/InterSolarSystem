package hu.kriwdi.intersolarsystem.client.vehicle;

import java.util.Locale;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.vehicle.Rover;

/** The rover's dashboard, while riding one: speed, battery (and whether it is charging), headlights, cargo. */
public final class RoverHudElement implements HudElement {
	private static final int WIDTH = 120;
	private static final int HEIGHT = 46;

	public static HudLayout.Box box(int w, int h) {
		return new HudLayout.Box(Math.max(2, w / 2 - 91 - WIDTH - 6), h - HEIGHT - 2, WIDTH, HEIGHT);
	}

	public static boolean live() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && player.getVehicle() instanceof Rover;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !(mc.player.getVehicle() instanceof Rover rover)) {
			return;
		}
		Font font = mc.font;
		HudLayout.Box b = box(g.guiWidth(), g.guiHeight());
		int x = b.x();
		int y = b.y();
		g.fill(x, y, x + WIDTH, y + HEIGHT, 0x90000000);
		// Speed: blocks per tick to km/h.
		int kmh = Math.round(Math.abs(rover.syncedSpeed()) * 20.0F * 3.6F);
		g.text(font, String.format(Locale.ROOT, "%d", kmh), x + 4, y + 4, 0xFFFFFFFF);
		g.text(font, Component.translatable("hud.intersolarsystem.rover.kmh"), x + 6 + font.width(kmh + ""), y + 4,
				0xFFA0A0A0);
		int right = x + WIDTH - 4;
		for (String flag : new String[] {"lights", "drill", "tow"}) {
			boolean on = switch (flag) {
				case "lights" -> rover.lightsOn();
				case "drill" -> rover.drilling();
				default -> rover.towing();
			};
			if (on) {
				Component label = Component.translatable("hud.intersolarsystem.rover." + flag);
				right -= font.width(label);
				g.text(font, label, right, y + 4, flag.equals("lights") ? 0xFFFFE070 : 0xFFFF9A40);
				right -= 4;
			}
		}
		// Battery.
		float charge = rover.charge();
		int colour = charge < 0.1F ? 0xFFFF5555 : charge < 0.3F ? 0xFFFFAA33 : 0xFF66DD66;
		int barX = x + 4;
		int barY = y + 16;
		int barW = WIDTH - 48;
		g.fill(barX, barY, barX + barW, barY + 6, 0xFF333333);
		g.fill(barX, barY, barX + Math.round(barW * charge), barY + 6, colour);
		g.fill(barX + barW, barY + 2, barX + barW + 2, barY + 4, 0xFF333333);
		boolean solar = rover.kind().solarRoof() && rover.level().canSeeSky(rover.blockPosition().above(2))
				&& hu.kriwdi.intersolarsystem.body.Climate.daylight(rover.level()) > 0.2F;
		g.text(font, Math.round(charge * 100) + "%" + (solar ? " ☀" : ""), barX + barW + 5, barY - 1, colour);
		// Cargo and the keys.
		g.text(font, Component.translatable("hud.intersolarsystem.rover.cargo", rover.cargoUsed(),
				rover.kind().cargoSlots()), x + 4, y + 26, 0xFFC8C8C8);
		g.text(font, Component.translatable("hud.intersolarsystem.rover.keys"), x + 4, y + 36, 0xFF808080);
	}
}
