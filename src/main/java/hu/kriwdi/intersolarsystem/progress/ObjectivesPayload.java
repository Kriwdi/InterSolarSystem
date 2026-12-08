package hu.kriwdi.intersolarsystem.progress;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** Server -> client: every objective's state ({@code initial}: the first list after joining, nothing to celebrate). */
public record ObjectivesPayload(List<Entry> entries, boolean initial) implements CustomPacketPayload {
	/** {@code state}: 0 not open yet, 1 open, 2 done. */
	public record Entry(String id, int track, String chapter, int state, int progress, int goal) {
	}

	public static final CustomPacketPayload.Type<ObjectivesPayload> TYPE = new CustomPacketPayload.Type<>(
			ModIds.id("objectives"));
	public static final StreamCodec<ByteBuf, ObjectivesPayload> CODEC = StreamCodec.of(
			(buf, p) -> {
				buf.writeBoolean(p.initial());
				VarInt.write(buf, p.entries().size());
				for (Entry e : p.entries()) {
					write(buf, e.id());
					VarInt.write(buf, e.track());
					write(buf, e.chapter());
					VarInt.write(buf, e.state());
					VarInt.write(buf, e.progress());
					VarInt.write(buf, e.goal());
				}
			},
			buf -> {
				boolean initial = buf.readBoolean();
				int n = Math.min(256, VarInt.read(buf));
				List<Entry> list = new ArrayList<>();
				for (int i = 0; i < n; i++) {
					list.add(new Entry(read(buf), VarInt.read(buf), read(buf), VarInt.read(buf), VarInt.read(buf),
							VarInt.read(buf)));
				}
				return new ObjectivesPayload(list, initial);
			});

	private static void write(ByteBuf buf, String s) {
		byte[] b = s.getBytes(StandardCharsets.UTF_8);
		VarInt.write(buf, Math.min(b.length, 64));
		buf.writeBytes(b, 0, Math.min(b.length, 64));
	}

	private static String read(ByteBuf buf) {
		int n = Math.max(0, Math.min(64, VarInt.read(buf)));
		byte[] b = new byte[Math.min(n, buf.readableBytes())];
		buf.readBytes(b);
		return new String(b, StandardCharsets.UTF_8);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
