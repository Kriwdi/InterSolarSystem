package hu.kriwdi.intersolarsystem.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * The screens that are played rather than read: the gravity-assist flyby, the lab's spectrum bench, the telescope,
 * the vent drone, the arcade cartridges. The server opens one with a kind, a seed and a few numbers; the client plays
 * it and answers with a few numbers; the server's handler decides what that is worth (once: the token must match the
 * game last opened to that player).
 */
public final class Minigames {
	/** What the server does with a finished game: {@code values} as the client sent them (check them!). */
	@FunctionalInterface
	public interface Handler {
		void finish(ServerPlayer player, long seed, List<Integer> args, List<Integer> values);
	}

	/** Server -> client: play {@code kind}. */
	public record Open(String kind, int token, long seed, List<Integer> args) implements CustomPacketPayload {
		public static final Type<Open> TYPE = new Type<>(ModIds.id("minigame_open"));
		public static final StreamCodec<ByteBuf, Open> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8,
				Open::kind, ByteBufCodecs.VAR_INT, Open::token, ByteBufCodecs.VAR_LONG, Open::seed,
				ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), Open::args, Open::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public int arg(int i, int fallback) {
			return i < args.size() ? args.get(i) : fallback;
		}
	}

	/** Client -> server: the game {@code token} ended with these numbers. */
	public record Result(int token, List<Integer> values) implements CustomPacketPayload {
		public static final Type<Result> TYPE = new Type<>(ModIds.id("minigame_result"));
		public static final StreamCodec<ByteBuf, Result> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT,
				Result::token, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), Result::values, Result::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private record Pending(int token, long seed, List<Integer> args, Handler handler) {
	}

	private static final Map<UUID, Pending> PENDING = new HashMap<>();
	private static int nextToken = 1;

	private Minigames() {
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(Open.TYPE, Open.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Result.TYPE, Result.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Result.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> finish(player, payload));
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PENDING.remove(handler.getPlayer().getUUID()));
	}

	public static void open(ServerPlayer player, String kind, long seed, List<Integer> args, Handler handler) {
		int token = nextToken++;
		PENDING.put(player.getUUID(), new Pending(token, seed, List.copyOf(args), handler));
		ServerPlayNetworking.send(player, new Open(kind, token, seed, List.copyOf(args)));
	}

	/** Whether the player has a game open (waiting for its answer). */
	public static boolean playing(ServerPlayer player) {
		return PENDING.containsKey(player.getUUID());
	}

	private static void finish(ServerPlayer player, Result result) {
		Pending pending = PENDING.get(player.getUUID());
		if (pending == null || pending.token() != result.token()) {
			return;
		}
		PENDING.remove(player.getUUID());
		pending.handler().finish(player, pending.seed(), pending.args(), result.values());
	}

	/** Runs a game's handler as if the client had answered (smoke test). */
	public static void finishForTest(ServerPlayer player, List<Integer> values) {
		Pending pending = PENDING.remove(player.getUUID());
		if (pending != null) {
			pending.handler().finish(player, pending.seed(), pending.args(), values);
		}
	}
}
