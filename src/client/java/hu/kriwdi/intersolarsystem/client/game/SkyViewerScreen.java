package hu.kriwdi.intersolarsystem.client.game;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.science.SkyCatalog;

/**
 * The telescope's sky viewer: the sky from where the telescope is, on a stereographic chart. Drag or use the arrows
 * to pan, scroll (or Q/E) to zoom from a whole hemisphere down to a tenth of a degree; L toggles the constellation
 * figures and names. Space photographs what is in the crosshair, if the field is narrow enough to show it properly.
 * Planets show their phases and moons, Saturn its rings; the galaxies, nebulae and clusters are where the catalogue
 * puts them; near Umbra the background stars are bent into a ring round the dark. Closing sends the photos.
 */
public class SkyViewerScreen extends GameScreen {
	private static final double MIN_FOV = 0.08;
	private static final double MAX_FOV = 140.0;
	private static final double[][] STARS = SkyCatalog.backgroundStars(2600);
	private static final double[][] MILKY = SkyCatalog.milkyWay(3600);

	private final SkyCatalog.Observer observer;
	private final int day;
	private final Set<Integer> album = new HashSet<>();
	private final List<Integer> photos = new ArrayList<>();
	private final double[][] seen;
	private double ra = 83.8;
	private double dec = 2.0;
	private double fov = 70.0;
	private boolean labels = true;
	private int flash;
	private Component note = Component.empty();
	private int noteTicks;
	private boolean closing;

	public SkyViewerScreen(Minigames.Open game) {
		super(game, Component.translatable("screen.intersolarsystem.skyview.title"),
				Component.translatable("screen.intersolarsystem.skyview.hint"));
		SkyCatalog.Observer[] all = SkyCatalog.Observer.values();
		observer = all[Math.clamp(game.arg(0, 0), 0, all.length - 1)];
		day = game.arg(1, 0);
		for (int i = 2; i < game.args().size(); i++) {
			album.add(game.args().get(i));
		}
		seen = new double[SkyCatalog.TARGETS.size()][];
		for (int i = 0; i < seen.length; i++) {
			seen[i] = SkyCatalog.seen(SkyCatalog.TARGETS.get(i), observer, day);
		}
		if (observer.interstellar()) {
			// Round another star, start on the strangest thing in its sky.
			double[] u = seen[SkyCatalog.index("umbra")];
			ra = u[0];
			dec = u[1];
			fov = 90;
		}
	}

	/** Points the viewer (for the screenshot test). */
	public void look(double ra, double dec, double fov) {
		this.ra = ra;
		this.dec = dec;
		this.fov = fov;
	}

	/** Points the viewer at a target by id, its field a few times its own size. */
	public void lookAt(String id, double fov) {
		double[] s = seen[SkyCatalog.index(id)];
		if (s != null) {
			look(s[0], s[1], fov);
		}
	}

	@Override
	protected int panelWidth() {
		return Math.min(width - 12, 640);
	}

	@Override
	protected int panelHeight() {
		return Math.min(height - 8, 380);
	}

	private int fieldW() {
		return panelWidth() - 16;
	}

	private int fieldH() {
		return panelHeight() - 46 - 26;
	}

	private int fieldX() {
		return left() + 8;
	}

	private int fieldY() {
		return top() + 38;
	}

	/** Pixels per stereographic unit. */
	private double scale() {
		return (fieldW() / 2.0) / (2 * Math.tan(Math.toRadians(fov) / 4));
	}

	/** Pixels per degree at the centre. */
	private double perDegree() {
		return scale() * Math.PI / 180.0;
	}

	/** Where a sky point lands on the field, or null when it is behind us. */
	private double[] project(double pra, double pdec) {
		double d0 = Math.toRadians(dec);
		double d = Math.toRadians(pdec);
		double dra = Math.toRadians(pra - ra);
		double cosc = Math.sin(d0) * Math.sin(d) + Math.cos(d0) * Math.cos(d) * Math.cos(dra);
		if (cosc < -0.3) {
			return null;
		}
		double k = 2 / (1 + cosc);
		double x = k * Math.cos(d) * Math.sin(dra);
		double y = k * (Math.cos(d0) * Math.sin(d) - Math.sin(d0) * Math.cos(d) * Math.cos(dra));
		double s = scale();
		// East (growing right ascension) is to the left, as on a chart held up to the sky.
		return new double[] {fieldX() + fieldW() / 2.0 - x * s, fieldY() + fieldH() / 2.0 - y * s};
	}

	private boolean inField(double[] p, double margin) {
		return p != null && p[0] >= fieldX() - margin && p[0] < fieldX() + fieldW() + margin && p[1] >= fieldY() - margin
				&& p[1] < fieldY() + fieldH() + margin;
	}

	@Override
	protected void step() {
		double speed = fov * (down(InputConstants.KEY_LSHIFT) ? 0.004 : 0.02);
		if (down(InputConstants.KEY_LEFT) || down(InputConstants.KEY_A)) {
			ra += speed / Math.max(0.15, Math.cos(Math.toRadians(dec)));
		}
		if (down(InputConstants.KEY_RIGHT) || down(InputConstants.KEY_D)) {
			ra -= speed / Math.max(0.15, Math.cos(Math.toRadians(dec)));
		}
		if (down(InputConstants.KEY_UP) || down(InputConstants.KEY_W)) {
			dec += speed;
		}
		if (down(InputConstants.KEY_DOWN) || down(InputConstants.KEY_S)) {
			dec -= speed;
		}
		if (down(InputConstants.KEY_Q)) {
			fov *= 1.05;
		}
		if (down(InputConstants.KEY_E)) {
			fov /= 1.05;
		}
		clampView();
		if (flash > 0) {
			flash--;
		}
		if (noteTicks > 0) {
			noteTicks--;
		}
	}

	private void clampView() {
		ra = ((ra % 360) + 360) % 360;
		dec = Math.clamp(dec, -89.9, 89.9);
		fov = Math.clamp(fov, MIN_FOV, MAX_FOV);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		double perPx = 1.0 / perDegree();
		ra += dx * perPx / Math.max(0.15, Math.cos(Math.toRadians(dec)));
		dec += dy * perPx;
		clampView();
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double sx, double sy) {
		fov *= Math.pow(0.85, sy);
		clampView();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_SPACE) {
			photograph();
			return true;
		}
		if (event.key() == InputConstants.KEY_L) {
			labels = !labels;
			return true;
		}
		return super.keyPressed(event);
	}

	/** Takes a plate of what is in the crosshair. */
	public void photograph() {
		int best = -1;
		double bestSep = Double.MAX_VALUE;
		int tooWide = -1;
		for (int i = 0; i < seen.length; i++) {
			double[] s = seen[i];
			if (s == null) {
				continue;
			}
			SkyCatalog.Target t = SkyCatalog.TARGETS.get(i);
			double sep = SkyCatalog.separation(ra, dec, s[0], s[1]);
			double reach = Math.max(fov * 0.05, s[2] / 2);
			if (sep > reach) {
				continue;
			}
			if (fov > SkyCatalog.zoomFor(t, s)) {
				tooWide = i;
				continue;
			}
			if (sep < bestSep) {
				bestSep = sep;
				best = i;
			}
		}
		flash = 6;
		if (best < 0) {
			note = tooWide >= 0 ? Component.translatable("screen.intersolarsystem.skyview.zoom_in",
					name(tooWide)) : Component.translatable("screen.intersolarsystem.skyview.nothing");
			noteTicks = 60;
			return;
		}
		if (!photos.contains(best)) {
			photos.add(best);
		}
		boolean known = album.contains(best);
		album.add(best);
		note = Component.translatable(known ? "screen.intersolarsystem.skyview.again" : "screen.intersolarsystem.skyview.new",
				name(best));
		noteTicks = 80;
	}

	private static Component name(int i) {
		return Component.translatable("sky.intersolarsystem.target." + SkyCatalog.TARGETS.get(i).id());
	}

	/** The photos taken this session (indices into the catalogue). */
	public List<Integer> photos() {
		return List.copyOf(photos);
	}

	@Override
	public void onClose() {
		if (!closing) {
			closing = true;
			send(photos);
		}
		super.onClose();
	}

	// ---------------------------------------------------------------- drawing

	@Override
	protected void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, float partial) {
		int fx = fieldX();
		int fy = fieldY();
		int fw = fieldW();
		int fh = fieldH();
		g.fill(fx - 1, fy - 1, fx + fw + 1, fy + fh + 1, 0xFF3A4048);
		g.fill(fx, fy, fx + fw, fy + fh, 0xFF010205);
		g.enableScissor(fx, fy, fx + fw, fy + fh);
		double ppd = perDegree();
		drawMilkyWay(g, ppd);
		double[] lens = lens(ppd);
		drawStars(g, ppd, lens);
		if (labels) {
			drawFigures(g);
		}
		for (int i = 0; i < seen.length; i++) {
			if (seen[i] != null) {
				drawTarget(g, i, ppd);
			}
		}
		if (flash > 0) {
			g.fill(fx, fy, fx + fw, fy + fh, (flash * 30) << 24 | 0xFFFFFF);
		}
		g.disableScissor();
		// The crosshair and the plate's frame.
		int cx = fx + fw / 2;
		int cy = fy + fh / 2;
		int reach = (int) Math.max(6, fov * 0.05 * ppd);
		ring(g, cx, cy, reach, 0xA0FF5A3C, 40);
		g.fill(cx - reach - 6, cy, cx - reach - 1, cy + 1, 0xC0FF5A3C);
		g.fill(cx + reach + 2, cy, cx + reach + 7, cy + 1, 0xC0FF5A3C);
		g.fill(cx, cy - reach - 6, cx + 1, cy - reach - 1, 0xC0FF5A3C);
		g.fill(cx, cy + reach + 2, cx + 1, cy + reach + 7, 0xC0FF5A3C);
		int ty = fy + fh + 4;
		String field = fov >= 1 ? String.format(Locale.ROOT, "%.1f°", fov)
				: String.format(Locale.ROOT, "%.1f'", fov * 60);
		g.text(font, Component.translatable("screen.intersolarsystem.skyview.status", raText(ra),
				String.format(Locale.ROOT, "%+.1f°", dec), field,
				Component.translatable("screen.intersolarsystem.skyview.from." + observer.name().toLowerCase(Locale.ROOT)),
				photos.size()), x, ty, ShipPanel.TEXT);
		g.text(font, noteTicks > 0 ? note : Component.translatable("screen.intersolarsystem.skyview.keys"), x, ty + 12,
				noteTicks > 0 ? ShipPanel.GOOD : ShipPanel.HINT);
	}

	private static String raText(double ra) {
		double hours = ra / 15.0;
		int hh = (int) hours;
		int mm = (int) ((hours - hh) * 60);
		return String.format(Locale.ROOT, "%02dh%02dm", hh, mm);
	}

	private void drawMilkyWay(GuiGraphicsExtractor g, double ppd) {
		int size = (int) Math.clamp(ppd * 0.12, 1, 3);
		for (double[] m : MILKY) {
			double[] p = project(m[0], m[1]);
			if (!inField(p, size)) {
				continue;
			}
			int a = (int) (14 + 46 * m[2] * Math.clamp(80 / fov, 0.4, 1.0));
			g.fill((int) p[0], (int) p[1], (int) p[0] + size, (int) p[1] + size, a << 24 | 0xC8CCE0);
		}
	}

	/** Umbra's lens on the field: {screen x, screen y, Einstein radius in px}, or null. */
	private double[] lens(double ppd) {
		double[] u = seen[SkyCatalog.index("umbra")];
		if (u == null) {
			return null;
		}
		double[] p = project(u[0], u[1]);
		if (!inField(p, 400)) {
			return null;
		}
		// The Einstein ring is a few times the hole's own (tiny) shadow.
		double re = Math.max(1.5, u[2] * 1.6 * ppd);
		return new double[] {p[0], p[1], re};
	}

	private void drawStars(GuiGraphicsExtractor g, double ppd, double[] lens) {
		// Narrower fields show fainter stars.
		double limit = 0.62 * Math.pow(fov / MAX_FOV, 0.55);
		for (double[] s : STARS) {
			if (s[2] < limit) {
				continue;
			}
			double[] p = project(s[0], s[1]);
			if (p == null) {
				continue;
			}
			if (lens != null) {
				double dx = p[0] - lens[0];
				double dy = p[1] - lens[1];
				double th = Math.hypot(dx, dy);
				if (th < lens[2] * 6 && th > 0.01) {
					// Bent light: each star seen pushed out to the Einstein ring, a faint twin inside it.
					double out = (th + Math.sqrt(th * th + 4 * lens[2] * lens[2])) / 2;
					double in = (th - Math.sqrt(th * th + 4 * lens[2] * lens[2])) / 2;
					star(g, lens[0] + dx / th * out, lens[1] + dy / th * out, s[2], (int) s[3]);
					star(g, lens[0] + dx / th * in, lens[1] + dy / th * in, s[2] * 0.6, (int) s[3]);
					continue;
				}
			}
			if (inField(p, 2)) {
				star(g, p[0], p[1], s[2], (int) s[3]);
			}
		}
	}

	private static void star(GuiGraphicsExtractor g, double x, double y, double mag, int colour) {
		int a = (int) Math.clamp(90 + 165 * mag, 0, 255);
		int c = a << 24 | (colour & 0xFFFFFF);
		if (mag > 0.75) {
			g.fill((int) x - 1, (int) y - 1, (int) x + 2, (int) y + 2, c);
		} else if (mag > 0.4) {
			g.fill((int) x, (int) y, (int) x + 2, (int) y + 2, c);
		} else {
			g.fill((int) x, (int) y, (int) x + 1, (int) y + 1, c);
		}
	}

	private void drawFigures(GuiGraphicsExtractor g) {
		for (double[][] seg : SkyCatalog.FIGURES) {
			double[] a = project(seg[0][0], seg[0][1]);
			double[] b = project(seg[1][0], seg[1][1]);
			if (a == null || b == null || (!inField(a, 0) && !inField(b, 0))) {
				continue;
			}
			if (Math.hypot(a[0] - b[0], a[1] - b[1]) > 3000) {
				continue;
			}
			line(g, (int) a[0], (int) a[1], (int) b[0], (int) b[1], 0x604A7AC8);
			star(g, a[0], a[1], 0.8, 0xFFF4F4FF);
			star(g, b[0], b[1], 0.8, 0xFFF4F4FF);
		}
		if (fov > 8) {
			for (int i = 0; i < SkyCatalog.FIGURE_NAMES.length; i++) {
				double[] p = project(SkyCatalog.FIGURE_LABELS[i][0], SkyCatalog.FIGURE_LABELS[i][1]);
				if (inField(p, 0)) {
					g.text(font, Component.translatable("sky.intersolarsystem.figure." + SkyCatalog.FIGURE_NAMES[i]),
							(int) p[0], (int) p[1], 0xA06A9AE8);
				}
			}
		}
	}

	private void drawTarget(GuiGraphicsExtractor g, int i, double ppd) {
		SkyCatalog.Target t = SkyCatalog.TARGETS.get(i);
		double[] s = seen[i];
		double[] p = project(s[0], s[1]);
		double r = s[2] / 2 * ppd;
		if (!inField(p, Math.max(30, r * 2.6))) {
			return;
		}
		int colour = hu.kriwdi.intersolarsystem.space.DeepSystems.is(t.id())
				? hu.kriwdi.intersolarsystem.space.DeepSystems.of(t.id()).colour() : t.colour();
		switch (t.kind()) {
			case STAR -> {
				if (r > 1.5) {
					// The Sun as a disc: a glow round it, limb darkened.
					disc(g, p[0], p[1], r * 2.2, 0x18FFE8B0);
					disc(g, p[0], p[1], r * 1.4, 0x30FFE8B0);
					for (int k = 0; k < 6; k++) {
						double f = 1 - k / 6.0;
						disc(g, p[0], p[1], r * f, shade(colour, (float) (0.7 + 0.3 * (1 - f))));
					}
				} else {
					int b = (int) (s[5] * 255);
					int c = b << 24 | (colour & 0xFFFFFF);
					g.fill((int) p[0] - 1, (int) p[1] - 1, (int) p[0] + 2, (int) p[1] + 2, c);
					g.fill((int) p[0] - 4, (int) p[1], (int) p[0] + 5, (int) p[1] + 1, (b / 3) << 24 | (colour & 0xFFFFFF));
					g.fill((int) p[0], (int) p[1] - 4, (int) p[0] + 1, (int) p[1] + 5, (b / 3) << 24 | (colour & 0xFFFFFF));
				}
			}
			case GALAXY -> galaxy(g, t, p, r);
			case NEBULA -> nebula(g, t, p, r);
			case CLUSTER -> cluster(g, t, p, r);
			case BLACK_HOLE -> blackHole(g, t, p, r);
			case PLANET, MOON -> body(g, t, s, p, r);
		}
		if (labels && labelled(t, s)) {
			int lx = (int) (p[0] + Math.max(4, r) + 2);
			int ly = (int) (p[1] - 4);
			g.text(font, name(i), lx, ly, album.contains(i) ? 0xC05DFA98 : 0xC0D8E0F0);
		}
	}

	/** Whether a target is named on the chart at this zoom. */
	private boolean labelled(SkyCatalog.Target t, double[] s) {
		return switch (t.kind()) {
			case STAR, GALAXY, NEBULA, CLUSTER -> fov <= Math.max(t.zoom() * 4, 60) || t.id().equals("sun");
			case BLACK_HOLE -> fov <= t.zoom() * 4 || s[2] > 1;
			case PLANET -> true;
			case MOON -> fov <= SkyCatalog.zoomFor(t, s) * 3;
		};
	}

	/** A galaxy: a bright core in a tilted ellipse of fading light; Andromeda with dust lanes and companions. */
	private void galaxy(GuiGraphicsExtractor g, SkyCatalog.Target t, double[] p, double r) {
		if (r < 2) {
			g.fill((int) p[0], (int) p[1], (int) p[0] + 2, (int) p[1] + 1, 0x90000000 | (t.colour() & 0xFFFFFF));
			return;
		}
		Random rnd = new Random(t.id().hashCode());
		double tilt = rnd.nextDouble() * Math.PI;
		double e = t.elongation();
		int dots = (int) Math.clamp(r * r * 1.2, 60, 2600);
		boolean irregular = t.id().contains("magellanic");
		for (int k = 0; k < dots; k++) {
			double rr = Math.pow(rnd.nextDouble(), irregular ? 0.8 : 1.6);
			double a = rnd.nextDouble() * Math.PI * 2;
			if (!irregular && rr > 0.25) {
				// Spiral arms: bunch the angle along two logarithmic spirals.
				double arm = (rnd.nextBoolean() ? 0 : Math.PI) + Math.log(rr + 0.05) * 2.6;
				a = arm + rnd.nextGaussian() * 0.45;
			}
			double lx = Math.cos(a) * rr * r;
			double ly = Math.sin(a) * rr * r * e;
			double sx = p[0] + lx * Math.cos(tilt) - ly * Math.sin(tilt);
			double sy = p[1] + lx * Math.sin(tilt) + ly * Math.cos(tilt);
			int alpha = (int) Math.clamp(170 * (1 - rr) + 30, 20, 220);
			int c = rr < 0.15 ? 0xFFFFF0D8 : t.colour();
			if (!irregular && rr > 0.35 && rr < 0.42 && t.id().equals("andromeda")) {
				c = 0xFF3A2A1C;
			}
			g.fill((int) sx, (int) sy, (int) sx + 1, (int) sy + 1, alpha << 24 | (c & 0xFFFFFF));
		}
		disc(g, p[0], p[1], Math.max(1.5, r * 0.06), 0xE0FFF4E0);
	}

	/** A nebula: soft overlapping clouds, brighter knots, a few young stars. */
	private void nebula(GuiGraphicsExtractor g, SkyCatalog.Target t, double[] p, double r) {
		if (r < 2) {
			g.fill((int) p[0], (int) p[1], (int) p[0] + 2, (int) p[1] + 2, 0x80000000 | (t.colour() & 0xFFFFFF));
			return;
		}
		Random rnd = new Random(t.id().hashCode());
		if (t.id().equals("ring_nebula")) {
			for (int k = 0; k < 4; k++) {
				ring(g, p[0], p[1], r * (0.7 + k * 0.08), 0x70000000 | (t.colour() & 0xFFFFFF), (int) (r * 8) + 20);
			}
			disc(g, p[0], p[1], Math.max(1, r * 0.06), 0xFFFFFFFF);
			return;
		}
		int blobs = (int) Math.clamp(r / 2, 8, 40);
		for (int k = 0; k < blobs; k++) {
			double a = rnd.nextDouble() * Math.PI * 2;
			double d = Math.pow(rnd.nextDouble(), 0.7) * r * 0.8;
			double br = r * (0.15 + rnd.nextDouble() * 0.35);
			int c = rnd.nextInt(4) == 0 ? 0xFF7AB8FF : t.colour();
			disc(g, p[0] + Math.cos(a) * d, p[1] + Math.sin(a) * d, br, 0x16000000 | (c & 0xFFFFFF));
		}
		for (int k = 0; k < 6; k++) {
			double a = rnd.nextDouble() * Math.PI * 2;
			double d = rnd.nextDouble() * r * 0.3;
			star(g, p[0] + Math.cos(a) * d, p[1] + Math.sin(a) * d, 0.8, 0xFFE8F0FF);
		}
	}

	private void cluster(GuiGraphicsExtractor g, SkyCatalog.Target t, double[] p, double r) {
		Random rnd = new Random(t.id().hashCode());
		boolean globular = t.id().equals("omega_centauri");
		int n = globular ? (int) Math.clamp(r * r, 30, 1500) : 14;
		if (globular) {
			disc(g, p[0], p[1], Math.max(1.5, r * 0.5), 0x30FFF0D0);
		}
		for (int k = 0; k < n; k++) {
			double a = rnd.nextDouble() * Math.PI * 2;
			double d = (globular ? Math.pow(rnd.nextDouble(), 1.8) : rnd.nextDouble()) * Math.max(2, r);
			star(g, p[0] + Math.cos(a) * d, p[1] + Math.sin(a) * d, globular ? 0.5 : 0.9, t.colour());
		}
		if (!globular && r > 8) {
			// The Pleiades' blue reflection haze.
			disc(g, p[0], p[1], r * 0.8, 0x12A8C8FF);
		}
	}

	private void blackHole(GuiGraphicsExtractor g, SkyCatalog.Target t, double[] p, double r) {
		if (t.id().equals("umbra")) {
			double re = Math.max(1.5, r * 1.6);
			if (re > 3) {
				// The photon ring and the bright, Doppler-lopsided disc of gas round the dark.
				for (int k = 0; k < 3; k++) {
					ring(g, p[0], p[1], re * (1 + k * 0.03), 0xB0FFE8C0, (int) (re * 7) + 24);
				}
				for (int k = 0; k < 220; k++) {
					double a = k / 220.0 * Math.PI * 2;
					double bright = 0.5 + 0.5 * Math.cos(a);
					double rx = re * 1.9;
					double ry = re * 0.42;
					int alpha = (int) (60 + 150 * bright);
					g.fill((int) (p[0] + Math.cos(a) * rx), (int) (p[1] + Math.sin(a) * ry),
							(int) (p[0] + Math.cos(a) * rx) + 2, (int) (p[1] + Math.sin(a) * ry) + 1,
							alpha << 24 | 0xFFB070);
				}
				disc(g, p[0], p[1], re * 0.62, 0xFF000000);
			} else {
				ring(g, p[0], p[1], re + 0.5, 0x90FFE8C0, 10);
			}
			return;
		}
		// The galactic centre: a crowd of stars behind dark dust.
		Random rnd = new Random(7);
		int n = (int) Math.clamp(r * r * 3, 40, 1600);
		for (int k = 0; k < n; k++) {
			double a = rnd.nextDouble() * Math.PI * 2;
			double d = Math.pow(rnd.nextDouble(), 1.4) * Math.max(3, r * 2.5);
			double sx = p[0] + Math.cos(a) * d;
			double sy = p[1] + Math.sin(a) * d * 0.6;
			if (Math.abs(sy - p[1] - (sx - p[0]) * 0.2) < Math.max(1, r * 0.15)) {
				continue;
			}
			g.fill((int) sx, (int) sy, (int) sx + 1, (int) sy + 1, 0x90FFD8A0);
		}
	}

	/** A planet or moon: a disc lit from the Sun's side (its phase), bands on the giants, Saturn's rings. */
	private void body(GuiGraphicsExtractor g, SkyCatalog.Target t, double[] s, double[] p, double r) {
		int colour = t.colour();
		if (r < 1.2) {
			int b = (int) (s[5] * 255);
			g.fill((int) p[0], (int) p[1], (int) p[0] + 2, (int) p[1] + 2, Math.max(90, b) << 24 | (colour & 0xFFFFFF));
			return;
		}
		boolean saturn = t.id().equals("saturn");
		if (saturn) {
			rings(g, p, r, false);
		}
		double lit = s[3];
		double k = 2 * lit - 1;
		double side = s[4] == 0 ? 1 : -1;
		int step = r > 90 ? 3 : r > 45 ? 2 : 1;
		int r0 = (int) Math.ceil(r);
		for (int dy = -r0; dy <= r0; dy += step) {
			for (int dx = -r0; dx <= r0; dx += step) {
				double nx = dx / r;
				double ny = dy / r;
				double d2 = nx * nx + ny * ny;
				if (d2 > 1) {
					continue;
				}
				double limb = Math.sqrt(1 - ny * ny);
				boolean dayside = nx * side > -k * limb;
				float light = (float) (0.55 + 0.45 * Math.sqrt(1 - d2));
				int c = colour;
				if (t.id().equals("jupiter") || saturn) {
					double band = Math.sin(ny * (saturn ? 9 : 13) + Math.sin(nx * 3) * 0.3);
					c = shade(colour, (float) (0.86 + 0.14 * band));
					if (t.id().equals("jupiter") && Math.hypot(nx - 0.3, (ny - 0.32) * 2) < 0.16) {
						c = 0xFFC8603C;
					}
				} else if (t.id().equals("earth")) {
					c = Math.sin(nx * 5 + ny * 3) > 0.3 ? 0xFF4C8A3C : 0xFF3A6CC8;
				} else if (t.id().equals("mars") && ny < -0.82) {
					c = 0xFFF4F0E8;
				}
				int out = dayside ? shade(c, light) : 0xFF0A0A0E;
				g.fill((int) p[0] + dx, (int) p[1] + dy, (int) p[0] + dx + step, (int) p[1] + dy + step, out);
			}
		}
		if (saturn) {
			rings(g, p, r, true);
		}
	}

	/** Saturn's rings as a tilted ellipse band, the back half before the globe and the front half after it. */
	private static void rings(GuiGraphicsExtractor g, double[] p, double r, boolean front) {
		int n = (int) Math.clamp(r * 40, 200, 6000);
		for (int i = 0; i < n; i++) {
			double a = i / (double) n * Math.PI * 2;
			boolean isFront = Math.sin(a) > 0;
			if (isFront != front) {
				continue;
			}
			for (double f = 1.25; f <= 2.25; f += r > 20 ? 0.04 : 0.15) {
				if (f > 1.92 && f < 1.98) {
					continue;
				}
				double x = p[0] + Math.cos(a) * r * f;
				double y = p[1] + Math.sin(a) * r * f * 0.32;
				int alpha = f < 1.5 ? 90 : 200;
				g.fill((int) x, (int) y, (int) x + 1, (int) y + 1, alpha << 24 | 0xE8D8B0);
			}
		}
	}
}
