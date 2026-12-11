package hu.kriwdi.intersolarsystem.creature;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** What the creatures give (meat, the toad's acid gland) and their spawn eggs. */
public final class CreatureItems {
	public static final Item RAW_BOAR_MEAT = register("raw_boar_meat", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
	public static final Item COOKED_BOAR_MEAT = register("cooked_boar_meat", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build()));
	public static final Item RAW_RAM_MEAT = register("raw_ram_meat", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
	public static final Item COOKED_RAM_MEAT = register("cooked_ram_meat", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build()));
	/** A toad's acid sac: sealant and a crude battery cell are made from it. */
	public static final Item ACID_GLAND = register("acid_gland", Item::new, new Item.Properties());
	/** What a toad spits (only the projectile carries it; it has no recipe). */
	public static final Item ACID_GLOB = register("acid_glob", Item::new, new Item.Properties());

	// ---- Round Alpha Centauri.
	/** The Deep Choir's armour: plating that sheds a pick (scale_plating) and a diver's breathing mask. */
	public static final Item LEVIATHAN_SCALE = register("leviathan_scale", Item::new,
			new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	/** The pearl in the Deep Choir's throat: it still hums; twelve steps of charge in a sonic deterrent. */
	public static final Item CHOIR_PEARL = register("choir_pearl", Item::new,
			new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE));
	/** A tooth of the Burrower's ring: the tooth blade is made from it. */
	public static final Item BURROWER_TOOTH = register("burrower_tooth", Item::new,
			new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	/** The Burrower's hide: tanned, three leathers. */
	public static final Item WORM_HIDE = register("worm_hide", Item::new, new Item.Properties());
	/** A cave glider's wing: works like a phantom's membrane. */
	public static final Item GLIDER_MEMBRANE = register("glider_membrane", Item::new, new Item.Properties());
	public static final Item RAW_BRINE_EEL = register("raw_brine_eel", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
	public static final Item COOKED_BRINE_EEL = register("cooked_brine_eel", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7F).build()));
	/** Giants keep off it for fifteen seconds (creature.HandResonator). */
	public static final Item HAND_RESONATOR = register("hand_resonator", HandResonator::new,
			new Item.Properties().durability(24).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	public static final net.minecraft.tags.TagKey<Item> TOOTH_REPAIR = net.minecraft.tags.TagKey.create(
			net.minecraft.core.registries.Registries.ITEM, ModIds.id("tooth_blade_repair"));
	public static final net.minecraft.world.item.ToolMaterial TOOTH = new net.minecraft.world.item.ToolMaterial(
			net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL, 1200, 7.0F, 3.0F, 14, TOOTH_REPAIR);
	/** The tooth blade: a Burrower's tooth on a titanium haft, harder hitting than titanium. */
	public static final Item TOOTH_BLADE = register("tooth_blade", Item::new,
			new Item.Properties().sword(TOOTH, 3.5F, -2.5F).rarity(net.minecraft.world.item.Rarity.UNCOMMON));

	// ---- The Solar System's giants.
	/** A sky whale's lightning sac: six steps of charge in a sonic deterrent. */
	public static final Item LIGHTNING_GLAND = register("lightning_gland", Item::new,
			new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	/** A charged sac milked into a bottle: drunk, a jolt and a minute of speed and haste. */
	public static final Item BOTTLED_LIGHTNING = register("bottled_lightning", BottledLightning::new,
			new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	/** The sulphur colossus's core, still hot: four blaze rods' worth of fire. */
	public static final Item SULFUR_HEART = register("sulfur_heart", Item::new,
			new Item.Properties().fireResistant().rarity(net.minecraft.world.item.Rarity.RARE));
	/** An ice medusa's glowing gel: two glow ink sacs. */
	public static final Item MEDUSA_GEL = register("medusa_gel", Item::new, new Item.Properties());
	/** A dune trap's mandible: mends a tooth blade like a Burrower's tooth. */
	public static final Item DUNE_MANDIBLE = register("dune_mandible", Item::new,
			new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));

	public static final Item RUSTBACK_BOAR_SPAWN_EGG = egg("rustback_boar_spawn_egg", Creatures.RUSTBACK_BOAR);
	public static final Item ASH_RAM_SPAWN_EGG = egg("ash_ram_spawn_egg", Creatures.ASH_RAM);
	public static final Item ACID_TOAD_SPAWN_EGG = egg("acid_toad_spawn_egg", Creatures.ACID_TOAD);
	public static final Item SENTRY_DRONE_SPAWN_EGG = egg("sentry_drone_spawn_egg", Creatures.SENTRY_DRONE);
	public static final Item SURVIVOR_SPAWN_EGG = egg("survivor_spawn_egg", Creatures.SURVIVOR);
	public static final Item ROT_HOUND_SPAWN_EGG = egg("rot_hound_spawn_egg", Creatures.ROT_HOUND);
	public static final Item SCRAP_CRAWLER_SPAWN_EGG = egg("scrap_crawler_spawn_egg", Creatures.SCRAP_CRAWLER);
	public static final Item DUST_MOTH_SPAWN_EGG = egg("dust_moth_spawn_egg", Creatures.DUST_MOTH);
	public static final Item DEEP_CHOIR_SPAWN_EGG = egg("deep_choir_spawn_egg", Creatures.DEEP_CHOIR);
	public static final Item BURROWER_SPAWN_EGG = egg("burrower_spawn_egg", Creatures.BURROWER);
	public static final Item BRINE_EEL_SPAWN_EGG = egg("brine_eel_spawn_egg", Creatures.BRINE_EEL);
	public static final Item CAVE_GLIDER_SPAWN_EGG = egg("cave_glider_spawn_egg", Creatures.CAVE_GLIDER);
	public static final Item SKY_WHALE_SPAWN_EGG = egg("sky_whale_spawn_egg", Creatures.SKY_WHALE);
	public static final Item SULFUR_COLOSSUS_SPAWN_EGG = egg("sulfur_colossus_spawn_egg", Creatures.SULFUR_COLOSSUS);
	public static final Item ICE_MEDUSA_SPAWN_EGG = egg("ice_medusa_spawn_egg", Creatures.ICE_MEDUSA);
	public static final Item DUNE_TRAP_SPAWN_EGG = egg("dune_trap_spawn_egg", Creatures.DUNE_TRAP);
	public static final Item ACID_SWARM_SPAWN_EGG = egg("acid_swarm_spawn_egg", Creatures.ACID_SWARM);

	private CreatureItems() {
	}

	private static Item egg(String name, EntityType<? extends Mob> type) {
		return register(name, SpawnEggItem::new, new Item.Properties().spawnEgg(type));
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void initialize() {
	}
}
