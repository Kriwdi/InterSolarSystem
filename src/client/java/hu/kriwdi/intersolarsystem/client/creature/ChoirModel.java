package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import hu.kriwdi.intersolarsystem.creature.DeepChoir;

/**
 * The Deep Choir: a long armoured skull with a heavy brow and a hanging jaw full of needle teeth, a lure of living
 * light on a jointed stalk dangling before it, four barbels trailing from the chin; six body segments narrowing to a
 * crescent fluke, a row of dorsal spines, long pectoral and small ventral fins. Each segment hangs from the one before,
 * so the slow beat of a whale runs down the body; charging, it straightens and gapes; turning, it bends like a bow.
 * Drawn at 2.5 times (see the renderer). Texture: 256 x 128, tools/art/make_giants.py, choir().
 */
public class ChoirModel extends EntityModel<CreatureStates.Choir> {
	static final int[][] SEG = {{15, 12, 14, 0, 30}, {15, 12, 14, 60, 30}, {14, 11, 14, 120, 30},
			{12, 10, 13, 180, 30}, {10, 8, 12, 0, 60}, {7, 6, 10, 48, 60}};
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart lure;
	private final ModelPart lureTip;
	private final ModelPart[] barbels = new ModelPart[4];
	private final ModelPart[] segments = new ModelPart[SEG.length];
	private final ModelPart tail;
	private final ModelPart leftFin;
	private final ModelPart rightFin;
	private final ModelPart leftVent;
	private final ModelPart rightVent;

	public ChoirModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.jaw = head.getChild("jaw");
		this.lure = head.getChild("lure");
		this.lureTip = lure.getChild("tip");
		for (int i = 0; i < 4; i++) {
			barbels[i] = jaw.getChild("barbel" + i);
		}
		ModelPart s = body;
		for (int i = 0; i < SEG.length; i++) {
			s = s.getChild("seg" + i);
			segments[i] = s;
		}
		this.tail = segments[SEG.length - 1].getChild("tail");
		this.leftFin = segments[0].getChild("left_fin");
		this.rightFin = segments[0].getChild("right_fin");
		this.leftVent = segments[3].getChild("left_vent");
		this.rightVent = segments[3].getChild("right_vent");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
				PartPose.offset(0.0F, 12.0F, -30.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -5.0F, -18.0F, 12, 9, 18)
				.texOffs(64, 0).addBox(-4.0F, -7.5F, -15.0F, 8, 3, 12)
				.texOffs(108, 0).addBox(-5.0F, 4.0F, -17.5F, 10, 2, 14), PartPose.ZERO);
		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(160, 0).addBox(-5.5F, 0.0F, -15.0F, 11, 3, 16),
				PartPose.offset(0.0F, 4.0F, -1.0F));
		float[][] barbel = {{4.5F, -13.0F}, {-4.5F, -13.0F}, {5.0F, -7.0F}, {-5.0F, -7.0F}};
		for (int i = 0; i < 4; i++) {
			jaw.addOrReplaceChild("barbel" + i,
					CubeListBuilder.create().texOffs(24, 84).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 10),
					PartPose.offsetAndRotation(barbel[i][0], 2.5F, barbel[i][1], -0.7F, barbel[i][0] > 0 ? 0.3F : -0.3F,
							0.0F));
		}
		PartDefinition lure = head.addOrReplaceChild("lure",
				CubeListBuilder.create().texOffs(0, 84).addBox(-0.5F, -10.0F, -0.5F, 1, 10, 1),
				PartPose.offsetAndRotation(0.0F, -7.0F, -13.0F, 0.5F, 0.0F, 0.0F));
		lure.addOrReplaceChild("tip", CubeListBuilder.create()
				.texOffs(0, 84).addBox(-0.5F, -6.0F, -0.5F, 1, 6, 1)
				.texOffs(8, 84).addBox(-1.5F, -9.0F, -1.5F, 3, 3, 3),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 2.1F, 0.0F, 0.0F));
		PartDefinition parent = body;
		float z = 0.0F;
		for (int i = 0; i < SEG.length; i++) {
			int w = SEG[i][0];
			int h = SEG[i][1];
			int d = SEG[i][2];
			CubeListBuilder cubes = CubeListBuilder.create().texOffs(SEG[i][3], SEG[i][4])
					.addBox(-w / 2.0F, -h / 2.0F, 0.0F, w, h, d);
			if (i < SEG.length - 1) {
				cubes.texOffs(84, 60).addBox(-1.0F, -h / 2.0F - 5.0F + i * 0.6F, 3.0F, 2, 5, 6);
			}
			PartDefinition part = parent.addOrReplaceChild("seg" + i, cubes,
					PartPose.offset(0.0F, i == 0 ? 0.0F : 0.5F, z));
			z = d - 1.0F;
			parent = part;
			if (i == 0) {
				part.addOrReplaceChild("left_fin",
						CubeListBuilder.create().texOffs(104, 60).addBox(0.0F, 0.0F, -2.0F, 16, 1, 9),
						PartPose.offsetAndRotation(7.0F, 3.0F, 3.0F, 0.0F, -0.35F, 0.35F));
				part.addOrReplaceChild("right_fin",
						CubeListBuilder.create().texOffs(104, 60).mirror().addBox(-16.0F, 0.0F, -2.0F, 16, 1, 9),
						PartPose.offsetAndRotation(-7.0F, 3.0F, 3.0F, 0.0F, 0.35F, -0.35F));
			} else if (i == 3) {
				part.addOrReplaceChild("left_vent",
						CubeListBuilder.create().texOffs(156, 60).addBox(0.0F, 0.0F, -1.0F, 9, 1, 6),
						PartPose.offsetAndRotation(5.5F, 3.5F, 4.0F, 0.0F, -0.6F, 0.6F));
				part.addOrReplaceChild("right_vent",
						CubeListBuilder.create().texOffs(156, 60).mirror().addBox(-9.0F, 0.0F, -1.0F, 9, 1, 6),
						PartPose.offsetAndRotation(-5.5F, 3.5F, 4.0F, 0.0F, 0.6F, -0.6F));
			}
		}
		PartDefinition tail = parent.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(50, 84).addBox(-2.0F, -1.0F, 0.0F, 4, 2, 6),
				PartPose.offset(0.0F, 0.0F, z));
		tail.addOrReplaceChild("left_fluke",
				CubeListBuilder.create().texOffs(190, 60).addBox(0.0F, -0.5F, -3.0F, 14, 1, 9),
				PartPose.offsetAndRotation(1.5F, 0.0F, 3.0F, 0.0F, -0.55F, 0.0F));
		tail.addOrReplaceChild("right_fluke",
				CubeListBuilder.create().texOffs(190, 60).mirror().addBox(-14.0F, -0.5F, -3.0F, 14, 1, 9),
				PartPose.offsetAndRotation(-1.5F, 0.0F, 3.0F, 0.0F, 0.55F, 0.0F));
		return LayerDefinition.create(mesh, 256, 128);
	}

	@Override
	public void setupAnim(CreatureStates.Choir state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		boolean charging = state.mode == DeepChoir.CHARGE;
		boolean turning = state.mode == DeepChoir.TURN;
		float t = age * (charging ? 0.3F : 0.12F);
		float speed = Math.min(1.0F, state.walkAnimationSpeed * 2.0F + 0.3F);
		float wave = charging ? 0.04F : 0.10F;
		body.xRot = state.xRot * Mth.DEG_TO_RAD;
		for (int i = 0; i < SEG.length; i++) {
			segments[i].xRot = Mth.sin(t - i * 0.9F) * wave * speed;
			// Turning, every segment bends the same way and the animal curls like a drawn bow.
			segments[i].yRot = turning ? 0.12F : Mth.sin(t * 0.5F - i * 0.7F) * 0.05F;
		}
		tail.xRot = Mth.sin(t - SEG.length * 0.9F) * (charging ? 0.5F : 0.35F) * speed;
		head.xRot = Mth.sin(t + 0.9F) * 0.04F;
		head.yRot = turning ? -0.15F : 0.0F;
		float fin = charging ? 0.05F : 0.35F + Mth.sin(t * 0.8F) * 0.25F;
		leftFin.zRot = fin;
		rightFin.zRot = -fin;
		leftFin.yRot = charging ? -0.9F : -0.35F;
		rightFin.yRot = charging ? 0.9F : 0.35F;
		leftVent.zRot = 0.6F + Mth.sin(t * 0.8F + 1.0F) * 0.15F;
		rightVent.zRot = -leftVent.zRot;
		if (charging) {
			jaw.xRot = 0.7F;
		} else if (state.singing) {
			jaw.xRot = 0.35F + Mth.sin(age * 0.3F) * 0.1F;
		} else {
			jaw.xRot = state.mode == DeepChoir.STALK ? 0.15F : 0.05F;
		}
		lure.xRot = 0.5F + Mth.sin(age * 0.07F) * 0.08F;
		lureTip.xRot = 2.1F + Mth.sin(age * 0.11F + 0.6F) * 0.15F;
		lureTip.zRot = Mth.sin(age * 0.05F) * 0.12F;
		for (int i = 0; i < 4; i++) {
			barbels[i].xRot = -0.7F + (charging ? -0.5F : 0.0F) + Mth.sin(age * 0.09F + i) * 0.12F;
			barbels[i].yRot = (i % 2 == 0 ? 0.3F : -0.3F) + Mth.sin(age * 0.06F + i * 1.7F) * 0.1F;
		}
	}
}
