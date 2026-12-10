package hu.kriwdi.intersolarsystem.spaceport;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.science.VentRules;

/**
 * Crawlers in the ducts: the helm will not answer until they are cleared, and only the vent drone gets in there. With
 * the drone in hand, the helm opens the duct panel and the drone goes in (first person, science.VentRules): shoot every
 * crawler, come back out of the panel. A lost run costs the drone a part of its durability.
 */
public final class VentDrone {
	private VentDrone() {
	}

	static void launch(ServerLevel level, ServerPlayer player, Mothership m) {
		if (Minigames.playing(player)) {
			return;
		}
		ItemStack held = player.getMainHandItem();
		if (!held.is(ModItems.VENT_DRONE)) {
			player.sendOverlayMessage(Component.translatable("voyage.intersolarsystem.need_drone").withStyle(ChatFormatting.RED));
			return;
		}
		MinecraftServer server = level.getServer();
		long now = server.overworld().getGameTime();
		int region = VoyageEvents.Region.at(VoyageEvents.au(m.location(), m.target().isEmpty() ? m.location() : m.target(),
				Math.max(0, m.progress(now)))).ordinal();
		long seed = level.getRandom().nextLong();
		level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.8F);
		Minigames.open(player, "vent_drone", seed, List.of(region, VentRules.crawlers(seed, region)),
				(p, s, args, values) -> finish(p, s, args.get(0), values));
	}

	static void finish(ServerPlayer player, long seed, int region, List<Integer> values) {
		int killed = values.isEmpty() ? 0 : values.get(0);
		boolean out = values.size() > 1 && values.get(1) == 1;
		int armour = values.size() > 2 ? values.get(2) : 0;
		MinecraftServer server = player.level().getServer();
		Mothership m = Mothership.get(server);
		if (VentRules.cleared(seed, region, killed, out, armour)) {
			m.clearFault(server);
			ShipLog.record(server, "vents_cleared", String.valueOf(killed));
			net.minecraft.world.entity.ExperienceOrb.award((ServerLevel) player.level(), player.position(), 10 + 4 * killed);
			player.sendSystemMessage(Component.translatable("voyage.intersolarsystem.vents_cleared", killed)
					.withStyle(ChatFormatting.GREEN));
			return;
		}
		ItemStack drone = player.getMainHandItem().is(ModItems.VENT_DRONE) ? player.getMainHandItem() : ItemStack.EMPTY;
		if (!drone.isEmpty() && (armour <= 0 || !out)) {
			drone.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
		}
		player.sendSystemMessage(Component.translatable(armour <= 0 ? "voyage.intersolarsystem.drone_lost"
				: "voyage.intersolarsystem.drone_back", killed, VentRules.crawlers(seed, region)).withStyle(ChatFormatting.RED));
	}
}
