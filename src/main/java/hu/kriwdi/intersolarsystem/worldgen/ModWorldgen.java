package hu.kriwdi.intersolarsystem.worldgen;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** Registers the mod's world generation pieces (used by the JSON in data/intersolarsystem/worldgen). */
public final class ModWorldgen {
	private ModWorldgen() {
	}

	public static void initialize() {
		FlatSiteStructure.register();
		OasisBiomeSource.register();
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("lunar_surface"), LunarSurfaceFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("crater"), CraterFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("mars_surface"), MarsSurfaceFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("planet_surface"), PlanetSurfaceFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("asteroid_field"), AsteroidFieldFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("cloud_decks"), CloudDeckFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("europa_ocean"), EuropaOceanFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("dead_tree"), DeadTreeFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("strata"), StrataFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("fallout_crater"), FalloutCraterFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("gas_decks"), GasDecksFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("ring_field"), RingFieldFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("moon_terrain"), MoonTerrainFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("subsurface_ocean"), SubsurfaceOceanFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("icy_field"), IcyFieldFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("umbra_city"), UmbraCityFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, ModIds.id("hollow_caverns"), HollowCavernsFeature.CODEC);
	}
}
