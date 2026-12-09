package hu.kriwdi.intersolarsystem.gear;

import java.util.ArrayList;
import java.util.List;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** The codex and the backpack slot. */
public final class GearPayloads {
	private GearPayloads() {
	}

	/** Client -> server: open the codex (0) or the backpack in the backpack slot (1). */
	public record Open(int which) implements CustomPacketPayload {
		public static final Type<Open> TYPE = new Type<>(ModIds.id("gear_open"));
		public static final StreamCodec<ByteBuf, Open> CODEC = ByteBufCodecs.VAR_INT.map(Open::new, Open::which);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * One codex entry. {@code state}: 0 unknown, 1 discovered, 2 researched. The rest is filled only when researched:
	 * what it is made from, what it goes into, what it smelts into (item ids), and facts already worded.
	 */
	public record Entry(String key, int state, List<String> madeFrom, List<String> usedIn, String smelt,
			List<Component> facts) {
		static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC = StreamCodec.of((buf, e) -> {
			ByteBufCodecs.STRING_UTF8.encode(buf, e.key());
			ByteBufCodecs.VAR_INT.encode(buf, e.state());
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(16)).encode(buf, e.madeFrom());
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(24)).encode(buf, e.usedIn());
			ByteBufCodecs.STRING_UTF8.encode(buf, e.smelt());
			ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(12)).encode(buf, e.facts());
		}, buf -> new Entry(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
				ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(16)).decode(buf),
				ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(24)).decode(buf),
				ByteBufCodecs.STRING_UTF8.decode(buf),
				ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(12)).decode(buf)));
	}

	/** Server -> client: the whole codex, to show. */
	public record Codex(List<Entry> entries) implements CustomPacketPayload {
		public static final Type<Codex> TYPE = new Type<>(ModIds.id("codex"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Codex> CODEC = Entry.CODEC
				.apply(ByteBufCodecs.list(2048)).map(list -> new Codex(new ArrayList<>(list)), Codex::entries);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
