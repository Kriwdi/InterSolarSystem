package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.creature.Burrower;

/**
 * The Burrower: a blunt armoured head ringed by four hooked mandibles that splay open as it strikes, then five ringed
 * segments and a tapering tail, each hung from the one before so a ripple runs down the body. The whole worm pitches
 * with its heading (straight up as it erupts). Drawn at 2.5 times. Texture: 128 x 128, make_alien_creatures.py,
 * burrower().
 */
public class BurrowerModel extends EntityModel<CreatureStates.Burrower> {
	private final ModelPart body;
	private final ModelPart[] mandibles = new ModelPart[4];
	private final ModelPart[] segments = new ModelPart[6];

	public BurrowerModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		ModelPart head = body.getChild("head");
		for (int i = 0; i < 4; i++) {
			mandibles[i] = head.getChild("mandible" + i);
		}
		ModelPart s = body;
		for (int i = 0; i < 6; i++) {
			s = s.getChild("seg" + i);
			segments[i] = s;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
				PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -10.0F, 16, 16, 10), PartPose.ZERO);
		float[][] corners = {{-5, -5}, {5, -5}, {-5, 5}, {5, 5}};
		for (int i = 0; i < 4; i++) {
			head.addOrReplaceChild("mandible" + i,
					CubeListBuilder.create().texOffs(0, 80).addBox(-2.0F, -2.0F, -10.0F, 4, 4, 10),
					PartPose.offset(corners[i][0], corners[i][1], -9.0F));
		}
		int[][] seg = {{15, 52, 0}, {14, 0, 27}, {13, 52, 27}, {12, 0, 54}, {11, 48, 54}};
		PartDefinition parent = body;
		float z = 0.0F;
		for (int i = 0; i < 5; i++) {
			int w = seg[i][0];
			parent = parent.addOrReplaceChild("seg" + i, CubeListBuilder.create().texOffs(seg[i][1], seg[i][2])
					.addBox(-w / 2.0F, -w / 2.0F, 0.0F, w, w, 12), PartPose.offset(0.0F, 0.0F, z));
			z = 11.0F;
		}
		parent.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(28, 80).addBox(-4.0F, -4.0F, 0.0F, 8, 8, 10),
				PartPose.offset(0.0F, 0.0F, z));
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CreatureStates.Burrower state) {
		super.setupAnim(state);
		float t = state.ageInTicks * 0.25F;
		body.xRot = state.xRot * Mth.DEG_TO_RAD;
		for (int i = 0; i < 6; i++) {
			segments[i].yRot = Mth.sin(t - i * 0.8F) * 0.12F;
			segments[i].xRot = Mth.cos(t * 0.7F - i * 0.8F) * 0.06F;
		}
		// Mandibles: closed in the rock, flung open as it breaks out, snapping shut at the top.
		float open;
		if (state.phase == Burrower.ERUPT) {
			float f = state.phaseTime / Burrower.ERUPT_TICKS;
			open = f < 0.6F ? 0.9F : 0.9F - (f - 0.6F) * 2.0F;
		} else {
			open = 0.12F + Mth.sin(state.ageInTicks * 0.15F) * 0.06F;
		}
		float[][] sign = {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
		for (int i = 0; i < 4; i++) {
			mandibles[i].yRot = -sign[i][0] * open;
			mandibles[i].xRot = sign[i][1] * open;
		}
	}
}
