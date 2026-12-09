package hu.kriwdi.intersolarsystem.survey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;

/**
 * Each player's own marks on the map: waypoints, the deposits their scanner found, where they last died in each world,
 * and a tally of what they charted and scanned.
 */
public final class SurveyMarks extends SavedData {
	public static final int WAYPOINTS = 12;
	public static final int DEPOSITS = 48;
	/** Found deposits fade from the map after three days (someone may have mined them out). */
	public static final long DEPOSIT_LIFE = 72_000L;

	public record Waypoint(String world, int x, int z, int n) {
		static final Codec<Waypoint> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.STRING.fieldOf("world").forGetter(Waypoint::world),
				Codec.INT.fieldOf("x").forGetter(Waypoint::x),
				Codec.INT.fieldOf("z").forGetter(Waypoint::z),
				Codec.INT.fieldOf("n").forGetter(Waypoint::n)).apply(i, Waypoint::new));
	}

	public record Deposit(String world, int x, int y, int z, String block, int count, long time) {
		static final Codec<Deposit> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.STRING.fieldOf("world").forGetter(Deposit::world),
				Codec.INT.fieldOf("x").forGetter(Deposit::x),
				Codec.INT.fieldOf("y").forGetter(Deposit::y),
				Codec.INT.fieldOf("z").forGetter(Deposit::z),
				Codec.STRING.fieldOf("block").forGetter(Deposit::block),
				Codec.INT.fieldOf("count").forGetter(Deposit::count),
				Codec.LONG.fieldOf("time").forGetter(Deposit::time)).apply(i, Deposit::new));
	}

	public record Death(String world, int x, int y, int z) {
		static final Codec<Death> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.STRING.fieldOf("world").forGetter(Death::world),
				Codec.INT.fieldOf("x").forGetter(Death::x),
				Codec.INT.fieldOf("y").forGetter(Death::y),
				Codec.INT.fieldOf("z").forGetter(Death::z)).apply(i, Death::new));
	}

	public static final class Entry {
		public final List<Waypoint> waypoints = new ArrayList<>();
		public final List<Deposit> deposits = new ArrayList<>();
		public final List<Death> deaths = new ArrayList<>();
		public int charted;
		public int scans;

		public List<Waypoint> waypoints(String world) {
			return waypoints.stream().filter(w -> w.world().equals(world)).toList();
		}

		/** The next free waypoint letter in a world (A..L), or -1. */
		public int freeLetter(String world) {
			boolean[] used = new boolean[WAYPOINTS];
			for (Waypoint w : waypoints(world)) {
				if (w.n() >= 0 && w.n() < WAYPOINTS) {
					used[w.n()] = true;
				}
			}
			for (int n = 0; n < WAYPOINTS; n++) {
				if (!used[n]) {
					return n;
				}
			}
			return -1;
		}
	}

	private record Saved(UUID id, List<Waypoint> waypoints, List<Deposit> deposits, List<Death> deaths, int charted,
			int scans) {
		static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
				UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(Saved::id),
				Waypoint.CODEC.listOf().fieldOf("waypoints").forGetter(Saved::waypoints),
				Deposit.CODEC.listOf().fieldOf("deposits").forGetter(Saved::deposits),
				Death.CODEC.listOf().fieldOf("deaths").forGetter(Saved::deaths),
				Codec.INT.fieldOf("charted").forGetter(Saved::charted),
				Codec.INT.fieldOf("scans").forGetter(Saved::scans)).apply(i, Saved::new));
	}

	public static final Codec<SurveyMarks> CODEC = Saved.CODEC.listOf().xmap(list -> {
		SurveyMarks m = new SurveyMarks();
		for (Saved s : list) {
			Entry e = new Entry();
			e.waypoints.addAll(s.waypoints());
			e.deposits.addAll(s.deposits());
			e.deaths.addAll(s.deaths());
			e.charted = s.charted();
			e.scans = s.scans();
			m.players.put(s.id(), e);
		}
		return m;
	}, m -> m.players.entrySet().stream().map(e -> new Saved(e.getKey(), List.copyOf(e.getValue().waypoints),
			List.copyOf(e.getValue().deposits), List.copyOf(e.getValue().deaths), e.getValue().charted,
			e.getValue().scans)).toList());
	public static final SavedDataType<SurveyMarks> TYPE = new SavedDataType<>(ModIds.id("survey_marks"),
			SurveyMarks::new, CODEC, null);

	private final Map<UUID, Entry> players = new HashMap<>();

	public static SurveyMarks get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static Entry of(ServerPlayer player) {
		SurveyMarks m = get(player.level().getServer());
		m.setDirty();
		return m.players.computeIfAbsent(player.getUUID(), id -> new Entry());
	}

	/** Chunks newly charted by a player: the tally, and the advancements at 256 and 2048. */
	static void charted(ServerPlayer player, int fresh) {
		Entry e = of(player);
		int before = e.charted;
		e.charted += fresh;
		if (before < 256 && e.charted >= 256) {
			ModAdvancements.award(player, "survey/cartographer");
		}
		if (before < 2048 && e.charted >= 2048) {
			ModAdvancements.award(player, "survey/atlas");
		}
	}

	/** Remembers a deposit (replacing one of the same kind close by), dropping the oldest past the limit. */
	static void deposit(ServerPlayer player, Deposit d) {
		Entry e = of(player);
		long now = player.level().getGameTime();
		e.deposits.removeIf(o -> now - o.time() > DEPOSIT_LIFE || (o.world().equals(d.world())
				&& o.block().equals(d.block()) && Math.abs(o.x() - d.x()) < 6 && Math.abs(o.y() - d.y()) < 6
				&& Math.abs(o.z() - d.z()) < 6));
		e.deposits.add(d);
		while (e.deposits.size() > DEPOSITS) {
			e.deposits.remove(0);
		}
	}

	static void died(ServerPlayer player) {
		String world = player.level().dimension().identifier().toString();
		Entry e = of(player);
		e.deaths.removeIf(d -> d.world().equals(world));
		e.deaths.add(new Death(world, player.getBlockX(), player.getBlockY(), player.getBlockZ()));
	}
}
