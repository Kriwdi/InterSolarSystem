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
 * Acid toad: a squat, wide body, a flat head with bulging eyes, two glowing throat sacs, short forelegs and long
 * folded hind legs that straighten in a leap. Texture layout: tools/art/make_creature_textures.py, toad().
 */
public class ToadModel extends EntityModel<CreatureStates.Toad> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftSac;
	private final ModelPart rightSac;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;

	public ToadModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.leftSac = head.getChild("left_sac");
		this.rightSac = head.getChild("right_sac");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -5.0F, -4.5F, 8, 5, 9),
				PartPose.offset(0.0F, 22.0F, 0.5F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 14).addBox(-3.5F, -3.0F, -4.0F, 7, 3, 4)
						.texOffs(22, 14).addBox(-3.5F, -4.5F, -3.0F, 2, 2, 2)
						.texOffs(22, 14).mirror().addBox(1.5F, -4.5F, -3.0F, 2, 2, 2),
				PartPose.offset(0.0F, -1.0F, -4.5F));
		head.addOrReplaceChild("right_sac", CubeListBuilder.create().texOffs(34, 0).addBox(-1.0F, -1.0F, -1.5F, 2, 2, 3),
				PartPose.offset(-2.0F, 0.5F, -2.0F));
		head.addOrReplaceChild("left_sac",
				CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-1.0F, -1.0F, -1.5F, 2, 2, 3),
				PartPose.offset(2.0F, 0.5F, -2.0F));
		CubeListBuilder front = CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2);
		CubeListBuilder frontMirror = CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2);
		root.addOrReplaceChild("right_front_leg", front, PartPose.offset(-3.0F, 21.0F, -2.5F));
		root.addOrReplaceChild("left_front_leg", frontMirror, PartPose.offset(3.0F, 21.0F, -2.5F));
		CubeListBuilder hind = CubeListBuilder.create().texOffs(8, 22).addBox(-1.5F, 0.0F, -2.5F, 3, 2, 5);
		CubeListBuilder hindMirror = CubeListBuilder.create().texOffs(8, 22).mirror().addBox(-1.5F, 0.0F, -2.5F, 3, 2, 5);
		root.addOrReplaceChild("right_hind_leg", hind, PartPose.offset(-4.5F, 22.0F, 3.0F));
		root.addOrReplaceChild("left_hind_leg", hindMirror, PartPose.offset(4.5F, 22.0F, 3.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Toad state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;
		// Breathing, and the sacs pulse in a slow croak; they swell up before a spit.
		body.yScale = 1.0F + Mth.sin(age * 0.15F) * 0.03F;
		float croak = Math.max(0.0F, Mth.sin(age * 0.05F) - 0.7F) * 1.5F;
		float sac = 1.0F + Math.max(croak, state.inflate * 1.4F) + Mth.sin(age * 0.6F) * 0.04F * croak;
		for (ModelPart s : new ModelPart[] { leftSac, rightSac }) {
			s.xScale = sac;
			s.yScale = sac;
			s.zScale = sac;
		}
		if (state.inflate > 0.0F) {
			head.xRot = -0.25F * state.inflate;
		}
		if (!state.onGround) {
			// Leaping: hind legs straighten behind, forelegs reach forward, the body tips with the arc.
			float tip = Mth.clamp(-state.verticalSpeed * 2.5F, -0.5F, 0.5F);
			body.xRot = tip;
			rightHindLeg.xRot = 1.2F;
			leftHindLeg.xRot = 1.2F;
			rightHindLeg.z += 2.0F;
			leftHindLeg.z += 2.0F;
			rightFrontLeg.xRot = -1.0F;
			leftFrontLeg.xRot = -1.0F;
		}
	}
}
