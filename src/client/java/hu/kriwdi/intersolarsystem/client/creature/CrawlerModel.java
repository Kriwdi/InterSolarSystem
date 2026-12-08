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
 * Scrap crawler: a low chassis with a loose top plate, six two-jointed legs, a drill on a mount at the front, an
 * orange sensor and a trailing power cable. Walks with a tripod gait (three legs move while three hold). Texture
 * layout: tools/art/make_creature_textures.py, crawler().
 */
public class CrawlerModel extends EntityModel<CreatureStates.Crawler> {
	private static final float[] LEG_Z = { -4.5F, 0.0F, 4.5F };
	private final ModelPart chassis;
	private final ModelPart drill;
	private final ModelPart cable;
	private final ModelPart[] legs = new ModelPart[6];
	private final ModelPart[] shins = new ModelPart[6];

	public CrawlerModel(ModelPart root) {
		super(root);
		this.chassis = root.getChild("chassis");
		this.drill = chassis.getChild("drill");
		this.cable = chassis.getChild("cable");
		for (int i = 0; i < 6; i++) {
			legs[i] = root.getChild("leg" + i);
			shins[i] = legs[i].getChild("shin");
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition chassis = root.addOrReplaceChild("chassis",
				CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -2.0F, -7.0F, 12, 4, 14)
						.texOffs(0, 18).addBox(-5.0F, -4.0F, -6.0F, 10, 2, 10)
						.texOffs(40, 18).addBox(-3.0F, -2.5F, -10.0F, 6, 4, 3)
						.texOffs(52, 0).addBox(-1.0F, -4.5F, -9.5F, 2, 2, 1)
						.texOffs(0, 30).addBox(-1.0F, -5.0F, 0.5F, 6, 1, 5),
				PartPose.offset(0.0F, 16.0F, 0.0F));
		PartDefinition drill = chassis.addOrReplaceChild("drill",
				CubeListBuilder.create().texOffs(40, 26).addBox(-1.5F, -1.5F, -6.0F, 3, 3, 6)
						.texOffs(52, 4).addBox(-0.5F, -0.5F, -9.0F, 1, 1, 3),
				PartPose.offset(0.0F, -0.5F, -10.0F));
		chassis.addOrReplaceChild("cable", CubeListBuilder.create().texOffs(24, 36).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 8),
				PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.5F, 0.0F, 0.0F));
		for (int i = 0; i < 6; i++) {
			boolean left = i < 3;
			float z = LEG_Z[i % 3];
			PartDefinition leg = root.addOrReplaceChild("leg" + i,
					left ? CubeListBuilder.create().texOffs(0, 36).addBox(0.0F, -1.0F, -1.0F, 10, 2, 2)
							: CubeListBuilder.create().texOffs(0, 36).mirror().addBox(-10.0F, -1.0F, -1.0F, 10, 2, 2),
					PartPose.offsetAndRotation(left ? 5.5F : -5.5F, 16.0F, z, 0.0F, 0.0F, left ? -0.35F : 0.35F));
			leg.addOrReplaceChild("shin",
					CubeListBuilder.create().texOffs(0, 40).addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2),
					PartPose.offsetAndRotation(left ? 9.5F : -9.5F, 0.0F, 0.0F, 0.0F, 0.0F, left ? 0.15F : -0.15F));
		}
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CreatureStates.Crawler state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos * 0.9F;
		float speed = Math.min(1.0F, state.walkAnimationSpeed * 1.4F);
		float age = state.ageInTicks;
		chassis.yRot = state.yRot * Mth.DEG_TO_RAD * 0.15F;
		// Tripod gait: legs 0, 4, 2 move together, then 3, 1, 5.
		for (int i = 0; i < 6; i++) {
			boolean left = i < 3;
			int row = i % 3;
			boolean groupA = (row + (left ? 0 : 1)) % 2 == 0;
			float phase = pos + (groupA ? 0.0F : Mth.PI);
			float swing = Mth.cos(phase) * 0.45F * speed;
			float lift = Math.max(0.0F, Mth.sin(phase)) * 0.45F * speed;
			legs[i].yRot = left ? swing : -swing;
			legs[i].zRot = (left ? -0.35F : 0.35F) + (left ? -lift : lift);
			// Idle: the legs twitch now and then.
			legs[i].zRot += Mth.sin(age * 0.6F + i * 1.7F) * 0.03F * (1.0F - speed);
		}
		chassis.y += Mth.sin(pos * 2.0F) * 0.4F * speed;
		float spin = state.drilling ? age * 1.4F : age * 0.15F;
		drill.zRot = spin;
		drill.xRot = state.drilling ? Mth.sin(age * 0.8F) * 0.08F : 0.0F;
		drill.z -= Mth.sin(state.attackAnim * Mth.PI) * 2.5F;
		cable.yRot = Mth.sin(age * 0.1F) * 0.2F;
		cable.xRot = 0.5F + Mth.sin(age * 0.13F) * 0.08F;
	}
}
