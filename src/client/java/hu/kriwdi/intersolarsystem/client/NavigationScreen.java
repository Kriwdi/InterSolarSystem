package hu.kriwdi.intersolarsystem.client;

import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.NavigationPayloads;
import hu.kriwdi.intersolarsystem.ship.ShipNavigation;
import hu.kriwdi.intersolarsystem.travel.CelestialBody;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;
import hu.kriwdi.intersolarsystem.travel.TravelMath;

/**
 * The navigation console's star map: the Solar System as an orrery strip, a list of destinations with their travel
 * times for this ship's engine and the current launch window, and the launch button. Times are recomputed every frame
 * from the server's clock, so the window countdown runs live.
 *
 * <p>The rows and the launch button are real widgets (mouse clicks go through the vanilla event path); the keyboard
 * works too: up/down select, Enter launches. A launch that is not possible says why instead of doing nothing.
 */
public class NavigationScreen extends Screen {
	private static final int WIDTH = 320;
	/** Full height; on short screens (big GUI scale) the map and the rows shrink so everything still fits. */
	private static final int FULL_HEIGHT = 274;
	private int panelHeight = FULL_HEIGHT;
	private int rowHeight = 12;
	private int mapHeight = 36;
	/** Rows shown at once; the list scrolls (wheel, arrow keys, scroll bar) when more worlds are known. */
	private int visibleRows = 12;
	private int scroll;
	private static final Map<String, Integer> COLOURS = Map.ofEntries(
			Map.entry("earth", 0xFF3D7BD9), Map.entry("earth_orbit", 0xFF9FC4FF), Map.entry("moon", 0xFFC9C9C9), Map.entry("venus", 0xFFE3C27A),
			Map.entry("mercury", 0xFF9E8F80), Map.entry("mars", 0xFFD0603A), Map.entry("ceres", 0xFF8A857C),
			Map.entry("jupiter", 0xFFD9A877), Map.entry("saturn", 0xFFE8D29A), Map.entry("uranus", 0xFF9FE0E6),
			Map.entry("neptune", 0xFF4C6FE0), Map.entry("mothership", 0xFFE3A22A), Map.entry("ganymede", 0xFF8A7E70),
			Map.entry("callisto", 0xFF5A5046), Map.entry("saturn_rings", 0xFFD8E4EA), Map.entry("titan", 0xFFC8903C),
			Map.entry("enceladus", 0xFFF4F8FA), Map.entry("miranda", 0xFFA7ACB0), Map.entry("titania", 0xFF948F86),
			Map.entry("triton", 0xFFD8C6C2), Map.entry("nameless", 0xFF55504A),
			Map.entry("pluto", 0xFFE0C9A6), Map.entry("charon", 0xFF9A928A), Map.entry("kuiper_belt", 0xFFA0624A),
			Map.entry("oort_cloud", 0xFF8EA6C8), Map.entry("proxima_b", 0xFF6FCF8A), Map.entry("proxima_c", 0xFFB07A52),
			Map.entry("proxima_d", 0xFF8A3A22), Map.entry("umbra", 0xFF6A4CC8),
			Map.entry("sun", 0xFFFFC040), Map.entry("rime", 0xFFB8D8E8), Map.entry("hollow", 0xFF7A5A8A),
			Map.entry("deep_1", 0xFFC8683A), Map.entry("deep_2", 0xFF5AB8D0), Map.entry("deep_3", 0xFF6A4A3A),
			Map.entry("deep_4", 0xFF7AC86A));
	/** Rough orbit radii in AU, only for placing the bodies on the map strip (log scale). */
	private static final Map<String, Double> ORBIT_AU = Map.ofEntries(
			Map.entry("mercury", 0.39), Map.entry("venus", 0.72), Map.entry("earth", 1.0), Map.entry("earth_orbit", 1.0),
			Map.entry("moon", 1.0),
			Map.entry("mars", 1.52), Map.entry("ceres", 2.77), Map.entry("jupiter", 5.2), Map.entry("saturn", 9.5),
			Map.entry("uranus", 19.2), Map.entry("neptune", 30.1), Map.entry("mothership", 1.0),
			Map.entry("asteroid_belt", 2.6), Map.entry("pluto", 39.5), Map.entry("kuiper_belt", 44.0),
			Map.entry("oort_cloud", 120.0), Map.entry("proxima_b", 260.0), Map.entry("proxima_c", 300.0),
			Map.entry("proxima_d", 230.0), Map.entry("umbra", 420.0),
			Map.entry("sun", 0.12), Map.entry("rime", 270.0), Map.entry("hollow", 280.0),
			Map.entry("deep_1", 520.0), Map.entry("deep_2", 600.0), Map.entry("deep_3", 680.0), Map.entry("deep_4", 760.0));

	private final int engineTier;
	private final long serverTimeAtOpen;
	private final String blocker;
	private final boolean canLaunch;
	private final String here;
	private final String mothershipAt;
	/**
	 * The catalogue as this crew knows it: no body nobody has found, and only what the ship can reach from here, has
	 * set foot on, or the mothership is parked at; the rest is counted ({@link #beyond}), not listed.
	 */
	private final List<CelestialBody> bodies;
	/** Known bodies left off the list (out of reach and never visited). */
	private final int beyond;
	private final String version = FabricLoader.getInstance().getModContainer(ModIds.MOD_ID)
			.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
	private int ticks;
	private int selected;
	private boolean launched;
	/** Feedback under the details (why a launch is not possible), with its colour. */
	private Component message;
	private int messageColour = ShipPanel.WARN;

	public NavigationScreen(int engineTier, long gameTime, String blocker, String here, String mothershipAt) {
		this(engineTier, gameTime, blocker, here, mothershipAt, null);
	}

	/** {@code visited}: comma-separated bodies set foot on; null lists every known body. */
	public NavigationScreen(int engineTier, long gameTime, String blocker, String here, String mothershipAt,
			String visited) {
		super(Component.translatable("screen.intersolarsystem.nav.title"));
		java.util.Set<String> been = visited == null ? null : java.util.Set.of(visited.split(","));
		List<CelestialBody> known = SolarSystem.bodies().stream().filter(SolarSystem::visible).toList();
		bodies = known.stream().filter(b -> been == null || listed(b, been, here, mothershipAt)).toList();
		beyond = known.size() - bodies.size();
		this.engineTier = engineTier;
		this.serverTimeAtOpen = gameTime;
		this.blocker = blocker;
		this.canLaunch = blocker.isEmpty();
		this.here = here;
		this.mothershipAt = mothershipAt;
		// Start on the first destination the ship can actually fly to.
		selected = 0;
		for (int i = 0; i < bodies.size(); i++) {
			if (ShipNavigation.reachable(bodies.get(i), here, mothershipAt)) {
				selected = i;
				break;
			}
		}
		if (!canLaunch) {
			message = Component.translatable(blocker);
			messageColour = ShipPanel.BAD;
		}
	}

	/** Whether a known body belongs on the list: reachable now, visited, here, or where the mothership waits. */
	private static boolean listed(CelestialBody b, java.util.Set<String> been, String here, String mothershipAt) {
		if (b.id().equals(here) || been.contains(b.id()) || ShipNavigation.reachable(b, here, mothershipAt)) {
			return true;
		}
		if (SolarSystem.hidden(b.id())) {
			// A hidden body someone found (the console shows it at all only then).
			return true;
		}
		// The Earth-Moon system and the mothership are always on the board.
		return switch (b.id()) {
			case "earth", "earth_orbit", "moon", "mothership" -> true;
			default -> !mothershipAt.isEmpty() && b.station().equals(mothershipAt);
		};
	}

	private boolean launchable(CelestialBody b) {
		return canLaunch && !launched && ShipNavigation.reachable(b, here, mothershipAt);
	}

	/** A clickable area; the screen draws it, the widget only takes the mouse through the vanilla event path. */
	private static final class Hit extends AbstractWidget {
		private final Runnable action;

		private final java.util.function.Consumer<MouseButtonEvent> clickAt;

		Hit(int x, int y, int w, int h, Component label, Runnable action) {
			this(x, y, w, h, label, action, null);
		}

		Hit(int x, int y, int w, int h, Component label, Runnable action,
				java.util.function.Consumer<MouseButtonEvent> clickAt) {
			super(x, y, w, h, label);
			this.action = action;
			this.clickAt = clickAt;
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			if (clickAt != null) {
				clickAt.accept(event);
			} else {
				action.run();
			}
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
			defaultButtonNarrationText(output);
		}
	}

	/** The open star map (for the client game test, which clicks its rows and button). */
	public static NavigationScreen current;

	/** Centre of a list row, in GUI pixels (the list is scrolled to show it first). */
	public int[] rowCentre(int index) {
		reveal(index);
		return new int[] {left() + 60, listY() + 2 + (index - scroll) * rowHeight + rowHeight / 2};
	}

	/** Scrolls the list just enough to show a row. */
	private void reveal(int index) {
		if (index < scroll) {
			scroll = index;
		} else if (index >= scroll + visibleRows) {
			scroll = index - visibleRows + 1;
		}
		scroll = Math.clamp(scroll, 0, Math.max(0, bodies.size() - visibleRows));
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (bodies.size() > visibleRows) {
			scroll = Math.clamp(scroll - (int) Math.signum(scrollY) * 2, 0, bodies.size() - visibleRows);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	/** Centre of the launch button, in GUI pixels. */
	public int[] launchCentre() {
		return new int[] {launchX() + 47, launchY() + 9};
	}

	/** The list row of a body, -1 when it is not listed. */
	public int rowOf(String id) {
		for (int i = 0; i < bodies.size(); i++) {
			if (bodies.get(i).id().equals(id)) {
				return i;
			}
		}
		return -1;
	}

	public int selectedIndex() {
		return selected;
	}

	@Override
	protected void init() {
		current = this;
		// The panel is as tall as the screen allows: the header, the map, the list, two lines of details and the
		// launch row around it; the list shows as many rows as fit and scrolls through the rest.
		boolean compact = height < 260;
		rowHeight = compact ? 10 : 12;
		mapHeight = compact ? 20 : 36;
		int around = 38 + mapHeight + 8 + 4 + 10 + 24 + 30;
		int room = (Math.min(height, 420) - 8 - around) / rowHeight;
		visibleRows = Math.clamp(room, Math.min(4, bodies.size()), bodies.size());
		panelHeight = around + visibleRows * rowHeight;
		reveal(selected);
		int x = left() + 10;
		addRenderableWidget(new Hit(x, listY() + 2, WIDTH - 20 - 6, visibleRows * rowHeight,
				Component.translatable("screen.intersolarsystem.nav.title"), () -> { }, event -> {
					int row = scroll + (int) ((event.y() - (listY() + 2)) / rowHeight);
					if (row >= 0 && row < bodies.size()) {
						select(row);
					}
				}));
		addRenderableWidget(new Hit(launchX(), launchY(), 94, 18,
				Component.translatable("screen.intersolarsystem.nav.set_course"), this::launch));
	}

	private void select(int index) {
		selected = index;
		CelestialBody b = bodies.get(index);
		if (!canLaunch) {
			return;
		}
		if (ShipNavigation.reachable(b, here, mothershipAt)) {
			message = null;
		} else {
			message = Component.translatable(b.id().equals(here) ? "screen.intersolarsystem.nav.already_here"
					: "message.intersolarsystem.nav.unreachable");
			messageColour = ShipPanel.WARN;
		}
	}

	private void launch() {
		CelestialBody b = bodies.get(selected);
		if (launched) {
			return;
		}
		if (!launchable(b)) {
			message = Component.translatable(!canLaunch ? blocker : b.id().equals(here)
					? "screen.intersolarsystem.nav.already_here" : "message.intersolarsystem.nav.unreachable");
			messageColour = !canLaunch ? ShipPanel.BAD : ShipPanel.WARN;
			return;
		}
		launched = true;
		ClientPlayNetworking.send(new NavigationPayloads.Launch(b.id()));
		onClose();
	}

	private List<String> wrap(String text, int width) {
		List<String> lines = new java.util.ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			String next = line.isEmpty() ? word : line + " " + word;
			if (font.width(next) > width && !line.isEmpty()) {
				lines.add(line.toString());
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(next);
			}
		}
		if (!line.isEmpty()) {
			lines.add(line.toString());
		}
		return lines;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isUp() || event.isDown()) {
			select(Math.floorMod(selected + (event.isUp() ? -1 : 1), bodies.size()));
			reveal(selected);
			return true;
		}
		if (event.isConfirmation()) {
			launch();
			return true;
		}
		return super.keyPressed(event);
	}

	/** Travel time of a leg from where the ship is now. */
	private long legTicks(CelestialBody b) {
		return TravelMath.legTicks(here, b.id(), engineTier, now());
	}

	private int left() {
		return (width - WIDTH) / 2;
	}

	private int top() {
		return Math.max(0, (height - panelHeight) / 2);
	}

	private long now() {
		return serverTimeAtOpen + ticks;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		ticks++;
	}

	private int mapY() {
		return top() + 38;
	}

	private int listY() {
		return mapY() + mapHeight + 8;
	}

	private int launchX() {
		return left() + WIDTH - 104;
	}

	private int launchY() {
		return top() + panelHeight - 26;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		int l = left();
		int t = top();
		ShipPanel.panel(g, font, l, t, WIDTH, panelHeight, title, Component.translatable("screen.intersolarsystem.nav.engine",
				engineTier, TravelMath.multiplier(engineTier)));
		drawMap(g, l + 10, mapY(), WIDTH - 20, mapHeight, partialTick);
		drawList(g, l + 10, listY(), mouseX, mouseY);
		if (beyond > 0) {
			// The bodies left off the board, out of reach and never visited.
			Component more = Component.translatable("screen.intersolarsystem.nav.beyond", beyond);
			g.text(font, more, l + WIDTH - 14 - font.width(more), mapY() + mapHeight - 11, ShipPanel.HINT);
		}
		drawDetails(g, l + 10, listY() + visibleRows * rowHeight + 4 + 6);
		if (message != null) {
			// Up to two lines left of the launch button.
			List<String> lines = wrap(message.getString(), launchX() - l - 16);
			for (int i = 0; i < Math.min(2, lines.size()); i++) {
				g.text(font, lines.get(i), l + 10, launchY() + i * 10, messageColour);
			}
		}
		String build = "v" + version;
		g.text(font, build, l + WIDTH - 12 - font.width(build), mapY() + 2, 0xFF5C646B);
		boolean launchable = launchable(bodies.get(selected));
		ShipPanel.button(g, font, launchX(), launchY(), 94, 18,
				Component.translatable("screen.intersolarsystem.nav.set_course"),
				launchable && ShipPanel.inside(mouseX, mouseY, launchX(), launchY(), 94, 18),
				launchable ? 0xFF2E6B47 : 0xFF3A3F44);
	}

	/** Orrery strip: the Sun on the left, bodies on a log scale, slowly drifting markers for life. */
	private void drawMap(GuiGraphicsExtractor g, int x, int y, int w, int h, float partialTick) {
		ShipPanel.display(g, x, y, w, h);
		for (int i = 0; i < 40; i++) {
			int sx = x + (int) ((i * 73 + 11) % w);
			int sy = y + (int) ((i * 37 + 5) % h);
			g.fill(sx, sy, sx + 1, sy + 1, (i % 3 == 0) ? 0xFFFFFFFF : 0xFF6C7A8A);
		}
		int sunX = x + 8;
		int midY = y + h / 2;
		g.fill(sunX - 4, midY - 4, sunX + 5, midY + 5, 0xFFFFB02E);
		g.fill(sunX - 3, midY - 5, sunX + 4, midY + 6, 0xFFFFC85A);
		g.fill(sunX - 2, midY - 2, sunX + 3, midY + 3, 0xFFFFF2B0);
		double min = Math.log(0.3);
		double max = Math.log(35);
		for (int i = 0; i < bodies.size(); i++) {
			CelestialBody b = bodies.get(i);
			// Moons (and Saturn's rings) sit at their planet.
			double au = ORBIT_AU.getOrDefault(b.id(),
					b.parent().map(p -> ORBIT_AU.getOrDefault(p, 1.0)).orElse(1.0));
			int bx = sunX + 14 + (int) ((Math.log(au) - min) / (max - min) * (w - 30));
			int by = midY;
			if (b.kind() == CelestialBody.Kind.MOON) {
				double a = (now() + partialTick) * 0.05;
				bx += (int) Math.round(Math.cos(a) * 6);
				by += (int) Math.round(Math.sin(a) * 6);
			}
			int colour = COLOURS.getOrDefault(b.id(), 0xFFFFFFFF);
			if (b.kind() == CelestialBody.Kind.ORBIT) {
				// Drawn as a thin ring around the Earth.
				int r = 4;
				int ring = i == selected ? 0xFF00FFAA : (colour & 0x00FFFFFF) | 0x90000000;
				g.fill(bx - r, by - r, bx + r + 1, by - r + 1, ring);
				g.fill(bx - r, by + r, bx + r + 1, by + r + 1, ring);
				g.fill(bx - r, by - r, bx - r + 1, by + r + 1, ring);
				g.fill(bx + r, by - r, bx + r + 1, by + r + 1, ring);
				continue;
			}
			int size = b.kind() == CelestialBody.Kind.GAS_GIANT ? 3 : b.kind() == CelestialBody.Kind.MOON ? 1 : 2;
			if (i == selected) {
				g.fill(bx - size - 2, by - size - 2, bx + size + 3, by + size + 3, 0x8000FFAA);
			}
			g.fill(bx - size, by - size, bx + size + 1, by + size + 1, colour);
			if ("saturn".equals(b.id())) {
				g.fill(bx - 5, by, bx + 6, by + 1, 0xFFC9B27A);
			}
		}
	}

	private void drawList(GuiGraphicsExtractor g, int x, int y, int mouseX, int mouseY) {
		boolean scrolls = bodies.size() > visibleRows;
		int w = WIDTH - 20 - (scrolls ? 6 : 0);
		ShipPanel.display(g, x, y, WIDTH - 20, visibleRows * rowHeight + 4);
		if (scrolls) {
			// The scroll bar: the track and a thumb as long as the visible share of the list.
			int trackX = x + WIDTH - 20 - 5;
			int trackH = visibleRows * rowHeight;
			g.fill(trackX, y + 2, trackX + 3, y + 2 + trackH, 0xFF1A2026);
			int thumbH = Math.max(8, trackH * visibleRows / bodies.size());
			int thumbY = y + 2 + (trackH - thumbH) * scroll / (bodies.size() - visibleRows);
			g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, 0xFF5C8A72);
		}
		for (int i = scroll; i < Math.min(bodies.size(), scroll + visibleRows); i++) {
			CelestialBody b = bodies.get(i);
			int ry = y + 2 + (i - scroll) * rowHeight;
			boolean hover = ShipPanel.inside(mouseX, mouseY, x, ry, w, rowHeight);
			if (i == selected) {
				g.fill(x + 1, ry, x + w - 1, ry + rowHeight, 0xFF1F3A2C);
			} else if (hover) {
				g.fill(x + 1, ry, x + w - 1, ry + rowHeight, 0xFF161D24);
			}
			g.fill(x + 4, ry + rowHeight / 2 - 2, x + 9, ry + rowHeight / 2 + 3, COLOURS.getOrDefault(b.id(), 0xFFFFFFFF));
			g.text(font, Component.translatable(b.translationKey()), x + 13, ry + (rowHeight - 8) / 2 + 1, ShipPanel.TEXT);
			Component status = Component.translatable("screen.intersolarsystem.nav.status." + b.status().name()
					.toLowerCase(java.util.Locale.ROOT));
			int statusColour = switch (b.status()) {
				case SURFACE, ORBIT, LANDING, DOCK -> b.id().equals(here) ? ShipPanel.HINT
						: ShipPanel.reachableColour(ShipNavigation.reachable(b, here, mothershipAt));
				case FLYBY -> ShipPanel.reachableColour(ShipNavigation.reachable(b, here, mothershipAt));
				case LOCKED -> 0xFF6B737A;
			};
			g.text(font, status, x + 118, ry + (rowHeight - 8) / 2 + 1, statusColour);
			if (!b.id().equals(here) && b.status() != CelestialBody.Status.LOCKED) {
				String time = TravelMath.formatDuration(legTicks(b));
				g.text(font, time, x + w - 4 - font.width(time), ry + (rowHeight - 8) / 2 + 1, ShipPanel.TEXT);
			} else if (b.transferDays() > 0 && b.status() == CelestialBody.Status.LOCKED) {
				String time = TravelMath.formatDuration(TravelMath.oneWayTicks(b, engineTier, now()));
				g.text(font, time, x + w - 4 - font.width(time), ry + (rowHeight - 8) / 2 + 1, ShipPanel.TEXT);
			}
		}
	}

	private void drawDetails(GuiGraphicsExtractor g, int x, int y) {
		CelestialBody b = bodies.get(selected);
		boolean isHere = b.id().equals(here);
		if (b.status() == CelestialBody.Status.DOCK) {
			boolean ok = ShipNavigation.reachable(b, here, mothershipAt);
			g.text(font, isHere ? Component.translatable("screen.intersolarsystem.nav.docked_here")
					: ok ? Component.translatable("screen.intersolarsystem.nav.dock", TravelMath.formatDuration(legTicks(b)))
					: Component.translatable(mothershipAt.isEmpty() ? "screen.intersolarsystem.nav.no_mothership"
							: "screen.intersolarsystem.nav.mothership_elsewhere"), x, y,
					isHere ? ShipPanel.HINT : ok ? ShipPanel.GOOD : ShipPanel.WARN);
			return;
		}
		if (b.viaMothership() && !isHere && !ShipNavigation.reachable(b, here, mothershipAt)) {
			g.text(font, Component.translatable("screen.intersolarsystem.nav.needs_mothership",
					Component.translatable(b.translationKey())), x, y, ShipPanel.WARN);
			return;
		}
		if (b.status() == CelestialBody.Status.SURFACE) {
			g.text(font, Component.translatable(isHere ? "screen.intersolarsystem.nav.surface_hint"
					: "screen.intersolarsystem.nav.deorbit", TravelMath.formatDuration(legTicks(b))), x, y,
					isHere ? ShipPanel.HINT : ShipPanel.GOOD);
			return;
		}
		if (b.status() == CelestialBody.Status.ORBIT) {
			g.text(font, Component.translatable(isHere ? "screen.intersolarsystem.nav.in_orbit"
					: "screen.intersolarsystem.nav.to_orbit", TravelMath.formatDuration(legTicks(b))), x, y,
					isHere ? ShipPanel.HINT : ShipPanel.GOOD);
			return;
		}
		if (b.status() == CelestialBody.Status.LANDING) {
			g.text(font, Component.translatable(isHere ? "screen.intersolarsystem.nav.landed_here"
					: "screen.intersolarsystem.nav.landing", Component.translatable(b.translationKey()),
					TravelMath.formatDuration(legTicks(b))), x, y, isHere ? ShipPanel.HINT : ShipPanel.GOOD);
			double factor = TravelMath.windowFactor(b, now());
			int penalty = (int) Math.round((factor - 1.0) * 100);
			if (!isHere && penalty > 2) {
				g.text(font, Component.translatable("screen.intersolarsystem.nav.window_next", penalty,
						TravelMath.formatDuration(TravelMath.ticksToNextWindow(b, now()))), x, y + 12, ShipPanel.WARN);
			}
			if (hu.kriwdi.intersolarsystem.space.DeepSystems.is(b.id())) {
				// The deep field: what the telescope's spectrum told (the seed's star, its distance, the danger).
				var sys = hu.kriwdi.intersolarsystem.space.DeepSystems.of(b.id());
				g.text(font, Component.translatable("deep.intersolarsystem.nav_note", sys.star(),
						String.valueOf(sys.cls()), String.format(java.util.Locale.ROOT, "%.1f", sys.lightYears()),
						Component.translatable(sys.hazard().key())), x, y + 24, ShipPanel.WARN);
			}
			return;
		}
		double factor = TravelMath.windowFactor(b, now());
		int penalty = (int) Math.round((factor - 1.0) * 100);
		long next = TravelMath.ticksToNextWindow(b, now());
		Component window = penalty <= 2
				? Component.translatable("screen.intersolarsystem.nav.window_open")
				: Component.translatable("screen.intersolarsystem.nav.window_next", penalty,
						TravelMath.formatDuration(next));
		g.text(font, window, x, y, penalty <= 2 ? ShipPanel.GOOD : ShipPanel.WARN);
		if (b.status() == CelestialBody.Status.FLYBY) {
			g.text(font, Component.translatable("screen.intersolarsystem.nav.flyby",
					TravelMath.formatDuration(TravelMath.flybyTicks(b, engineTier, now()))), x, y + 12, ShipPanel.TEXT);
		} else {
			Component line = b.assist().isPresent()
					? Component.translatable("screen.intersolarsystem.nav.locked_assist",
							Component.translatable("body.intersolarsystem." + b.assist().get()))
					: Component.translatable("screen.intersolarsystem.nav.locked");
			g.text(font, line, x, y + 12, ShipPanel.HINT);
		}
	}
}
