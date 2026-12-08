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
 * Dust moth: a furry thorax and abdomen, feathery antennae and two pairs of broad wings that beat in flight and fold
 * back like a roof when it rests. Texture layout: tools/art/make_creature_textures.py, moth().
 */
public class MothModel extends EntityModel<CreatureStates.Moth> {
	private final ModelPart body;
	private final ModelPart abdomen;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftHindWing;
	private final ModelPart rightHindWing;
	private final ModelPart leftAntenna;
	private final ModelPart rightAntenna;

	public MothModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.abdomen = body.getChild("abdomen");
		this.leftWing = body.getChild("left_wing");
		this.rightWing = body.getChild("right_wing");
		this.leftHindWing = body.getChild("left_hind_wing");
		this.rightHindWing = body.getChild("right_hind_wing");
		this.leftAntenna = body.getChild("left_antenna");
		this.rightAntenna = body.getChild("right_antenna");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -2.0F, 3, 3, 4)
						.texOffs(14, 0).addBox(-1.0F, -1.0F, -4.0F, 2, 2, 2),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 5),
				PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, -0.2F, 0.0F, 0.0F));
		body.addOrReplaceChild("left_antenna", CubeListBuilder.create().texOffs(22, 0).addBox(0.0F, 0.0F, -4.0F, 3, 0, 4),
				PartPose.offsetAndRotation(0.3F, -1.0F, -3.5F, 0.5F, -0.4F, 0.0F));
		body.addOrReplaceChild("right_antenna",
				CubeListBuilder.create().texOffs(22, 0).mirror().addBox(-3.0F, 0.0F, -4.0F, 3, 0, 4),
				PartPose.offsetAndRotation(-0.3F, -1.0F, -3.5F, 0.5F, 0.4F, 0.0F));
		body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, -4.0F, 10, 0, 8),
				PartPose.offset(1.5F, -1.5F, -0.5F));
		body.addOrReplaceChild("right_wing",
				CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-10.0F, 0.0F, -4.0F, 10, 0, 8),
				PartPose.offset(-1.5F, -1.5F, -0.5F));
		body.addOrReplaceChild("left_hind_wing",
				CubeListBuilder.create().texOffs(0, 26).addBox(0.0F, 0.0F, 0.0F, 7, 0, 6),
				PartPose.offset(1.5F, -1.2F, 1.5F));
		body.addOrReplaceChild("right_hind_wing",
				CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-7.0F, 0.0F, 0.0F, 7, 0, 6),
				PartPose.offset(-1.5F, -1.2F, 1.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Moth state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		if (state.resting) {
			// Wings folded back over the abdomen like a roof, antennae down.
			body.y = 23.0F;
			leftWing.zRot = 0.35F;
			rightWing.zRot = -0.35F;
			leftWing.yRot = -1.05F;
			rightWing.yRot = 1.05F;
			leftHindWing.zRot = 0.3F;
			rightHindWing.zRot = -0.3F;
			leftHindWing.yRot = -0.6F;
			rightHindWing.yRot = 0.6F;
			leftAntenna.xRot = 0.9F;
			rightAntenna.xRot = 0.9F;
			return;
		}
		float beat = Mth.cos(age * 1.9F);
		leftWing.zRot = beat * 1.1F;
		rightWing.zRot = -beat * 1.1F;
		leftHindWing.zRot = Mth.cos(age * 1.9F - 0.35F) * 1.0F;
		rightHindWing.zRot = -Mth.cos(age * 1.9F - 0.35F) * 1.0F;
		body.y += Mth.sin(age * 1.9F) * 0.8F;
		body.xRot = -0.25F + Mth.sin(age * 0.3F) * 0.1F;
		abdomen.xRot = -0.2F + Mth.sin(age * 1.9F + 1.0F) * 0.08F;
		leftAntenna.yRot = -0.4F + Mth.sin(age * 0.5F) * 0.1F;
		rightAntenna.yRot = 0.4F - Mth.sin(age * 0.5F + 0.7F) * 0.1F;
	}
}
