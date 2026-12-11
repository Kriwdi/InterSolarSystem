package hu.kriwdi.intersolarsystem.client.creature;

import java.util.function.Predicate;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.creature.AcidToad;
import hu.kriwdi.intersolarsystem.creature.AshRam;
import hu.kriwdi.intersolarsystem.creature.ChargingAnimal;
import hu.kriwdi.intersolarsystem.creature.DustMoth;
import hu.kriwdi.intersolarsystem.creature.RotHound;
import hu.kriwdi.intersolarsystem.creature.RustbackBoar;
import hu.kriwdi.intersolarsystem.creature.ScrapCrawler;
import hu.kriwdi.intersolarsystem.creature.SentryDrone;
import hu.kriwdi.intersolarsystem.creature.Survivor;

/** Renderers of the creatures: the model, the texture, a glowing layer where something glows, and baby scaling. */
public final class CreatureRenderers {
	public static final ModelLayerLocation BOAR = layer("rustback_boar");
	public static final ModelLayerLocation RAM = layer("ash_ram");
	public static final ModelLayerLocation TOAD = layer("acid_toad");
	public static final ModelLayerLocation DRONE = layer("sentry_drone");
	public static final ModelLayerLocation SURVIVOR = layer("survivor");
	public static final ModelLayerLocation HOUND = layer("rot_hound");
	public static final ModelLayerLocation CRAWLER = layer("scrap_crawler");
	public static final ModelLayerLocation MOTH = layer("dust_moth");
	public static final ModelLayerLocation VAEL = layer("vael");
	public static final ModelLayerLocation CHOIR = layer("deep_choir");
	public static final ModelLayerLocation BURROWER = layer("burrower");
	public static final ModelLayerLocation EEL = layer("brine_eel");
	public static final ModelLayerLocation GLIDER = layer("cave_glider");
	public static final ModelLayerLocation SKY_WHALE = layer("sky_whale");
	public static final ModelLayerLocation COLOSSUS = layer("sulfur_colossus");
	public static final ModelLayerLocation MEDUSA = layer("ice_medusa");
	public static final ModelLayerLocation TRAP = layer("dune_trap");

	private CreatureRenderers() {
	}

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(ModIds.id(name), "main");
	}

	static Identifier texture(String name) {
		return ModIds.id("textures/entity/" + name + ".png");
	}

	/** Survivor: the vanilla humanoid with a backpack over the coat (the jacket layer of the texture). */
	public static LayerDefinition survivorLayer() {
		MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
		mesh.getRoot().getChild("body").addOrReplaceChild("pack", CubeListBuilder.create().texOffs(16, 32)
				.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(0.3F)), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	/** A Vael: the humanoid with a mantle over the shoulders (the jacket layer of the texture). */
	public static LayerDefinition vaelLayer() {
		MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
		mesh.getRoot().getChild("body").addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(16, 32)
				.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(0.25F)), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static class VaelState extends HumanoidRenderState {
		int role;
	}

	/** The Vael: tall and slender (a fifth taller than a player, narrower), the robe in the role's colour. */
	public static class VaelRenderer
			extends HumanoidMobRenderer<hu.kriwdi.intersolarsystem.creature.Vael, VaelState, HumanoidModel<VaelState>> {
		public VaelRenderer(EntityRendererProvider.Context context) {
			super(context, new HumanoidModel<>(context.bakeLayer(VAEL)), 0.45F);
			addLayer(new GlowLayer<>(this, "vael_glow", s -> true));
		}

		@Override
		public VaelState createRenderState() {
			return new VaelState();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.Vael entity, VaelState state,
				float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.role = entity.role();
		}

		@Override
		protected void scale(VaelState state, PoseStack poseStack) {
			poseStack.scale(0.88F, 1.18F, 0.88F);
		}

		@Override
		public Identifier getTextureLocation(VaelState state) {
			return texture("vael_" + hu.kriwdi.intersolarsystem.creature.Vael.roleName(state.role));
		}
	}

	/** An emissive overlay (eyes, lenses, sensors) drawn only while the predicate holds. */
	static class GlowLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends EyesLayer<S, M> {
		private final RenderType type;
		private final Predicate<S> when;

		GlowLayer(RenderLayerParent<S, M> parent, String texture, Predicate<S> when) {
			super(parent);
			this.type = RenderTypes.eyes(texture(texture));
			this.when = when;
		}

		@Override
		public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot,
				float xRot) {
			if (when.test(state)) {
				super.submit(poseStack, collector, light, state, yRot, xRot);
			}
		}

		@Override
		public RenderType renderType() {
			return type;
		}
	}

	public static class Boar extends MobRenderer<RustbackBoar, CreatureStates.Charger, BoarModel> {
		public Boar(EntityRendererProvider.Context context) {
			super(context, new BoarModel(context.bakeLayer(BOAR)), 0.7F);
		}

		@Override
		public CreatureStates.Charger createRenderState() {
			return new CreatureStates.Charger();
		}

		@Override
		public void extractRenderState(RustbackBoar entity, CreatureStates.Charger state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			fillCharger(entity, state, partialTicks);
		}

		@Override
		protected void scale(CreatureStates.Charger state, PoseStack poseStack) {
			if (state.isBaby) {
				poseStack.scale(0.55F, 0.55F, 0.55F);
			}
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Charger state) {
			return texture("rustback_boar");
		}
	}

	public static class Ram extends MobRenderer<AshRam, CreatureStates.Charger, RamModel> {
		public Ram(EntityRendererProvider.Context context) {
			super(context, new RamModel(context.bakeLayer(RAM)), 0.7F);
		}

		@Override
		public CreatureStates.Charger createRenderState() {
			return new CreatureStates.Charger();
		}

		@Override
		public void extractRenderState(AshRam entity, CreatureStates.Charger state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			fillCharger(entity, state, partialTicks);
			state.sheared = entity.isSheared();
		}

		@Override
		protected void scale(CreatureStates.Charger state, PoseStack poseStack) {
			if (state.isBaby) {
				poseStack.scale(0.55F, 0.55F, 0.55F);
			}
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Charger state) {
			return texture(state.sheared ? "ash_ram_sheared" : "ash_ram");
		}
	}

	static void fillCharger(ChargingAnimal entity, CreatureStates.Charger state, float partialTicks) {
		state.phase = entity.chargePhase();
		state.phaseTime = entity.phaseTicks + partialTicks;
		state.onGround = entity.onGround();
	}

	public static class Toad extends MobRenderer<AcidToad, CreatureStates.Toad, ToadModel> {
		public Toad(EntityRendererProvider.Context context) {
			super(context, new ToadModel(context.bakeLayer(TOAD)), 0.4F);
			addLayer(new GlowLayer<>(this, "acid_toad_glow", s -> true));
		}

		@Override
		public CreatureStates.Toad createRenderState() {
			return new CreatureStates.Toad();
		}

		@Override
		public void extractRenderState(AcidToad entity, CreatureStates.Toad state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			int charge = entity.spitCharge();
			state.inflate = charge > 0 ? 1.0F - Math.max(0.0F, charge - partialTicks) / AcidToad.SPIT_WINDUP : 0.0F;
			state.onGround = entity.onGround();
			state.verticalSpeed = (float) entity.getDeltaMovement().y;
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Toad state) {
			return texture("acid_toad");
		}
	}

	public static class Drone extends MobRenderer<SentryDrone, CreatureStates.Drone, DroneModel> {
		public Drone(EntityRendererProvider.Context context) {
			super(context, new DroneModel(context.bakeLayer(DRONE)), 0.5F);
			// The lens glows; while locking on it blinks fast.
			addLayer(new GlowLayer<>(this, "sentry_drone_glow",
					s -> s.mode != SentryDrone.LOCKING || ((int) (s.ageInTicks / 2.0F)) % 2 == 0));
		}

		@Override
		public CreatureStates.Drone createRenderState() {
			return new CreatureStates.Drone();
		}

		@Override
		public void extractRenderState(SentryDrone entity, CreatureStates.Drone state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.mode = entity.mode();
			state.health = entity.getHealth() / entity.getMaxHealth();
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Drone state) {
			return texture("sentry_drone");
		}
	}

	/** The assistant drone: the sentry's frame, half the size, painted white and blue, with a friendly green lens. */
	public static class Assistant extends MobRenderer<hu.kriwdi.intersolarsystem.creature.AssistantDrone, CreatureStates.Drone,
			DroneModel> {
		public Assistant(EntityRendererProvider.Context context) {
			super(context, new DroneModel(context.bakeLayer(DRONE)), 0.25F);
			addLayer(new GlowLayer<>(this, "assistant_drone_glow", s -> s.health > 0.0F));
		}

		@Override
		public CreatureStates.Drone createRenderState() {
			return new CreatureStates.Drone();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.AssistantDrone entity,
				CreatureStates.Drone state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.mode = SentryDrone.PATROL;
			state.health = entity.battery() > 0 ? 1.0F : 0.0F;
		}

		@Override
		protected void scale(CreatureStates.Drone state, com.mojang.blaze3d.vertex.PoseStack pose) {
			pose.scale(0.55F, 0.55F, 0.55F);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Drone state) {
			return texture("assistant_drone");
		}
	}

	public static class SurvivorRenderer
			extends HumanoidMobRenderer<Survivor, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
		public SurvivorRenderer(EntityRendererProvider.Context context) {
			super(context, new HumanoidModel<>(context.bakeLayer(SURVIVOR)), 0.5F);
		}

		@Override
		public HumanoidRenderState createRenderState() {
			return new HumanoidRenderState();
		}

		@Override
		public Identifier getTextureLocation(HumanoidRenderState state) {
			return texture("survivor");
		}
	}

	public static class Hound extends MobRenderer<RotHound, CreatureStates.Hound, HoundModel> {
		public Hound(EntityRendererProvider.Context context) {
			super(context, new HoundModel(context.bakeLayer(HOUND)), 0.5F);
			addLayer(new GlowLayer<>(this, "rot_hound_glow", s -> true));
		}

		@Override
		public CreatureStates.Hound createRenderState() {
			return new CreatureStates.Hound();
		}

		@Override
		public void extractRenderState(RotHound entity, CreatureStates.Hound state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			int howl = entity.howlTicks();
			state.howl = howl > 0 ? 1.0F - (howl - partialTicks) / RotHound.HOWL_TICKS : 0.0F;
			state.attackAnim = entity.getSwingAnimation(partialTicks);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Hound state) {
			return texture("rot_hound");
		}
	}

	public static class Crawler extends MobRenderer<ScrapCrawler, CreatureStates.Crawler, CrawlerModel> {
		public Crawler(EntityRendererProvider.Context context) {
			super(context, new CrawlerModel(context.bakeLayer(CRAWLER)), 0.8F);
			addLayer(new GlowLayer<>(this, "scrap_crawler_glow", s -> true));
		}

		@Override
		public CreatureStates.Crawler createRenderState() {
			return new CreatureStates.Crawler();
		}

		@Override
		public void extractRenderState(ScrapCrawler entity, CreatureStates.Crawler state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.drilling = entity.isDrilling();
			state.attackAnim = entity.getSwingAnimation(partialTicks);
		}

		@Override
		protected float getFlipDegrees() {
			return 180.0F;
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Crawler state) {
			return texture("scrap_crawler");
		}
	}

	public static class Moth extends MobRenderer<DustMoth, CreatureStates.Moth, MothModel> {
		public Moth(EntityRendererProvider.Context context) {
			super(context, new MothModel(context.bakeLayer(MOTH)), 0.2F);
			addLayer(new GlowLayer<>(this, "dust_moth_glow", s -> !s.resting));
		}

		@Override
		public CreatureStates.Moth createRenderState() {
			return new CreatureStates.Moth();
		}

		@Override
		public void extractRenderState(DustMoth entity, CreatureStates.Moth state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.resting = entity.isResting();
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Moth state) {
			return texture("dust_moth");
		}
	}

	/** The Deep Choir, two and a half times its model; the flank lights pulse while it sings, eyes burn red as it hunts. */
	public static class Choir extends MobRenderer<hu.kriwdi.intersolarsystem.creature.DeepChoir, CreatureStates.Choir,
			ChoirModel> {
		public Choir(EntityRendererProvider.Context context) {
			super(context, new ChoirModel(context.bakeLayer(CHOIR)), 3.0F);
			addLayer(new GlowLayer<>(this, "deep_choir_glow", s -> true));
			addLayer(new GlowLayer<>(this, "deep_choir_song", s -> s.singing && (s.ageInTicks % 20) < 12));
			// Stalking, its eyes and throat flicker red; charging, they burn steady.
			addLayer(new GlowLayer<>(this, "deep_choir_hunt", s -> s.mode == hu.kriwdi.intersolarsystem.creature.DeepChoir.CHARGE
					|| s.mode == hu.kriwdi.intersolarsystem.creature.DeepChoir.STALK && (s.ageInTicks % 16) < 10));
		}

		@Override
		public CreatureStates.Choir createRenderState() {
			return new CreatureStates.Choir();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.DeepChoir entity, CreatureStates.Choir state,
				float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.singing = entity.isSinging();
			state.mode = entity.mode();
		}

		@Override
		protected void scale(CreatureStates.Choir state, PoseStack poseStack) {
			poseStack.scale(2.5F, 2.5F, 2.5F);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Choir state) {
			return texture("deep_choir");
		}
	}

	/** The Burrower: drawn at 2.5 times, its throat glowing. */
	public static class BurrowerRenderer extends MobRenderer<hu.kriwdi.intersolarsystem.creature.Burrower,
			CreatureStates.Burrower, BurrowerModel> {
		public BurrowerRenderer(EntityRendererProvider.Context context) {
			super(context, new BurrowerModel(context.bakeLayer(BURROWER)), 0.0F);
			addLayer(new GlowLayer<>(this, "burrower_glow", s -> true));
		}

		@Override
		public CreatureStates.Burrower createRenderState() {
			return new CreatureStates.Burrower();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.Burrower entity,
				CreatureStates.Burrower state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.phase = entity.phase();
			state.phaseTime = entity.phaseTicks() + partialTicks;
		}

		@Override
		protected void scale(CreatureStates.Burrower state, PoseStack poseStack) {
			poseStack.scale(2.5F, 2.5F, 2.5F);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Burrower state) {
			return texture("burrower");
		}
	}

	public static class Eel extends MobRenderer<hu.kriwdi.intersolarsystem.creature.BrineEel, CreatureStates.Small,
			EelModel> {
		public Eel(EntityRendererProvider.Context context) {
			super(context, new EelModel(context.bakeLayer(EEL)), 0.2F);
			addLayer(new GlowLayer<>(this, "brine_eel_glow", s -> true));
		}

		@Override
		public CreatureStates.Small createRenderState() {
			return new CreatureStates.Small();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.BrineEel entity, CreatureStates.Small state,
				float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.inWater = entity.isInWater();
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Small state) {
			return texture("brine_eel");
		}
	}

	public static class Glider extends MobRenderer<hu.kriwdi.intersolarsystem.creature.CaveGlider, CreatureStates.Small,
			GliderModel> {
		public Glider(EntityRendererProvider.Context context) {
			super(context, new GliderModel(context.bakeLayer(GLIDER)), 0.4F);
			addLayer(new GlowLayer<>(this, "cave_glider_glow", s -> true));
		}

		@Override
		public CreatureStates.Small createRenderState() {
			return new CreatureStates.Small();
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Small state) {
			return texture("cave_glider");
		}
	}

	/** The sky whale at twice its model; its sacs glow, brighter (and flickering) as they fill. */
	public static class Whale extends MobRenderer<hu.kriwdi.intersolarsystem.creature.SkyWhale, CreatureStates.SkyWhale,
			SkyWhaleModel> {
		public Whale(EntityRendererProvider.Context context) {
			super(context, new SkyWhaleModel(context.bakeLayer(SKY_WHALE)), 4.0F);
			addLayer(new GlowLayer<>(this, "sky_whale_glow", s -> true));
			addLayer(new GlowLayer<>(this, "sky_whale_charge", s -> s.charge > 40
					&& (s.charge > 85 ? (s.ageInTicks % 6) < 4 : (s.ageInTicks % 40) < s.charge / 3)));
		}

		@Override
		public CreatureStates.SkyWhale createRenderState() {
			return new CreatureStates.SkyWhale();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.SkyWhale entity,
				CreatureStates.SkyWhale state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.charge = entity.charge();
		}

		@Override
		protected void scale(CreatureStates.SkyWhale state, PoseStack poseStack) {
			poseStack.scale(2.0F, 2.0F, 2.0F);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.SkyWhale state) {
			return texture("sky_whale");
		}
	}

	/** The sulphur colossus at one and a half times; its slits and vent glow, the vent more as it heats. */
	public static class Colossus extends MobRenderer<hu.kriwdi.intersolarsystem.creature.SulfurColossus,
			CreatureStates.Colossus, ColossusModel> {
		public Colossus(EntityRendererProvider.Context context) {
			super(context, new ColossusModel(context.bakeLayer(COLOSSUS)), 2.4F);
			addLayer(new GlowLayer<>(this, "sulfur_colossus_glow", s -> true));
			addLayer(new GlowLayer<>(this, "sulfur_colossus_hot", s -> s.heat > 40));
		}

		@Override
		public CreatureStates.Colossus createRenderState() {
			return new CreatureStates.Colossus();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.SulfurColossus entity,
				CreatureStates.Colossus state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.heat = entity.heat();
		}

		@Override
		protected void scale(CreatureStates.Colossus state, PoseStack poseStack) {
			poseStack.scale(1.5F, 1.5F, 1.5F);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Colossus state) {
			return texture("sulfur_colossus");
		}
	}

	/** An ice medusa, translucent, its light pulsing with its beat. */
	public static class Medusa extends MobRenderer<hu.kriwdi.intersolarsystem.creature.IceMedusa, CreatureStates.Medusa,
			MedusaModel> {
		public Medusa(EntityRendererProvider.Context context) {
			super(context, new MedusaModel(context.bakeLayer(MEDUSA)), 0.0F);
			addLayer(new GlowLayer<>(this, "ice_medusa_glow", s -> ((s.ageInTicks + s.phase) % 40.0F) < 16.0F));
		}

		@Override
		public CreatureStates.Medusa createRenderState() {
			return new CreatureStates.Medusa();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.IceMedusa entity, CreatureStates.Medusa state,
				float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.phase = entity.phase();
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Medusa state) {
			return texture("ice_medusa");
		}
	}

	/** The dune trap at one and a half times: sunk in the sand while hidden, reared up when the pit is open. */
	public static class Trap extends MobRenderer<hu.kriwdi.intersolarsystem.creature.DuneTrap, CreatureStates.Trap,
			DuneTrapModel> {
		public Trap(EntityRendererProvider.Context context) {
			super(context, new DuneTrapModel(context.bakeLayer(TRAP)), 0.0F);
			addLayer(new GlowLayer<>(this, "dune_trap_glow", s -> s.open));
		}

		@Override
		public CreatureStates.Trap createRenderState() {
			return new CreatureStates.Trap();
		}

		@Override
		public void extractRenderState(hu.kriwdi.intersolarsystem.creature.DuneTrap entity, CreatureStates.Trap state,
				float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.open = entity.isOpen();
		}

		@Override
		protected void scale(CreatureStates.Trap state, PoseStack poseStack) {
			// Hidden, it lies with its back a hand under the sand and only the mandible tips out.
			poseStack.translate(0.0F, state.open ? 0.35F : -0.15F, 0.0F);
			poseStack.scale(1.5F, 1.5F, 1.5F);
		}

		@Override
		public Identifier getTextureLocation(CreatureStates.Trap state) {
			return texture("dune_trap");
		}
	}
}
