package hu.kriwdi.intersolarsystem.vael;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.creature.Creatures;

/**
 * The Vael's economy: graviton chips (their currency), what they buy from the Proxima worlds (flare shards from
 * Proxima d's crystals and glass, cryo pearls from Proxima c's glacier ice), what they sell (lumen fruit, the habitat
 * key to a suite on their station, the singularity lens), and the Vael spawn egg.
 */
public final class VaelItems {
	public static final Item GRAVITON_CHIP = register("graviton_chip", Item::new, new Item.Properties()
			.rarity(Rarity.UNCOMMON));
	public static final Item FLARE_SHARD = register("flare_shard", Item::new, new Item.Properties());
	public static final Item CRYO_PEARL = register("cryo_pearl", Item::new, new Item.Properties());
	public static final Item HABITAT_KEY = register("habitat_key", Item::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.RARE));
	public static final Item LUMEN_FRUIT = register("lumen_fruit", Item::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.9F).build()));
	/** Folds space a few blocks ahead of you: a short blink in the direction you look. */
	public static final Item SINGULARITY_LENS = register("singularity_lens", SingularityLensItem::new,
			new Item.Properties().durability(96).rarity(Rarity.EPIC));
	public static final Item VAEL_SPAWN_EGG = register("vael_spawn_egg", SpawnEggItem::new,
			new Item.Properties().spawnEgg(Creatures.VAEL));

	private VaelItems() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void initialize() {
	}
}
