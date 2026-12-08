package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.creature.SentryDrone;

/**
 * Sentry drone: an armoured hull with four arms, a spinning rotor at the end of each, a whip antenna and a turret with
 * a red lens hanging underneath. Texture layout: tools/art/make_creature_textures.py, drone().
 */
public class DroneModel extends EntityModel<CreatureStates.Drone> {
	private final ModelPart hull;
	private final ModelPart turret;
	private final ModelPart antenna;
	private final ModelPart[] rotors = new ModelPart[4];

	public DroneModel(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.turret = hull.getChild("turret");
		this.antenna = hull.getChild("antenna");
		for (int i = 0; i < 4; i++) {
			rotors[i] = hull.getChild("arm" + i).getChild("rotor");
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition hull = root.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.0F, -5.0F, 10, 6, 10)
						.texOffs(0, 16).addBox(-4.0F, 3.0F, -4.0F, 8, 1, 8),
				PartPose.offset(0.0F, 16.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(32, 16).addBox(-3.0F, 0.0F, -2.5F, 6, 4, 5),
				PartPose.offset(0.0F, 4.0F, -0.5F));
		turret.addOrReplaceChild("lens", CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, 1.0F, -3.5F, 3, 2, 1),
				PartPose.ZERO);
		hull.addOrReplaceChild("antenna", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1),
				PartPose.offset(3.0F, -3.0F, 3.0F));
		for (int i = 0; i < 4; i++) {
			PartDefinition arm = hull.addOrReplaceChild("arm" + i,
					CubeListBuilder.create().texOffs(0, 26).addBox(0.0F, -1.0F, -1.0F, 12, 2, 2),
					PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, Mth.PI / 4 + i * Mth.HALF_PI, 0.0F));
			arm.addOrReplaceChild("rotor", CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.0F, -4.0F, 8, 0, 8)
					.texOffs(32, 26).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2), PartPose.offset(11.0F, -1.5F, 0.0F));
		}
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Drone state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		// Hovering: a slow bob and sway, tipped forward in flight.
		hull.y += Mth.sin(age * 0.12F) * 0.8F;
		hull.zRot = Mth.sin(age * 0.07F) * 0.05F;
		hull.xRot = Math.min(0.35F, state.walkAnimationSpeed * 0.5F);
		float spin = age * (state.health < 0.25F ? 1.1F : 2.3F);
		for (int i = 0; i < 4; i++) {
			rotors[i].yRot = spin * (i % 2 == 0 ? 1 : -1);
		}
		antenna.xRot = Mth.sin(age * 0.3F) * 0.08F - hull.xRot * 0.5F;
		if (state.mode == SentryDrone.PATROL) {
			// The turret sweeps from side to side.
			turret.yRot = Mth.sin(age * 0.045F) * 1.1F;
			turret.xRot = 0.15F;
		} else {
			turret.yRot = state.yRot * Mth.DEG_TO_RAD;
			turret.xRot = state.xRot * Mth.DEG_TO_RAD;
			if (state.mode == SentryDrone.FIRING) {
				// Recoil.
				turret.z += Math.max(0.0F, Mth.sin(age * 1.6F)) * 0.6F;
			}
		}
	}
}
