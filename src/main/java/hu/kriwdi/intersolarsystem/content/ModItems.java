package hu.kriwdi.intersolarsystem.content;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import hu.kriwdi.intersolarsystem.core.ModIds;

public final class ModItems {
	public static final Item SCRAP_SENSOR = register("scrap_sensor",
			hu.kriwdi.intersolarsystem.salvage.ScrapSensor::new, new Item.Properties().durability(64));

	public static final Item REPAIR_KIT = register("repair_kit", Item::new, new Item.Properties().stacksTo(16));

	/** A can of spray paint: right click a wall to draw graffiti on it (see {@link Graffiti}); 24 pictures. */
	public static final Item SPRAY_CAN = register("spray_can", Graffiti.SprayCanItem::new,
			new Item.Properties().durability(24));

	/** Salvaged technology (phase 3a): found in ruins, crafted into repair kits and ship parts. */
	public static final Item SCRAP_METAL = register("scrap_metal", Item::new, new Item.Properties());

	public static final Item SALVAGED_WIRING = register("salvaged_wiring", Item::new, new Item.Properties());

	public static final Item SALVAGED_CIRCUIT = register("salvaged_circuit", Item::new, new Item.Properties());

	/** Held in the off hand during repairs: light faults need no minigame, harder ones get a smaller board. */
	public static final Item MULTITOOL = register("multitool", Item::new, new Item.Properties().durability(48));

	public static final Item SPACE_HELMET = register("space_helmet", Item::new,
			new Item.Properties().humanoidArmor(ModArmor.SPACE_SUIT, ArmorType.HELMET));

	public static final Item SPACE_SUIT = register("space_suit", Item::new,
			new Item.Properties().humanoidArmor(ModArmor.SPACE_SUIT, ArmorType.CHESTPLATE));

	public static final Item SPACE_PANTS = register("space_pants", Item::new,
			new Item.Properties().humanoidArmor(ModArmor.SPACE_SUIT, ArmorType.LEGGINGS));

	public static final Item SPACE_BOOTS = register("space_boots", Item::new,
			new Item.Properties().humanoidArmor(ModArmor.SPACE_SUIT, ArmorType.BOOTS));

	// ---- Space-programme materials from the dead Earth's ores (phase 7).
	public static final Item RAW_BAUXITE = simple("raw_bauxite");
	public static final Item ALUMINIUM_INGOT = simple("aluminium_ingot");
	public static final Item RAW_TITANIUM = simple("raw_titanium");
	public static final Item TITANIUM_INGOT = simple("titanium_ingot");
	public static final Item RAW_URANIUM = simple("raw_uranium");
	public static final Item URANIUM_INGOT = simple("uranium_ingot");
	public static final Item LITHIUM_DUST = simple("lithium_dust");
	public static final Item RARE_EARTH_DUST = simple("rare_earth_dust");
	public static final Item SILICON = simple("silicon");
	public static final Item BITUMEN = simple("bitumen");
	/** From bitumen, in a recycler with a refinery module: fuel for generators, the spaceport and the ship. */
	public static final Item REFINED_FUEL = register("refined_fuel", Item::new, new Item.Properties().stacksTo(16));
	public static final Item PLASTIC = simple("plastic");

	// ---- Components made from them.
	public static final Item TITANIUM_PLATE = simple("titanium_plate");

	// ---- Salvage: what things are taken apart into, and the torch that cuts them.
	public static final Item PLASTIC_SCRAP = simple("plastic_scrap");
	public static final Item RUBBER_SCRAP = simple("rubber_scrap");
	public static final Item GLASS_SHARDS = simple("glass_shards");
	public static final Item CUTTING_TORCH = register("cutting_torch", Item::new, new Item.Properties().durability(160));
	/** Spacewalk gear: the safety line (clip to a block in orbit), extra line, the manoeuvring unit and its gas. */
	public static final Item SAFETY_TETHER = register("safety_tether", Item::new, new Item.Properties().stacksTo(1));
	public static final Item TETHER_SPOOL = register("tether_spool", Item::new, new Item.Properties().stacksTo(3));
	public static final Item MMU_PACK = register("mmu_pack", Item::new, new Item.Properties().durability(1200));
	public static final Item NITROGEN_TANK = register("nitrogen_tank", Item::new, new Item.Properties().stacksTo(16));
	/** Oxygen won on other worlds (perchlorate on Mars, ilmenite on the Moon, polar ice): refills the suit's tank. */
	public static final Item OXYGEN_CANISTER = register("oxygen_canister", Item::new, new Item.Properties().stacksTo(16));
	/** What the Ark-2 rover brought up from the wall under Jezero. */
	public static final Item ROVER_MEMORY_CORE = register("rover_memory_core", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	// ---- Mothership section kits and ship kits, made by a spaceport's fabricator (see spaceport.Section).
	public static final Item KEEL_KIT = kit("keel_kit");
	public static final Item HULL_KIT = kit("hull_kit");
	public static final Item ENGINE_KIT = kit("engine_kit");
	public static final Item REACTOR_KIT = kit("reactor_kit");
	public static final Item LIFE_SUPPORT_KIT = kit("life_support_kit");
	public static final Item HYDROPONICS_KIT = kit("hydroponics_kit");
	public static final Item LABORATORY_KIT = kit("laboratory_kit");
	public static final Item QUARTERS_KIT = kit("quarters_kit");
	public static final Item HANGAR_KIT = kit("hangar_kit");
	public static final Item BRIDGE_KIT = kit("bridge_kit");
	public static final Item RESEARCH_SHIP_KIT = kit("research_ship_kit");
	public static final Item SOLAR_CELL = simple("solar_cell");
	public static final Item BATTERY_CELL = simple("battery_cell");
	public static final Item RARE_EARTH_MAGNET = simple("rare_earth_magnet");
	public static final Item URANIUM_FUEL_ROD = register("uranium_fuel_rod", Item::new,
			new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));

	/** Engine upgrades, installed on the navigation console: the ion drive (tier 2) and the fusion drive (tier 3). */
	public static final Item ION_DRIVE_KIT = register("ion_drive_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

	public static final Item FUSION_DRIVE_KIT = register("fusion_drive_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	/** From the asteroid belt's metal: the plasma drive and the radiation shielding need it. */
	public static final Item IRIDIUM_INGOT = register("iridium_ingot", Item::new, new Item.Properties());
	/** Suit modules: used while wearing the space suit, they are fitted to it for good (see space.SuitModules). */
	public static final Item THERMAL_MODULE = register("thermal_module", Item::new, new Item.Properties().stacksTo(1));
	public static final Item PRESSURE_MODULE = register("pressure_module", Item::new, new Item.Properties().stacksTo(1));
	public static final Item RADIATION_MODULE = register("radiation_module", Item::new, new Item.Properties().stacksTo(1));
	public static final Item TANK_MODULE = register("tank_module", Item::new, new Item.Properties().stacksTo(1));

	/** Ship expansion kits: used inside the ship, they build a wing onto it and change its class (see ship.ShipWing). */
	public static final Item CARGO_BAY_KIT = register("cargo_bay_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item LAB_MODULE_KIT = register("lab_module_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item OBSERVATION_DECK_KIT = register("observation_deck_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

	/** Tier 4, for the mothership (installed at the helm): built from the asteroid belt's metals. */
	public static final Item PLASMA_DRIVE_KIT = register("plasma_drive_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	// ---- The outer system.
	/** Life from Enceladus' sea floor: research material (and living soil for the farms). */
	public static final Item BIOSAMPLE = register("biosample", Item::new, new Item.Properties());
	/** Titan's tholin sand, baked: a tough organic resin. */
	public static final Item THOLIN_RESIN = register("tholin_resin", Item::new, new Item.Properties());
	/** Tier 5 for the mothership, from Jupiter's metallic hydrogen: Saturn's system. */
	public static final Item METALLIC_HYDROGEN_DRIVE_KIT = register("metallic_hydrogen_drive_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
	/** Tier 6, from Saturn's heavy-water ice and Titan's resin: the ice giants. */
	public static final Item DEUTERIUM_DRIVE_KIT = register("deuterium_drive_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
	/** Tier 7: the turbo drive, for the Oort cloud and Proxima Centauri. */
	public static final Item TURBO_DRIVE_KIT = register("turbo_drive_kit", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	// ---- Titanium tools: a little better than iron, much tougher.
	public static final TagKey<Item> TITANIUM_TOOL_MATERIALS = TagKey.create(Registries.ITEM,
			ModIds.id("titanium_tool_materials"));

	public static final ToolMaterial TITANIUM = new ToolMaterial(
			TagKey.create(Registries.BLOCK, ModIds.id("incorrect_for_titanium_tool")), 900, 7.0F, 2.5F, 12,
			TITANIUM_TOOL_MATERIALS);

	public static final Item TITANIUM_PICKAXE = register("titanium_pickaxe", Item::new,
			new Item.Properties().pickaxe(TITANIUM, 1.0F, -2.8F));
	public static final Item TITANIUM_AXE = register("titanium_axe", Item::new,
			new Item.Properties().axe(TITANIUM, 6.0F, -3.1F));
	public static final Item TITANIUM_SHOVEL = register("titanium_shovel", Item::new,
			new Item.Properties().shovel(TITANIUM, 1.5F, -3.0F));
	public static final Item TITANIUM_HOE = register("titanium_hoe", Item::new,
			new Item.Properties().hoe(TITANIUM, -2.5F, -0.5F));
	public static final Item TITANIUM_SWORD = register("titanium_sword", Item::new,
			new Item.Properties().sword(TITANIUM, 3.0F, -2.4F));

	private ModItems() {
	}

	private static Item kit(String name) {
		return register(name, Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	}

	private static Item simple(String name) {
		return register(name, Item::new, new Item.Properties());
	}

	/** Empty aluminium canister; filled at an oasis pond it holds clean water. */
	public static final Item WATER_CANISTER = register("water_canister", Item::new, new Item.Properties().stacksTo(16));

	public static final Item CLEAN_WATER_CANISTER = register("clean_water_canister", Item::new,
			new Item.Properties().stacksTo(16));
	/** Water from anywhere but an oasis: boil it (furnace, campfire) or filter it (air filter and charcoal). */
	public static final Item POLLUTED_WATER_CANISTER = register("polluted_water_canister", Item::new,
			new Item.Properties().stacksTo(16));

	/** Tools for fixing incidents on the spot: soldering iron (short circuits), sealant (leaks), extinguisher (fires). */
	public static final Item SOLDERING_IRON = register("soldering_iron", Item::new, new Item.Properties().durability(32));

	public static final Item SEALANT = register("sealant", Item::new, new Item.Properties().stacksTo(16));

	public static final Item FIRE_EXTINGUISHER = register("fire_extinguisher", Item::new,
			new Item.Properties().durability(12));

	/** CO2 scrubber cartridge for the life support unit (four flights). */
	/** The arcade (arcade.Arcade): its parts and the three cartridges. */
	public static final Item ARCADE_JOYSTICK = register("arcade_joystick", Item::new, new Item.Properties());
	public static final Item CRT_SCREEN = register("crt_screen", Item::new, new Item.Properties().stacksTo(16));
	public static final Item CARTRIDGE_ORBIT_COURIER = register("cartridge_orbit_courier", Item::new,
			new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	public static final Item CARTRIDGE_WRECK_RUNNER = register("cartridge_wreck_runner", Item::new,
			new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	public static final Item CARTRIDGE_HULL_PATCHER = register("cartridge_hull_patcher", Item::new,
			new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	public static final Item AIR_FILTER = register("air_filter", Item::new, new Item.Properties().stacksTo(16));

	/** Filter membrane for the ship's water recycler (four levels of the recycler). */
	public static final Item RECYCLER_MEMBRANE = register("recycler_membrane", Item::new, new Item.Properties().stacksTo(16));

	/** Scoops corona plasma on a Sun flyby (eight dives); the crystals it brings back fuel a reactor in full. */
	public static final Item CORONA_SAMPLER = register("corona_sampler", Item::new, new Item.Properties().durability(8));

	/** Hollow: the shard of a singing crystal (it hums; the lab reads it, the Vael pay for it). */
	public static final Item SINGING_CRYSTAL_SHARD = register("singing_crystal_shard", Item::new,
			new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	/** Rime: a polyp of the glowing reef on the sea floor (light, and food for the lab's cultures). */
	public static final Item REEF_POLYP = register("reef_polyp", Item::new, new Item.Properties());
	/** The vent drone: goes into the mothership's ducts after crawlers (spaceport.VentDrone); three lost runs break it. */
	public static final Item VENT_DRONE = register("vent_drone", Item::new, new Item.Properties().durability(3));
	/** Grown at the lab bench from three singing crystal shards: the heart of the ship's sonic deterrent. */
	public static final Item RESONATOR_CRYSTAL = register("resonator_crystal", Item::new,
			new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE));
	public static final Item SOLAR_PLASMA_CRYSTAL = register("solar_plasma_crystal", Item::new,
			new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE));

	/** Lore: a handwritten note, a data tape (audio log) and a technical manual; the text id is in the custom data. */
	public static final Item NOTE = register("note", Item::new, new Item.Properties().stacksTo(1));

	public static final Item DATA_TAPE = register("data_tape", Item::new, new Item.Properties().stacksTo(1));

	public static final Item MANUAL = register("manual", Item::new, new Item.Properties().stacksTo(1));

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	/** Loads the class, which registers everything above. The items are listed in {@link ModCreativeTab}. */
	public static void initialize() {
	}
}
