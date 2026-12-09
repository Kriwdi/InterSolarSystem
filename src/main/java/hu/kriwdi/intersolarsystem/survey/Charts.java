package hu.kriwdi.intersolarsystem.survey;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipStateAccess;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * The charted ground of a world, shared by everyone on the server: for each chunk someone has charted, 4x4 samples of
 * its surface (a map colour and a shade each, as vanilla maps pack them). Charted by whoever carries a holomap or a
 * scanner (the chunks round them as they go), by every scanner pulse, and from orbit round the ship's landing site.
 * Kept per world in that world's own saved data.
 */
public final class Charts extends SavedData {
	public static final int SAMPLES = 16;
	/** The most chunks one packet carries (a square of 48 chunks each way round the centre is 9409). */
	public static final int MAX_SEND = 12_000;
	/** Chunks charted round a walker with a holomap, and round a scanner pulse. */
	public static final int WALK_RADIUS = 2;
	public static final int PULSE_RADIUS = 3;
	/** Chunks charted round the ship's landing site, from orbit. */
	public static final int ORBIT_RADIUS = 5;

	private record Saved(List<Long> chunks, ByteBuffer samples) {
		static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.LONG.listOf().fieldOf("chunks").forGetter(Saved::chunks),
				Codec.BYTE_BUFFER.fieldOf("samples").forGetter(Saved::samples)).apply(i, Saved::new));
	}

	public static final Codec<Charts> CODEC = Saved.CODEC.xmap(s -> {
		Charts c = new Charts();
		ByteBuffer b = s.samples().duplicate();
		for (long chunk : s.chunks()) {
			if (b.remaining() < SAMPLES) {
				break;
			}
			byte[] cell = new byte[SAMPLES];
			b.get(cell);
			c.cells.put(chunk, cell);
		}
		return c;
	}, c -> {
		List<Long> chunks = new ArrayList<>(c.cells.keySet());
		ByteBuffer b = ByteBuffer.allocate(chunks.size() * SAMPLES);
		for (long chunk : chunks) {
			b.put(c.cells.get(chunk));
		}
		b.flip();
		return new Saved(chunks, b);
	});
	public static final SavedDataType<Charts> TYPE = new SavedDataType<>(ModIds.id("holomap_charts"), Charts::new,
			CODEC, null);

	private final Map<Long, byte[]> cells = new HashMap<>();
	/** The chunk each player last charted round (so walking on charts the new ground only). */
	private static final Map<UUID, Long> LAST = new HashMap<>();

	public static Charts of(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TYPE);
	}

	public int size() {
		return cells.size();
	}

	public byte[] cell(long chunk) {
		return cells.get(chunk);
	}

	public boolean charted(int cx, int cz) {
		return cells.containsKey(ChunkPos.pack(cx, cz));
	}

	/** Worlds with ground to chart: not the gas giants' cloud decks, nor the weightless belts and clouds. */
	public static boolean chartable(ServerLevel level) {
		return Worlds.byDimension(level.dimension()).map(w -> !w.zeroG() && !Worlds.GAS_GIANTS.contains(w))
				.orElse(true);
	}

	/** Charts a chunk if it is loaded; true if anything on it changed (or it was new). */
	public static boolean chart(ServerLevel level, int cx, int cz, List<SurveyPayloads.Cell> changed) {
		if (level.getChunkSource().getChunkNow(cx, cz) == null) {
			return false;
		}
		byte[] s = new byte[SAMPLES];
		for (int j = 0; j < 4; j++) {
			for (int i = 0; i < 4; i++) {
				int x = (cx << 4) + 2 + 4 * i;
				int z = (cz << 4) + 2 + 4 * j;
				s[j * 4 + i] = sample(level, x, z);
			}
		}
		Charts charts = of(level);
		long key = ChunkPos.pack(cx, cz);
		byte[] old = charts.cells.get(key);
		if (old != null && Arrays.equals(old, s)) {
			return false;
		}
		charts.cells.put(key, s);
		charts.setDirty();
		if (changed != null) {
			changed.add(new SurveyPayloads.Cell(key, s));
		}
		return true;
	}

	/** Height of the top at a column (the block itself, not the air above). */
	private static int top(ServerLevel level, int x, int z) {
		return level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
	}

	/** One sample: the colour of the top (seen through glass), shaded by the slope to the north or by water depth. */
	static byte sample(ServerLevel level, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, top(level, x, z), z);
		BlockState state = level.getBlockState(pos);
		MapColor colour = state.getMapColor(level, pos);
		for (int k = 0; k < 48 && colour == MapColor.NONE && pos.getY() > level.getMinY(); k++) {
			pos.move(0, -1, 0);
			state = level.getBlockState(pos);
			colour = state.getMapColor(level, pos);
		}
		if (colour == MapColor.NONE) {
			return 0;
		}
		FluidState fluid = state.getFluidState();
		MapColor.Brightness shade;
		if (!fluid.isEmpty()) {
			int depth = 0;
			BlockPos.MutableBlockPos down = pos.mutable();
			while (depth < 10 && !level.getBlockState(down.move(0, -1, 0)).getFluidState().isEmpty()) {
				depth++;
			}
			shade = depth < 2 ? MapColor.Brightness.HIGH : depth < 5 ? MapColor.Brightness.NORMAL
					: MapColor.Brightness.LOW;
		} else {
			int north = level.hasChunkAt(new BlockPos(x, 0, z - 4)) ? top(level, x, z - 4) : pos.getY();
			int d = pos.getY() - north;
			shade = d > 1 ? MapColor.Brightness.HIGH : d < -4 ? MapColor.Brightness.LOWEST
					: d < -1 ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL;
		}
		return colour.getPackedId(shade);
	}

	/** Charts a square of loaded chunks round a block; tells those who carry a map what changed. */
	public static int chartAround(ServerLevel level, BlockPos at, int radius) {
		if (!chartable(level)) {
			return 0;
		}
		List<SurveyPayloads.Cell> changed = new ArrayList<>();
		int ccx = at.getX() >> 4;
		int ccz = at.getZ() >> 4;
		int fresh = 0;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				boolean known = of(level).charted(ccx + dx, ccz + dz);
				if (chart(level, ccx + dx, ccz + dz, changed) && !known) {
					fresh++;
				}
			}
		}
		if (!changed.isEmpty()) {
			String world = level.dimension().identifier().toString();
			SurveyPayloads.Cells packet = new SurveyPayloads.Cells(world, changed);
			for (ServerPlayer p : level.players()) {
				if (HoloMap.carries(p)) {
					ServerPlayNetworking.send(p, packet);
				}
			}
		}
		return fresh;
	}

	/** Every second: the ground round everyone who carries a map or a scanner; the ship's landing site from orbit. */
	static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (p.isSpectator() || !(HoloMap.carries(p) || Scanner.carries(p))) {
				continue;
			}
			ServerLevel level = p.level();
			long here = ChunkPos.pack(p.blockPosition().getX() >> 4, p.blockPosition().getZ() >> 4)
					^ ((long) level.dimension().identifier().hashCode() << 40);
			Long last = LAST.get(p.getUUID());
			// New ground as one walks on; the same ground again now and then (what was built or dug).
			if (last == null || last != here || server.getTickCount() % 200 == 0) {
				LAST.put(p.getUUID(), here);
				int fresh = chartAround(level, p.blockPosition(), WALK_RADIUS);
				if (fresh > 0) {
					SurveyMarks.charted(p, fresh);
				}
			}
		}
		if (server.getTickCount() % 100 == 0) {
			ShipStateAccess.get(server).landingSite().ifPresent(site -> {
				for (ServerLevel level : server.getAllLevels()) {
					if (level.dimension().identifier().toString().equals(site.dimension())
							&& !of(level).charted(site.x() >> 4, site.z() >> 4)) {
						chartAround(level, new BlockPos(site.x(), site.y(), site.z()), ORBIT_RADIUS);
					}
				}
			});
		}
	}

	static void forget(UUID player) {
		LAST.remove(player);
	}

	/** The charted chunks in a square round a chunk (at most {@link #MAX_SEND}). */
	public List<SurveyPayloads.Cell> around(int ccx, int ccz, int radius) {
		List<SurveyPayloads.Cell> out = new ArrayList<>();
		if (cells.size() < (2 * radius + 1) * (2 * radius + 1)) {
			for (Map.Entry<Long, byte[]> e : cells.entrySet()) {
				int cx = ChunkPos.getX(e.getKey());
				int cz = ChunkPos.getZ(e.getKey());
				if (Math.abs(cx - ccx) <= radius && Math.abs(cz - ccz) <= radius && out.size() < MAX_SEND) {
					out.add(new SurveyPayloads.Cell(e.getKey(), e.getValue()));
				}
			}
			return out;
		}
		for (int dx = -radius; dx <= radius && out.size() < MAX_SEND; dx++) {
			for (int dz = -radius; dz <= radius && out.size() < MAX_SEND; dz++) {
				long key = ChunkPos.pack(ccx + dx, ccz + dz);
				byte[] s = cells.get(key);
				if (s != null) {
					out.add(new SurveyPayloads.Cell(key, s));
				}
			}
		}
		return out;
	}
}
