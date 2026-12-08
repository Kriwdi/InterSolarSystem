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
 * Rot hound: a gaunt, long-legged dog with a ragged mane over the shoulders, a narrow head with a jaw that opens, torn
 * ears and a thin drooping tail. Texture layout: tools/art/make_creature_textures.py, hound().
 */
public class HoundModel extends EntityModel<CreatureStates.Hound> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public HoundModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.jaw = head.getChild("jaw");
		this.tail = root.getChild("tail");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 20).addBox(-3.0F, -7.0F, -3.0F, 6, 14, 6),
				PartPose.offsetAndRotation(0.0F, 12.0F, 1.0F, Mth.HALF_PI, 0.0F, 0.0F));
		body.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(28, 20).addBox(-3.5F, -7.5F, -3.5F, 7, 6, 7),
				PartPose.ZERO);
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6, 6, 5)
						.texOffs(22, 0).addBox(-1.5F, -0.5F, -8.0F, 3, 2, 4)
						.texOffs(52, 0).addBox(-3.0F, -5.5F, -1.0F, 2, 3, 1)
						.texOffs(52, 0).mirror().addBox(1.0F, -5.5F, -1.0F, 2, 3, 1),
				PartPose.offset(0.0F, 10.5F, -6.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(36, 0).addBox(-1.5F, 0.0F, -4.0F, 3, 1, 4),
				PartPose.offset(0.0F, 1.5F, -4.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(10, 42).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2),
				PartPose.offsetAndRotation(0.0F, 10.0F, 8.0F, 0.7F, 0.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 42).addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2);
		CubeListBuilder legMirror = CubeListBuilder.create().texOffs(0, 42).mirror().addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-1.8F, 15.0F, 6.5F));
		root.addOrReplaceChild("left_hind_leg", legMirror, PartPose.offset(1.8F, 15.0F, 6.5F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-1.8F, 15.0F, -4.0F));
		root.addOrReplaceChild("left_front_leg", legMirror, PartPose.offset(1.8F, 15.0F, -4.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Hound state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float age = state.ageInTicks;
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		// A loping gait: front and hind pairs out of step, the spine flexing with it.
		rightHindLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
		leftHindLeg.xRot = Mth.cos(pos * 0.6662F + 0.4F) * 1.4F * speed;
		rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.4F * speed;
		leftFrontLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI + 0.4F) * 1.4F * speed;
		body.xRot = Mth.HALF_PI + Mth.sin(pos * 0.6662F) * 0.06F * speed;
		// Head low and forward when it runs, ribs heave when it stands.
		head.y += speed * 1.2F;
		body.xScale = 1.0F + Mth.sin(age * 0.35F) * 0.025F * (1.0F - speed);
		tail.xRot = 0.7F + speed * 0.5F;
		tail.zRot = Mth.sin(age * 0.2F) * 0.15F;
		// A snarl: the jaw hangs a little and snaps on a bite.
		jaw.xRot = 0.12F + Mth.sin(state.attackAnim * Mth.PI) * 0.7F;
		if (state.howl > 0.0F) {
			float h = Mth.sin(Math.min(1.0F, state.howl) * Mth.PI);
			head.xRot = -1.1F * h;
			head.y -= 1.0F * h;
			jaw.xRot = 0.5F * h;
			body.xRot = Mth.HALF_PI - 0.35F * h;
			rightHindLeg.xRot = 0.6F * h;
			leftHindLeg.xRot = 0.6F * h;
			tail.xRot = 1.2F;
		}
	}
}
