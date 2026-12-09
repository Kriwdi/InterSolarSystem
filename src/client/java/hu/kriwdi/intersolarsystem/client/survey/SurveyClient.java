package hu.kriwdi.intersolarsystem.client.survey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.MapColor;

import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.survey.Survey;
import hu.kriwdi.intersolarsystem.survey.SurveyPayloads;

/**
 * The client side of the holomap and the scanner: the charted chunks the server sent (for the world one is in), the
 * map's texture built from them (shared by the full map and the minimap), the last markers, the scanner's guide, the
 * pulse rings, and the holomap key (M).
 */
public final class SurveyClient {
	/** The texture covers 128 x 128 chunks, 4 pixels to a chunk (a pixel is 4 x 4 blocks). */
	public static final int TEX_CHUNKS = 128;
	public static final int TEX = TEX_CHUNKS * 4;

	static String world = "";
	static final Map<Long, byte[]> CELLS = new HashMap<>();
	static int version;
	/** Hologram colours, or the terrain's (the map's toggle; the minimap follows it). */
	static boolean holo = true;
	static SurveyPayloads.Open last;
	static SurveyPayloads.Track track;

	private static DynamicTexture texture;
	private static final Identifier TEXTURE_ID = ModIds.id("holomap/charts");
	private static int texOx = Integer.MIN_VALUE;
	private static int texOz;
	private static int texVersion = -1;
	private static boolean texHolo;

	/** Pulse rings going out: x, y, z, range, start tick, signal (1/0). */
	private static final List<double[]> PULSES = new ArrayList<>();
	private static long ticks;

	private SurveyClient() {
	}

	public static void initialize(KeyMapping.Category category) {
		ClientPlayNetworking.registerGlobalReceiver(SurveyPayloads.Cells.TYPE, (p, c) -> c.client().execute(() -> {
			if (!p.world().equals(world)) {
				world = p.world();
				CELLS.clear();
			}
			for (SurveyPayloads.Cell cell : p.cells()) {
				CELLS.put(cell.chunk(), cell.samples());
			}
			version++;
		}));
		ClientPlayNetworking.registerGlobalReceiver(SurveyPayloads.Open.TYPE, (p, c) -> c.client().execute(() -> {
			last = p;
			if (!p.world().equals(world)) {
				world = p.world();
				CELLS.clear();
				version++;
			}
			Minecraft mc = c.client();
			if (mc.gui.screen() instanceof HoloMapScreen screen) {
				screen.refresh(p);
			} else if (p.open()) {
				mc.setScreenAndShow(new HoloMapScreen(p));
			}
		}));
		ClientPlayNetworking.registerGlobalReceiver(SurveyPayloads.Track.TYPE, (p, c) -> c.client().execute(() ->
				track = p.world().isEmpty() ? null : p));
		ClientPlayNetworking.registerGlobalReceiver(SurveyPayloads.Pulse.TYPE, (p, c) -> c.client().execute(() ->
				PULSES.add(new double[] {p.x(), p.y(), p.z(), p.range(), ticks, p.signal() ? 1 : 0})));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
		KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.intersolarsystem.holomap",
				InputConstants.KEY_M, category));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ticks++;
			while (key.consumeClick()) {
				if (client.gui.screen() == null && client.player != null) {
					ClientPlayNetworking.send(new SurveyPayloads.Request(3, 0, 0, 0));
				}
			}
			pulses(client);
			// The guide lapses, or is reached.
			if (track != null && client.player != null && client.level != null) {
				boolean here = client.level.dimension().identifier().toString().equals(track.world());
				double d = client.player.position().distanceTo(new net.minecraft.world.phys.Vec3(track.x() + 0.5,
						track.y() + 0.5, track.z() + 0.5));
				if (!here || client.level.getGameTime() > track.until() || d < 2.5) {
					track = null;
				}
			}
		});
	}

	/** The minimap and the guide (before the HUD layout is loaded, so their places are kept). */
	public static void hud() {
		HudLayout.add("minimap", ModIds.id("minimap"), new SurveyHud.MiniMap(), SurveyHud.MiniMap::box,
				SurveyHud.MiniMap::live);
		HudLayout.add("scanner_guide", ModIds.id("scanner_guide"), new SurveyHud.Guide(), SurveyHud.Guide::box,
				() -> track != null);
	}

	static void clear() {
		world = "";
		CELLS.clear();
		version++;
		last = null;
		track = null;
		PULSES.clear();
	}

	/** Whether the local player carries a holomap. */
	static boolean carries() {
		var player = Minecraft.getInstance().player;
		return player != null && player.getInventory().contains(s -> s.is(Survey.HOLOMAP));
	}

	static String currentWorld() {
		var level = Minecraft.getInstance().level;
		return level == null ? "" : level.dimension().identifier().toString();
	}

	/** The rings of a pulse: a band of sparks spreading out over a second. */
	private static void pulses(Minecraft mc) {
		if (mc.level == null) {
			PULSES.clear();
			return;
		}
		PULSES.removeIf(p -> ticks - (long) p[4] > 20);
		for (double[] p : PULSES) {
			double t = (ticks - p[4]) / 20.0;
			double r = 1.0 + t * p[3];
			int n = (int) Math.min(64, 12 + r * 2);
			for (int i = 0; i < n; i++) {
				double a = Math.PI * 2 * i / n + t;
				mc.level.addParticle(p[5] > 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.GLOW,
						p[0] + Math.cos(a) * r, p[1] - 0.6, p[2] + Math.sin(a) * r, 0, 0.01, 0);
			}
		}
	}

	// ---- the map texture

	static int colour(byte sample, boolean holo) {
		int packed = sample & 0xFF;
		if (packed == 0) {
			return 0;
		}
		MapColor colour = MapColor.byId(packed >> 2);
		int argb = colour.calculateARGBColor(MapColor.Brightness.values()[packed & 3]);
		if (!holo) {
			return 0xFF000000 | argb;
		}
		int r = (argb >> 16) & 0xFF;
		int g = (argb >> 8) & 0xFF;
		int b = argb & 0xFF;
		float lum = (0.3F * r + 0.59F * g + 0.11F * b) / 255.0F;
		int hr = (int) (20 + lum * 70);
		int hg = (int) (60 + lum * 190);
		int hb = (int) (80 + lum * 175);
		return 0xFF000000 | Math.min(255, hr) << 16 | Math.min(255, hg) << 8 | Math.min(255, hb);
	}

	/**
	 * The texture, with its top-left chunk; rebuilt when the view wanders near its edge, when new chunks came in, or
	 * when the colours change between terrain and hologram.
	 */
	static Identifier texture(int centreCx, int centreCz, boolean holo) {
		Minecraft mc = Minecraft.getInstance();
		if (texture == null) {
			texture = new DynamicTexture(TEXTURE_ID::toString, TEX, TEX, true);
			mc.getTextureManager().register(TEXTURE_ID, texture);
		}
		boolean moved = texOx == Integer.MIN_VALUE || centreCx < texOx + 24 || centreCx >= texOx + TEX_CHUNKS - 24
				|| centreCz < texOz + 24 || centreCz >= texOz + TEX_CHUNKS - 24;
		if (moved) {
			texOx = centreCx - TEX_CHUNKS / 2;
			texOz = centreCz - TEX_CHUNKS / 2;
		}
		if (moved || texVersion != version || texHolo != holo) {
			texVersion = version;
			texHolo = holo;
			NativeImage image = texture.getPixels();
			image.fillRect(0, 0, TEX, TEX, 0);
			for (Map.Entry<Long, byte[]> e : CELLS.entrySet()) {
				int cx = net.minecraft.world.level.ChunkPos.getX(e.getKey()) - texOx;
				int cz = net.minecraft.world.level.ChunkPos.getZ(e.getKey()) - texOz;
				if (cx < 0 || cz < 0 || cx >= TEX_CHUNKS || cz >= TEX_CHUNKS) {
					continue;
				}
				byte[] s = e.getValue();
				for (int j = 0; j < 4; j++) {
					for (int i = 0; i < 4; i++) {
						int c = colour(s[j * 4 + i], holo);
						if (holo && j == 3) {
							// Scan lines: every fourth row a shade darker.
							c = darker(c);
						}
						image.setPixel(cx * 4 + i, cz * 4 + j, c);
					}
				}
			}
			texture.upload();
		}
		return TEXTURE_ID;
	}

	private static int darker(int argb) {
		int r = ((argb >> 16) & 0xFF) * 4 / 5;
		int g = ((argb >> 8) & 0xFF) * 4 / 5;
		int b = (argb & 0xFF) * 4 / 5;
		return (argb & 0xFF000000) | r << 16 | g << 8 | b;
	}

	/** The block x of the texture's left edge (and z of its top). */
	static int texX() {
		return texOx * 16;
	}

	static int texZ() {
		return texOz * 16;
	}
}
