package hu.kriwdi.intersolarsystem.spaceport;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.LevelData;

import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * What the furniture aboard does (the mothership and the small ship's interior; elsewhere it is the dead furniture of
 * the ruins): a bunk is where you wake up, the infirmary heals, the galley's vending machine hands out rations, a
 * locker is your own (the ender chest's contents, wherever you open one), and the deck directory says where
 * everything is.
 */
public final class MothershipServices {
	/** The hospital bed: once every five minutes; the medical cabinet once a minute. */
	private static final long BED_COOLDOWN = 6000L;
	private static final long CABINET_COOLDOWN = 1200L;
	private static final Map<String, Long> USED = new HashMap<>();

	/** The cooldowns run on game time: a world opened next in the same game starts with none. */
	public static void reset() {
		USED.clear();
	}

	private MothershipServices() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (player.isSpectator() || player.isShiftKeyDown() || !aboard(level)
					|| !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel server)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			Block block = level.getBlockState(pos).getBlock();
			if (block == UrbanBlocks.HOSPITAL_BED) {
				// Treated first, then the bed itself goes on: you lie down in it.
				heal(server, sp, pos, true);
				return InteractionResult.PASS;
			} else if (block == UrbanBlocks.MEDICAL_CABINET) {
				heal(server, sp, pos, false);
			} else if (block == UrbanBlocks.VENDING_MACHINE) {
				vend(server, sp, pos);
			} else if (block == UrbanBlocks.LOCKER) {
				locker(sp);
			} else if (block == UrbanBlocks.DEPARTURE_BOARD && level.dimension().equals(ShipDimensions.MOTHERSHIP)) {
				directory(server, sp);
			} else {
				return InteractionResult.PASS;
			}
			return InteractionResult.SUCCESS;
		});
	}

	static boolean aboard(Level level) {
		return level.dimension().equals(ShipDimensions.MOTHERSHIP) || level.dimension().equals(ShipDimensions.INTERIOR);
	}

	/** Remembers the place beside the bunk as where the player wakes up after dying. */
	private static void bunk(ServerPlayer player, BlockPos pos) {
		BlockPos stand = player.blockPosition();
		player.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(player.level().dimension(),
				stand, player.getYRot(), 0.0F), true), false);
		player.level().playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
		player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.service.bunk")
				.withStyle(ChatFormatting.AQUA));
	}

	private static boolean ready(ServerLevel level, ServerPlayer player, String what, long cooldown) {
		long now = level.getGameTime();
		String key = player.getUUID() + what;
		long last = USED.getOrDefault(key, Long.MIN_VALUE / 2);
		if (now - last < cooldown) {
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.service.wait",
					Math.max(1, (cooldown - (now - last)) / 20)));
			return false;
		}
		USED.put(key, now);
		return true;
	}

	/** The hospital bed: full health, no poison or wither; the cabinet: a dressing (+6 health) and no poison. */
	private static void heal(ServerLevel level, ServerPlayer player, BlockPos pos, boolean bed) {
		hu.kriwdi.intersolarsystem.body.BodyState body = hu.kriwdi.intersolarsystem.body.Body.get(player);
		boolean bodyNeeds = body.fracture() > 0 && !body.splinted() || Math.abs(body.temp() - 37.0F) > 0.5F
				|| bed && (body.dose() > 50.0F || body.zeroG() > 0 || body.fracture() > 0);
		if (!bodyNeeds && player.getHealth() >= player.getMaxHealth() && player.getActiveEffects().stream()
				.noneMatch(e -> !e.getEffect().value().isBeneficial())) {
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.service.healthy"));
			return;
		}
		if (!ready(level, player, bed ? "bed" : "cabinet", bed ? BED_COOLDOWN : CABINET_COOLDOWN)) {
			return;
		}
		if (hu.kriwdi.intersolarsystem.body.Body.treat(player, bed)) {
			player.sendSystemMessage(Component.translatable(bed ? "body.intersolarsystem.treated.bed"
					: "body.intersolarsystem.treated.cabinet").withStyle(ChatFormatting.AQUA));
		}
		player.heal(bed ? player.getMaxHealth() : 6.0F);
		if (bed) {
			player.getActiveEffects().stream().filter(e -> !e.getEffect().value().isBeneficial())
					.map(e -> e.getEffect()).toList().forEach(player::removeEffect);
		} else {
			player.removeEffect(net.minecraft.world.effect.MobEffects.POISON);
		}
		level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.7F, 1.4F);
		player.sendOverlayMessage(Component.translatable(bed ? "mothership.intersolarsystem.service.healed"
				: "mothership.intersolarsystem.service.dressed").withStyle(ChatFormatting.GREEN));
	}

	/** Two rations a day (bread and a baked potato), per crew member. */
	private static void vend(ServerLevel level, ServerPlayer player, BlockPos pos) {
		long day = level.getServer().overworld().getGameTime() / 24000L;
		String key = player.getUUID() + "vend";
		if (USED.getOrDefault(key, -1L) == day) {
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.service.vend_empty"));
			return;
		}
		USED.put(key, day);
		for (ItemStack stack : new ItemStack[] {new ItemStack(Items.BREAD, 2), new ItemStack(Items.BAKED_POTATO, 2)}) {
			if (!player.getInventory().add(stack)) {
				player.spawnAtLocation((ServerLevel) player.level(), stack);
			}
		}
		level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 0.8F);
		player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.service.vend")
				.withStyle(ChatFormatting.GREEN));
	}

	/** Your own locker: the same contents as an ender chest. */
	private static void locker(ServerPlayer player) {
		player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory,
				player.getEnderChestInventory()), Component.translatable("mothership.intersolarsystem.service.locker")));
		player.level().playSound(null, player.blockPosition(), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.6F, 1.2F);
	}

	// ---------------------------------------------------------------- the deck directory
	private static final String[] SECTORS = {"bridge", "quarters", "observatory", "gateway", "hydroponics", "power",
			"life_support", "reactor", "shelter", "hangar", "laboratory", "cargo"};
	/** The module that fills a sector, by sector (null: a section of the base wheel). */
	private static final SpaceCrane.Module[] MODULES = {null, null, SpaceCrane.Module.DOME, null, null,
			SpaceCrane.Module.WING, null, null, SpaceCrane.Module.SHIELDING, null, null, SpaceCrane.Module.TANKS};

	/** The sector a position is in (-1 in the hub and the spokes). */
	static int sectorOf(BlockPos pos) {
		BlockPos centre = Mothership.template(235, 36, 64);
		double dx = pos.getX() - centre.getX();
		double dz = pos.getZ() - centre.getZ();
		if (Math.hypot(dx, dz) < 45.5) {
			return -1;
		}
		double angle = (Math.toDegrees(Math.atan2(dz, dx)) + 360.0) % 360.0;
		return (int) (((angle + 15.0) % 360.0) / 30.0);
	}

	public static void directory(ServerLevel level, ServerPlayer player) {
		int here = sectorOf(player.blockPosition());
		var built = SpaceCrane.get(level.getServer()).built();
		ConsolePanel panel = ConsolePanel.of(Component.translatable("mothership.intersolarsystem.directory.title"))
				.sub(Component.translatable("mothership.intersolarsystem.directory.here", here < 0
						? Component.translatable("sign.intersolarsystem.deck.hub")
						: Component.translatable("sign.intersolarsystem.deck." + SECTORS[here])))
				.line(ConsolePanel.Tone.GOOD, Component.translatable("mothership.intersolarsystem.directory.bridge_way"))
				.header(Component.translatable("mothership.intersolarsystem.directory.ring"));
		for (int k = 0; k < SECTORS.length; k++) {
			double a = Math.toRadians(30.0 * k);
			Component dir = Component.translatable("research_ship.intersolarsystem.dir."
					+ ResearchShip.compass((int) Math.round(Math.cos(a) * 100), (int) Math.round(Math.sin(a) * 100)));
			Component line = Component.translatable("mothership.intersolarsystem.directory.sector",
					Component.translatable("sign.intersolarsystem.deck." + SECTORS[k]), dir,
					Component.translatable("mothership.intersolarsystem.directory.has." + SECTORS[k]));
			if (MODULES[k] != null && !built.contains(MODULES[k])) {
				panel.line(ConsolePanel.Tone.HINT, line.copy().append(Component.translatable(
						"mothership.intersolarsystem.directory.not_built")));
			} else {
				panel.check(k == here, line);
			}
		}
		panel.header(Component.translatable("mothership.intersolarsystem.directory.hub"))
				.text(Component.translatable("mothership.intersolarsystem.directory.hub_decks"))
				.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** Forgets the cooldowns of a player who left (the map would only grow). */
	public static void forget(UUID player) {
		USED.keySet().removeIf(k -> k.startsWith(player.toString()));
	}
}
