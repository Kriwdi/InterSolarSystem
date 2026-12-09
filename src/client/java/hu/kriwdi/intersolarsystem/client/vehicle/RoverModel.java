package hu.kriwdi.intersolarsystem.client.vehicle;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The rovers, in model units (16 to a block; the ground at y = 24, the front towards -z, +x on the driver's side).
 * The texture is split into material areas (tools/art/make_rover_textures.py), and every cube takes its faces from the
 * area of its material, so one sheet serves boxes of any size.
 */
public class RoverModel extends EntityModel<RoverRenderState> {
	// Material areas: u, v of the top-left corner.
	static final int[] PANEL = {0, 0};
	static final int[] FRAME = {0, 80};
	static final int[] TYRE = {0, 160};
	static final int[] SEAT = {64, 160};
	static final int[] LAMP = {128, 160};
	static final int[] TAIL = {128, 176};
	static final int[] HUB = {128, 192};
	static final int[] TUBE = {192, 160};  // down to the bottom of the sheet (the dish masts are tall)
	static final int[] SOLAR = {0, 208};

	private final List<ModelPart> wheels = new ArrayList<>();
	private final List<ModelPart> steered = new ArrayList<>();
	private final ModelPart dish;

	public RoverModel(ModelPart root) {
		super(root);
		ModelPart body = root.getChild("body");
		for (int i = 0; body.hasChild("wheel" + i); i++) {
			ModelPart wheel = body.getChild("wheel" + i);
			wheels.add(wheel.getChild("tyre"));
			if (wheel.getInitialPose().z() < -12.0F) {
				steered.add(wheel);
			}
		}
		this.dish = body.getChild("dish");
	}

	private static CubeListBuilder box(int[] material, float x, float y, float z, float w, float h, float d) {
		return CubeListBuilder.create().texOffs(material[0], material[1]).addBox(x, y, z, w, h, d);
	}

	private static void add(PartDefinition part, String name, int[] material, float x, float y, float z, float w,
			float h, float d) {
		part.addOrReplaceChild(name, box(material, x, y, z, w, h, d), PartPose.ZERO);
	}

	private static void wheel(PartDefinition body, int index, float x, float z, float radius, float width) {
		PartDefinition mount = body.addOrReplaceChild("wheel" + index, CubeListBuilder.create(),
				PartPose.offset(x, 24.0F - radius, z));
		float side = Math.signum(x);
		CubeListBuilder tyre = box(TYRE, -width / 2, -radius, -radius, width, radius * 2, radius * 2)
				.texOffs(HUB[0], HUB[1]).addBox(-width / 2 - 0.1F + (side > 0 ? 0.2F : 0.0F), -radius * 0.45F,
						-radius * 0.45F, width, radius * 0.9F, radius * 0.9F);
		mount.addOrReplaceChild("tyre", tyre, PartPose.ZERO);
		// Mudguard over the wheel.
		add(body, "guard" + index, PANEL, x - width / 2 - 0.5F, 24.0F - radius * 2 - 2.0F, z - radius - 1.0F, width + 1.0F,
				1.5F, radius * 2 + 2.0F);
		// Suspension arm back to the chassis.
		add(body, "arm" + index, TUBE, side > 0 ? x - width / 2 - 5.0F : x + width / 2, 24.0F - radius - 1.0F, z - 1.0F,
				5.0F, 2.0F, 2.0F);
	}

	private static void post(PartDefinition body, String name, float x, float z, float top, float bottom) {
		add(body, name, TUBE, x - 0.75F, top, z - 0.75F, 1.5F, bottom - top, 1.5F);
	}

	private static void dish(PartDefinition body, float x, float y, float z) {
		add(body, "mast", TUBE, x - 0.5F, y, z - 0.5F, 1.0F, 22.0F - y, 1.0F);
		body.addOrReplaceChild("dish", box(FRAME, -3.5F, -3.5F, -0.5F, 7.0F, 7.0F, 1.0F)
				.texOffs(HUB[0], HUB[1]).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 2.5F),
				PartPose.offsetAndRotation(x, y - 1.0F, z, -0.5F, 0.6F, 0.0F));
	}

	/** Two seats side by side, an open roll cage, a battery box and a dish on the back. */
	public static LayerDefinition scout() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		add(body, "chassis", FRAME, -12.0F, 13.5F, -24.0F, 24.0F, 3.0F, 48.0F);
		add(body, "skid", FRAME, -8.0F, 16.5F, -18.0F, 16.0F, 1.5F, 36.0F);
		add(body, "nose", PANEL, -12.0F, 9.0F, -28.0F, 24.0F, 4.5F, 14.0F);
		add(body, "bumper", TUBE, -13.0F, 12.0F, -29.5F, 26.0F, 1.5F, 1.5F);
		add(body, "deck", PANEL, -12.0F, 10.5F, 12.0F, 24.0F, 3.0F, 14.0F);
		add(body, "lamp_l", LAMP, 6.0F, 10.0F, -28.3F, 5.0F, 2.5F, 0.5F);
		add(body, "lamp_r", LAMP, -11.0F, 10.0F, -28.3F, 5.0F, 2.5F, 0.5F);
		add(body, "tail_l", TAIL, 8.0F, 11.0F, 25.8F, 3.0F, 1.5F, 0.5F);
		add(body, "tail_r", TAIL, -11.0F, 11.0F, 25.8F, 3.0F, 1.5F, 0.5F);
		for (int s = 0; s < 2; s++) {
			float x = s == 0 ? 6.7F : -6.7F;
			add(body, "seat" + s, SEAT, x - 4.0F, 10.0F, -2.0F, 8.0F, 3.5F, 8.0F);
			add(body, "back" + s, SEAT, x - 4.0F, 0.5F, 5.0F, 8.0F, 10.0F, 2.0F);
		}
		add(body, "console", FRAME, -10.0F, 6.0F, -14.0F, 20.0F, 3.0F, 4.0F);
		add(body, "column", TUBE, 6.2F, 6.5F, -11.0F, 1.0F, 1.0F, 5.0F);
		add(body, "steering_wheel", FRAME, 4.2F, 4.0F, -6.5F, 5.0F, 5.0F, 1.0F);
		post(body, "post0", 11.0F, -9.0F, -5.0F, 13.5F);
		post(body, "post1", -11.0F, -9.0F, -5.0F, 13.5F);
		post(body, "post2", 11.0F, 9.0F, -5.0F, 13.5F);
		post(body, "post3", -11.0F, 9.0F, -5.0F, 13.5F);
		add(body, "bar_front", TUBE, -11.75F, -6.0F, -9.75F, 23.5F, 1.5F, 1.5F);
		add(body, "bar_back", TUBE, -11.75F, -6.0F, 8.25F, 23.5F, 1.5F, 1.5F);
		add(body, "bar_l", TUBE, 10.25F, -6.0F, -9.0F, 1.5F, 1.5F, 18.0F);
		add(body, "bar_r", TUBE, -11.75F, -6.0F, -9.0F, 1.5F, 1.5F, 18.0F);
		add(body, "battery", FRAME, -9.0F, 4.5F, 13.0F, 11.0F, 6.0F, 9.0F);
		add(body, "crate", PANEL, 3.0F, 6.0F, 14.0F, 7.0F, 4.5F, 8.0F);
		dish(body, 9.5F, -12.0F, 22.0F);
		float radius = 6.0F;
		wheel(body, 0, 15.5F, -17.0F, radius, 5.0F);
		wheel(body, 1, -15.5F, -17.0F, radius, 5.0F);
		wheel(body, 2, 15.5F, 17.0F, radius, 5.0F);
		wheel(body, 3, -15.5F, 17.0F, radius, 5.0F);
		return LayerDefinition.create(mesh, 256, 256);
	}

	/** Two rows of two under a solar roof, six wheels and a walled cargo bed. */
	public static LayerDefinition hauler() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		add(body, "chassis", FRAME, -14.0F, 13.0F, -36.0F, 28.0F, 3.0F, 72.0F);
		add(body, "skid", FRAME, -9.0F, 16.0F, -30.0F, 18.0F, 1.5F, 60.0F);
		add(body, "nose", PANEL, -14.0F, 7.5F, -40.0F, 28.0F, 5.5F, 16.0F);
		add(body, "bumper", TUBE, -15.0F, 11.0F, -41.5F, 30.0F, 1.5F, 1.5F);
		add(body, "lamp_l", LAMP, 7.0F, 8.5F, -40.3F, 6.0F, 3.0F, 0.5F);
		add(body, "lamp_r", LAMP, -13.0F, 8.5F, -40.3F, 6.0F, 3.0F, 0.5F);
		add(body, "floor", PANEL, -14.0F, 11.0F, -24.0F, 28.0F, 2.0F, 42.0F);
		float[] rows = {-8.8F, 7.2F};
		for (int r = 0; r < 2; r++) {
			for (int s = 0; s < 2; s++) {
				float x = s == 0 ? 7.2F : -7.2F;
				String n = r + "_" + s;
				add(body, "seat" + n, SEAT, x - 4.5F, 8.5F, rows[r] - 3.0F, 9.0F, 3.0F, 8.0F);
				add(body, "back" + n, SEAT, x - 4.5F, -1.0F, rows[r] + 4.0F, 9.0F, 10.0F, 2.0F);
			}
		}
		add(body, "console", FRAME, -12.0F, 4.0F, -24.0F, 24.0F, 4.0F, 5.0F);
		add(body, "column", TUBE, 6.7F, 4.5F, -20.0F, 1.0F, 1.0F, 5.0F);
		add(body, "steering_wheel", FRAME, 4.7F, 2.0F, -15.5F, 5.0F, 5.0F, 1.0F);
		post(body, "post0", 13.0F, -22.0F, -12.0F, 11.0F);
		post(body, "post1", -13.0F, -22.0F, -12.0F, 11.0F);
		post(body, "post2", 13.0F, 16.0F, -12.0F, 11.0F);
		post(body, "post3", -13.0F, 16.0F, -12.0F, 11.0F);
		post(body, "post4", 13.0F, -3.0F, -12.0F, 11.0F);
		post(body, "post5", -13.0F, -3.0F, -12.0F, 11.0F);
		add(body, "roof", SOLAR, -15.0F, -13.0F, -24.0F, 30.0F, 1.0F, 42.0F);
		add(body, "roof_frame", TUBE, -15.5F, -12.0F, -24.5F, 31.0F, 1.0F, 1.0F);
		// Cargo bed behind the seats.
		add(body, "bed", FRAME, -14.0F, 10.0F, 18.0F, 28.0F, 3.0F, 20.0F);
		add(body, "bed_l", PANEL, 13.0F, 4.0F, 18.0F, 1.0F, 6.0F, 20.0F);
		add(body, "bed_r", PANEL, -14.0F, 4.0F, 18.0F, 1.0F, 6.0F, 20.0F);
		add(body, "bed_back", PANEL, -14.0F, 4.0F, 37.0F, 28.0F, 6.0F, 1.0F);
		add(body, "crate0", PANEL, -11.0F, 3.0F, 21.0F, 9.0F, 7.0F, 8.0F);
		add(body, "crate1", FRAME, 1.0F, 5.0F, 23.0F, 10.0F, 5.0F, 10.0F);
		add(body, "tail_l", TAIL, 9.0F, 11.0F, 37.8F, 4.0F, 1.5F, 0.5F);
		add(body, "tail_r", TAIL, -13.0F, 11.0F, 37.8F, 4.0F, 1.5F, 0.5F);
		dish(body, 11.0F, -22.0F, 35.0F);
		float radius = 6.5F;
		float[] axles = {-26.0F, 0.0F, 26.0F};
		for (int a = 0; a < 3; a++) {
			wheel(body, a * 2, 18.0F, axles[a], radius, 6.0F);
			wheel(body, a * 2 + 1, -18.0F, axles[a], radius, 6.0F);
		}
		return LayerDefinition.create(mesh, 256, 256);
	}

	@Override
	public void setupAnim(RoverRenderState state) {
		super.setupAnim(state);
		for (ModelPart tyre : wheels) {
			tyre.xRot = -state.wheelRot;
		}
		for (ModelPart wheel : steered) {
			wheel.yRot = -state.steer;
		}
		dish.yRot += state.ageInTicks * 0.01F;
	}
}
