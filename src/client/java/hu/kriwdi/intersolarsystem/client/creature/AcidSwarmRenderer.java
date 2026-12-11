package hu.kriwdi.intersolarsystem.client.creature;

import java.util.HashMap;
import java.util.Map;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.creature.AcidSwarm;

/**
 * The acid mist swarm: no body, only its motes, each a small glowing quad turned to the camera. Where each mote sits is
 * worked out here from the swarm's shape (sphere, ring, spiral, arrowhead, scattered), its own fixed random place in
 * that shape and the time; when the shape changes, every mote slides from its old place to its new one over a second.
 */
public class AcidSwarmRenderer extends EntityRenderer<AcidSwarm, AcidSwarmRenderer.State> {
	private static final RenderType TYPE = RenderTypes.entityTranslucentEmissive(CreatureRenderers.texture("acid_mote"));
	/** Per swarm: the shape it last had, the one before, and when it changed (client ticks). */
	private static final Map<Integer, float[]> SHAPES = new HashMap<>();

	public AcidSwarmRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.0F;
	}

	public static class State extends EntityRenderState {
		public int shape;
		public int previous;
		public float blend = 1.0F;
		public int motes;
		public float yaw;
		public int seed;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(AcidSwarm entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		float now = entity.tickCount + partialTicks;
		float[] memo = SHAPES.computeIfAbsent(entity.getId(), k -> new float[] {entity.shape(), entity.shape(), -100});
		if ((int) memo[0] != entity.shape()) {
			memo[1] = memo[0];
			memo[0] = entity.shape();
			memo[2] = now;
		}
		if (SHAPES.size() > 64) {
			SHAPES.keySet().removeIf(id -> id != entity.getId() && SHAPES.size() > 32);
		}
		state.shape = (int) memo[0];
		state.previous = (int) memo[1];
		state.blend = Mth.clamp((now - memo[2]) / 20.0F, 0.0F, 1.0F);
		state.motes = entity.motes();
		state.yaw = entity.getYRot(partialTicks);
		state.seed = entity.getUUID().hashCode();
	}

	@Override
	protected int getBlockLightLevel(AcidSwarm entity, BlockPos pos) {
		return 12;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.0F, 1.75F, 0.0F);
		Vector3f right = camera.orientation.transform(new Vector3f(1, 0, 0));
		Vector3f up = camera.orientation.transform(new Vector3f(0, 1, 0));
		float t = state.ageInTicks;
		float cos = Mth.cos(-state.yaw * Mth.DEG_TO_RAD);
		float sin = Mth.sin(-state.yaw * Mth.DEG_TO_RAD);
		int light = state.lightCoords;
		collector.submitCustomGeometry(poseStack, TYPE, (pose, v) -> {
			Vector3f a = new Vector3f();
			Vector3f b = new Vector3f();
			for (int i = 0; i < state.motes; i++) {
				place(state.previous, i, state.seed, t, a);
				place(state.shape, i, state.seed, t, b);
				a.lerp(b, smooth(state.blend));
				// Into the swarm's heading (the shapes are laid out facing -z).
				float x = a.x * cos - a.z * sin;
				float z = a.x * sin + a.z * cos;
				float s = 0.07F + hash(state.seed, i, 7) * 0.08F;
				int alpha = 150 + (int) (hash(state.seed, i, 8) * 100);
				int colour = alpha << 24 | (hash(state.seed, i, 9) < 0.3F ? 0xe8f070 : 0xc8d850);
				float rx = right.x * s;
				float ry = right.y * s;
				float rz = right.z * s;
				float ux = up.x * s;
				float uy = up.y * s;
				float uz = up.z * s;
				vertex(v, pose, x - rx - ux, a.y - ry - uy, z - rz - uz, 0, 1, colour, light);
				vertex(v, pose, x + rx - ux, a.y + ry - uy, z + rz - uz, 1, 1, colour, light);
				vertex(v, pose, x + rx + ux, a.y + ry + uy, z + rz + uz, 1, 0, colour, light);
				vertex(v, pose, x - rx + ux, a.y - ry + uy, z - rz + uz, 0, 0, colour, light);
			}
		});
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer v, PoseStack.Pose pose, float x, float y,
			float z, float u, float w, int colour, int light) {
		v.addVertex(pose, x, y, z).setColor(colour).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
				.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}

	private static float smooth(float f) {
		return f * f * (3 - 2 * f);
	}

	/** A fixed random number in 0..1 for mote {@code i} of a swarm, one per {@code salt}. */
	static float hash(int seed, int i, int salt) {
		int h = seed * 31 + i * 0x9E3779B1 + salt * 0x85EBCA6B;
		h ^= h >>> 16;
		h *= 0x7feb352d;
		h ^= h >>> 15;
		h *= 0x846ca68b;
		h ^= h >>> 16;
		return (h & 0xFFFFFF) / (float) 0x1000000;
	}

	/** Where mote {@code i} sits in a shape, relative to the swarm's centre, facing -z. */
	static void place(int shape, int i, int seed, float t, Vector3f out) {
		float a = hash(seed, i, 1);
		float b = hash(seed, i, 2);
		float c = hash(seed, i, 3);
		float jx = Mth.sin(t * 0.31F + i * 1.7F) * 0.08F;
		float jy = Mth.sin(t * 0.27F + i * 2.3F) * 0.08F;
		switch (shape) {
			case AcidSwarm.RING -> {
				float ang = a * Mth.TWO_PI + t * 0.05F;
				float r = 3.5F + (b - 0.5F) * 0.9F;
				out.set(Mth.cos(ang) * r, (c - 0.5F) * 0.7F, Mth.sin(ang) * r);
			}
			case AcidSwarm.SPIRAL -> {
				float ang = a * Mth.TWO_PI * 2 + t * 0.08F;
				float r = 0.4F + a * 2.8F;
				out.set(Mth.cos(ang) * r, (a - 0.5F) * 4.0F + (b - 0.5F) * 0.3F, Mth.sin(ang) * r);
			}
			case AcidSwarm.ARROW -> {
				float along = b;
				out.set((a - 0.5F) * along * 3.0F, (c - 0.5F) * 0.6F * along, -2.2F + along * 4.0F);
			}
			case AcidSwarm.SCATTERED -> {
				float ang = a * Mth.TWO_PI;
				float el = (b - 0.5F) * Mth.PI;
				float r = 3.0F + c * 5.0F + Mth.sin(t * 0.02F + i) * 0.5F;
				out.set(Mth.cos(ang) * Mth.cos(el) * r, Mth.sin(el) * r * 0.6F, Mth.sin(ang) * Mth.cos(el) * r);
			}
			default -> {
				float ang = a * Mth.TWO_PI + t * 0.02F;
				float el = (float) Math.asin(2 * b - 1);
				float r = 1.8F * (float) Math.cbrt(c);
				out.set(Mth.cos(ang) * Mth.cos(el) * r, Mth.sin(el) * r, Mth.sin(ang) * Mth.cos(el) * r);
			}
		}
		out.add(jx, jy, -jx);
	}
}
