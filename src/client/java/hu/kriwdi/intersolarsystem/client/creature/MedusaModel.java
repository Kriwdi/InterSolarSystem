package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * The ice-light medusa: a translucent bell with a brighter inner bell, four frilled oral arms and eight long tentacles
 * trailing under it. The bell contracts on each beat (its place in the swarm's wave) and the tentacles stream after.
 * Texture 64 x 64, tools/art/make_giants.py, medusa(); drawn translucent.
 */
public class MedusaModel extends EntityModel<CreatureStates.Medusa> {
	private final ModelPart bell;
	private final ModelPart[] tentacles = new ModelPart[8];
	private final ModelPart[] arms = new ModelPart[4];

	public MedusaModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucent);
		this.bell = root.getChild("bell");
		for (int i = 0; i < 8; i++) {
			tentacles[i] = bell.getChild("tentacle" + i);
		}
		for (int i = 0; i < 4; i++) {
			arms[i] = bell.getChild("arm" + i);
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition bell = root.addOrReplaceChild("bell", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -8.0F, -6.0F, 12, 8, 12)
				.texOffs(0, 20).addBox(-4.0F, -6.0F, -4.0F, 8, 4, 8), PartPose.offset(0.0F, 12.0F, 0.0F));
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			bell.addOrReplaceChild("tentacle" + i,
					CubeListBuilder.create().texOffs(32, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 20, 1),
					PartPose.offset((float) Math.cos(a) * 5.0F, 0.0F, (float) Math.sin(a) * 5.0F));
		}
		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + Math.PI / 4;
			bell.addOrReplaceChild("arm" + i,
					CubeListBuilder.create().texOffs(40, 20).addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2),
					PartPose.offset((float) Math.cos(a) * 1.5F, 0.0F, (float) Math.sin(a) * 1.5F));
		}
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Medusa state) {
		super.setupAnim(state);
		float beat = ((state.ageInTicks + state.phase) % 40.0F) / 40.0F;
		// Contract fast at the start of the beat, relax slowly after.
		float squeeze = beat < 0.2F ? beat / 0.2F : 1.0F - (beat - 0.2F) / 0.8F;
		bell.xScale = 1.0F - squeeze * 0.22F;
		bell.zScale = bell.xScale;
		bell.yScale = 1.0F + squeeze * 0.15F;
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			float spread = 0.12F + squeeze * 0.25F;
			tentacles[i].xRot = (float) Math.sin(a) * spread + Mth.sin(state.ageInTicks * 0.1F + i) * 0.06F;
			tentacles[i].zRot = (float) -Math.cos(a) * spread + Mth.cos(state.ageInTicks * 0.08F + i) * 0.06F;
		}
		for (int i = 0; i < 4; i++) {
			arms[i].yRot = state.ageInTicks * 0.02F;
			arms[i].xRot = Mth.sin(state.ageInTicks * 0.07F + i * 1.5F) * 0.15F;
		}
	}
}
