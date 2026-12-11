package hu.kriwdi.intersolarsystem;

import net.fabricmc.api.ModInitializer;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.ModLoot;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.core.SmokeTest;
import hu.kriwdi.intersolarsystem.ship.ShipCommands;
import hu.kriwdi.intersolarsystem.ship.ShipFlightController;
import hu.kriwdi.intersolarsystem.ship.ShipNetworking;
import hu.kriwdi.intersolarsystem.space.SpaceEnvironment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InterSolarSystem implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger(ModIds.MOD_ID);

	@Override
	public void onInitialize() {
		// First of the server-start listeners: Proxima b's landing must be known before any site is placed.
		hu.kriwdi.intersolarsystem.space.ProximaLanding.register();
		ModItems.initialize();
		ModBlocks.initialize();
		hu.kriwdi.intersolarsystem.content.ModEntities.initialize();
		hu.kriwdi.intersolarsystem.creature.CreatureSounds.initialize();
		hu.kriwdi.intersolarsystem.creature.Creatures.initialize();
		hu.kriwdi.intersolarsystem.vehicle.Rovers.initialize();
		hu.kriwdi.intersolarsystem.body.Body.register();
		hu.kriwdi.intersolarsystem.weather.EarthWeather.register();
		hu.kriwdi.intersolarsystem.weather.WeatherStation.initialize();
		hu.kriwdi.intersolarsystem.weather.Forecaster.initialize();
		hu.kriwdi.intersolarsystem.camp.Camps.register();
		hu.kriwdi.intersolarsystem.habitat.Habitats.register();
		hu.kriwdi.intersolarsystem.vael.VaelRelations.register();
		hu.kriwdi.intersolarsystem.survey.Survey.register();
		hu.kriwdi.intersolarsystem.comms.CommsDelay.register();
		hu.kriwdi.intersolarsystem.content.ModSounds.initialize();
		hu.kriwdi.intersolarsystem.survival.SurvivalRules.register();
		hu.kriwdi.intersolarsystem.content.ModCreativeTab.initialize();
		ModLoot.initialize();
		hu.kriwdi.intersolarsystem.worldgen.ModWorldgen.initialize();
		ShipNetworking.register();
		ShipCommands.register();
		hu.kriwdi.intersolarsystem.ship.TestTeleport.register();
		hu.kriwdi.intersolarsystem.ship.TestCommands.register();
		hu.kriwdi.intersolarsystem.gear.Gear.initialize();
		hu.kriwdi.intersolarsystem.travel.Discoveries.register();
		hu.kriwdi.intersolarsystem.space.DeepSystems.register();
		hu.kriwdi.intersolarsystem.spaceport.Stations.register();
		hu.kriwdi.intersolarsystem.vael.HorizonExpedition.register();
		hu.kriwdi.intersolarsystem.ruins.ElderVaults.register();
		hu.kriwdi.intersolarsystem.spaceport.Terraforming.register();
		ShipFlightController.register();
		hu.kriwdi.intersolarsystem.ship.ShipLife.register();
		hu.kriwdi.intersolarsystem.core.ConsolePanel.register();
		hu.kriwdi.intersolarsystem.core.Minigames.register();
		hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.register();
		hu.kriwdi.intersolarsystem.ship.Hibernation.register();
		hu.kriwdi.intersolarsystem.arcade.Arcade.register();
		hu.kriwdi.intersolarsystem.ship.Exercise.register();
		hu.kriwdi.intersolarsystem.spaceport.RadioTraffic.register();
		hu.kriwdi.intersolarsystem.ship.ShipInteriorGuard.register();
		hu.kriwdi.intersolarsystem.ship.ShipWing.register();
		hu.kriwdi.intersolarsystem.space.OrbitStation.register();
		hu.kriwdi.intersolarsystem.ship.ShipShell.register();
		SpaceEnvironment.register();
		hu.kriwdi.intersolarsystem.space.OrbitalEva.register();
		hu.kriwdi.intersolarsystem.space.SuitModules.register();
		hu.kriwdi.intersolarsystem.space.ArkWake.register();
		hu.kriwdi.intersolarsystem.space.JezeroWall.register();
		hu.kriwdi.intersolarsystem.space.SpaceSites.register();
		hu.kriwdi.intersolarsystem.space.MarsWeather.register();
		hu.kriwdi.intersolarsystem.spaceport.Spaceports.register();
		hu.kriwdi.intersolarsystem.spaceport.Mothership.register();
		hu.kriwdi.intersolarsystem.spaceport.MothershipServices.register();
		hu.kriwdi.intersolarsystem.content.ShipFurniture.register();
		hu.kriwdi.intersolarsystem.content.Graffiti.register();
		hu.kriwdi.intersolarsystem.spaceport.ResearchShip.register();
		hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.register();
		hu.kriwdi.intersolarsystem.worldgen.BigStructures.register();
		hu.kriwdi.intersolarsystem.salvage.Machines.register();
		hu.kriwdi.intersolarsystem.salvage.Disassembly.register();
		hu.kriwdi.intersolarsystem.worldgen.EarthEnvironment.register();
		hu.kriwdi.intersolarsystem.vael.UmbraStation.register();
		hu.kriwdi.intersolarsystem.progress.Objectives.register();
		hu.kriwdi.intersolarsystem.worldgen.StartSite.register();
		SmokeTest.register();
		LOGGER.info("InterSolarSystem initialized");
	}
}
