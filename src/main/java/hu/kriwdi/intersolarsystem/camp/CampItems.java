package hu.kriwdi.intersolarsystem.camp;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** The camps' items: the missing scout's tags and the field radio. */
public final class CampItems {
	/** A missing scout's identity tags: what is left to bring home. */
	public static final Item SCOUT_TAGS = register("scout_tags", Item::new, new Item.Properties().stacksTo(1));
	/** A hand-held receiver: tune it to the stations still on the air (see {@link Radio}). */
	public static final Item FIELD_RADIO = register("field_radio", Radio.FieldRadio::new,
			new Item.Properties().stacksTo(1));

	private CampItems() {
	}

	static Item register(String name, java.util.function.Function<Item.Properties, Item> factory,
			Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	static void initialize() {
	}
}
