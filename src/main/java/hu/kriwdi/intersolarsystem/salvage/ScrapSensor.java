package hu.kriwdi.intersolarsystem.salvage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.survey.Scanner;

/**
 * The scrap sensor: the first finder one has on the dead Earth. A click listens for the nearest ruin the mod puts
 * down (bunkers, wrecks, colonies, labs...) and points the compass strip at it. Standing in one, it names that one and
 * points on to the next of another kind. It hears to about 640 blocks; it has 64 uses and a battery cell recharges it.
 */
public class ScrapSensor extends Item {
	/** How far it listens, in chunks. */
	public static final int REACH = 40;
	/** Closer than this, one is already there. */
	static final int HERE = 40;
	public static final int COOLDOWN = 100;

	public ScrapSensor(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(player instanceof ServerPlayer sp)) {
			return InteractionResult.SUCCESS;
		}
		if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
			sp.sendOverlayMessage(Component.translatable("sensor.intersolarsystem.flat").withStyle(ChatFormatting.RED));
			return InteractionResult.FAIL;
		}
		sp.getCooldowns().addCooldown(stack, COOLDOWN);
		stack.hurtAndBreak(1, sp, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		sense(sp);
		return InteractionResult.SUCCESS;
	}

	/** The ruins it can hear: every structure of the mod (not the jigsaw layouts). */
	static List<Holder<Structure>> ruins(ServerLevel level) {
		List<Holder<Structure>> all = new ArrayList<>();
		level.registryAccess().lookupOrThrow(Registries.STRUCTURE).listElements()
				.filter(h -> h.key().identifier().getNamespace().equals(ModIds.MOD_ID))
				.filter(h -> !h.key().identifier().getPath().endsWith("_layout"))
				.forEach(all::add);
		return all;
	}

	/** The nearest ruin of the given kinds, or null. */
	static Found nearest(ServerLevel level, BlockPos from, List<Holder<Structure>> kinds) {
		if (kinds.isEmpty()) {
			return null;
		}
		var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(kinds), from,
				REACH, false);
		return hit == null ? null : new Found(hit.getFirst(), hit.getSecond());
	}

	record Found(BlockPos pos, Holder<Structure> kind) {
		String id() {
			return kind.unwrapKey().map(k -> k.identifier().getPath()).orElse("ruin");
		}

		Component name() {
			return Component.translatable("ruin.intersolarsystem." + id());
		}
	}

	public static void sense(ServerPlayer player) {
		ServerLevel level = player.level();
		BlockPos from = player.blockPosition();
		level.playSound(null, from, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.6F, 0.7F);
		List<Holder<Structure>> kinds = ruins(level);
		Found first = nearest(level, from, kinds);
		if (first != null && flat(first.pos(), from) < HERE) {
			player.sendSystemMessage(Component.translatable("sensor.intersolarsystem.here", first.name())
					.withStyle(ChatFormatting.GRAY));
			List<Holder<Structure>> others = new ArrayList<>(kinds);
			others.remove(first.kind());
			first = nearest(level, from, others);
		}
		if (first == null) {
			player.sendSystemMessage(Component.translatable("sensor.intersolarsystem.nothing")
					.withStyle(ChatFormatting.GRAY));
			return;
		}
		BlockPos at = new BlockPos(first.pos().getX(), from.getY(), first.pos().getZ());
		int metres = (int) Math.round(flat(at, from));
		player.sendSystemMessage(Component.translatable("sensor.intersolarsystem.found", first.name(), metres,
				Scanner.point(from, at)).withStyle(ChatFormatting.GOLD));
		Scanner.track(player, at, false, 0xFFE0A040, first.name(), 20 * 120);
		level.playSound(null, from, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.6F, 1.4F);
	}

	static double flat(BlockPos a, BlockPos b) {
		double dx = a.getX() - b.getX();
		double dz = a.getZ() - b.getZ();
		return Math.sqrt(dx * dx + dz * dz);
	}

	/** Smoke test: from a spot, what it would point at (id, distance), or null. */
	public static String probe(ServerLevel level, BlockPos from) {
		Found f = nearest(level, from, ruins(level));
		return f == null ? null : f.id() + "@" + Math.round(flat(f.pos(), from));
	}
}
