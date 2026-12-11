package hu.kriwdi.intersolarsystem.client.hud;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Properties;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

/**
 * The mod's messages as popups instead of chat lines. Anything the server sends with one of the mod's
 * translation keys is caught before it reaches the chat and shown on the right, above the minimap, with a
 * short sound whose weight follows the level. Talk between players (and the delayed radio chat) stays in
 * the chat, and so does command feedback. The last thirty are kept for the log (J).
 */
public final class Notifications {
	public enum Level {
		INFO(0xFF4FC3F7, "i"),
		TIP(0xFF9CCC65, "?"),
		WARNING(0xFFFFB74D, "!"),
		ERROR(0xFFEF5350, "×");

		final int accent;
		final String glyph;

		Level(int accent, String glyph) {
			this.accent = accent;
			this.glyph = glyph;
		}
	}

	public static final class Note {
		public final Component text;
		public final Level level;
		public final long created;
		long shown;
		int count = 1;

		Note(Component text, Level level, long now) {
			this.text = text;
			this.level = level;
			this.created = now;
			this.shown = now;
		}

		public int count() {
			return count;
		}
	}

	public static final int WIDTH = 168;
	private static final int MAX_SHOWN = 4;
	private static final int LOG_SIZE = 30;
	/** Longer than this and the text is better read in the chat; it still goes to the log. */
	private static final int LONG = 320;

	private static final Deque<Note> ACTIVE = new ArrayDeque<>();
	private static final Deque<Note> LOG = new ArrayDeque<>();
	private static long lastSound;
	private static boolean sound = true;
	private static boolean popups = true;
	private static boolean tips = true;
	private static boolean loaded;

	private Notifications() {
	}

	public static void register() {
		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || !intercept(message));
	}

	/** True when the message was taken over (and must not reach the chat). */
	static boolean intercept(Component message) {
		List<String> keys = new ArrayList<>();
		keys(message, keys, 0);
		if (keys.isEmpty()) {
			return false;
		}
		String root = keys.get(0);
		if (!root.contains("intersolarsystem") || root.startsWith("chat.") || root.startsWith("command.")
				|| root.startsWith("commands.") || root.startsWith("comms.intersolarsystem.received")) {
			return false;
		}
		// A finished objective already gets its banner and fanfare: only the log keeps it.
		if (root.equals("objective.intersolarsystem.completed")) {
			push(message, Level.INFO, false);
			return true;
		}
		Level level = level(message, root);
		boolean tooLong = message.getString().length() > LONG;
		push(message, level, !tooLong);
		return !tooLong;
	}

	private static void keys(Component c, List<String> out, int depth) {
		if (depth > 6) {
			return;
		}
		if (c.getContents() instanceof TranslatableContents tc) {
			out.add(tc.getKey());
			for (Object arg : tc.getArgs()) {
				if (arg instanceof Component inner) {
					keys(inner, out, depth + 1);
				}
			}
		}
		for (Component sibling : c.getSiblings()) {
			keys(sibling, out, depth + 1);
		}
	}

	private static TextColor colour(Component c, int depth) {
		if (c.getStyle().getColor() != null) {
			return c.getStyle().getColor();
		}
		if (depth < 3) {
			for (Component sibling : c.getSiblings()) {
				TextColor found = colour(sibling, depth + 1);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	static Level level(Component message, String key) {
		TextColor colour = colour(message, 0);
		if (colour != null) {
			if (colour.equals(TextColor.fromLegacyFormat(ChatFormatting.RED))
					|| colour.equals(TextColor.fromLegacyFormat(ChatFormatting.DARK_RED))) {
				return Level.ERROR;
			}
			if (colour.equals(TextColor.fromLegacyFormat(ChatFormatting.GOLD))
					|| colour.equals(TextColor.fromLegacyFormat(ChatFormatting.YELLOW))) {
				return Level.WARNING;
			}
		}
		String k = key.toLowerCase(java.util.Locale.ROOT);
		if (k.contains("danger") || k.contains("warn") || k.contains("alarm") || k.contains("breach")) {
			return Level.WARNING;
		}
		if (k.contains("fail") || k.contains("error") || k.contains("broken")) {
			return Level.ERROR;
		}
		if (k.contains(".tip")) {
			return Level.TIP;
		}
		return Level.INFO;
	}

	/** Shows a popup (unless popups are off) and keeps it in the log. */
	public static void push(Component text, Level level) {
		push(text, level, true);
	}

	private static void push(Component text, Level level, boolean show) {
		load();
		long now = System.currentTimeMillis();
		String plain = text.getString();
		Note same = null;
		for (Note n : ACTIVE) {
			if (n.text.getString().equals(plain)) {
				same = n;
			}
		}
		if (same != null) {
			same.count++;
			same.shown = now;
		} else {
			Note note = new Note(text, level, now);
			LOG.addFirst(note);
			while (LOG.size() > LOG_SIZE) {
				LOG.removeLast();
			}
			if (show && popups) {
				ACTIVE.addFirst(note);
				while (ACTIVE.size() > MAX_SHOWN) {
					ACTIVE.removeLast();
				}
			}
		}
		if (show && popups) {
			ping(level, now);
		}
	}

	private static void ping(Level level, long now) {
		if (!sound || now - lastSound < 350) {
			return;
		}
		lastSound = now;
		Minecraft mc = Minecraft.getInstance();
		switch (level) {
			case INFO -> mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.55F));
			case TIP -> mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 0.35F));
			case WARNING -> mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), 1.2F, 0.5F));
			case ERROR -> {
				mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.7F, 0.8F));
				mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 0.5F));
			}
		}
	}

	public static List<Note> log() {
		return new ArrayList<>(LOG);
	}

	public static void clear() {
		ACTIVE.clear();
	}

	public static boolean sound() {
		return sound;
	}

	public static boolean popups() {
		return popups;
	}

	public static boolean tips() {
		load();
		return tips;
	}

	public static void toggleTips() {
		tips = !tips;
		save();
	}

	public static void toggleSound() {
		sound = !sound;
		save();
	}

	public static void togglePopups() {
		popups = !popups;
		if (!popups) {
			ACTIVE.clear();
		}
		save();
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("intersolarsystem_notifications.properties");
	}

	private static void load() {
		if (loaded) {
			return;
		}
		loaded = true;
		Properties p = new Properties();
		try {
			if (Files.exists(file())) {
				try (var in = Files.newInputStream(file())) {
					p.load(in);
				}
			}
		} catch (IOException ignored) {
			// Defaults then.
		}
		sound = !"false".equals(p.getProperty("sound"));
		popups = !"false".equals(p.getProperty("popups"));
		tips = !"false".equals(p.getProperty("tips"));
	}

	private static void save() {
		Properties p = new Properties();
		p.setProperty("sound", Boolean.toString(sound));
		p.setProperty("popups", Boolean.toString(popups));
		p.setProperty("tips", Boolean.toString(tips));
		try (var out = Files.newOutputStream(file())) {
			p.store(out, "InterSolarSystem notifications");
		} catch (IOException ignored) {
			// Not worth a crash.
		}
	}

	static long lifetime(Note n, int lines) {
		long base = n.level == Level.ERROR ? 9000 : n.level == Level.WARNING ? 7500 : 6000;
		return base + Math.max(0, lines - 1) * 1000L;
	}

	public static boolean live() {
		return !ACTIVE.isEmpty();
	}

	public static HudLayout.Box box(int w, int h) {
		// Under the objectives card when it shows (so the two never overlap), else where the card would start.
		int y = 56;
		HudLayout.Slot card = HudLayout.slot("objectives");
		if (hu.kriwdi.intersolarsystem.client.progress.ObjectivesHud.cardLive() && (card == null || card.visible)) {
			HudLayout.Box c = hu.kriwdi.intersolarsystem.client.progress.ObjectivesHud.cardBox(w, h);
			y = c.y() + c.h() + 4;
		}
		y = Math.min(y, Math.max(20, h - 132 - 60));
		return new HudLayout.Box(w - WIDTH - 6, y, WIDTH, 96);
	}

	public static List<FormattedCharSequence> wrap(Font font, Component text, int width) {
		List<FormattedCharSequence> lines = font.split(text, width);
		if (lines.size() > 5) {
			lines = new ArrayList<>(lines.subList(0, 5));
		}
		return lines;
	}

	/** The popups: newest on top, the stack growing down from the top of its box. */
	public static final class Popups implements HudElement {
		@Override
		public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
			if (ACTIVE.isEmpty()) {
				return;
			}
			Minecraft mc = Minecraft.getInstance();
			Font font = mc.font;
			long now = System.currentTimeMillis();
			HudLayout.Box box = box(g.guiWidth(), g.guiHeight());
			int top = box.y();
			int textW = WIDTH - 22;
			List<Note> expired = new ArrayList<>();
			for (Note n : ACTIVE) {
				List<FormattedCharSequence> lines = wrap(font, n.text, textW);
				long life = lifetime(n, lines.size());
				long age = now - n.shown;
				if (age > life) {
					expired.add(n);
					continue;
				}
				float in = Math.min(1.0F, age / 180.0F);
				float out = age > life - 600 ? (life - age) / 600.0F : 1.0F;
				float alpha = Math.clamp(Math.min(in, out), 0.05F, 1.0F);
				int h = 8 + lines.size() * 10;
				int y = top;
				int x = box.x() + Math.round((1.0F - in) * 30);
				int a = Math.round(alpha * 255);
				g.fill(x, y, x + WIDTH, y + h, (Math.round(alpha * 0xEC) << 24) | 0x101418);
				g.fill(x, y, x + 2, y + h, (a << 24) | (n.level.accent & 0xFFFFFF));
				g.outline(x, y, WIDTH, h, (Math.round(alpha * 0x40) << 24) | 0xFFFFFF);
				// A thin bar for the time left.
				int left = Math.round((WIDTH - 2) * (1.0F - age / (float) life));
				g.fill(x + 2, y + h - 1, x + 2 + left, y + h, (Math.round(alpha * 0x90) << 24) | (n.level.accent & 0xFFFFFF));
				g.text(font, Component.literal(n.level.glyph).withStyle(ChatFormatting.BOLD), x + 7, y + 4,
						(a << 24) | (n.level.accent & 0xFFFFFF), true);
				int ty = y + 4;
				for (FormattedCharSequence line : lines) {
					g.text(font, line, x + 16, ty, (Math.max(a, 8) << 24) | 0xF2F4F7, true);
					ty += 10;
				}
				if (n.count > 1) {
					String times = "×" + n.count;
					g.text(font, Component.literal(times), x + WIDTH - 4 - font.width(times), y + 4,
							(a << 24) | 0xFFD54F, true);
				}
				top = y + h + 3;
			}
			ACTIVE.removeAll(expired);
		}
	}
}
