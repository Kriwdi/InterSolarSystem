package hu.kriwdi.intersolarsystem.client.creature;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import hu.kriwdi.intersolarsystem.creature.Creatures;

/** Registers the creatures' model layers and renderers. */
public final class CreatureClient {
	private CreatureClient() {
	}

	public static void register() {
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.BOAR, BoarModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.RAM, RamModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.TOAD, ToadModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.DRONE, DroneModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.SURVIVOR, CreatureRenderers::survivorLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.HOUND, HoundModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.CRAWLER, CrawlerModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.MOTH, MothModel::createBodyLayer);
		EntityRendererRegistry.register(Creatures.RUSTBACK_BOAR, CreatureRenderers.Boar::new);
		EntityRendererRegistry.register(Creatures.ASH_RAM, CreatureRenderers.Ram::new);
		EntityRendererRegistry.register(Creatures.ACID_TOAD, CreatureRenderers.Toad::new);
		EntityRendererRegistry.register(Creatures.SENTRY_DRONE, CreatureRenderers.Drone::new);
		EntityRendererRegistry.register(Creatures.ASSISTANT_DRONE, CreatureRenderers.Assistant::new);
		EntityRendererRegistry.register(Creatures.SURVIVOR, CreatureRenderers.SurvivorRenderer::new);
		EntityRendererRegistry.register(Creatures.ROT_HOUND, CreatureRenderers.Hound::new);
		EntityRendererRegistry.register(Creatures.SCRAP_CRAWLER, CreatureRenderers.Crawler::new);
		EntityRendererRegistry.register(Creatures.DUST_MOTH, CreatureRenderers.Moth::new);
		EntityRendererRegistry.register(Creatures.ACID_GLOB, ThrownItemRenderer::new);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.VAEL, CreatureRenderers::vaelLayer);
		EntityRendererRegistry.register(Creatures.VAEL, CreatureRenderers.VaelRenderer::new);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.CHOIR, ChoirModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.BURROWER, BurrowerModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.EEL, EelModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.GLIDER, GliderModel::createBodyLayer);
		EntityRendererRegistry.register(Creatures.DEEP_CHOIR, CreatureRenderers.Choir::new);
		EntityRendererRegistry.register(Creatures.BURROWER, CreatureRenderers.BurrowerRenderer::new);
		EntityRendererRegistry.register(Creatures.BRINE_EEL, CreatureRenderers.Eel::new);
		EntityRendererRegistry.register(Creatures.CAVE_GLIDER, CreatureRenderers.Glider::new);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.SKY_WHALE, SkyWhaleModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.COLOSSUS, ColossusModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.MEDUSA, MedusaModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CreatureRenderers.TRAP, DuneTrapModel::createBodyLayer);
		EntityRendererRegistry.register(Creatures.SKY_WHALE, CreatureRenderers.Whale::new);
		EntityRendererRegistry.register(Creatures.SULFUR_COLOSSUS, CreatureRenderers.Colossus::new);
		EntityRendererRegistry.register(Creatures.ICE_MEDUSA, CreatureRenderers.Medusa::new);
		EntityRendererRegistry.register(Creatures.DUNE_TRAP, CreatureRenderers.Trap::new);
		EntityRendererRegistry.register(Creatures.ACID_SWARM, AcidSwarmRenderer::new);
	}
}
