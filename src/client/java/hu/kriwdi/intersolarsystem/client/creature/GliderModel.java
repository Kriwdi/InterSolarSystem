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
 * Cave glider: a flat body with a small head and four glowing eyes, broad two-part membrane wings that ripple in a
 * slow wave (the outer part lags) and a whip tail. Texture: 64 x 64.
 */
public class GliderModel extends EntityModel<CreatureStates.Small> {
	private final ModelPart leftInner;
	private final ModelPart rightInner;
	private final ModelPart leftOuter;
	private final ModelPart rightOuter;
	private final ModelPart tail;

	public GliderModel(ModelPart root) {
		super(root);
		ModelPart body = root.getChild("body");
		this.leftInner = body.getChild("left_inner");
		this.rightInner = body.getChild("right_inner");
		this.leftOuter = leftInner.getChild("left_outer");
		this.rightOuter = rightInner.getChild("right_outer");
		this.tail = body.getChild("tail");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -1.0F, -4.0F, 6, 2, 8)
						.texOffs(0, 30).addBox(-2.0F, -1.0F, -7.0F, 4, 2, 3),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		PartDefinition li = body.addOrReplaceChild("left_inner",
				CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, -4.0F, 7, 0, 9), PartPose.offset(3, 0, 0));
		li.addOrReplaceChild("left_outer", CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, 0.0F, -3.0F, 7, 0, 7),
				PartPose.offset(7, 0, 0));
		PartDefinition ri = body.addOrReplaceChild("right_inner", CubeListBuilder.create().texOffs(0, 12).mirror()
				.addBox(-7.0F, 0.0F, -4.0F, 7, 0, 9), PartPose.offset(-3, 0, 0));
		ri.addOrReplaceChild("right_outer", CubeListBuilder.create().texOffs(0, 22).mirror()
				.addBox(-7.0F, 0.0F, -3.0F, 7, 0, 7), PartPose.offset(-7, 0, 0));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 10),
				PartPose.offset(0, 0, 4));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Small state) {
		super.setupAnim(state);
		float t = state.ageInTicks * 0.22F;
		leftInner.zRot = Mth.sin(t) * 0.35F;
		rightInner.zRot = -Mth.sin(t) * 0.35F;
		leftOuter.zRot = Mth.sin(t - 0.9F) * 0.5F;
		rightOuter.zRot = -Mth.sin(t - 0.9F) * 0.5F;
		tail.yRot = Mth.sin(t * 0.7F) * 0.3F;
		tail.xRot = -0.1F + Mth.cos(t * 0.5F) * 0.1F;
		root().getChild("body").xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F;
	}
}
