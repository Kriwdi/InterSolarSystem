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
 * The sky whale: a long gas-bag with a ridge along the top, a blunt head lobe, a keel under the belly with a fringe of
 * eight feeding tendrils hanging from it, two rows of six lightning sacs along the flanks, side flippers and a broad
 * tail fluke. The bag breathes (swells and settles), the flippers row slowly, the tendrils sway. Drawn at twice its
 * model. Texture 256 x 128, tools/art/make_giants.py, sky_whale().
 */
public class SkyWhaleModel extends EntityModel<CreatureStates.SkyWhale> {
	private final ModelPart body;
	private final ModelPart bag;
	private final ModelPart leftFin;
	private final ModelPart rightFin;
	private final ModelPart tail;
	private final ModelPart[] tendrils = new ModelPart[8];

	public SkyWhaleModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.bag = body.getChild("bag");
		this.leftFin = body.getChild("left_fin");
		this.rightFin = body.getChild("right_fin");
		this.tail = body.getChild("tail");
		for (int i = 0; i < tendrils.length; i++) {
			tendrils[i] = body.getChild("tendril" + i);
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 64).addBox(-10.0F, -15.0F, -30.0F, 20, 14, 10)
				.texOffs(64, 64).addBox(-7.0F, 0.0F, -15.0F, 14, 4, 30), PartPose.offset(0.0F, 10.0F, 0.0F));
		CubeListBuilder bag = CubeListBuilder.create()
				.texOffs(0, 0).addBox(-13.0F, -18.0F, -22.0F, 26, 18, 44)
				.texOffs(144, 0).addBox(-8.0F, -21.0F, -18.0F, 16, 4, 36);
		for (int i = 0; i < 6; i++) {
			float z = -17.0F + i * 6.0F;
			bag.texOffs(156, 64).addBox(12.0F, -9.0F, z, 4, 4, 5);
			bag.texOffs(156, 64).mirror().addBox(-16.0F, -9.0F, z, 4, 4, 5).mirror(false);
		}
		body.addOrReplaceChild("bag", bag, PartPose.ZERO);
		body.addOrReplaceChild("left_fin", CubeListBuilder.create().texOffs(156, 76).addBox(0.0F, 0.0F, -5.0F, 14, 1, 10),
				PartPose.offsetAndRotation(12.0F, -3.0F, -10.0F, 0.0F, 0.0F, 0.3F));
		body.addOrReplaceChild("right_fin",
				CubeListBuilder.create().texOffs(156, 76).mirror().addBox(-14.0F, 0.0F, -5.0F, 14, 1, 10),
				PartPose.offsetAndRotation(-12.0F, -3.0F, -10.0F, 0.0F, 0.0F, -0.3F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(156, 90).addBox(-11.0F, 0.0F, 0.0F, 22, 1, 10),
				PartPose.offset(0.0F, -8.0F, 21.0F));
		for (int i = 0; i < 8; i++) {
			float x = (i % 2 == 0 ? 1 : -1) * (2.0F + (i / 2) % 2 * 3.0F);
			float z = -12.0F + (i / 2) * 7.0F;
			body.addOrReplaceChild("tendril" + i,
					CubeListBuilder.create().texOffs(0, 90).addBox(-0.5F, 0.0F, -0.5F, 1, 16, 1),
					PartPose.offset(x, 4.0F, z));
		}
		return LayerDefinition.create(mesh, 256, 128);
	}

	@Override
	public void setupAnim(CreatureStates.SkyWhale state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		float breath = 1.0F + Mth.sin(t * 0.04F) * 0.025F;
		bag.xScale = breath;
		bag.yScale = breath;
		body.zRot = Mth.sin(t * 0.017F) * 0.03F;
		body.xRot = Mth.sin(t * 0.021F) * 0.02F;
		leftFin.zRot = 0.3F + Mth.sin(t * 0.06F) * 0.35F;
		rightFin.zRot = -leftFin.zRot;
		tail.xRot = Mth.sin(t * 0.05F + 1.0F) * 0.25F;
		for (int i = 0; i < tendrils.length; i++) {
			tendrils[i].xRot = Mth.sin(t * 0.05F + i * 0.8F) * 0.18F + 0.08F;
			tendrils[i].zRot = Mth.sin(t * 0.037F + i * 1.3F) * 0.12F;
		}
	}
}
