package hu.kriwdi.intersolarsystem.vehicle;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** The rovers' entity types and the items that unfold them. */
public final class Rovers {
	public static final EntityType<Rover> SCOUT_ROVER = entity("scout_rover", Rover.Kind.SCOUT, 2.2F, 1.4F);
	public static final EntityType<Rover> HAULER_ROVER = entity("hauler_rover", Rover.Kind.HAULER, 2.6F, 1.6F);

	public static final Item SCOUT_ROVER_ITEM = item("scout_rover", () -> SCOUT_ROVER);
	public static final Item HAULER_ROVER_ITEM = item("hauler_rover", () -> HAULER_ROVER);
	/** Attachments, bolted on with a right click (and off again with the multitool, crouching). */
	public static final Item ROVER_DRILL = plain("rover_drill");
	public static final Item ROVER_WINCH = plain("rover_winch");

	private Rovers() {
	}

	private static EntityType<Rover> entity(String name, Rover.Kind kind, float width, float height) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
				EntityType.Builder.<Rover>of((type, level) -> new Rover(type, level, kind), MobCategory.MISC)
						.sized(width, height).clientTrackingRange(10).build(key));
	}

	private static Item item(String name, java.util.function.Supplier<EntityType<Rover>> type) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		Function<Item.Properties, Item> factory = p -> new RoverItem(p, type);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().stacksTo(1).setId(key)));
	}

	private static Item plain(String name) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().stacksTo(1).setId(key)));
	}

	/** Loads the class, which registers everything above, and the driver's switches and the charging station. */
	public static void initialize() {
		RoverControls.register();
		RoverCharger.initialize();
	}

	/** A rover item remembers its battery charge (picked up half-flat, it unfolds half-flat). */
	public static void storeCharge(ItemStack stack, float charge) {
		if (charge < 0.999F) {
			net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
			tag.putFloat("charge", charge);
			net.minecraft.world.item.component.CustomData.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
					stack, tag);
		}
	}

	public static float storedCharge(ItemStack stack) {
		var data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
		return data == null ? 1.0F : data.copyTag().getFloatOr("charge", 1.0F);
	}

	/** Unfolds the rover on the block clicked, facing the way the player looks. */
	public static final class RoverItem extends Item {
		private final java.util.function.Supplier<EntityType<Rover>> type;

		RoverItem(Item.Properties properties, java.util.function.Supplier<EntityType<Rover>> type) {
			super(properties);
			this.type = type;
		}

		@Override
		public InteractionResult useOn(UseOnContext context) {
			Level level = context.getLevel();
			Rover rover = type.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
			if (rover == null || context.getPlayer() == null) {
				return InteractionResult.FAIL;
			}
			Vec3 at = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
			rover.snapTo(at.x, at.y, at.z, context.getPlayer().getYRot(), 0.0F);
			if (!level.noCollision(rover, rover.getBoundingBox())) {
				return InteractionResult.FAIL;
			}
			if (level instanceof ServerLevel server) {
				ItemStack stack = context.getItemInHand();
				EntityType.<Rover>createDefaultStackConfig(server, stack, context.getPlayer()).apply(rover);
				rover.setCharge(storedCharge(stack));
				server.addFreshEntity(rover);
				level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, at);
				stack.consume(1, context.getPlayer());
			}
			context.getPlayer().awardStat(Stats.ITEM_USED.get(this));
			return InteractionResult.SUCCESS;
		}
	}
}
