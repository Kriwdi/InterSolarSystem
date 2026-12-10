package hu.kriwdi.intersolarsystem.gear;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * What every player carries beside the inventory: the codex, in a slot of its own that it never leaves, and a
 * backpack slot. Both slots sit in the inventory screen next to the offhand (see the inventory-menu mixin); the codex
 * opens when its slot is clicked, the backpack in its slot on a right click, and a backpack in the hand on use.
 */
public final class Gear {
	public static final Item CODEX = register("codex", CodexItem::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.UNCOMMON));
	public static final Item BACKPACK = register("backpack", BackpackItem::new, new Item.Properties().stacksTo(1));

	/** The backpack worn in the backpack slot; kept through death like the codex, and shown on the back. */
	public static final AttachmentType<ItemStack> WORN_BACKPACK = AttachmentRegistry.create(ModIds.id("backpack"),
			b -> b.persistent(ItemStack.OPTIONAL_CODEC).copyOnDeath().initializer(() -> ItemStack.EMPTY)
					// Synced to everyone: the worn backpack is drawn on the player's back.
					.syncWith(ItemStack.OPTIONAL_STREAM_CODEC,
							net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.all()));

	/** The inventory menu's slot numbers of the codex and the backpack, after the offhand (45). */
	public static final int CODEX_SLOT = 46;
	public static final int BACKPACK_SLOT = 47;

	private Gear() {
	}

	private static Item register(String name, java.util.function.Function<Item.Properties, Item> factory,
			Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static ItemStack worn(net.minecraft.world.entity.player.Player player) {
		return player.getAttachedOrCreate(WORN_BACKPACK);
	}

	public static void initialize() {
		Codex.DATA.getClass();
		PayloadTypeRegistry.serverboundPlay().register(GearPayloads.Open.TYPE, GearPayloads.Open.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GearPayloads.Codex.TYPE, GearPayloads.Codex.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(GearPayloads.Open.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> {
				if (payload.which() == 0) {
					openCodex(player);
				} else if (payload.which() == 1 && worn(player).is(BACKPACK)) {
					BackpackMenu.open(player, BackpackMenu.Source.WORN);
				}
			});
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				removeStrayCodex(player);
				Codex.look(player);
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (source.getEntity() instanceof ServerPlayer player) {
				var id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
				if (id.getNamespace().equals(ModIds.MOD_ID) && Codex.research(player, "creature:" + id)) {
					player.sendOverlayMessage(Component.translatable("codex.intersolarsystem.researched",
							Codex.name("creature:" + id)).withStyle(ChatFormatting.AQUA));
				}
			}
		});
		// The lab bench: study the item in hand, or, sneaking with an empty hand, everything known that is carried.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!level.getBlockState(hit.getBlockPos()).is(UrbanBlocks.LAB_BENCH)) {
				return InteractionResult.PASS;
			}
			ItemStack held = player.getItemInHand(hand);
			if (!player.isShiftKeyDown() && !isModItem(held)) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer sp && !held.isEmpty()
					&& hu.kriwdi.intersolarsystem.science.LabBench.use(sp, held)) {
				return InteractionResult.SUCCESS;
			}
			if (player instanceof ServerPlayer sp) {
				int learned = 0;
				if (!held.isEmpty()) {
					learned += study(sp, held) ? 1 : 0;
				} else {
					for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
						learned += study(sp, sp.getInventory().getItem(i)) ? 1 : 0;
					}
				}
				sp.sendOverlayMessage(learned > 0
						? Component.translatable("codex.intersolarsystem.studied", learned).withStyle(ChatFormatting.AQUA)
						: Component.translatable("codex.intersolarsystem.nothing_new"));
			}
			return InteractionResult.SUCCESS;
		});
	}

	static boolean isModItem(ItemStack stack) {
		return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(ModIds.MOD_ID)
				&& !stack.is(CODEX);
	}

	private static boolean study(ServerPlayer player, ItemStack stack) {
		// Samples are learnt at the spectrograph (science.LabBench), not by looking.
		return isModItem(stack) && !hu.kriwdi.intersolarsystem.science.LabBench.isSample(stack) && Codex.research(player, "item:" + BuiltInRegistries.ITEM.getKey(stack.getItem()));
	}

	public static void openCodex(ServerPlayer player) {
		ServerPlayNetworking.send(player, Codex.book(player));
	}

	/** The codex lives in its own slot: a copy anywhere else (the creative menu, a command) is taken away. */
	private static void removeStrayCodex(ServerPlayer player) {
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(CODEX)) {
				inv.setItem(i, ItemStack.EMPTY);
			}
		}
		if (player.containerMenu.getCarried().is(CODEX)) {
			player.containerMenu.setCarried(ItemStack.EMPTY);
		}
		player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16),
				e -> e.getItem().is(CODEX)).forEach(ItemEntity::discard);
	}
}
