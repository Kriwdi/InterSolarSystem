package hu.kriwdi.intersolarsystem.client.hud;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import hu.kriwdi.intersolarsystem.InterSolarSystem;

/**
 * Where every HUD piece sits: each one has a default box (from the screen size) the player can move, scale or hide
 * in the HUD editor. The pieces are wrapped, so their own drawing code stays as it is; the wrapper only shifts and
 * scales the pose around the default box. Saved to config/intersolarsystem-hud.json.
 */
public final class HudLayout {
	public record Box(int x, int y, int w, int h) {
	}

	@FunctionalInterface
	public interface BoxFn {
		Box at(int width, int height);
	}

	public static final class Slot {
		public final String key;
		final BoxFn box;
		/** Whether the piece draws something right now (the editor draws a placeholder otherwise). */
		final BooleanSupplier live;
		public int dx;
		public int dy;
		public float scale = 1.0F;
		public boolean visible = true;

		Slot(String key, BoxFn box, BooleanSupplier live) {
			this.key = key;
			this.box = box;
			this.live = live;
		}

		public Box base(int width, int height) {
			return box.at(width, height);
		}

		/** The box as it is drawn now. */
		public Box placed(int width, int height) {
			Box b = box.at(width, height);
			return new Box(b.x() + dx, b.y() + dy, Math.round(b.w() * scale), Math.round(b.h() * scale));
		}

		public boolean live() {
			return live.getAsBoolean();
		}

		public boolean moved() {
			return dx != 0 || dy != 0 || scale != 1.0F || !visible;
		}

		public void reset() {
			dx = 0;
			dy = 0;
			scale = 1.0F;
			visible = true;
		}
	}

	private static final Map<String, Slot> SLOTS = new LinkedHashMap<>();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private HudLayout() {
	}

	public static Iterable<Slot> slots() {
		return SLOTS.values();
	}

	public static Slot slot(String key) {
		return SLOTS.get(key);
	}

	public static Slot define(String key, BoxFn box, BooleanSupplier live) {
		return SLOTS.computeIfAbsent(key, k -> new Slot(k, box, live));
	}

	/** Our own piece, wrapped and added on top. */
	public static void add(String key, Identifier id, HudElement element, BoxFn box, BooleanSupplier live) {
		Slot slot = define(key, box, live);
		HudElementRegistry.addLast(id, wrap(slot, element));
	}

	/** Vanilla pieces that move together as one group. */
	public static void vanilla(String key, BoxFn box, BooleanSupplier live, Identifier... ids) {
		Slot slot = define(key, box, live);
		for (Identifier id : ids) {
			HudElementRegistry.replaceElement(id, old -> wrap(slot, old));
		}
	}

	static HudElement wrap(Slot slot, HudElement inner) {
		return (GuiGraphicsExtractor g, DeltaTracker delta) -> {
			if (!slot.visible) {
				return;
			}
			if (slot.dx == 0 && slot.dy == 0 && slot.scale == 1.0F) {
				inner.extractRenderState(g, delta);
				return;
			}
			Box b = slot.base(g.guiWidth(), g.guiHeight());
			g.pose().pushMatrix();
			g.pose().translate(b.x() + slot.dx, b.y() + slot.dy);
			g.pose().scale(slot.scale, slot.scale);
			g.pose().translate(-b.x(), -b.y());
			inner.extractRenderState(g, delta);
			g.pose().popMatrix();
		};
	}

	/** Default placement of every piece we know about. */
	public static void registerVanilla() {
		BooleanSupplier always = () -> true;
		vanilla("hotbar", (w, h) -> new Box(w / 2 - 91, h - 32, 182, 32), always,
				VanillaHudElements.HOTBAR, VanillaHudElements.EXPERIENCE_LEVEL, VanillaHudElements.INFO_BAR,
				VanillaHudElements.INFO_BAR_FOREGROUND);
		vanilla("health", (w, h) -> new Box(w / 2 - 91, h - 49, 81, 18), always,
				VanillaHudElements.HEALTH_BAR, VanillaHudElements.ARMOR_BAR);
		vanilla("food", (w, h) -> new Box(w / 2 + 10, h - 49, 81, 18), always,
				VanillaHudElements.FOOD_BAR, VanillaHudElements.AIR_BAR, VanillaHudElements.MOUNT_HEALTH);
		vanilla("effects", (w, h) -> new Box(w - 152, 1, 150, 50), always, VanillaHudElements.MOB_EFFECTS);
		vanilla("boss", (w, h) -> new Box(w / 2 - 91, 2, 182, 30), always, VanillaHudElements.BOSS_BAR);
		vanilla("scoreboard", (w, h) -> new Box(w - 122, h / 2 - 60, 120, 120), always,
				VanillaHudElements.SCOREBOARD);
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("intersolarsystem-hud.json");
	}

	public static void load() {
		Path file = file();
		if (!Files.exists(file)) {
			return;
		}
		try {
			JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
			for (Slot slot : SLOTS.values()) {
				if (root != null && root.has(slot.key) && root.get(slot.key).isJsonObject()) {
					JsonObject o = root.getAsJsonObject(slot.key);
					slot.dx = o.has("dx") ? o.get("dx").getAsInt() : 0;
					slot.dy = o.has("dy") ? o.get("dy").getAsInt() : 0;
					slot.scale = o.has("scale") ? Math.clamp(o.get("scale").getAsFloat(), 0.5F, 2.0F) : 1.0F;
					slot.visible = !o.has("visible") || o.get("visible").getAsBoolean();
				}
			}
		} catch (IOException | RuntimeException e) {
			InterSolarSystem.LOGGER.warn("Could not read the HUD layout {}: {}", file, e.toString());
		}
	}

	public static void save() {
		JsonObject root = new JsonObject();
		for (Slot slot : SLOTS.values()) {
			if (!slot.moved()) {
				continue;
			}
			JsonObject o = new JsonObject();
			o.addProperty("dx", slot.dx);
			o.addProperty("dy", slot.dy);
			o.addProperty("scale", slot.scale);
			o.addProperty("visible", slot.visible);
			root.add(slot.key, o);
		}
		try {
			Files.createDirectories(file().getParent());
			Files.writeString(file(), GSON.toJson(root));
		} catch (IOException e) {
			InterSolarSystem.LOGGER.warn("Could not save the HUD layout: {}", e.toString());
		}
	}
}
