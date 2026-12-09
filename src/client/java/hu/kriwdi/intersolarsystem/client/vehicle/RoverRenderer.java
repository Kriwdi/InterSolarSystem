package hu.kriwdi.intersolarsystem.client.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.vehicle.Rover;

public class RoverRenderer extends EntityRenderer<Rover, RoverRenderState> {
	public static final ModelLayerLocation SCOUT = new ModelLayerLocation(ModIds.id("scout_rover"), "main");
	public static final ModelLayerLocation HAULER = new ModelLayerLocation(ModIds.id("hauler_rover"), "main");

	private final RoverModel model;
	private final Identifier texture;

	public RoverRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String texture) {
		super(context);
		this.model = new RoverModel(context.bakeLayer(layer));
		this.texture = ModIds.id("textures/entity/rover/" + texture + ".png");
		this.shadowRadius = layer == HAULER ? 1.5F : 1.2F;
	}

	@Override
	public void submit(RoverRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
			CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
		if (state.hurtTime > 0.0F) {
			poseStack.rotateDegrees(Axis.ZP, Mth.sin(state.hurtTime) * state.hurtTime * state.damageTime / 40.0F
					* state.hurtDir);
		}
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.501F, 0.0F);
		collector.submitModel(model, state, poseStack, texture, state.lightCoords, OverlayTexture.NO_OVERLAY,
				state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	@Override
	public RoverRenderState createRenderState() {
		return new RoverRenderState();
	}

	@Override
	public void extractRenderState(Rover rover, RoverRenderState state, float partialTicks) {
		super.extractRenderState(rover, state, partialTicks);
		state.kind = rover.kind();
		state.yRot = rover.getYRot(partialTicks);
		state.wheelRot = Mth.lerp(partialTicks, rover.wheelRotO, rover.wheelRot);
		state.steer = Mth.lerp(partialTicks, rover.steerO, rover.steer);
		state.hurtTime = rover.getHurtTime() - partialTicks;
		state.hurtDir = rover.getHurtDir();
		state.damageTime = Math.max(rover.getDamage() - partialTicks, 0.0F);
	}
}
