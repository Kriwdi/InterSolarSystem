package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.creature.ChargingAnimal;

/**
 * Ash ram: a woolly body on long, thin legs, a long face and two horns that curl down past the cheeks. Texture
 * layout: tools/art/make_creature_textures.py, ram().
 */
public class RamModel extends EntityModel<CreatureStates.Charger> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public RamModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-4.5F, -8.0F, -6.0F, 9, 16, 8),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, Mth.HALF_PI, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -8.0F, 6, 6, 8),
				PartPose.offsetAndRotation(0.0F, 4.0F, -7.0F, 0.25F, 0.0F, 0.0F));
		// Horns: a ridged base beside each ear, the tip curling forward and down.
		PartDefinition rightHorn = head.addOrReplaceChild("right_horn",
				CubeListBuilder.create().texOffs(28, 0).addBox(-2.0F, -2.0F, -2.0F, 2, 4, 4),
				PartPose.offsetAndRotation(-3.0F, -3.0F, -1.5F, 0.0F, 0.0F, 0.25F));
		rightHorn.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(40, 0).addBox(-2.0F, 0.0F, -2.0F, 2, 3, 2),
				PartPose.offsetAndRotation(0.0F, 2.0F, -1.5F, -0.6F, 0.0F, 0.0F));
		PartDefinition leftHorn = head.addOrReplaceChild("left_horn",
				CubeListBuilder.create().texOffs(28, 0).mirror().addBox(0.0F, -2.0F, -2.0F, 2, 4, 4),
				PartPose.offsetAndRotation(3.0F, -3.0F, -1.5F, 0.0F, 0.0F, -0.25F));
		leftHorn.addOrReplaceChild("tip",
				CubeListBuilder.create().texOffs(40, 0).mirror().addBox(0.0F, 0.0F, -2.0F, 2, 3, 2),
				PartPose.offsetAndRotation(0.0F, 2.0F, -1.5F, -0.6F, 0.0F, 0.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 44).addBox(-1.0F, 0.0F, 0.0F, 2, 3, 2),
				PartPose.offsetAndRotation(0.0F, 5.0F, 8.0F, 0.5F, 0.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3);
		CubeListBuilder legMirror = CubeListBuilder.create().texOffs(0, 44).mirror()
				.addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.5F, 12.0F, 6.0F));
		root.addOrReplaceChild("left_hind_leg", legMirror, PartPose.offset(2.5F, 12.0F, 6.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.5F, 12.0F, -5.5F));
		root.addOrReplaceChild("left_front_leg", legMirror, PartPose.offset(2.5F, 12.0F, -5.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Charger state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float age = state.ageInTicks;
		head.xRot = 0.25F + state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		rightHindLeg.xRot = Mth.cos(pos * 0.6662F) * 1.1F * speed;
		leftHindLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.1F * speed;
		rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.1F * speed;
		leftFrontLeg.xRot = Mth.cos(pos * 0.6662F) * 1.1F * speed;
		tail.xRot = 0.5F + Mth.sin(age * 0.3F) * 0.1F;
		// Chewing: the jaw works while it stands about.
		if (speed < 0.05F && state.phase == ChargingAnimal.IDLE) {
			head.zRot = Mth.sin(age * 0.5F) * 0.04F;
		}
		if (!state.onGround) {
			// In a leap: forelegs tucked, hind legs pushed back.
			rightFrontLeg.xRot = -0.9F;
			leftFrontLeg.xRot = -0.9F;
			rightHindLeg.xRot = 0.8F;
			leftHindLeg.xRot = 0.8F;
		}
		if (state.sheared) {
			body.xScale = 0.86F;
			body.zScale = 0.86F;
			body.y += 0.6F;
		}
		switch (state.phase) {
			case ChargingAnimal.WINDUP -> {
				// Rears a little, then drops the head with the horns forward.
				float t = Math.min(1.0F, state.phaseTime / 8.0F);
				head.xRot = Mth.lerp(t, -0.3F, 0.9F);
				head.y += t * 2.0F;
				rightFrontLeg.xRot = -0.4F * (1.0F - t);
				leftFrontLeg.xRot = -0.4F * (1.0F - t);
			}
			case ChargingAnimal.CHARGING -> {
				head.xRot = 0.9F;
				head.y += 2.0F;
				tail.xRot = -0.2F;
			}
			default -> {
			}
		}
	}
}
