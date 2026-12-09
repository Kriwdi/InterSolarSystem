package hu.kriwdi.intersolarsystem.client.body;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.body.Body;
import hu.kriwdi.intersolarsystem.body.BodyState;
import hu.kriwdi.intersolarsystem.body.Exposure;
import hu.kriwdi.intersolarsystem.body.Infection;
import hu.kriwdi.intersolarsystem.body.MedicalItems;
import hu.kriwdi.intersolarsystem.body.SuitWear;
import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.client.weather.WeatherClient;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.weather.EarthWeather;
import hu.kriwdi.intersolarsystem.weather.Front;

/**
 * The body panel beside the hotbar: radiation dose (exact with a dosimeter, otherwise a rough reading and the clicks
 * of the rate), core temperature and where it is heading, weightlessness, a broken leg, the treatments working, and
 * the suit's integrity. Shows only what matters right now.
 */
public final class BodyHudElement implements HudElement {
	private static final int WIDTH = 124;
	private static final int PADDING = 3;
	private static final int BAR = 44;
	private static final int BACKGROUND = 0x90000000;
	private static final int TEXT = 0xFFE8E8E8;
	private static final int DIM = 0xFFA0A0A0;
	private static final int OK = 0xFF66DD66;
	private static final int WARN = 0xFFFFAA33;
	private static final int BAD = 0xFFFF5555;
	private static final int COLD = 0xFF66B8FF;

	private record Row(Component text, int colour, float bar, int barColour) {
	}

	public static HudLayout.Box box(int w, int h) {
		return new HudLayout.Box(Math.max(0, Math.min(w / 2 + 96, w - WIDTH - 2)), h - 70, WIDTH, 66);
	}

	public static boolean live() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && !player.isCreative() && !player.isSpectator() && !rows(player).isEmpty();
	}

	private static String clock(int seconds) {
		return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
	}

	private static List<Row> rows(LocalPlayer player) {
		BodyState s = Body.get(player);
		List<Row> rows = new ArrayList<>();
		long time = player.level().getGameTime();
		// The weather outside (Earth).
		Front front = WeatherClient.front();
		if (front != Front.CLEAR) {
			EarthWeather.Feel feel = player.getAttachedOrElse(EarthWeather.FEEL, EarthWeather.Feel.NONE);
			rows.add(new Row(Component.translatable("hud.intersolarsystem.body.weather",
					Component.translatable(front.key("name")),
					Component.translatable(feel.open() ? "hud.intersolarsystem.body.weather.open"
							: "hud.intersolarsystem.body.weather.sheltered")),
					feel.open() ? WARN : DIM, WeatherClient.strength(), feel.open() ? WARN : DIM));
		}
		// An infection, once it shows.
		int sick = s.infectionStage();
		if (sick >= 1) {
			Infection.Germ germ = Infection.Germ.of(s.germ());
			int colour = sick >= 3 ? BAD : WARN;
			rows.add(new Row(Component.translatable("hud.intersolarsystem.body.infection",
					Component.translatable("body.intersolarsystem.germ." + germ.id()),
					Component.translatable("hud.intersolarsystem.body.infection." + sick)), colour,
					s.infection() / 100.0F, colour));
		}
		// Radiation.
		if (s.dose() >= 20.0F || s.rate() > 0.0F) {
			int stage = s.doseStage();
			int colour = stage >= 3 ? BAD : stage >= 1 ? WARN : s.rate() > 0.0F ? TEXT : DIM;
			Component text;
			if (MedicalItems.carriesDosimeter(player)) {
				text = Component.translatable("hud.intersolarsystem.body.dose_exact",
						String.format(Locale.ROOT, "%.0f", s.dose()),
						s.rate() > 0.0F ? String.format(Locale.ROOT, "+%.2f", s.rate()) : "-");
			} else {
				int clicks = s.rate() <= 0.0F ? 0 : s.rate() < 0.5F ? 1 : s.rate() < 5.0F ? 2 : 3;
				text = Component.translatable("hud.intersolarsystem.body.dose_rough",
						Component.translatable("body.intersolarsystem.stage." + stage), "▲".repeat(clicks));
			}
			rows.add(new Row(text, colour, Math.min(1.0F, s.dose() / BodyState.LETHAL_DOSE), colour));
			if (s.rate() > 0.0F) {
				Exposure.Source source = Exposure.Source.values()[Math.max(0,
						Math.min(Exposure.Source.values().length - 1, s.source()))];
				Component label = Component.translatable(source.key());
				if (source == Exposure.Source.SOLAR_WIND) {
					float wind = Exposure.solarWind(time);
					label = Component.translatable("hud.intersolarsystem.body.wind", label,
							Component.translatable(wind >= 1.4F ? "hud.intersolarsystem.body.wind.strong"
									: wind >= 0.9F ? "hud.intersolarsystem.body.wind.moderate"
									: "hud.intersolarsystem.body.wind.calm"));
				}
				rows.add(new Row(label, DIM, -1.0F, 0));
			}
		}
		// Temperature.
		float t = s.temp();
		boolean ambientHarsh = s.ambient() < 10.0F || s.ambient() > 28.0F;
		if (Math.abs(t - BodyState.NORMAL_TEMP) >= 0.4F || Math.abs(s.trend()) >= 0.004F || ambientHarsh) {
			String arrow = s.trend() >= 0.03F ? "⇈" : s.trend() >= 0.004F ? "↑"
					: s.trend() <= -0.03F ? "⇊" : s.trend() <= -0.004F ? "↓" : "";
			int colour = t <= 33.0F || t >= 41.0F ? BAD : t <= 35.0F ? COLD : t >= 38.5F ? WARN : TEXT;
			rows.add(new Row(Component.translatable("hud.intersolarsystem.body.temp",
					String.format(Locale.ROOT, "%.1f", t), arrow, String.format(Locale.ROOT, "%.0f", s.ambient())),
					colour, -1.0F, 0));
		}
		// Weightlessness.
		if (s.zeroG() >= 60) {
			int stage = s.deconditioning();
			Component text = Component.translatable("hud.intersolarsystem.body.zero_g", s.zeroG() / 60,
					s.trained() > 0 ? Component.translatable("hud.intersolarsystem.body.trained", clock(s.trained()))
							: Component.empty());
			rows.add(new Row(text, stage >= 2 ? BAD : stage >= 1 ? WARN : DIM,
					Math.min(1.0F, s.zeroG() / (float) BodyState.DECONDITION_SEVERE), stage >= 1 ? WARN : DIM));
		} else if (s.trained() > 0) {
			rows.add(new Row(Component.translatable("hud.intersolarsystem.body.trained", clock(s.trained())), DIM, -1.0F,
					0));
		}
		// A broken leg.
		if (s.fracture() > 0) {
			int left = s.splinted() ? s.fracture() / 4 : s.fracture();
			rows.add(new Row(Component.translatable(s.splinted() ? "hud.intersolarsystem.body.splinted"
					: "hud.intersolarsystem.body.fracture", clock(left)), s.splinted() ? WARN : BAD, -1.0F, 0));
		}
		// Treatments.
		List<Component> cures = new ArrayList<>();
		if (s.blocker() > 0) {
			cures.add(Component.translatable("hud.intersolarsystem.body.blocker", clock(s.blocker())));
		}
		if (s.purge() > 0) {
			cures.add(Component.translatable("hud.intersolarsystem.body.purge", clock(s.purge())));
		}
		if (s.cure() > 0) {
			cures.add(Component.translatable("hud.intersolarsystem.body.antibiotics", clock(s.cure())));
		}
		if (s.warmth() != 0) {
			cures.add(Component.translatable(s.warmth() > 0 ? "hud.intersolarsystem.body.heat_pack"
					: "hud.intersolarsystem.body.cool_pack", clock(Math.abs(s.warmth()))));
		}
		if (!cures.isEmpty()) {
			Component line = cures.get(0);
			for (int i = 1; i < cures.size(); i++) {
				line = Component.empty().append(line).append(" · ").append(cures.get(i));
			}
			rows.add(new Row(line, OK, -1.0F, 0));
		}
		// The suit.
		ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
		if (suit.getItem() == ModItems.SPACE_SUIT) {
			float integrity = SuitWear.integrity(suit);
			if (integrity < 0.995F) {
				int colour = integrity < SuitWear.FAILING ? BAD : integrity < 0.6F ? WARN : TEXT;
				rows.add(new Row(Component.translatable("hud.intersolarsystem.body.suit", Math.round(integrity * 100)),
						colour, integrity, colour));
			}
		}
		return rows;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || player.isCreative() || player.isSpectator()) {
			return;
		}
		List<Row> rows = rows(player);
		if (rows.isEmpty()) {
			return;
		}
		Font font = mc.font;
		HudLayout.Box b = box(g.guiWidth(), g.guiHeight());
		int line = font.lineHeight + 2;
		int height = rows.size() * line + 2 * PADDING;
		int top = b.y() + b.h() - height;
		g.fill(b.x(), top, b.x() + WIDTH, top + height, BACKGROUND);
		int y = top + PADDING;
		for (Row row : rows) {
			int textWidth = WIDTH - 2 * PADDING - (row.bar() >= 0.0F ? BAR + 4 : 0);
			String text = font.substrByWidth(row.text(), textWidth).getString();
			g.text(font, text, b.x() + PADDING, y + 1, row.colour());
			if (row.bar() >= 0.0F) {
				int bx = b.x() + WIDTH - PADDING - BAR;
				g.fill(bx, y + 3, bx + BAR, y + 7, 0xFF333333);
				g.fill(bx, y + 3, bx + Math.round(BAR * row.bar()), y + 7, row.barColour());
			}
			y += line;
		}
	}
}
