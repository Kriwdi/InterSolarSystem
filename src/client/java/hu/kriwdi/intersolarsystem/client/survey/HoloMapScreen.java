package hu.kriwdi.intersolarsystem.client.survey;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.survey.HoloMap;
import hu.kriwdi.intersolarsystem.survey.SurveyPayloads;

/**
 * The holomap: the charted ground (in hologram blue, or in its own colours), a grid every 256 blocks, the markers,
 * and you as an arrow. Drag to pan, scroll to zoom; right click sets a waypoint (or removes the one under the
 * cursor), shift + right click on a waypoint has the scanner's guide point to it. The side column: where you are,
 * what is under the cursor, a legend of what is on the map.
 */
public class HoloMapScreen extends Screen {
	/** Pixels per block at each zoom step. */
	private static final double[] ZOOMS = {0.125, 0.25, 0.5, 1.0, 2.0};
	private static final int SIDE = 150;
	private static final int RIGHT_BUTTON = 2;
	/** Tests: the screen open now. */
	public static HoloMapScreen current;

	private SurveyPayloads.Open data;
	private double viewX;
	private double viewZ;
	private int zoom = 2;
	private boolean dragging;
	private int requestedCx;
	private int requestedCz;

	public HoloMapScreen(SurveyPayloads.Open data) {
		super(Component.translatable("screen.intersolarsystem.holomap"));
		this.data = data;
		var player = Minecraft.getInstance().player;
		if (player != null) {
			viewX = player.getX();
			viewZ = player.getZ();
		}
		requestedCx = (int) Math.floor(viewX) >> 4;
		requestedCz = (int) Math.floor(viewZ) >> 4;
		current = this;
	}

	void refresh(SurveyPayloads.Open data) {
		this.data = data;
	}

	public int markerCount() {
		return data.markers().size();
	}

	private int panelL() {
		return 10;
	}

	private int panelT() {
		return 8;
	}

	private int panelW() {
		return width - 20;
	}

	private int panelH() {
		return height - 16;
	}

	private int mapX() {
		return panelL() + 8;
	}

	private int mapY() {
		return panelT() + 36;
	}

	private int mapW() {
		return panelW() - SIDE - 24;
	}

	private int mapH() {
		return panelH() - 44;
	}

	private double ppb() {
		return ZOOMS[zoom];
	}

	private int sx(double x) {
		return (int) Math.round(mapX() + mapW() / 2.0 + (x - viewX) * ppb());
	}

	private int sy(double z) {
		return (int) Math.round(mapY() + mapH() / 2.0 + (z - viewZ) * ppb());
	}

	private double bx(double mx) {
		return viewX + (mx - mapX() - mapW() / 2.0) / ppb();
	}

	private double bz(double my) {
		return viewZ + (my - mapY() - mapH() / 2.0) / ppb();
	}

	private boolean onMap(double mx, double my) {
		return ShipPanel.inside(mx, my, mapX(), mapY(), mapW(), mapH());
	}

	private static final String[] BUTTONS = {"centre", "colours", "zoom_in", "zoom_out"};

	private int[] buttonAt(int i) {
		int x = mapX() + mapW() + 10;
		int w = (SIDE - 4) / 2;
		return new int[] {x + (i % 2) * (w + 4), panelT() + panelH() - 48 + (i / 2) * 22, w};
	}

	// ---- input

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		for (int i = 0; i < BUTTONS.length; i++) {
			int[] b = buttonAt(i);
			if (ShipPanel.inside(mx, my, b[0], b[1], b[2], 18)) {
				press(i);
				return true;
			}
		}
		if (onMap(mx, my)) {
			if (event.button() == RIGHT_BUTTON) {
				SurveyPayloads.Marker m = markerAt(mx, my);
				if (m != null && m.kind() == HoloMap.WAYPOINT) {
					boolean shift = Minecraft.getInstance().hasShiftDown();
					ClientPlayNetworking.send(new SurveyPayloads.Request(shift ? 4 : 2, 0, 0, m.id()));
				} else {
					ClientPlayNetworking.send(new SurveyPayloads.Request(1, (int) Math.floor(bx(mx)),
							(int) Math.floor(bz(my)), 0));
				}
				return true;
			}
			dragging = true;
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging) {
			viewX -= dx / ppb();
			viewZ -= dy / ppb();
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (dragging) {
			dragging = false;
			askAround();
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
		if (onMap(mx, my) && scrollY != 0) {
			// Zoom about the cursor.
			double bx = bx(mx);
			double bz = bz(my);
			zoom = Math.clamp(zoom + (scrollY > 0 ? 1 : -1), 0, ZOOMS.length - 1);
			viewX = bx - (mx - mapX() - mapW() / 2.0) / ppb();
			viewZ = bz - (my - mapY() - mapH() / 2.0) / ppb();
			askAround();
			return true;
		}
		return super.mouseScrolled(mx, my, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (minecraft != null && minecraft.options.keyInventory.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	public void press(int i) {
		switch (i) {
			case 0 -> {
				var player = Minecraft.getInstance().player;
				if (player != null) {
					viewX = player.getX();
					viewZ = player.getZ();
				}
			}
			case 1 -> SurveyClient.holo = !SurveyClient.holo;
			case 2 -> zoom = Math.min(ZOOMS.length - 1, zoom + 1);
			default -> zoom = Math.max(0, zoom - 1);
		}
		askAround();
	}

	/** The map was moved far from where its chunks were last asked for: ask for the ground round here. */
	private void askAround() {
		int cx = (int) Math.floor(viewX) >> 4;
		int cz = (int) Math.floor(viewZ) >> 4;
		if (Math.abs(cx - requestedCx) > 20 || Math.abs(cz - requestedCz) > 20) {
			requestedCx = cx;
			requestedCz = cz;
			ClientPlayNetworking.send(new SurveyPayloads.Request(0, (int) viewX, (int) viewZ, 0));
		}
	}

	@Override
	public void onClose() {
		current = null;
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	// ---- markers

	private SurveyPayloads.Marker markerAt(double mx, double my) {
		SurveyPayloads.Marker best = null;
		double bestD = 7.0;
		for (SurveyPayloads.Marker m : data.markers()) {
			double d = Math.hypot(sx(m.x()) - mx, sy(m.z()) - my);
			if (m.radius() > 0) {
				// An area: hovering anywhere inside it.
				d = d <= m.radius() * ppb() ? 6.0 : 99.0;
			}
			if (d < bestD) {
				bestD = d;
				best = m;
			}
		}
		return best;
	}

	/** Little pixel icons, 7 by 7, per marker kind. */
	private static final String[][] ICONS = {
			{}, // unused
			{"..###..", ".#####.", "#######", "#######", "#######", ".#####.", "..###.."}, // crew
			{"...#...", "..###..", ".#####.", "#######", "...#...", "..###..", ".##.##."}, // ship
			{"...#...", "..#.#..", ".#...#.", "#..#..#", ".#...#.", "..#.#..", "...#..."}, // site
			{"...#...", "..###..", ".#####.", "#######", ".#.#.#.", ".#...#.", ".#####."}, // camp
			{"#######", "#.....#", "#.....#", "#.....#", "#######", "#......", "#......"}, // waypoint (flag)
			{"...#...", "..###..", ".##.##.", "##...##", ".##.##.", "..###..", "...#..."}, // deposit
			{}, // signal: an area
			{"#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#"}, // expedition (found)
			{".#####.", "#.#.#.#", "#######", ".#####.", ".#.#.#.", ".......", "......."}, // death
			{"...#...", "...#...", "..###..", "#######", "..###..", "...#...", "...#..."}, // wreck
	};

	static void icon(GuiGraphicsExtractor g, int kind, int x, int y, int colour) {
		if (kind <= 0 || kind >= ICONS.length || ICONS[kind].length == 0) {
			return;
		}
		String[] rows = ICONS[kind];
		for (int j = 0; j < 7; j++) {
			for (int i = 0; i < 7; i++) {
				if (rows[j].charAt(i) == '#') {
					g.fill(x - 3 + i, y - 3 + j, x - 2 + i, y - 2 + j, colour);
				} else if (isEdge(rows, i, j)) {
					g.fill(x - 3 + i, y - 3 + j, x - 2 + i, y - 2 + j, 0xC0000000);
				}
			}
		}
	}

	private static boolean isEdge(String[] rows, int i, int j) {
		for (int dj = -1; dj <= 1; dj++) {
			for (int di = -1; di <= 1; di++) {
				int a = i + di;
				int b = j + dj;
				if (a >= 0 && b >= 0 && a < 7 && b < 7 && rows[b].charAt(a) == '#') {
					return true;
				}
			}
		}
		return false;
	}

	/** A dashed circle (a signal heard but not placed), breathing slowly. */
	static void ring(GuiGraphicsExtractor g, int cx, int cy, double r, int colour, long time) {
		int n = (int) Math.max(24, Math.min(180, r * 0.8));
		int alpha = 0x60 + (int) (0x50 * (0.5 + 0.5 * Math.sin(time / 8.0)));
		int c = (alpha << 24) | (colour & 0xFFFFFF);
		for (int k = 0; k < n; k++) {
			if (k % 3 == 2) {
				continue;
			}
			double a = Math.PI * 2 * k / n;
			int x = cx + (int) Math.round(Math.cos(a) * r);
			int y = cy + (int) Math.round(Math.sin(a) * r);
			g.fill(x, y, x + 2, y + 2, c);
		}
		g.fill(cx - 1, cy - 1, cx + 2, cy + 2, c);
	}

	/** You: an arrow the way you face. */
	static void arrow(GuiGraphicsExtractor g, int x, int y, float yaw, int colour) {
		double a = Math.toRadians(yaw);
		double fx = -Math.sin(a);
		double fz = Math.cos(a);
		for (int k = -2; k <= 5; k++) {
			int px = x + (int) Math.round(fx * k);
			int py = y + (int) Math.round(fz * k);
			int w = k < 0 ? 2 : Math.max(0, 3 - k / 2);
			g.fill(px - w, py - w, px + w + 1, py + w + 1, k == 5 ? 0xFFFFFFFF : colour);
		}
		g.fill(x - 1, y - 1, x + 2, y + 2, 0xFF000000);
	}

	// ---- drawing

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		Minecraft mc = Minecraft.getInstance();
		Font font = this.font;
		int l = panelL();
		int t = panelT();
		ShipPanel.panel(g, font, l, t, panelW(), panelH(), Component.translatable("screen.intersolarsystem.holomap"
				+ ".title", data.title()), Component.translatable("screen.intersolarsystem.holomap.hint"));
		int mx0 = mapX();
		int my0 = mapY();
		int mw = mapW();
		int mh = mapH();
		ShipPanel.display(g, mx0, my0, mw, mh);
		g.fill(mx0, my0, mx0 + mw, my0 + mh, SurveyClient.holo ? 0xFF04121A : 0xFF0B0C0E);
		g.enableScissor(mx0, my0, mx0 + mw, my0 + mh);
		// The ground.
		int ccx = (int) Math.floor(viewX) >> 4;
		int ccz = (int) Math.floor(viewZ) >> 4;
		Identifier tex = SurveyClient.texture(ccx, ccz, SurveyClient.holo);
		float scale = (float) (4.0 * ppb());
		g.pose().pushMatrix();
		g.pose().translate((float) (mx0 + mw / 2.0 + (SurveyClient.texX() - viewX) * ppb()),
				(float) (my0 + mh / 2.0 + (SurveyClient.texZ() - viewZ) * ppb()));
		g.pose().scale(scale, scale);
		g.blit(RenderPipelines.GUI_TEXTURED, tex, 0, 0, 0.0F, 0.0F, SurveyClient.TEX, SurveyClient.TEX,
				SurveyClient.TEX, SurveyClient.TEX);
		g.pose().popMatrix();
		// The grid, every 256 blocks (every 64 when zoomed in), and the world's border.
		int step = ppb() >= 1.0 ? 64 : 256;
		int gridColour = SurveyClient.holo ? 0x3038D8FF : 0x30FFFFFF;
		double left = bx(mx0);
		double top = bz(my0);
		for (int x = (int) Math.floor(left / step) * step; sx(x) < mx0 + mw; x += step) {
			g.fill(sx(x), my0, sx(x) + 1, my0 + mh, gridColour);
		}
		for (int z = (int) Math.floor(top / step) * step; sy(z) < my0 + mh; z += step) {
			g.fill(mx0, sy(z), mx0 + mw, sy(z) + 1, gridColour);
		}
		int half = data.size() / 2;
		int bc = 0x90FF5A3C;
		g.fill(sx(-half), sy(-half), sx(half), sy(-half) + 1, bc);
		g.fill(sx(-half), sy(half), sx(half), sy(half) + 1, bc);
		g.fill(sx(-half), sy(-half), sx(-half) + 1, sy(half), bc);
		g.fill(sx(half), sy(-half), sx(half) + 1, sy(half), bc);
		long time = mc.level == null ? 0 : mc.level.getGameTime();
		// Areas first, points over them.
		for (SurveyPayloads.Marker m : data.markers()) {
			if (m.radius() > 0) {
				ring(g, sx(m.x()), sy(m.z()), m.radius() * ppb(), m.colour(), time);
			}
		}
		for (SurveyPayloads.Marker m : data.markers()) {
			if (m.radius() > 0) {
				continue;
			}
			icon(g, m.kind(), sx(m.x()), sy(m.z()), m.colour());
			if (m.kind() == HoloMap.WAYPOINT) {
				g.text(font, HoloMap.letter(m.id()), sx(m.x()) + 1, sy(m.z()) - 11, 0xFFFFFFFF);
			}
		}
		// The guide's target.
		if (SurveyClient.track != null && SurveyClient.track.world().equals(data.world())) {
			int tx = sx(SurveyClient.track.x());
			int ty = sy(SurveyClient.track.z());
			int c = (time / 5) % 2 == 0 ? 0xFFFFFFFF : SurveyClient.track.colour();
			g.fill(tx - 5, ty, tx + 6, ty + 1, c);
			g.fill(tx, ty - 5, tx + 1, ty + 6, c);
		}
		var player = mc.player;
		if (player != null) {
			arrow(g, sx(player.getX()), sy(player.getZ()), player.getYRot(), 0xFF7FFFD4);
		}
		g.disableScissor();
		// North, in the corner.
		g.text(font, Component.translatable("screen.intersolarsystem.holomap.north"), mx0 + mw - 12, my0 + 4,
				ShipPanel.TEXT);
		drawSide(g, mouseX, mouseY);
		// The tooltip of what is under the cursor.
		SurveyPayloads.Marker hover = onMap(mouseX, mouseY) ? markerAt(mouseX, mouseY) : null;
		if (hover != null) {
			List<Component> lines = new ArrayList<>();
			lines.add(hover.label());
			lines.add(hover.detail());
			if (player != null) {
				int d = (int) Math.round(Math.hypot(hover.x() - player.getX(), hover.z() - player.getZ()));
				lines.add(Component.translatable("screen.intersolarsystem.holomap.distance", d));
			}
			tooltip(g, lines, mouseX + 10, mouseY + 4);
		}
	}

	private void tooltip(GuiGraphicsExtractor g, List<Component> lines, int x, int y) {
		int w = 0;
		for (Component c : lines) {
			w = Math.max(w, font.width(c));
		}
		int h = lines.size() * 10 + 4;
		x = Math.min(x, width - w - 8);
		y = Math.min(y, height - h - 4);
		g.fill(x - 3, y - 3, x + w + 3, y + h, 0xF0101820);
		g.fill(x - 3, y - 3, x + w + 3, y - 2, 0xFF38D8FF);
		for (int i = 0; i < lines.size(); i++) {
			g.text(font, lines.get(i), x, y + i * 10, i == 0 ? 0xFFFFFFFF : ShipPanel.HINT);
		}
	}

	private void drawSide(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		int x = mapX() + mapW() + 10;
		int y = mapY();
		var player = Minecraft.getInstance().player;
		g.text(font, Component.translatable("screen.intersolarsystem.holomap.charted", data.charted()), x, y,
				ShipPanel.TEXT);
		y += 12;
		if (player != null) {
			g.text(font, Component.translatable("screen.intersolarsystem.holomap.you", player.getBlockX(),
					player.getBlockZ()), x, y, ShipPanel.HINT);
			y += 10;
		}
		if (onMap(mouseX, mouseY)) {
			g.text(font, Component.translatable("screen.intersolarsystem.holomap.cursor", (int) Math.floor(bx(mouseX)),
					(int) Math.floor(bz(mouseY))), x, y, ShipPanel.HINT);
		}
		y += 10;
		g.text(font, Component.translatable("screen.intersolarsystem.holomap.scale", (int) Math.round(64 / ppb())),
				x, y, ShipPanel.HINT);
		y += 16;
		g.text(font, Component.translatable("screen.intersolarsystem.holomap.legend"), x, y, ShipPanel.WARN);
		y += 12;
		int[] counts = new int[ICONS.length];
		for (SurveyPayloads.Marker m : data.markers()) {
			if (m.kind() > 0 && m.kind() < counts.length) {
				counts[m.kind()]++;
			}
		}
		int[] colours = {0, 0xFF7FD8FF, 0xFF5DFA98, 0xFFE8D27A, 0xFFFFB45A, 0xFFFFFFFF, 0xFFB0B0B0, 0xFFFF6A5A,
				0xFFF2E6A8, 0xFFFF4040, 0xFFC9A7FF};
		for (int k = 1; k < ICONS.length; k++) {
			if (y > buttonAt(0)[1] - 14) {
				break;
			}
			if (k == HoloMap.SIGNAL) {
				g.fill(x + 1, y + 1, x + 6, y + 6, 0x00000000);
				ring(g, x + 3, y + 3, 3, colours[k], 0);
			} else {
				icon(g, k, x + 3, y + 3, colours[k]);
			}
			g.text(font, Component.translatable("screen.intersolarsystem.holomap.kind." + k, counts[k]), x + 12, y,
					counts[k] > 0 ? ShipPanel.TEXT : ShipPanel.HINT);
			y += 11;
		}
		for (int i = 0; i < BUTTONS.length; i++) {
			int[] b = buttonAt(i);
			Component label = i == 1 ? Component.translatable(SurveyClient.holo ? "screen.intersolarsystem.holomap.terrain"
					: "screen.intersolarsystem.holomap.holo")
					: Component.translatable("screen.intersolarsystem.holomap." + BUTTONS[i]);
			ShipPanel.button(g, font, b[0], b[1], b[2], 18, label, ShipPanel.inside(mouseX, mouseY, b[0], b[1], b[2],
					18), 0xFF2F4A57);
		}
	}
}
