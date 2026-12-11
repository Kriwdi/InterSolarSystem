package hu.kriwdi.intersolarsystem.client.mixin;

import java.util.function.Supplier;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.MoonPhase;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import hu.kriwdi.intersolarsystem.client.sky.ClientManeuver;
import hu.kriwdi.intersolarsystem.client.sky.EarthInSky;
import hu.kriwdi.intersolarsystem.client.sky.ShipView;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Adds the Earth to the sky of the orbit and Moon dimensions, using vanilla's own celestial drawing (the same pipeline,
 * atlas and quad layout as the sun and moon). In orbit the Earth fills the sky below; on the Moon it hangs at a fixed
 * point (the Moon is tidally locked) and vanilla's moon is not drawn. A black disc is drawn first so the stars do not
 * shine through the night side.
 */
@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
	@Shadow
	@Final
	private TextureAtlas celestialsAtlas;

	@Shadow
	@Final
	private RenderSystem.AutoStorageIndexBuffer quadIndices;

	@Shadow
	@Final
	private GpuBuffer moonBuffer;

	@Unique
	private GpuBuffer intersolarsystem$earthPhases;

	@Unique
	private GpuBuffer intersolarsystem$disc;

	@Shadow
	private Matrix4f applyCelestialBodyTransform(final PoseStack poseStack, final float height, final float scale) {
		throw new AssertionError();
	}

	@Shadow
	private void drawCelestialBody(final Supplier<String> label, final RenderPass renderPass,
			final GpuBufferSlice dynamicTransforms, final GpuBuffer indexBuffer, final GpuBuffer vertexBuffer,
			final int baseVertex) {
		throw new AssertionError();
	}

	@Shadow
	private void renderStars(final RenderPass renderPass, final float starBrightness, final PoseStack poseStack) {
		throw new AssertionError();
	}

	@Unique
	private static float intersolarsystem$partialTicks;

	/** Remembers the frame's partial tick for the ship view (the sky render itself does not get it). */
	@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void intersolarsystem$rememberPartialTick(final net.minecraft.client.multiplayer.ClientLevel level,
			final float partialTicks, final net.minecraft.client.Camera camera,
			final net.minecraft.client.renderer.state.level.SkyRenderState state, final CallbackInfo ci) {
		intersolarsystem$partialTicks = partialTicks;
	}

	/** Where another star is drawn (Proxima, Alpha Centauri, the Sun up close) it replaces vanilla's sun ({@link #intersolarsystem$drawFarSky}). */
	@Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$redDwarf(final RenderPass renderPass, final float rainBrightness,
			final PoseStack poseStack, final CallbackInfo ci) {
		if (intersolarsystem$atProxima()) {
			ci.cancel();
		}
	}

	/**
	 * The Sun's width falls with distance: from Jupiter it is a fifth of Earth's, from Neptune a bright point. Vanilla
	 * draws it 30 wide everywhere; scaled here by 1 / distance in AU (never below a star-like 1.4).
	 */
	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "renderSun", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/SkyRenderer;applyCelestialBodyTransform(Lcom/mojang/blaze3d/vertex/PoseStack;FF)Lorg/joml/Matrix4f;"),
			index = 2)
	private float intersolarsystem$sunSize(final float size) {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.level == null) {
			return size;
		}
		double au = intersolarsystem$au(mc.level.dimension().identifier().getPath());
		return au <= 0 ? size : (float) Math.max(1.4, size / au);
	}

	/** Distance from the Sun in AU of a world's body (0: leave the Sun as it is). */
	@Unique
	private static double intersolarsystem$au(final String body) {
		return switch (body) {
			case "mercury" -> 0.39;
			case "venus" -> 0.72;
			case "mars" -> 1.52;
			case "ceres", "asteroid_belt" -> 2.77;
			case "jupiter", "io", "europa", "ganymede", "callisto" -> 5.2;
			case "saturn", "saturn_rings", "titan", "enceladus" -> 9.5;
			case "uranus", "miranda", "titania" -> 19.2;
			case "neptune", "triton", "nameless" -> 30.1;
			case "pluto", "charon" -> 39.5;
			case "kuiper_belt" -> 45.0;
			case "oort_cloud" -> 2000.0;
			default -> 0.0;
		};
	}

	/**
	 * Vanilla paints an orange dawn and dusk glow around the Sun; on the gas giants and the airless worlds it stained
	 * the whole horizon (Neptune turned orange). Only worlds with a real sky keep it.
	 */
	@Inject(method = "renderSunriseAndSunset", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$noAlienDusk(final RenderPass renderPass, final PoseStack poseStack, final float sunAngle,
			final org.joml.Vector4fc colour, final CallbackInfo ci) {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.level == null) {
			return;
		}
		var world = hu.kriwdi.intersolarsystem.space.Worlds.byDimension(mc.level.dimension());
		if ((world.isPresent() && !java.util.Set.of("proxima_b", "venus", "titan").contains(world.get().body()))
				|| mc.level.dimension().equals(hu.kriwdi.intersolarsystem.vael.HorizonExpedition.HORIZON)) {
			ci.cancel();
		}
	}

	@Unique
	private static boolean intersolarsystem$atProxima() {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.level == null) {
			return false;
		}
		// Every world whose own star is drawn by drawFarSky: Proxima's planets, Umbra, Alpha Centauri's Rime and
		// Hollow, and Helios by the Sun itself (vanilla's square sun beside the real one made two suns).
		String path = mc.level.dimension().identifier().getPath();
		return path.startsWith("proxima_") || path.equals("umbra") || path.equals("sun") || path.equals("rime")
				|| path.equals("hollow") || path.startsWith("deep_") || path.equals("horizon");
	}

	@Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$noMoonOnTheMoon(final RenderPass renderPass, final MoonPhase moonPhase,
			final float rainBrightness, final PoseStack poseStack, final CallbackInfo ci) {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		// Earth's Moon belongs only to Earth's sky (and orbit): not to Mars, the far worlds or Proxima.
		if (EarthInSky.current() == EarthInSky.View.FROM_MOON || ShipView.active() || intersolarsystem$onMars()
				|| intersolarsystem$atProxima()
				|| (mc.level != null && hu.kriwdi.intersolarsystem.space.Worlds.byDimension(mc.level.dimension()).isPresent())) {
			ci.cancel();
		}
	}

	@Inject(method = "renderSunMoonAndStars", at = @At("TAIL"))
	private void intersolarsystem$renderEarth(final RenderPass renderPass, final PoseStack poseStack,
			final float sunAngle, final float moonAngle, final float starAngle, final MoonPhase moonPhase,
			final float rainBrightness, final float starBrightness, final CallbackInfo ci) {
		if (intersolarsystem$earthPhases == null) {
			intersolarsystem$earthPhases = intersolarsystem$buildEarthPhases(celestialsAtlas);
			intersolarsystem$disc = intersolarsystem$buildDisc();
		}
		if (ShipView.active()) {
			intersolarsystem$renderShipView(renderPass, poseStack, sunAngle);
			return;
		}
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.level != null && (mc.level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.ORBIT)
				|| mc.level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON)
				|| mc.level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP)
				|| mc.level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.OUTPOST)
				|| hu.kriwdi.intersolarsystem.space.Worlds.starry(mc.level.dimension()))) {
			intersolarsystem$drawSpace(renderPass, poseStack, 1.0F, (float) Math.toDegrees(starAngle));
		}
		if (mc.level != null && mc.level.dimension().equals(hu.kriwdi.intersolarsystem.vael.HorizonExpedition.HORIZON)) {
			intersolarsystem$drawHorizon(renderPass, poseStack, mc);
			return;
		}
		if (mc.level != null) {
			var far = hu.kriwdi.intersolarsystem.space.Worlds.byDimension(mc.level.dimension());
			if (far.isPresent()) {
				intersolarsystem$drawFarSky(renderPass, poseStack, far.get().body(), (float) Math.toDegrees(sunAngle));
			}
		}
		if (intersolarsystem$onMars()) {
			intersolarsystem$drawSpace(renderPass, poseStack, starBrightness * 0.8F, (float) Math.toDegrees(starAngle));
			intersolarsystem$drawMarsSky(renderPass, poseStack, (float) Math.toDegrees(sunAngle), (float) Math.toDegrees(starAngle));
			return;
		}
		EarthInSky.View view = EarthInSky.current();
		if (view == EarthInSky.View.NONE) {
			return;
		}
		intersolarsystem$drawEarth(renderPass, poseStack, view.pitch(), view.roll(), view.scale(),
				EarthInSky.phase(view, sunAngle));
	}

	/** The view out of the ship's viewports (the interior dimension's sky), see {@link ShipView}. */
	@Unique
	private void intersolarsystem$renderShipView(final RenderPass renderPass, final PoseStack poseStack,
			final float sunAngle) {
		float partial = intersolarsystem$partialTicks;
		ShipView.Scene scene = ShipView.scene(partial);
		if (scene.stars() > 0.0F) {
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.YP, -90.0F);
			poseStack.rotateDegrees(Axis.XP, scene.starAngle());
			renderStars(renderPass, scene.stars(), poseStack);
			poseStack.popPose();
			intersolarsystem$drawSpace(renderPass, poseStack, scene.stars(), scene.starAngle());
			if (ShipView.cruising() && scene.stars() > 0.5F) {
				intersolarsystem$drawStreaks(renderPass, poseStack, ShipView.time(partial));
			}
		}
		if (scene.earth() != null) {
			ShipView.Body e = scene.earth();
			intersolarsystem$drawEarth(renderPass, poseStack, e.pitch(), e.roll(), e.scale(),
					EarthInSky.phase(EarthInSky.View.FROM_ORBIT, sunAngle));
		}
		if (scene.moon() != null) {
			ShipView.Body m = scene.moon();
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.YP, -90.0F);
			poseStack.rotateDegrees(Axis.XP, m.pitch());
			poseStack.rotateDegrees(Axis.ZP, m.roll());
			intersolarsystem$drawDisc(renderPass, poseStack, EarthInSky.DISTANCE + 0.5F, m.scale() * 0.9F, 0x000000);
			Matrix4f matrix = applyCelestialBodyTransform(poseStack, EarthInSky.DISTANCE, m.scale());
			GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix,
					new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
			drawCelestialBody(() -> "Moon (ship view)", renderPass, transforms, quadIndices.getBuffer(6), moonBuffer, 0);
			poseStack.popPose();
		}
		// The ground under the ship: a plain disc to the horizon with the painted surface of the biome on top (tiles
		// of a seamless aerial view); it drops away as the ship climbs.
		if (scene.ground() != -1 && scene.groundDepth() <= 450.0F) {
			// Turned over so the front faces look up (the sky pipelines cull back faces).
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.XP, 180.0F);
			intersolarsystem$drawDisc(renderPass, poseStack, scene.groundDepth() + 0.5F, 500.0F, scene.ground());
			if (!scene.groundTexture().isEmpty()) {
				intersolarsystem$drawGround(renderPass, poseStack, scene.groundDepth(), scene.groundTexture());
			}
			poseStack.popPose();
		}
		if (scene.ceiling() != -1) {
			intersolarsystem$drawDisc(renderPass, poseStack, 20.0F, 500.0F, scene.ceiling());
		}
		if (ClientManeuver.active()) {
			intersolarsystem$drawMeteors(renderPass, poseStack, partial);
		}
	}

	@Unique
	private GpuBuffer intersolarsystem$meteor;

	@Unique
	private static boolean intersolarsystem$onMars() {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		return mc.level != null && mc.level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MARS)
				&& !ShipView.active();
	}

	/**
	 * The Martian sky by night: Phobos racing across (it rises in the west, three times a day), small Deimos, and the
	 * Earth as a bright blue evening star near the sun. By day the butterscotch sky hides all but Phobos.
	 */
	@Unique
	private void intersolarsystem$drawMarsSky(final RenderPass renderPass, final PoseStack poseStack, final float sunDegrees,
			final float starDegrees) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, -90.0F);
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.XP, -starDegrees * 3.2F + 40.0F);
		intersolarsystem$sprite(renderPass, poseStack, "mars/phobos", 100.0F, 7.0F, 1.0F);
		poseStack.popPose();
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.XP, starDegrees * 0.8F + 160.0F);
		poseStack.rotateDegrees(Axis.ZP, 12.0F);
		intersolarsystem$sprite(renderPass, poseStack, "mars/deimos", 100.0F, 2.0F, 0.9F);
		poseStack.popPose();
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.XP, sunDegrees + 28.0F);
		intersolarsystem$sprite(renderPass, poseStack, "mars/earth_star", 100.0F, 1.6F, 1.0F);
		poseStack.popPose();
		poseStack.popPose();
	}

	/**
	 * The worlds beyond Mars: Jupiter hangs fixed in the sky of its tidally locked moons (19 degrees across from Io,
	 * 12 from Europa, low in the south), and Mercury's sun burns two and a half times as wide as Earth's, with its
	 * corona.
	 */
	@Unique
	private void intersolarsystem$drawFarSky(final RenderPass renderPass, final PoseStack poseStack, final String body,
			final float sunDegrees) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, -90.0F);
		switch (body) {
			case "io", "europa" -> {
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, -38.0F);
				poseStack.rotateDegrees(Axis.ZP, 8.0F);
				intersolarsystem$sprite(renderPass, poseStack, "far/jupiter", 100.0F, "io".equals(body) ? 17.0F : 10.5F,
						1.0F);
				poseStack.popPose();
			}
			case "mercury" -> {
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, sunDegrees);
				intersolarsystem$sprite(renderPass, poseStack, "far/sun_corona", 100.0F, 42.0F, 1.0F);
				poseStack.popPose();
			}
			// The outer system: each moon's planet hangs fixed in its sky (sizes as seen from there, a little
			// enlarged to read well), Ganymede has its own aurora, and inside Saturn's rings the planet fills the
			// horizon.
			case "ganymede", "callisto" -> {
				intersolarsystem$fixed(renderPass, poseStack, "far/jupiter", "ganymede".equals(body) ? 8.5F : 5.0F, -40.0F,
						10.0F, 1.0F);
				if ("ganymede".equals(body)) {
					intersolarsystem$fixed(renderPass, poseStack, "far/aurora", 70.0F, 55.0F, -20.0F, 0.8F);
					intersolarsystem$fixed(renderPass, poseStack, "far/aurora", 60.0F, 70.0F, 160.0F, 0.6F);
				}
			}
			case "enceladus" -> intersolarsystem$fixed(renderPass, poseStack, "far/saturn", 34.0F, -30.0F, 6.0F, 1.0F);
			case "titan" -> intersolarsystem$fixed(renderPass, poseStack, "far/saturn", 9.0F, -55.0F, 4.0F, 0.35F);
			// Inside the rings we sit in their plane: Saturn, huge and close, rises half over the southern horizon with
			// no ring drawn on it, only the rings' thin shadow across its face; the rings themselves are a hair-thin
			// bright line running along the horizon all the way round.
			case "saturn_rings" -> {
				intersolarsystem$fixed(renderPass, poseStack, "far/saturn_close", 150.0F, -84.0F, 0.0F, 1.0F);
				for (int i = 0; i < 8; i++) {
					poseStack.pushPose();
					poseStack.rotateDegrees(Axis.YP, i * 45.0F);
					intersolarsystem$fixed(renderPass, poseStack, "far/ring_line", 80.0F, -90.0F, 0.0F, 0.9F);
					poseStack.popPose();
				}
			}
			case "miranda" -> intersolarsystem$fixed(renderPass, poseStack, "far/uranus", 24.0F, -35.0F, -8.0F, 1.0F);
			case "titania" -> intersolarsystem$fixed(renderPass, poseStack, "far/uranus", 7.0F, -42.0F, -8.0F, 1.0F);
			case "triton" -> intersolarsystem$fixed(renderPass, poseStack, "far/neptune", 9.0F, -38.0F, 12.0F, 1.0F);
			case "nameless" -> intersolarsystem$fixed(renderPass, poseStack, "far/neptune", 2.0F, -50.0F, 12.0F, 1.0F);
			// Pluto and Charon are locked face to face: each hangs still in the other's sky, Charon huge (seven times
			// the Moon from Earth).
			case "pluto" -> intersolarsystem$fixed(renderPass, poseStack, "far/charon", 22.0F, -30.0F, 10.0F, 0.9F);
			case "charon" -> intersolarsystem$fixed(renderPass, poseStack, "far/pluto", 40.0F, -25.0F, -6.0F, 0.9F);
			// Proxima Centauri: a coal-red sun three times the Sun's width from b, huge from d, small from c; Alpha
			// Centauri A and B a brilliant pair in the night; b a blue-green point from its neighbours.
			case "proxima_b", "proxima_c", "proxima_d" -> {
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, sunDegrees);
				intersolarsystem$sprite(renderPass, poseStack, "far/red_dwarf", 100.0F,
						"proxima_d".equals(body) ? 95.0F : "proxima_b".equals(body) ? 50.0F : 24.0F,
						// Drawn additively: over Proxima b's bright violet day it must be dimmer to stay red.
						"proxima_b".equals(body) ? 0.4F : 1.0F);
				poseStack.popPose();
				intersolarsystem$fixed(renderPass, poseStack, "far/alpha_centauri", 6.0F, 52.0F, -24.0F, 1.0F);
				if (!"proxima_b".equals(body)) {
					intersolarsystem$fixed(renderPass, poseStack, "far/proxima_b", 2.5F, -44.0F, 18.0F, 1.0F);
				}
			}
			// Umbra: the black hole, close now, fills half the northern sky down to the horizon, its ring of bent light round the dark; the red
			// dwarf is a far ember and Alpha Centauri's pair still shines.
			case "umbra" -> {
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 130.0F, -52.0F, 0.0F, 1.0F);
				// The Vael rings round it, each at its own tilt (the innermost is the one the city's ring belongs to).
				intersolarsystem$fixed(renderPass, poseStack, "far/dyson_ring_0", 230.0F, -52.0F, 0.0F, 0.9F);
				intersolarsystem$fixed(renderPass, poseStack, "far/dyson_ring_1", 285.0F, -52.0F, 0.0F, 0.8F);
				intersolarsystem$fixed(renderPass, poseStack, "far/dyson_ring_2", 340.0F, -52.0F, 0.0F, 0.7F);
				intersolarsystem$fixed(renderPass, poseStack, "far/red_dwarf_far", 5.0F, 62.0F, 30.0F, 1.0F);
				intersolarsystem$fixed(renderPass, poseStack, "far/alpha_centauri", 5.0F, 48.0F, -40.0F, 1.0F);
			}
			// Helios: the Sun itself, a hundred times wider than from Earth, sunspots and all, filling the east.
			// Sunward the disc grows as 1/distance (StarWell): from the observatory a hundred Suns wide, near the
			// point of no return it fills the sky.
			case "sun" -> {
				var me = net.minecraft.client.Minecraft.getInstance().player;
				float scale = me == null ? 150.0F : hu.kriwdi.intersolarsystem.space.StarWell.scale(
						hu.kriwdi.intersolarsystem.space.StarWell.distance(me.getX(), me.getZ()));
				intersolarsystem$fixed(renderPass, poseStack, "far/sun_disc", scale, 0.0F, -62.0F, 1.0F);
			}
			// Rime: Toliman, its giant, fixed in the sky; Alpha Centauri A crosses it as the sun, B a bright second star.
			case "rime" -> {
				intersolarsystem$fixed(renderPass, poseStack, "far/toliman", 58.0F, -36.0F, 14.0F, 1.0F);
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, sunDegrees);
				intersolarsystem$sprite(renderPass, poseStack, "far/alpha_a", 100.0F, 10.0F, 1.0F);
				poseStack.popPose();
				intersolarsystem$fixed(renderPass, poseStack, "far/alpha_b", 4.0F, 48.0F, -30.0F, 1.0F);
			}
			// Hollow: B is its orange sun, A a dazzling star in the day and night; Proxima a faint ember.
			case "hollow" -> {
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, sunDegrees);
				intersolarsystem$sprite(renderPass, poseStack, "far/alpha_b", 100.0F, 20.0F, 1.0F);
				poseStack.popPose();
				intersolarsystem$fixed(renderPass, poseStack, "far/alpha_a", 6.0F, 52.0F, -28.0F, 1.0F);
				intersolarsystem$fixed(renderPass, poseStack, "far/red_dwarf_far", 2.5F, -58.0F, 36.0F, 0.8F);
			}
			// The deep field: each world's own star by its class (drawn from the seed); Umbra's lens a far smudge.
			case "deep_1", "deep_2", "deep_3", "deep_4" -> {
				var sys = hu.kriwdi.intersolarsystem.space.DeepSystems.of(body);
				String sprite = switch (sys.cls()) {
					case 'F', 'G' -> "far/alpha_a";
					case 'K' -> "far/alpha_b";
					case 'M' -> "far/red_dwarf";
					default -> "far/red_dwarf_far";
				};
				float size = switch (sys.cls()) {
					case 'F' -> 30.0F;
					case 'G' -> 26.0F;
					case 'K' -> 34.0F;
					case 'M' -> 48.0F;
					default -> 3.0F;
				};
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, sunDegrees);
				intersolarsystem$sprite(renderPass, poseStack, sprite, 100.0F, size,
						"deep_2".equals(body) || "deep_4".equals(body) ? 0.6F : 1.0F);
				poseStack.popPose();
				intersolarsystem$fixed(renderPass, poseStack, "far/alpha_centauri", 2.0F, 40.0F + sys.moons() * 7, 30.0F, 0.7F);
				if (sys.moons() > 0) {
					intersolarsystem$fixed(renderPass, poseStack, "far/charon", 3.0F + sys.moons(), -30.0F, -20.0F, 0.8F);
				}
			}
			case "kuiper_belt" -> intersolarsystem$fixed(renderPass, poseStack, "far/pluto", 1.5F, -60.0F, 30.0F, 0.6F);
			default -> {
			}
		}
		poseStack.popPose();
	}

	/** A sprite fixed in the sky: {@code tilt} from overhead towards the south, {@code roll} sideways. */
	/**
	 * Down Umbra's well (the horizon ship's decks): the hole beneath and ahead, wider at every depth. At the photon
	 * ring a band of light circles the whole sky; in the lensed deep the starfield shows again and again in rings
	 * round the dark, with ghost images of the hole itself; at the edge the dark fills nearly everything and the
	 * whole outside universe is squeezed into one bright ring overhead.
	 */
	@Unique
	private void intersolarsystem$drawHorizon(final RenderPass renderPass, final PoseStack poseStack,
			final net.minecraft.client.Minecraft mc) {
		var zone = hu.kriwdi.intersolarsystem.vael.HorizonExpedition.Zone.at(mc.player == null ? 0 : mc.player.getX());
		float t = mc.level == null ? 0.0F : (mc.level.getGameTime() % 24000L + intersolarsystem$partialTicks) / 24000.0F;
		switch (zone) {
			case RING -> {
				intersolarsystem$drawSpace(renderPass, poseStack, 1.0F, t * 360.0F * 6.0F);
				for (int i = 0; i < 6; i++) {
					// The photon ring: light circling the hole, crossing in front of it again and again.
					intersolarsystem$fixed(renderPass, poseStack, "far/ring_line", 900.0F, -76.0F,
							i * 30.0F + t * 360.0F * 40.0F, 0.45F);
				}
				// Close enough that the hole fills a good part of the northern sky, just above the deck's rim.
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 700.0F, -76.0F, 0.0F, 1.0F);
			}
			case LENS -> {
				for (int i = 0; i < 4; i++) {
					// The sky bent round the dark: the same stars, again and again, ever thinner.
					poseStack.pushPose();
					poseStack.rotateDegrees(Axis.XP, i * 22.0F);
					intersolarsystem$drawSpace(renderPass, poseStack, 1.0F - i * 0.2F, t * 360.0F * 60.0F + i * 45.0F);
					poseStack.popPose();
				}
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 900.0F, -74.0F, 0.0F, 1.0F);
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 90.0F, 70.0F, 180.0F, 0.6F);
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 40.0F, 20.0F, 120.0F, 0.4F);
				intersolarsystem$fixed(renderPass, poseStack, "far/dyson_ring_1", 820.0F, -74.0F, t * 360.0F * 120.0F, 0.8F);
			}
			case EDGE -> {
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 900.0F, -90.0F, 0.0F, 1.0F);
				intersolarsystem$fixed(renderPass, poseStack, "far/black_hole", 900.0F, 90.0F, 0.0F, 1.0F);
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.XP, 90.0F);
				poseStack.scale(1.0F, 0.25F, 1.0F);
				// What is left of the outside: squeezed into a band that runs through ages in seconds.
				intersolarsystem$drawSpace(renderPass, poseStack, 1.0F, t * 360.0F * 600.0F);
				poseStack.popPose();
				intersolarsystem$fixed(renderPass, poseStack, "far/dyson_ring_2", 520.0F, -90.0F, t * 360.0F * 300.0F, 1.0F);
			}
		}
	}

	@Unique
	private void intersolarsystem$fixed(final RenderPass renderPass, final PoseStack poseStack, final String name,
			final float scale, final float tilt, final float roll, final float brightness) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.XP, tilt);
		poseStack.rotateDegrees(Axis.ZP, roll);
		intersolarsystem$sprite(renderPass, poseStack, name, 100.0F, scale, brightness);
		poseStack.popPose();
	}

	@Unique
	private final java.util.Map<String, GpuBuffer> intersolarsystem$space = new java.util.HashMap<>();

	@Unique
	private void intersolarsystem$sprite(final RenderPass renderPass, final PoseStack poseStack, final String name,
			final float distance, final float scale, final float brightness) {
		GpuBuffer buffer = intersolarsystem$space.computeIfAbsent(name, n -> intersolarsystem$buildSprite(celestialsAtlas, n));
		Matrix4f matrix = applyCelestialBodyTransform(poseStack, distance, scale);
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix,
				new Vector4f(brightness, brightness, brightness, 1.0F));
		drawCelestialBody(() -> "Space " + name, renderPass, transforms, quadIndices.getBuffer(6), buffer, 0);
	}

	/**
	 * The deep sky of space (orbit, the Moon, the mothership, the ship's windows in flight): the Milky Way as a band
	 * of eight segments along a tilted great circle, four coloured nebulae and twelve dense star fields, all drawn
	 * additively so black is nothing. {@code turn}: the sky's slow rotation (degrees).
	 */
	@Unique
	private void intersolarsystem$drawSpace(final RenderPass renderPass, final PoseStack poseStack, final float brightness,
			final float turn) {
		float d = 100.0F;
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, -90.0F);
		poseStack.rotateDegrees(Axis.XP, turn);
		for (int i = 0; i < 12; i++) {
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.XP, i * 67.0F);
			poseStack.rotateDegrees(Axis.ZP, i * 41.0F + 13.0F);
			intersolarsystem$sprite(renderPass, poseStack, "space/stars_" + (i % 4), d, d * 0.62F, 0.75F * brightness);
			poseStack.popPose();
		}
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.ZP, 62.0F);
		for (int i = 0; i < 8; i++) {
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.XP, i * 45.0F);
			poseStack.rotateDegrees(Axis.YP, 90.0F);
			intersolarsystem$sprite(renderPass, poseStack, "space/milky_way_" + i, d, d * 0.42F, 0.9F * brightness);
			poseStack.popPose();
		}
		poseStack.popPose();
		float[][] nebulae = {{35.0F, 20.0F, 0.32F}, {150.0F, -40.0F, 0.26F}, {230.0F, 70.0F, 0.22F}, {300.0F, -15.0F, 0.3F}};
		for (int i = 0; i < nebulae.length; i++) {
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.XP, nebulae[i][0]);
			poseStack.rotateDegrees(Axis.ZP, nebulae[i][1]);
			intersolarsystem$sprite(renderPass, poseStack, "space/nebula_" + i, d, d * nebulae[i][2], 0.85F * brightness);
			poseStack.popPose();
		}
		poseStack.popPose();
	}

	/** Dust and ice grains streaking past the bow while the ship cruises: the feeling of speed. */
	@Unique
	private void intersolarsystem$drawStreaks(final RenderPass renderPass, final PoseStack poseStack, final float time) {
		java.util.Random rnd = new java.util.Random(4242L);
		for (int i = 0; i < 40; i++) {
			float dirX = rnd.nextFloat() * 70.0F - 35.0F;
			float dirZ = rnd.nextFloat() * 70.0F - 35.0F;
			float speed = 0.35F + rnd.nextFloat() * 0.5F;
			float p = (time * speed / 20.0F + rnd.nextFloat()) % 1.0F;
			float distance = 100.0F - 95.0F * p;
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.YP, -90.0F);
			poseStack.rotateDegrees(Axis.ZP, -90.0F);
			poseStack.rotateDegrees(Axis.XP, dirX * (1.0F + p * 1.5F));
			poseStack.rotateDegrees(Axis.ZP, dirZ * (1.0F + p * 1.5F));
			intersolarsystem$sprite(renderPass, poseStack, "space/dust", distance, 0.4F + 2.5F * p * p, Math.min(1.0F, p * 2.0F));
			poseStack.popPose();
		}
	}

	/** The meteor shower ahead of the bow: rocks grow as they close in, offset by where the pilot has moved the ship. */
	@Unique
	private void intersolarsystem$drawMeteors(final RenderPass renderPass, final PoseStack poseStack,
			final float partial) {
		if (intersolarsystem$meteor == null) {
			intersolarsystem$meteor = intersolarsystem$buildSprite(celestialsAtlas, "meteor");
		}
		float elapsed = ClientManeuver.elapsed(partial);
		for (hu.kriwdi.intersolarsystem.travel.MeteorField.Meteor rock : ClientManeuver.field()) {
			float p = (elapsed - rock.appear()) / hu.kriwdi.intersolarsystem.travel.MeteorField.APPROACH_TICKS;
			if (p < 0.0F || p > 1.04F) {
				continue;
			}
			float rx = rock.x() - ClientManeuver.shipX();
			float ry = rock.y() - ClientManeuver.shipY();
			// Close rocks spread out of the view (perspective): the offset grows as they approach.
			float spread = 18.0F + 30.0F * p * p;
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.YP, -90.0F);
			poseStack.rotateDegrees(Axis.XP, rx * spread);
			poseStack.rotateDegrees(Axis.ZP, -90.0F + ry * spread);
			poseStack.rotateDegrees(Axis.YP, (rock.arrive() * 37 % 360) + elapsed * 3.0F);
			float scale = 0.6F + 16.0F * p * p * p * (rock.radius() / 0.25F);
			Matrix4f matrix = applyCelestialBodyTransform(poseStack, EarthInSky.DISTANCE, scale);
			GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix,
					new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
			drawCelestialBody(() -> "Meteor", renderPass, transforms, quadIndices.getBuffer(6), intersolarsystem$meteor,
					0);
			poseStack.popPose();
		}
	}

	/** One quad of a celestial sprite. */
	@Unique
	private static GpuBuffer intersolarsystem$buildSprite(final TextureAtlas atlas, final String name) {
		VertexFormat format = DefaultVertexFormat.POSITION_TEX;
		try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(4 * format.getVertexSize())) {
			BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, format);
			TextureAtlasSprite sprite = atlas.getSprite(ModIds.id(name));
			builder.addVertex(-1.0F, 0.0F, -1.0F).setUv(sprite.getU1(), sprite.getV1());
			builder.addVertex(1.0F, 0.0F, -1.0F).setUv(sprite.getU0(), sprite.getV1());
			builder.addVertex(1.0F, 0.0F, 1.0F).setUv(sprite.getU0(), sprite.getV0());
			builder.addVertex(-1.0F, 0.0F, 1.0F).setUv(sprite.getU1(), sprite.getV0());
			try (MeshData mesh = builder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "Sprite " + name, 32, mesh.vertexBuffer());
			}
		}
	}

	/** Tiles per side of the painted ground, and the size of one tile (in sky units, about blocks). */
	@Unique
	private static final int GROUND_TILES = 9;

	@Unique
	private static final float GROUND_TILE = 36.0F;

	@Unique
	private final java.util.Map<String, GpuBuffer> intersolarsystem$grounds = new java.util.HashMap<>();

	@Unique
	private void intersolarsystem$drawGround(final RenderPass renderPass, final PoseStack poseStack, final float depth,
			final String name) {
		GpuBuffer tiles = intersolarsystem$grounds.computeIfAbsent(name,
				n -> intersolarsystem$buildGround(celestialsAtlas, n));
		int indices = 6 * GROUND_TILES * GROUND_TILES;
		Matrix4f matrix = applyCelestialBodyTransform(poseStack, depth, GROUND_TILE / 2.0F);
		// The airless Moon's ground is lit harshly but its regolith is darker than the painting.
		float light = "moon".equals(name) ? 0.72F : 0.95F;
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix,
				new Vector4f(light, light, light, 1.0F));
		renderPass.pushDebugGroup(() -> "InterSolarSystem ground");
		renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.CELESTIAL));
		RenderSystem.bindDefaultUniforms(renderPass);
		renderPass.setUniform("DynamicTransforms", transforms);
		renderPass.setUniform("Sampler0", celestialsAtlas.getTextureView(), celestialsAtlas.getSampler());
		renderPass.setVertexBuffer(0, tiles.slice());
		renderPass.setIndexBuffer(quadIndices.getBuffer(indices), quadIndices.type());
		renderPass.drawIndexed(indices, 1, 0, 0, 0);
		renderPass.popDebugGroup();
	}

	/** A square of tiles (two units each) of one ground sprite, centred under the viewer. */
	@Unique
	private static GpuBuffer intersolarsystem$buildGround(final TextureAtlas atlas, final String name) {
		VertexFormat format = DefaultVertexFormat.POSITION_TEX;
		int quads = GROUND_TILES * GROUND_TILES;
		try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(quads * 4 * format.getVertexSize())) {
			BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, format);
			TextureAtlasSprite sprite = atlas.getSprite(ModIds.id("ground/" + name));
			for (int i = 0; i < GROUND_TILES; i++) {
				for (int j = 0; j < GROUND_TILES; j++) {
					float x0 = -GROUND_TILES + 2.0F * i;
					float z0 = -GROUND_TILES + 2.0F * j;
					builder.addVertex(x0, 0.0F, z0).setUv(sprite.getU1(), sprite.getV1());
					builder.addVertex(x0 + 2.0F, 0.0F, z0).setUv(sprite.getU0(), sprite.getV1());
					builder.addVertex(x0 + 2.0F, 0.0F, z0 + 2.0F).setUv(sprite.getU0(), sprite.getV0());
					builder.addVertex(x0, 0.0F, z0 + 2.0F).setUv(sprite.getU1(), sprite.getV0());
				}
			}
			try (MeshData mesh = builder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "Ground " + name, 32, mesh.vertexBuffer());
			}
		}
	}

	@Unique
	private void intersolarsystem$drawDisc(final RenderPass renderPass, final PoseStack poseStack, final float height,
			final float scale, final int rgb) {
		Matrix4f matrix = applyCelestialBodyTransform(poseStack, height, scale);
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix,
				new Vector4f(((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, 1.0F));
		renderPass.pushDebugGroup(() -> "InterSolarSystem disc");
		renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.SKY));
		RenderSystem.bindDefaultUniforms(renderPass);
		renderPass.setUniform("DynamicTransforms", transforms);
		renderPass.setVertexBuffer(0, intersolarsystem$disc.slice());
		renderPass.draw(EarthInSky.DISC_VERTICES, 1, 0, 0);
		renderPass.popDebugGroup();
	}

	@Unique
	private void intersolarsystem$drawEarth(final RenderPass renderPass, final PoseStack poseStack, final float pitch,
			final float roll, final float scale, final int phase) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, -90.0F);
		poseStack.rotateDegrees(Axis.XP, pitch);
		poseStack.rotateDegrees(Axis.ZP, roll);
		// Occluder: a black disc slightly smaller than the sprite (the atmosphere rim stays visible).
		intersolarsystem$drawDisc(renderPass, poseStack, EarthInSky.DISTANCE + 0.5F, scale * 0.94F, 0x000000);
		Matrix4f matrix = applyCelestialBodyTransform(poseStack, EarthInSky.DISTANCE, scale);
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix,
				new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
		drawCelestialBody(() -> "Earth", renderPass, transforms, quadIndices.getBuffer(6), intersolarsystem$earthPhases,
				phase * 4);
		poseStack.popPose();
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void intersolarsystem$close(final CallbackInfo ci) {
		if (intersolarsystem$earthPhases != null) {
			intersolarsystem$earthPhases.close();
			intersolarsystem$disc.close();
		}
		intersolarsystem$grounds.values().forEach(GpuBuffer::close);
		if (intersolarsystem$meteor != null) {
			intersolarsystem$meteor.close();
			intersolarsystem$meteor = null;
		}
		intersolarsystem$grounds.clear();
		intersolarsystem$space.values().forEach(GpuBuffer::close);
		intersolarsystem$space.clear();
	}

	/** Eight quads, one per lighting phase, in the same layout as vanilla's moon phases. */
	@Unique
	private static GpuBuffer intersolarsystem$buildEarthPhases(final TextureAtlas atlas) {
		VertexFormat format = DefaultVertexFormat.POSITION_TEX;
		try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(EarthInSky.PHASES * 4 * format.getVertexSize())) {
			BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, format);
			for (int i = 0; i < EarthInSky.PHASES; i++) {
				TextureAtlasSprite sprite = atlas.getSprite(ModIds.id("earth/phase_" + i));
				builder.addVertex(-1.0F, 0.0F, -1.0F).setUv(sprite.getU1(), sprite.getV1());
				builder.addVertex(1.0F, 0.0F, -1.0F).setUv(sprite.getU0(), sprite.getV1());
				builder.addVertex(1.0F, 0.0F, 1.0F).setUv(sprite.getU0(), sprite.getV0());
				builder.addVertex(-1.0F, 0.0F, 1.0F).setUv(sprite.getU1(), sprite.getV0());
			}
			try (MeshData mesh = builder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "Earth phases", 32, mesh.vertexBuffer());
			}
		}
	}

	/** A flat disc (triangle fan) of radius 1 in the XZ plane, for the sky pipeline. */
	@Unique
	private static GpuBuffer intersolarsystem$buildDisc() {
		try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(
				EarthInSky.DISC_VERTICES * DefaultVertexFormat.POSITION.getVertexSize())) {
			BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
			builder.addVertex(0.0F, 0.0F, 0.0F);
			int steps = EarthInSky.DISC_VERTICES - 2;
			for (int i = 0; i <= steps; i++) {
				float a = i * Mth.TWO_PI / steps;
				builder.addVertex(Mth.cos(a), 0.0F, Mth.sin(a));
			}
			try (MeshData mesh = builder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "Earth occluder disc", 32, mesh.vertexBuffer());
			}
		}
	}
}
