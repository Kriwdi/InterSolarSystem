package hu.kriwdi.intersolarsystem.ship;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

import hu.kriwdi.intersolarsystem.body.Body;
import hu.kriwdi.intersolarsystem.body.BodyState;
import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.Minigames;

/**
 * The treadmill (harnessed, so it works weightless) and the resistance rig: a workout played as a rhythm (stride with
 * the belt, pull on the beat). A good session protects against weightlessness for up to half an hour and works some
 * of it out; a poor one barely helps. Hard work costs food, and the body needs a rest between sessions.
 */
public final class Exercise {
	public static final int TREADMILL = 0;
	public static final int RIG = 1;
	public static final int REST_TICKS = 2400;
	private static final Map<UUID, Long> LAST = new HashMap<>();

	private Exercise() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			var state = level.getBlockState(hit.getBlockPos());
			int kind = state.is(ModBlocks.TREADMILL) ? TREADMILL : state.is(ModBlocks.EXERCISE_RIG) ? RIG : -1;
			if (kind < 0) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer sp) {
				start(sp, kind);
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Seconds of protection and of weightless time worked off for a session of {@code quality} (0..100). */
	public static int[] effect(int quality) {
		int q = Math.clamp(quality, 0, 100);
		return new int[] {q < 20 ? 0 : 300 + q * 15, q * 4};
	}

	static void start(ServerPlayer player, int kind) {
		if (Minigames.playing(player) || Hibernation.asleep(player)) {
			return;
		}
		long now = player.level().getServer().overworld().getGameTime();
		Long last = LAST.get(player.getUUID());
		if (last != null && now - last < REST_TICKS) {
			player.sendOverlayMessage(Component.translatable("exercise.intersolarsystem.rest", (REST_TICKS - (now - last)) / 20)
					.withStyle(ChatFormatting.GOLD));
			return;
		}
		if (player.getFoodData().getFoodLevel() < 4) {
			player.sendOverlayMessage(Component.translatable("exercise.intersolarsystem.hungry").withStyle(ChatFormatting.RED));
			return;
		}
		BodyState s = Body.get(player);
		Minigames.open(player, "workout", ((ServerLevel) player.level()).getRandom().nextLong(),
				List.of(kind, s.deconditioning()), (p, seed, args, values) -> finish(p, args.get(0), values));
	}

	static void finish(ServerPlayer player, int kind, List<Integer> values) {
		int quality = values.isEmpty() ? -1 : values.get(0);
		if (quality < 0) {
			return;
		}
		LAST.put(player.getUUID(), player.level().getServer().overworld().getGameTime());
		int[] e = effect(quality);
		player.causeFoodExhaustion(8.0F + quality / 8.0F);
		if (e[0] == 0) {
			player.sendSystemMessage(Component.translatable("exercise.intersolarsystem.poor", quality)
					.withStyle(ChatFormatting.GRAY));
			return;
		}
		Body.exercise(player, e[0], e[1]);
		player.sendSystemMessage(Component.translatable("exercise.intersolarsystem.done." + kind, quality, e[0] / 60)
				.withStyle(ChatFormatting.GREEN));
		if (quality >= 85) {
			player.giveExperiencePoints(4);
		}
	}
}
