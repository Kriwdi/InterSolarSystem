package hu.kriwdi.intersolarsystem.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.gear.Gear;

/** The backpack worn in the backpack slot, drawn on the player's back (every player's, as the slot is synced). */
public class BackpackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(ModIds.id("worn_backpack"), "main");
	private static final Identifier TEXTURE = ModIds.id("textures/entity/worn_backpack.png");

	private final Model<Object> model;

	public BackpackLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent,
			net.minecraft.client.model.geom.EntityModelSet models) {
		super(parent);
		this.model = new Model<>(models.bakeLayer(LAYER), RenderTypes::entityCutout) {
		};
	}

	public static void register() {
		ModelLayerRegistry.registerModelLayer(LAYER, BackpackLayer::createLayer);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer<?> avatar) {
				helper.register(new BackpackLayer(avatar, context.getModelSet()));
			}
		});
	}

	/**
	 * A canvas pack: the main bag over the shoulder blades, a flap over its top, a pocket on the back and a bedroll
	 * strapped across the top (texture 64×64).
	 */
	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("bag", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 1.0F, 2.2F, 8, 10, 4),
				PartPose.ZERO);
		root.addOrReplaceChild("flap", CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, 0.0F, 2.2F, 8, 2, 5,
				new CubeDeformation(0.15F)), PartPose.ZERO);
		root.addOrReplaceChild("pocket", CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, 5.5F, 6.2F, 6, 4, 2),
				PartPose.ZERO);
		root.addOrReplaceChild("roll", CubeListBuilder.create().texOffs(24, 8).addBox(-5.0F, -2.0F, 3.0F, 10, 3, 3),
				PartPose.ZERO);
		root.addOrReplaceChild("strap_left", CubeListBuilder.create().texOffs(50, 0).addBox(1.5F, -0.1F, -2.3F, 1, 12, 5,
				new CubeDeformation(0.05F)), PartPose.ZERO);
		root.addOrReplaceChild("strap_right", CubeListBuilder.create().texOffs(50, 0).addBox(-2.5F, -0.1F, -2.3F, 1, 12, 5,
				new CubeDeformation(0.05F)), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot,
			float xRot) {
		if (state.isInvisible || !wearing(state.id)) {
			return;
		}
		poseStack.pushPose();
		getParentModel().body.translateAndRotate(poseStack);
		collector.submitModel(model, (Object) null, poseStack, RenderTypes.entityCutout(TEXTURE), light,
				OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
	}

	private static boolean wearing(int id) {
		var level = Minecraft.getInstance().level;
		if (level == null || !(level.getEntity(id) instanceof Player player)) {
			return false;
		}
		ItemStack worn = player.getAttached(Gear.WORN_BACKPACK);
		return worn != null && worn.is(Gear.BACKPACK);
	}
}
