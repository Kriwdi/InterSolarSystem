package hu.kriwdi.intersolarsystem.survey;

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

/** What the holomap and the scanner send between server and client. */
public final class SurveyPayloads {
	private SurveyPayloads() {
	}

	/** One charted chunk: its position ({@code ChunkPos.asLong}) and its 4x4 samples (packed map colours). */
	public record Cell(long chunk, byte[] samples) {
		static final StreamCodec<ByteBuf, Cell> CODEC = StreamCodec.of((buf, c) -> {
			buf.writeLong(c.chunk());
			buf.writeBytes(c.samples(), 0, Charts.SAMPLES);
		}, buf -> {
			long chunk = buf.readLong();
			byte[] s = new byte[Charts.SAMPLES];
			buf.readBytes(s);
			return new Cell(chunk, s);
		});
	}

	/**
	 * A marker on the map. {@code kind}: see {@link HoloMap} (player, ship, site, camp, waypoint, deposit, signal,
	 * expedition, death, wreck). {@code radius}: blocks, for an area (a signal heard but not placed); 0 for a point.
	 * {@code id}: what the client sends back to remove a waypoint (its index); -1 otherwise.
	 */
	public record Marker(int kind, int x, int z, int radius, int colour, int id, Component label, Component detail) {
		static final StreamCodec<RegistryFriendlyByteBuf, Marker> CODEC = StreamCodec.of((buf, m) -> {
			ByteBufCodecs.VAR_INT.encode(buf, m.kind());
			ByteBufCodecs.VAR_INT.encode(buf, m.x());
			ByteBufCodecs.VAR_INT.encode(buf, m.z());
			ByteBufCodecs.VAR_INT.encode(buf, m.radius());
			buf.writeInt(m.colour());
			ByteBufCodecs.VAR_INT.encode(buf, m.id());
			ComponentSerialization.STREAM_CODEC.encode(buf, m.label());
			ComponentSerialization.STREAM_CODEC.encode(buf, m.detail());
		}, buf -> new Marker(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
				ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), buf.readInt(),
				ByteBufCodecs.VAR_INT.decode(buf), ComponentSerialization.STREAM_CODEC.decode(buf),
				ComponentSerialization.STREAM_CODEC.decode(buf)));
	}

	/**
	 * Server -> client: charted chunks of a world (as the player charts, or asked for when the map pans away). The
	 * client keeps them in its cache for that world.
	 */
	public record Cells(String world, List<Cell> cells) implements CustomPacketPayload {
		public static final Type<Cells> TYPE = new Type<>(ModIds.id("chart_cells"));
		public static final StreamCodec<ByteBuf, Cells> CODEC = StreamCodec.of((buf, p) -> {
			ByteBufCodecs.STRING_UTF8.encode(buf, p.world());
			ByteBufCodecs.VAR_INT.encode(buf, p.cells().size());
			for (Cell c : p.cells()) {
				Cell.CODEC.encode(buf, c);
			}
		}, buf -> {
			String world = ByteBufCodecs.STRING_UTF8.decode(buf);
			int n = Math.min(ByteBufCodecs.VAR_INT.decode(buf), Charts.MAX_SEND);
			List<Cell> cells = new ArrayList<>(n);
			for (int i = 0; i < n; i++) {
				cells.add(Cell.CODEC.decode(buf));
			}
			return new Cells(world, cells);
		});

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * Server -> client: open the holomap (or, if it is open on the same world, refresh its markers). {@code size}: the
	 * world's border; {@code charted}: how many chunks of this world are charted; {@code open}: false to refresh only.
	 */
	public record Open(String world, Component title, int size, int charted, boolean open, List<Marker> markers)
			implements CustomPacketPayload {
		public static final Type<Open> TYPE = new Type<>(ModIds.id("holomap_open"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.of((buf, p) -> {
			ByteBufCodecs.STRING_UTF8.encode(buf, p.world());
			ComponentSerialization.STREAM_CODEC.encode(buf, p.title());
			ByteBufCodecs.VAR_INT.encode(buf, p.size());
			ByteBufCodecs.VAR_INT.encode(buf, p.charted());
			buf.writeBoolean(p.open());
			Marker.CODEC.apply(ByteBufCodecs.list(512)).encode(buf, p.markers());
		}, buf -> new Open(ByteBufCodecs.STRING_UTF8.decode(buf), ComponentSerialization.STREAM_CODEC.decode(buf),
				ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), buf.readBoolean(),
				new ArrayList<>(Marker.CODEC.apply(ByteBufCodecs.list(512)).decode(buf))));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * Client -> server, from the open map. {@code action}: 0 send the charted chunks round (x, z) (the map panned);
	 * 1 set a waypoint at (x, z); 2 remove waypoint {@code id}; 3 open the map (the key); 4 track waypoint {@code id}
	 * with the scanner's guide.
	 */
	public record Request(int action, int x, int z, int id) implements CustomPacketPayload {
		public static final Type<Request> TYPE = new Type<>(ModIds.id("holomap_request"));
		public static final StreamCodec<ByteBuf, Request> CODEC = StreamCodec.of((buf, p) -> {
			ByteBufCodecs.VAR_INT.encode(buf, p.action());
			ByteBufCodecs.VAR_INT.encode(buf, p.x());
			ByteBufCodecs.VAR_INT.encode(buf, p.z());
			ByteBufCodecs.VAR_INT.encode(buf, p.id());
		}, buf -> new Request(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
				ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf)));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * Server -> client: the guide at the top of the screen, toward a target (a deposit, a waypoint, a signal).
	 * {@code world} empty: clear it. {@code until}: game time when it lapses.
	 */
	public record Track(String world, int x, int y, int z, boolean exact, int colour, long until, Component label)
			implements CustomPacketPayload {
		public static final Type<Track> TYPE = new Type<>(ModIds.id("scanner_track"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Track> CODEC = StreamCodec.of((buf, p) -> {
			ByteBufCodecs.STRING_UTF8.encode(buf, p.world());
			ByteBufCodecs.VAR_INT.encode(buf, p.x());
			ByteBufCodecs.VAR_INT.encode(buf, p.y());
			ByteBufCodecs.VAR_INT.encode(buf, p.z());
			buf.writeBoolean(p.exact());
			buf.writeInt(p.colour());
			buf.writeLong(p.until());
			ComponentSerialization.STREAM_CODEC.encode(buf, p.label());
		}, buf -> new Track(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
				ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), buf.readBoolean(), buf.readInt(),
				buf.readLong(), ComponentSerialization.STREAM_CODEC.decode(buf)));

		public static Track clear() {
			return new Track("", 0, 0, 0, false, 0, 0L, Component.empty());
		}

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Server -> client: a scanner pulse went out from here (the ring the client draws), {@code range} blocks. */
	public record Pulse(double x, double y, double z, int range, boolean signal) implements CustomPacketPayload {
		public static final Type<Pulse> TYPE = new Type<>(ModIds.id("scanner_pulse"));
		public static final StreamCodec<ByteBuf, Pulse> CODEC = StreamCodec.of((buf, p) -> {
			buf.writeDouble(p.x());
			buf.writeDouble(p.y());
			buf.writeDouble(p.z());
			ByteBufCodecs.VAR_INT.encode(buf, p.range());
			buf.writeBoolean(p.signal());
		}, buf -> new Pulse(buf.readDouble(), buf.readDouble(), buf.readDouble(), ByteBufCodecs.VAR_INT.decode(buf),
				buf.readBoolean()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
