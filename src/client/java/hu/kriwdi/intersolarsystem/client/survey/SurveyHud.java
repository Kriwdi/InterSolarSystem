package hu.kriwdi.intersolarsystem.client.survey;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.survey.HoloMap;
import hu.kriwdi.intersolarsystem.survey.SurveyPayloads;

/** The minimap (bottom right, while a holomap is carried) and the scanner's guide (a compass strip at the top). */
public final class SurveyHud {
	private SurveyHud() {
	}

	public static final class MiniMap implements HudElement {
		static final int SIZE = 84;
		/** Pixels per block: the minimap spans 168 blocks. */
		static final double PPB = 0.5;

		public static HudLayout.Box box(int w, int h) {
			return new HudLayout.Box(w - SIZE - 8, h - SIZE - 40, SIZE + 4, SIZE + 14);
		}

		public static boolean live() {
			Minecraft mc = Minecraft.getInstance();
			return mc.player != null && SurveyClient.carries()
					&& SurveyClient.world.equals(SurveyClient.currentWorld()) && !SurveyClient.CELLS.isEmpty()
					// Not under the full map: both share one texture, and would rebuild it every frame by turns.
					&& !(mc.gui.screen() instanceof HoloMapScreen);
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
			if (!live()) {
				return;
			}
			Minecraft mc = Minecraft.getInstance();
			var player = mc.player;
			HudLayout.Box b = box(g.guiWidth(), g.guiHeight());
			int x0 = b.x() + 2;
			int y0 = b.y() + 2;
			ShipPanel.display(g, x0, y0, SIZE, SIZE);
			g.fill(x0, y0, x0 + SIZE, y0 + SIZE, 0xFF04121A);
			g.enableScissor(x0, y0, x0 + SIZE, y0 + SIZE);
			double px = player.getX();
			double pz = player.getZ();
			Identifier tex = SurveyClient.texture(player.getBlockX() >> 4, player.getBlockZ() >> 4,
					SurveyClient.holo);
			float scale = (float) (4.0 * PPB);
			g.pose().pushMatrix();
			g.pose().translate((float) (x0 + SIZE / 2.0 + (SurveyClient.texX() - px) * PPB),
					(float) (y0 + SIZE / 2.0 + (SurveyClient.texZ() - pz) * PPB));
			g.pose().scale(scale, scale);
			g.blit(RenderPipelines.GUI_TEXTURED, tex, 0, 0, 0.0F, 0.0F, SurveyClient.TEX, SurveyClient.TEX,
					SurveyClient.TEX, SurveyClient.TEX);
			g.pose().popMatrix();
			long time = mc.level == null ? 0 : mc.level.getGameTime();
			SurveyPayloads.Open data = SurveyClient.last;
			if (data != null && data.world().equals(SurveyClient.world)) {
				for (SurveyPayloads.Marker m : data.markers()) {
					int sx = (int) Math.round(x0 + SIZE / 2.0 + (m.x() - px) * PPB);
					int sy = (int) Math.round(y0 + SIZE / 2.0 + (m.z() - pz) * PPB);
					if (m.radius() > 0) {
						HoloMapScreen.ring(g, sx, sy, m.radius() * PPB, m.colour(), time);
					} else if (m.kind() != HoloMap.PLAYER) {
						// Markers off the edge sit on it, so one sees which way they are.
						int cx = Mth.clamp(sx, x0 + 3, x0 + SIZE - 4);
						int cy = Mth.clamp(sy, y0 + 3, y0 + SIZE - 4);
						HoloMapScreen.icon(g, m.kind(), cx, cy, m.colour());
					}
				}
			}
			if (SurveyClient.track != null) {
				int sx = Mth.clamp((int) Math.round(x0 + SIZE / 2.0 + (SurveyClient.track.x() - px) * PPB), x0 + 2,
						x0 + SIZE - 3);
				int sy = Mth.clamp((int) Math.round(y0 + SIZE / 2.0 + (SurveyClient.track.z() - pz) * PPB), y0 + 2,
						y0 + SIZE - 3);
				g.fill(sx - 2, sy - 2, sx + 3, sy + 3, (time / 5) % 2 == 0 ? 0xFFFFFFFF : SurveyClient.track.colour());
			}
			HoloMapScreen.arrow(g, x0 + SIZE / 2, y0 + SIZE / 2, player.getYRot(), 0xFF7FFFD4);
			g.disableScissor();
			g.text(mc.font, Component.translatable("hud.intersolarsystem.minimap", player.getBlockX(),
					player.getBlockZ()), x0, y0 + SIZE + 3, ShipPanel.HINT);
			g.text(mc.font, "N", x0 + SIZE / 2 - 2, y0 + 2, 0xC0FFFFFF);
		}
	}

	/** The scanner's guide: a compass strip with the target on it, and how far and how deep it is. */
	public static final class Guide implements HudElement {
		static final int W = 180;

		public static HudLayout.Box box(int w, int h) {
			return new HudLayout.Box(w / 2 - W / 2, 4, W, 30);
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
			Minecraft mc = Minecraft.getInstance();
			SurveyPayloads.Track t = SurveyClient.track;
			if (t == null || mc.player == null) {
				return;
			}
			HudLayout.Box b = box(g.guiWidth(), g.guiHeight());
			int x0 = b.x();
			int y0 = b.y();
			g.fill(x0, y0, x0 + W, y0 + 12, 0x90000000);
			float yaw = Mth.wrapDegrees(mc.player.getYRot());
			// Cardinal ticks: 90 degrees of view across the strip each way.
			String[] names = {"S", "W", "N", "E"};
			for (int k = 0; k < 4; k++) {
				float diff = Mth.wrapDegrees(k * 90.0F - yaw);
				if (Math.abs(diff) < 90) {
					int x = x0 + W / 2 + Math.round(diff / 90.0F * (W / 2 - 6));
					g.text(mc.font, names[k], x - 2, y0 + 2, 0xFFB8C4CC);
				}
			}
			for (int a = 0; a < 360; a += 15) {
				float diff = Mth.wrapDegrees(a - yaw);
				if (Math.abs(diff) < 90 && a % 90 != 0) {
					int x = x0 + W / 2 + Math.round(diff / 90.0F * (W / 2 - 6));
					g.fill(x, y0 + 8, x + 1, y0 + 11, 0x80FFFFFF);
				}
			}
			double dx = t.x() + 0.5 - mc.player.getX();
			double dz = t.z() + 0.5 - mc.player.getZ();
			// The bearing in Minecraft's yaw: 0 south, 90 west.
			float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float diff = Mth.wrapDegrees(bearing - yaw);
			int tx = x0 + W / 2 + Math.round(Mth.clamp(diff, -90.0F, 90.0F) / 90.0F * (W / 2 - 6));
			int c = t.colour();
			g.fill(tx - 3, y0 + 1, tx + 4, y0 + 11, 0xFF000000);
			g.fill(tx - 2, y0 + 2, tx + 3, y0 + 10, c);
			g.fill(x0 + W / 2, y0, x0 + W / 2 + 1, y0 + 12, 0xFFFFFFFF);
			int dist = (int) Math.round(Math.hypot(dx, dz));
			int dy = t.y() - mc.player.getBlockY();
			Component depth = Math.abs(dy) < 2 ? Component.translatable("scanner.intersolarsystem.level")
					: Component.translatable(dy < 0 ? "scanner.intersolarsystem.below"
							: "scanner.intersolarsystem.above", Math.abs(dy));
			Component line = Component.translatable(t.exact() ? "hud.intersolarsystem.guide"
					: "hud.intersolarsystem.guide_rough", t.label(), dist, depth);
			g.centeredText(mc.font, line, x0 + W / 2, y0 + 15, ShipPanel.TEXT);
		}
	}
}
