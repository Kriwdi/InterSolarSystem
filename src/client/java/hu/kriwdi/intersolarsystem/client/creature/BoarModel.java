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
 * Rustback boar: a heavy body on short legs with a bristle ridge along the spine, a low head with a snout, tusks and
 * floppy ears. Texture layout: tools/art/make_creature_textures.py, boar().
 */
public class BoarModel extends EntityModel<CreatureStates.Charger> {
	private final ModelPart body;
	private final ModelPart ridge;
	private final ModelPart head;
	private final ModelPart leftEar;
	private final ModelPart rightEar;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public BoarModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.ridge = body.getChild("ridge");
		this.head = root.getChild("head");
		this.leftEar = head.getChild("left_ear");
		this.rightEar = head.getChild("right_ear");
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
				CubeListBuilder.create().texOffs(0, 22).addBox(-5.0F, -8.0F, -7.0F, 10, 16, 9),
				PartPose.offsetAndRotation(0.0F, 11.0F, 1.0F, Mth.HALF_PI, 0.0F, 0.0F));
		body.addOrReplaceChild("ridge", CubeListBuilder.create().texOffs(38, 22).addBox(-1.5F, -8.0F, 0.0F, 3, 13, 2),
				PartPose.offset(0.0F, 0.0F, 2.0F));
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -7.0F, 8, 8, 7)
						.texOffs(30, 0).addBox(-2.5F, 0.0F, -10.0F, 5, 4, 3)
						.texOffs(46, 0).addBox(-3.6F, -1.0F, -9.0F, 1, 3, 1)
						.texOffs(46, 0).mirror().addBox(2.6F, -1.0F, -9.0F, 1, 3, 1),
				PartPose.offset(0.0F, 13.0F, -7.0F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(50, 0).addBox(0.0F, -2.0F, 0.0F, 2, 2, 1),
				PartPose.offsetAndRotation(2.5F, -3.5F, -2.5F, 0.0F, 0.0F, 0.5F));
		head.addOrReplaceChild("right_ear",
				CubeListBuilder.create().texOffs(50, 0).mirror().addBox(-2.0F, -2.0F, 0.0F, 2, 2, 1),
				PartPose.offsetAndRotation(-2.5F, -3.5F, -2.5F, 0.0F, 0.0F, -0.5F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(16, 48).addBox(-0.5F, 0.0F, 0.0F, 1, 4, 1),
				PartPose.offsetAndRotation(0.0F, 10.0F, 9.0F, 0.4F, 0.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4);
		CubeListBuilder legMirror = CubeListBuilder.create().texOffs(0, 48).mirror().addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.0F, 18.0F, 6.0F));
		root.addOrReplaceChild("left_hind_leg", legMirror, PartPose.offset(3.0F, 18.0F, 6.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.0F, 18.0F, -4.5F));
		root.addOrReplaceChild("left_front_leg", legMirror, PartPose.offset(3.0F, 18.0F, -4.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Charger state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float gallop = state.phase == ChargingAnimal.CHARGING ? 1.6F : 1.0F;
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		// Walking: legs swing, the head nods with the step.
		rightHindLeg.xRot = Mth.cos(pos * 0.6662F * gallop) * 1.3F * speed;
		leftHindLeg.xRot = Mth.cos(pos * 0.6662F * gallop + Mth.PI) * 1.3F * speed;
		rightFrontLeg.xRot = Mth.cos(pos * 0.6662F * gallop + Mth.PI) * 1.3F * speed;
		leftFrontLeg.xRot = Mth.cos(pos * 0.6662F * gallop) * 1.3F * speed;
		head.xRot += Mth.cos(pos * 1.3324F) * 0.08F * speed;
		// Ears flick now and then; the tail swishes.
		float flick = Mth.sin(age * 0.9F) * Math.max(0.0F, Mth.sin(age * 0.07F) - 0.85F) * 4.0F;
		leftEar.zRot = 0.5F + flick;
		rightEar.zRot = -0.5F - flick * 0.6F;
		tail.zRot = Mth.sin(age * 0.25F) * 0.25F;
		switch (state.phase) {
			case ChargingAnimal.WINDUP -> {
				// Head down, bristles up, one front hoof scrapes the ground.
				head.xRot = 0.55F;
				head.y += 1.0F;
				ridge.y -= 1.0F;
				ridge.xScale = 1.25F;
				rightFrontLeg.xRot = Mth.sin(state.phaseTime * 0.9F) * 0.8F;
				body.xRot = Mth.HALF_PI - 0.08F;
				tail.xRot = -0.3F;
			}
			case ChargingAnimal.CHARGING -> {
				head.xRot = 0.4F;
				head.y += 0.5F;
				ridge.y -= 1.0F;
				ridge.xScale = 1.25F;
				tail.xRot = -0.9F;
				body.xRot = Mth.HALF_PI + Mth.sin(pos * 1.3F) * 0.05F;
			}
			case ChargingAnimal.STUNNED -> {
				head.zRot = Mth.sin(state.phaseTime * 0.45F) * 0.35F;
				head.xRot = 0.2F;
				body.zRot = Mth.sin(state.phaseTime * 0.45F + 0.5F) * 0.06F;
				leftEar.zRot = 1.1F;
				rightEar.zRot = -1.1F;
			}
			default -> {
			}
		}
	}
}
