package hu.kriwdi.intersolarsystem.content;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The furniture that looks like it does something now does: lockers, filing cabinets and crates hold things (27
 * slots, kept per block, spilled when the block is broken), chairs and benches seat you, bunks and hospital beds let
 * you rest, the medical cabinet patches you up, the vending machine hands out a snack, the server rack reports the
 * ship. The rest (tanks, hoods, radiators, the RTG...) explain themselves in a popup when clicked.
 */
public final class ShipFurniture {
	public enum Kind { STORAGE, SEAT, REST, MEDICAL, VENDING, STATUS, INFO }

	private static final Map<Block, Kind> KINDS = new HashMap<>();
	private static final Map<UUID, Long> MEDICAL_USED = new HashMap<>();
	private static final Map<UUID, Long> VENDING_USED = new HashMap<>();
	private static final Map<UUID, Long> REST_USED = new HashMap<>();
	static final long MEDICAL_COOLDOWN = 6000;
	static final long VENDING_COOLDOWN = 6000;
	static final long REST_COOLDOWN = 1200;

	private ShipFurniture() {
	}

	public static Kind kind(BlockState state) {
		return KINDS.get(state.getBlock());
	}

	public static Map<Block, Kind> kinds() {
		return Map.copyOf(KINDS);
	}

	public static void register() {
		KINDS.put(UrbanBlocks.LOCKER, Kind.STORAGE);
		KINDS.put(UrbanBlocks.FILING_CABINET, Kind.STORAGE);
		KINDS.put(UrbanBlocks.SHIPPING_CRATE, Kind.STORAGE);
		KINDS.put(UrbanBlocks.OFFICE_CHAIR, Kind.SEAT);
		KINDS.put(UrbanBlocks.PARK_BENCH, Kind.SEAT);
		KINDS.put(UrbanBlocks.AIRPORT_SEATS, Kind.SEAT);
		KINDS.put(UrbanBlocks.WHEELCHAIR, Kind.SEAT);
		KINDS.put(UrbanBlocks.MEDICAL_CABINET, Kind.MEDICAL);
		KINDS.put(UrbanBlocks.VENDING_MACHINE, Kind.VENDING);
		KINDS.put(UrbanBlocks.SERVER_RACK, Kind.STATUS);
		for (Block b : new Block[] {UrbanBlocks.FUME_HOOD, UrbanBlocks.SPECIMEN_TANK, UrbanBlocks.RTG,
				UrbanBlocks.CRYO_POD, UrbanBlocks.IV_STAND, UrbanBlocks.OFFICE_DESK, UrbanBlocks.LAB_BENCH,
				UrbanBlocks.DEPARTURE_BOARD, ModBlocks.STATION_RADIATOR, ModBlocks.TOXIC_BARREL, ModBlocks.LANDER_ENGINE,
				UrbanBlocks.CRANE_HOOK, ModBlocks.ANTENNA_DISH}) {
			KINDS.put(b, Kind.INFO);
		}
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (hand != net.minecraft.world.InteractionHand.MAIN_HAND || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			Kind kind = KINDS.get(state.getBlock());
			if (kind == null) {
				return InteractionResult.PASS;
			}
			ItemStack held = player.getMainHandItem();
			// Sneaking with something in hand places it as usual (a block on a crate, say).
			if (player.isSecondaryUseActive() && !held.isEmpty()) {
				return InteractionResult.PASS;
			}
			// Info pieces only answer an empty hand (items in hand keep their own uses: the lab bench studies them).
			if (kind == Kind.INFO && !held.isEmpty()) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
				return use(server, pos, state, sp, kind) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
			}
			return InteractionResult.SUCCESS;
		});
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, entity) -> {
			if (level instanceof ServerLevel server && KINDS.get(state.getBlock()) == Kind.STORAGE) {
				Stores stores = Stores.get(server);
				List<ItemStack> items = stores.items.remove(key(server, pos));
				if (items != null) {
					stores.setDirty();
					for (ItemStack stack : items) {
						Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
					}
				}
			}
		});
	}

	static boolean use(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player, Kind kind) {
		String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
		long now = level.getGameTime();
		switch (kind) {
			case STORAGE -> {
				openStore(level, pos, state, player);
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/storage");
			}
			case SEAT -> {
				return sit(level, pos, state, player);
			}
			case REST -> rest(level, pos, player, id, now);
			case MEDICAL -> medical(level, pos, player, now);
			case VENDING -> vend(level, pos, player, now);
			case STATUS -> {
				if (level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP)) {
					hu.kriwdi.intersolarsystem.spaceport.Spaceports.cabinet(level, pos, player, ItemStack.EMPTY,
							hu.kriwdi.intersolarsystem.spaceport.Facility.CONTROL);
				} else {
					player.sendSystemMessage(Component.translatable("furniture.intersolarsystem.server_rack.offline"));
				}
			}
			case INFO -> player.sendSystemMessage(Component.translatable("furniture.intersolarsystem." + id));
		}
		return true;
	}

	// ---------------------------------------------------------------- storage
	static String key(ServerLevel level, BlockPos pos) {
		return level.dimension().identifier() + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
	}

	private static void openStore(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
		Stores stores = Stores.get(level);
		String key = key(level, pos);
		SimpleContainer[] holder = new SimpleContainer[1];
		Runnable write = () -> {
			SimpleContainer box = holder[0];
			List<ItemStack> now = new ArrayList<>();
			boolean any = false;
			for (int i = 0; i < box.getContainerSize(); i++) {
				now.add(box.getItem(i).copy());
				any |= !box.getItem(i).isEmpty();
			}
			if (any) {
				stores.items.put(key, now);
			} else {
				stores.items.remove(key);
			}
			stores.setDirty();
		};
		SimpleContainer box = new SimpleContainer(27) {
			@Override
			public void setChanged() {
				super.setChanged();
				write.run();
			}
		};
		holder[0] = box;
		List<ItemStack> saved = stores.items.getOrDefault(key, List.of());
		for (int i = 0; i < saved.size() && i < 27; i++) {
			box.setItem(i, saved.get(i).copy());
		}
		level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.5F, 1.4F);
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> ChestMenu.threeRows(id, inv, box),
				state.getBlock().getName()));
	}

	/** What is kept in the furniture: 27 stacks per block, by dimension and position. */
	public static final class Stores extends SavedData {
		static final Codec<Stores> CODEC = Codec.unboundedMap(Codec.STRING, ItemStack.OPTIONAL_CODEC.listOf())
				.xmap(map -> {
					Stores s = new Stores();
					map.forEach((k, v) -> s.items.put(k, new ArrayList<>(v)));
					return s;
				}, s -> Map.copyOf(s.items));
		static final SavedDataType<Stores> TYPE = new SavedDataType<>(ModIds.id("furniture_stores"), Stores::new,
				CODEC, null);

		final Map<String, List<ItemStack>> items = new HashMap<>();

		static Stores get(ServerLevel any) {
			return any.getServer().getDataStorage().computeIfAbsent(TYPE);
		}

		public int count() {
			return items.size();
		}
	}

	// ---------------------------------------------------------------- seats, beds, medicine, snacks
	private static boolean sit(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
		if (player.isPassenger() || !level.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty()) {
			return false;
		}
		SeatEntity seat = new SeatEntity(ModEntities.SEAT, level);
		float yaw = state.hasProperty(ShipFacingBlock.FACING) ? state.getValue(ShipFacingBlock.FACING).toYRot()
				: player.getYRot();
		seat.snapTo(pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, yaw, 0.0F);
		level.addFreshEntity(seat);
		if (!player.startRiding(seat, true, true)) {
			seat.discard();
			return false;
		}
		hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/sit");
		player.setYRot(yaw);
		player.setYHeadRot(yaw);
		return true;
	}

	private static void rest(ServerLevel level, BlockPos pos, ServerPlayer player, String id, long now) {
		Long last = REST_USED.get(player.getUUID());
		if (last != null && now - last < REST_COOLDOWN) {
			player.sendSystemMessage(Component.translatable("furniture.intersolarsystem.rest.again",
					(REST_COOLDOWN - (now - last)) / 20 + 1));
			return;
		}
		REST_USED.put(player.getUUID(), now);
		boolean hospital = id.equals("hospital_bed");
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, hospital ? 300 : 200, hospital ? 1 : 0));
		level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.7F, 0.8F);
		player.sendSystemMessage(Component.translatable("furniture.intersolarsystem.rest." + (hospital ? "hospital" : "bunk"))
				.withStyle(ChatFormatting.AQUA));
	}

	private static void medical(ServerLevel level, BlockPos pos, ServerPlayer player, long now) {
		Long last = MEDICAL_USED.get(player.getUUID());
		if (last != null && now - last < MEDICAL_COOLDOWN) {
			player.sendSystemMessage(Component.translatable("furniture.intersolarsystem.medical.empty",
					(MEDICAL_COOLDOWN - (now - last)) / 1200 + 1).withStyle(ChatFormatting.GOLD));
			return;
		}
		MEDICAL_USED.put(player.getUUID(), now);
		player.heal(8.0F);
		player.removeEffect(MobEffects.POISON);
		player.removeEffect(MobEffects.NAUSEA);
		player.removeEffect(MobEffects.HUNGER);
		boolean treated = hu.kriwdi.intersolarsystem.body.Body.treat(player, false);
		level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 0.8F, 1.2F);
		player.sendSystemMessage(Component.translatable(treated ? "furniture.intersolarsystem.medical.treated"
				: "furniture.intersolarsystem.medical.patched").withStyle(ChatFormatting.GREEN));
	}

	/** Made on use: item stacks cannot exist before the registries are bound. */
	private static ItemStack snack(int i) {
		return switch (i) {
			case 0 -> new ItemStack(Items.BREAD);
			case 1 -> new ItemStack(Items.COOKIE, 3);
			case 2 -> new ItemStack(Items.DRIED_KELP, 4);
			case 3 -> new ItemStack(Items.APPLE, 2);
			case 4 -> new ItemStack(Items.BAKED_POTATO, 2);
			default -> new ItemStack(Items.PUMPKIN_PIE);
		};
	}

	private static void vend(ServerLevel level, BlockPos pos, ServerPlayer player, long now) {
		Long last = VENDING_USED.get(player.getUUID());
		if (last != null && now - last < VENDING_COOLDOWN) {
			player.sendSystemMessage(Component.translatable("furniture.intersolarsystem.vending.empty",
					(VENDING_COOLDOWN - (now - last)) / 1200 + 1));
			return;
		}
		VENDING_USED.put(player.getUUID(), now);
		ItemStack snack = snack(level.getRandom().nextInt(6));
		if (!player.getInventory().add(snack.copy())) {
			player.spawnAtLocation(level, snack);
		}
		level.playSound(null, pos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 0.8F, 1.1F);
		player.sendSystemMessage(Component.translatable("furniture.intersolarsystem.vending.out", snack.getHoverName()));
	}

	/** Smoke test: forgets the cooldowns of a test player. */
	public static void forget(Player player) {
		MEDICAL_USED.remove(player.getUUID());
		VENDING_USED.remove(player.getUUID());
		REST_USED.remove(player.getUUID());
	}

	/** Smoke test: what a store holds (empty list: nothing). */
	public static List<ItemStack> stored(ServerLevel level, BlockPos pos) {
		return Stores.get(level).items.getOrDefault(key(level, pos), List.of());
	}

	static boolean isLevel(Level level) {
		return level instanceof ServerLevel;
	}
}
