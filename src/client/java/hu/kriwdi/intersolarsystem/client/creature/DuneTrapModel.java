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
 * The dune trap: a flat armoured head and a bristled thorax, two great sickle mandibles (a base and a hooked tip,
 * each), a cluster of eyes and six short legs dug in sideways. Buried, only the mandible tips break the sand (the
 * renderer sinks it); opened, it rears up, the mandibles spread wide and snap shut on a beat. Drawn at one and a half
 * times. Texture 128 x 64, tools/art/make_giants.py, dune_trap().
 */
public class DuneTrapModel extends EntityModel<CreatureStates.Trap> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftJaw;
	private final ModelPart rightJaw;
	private final ModelPart[] legs = new ModelPart[6];

	public DuneTrapModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.leftJaw = head.getChild("left_jaw");
		this.rightJaw = head.getChild("right_jaw");
		for (int i = 0; i < 6; i++) {
			legs[i] = body.getChild("leg" + i);
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		CubeListBuilder thorax = CubeListBuilder.create().texOffs(0, 20).addBox(-10.0F, -8.0F, -2.0F, 20, 8, 18);
		for (int i = 0; i < 6; i++) {
			thorax.texOffs(96, 0).addBox(-6.0F + i * 2.4F, -11.0F, 2.0F + (i % 2) * 6.0F, 1, 4, 1);
		}
		PartDefinition body = root.addOrReplaceChild("body", thorax, PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -14.0F, 16, 6, 14),
				PartPose.offset(0.0F, -2.0F, -1.0F));
		PartDefinition left = head.addOrReplaceChild("left_jaw",
				CubeListBuilder.create().texOffs(64, 0).addBox(-1.5F, -1.5F, -12.0F, 3, 3, 12),
				PartPose.offset(5.0F, -3.0F, -13.0F));
		left.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(64, 16).addBox(-1.0F, -1.0F, -8.0F, 2, 2, 8),
				PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.9F, 0.0F));
		PartDefinition right = head.addOrReplaceChild("right_jaw",
				CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-1.5F, -1.5F, -12.0F, 3, 3, 12),
				PartPose.offset(-5.0F, -3.0F, -13.0F));
		right.addOrReplaceChild("tip",
				CubeListBuilder.create().texOffs(64, 16).mirror().addBox(-1.0F, -1.0F, -8.0F, 2, 2, 8),
				PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, -0.9F, 0.0F));
		for (int i = 0; i < 6; i++) {
			boolean leftSide = i % 2 == 0;
			body.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(64, 28)
					.addBox(leftSide ? 0.0F : -10.0F, -1.0F, -1.0F, 10, 2, 2),
					PartPose.offsetAndRotation(leftSide ? 9.0F : -9.0F, -3.0F, 1.0F + (i / 2) * 6.0F, 0.0F,
							(leftSide ? -1 : 1) * (0.3F - (i / 2) * 0.3F), (leftSide ? 1 : -1) * 0.35F));
		}
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Trap state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		if (state.open) {
			// Reared up, jaws wide, snapping on a beat.
			float snap = Mth.clamp((float) Math.sin(t * 0.25F) * 3.0F, -1.0F, 1.0F) * 0.5F + 0.5F;
			head.xRot = -0.45F + Mth.sin(t * 0.1F) * 0.05F;
			leftJaw.yRot = -0.15F - snap * 0.7F;
			rightJaw.yRot = -leftJaw.yRot;
			for (int i = 0; i < 6; i++) {
				legs[i].xRot = Mth.sin(t * 0.4F + i) * 0.2F;
			}
		} else {
			head.xRot = 0.0F;
			leftJaw.yRot = -0.25F + Mth.sin(t * 0.03F) * 0.03F;
			rightJaw.yRot = -leftJaw.yRot;
			for (int i = 0; i < 6; i++) {
				legs[i].xRot = 0.0F;
			}
		}
	}
}
