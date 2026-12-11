package hu.kriwdi.intersolarsystem.content;

import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The mod's creative tabs: materials, gear, ship and technology, the dead Earth's blocks, the other worlds' blocks, and
 * life and civilisation (creatures, the Vael, lore). Every item of the mod lands in exactly one, by its id
 * ({@link #tabOf}); within a tab the items keep their registration order.
 */
public final class ModCreativeTab {
	public enum Tab {
		MATERIALS("materials", "titanium_plate"),
		GEAR("gear", "space_helmet"),
		SHIP("ship", "navigation_console"),
		EARTH("earth", "car_wreck_red"),
		WORLDS("worlds", "mars_regolith"),
		LIFE("life", "vael_spawn_egg");

		public final String id;
		final String icon;

		Tab(String id, String icon) {
			this.id = id;
			this.icon = icon;
		}

		public ResourceKey<CreativeModeTab> key() {
			return ResourceKey.create(Registries.CREATIVE_MODE_TAB, ModIds.id(this == MATERIALS ? "main" : id));
		}
	}

	/** Kept for code that refers to the mod's (first) tab. */
	public static final ResourceKey<CreativeModeTab> KEY = Tab.MATERIALS.key();

	private static final Set<String> LIFE = Set.of("note", "manual", "data_tape", "rover_memory_core", "habitat_key",
			"graviton_chip", "flare_shard", "cryo_pearl", "singularity_lens", "lumen_fruit", "flare_crystal",
			"flare_glass", "cryo_pearl_ice", "data_core", "flight_recorder", "vael_primer", "gravity_soles", "gravity_lifter",
			"vael_weave", "singularity_cell", "memory_socket", "vael_lift", "crew_tag", "mission_patch",
			"expedition_transponder");
	private static final Set<String> GEAR = Set.of("backpack", "codex", "holomap", "resource_scanner", "deep_scanner", "multitool", "repair_kit", "sealant",
			"soldering_iron", "cutting_torch", "spray_can", "scrap_sensor", "fire_extinguisher", "air_filter",
			"water_canister", "clean_water_canister", "polluted_water_canister", "oxygen_canister", "nitrogen_tank",
			"safety_tether", "tether_spool", "mmu_pack", "thermal_module", "pressure_module", "radiation_module",
			"scout_rover", "hauler_rover", "space_helmet", "space_suit", "space_pants", "space_boots", "medkit", "splint",
			"iodine_tablets", "prussian_blue", "rad_injector", "antibiotics", "heat_pack", "cooling_pack", "exercise_band",
			"dosimeter", "hospital_bed", "medical_cabinet", "rover_charger", "garage_door", "rover_drill", "rover_winch", "weather_station", "storm_forecaster", "respirator", "field_radio", "camp_board", "habitat_panel", "habitat_window", "habitat_light", "power_port", "airlock_hatch", "oxygen_generator", "hydroponic_tray", "habitat_kit", "greenhouse_kit", "airlock_kit");
	private static final Set<String> SHIP = Set.of("astronaut_seat", "flight_panel", "throttle", "reactor", "rtg",
			"life_support_unit", "coolant_tank", "battery_bank", "solar_panel", "cable", "pipe", "truss", "recycler",
			"fabricator", "cryo_pod", "specimen_tank", "lab_bench", "fume_hood", "deck_sign", "status_display", "repair_station",
			"survey_scanner", "mining_drone", "dragonfly_flight_computer", "observatory_telescope",
			"radiation_shielding", "manual_printer", "data_terminal", "ceiling_light", "metal_grating", "blast_door",
			"lander_engine", "rover_wheel", "antenna_dish", "radio_set", "tank_module", "water_recycler", "power_panel",
			"recycler_membrane", "corona_sampler", "solar_plasma_crystal", "arcade_cabinet", "sonic_deterrent");
	/** Ruin furniture whose name sounds like ship equipment. */
	private static final Set<String> EARTH = Set.of("filing_cabinet", "graffiti");
	/** Words in the id of a block from another world than the Earth. */
	private static final List<String> WORLD_WORDS = List.of("cloud", "ice", "frost", "regolith", "haze", "wisp",
			"hail", "geyser", "tholin", "sulfur", "sulfide", "io_", "mars_", "venus_", "mercury_", "lunar_", "mare_",
			"ceres_", "callisto", "europa", "ganymede", "enceladus", "titan_", "titania", "triton", "pluto", "charon",
			"miranda", "kbo", "comet", "chondrite", "carbonaceous", "nameless", "metallic_hydrogen", "primordial",
			"hollow_crust", "iron_oxide", "hematite", "ilmenite", "iridium_ore", "nickel_iron", "ring_", "red_basalt",
			"ochre_sand", "perchlorate", "carbonate_salt", "rust_permafrost", "lumen_", "glow_frond", "microbial_mat",
			"vent_colony", "silent_crystal", "nitrogen_", "methane", "so2_", "lineae", "scarp", "fissure",
			"blade_ice", "diamond_hail", "lightning_cloud", "storm", "thunderhead", "geyser_soot", "convection",
			"amorphous", "cantaloupe", "corona", "pinnacle", "dusty_ring", "lunar_flag", "deuterium",
			"helium3", "scorched_regolith", "fresh_regolith", "hydrocarbon_sludge", "steam_vent");

	private ModCreativeTab() {
	}

	/** The tab an item of the mod belongs in, by its id and whether it places a block. */
	public static Tab tabOf(String id, boolean block) {
		if (id.endsWith("_spawn_egg") || id.startsWith("vael_") || LIFE.contains(id)) {
			return Tab.LIFE;
		}
		if (GEAR.contains(id) || id.startsWith("titanium_") && !block && !id.endsWith("_ingot")
				&& !id.endsWith("_plate") || id.startsWith("raw_") && id.endsWith("_meat")
				|| id.startsWith("cooked_")) {
			return Tab.GEAR;
		}
		if (EARTH.contains(id)) {
			return Tab.EARTH;
		}
		if (SHIP.contains(id) || id.endsWith("_kit") || id.endsWith("_console") || id.endsWith("_cabinet")
				|| id.endsWith("_helm") || id.endsWith("_module") || block && (id.startsWith("ship_")
						|| id.startsWith("station_") || id.startsWith("crane_") || id.startsWith("hangar_")
						|| id.startsWith("space_crane"))) {
			return Tab.SHIP;
		}
		if (!block) {
			return Tab.MATERIALS;
		}
		for (String word : WORLD_WORDS) {
			if (hasWord(id, word)) {
				return Tab.WORLDS;
			}
		}
		if (id.endsWith("_ore")) {
			return Tab.MATERIALS;
		}
		return Tab.EARTH;
	}

	/**
	 * Whole words only ("ice" is in europa_ice, not in office_desk); a word ending in "_" is a prefix of a word
	 * ("titan_" is titan_bedrock_ice, not titania).
	 */
	private static boolean hasWord(String id, String word) {
		String padded = "_" + id + "_";
		return word.endsWith("_") ? padded.contains("_" + word) : padded.contains("_" + word + "_");
	}

	private static boolean in(Item item, Tab tab) {
		var key = BuiltInRegistries.ITEM.getKey(item);
		// The codex has its own slot and is handed out at the start.
		return key.getNamespace().equals(ModIds.MOD_ID) && item != hu.kriwdi.intersolarsystem.gear.Gear.CODEX
				&& tabOf(key.getPath(), item instanceof BlockItem) == tab;
	}

	public static void initialize() {
		for (Tab tab : Tab.values()) {
			Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tab.key(), FabricCreativeModeTab.builder()
					.title(Component.translatable("itemGroup." + ModIds.MOD_ID + (tab == Tab.MATERIALS ? "" : "." + tab.id)))
					.icon(() -> new ItemStack(BuiltInRegistries.ITEM.getValue(ModIds.id(tab.icon))))
					.displayItems((parameters, output) -> BuiltInRegistries.ITEM.forEach(item -> {
						if (in(item, tab)) {
							output.accept(item);
						}
					}))
					.build());
		}
	}
}
