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

	public static final Item RUSTBACK_BOAR_SPAWN_EGG = egg("rustback_boar_spawn_egg", Creatures.RUSTBACK_BOAR);
	public static final Item ASH_RAM_SPAWN_EGG = egg("ash_ram_spawn_egg", Creatures.ASH_RAM);
	public static final Item ACID_TOAD_SPAWN_EGG = egg("acid_toad_spawn_egg", Creatures.ACID_TOAD);
	public static final Item SENTRY_DRONE_SPAWN_EGG = egg("sentry_drone_spawn_egg", Creatures.SENTRY_DRONE);
	public static final Item SURVIVOR_SPAWN_EGG = egg("survivor_spawn_egg", Creatures.SURVIVOR);
	public static final Item ROT_HOUND_SPAWN_EGG = egg("rot_hound_spawn_egg", Creatures.ROT_HOUND);
	public static final Item SCRAP_CRAWLER_SPAWN_EGG = egg("scrap_crawler_spawn_egg", Creatures.SCRAP_CRAWLER);
	public static final Item DUST_MOTH_SPAWN_EGG = egg("dust_moth_spawn_egg", Creatures.DUST_MOTH);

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
