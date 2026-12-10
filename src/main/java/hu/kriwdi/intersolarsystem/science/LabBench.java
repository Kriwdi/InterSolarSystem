package hu.kriwdi.intersolarsystem.science;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.gear.Codex;
import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipLife;

/**
 * The lab bench's two experiments. A sample from another world (a biosample, a crystal, an ore, an ice) is not learnt by
 * looking: it goes into the spectrograph, and the codex entry is written when its spectrum is matched (the lines in
 * the ship's log). Singing crystal shards, three at a time, go into the growth cell: hold the cell's temperature in a
 * narrowing band while the melt cools and a resonator crystal grows, the heart of the ship's sonic deterrent. A poor
 * run cracks it; a ruined one loses the shards. Aboard a ship the lab runs on its power share: more power, a cleaner
 * spectrum, a steadier cell.
 */
public final class LabBench {
	/** Samples that need the spectrograph (their codex entry is the analysis). */
	public static final Set<String> SAMPLES = Set.of("biosample", "reef_polyp", "singing_crystal_shard",
			"solar_plasma_crystal", "tholin_resin", "flare_crystal", "cryo_pearl_ice", "nickel_iron_ore", "sulfur_crust",
			"europa_salt", "graviton_chip", "amorphous_ice", "primordial_ice", "living_soil");
	public static final int SHARDS_PER_CRYSTAL = 3;

	private LabBench() {
	}

	public static boolean isSample(ItemStack stack) {
		var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
		return key.getNamespace().equals("intersolarsystem") && SAMPLES.contains(key.getPath());
	}

	/** 0..3: the lab's power aboard a ship; a station's bench on a planet runs at 1. */
	static int labShare(ServerPlayer player) {
		var dim = player.level().dimension();
		if (dim.equals(ShipDimensions.INTERIOR) || dim.equals(ShipDimensions.MOTHERSHIP)) {
			return (int) Math.round(ShipLife.labFactor(player.level().getServer()) * 3);
		}
		return 1;
	}

	/** The bench used with this in hand: starts an experiment and returns true, or false to let the bench study it. */
	public static boolean use(ServerPlayer player, ItemStack held) {
		if (Minigames.playing(player)) {
			return true;
		}
		String path = BuiltInRegistries.ITEM.getKey(held.getItem()).getPath();
		boolean known = Codex.of(player).researched("item:intersolarsystem:" + path);
		if (held.is(ModItems.SINGING_CRYSTAL_SHARD) && known) {
			if (held.getCount() < SHARDS_PER_CRYSTAL) {
				player.sendOverlayMessage(Component.translatable("lab.intersolarsystem.need_shards", SHARDS_PER_CRYSTAL));
				return true;
			}
			grow(player);
			return true;
		}
		if (!isSample(held)) {
			return false;
		}
		if (known) {
			player.sendOverlayMessage(Component.translatable("lab.intersolarsystem.known"));
			return true;
		}
		analyse(player, path);
		return true;
	}

	static void analyse(ServerPlayer player, String path) {
		long seed = player.getRandom().nextLong();
		int share = labShare(player);
		int seconds = SpectrumRules.BASE_SECONDS + 15 * share;
		player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.4F, 1.8F);
		Minigames.open(player, "spectrum", seed, List.of(SpectrumRules.composition(path), share, seconds, path.hashCode()),
				(p, s, args, values) -> finishSpectrum(p, s, path, args, values));
	}

	static void finishSpectrum(ServerPlayer player, long seed, String path, List<Integer> args, List<Integer> values) {
		int mask = values.isEmpty() ? -1 : values.get(0);
		int shift = values.size() < 2 ? 9999 : values.get(1);
		int truth = SpectrumRules.composition(path);
		int grade = SpectrumRules.grade(mask, shift, truth, SpectrumRules.shift(seed));
		MinecraftServer server = player.level().getServer();
		if (grade == 0) {
			player.sendSystemMessage(Component.translatable("lab.intersolarsystem.spectrum_fail").withStyle(ChatFormatting.RED));
			return;
		}
		String key = "item:intersolarsystem:" + path;
		Codex.research(player, key);
		List<String> symbols = new ArrayList<>();
		for (int i = 0; i < SpectrumRules.ELEMENTS.length; i++) {
			if ((truth & 1 << i) != 0) {
				symbols.add(SpectrumRules.ELEMENTS[i].symbol());
			}
		}
		String elements = String.join(" ", symbols);
		ShipLog.record(server, "lab", "@item.intersolarsystem." + path, elements);
		player.sendSystemMessage(Component.translatable(grade == 2 ? "lab.intersolarsystem.spectrum_exact"
				: "lab.intersolarsystem.spectrum_rough", Codex.name(key), elements).withStyle(ChatFormatting.AQUA));
		xp(player, grade == 2 ? 30 : 12);
		if ((truth & 1 << SpectrumRules.VAEL) != 0) {
			player.sendSystemMessage(Component.translatable("lab.intersolarsystem.vael_element").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
	}

	static void grow(ServerPlayer player) {
		long seed = player.getRandom().nextLong();
		int share = labShare(player);
		Minigames.open(player, "crystal", seed, List.of(share), LabBench::finishGrowth);
	}

	static void finishGrowth(ServerPlayer player, long seed, List<Integer> args, List<Integer> values) {
		int sent = values.isEmpty() ? 0 : values.get(0);
		if (sent < 0) {
			player.sendOverlayMessage(Component.translatable("lab.intersolarsystem.crystal_cancelled"));
			return;
		}
		int quality = Math.clamp(sent, 0, 100);
		int shards = countShards(player);
		if (shards < SHARDS_PER_CRYSTAL) {
			return;
		}
		take(player, SHARDS_PER_CRYSTAL);
		ChatFormatting tone;
		String key;
		if (quality >= CrystalRules.GOOD) {
			give(player, new ItemStack(ModItems.RESONATOR_CRYSTAL));
			key = "lab.intersolarsystem.crystal_good";
			tone = ChatFormatting.GREEN;
			xp(player, 25);
			ShipLog.record(player.level().getServer(), "crystal", String.valueOf(quality));
		} else if (quality >= CrystalRules.CRACKED) {
			give(player, new ItemStack(ModItems.SINGING_CRYSTAL_SHARD, 1));
			key = "lab.intersolarsystem.crystal_cracked";
			tone = ChatFormatting.YELLOW;
		} else {
			key = "lab.intersolarsystem.crystal_ruined";
			tone = ChatFormatting.RED;
		}
		player.sendSystemMessage(Component.translatable(key, quality).withStyle(tone));
	}

	private static int countShards(ServerPlayer player) {
		int n = 0;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack s = player.getInventory().getItem(i);
			if (s.is(ModItems.SINGING_CRYSTAL_SHARD)) {
				n += s.getCount();
			}
		}
		return n;
	}

	private static void take(ServerPlayer player, int count) {
		for (int i = 0; i < player.getInventory().getContainerSize() && count > 0; i++) {
			ItemStack s = player.getInventory().getItem(i);
			if (s.is(ModItems.SINGING_CRYSTAL_SHARD)) {
				int t = Math.min(count, s.getCount());
				s.shrink(t);
				count -= t;
			}
		}
	}

	static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player.level(), player.getX(),
					player.getY() + 0.5, player.getZ(), stack));
		}
	}

	static void xp(ServerPlayer player, int amount) {
		ExperienceOrb.award((net.minecraft.server.level.ServerLevel) player.level(), player.position(), amount);
	}
}
