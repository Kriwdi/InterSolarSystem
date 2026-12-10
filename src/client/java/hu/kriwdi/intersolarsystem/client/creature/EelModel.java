package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Brine eel: a narrow head, three body segments and a tail fin that swing side to side. Texture: 64 x 64. */
public class EelModel extends EntityModel<CreatureStates.Small> {
	private final ModelPart[] segments = new ModelPart[4];

	public EelModel(ModelPart root) {
		super(root);
		ModelPart s = root.getChild("head");
		for (int i = 0; i < 4; i++) {
			s = s.getChild("seg" + i);
			segments[i] = s;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -4.0F, 3, 3, 4), PartPose.offset(0, 21.5F, -8));
		PartDefinition s0 = head.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(0, 8)
				.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 6).texOffs(20, 18).addBox(0.0F, -3.5F, 0.0F, 0, 2, 12),
				PartPose.ZERO);
		PartDefinition s1 = s0.addOrReplaceChild("seg1",
				CubeListBuilder.create().texOffs(20, 8).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 6), PartPose.offset(0, 0, 6));
		PartDefinition s2 = s1.addOrReplaceChild("seg2",
				CubeListBuilder.create().texOffs(20, 8).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 6), PartPose.offset(0, 0, 6));
		s2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, -2.0F, 0.0F, 0, 4, 5),
				PartPose.offset(0, 0, 6));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Small state) {
		super.setupAnim(state);
		float t = state.ageInTicks * (state.inWater ? 0.45F : 1.2F);
		for (int i = 0; i < 4; i++) {
			segments[i].yRot = Mth.sin(t - i * 1.0F) * (0.25F + i * 0.08F);
		}
		if (!state.inWater) {
			root().getChild("head").zRot = Mth.HALF_PI;
		}
	}
}
