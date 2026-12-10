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
 * The Deep Choir: a blunt armoured head with a hanging jaw, four body segments narrowing to a broad tail fluke, a ridge
 * of plates along the back and two long pectoral fins. Each segment hangs from the one before it, so the slow
 * up-and-down beat of a whale runs down the body. Drawn at 2.5 times (see the renderer). Texture: 128 x 128,
 * tools/art/make_alien_creatures.py, choir().
 */
public class ChoirModel extends EntityModel<CreatureStates.Choir> {
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart[] segments = new ModelPart[4];
	private final ModelPart tail;
	private final ModelPart leftFin;
	private final ModelPart rightFin;

	public ChoirModel(ModelPart root) {
		super(root);
		ModelPart body = root.getChild("body");
		this.head = body.getChild("head");
		this.jaw = head.getChild("jaw");
		ModelPart s = body;
		for (int i = 0; i < 4; i++) {
			s = s.getChild("seg" + i);
			segments[i] = s;
		}
		this.tail = segments[3].getChild("tail");
		this.leftFin = segments[0].getChild("left_fin");
		this.rightFin = segments[0].getChild("right_fin");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
				PartPose.offset(0.0F, 13.0F, -14.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -5.0F, -16.0F, 14, 10, 16),
				PartPose.ZERO);
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(42, 56).addBox(-6.0F, 0.0F, -12.0F, 12, 3, 12),
				PartPose.offset(0.0F, 4.0F, -2.0F));
		int[][] seg = {{16, 12, 16, 60, 0}, {14, 11, 16, 0, 28}, {12, 9, 14, 60, 28}, {9, 7, 12, 0, 56}};
		PartDefinition parent = body;
		float z = 0.0F;
		for (int i = 0; i < 4; i++) {
			int w = seg[i][0];
			int h = seg[i][1];
			int d = seg[i][2];
			PartDefinition part = parent.addOrReplaceChild("seg" + i, CubeListBuilder.create()
					.texOffs(seg[i][3], seg[i][4]).addBox(-w / 2.0F, -h / 2.0F, 0.0F, w, h, d)
					.texOffs(90, 56).addBox(-1.0F, -h / 2.0F - 4.0F, 2.0F, 2, 4, 10),
					PartPose.offset(0.0F, i == 0 ? 0.0F : 0.5F, z));
			z = d - 1.0F;
			parent = part;
			if (i == 0) {
				part.addOrReplaceChild("left_fin",
						CubeListBuilder.create().texOffs(60, 76).addBox(0.0F, 0.0F, -2.0F, 14, 1, 8),
						PartPose.offsetAndRotation(7.5F, 3.0F, 3.0F, 0.0F, -0.35F, 0.35F));
				part.addOrReplaceChild("right_fin",
						CubeListBuilder.create().texOffs(60, 76).mirror().addBox(-14.0F, 0.0F, -2.0F, 14, 1, 8),
						PartPose.offsetAndRotation(-7.5F, 3.0F, 3.0F, 0.0F, 0.35F, -0.35F));
			}
		}
		parent.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 76).addBox(-10.0F, -0.5F, 0.0F, 20, 1, 10),
				PartPose.offset(0.0F, 0.0F, z));
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CreatureStates.Choir state) {
		super.setupAnim(state);
		float t = state.ageInTicks * 0.12F;
		float speed = Math.min(1.0F, state.walkAnimationSpeed * 2.0F + 0.3F);
		root().getChild("body").xRot = state.xRot * Mth.DEG_TO_RAD;
		for (int i = 0; i < 4; i++) {
			segments[i].xRot = Mth.sin(t - i * 0.9F) * 0.10F * speed;
			segments[i].yRot = Mth.sin(t * 0.5F - i * 0.7F) * 0.05F;
		}
		tail.xRot = Mth.sin(t - 4 * 0.9F) * 0.35F * speed;
		head.xRot = Mth.sin(t + 0.9F) * 0.04F;
		leftFin.zRot = 0.35F + Mth.sin(t * 0.8F) * 0.25F;
		rightFin.zRot = -0.35F - Mth.sin(t * 0.8F) * 0.25F;
		jaw.xRot = state.singing ? 0.35F + Mth.sin(state.ageInTicks * 0.3F) * 0.1F : 0.05F;
	}
}
