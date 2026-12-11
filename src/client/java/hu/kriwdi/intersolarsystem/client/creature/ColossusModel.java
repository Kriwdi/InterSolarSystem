package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The sulphur colossus: a crusted mound on four stumps, a second mound over it crowned by a vent cone with a rim, a
 * low blunt head with glowing slits at the front, sulphur spikes standing out of the crust. It walks like an elephant,
 * the mound rocking; the vent swells as it holds more heat. Drawn at one and a half times. Texture 128 x 128,
 * tools/art/make_giants.py, colossus().
 */
public class ColossusModel extends EntityModel<CreatureStates.Colossus> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart vent;
	private final ModelPart[] legs = new ModelPart[4];

	public ColossusModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.vent = body.getChild("vent");
		for (int i = 0; i < 4; i++) {
			legs[i] = root.getChild("leg" + i);
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		CubeListBuilder crust = CubeListBuilder.create()
				.texOffs(0, 0).addBox(-13.0F, -16.0F, -15.0F, 26, 16, 30)
				.texOffs(0, 46).addBox(-10.0F, -26.0F, -11.0F, 20, 10, 22);
		float[][] spikes = {{-12, -17, -12}, {10, -17, -8}, {-11, -17, 6}, {9, -17, 11}, {-7, -27, -8}, {5, -27, 7},
				{-2, -17, 13}, {12, -10, 2}, {-14, -10, -2}};
		for (float[] s : spikes) {
			crust.texOffs(84, 74).addBox(s[0], s[1] - 5.0F, s[2], 3, 6, 3);
		}
		PartDefinition body = root.addOrReplaceChild("body", crust, PartPose.offset(0.0F, 10.0F, 0.0F));
		body.addOrReplaceChild("vent", CubeListBuilder.create()
				.texOffs(84, 46).addBox(-5.0F, -8.0F, -5.0F, 10, 8, 10)
				.texOffs(84, 64).addBox(-3.0F, -11.0F, -3.0F, 6, 3, 6), PartPose.offset(0.0F, -26.0F, 2.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 78).addBox(-6.0F, -5.0F, -9.0F, 12, 9, 10),
				PartPose.offset(0.0F, -4.0F, -15.0F));
		float[][] legAt = {{9, -10}, {-9, -10}, {9, 10}, {-9, 10}};
		for (int i = 0; i < 4; i++) {
			root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(48, 78).addBox(-4.0F, 0.0F, -4.0F, 8, 14, 8),
					PartPose.offset(legAt[i][0], 10.0F, legAt[i][1]));
		}
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CreatureStates.Colossus state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos * 0.5F;
		float amp = Math.min(1.0F, state.walkAnimationSpeed * 1.5F);
		for (int i = 0; i < 4; i++) {
			float phase = (i == 0 || i == 3) ? 0.0F : Mth.PI;
			legs[i].xRot = Mth.cos(pos + phase) * 0.5F * amp;
		}
		body.zRot = Mth.sin(pos) * 0.05F * amp;
		body.y = 10.0F + Math.abs(Mth.sin(pos)) * 0.8F * amp;
		head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.3F;
		head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F + Mth.sin(state.ageInTicks * 0.05F) * 0.03F;
		float swell = 1.0F + state.heat / 100.0F * 0.25F + Mth.sin(state.ageInTicks * 0.2F) * 0.02F * (state.heat / 50.0F);
		vent.xScale = swell;
		vent.zScale = swell;
	}
}
