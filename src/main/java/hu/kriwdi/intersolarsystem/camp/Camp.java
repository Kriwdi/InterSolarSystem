package hu.kriwdi.intersolarsystem.camp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/**
 * One survivor camp, kept by its notice board: its name, what each player's name is worth there, the jobs on the
 * board, what is left to trade, and the state of an attack.
 */
public final class Camp {
	/** Reputation thresholds: stranger, known, trusted, one of us. */
	public static final int KNOWN = 15;
	public static final int TRUSTED = 50;
	public static final int FAMILY = 120;
	/** Below this, the camp's people attack on sight. */
	public static final int HOSTILE = -20;
	public static final int NAMES = 16;

	/** A job on the board. {@code kind}: 0 deliver, 1 cull, 2 find the missing scout. */
	public record Quest(int kind, String target, int need, int have, int reward, BlockPos site, boolean isPlaced) {
		static final Codec<Quest> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.fieldOf("kind").forGetter(Quest::kind),
				Codec.STRING.fieldOf("target").forGetter(Quest::target),
				Codec.INT.fieldOf("need").forGetter(Quest::need),
				Codec.INT.optionalFieldOf("have", 0).forGetter(Quest::have),
				Codec.INT.optionalFieldOf("reward", 0).forGetter(Quest::reward),
				BlockPos.CODEC.optionalFieldOf("site", BlockPos.ZERO).forGetter(Quest::site),
				Codec.BOOL.optionalFieldOf("placed", false).forGetter(Quest::isPlaced))
				.apply(i, Quest::new));

		public static final int DELIVER = 0;
		public static final int CULL = 1;
		public static final int SCOUT = 2;

		public boolean done() {
			return have >= need;
		}

		Quest with(int have) {
			return new Quest(kind, target, need, have, reward, site, isPlaced);
		}

		Quest markPlaced() {
			return new Quest(kind, target, need, have, reward, site, true);
		}
	}

	private record Saved(BlockPos board, int name, Map<String, Integer> rep, List<Quest> quests, List<Integer> stock,
			long restock, long nextRaid, long raidEnds, List<UUID> raiders, long nextNewcomer, Map<String, Integer> help) {
		static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
				BlockPos.CODEC.fieldOf("board").forGetter(Saved::board),
				Codec.INT.optionalFieldOf("name", 0).forGetter(Saved::name),
				Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("rep", Map.of()).forGetter(Saved::rep),
				Quest.CODEC.listOf().optionalFieldOf("quests", List.of()).forGetter(Saved::quests),
				Codec.INT.listOf().optionalFieldOf("stock", List.of()).forGetter(Saved::stock),
				Codec.LONG.optionalFieldOf("restock", 0L).forGetter(Saved::restock),
				Codec.LONG.optionalFieldOf("next_raid", 0L).forGetter(Saved::nextRaid),
				Codec.LONG.optionalFieldOf("raid_ends", 0L).forGetter(Saved::raidEnds),
				UUIDUtil.CODEC.listOf().optionalFieldOf("raiders", List.of()).forGetter(Saved::raiders),
				Codec.LONG.optionalFieldOf("next_newcomer", 0L).forGetter(Saved::nextNewcomer),
				Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("help", Map.of()).forGetter(Saved::help))
				.apply(i, Saved::new));
	}

	public static final Codec<Camp> CODEC = Saved.CODEC.xmap(s -> {
		Camp c = new Camp(s.board(), s.name());
		s.rep().forEach((k, v) -> c.rep.put(UUID.fromString(k), v));
		c.quests.addAll(s.quests());
		c.stock.addAll(s.stock());
		c.restock = s.restock();
		c.nextRaid = s.nextRaid();
		c.raidEnds = s.raidEnds();
		c.raiders.addAll(s.raiders());
		c.nextNewcomer = s.nextNewcomer();
		s.help().forEach((k, v) -> c.help.put(UUID.fromString(k), v));
		return c;
	}, c -> {
		Map<String, Integer> rep = new HashMap<>();
		c.rep.forEach((k, v) -> rep.put(k.toString(), v));
		Map<String, Integer> help = new HashMap<>();
		c.help.forEach((k, v) -> help.put(k.toString(), v));
		return new Saved(c.board, c.name, rep, List.copyOf(c.quests), List.copyOf(c.stock), c.restock, c.nextRaid,
				c.raidEnds, List.copyOf(c.raiders), c.nextNewcomer, help);
	});

	final BlockPos board;
	final int name;
	final Map<UUID, Integer> rep = new HashMap<>();
	final List<Quest> quests = new ArrayList<>();
	final List<Integer> stock = new ArrayList<>();
	long restock;
	long nextRaid;
	long raidEnds;
	final List<UUID> raiders = new ArrayList<>();
	long nextNewcomer;
	/** Raiders each player killed in the attack under way. */
	final Map<UUID, Integer> help = new HashMap<>();

	Camp(BlockPos board, int name) {
		this.board = board;
		this.name = Math.floorMod(name, NAMES);
	}

	public BlockPos board() {
		return board;
	}

	public int name() {
		return name;
	}

	public int reputation(UUID player) {
		return rep.getOrDefault(player, 0);
	}

	public List<Quest> quests() {
		return List.copyOf(quests);
	}

	public boolean raiding() {
		return !raiders.isEmpty();
	}

	/** 0 stranger, 1 known, 2 trusted, 3 one of us (-1 an enemy). */
	public static int tier(int reputation) {
		return reputation < HOSTILE ? -1 : reputation >= FAMILY ? 3 : reputation >= TRUSTED ? 2
				: reputation >= KNOWN ? 1 : 0;
	}

	/** The reputation the next tier needs (or the current one at the top). */
	public static int nextTier(int reputation) {
		return reputation < KNOWN ? KNOWN : reputation < TRUSTED ? TRUSTED : FAMILY;
	}
}
