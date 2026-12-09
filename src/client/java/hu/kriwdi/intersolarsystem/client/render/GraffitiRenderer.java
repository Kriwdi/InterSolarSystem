package hu.kriwdi.intersolarsystem.client.render;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.GraffitiBlock;
import hu.kriwdi.intersolarsystem.content.GraffitiBlockEntity;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Draws a graffiti: its picture as a texture of its own (made once per distinct picture and kept for the most
 * recent {@value #CACHE}), on a quad lying just off the surface it was sprayed on.
 */
public class GraffitiRenderer implements BlockEntityRenderer<GraffitiBlockEntity, GraffitiRenderer.State> {
	private static final int CACHE = 256;
	private static final float OFF = 0.004F;
	private static final Map<String, Identifier> TEXTURES = new LinkedHashMap<>(16, 0.75F, true);

	public static class State extends BlockEntityRenderState {
		Direction facing = Direction.NORTH;
		String art = GraffitiBlockEntity.BLANK;
	}

	public GraffitiRenderer(BlockEntityRendererProvider.Context context) {
	}

	public static void register() {
		BlockEntityRendererRegistry.register(UrbanBlocks.GRAFFITI_ENTITY, GraffitiRenderer::new);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(GraffitiBlockEntity graffiti, State state, float partialTicks, Vec3 camera,
			ModelFeatureRenderer.CrumblingOverlay breaking) {
		BlockEntityRenderState.extractBase(graffiti, state, breaking);
		var block = graffiti.getBlockState();
		state.facing = block.hasProperty(GraffitiBlock.FACING) ? block.getValue(GraffitiBlock.FACING) : Direction.NORTH;
		state.art = graffiti.art();
	}

	/** The texture of a picture, made on first sight. */
	private static Identifier texture(String art) {
		Identifier id = TEXTURES.get(art);
		if (id != null) {
			return id;
		}
		int n = GraffitiBlockEntity.SIZE;
		NativeImage image = new NativeImage(n, n, true);
		for (int y = 0; y < n; y++) {
			for (int x = 0; x < n; x++) {
				int argb = GraffitiBlockEntity.PALETTE[Character.digit(art.charAt(y * n + x), 16)];
				image.setPixel(x, y, argb);
			}
		}
		id = ModIds.id("graffiti/" + Integer.toHexString(art.hashCode()) + "_" + TEXTURES.size());
		var manager = Minecraft.getInstance().getTextureManager();
		manager.register(id, new DynamicTexture(id::toString, image));
		TEXTURES.put(art, id);
		if (TEXTURES.size() > CACHE) {
			var eldest = TEXTURES.entrySet().iterator().next();
			manager.release(eldest.getValue());
			TEXTURES.remove(eldest.getKey());
		}
		return id;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (GraffitiBlockEntity.blank(state.art)) {
			return;
		}
		Identifier texture = texture(state.art);
		int light = state.lightCoords;
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		// The picture is laid out facing south (+z) on the north side of the cell; turn it to its facing.
		switch (state.facing) {
			case NORTH -> poseStack.rotateDegrees(Axis.YP, 180.0F);
			case EAST -> poseStack.rotateDegrees(Axis.YP, 90.0F);
			case WEST -> poseStack.rotateDegrees(Axis.YP, -90.0F);
			case UP -> poseStack.rotateDegrees(Axis.XP, -90.0F);
			case DOWN -> poseStack.rotateDegrees(Axis.XP, 90.0F);
			default -> {
			}
		}
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(texture), (pose, v) -> {
			v.addVertex(pose, 0.0F, 0.0F, OFF).setColor(-1).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
			v.addVertex(pose, 1.0F, 0.0F, OFF).setColor(-1).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
			v.addVertex(pose, 1.0F, 1.0F, OFF).setColor(-1).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
			v.addVertex(pose, 0.0F, 1.0F, OFF).setColor(-1).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
		});
		poseStack.popPose();
	}
}
