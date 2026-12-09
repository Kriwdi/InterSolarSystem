package hu.kriwdi.intersolarsystem.vael;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * What the Vael think of each player, and how much of their tongue each player has picked up.
 *
 * <p>Standing runs from -100 to 400 and gives a tier: Outcast below -30 (no trade, the wardens come for you), Stranger,
 * Visitor at 20, Guest at 60, Friend at 140; Kin (Vael'shi) only after the Council has sworn you in, which needs 260
 * and the lost ship's recorder home. Standing comes slowly: a point a trade (six a day at most), gifts (eight a day),
 * the day's three requests, and the long tasks; it goes fast: a blow struck at one of them, a theft from the station.
 */
public final class VaelStanding extends SavedData {
	public static final int MIN = -100;
	public static final int MAX = 400;
	public static final int OUTCAST = -30;
	/** Thresholds of Visitor, Guest, Friend and (with the Council's oath) Kin. */
	public static final int[] AT = {20, 60, 140, 260};
	public static final int TRADE_CAP = 6;
	public static final int GIFT_CAP = 8;
	public static final int KIN_STAGE = 7;

	/** The tiers, from the bottom: Outcast, Stranger, Visitor, Guest, Friend, Kin. */
	public enum Tier {
		OUTCAST(ChatFormatting.DARK_RED, 0), STRANGER(ChatFormatting.GRAY, 0), VISITOR(ChatFormatting.WHITE, 1),
		GUEST(ChatFormatting.AQUA, 3), FRIEND(ChatFormatting.LIGHT_PURPLE, 4), KIN(ChatFormatting.GOLD, 5);

		public final ChatFormatting colour;
		/** The hardest words (1-5) this tier understands without having learnt them. */
		public final int understands;

		Tier(ChatFormatting colour, int understands) {
			this.colour = colour;
			this.understands = understands;
		}

		public Component title() {
			return Component.translatable("vael.intersolarsystem.tier." + name().toLowerCase()).withStyle(colour);
		}

		public boolean atLeast(Tier other) {
			return ordinal() >= other.ordinal();
		}
	}

	/** One player's standing and learning. */
	public static final class Entry {
		int rep;
		final Map<String, Integer> heard = new HashMap<>();
		final Set<String> learned = new HashSet<>();
		long day = -1;
		int tradeToday;
		int giftToday;
		/** Bits: today's requests done (0-2), today's lesson taken (3), today's greeting in Vael (4). */
		int doneToday;
		/**
		 * The long tasks: 0 none; 1 data cores asked, 2 brought; 3 the collector's parts asked, 4 brought; 5 the lost
		 * ship's recorder asked, 6 brought; 7 sworn Kin.
		 */
		int stage;
		/** The wrecks whose memory sockets this player has drawn from (bit per wreck). */
		int found;
		/** Data cores handed in (task 1) or collector parts (task 2, as delivered of each, packed by tens). */
		int progress;
		int offences;
		BlockPos penthouse = BlockPos.ZERO;
		int penthouseTower = -1;

		public int rep() {
			return rep;
		}

		public int stage() {
			return stage;
		}

		public int progress() {
			return progress;
		}

		public int offences() {
			return offences;
		}

		public boolean kin() {
			return stage >= KIN_STAGE;
		}

		public int found() {
			return found;
		}

		public BlockPos penthouse() {
			return penthouse;
		}

		public int penthouseTower() {
			return penthouseTower;
		}

		public Set<String> learned() {
			return learned;
		}

		public int heard(String word) {
			return heard.getOrDefault(word, 0);
		}

		public Tier tier() {
			if (rep < OUTCAST) {
				return Tier.OUTCAST;
			}
			if (stage >= KIN_STAGE) {
				return Tier.KIN;
			}
			if (rep >= AT[2]) {
				return Tier.FRIEND;
			}
			if (rep >= AT[1]) {
				return Tier.GUEST;
			}
			return rep >= AT[0] ? Tier.VISITOR : Tier.STRANGER;
		}

		/** The standing the next tier needs, or -1 at the top (or when only the Council stands between). */
		public int next() {
			return switch (tier()) {
				case OUTCAST -> OUTCAST;
				case STRANGER -> AT[0];
				case VISITOR -> AT[1];
				case GUEST -> AT[2];
				case FRIEND -> rep < AT[3] ? AT[3] : -1;
				case KIN -> -1;
			};
		}

		boolean done(int bit) {
			return (doneToday & (1 << bit)) != 0;
		}
	}

	private record Saved(UUID id, int rep, Map<String, Integer> heard, List<String> learned, long day, int trade,
			int gift, int done, int stage, int progress, int offences, BlockPos penthouse, int tower, int found) {
		static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
				UUIDUtil.CODEC.fieldOf("id").forGetter(Saved::id),
				Codec.INT.optionalFieldOf("rep", 0).forGetter(Saved::rep),
				Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("heard", Map.of()).forGetter(Saved::heard),
				Codec.STRING.listOf().optionalFieldOf("learned", List.of()).forGetter(Saved::learned),
				Codec.LONG.optionalFieldOf("day", -1L).forGetter(Saved::day),
				Codec.INT.optionalFieldOf("trade", 0).forGetter(Saved::trade),
				Codec.INT.optionalFieldOf("gift", 0).forGetter(Saved::gift),
				Codec.INT.optionalFieldOf("done", 0).forGetter(Saved::done),
				Codec.INT.optionalFieldOf("stage", 0).forGetter(Saved::stage),
				Codec.INT.optionalFieldOf("progress", 0).forGetter(Saved::progress),
				Codec.INT.optionalFieldOf("offences", 0).forGetter(Saved::offences),
				BlockPos.CODEC.optionalFieldOf("penthouse", BlockPos.ZERO).forGetter(Saved::penthouse),
				Codec.INT.optionalFieldOf("tower", -1).forGetter(Saved::tower),
				Codec.INT.optionalFieldOf("found", 0).forGetter(Saved::found))
				.apply(i, Saved::new));

		static Saved of(UUID id, Entry e) {
			return new Saved(id, e.rep, Map.copyOf(e.heard), List.copyOf(e.learned), e.day, e.tradeToday,
					e.giftToday, e.doneToday, e.stage, e.progress, e.offences, e.penthouse, e.penthouseTower, e.found);
		}

		Entry entry() {
			Entry e = new Entry();
			e.rep = rep;
			e.heard.putAll(heard);
			e.learned.addAll(learned);
			e.day = day;
			e.tradeToday = trade;
			e.giftToday = gift;
			e.doneToday = done;
			e.stage = stage;
			e.progress = progress;
			e.offences = offences;
			e.penthouse = penthouse;
			e.penthouseTower = tower;
			e.found = found;
			return e;
		}
	}

	public static final Codec<VaelStanding> CODEC = Saved.CODEC.listOf().xmap(list -> {
		VaelStanding s = new VaelStanding();
		list.forEach(saved -> s.players.put(saved.id(), saved.entry()));
		return s;
	}, s -> {
		List<Saved> out = new ArrayList<>();
		s.players.forEach((id, e) -> out.add(Saved.of(id, e)));
		return out;
	});
	public static final SavedDataType<VaelStanding> TYPE = new SavedDataType<>(ModIds.id("vael_standing"),
			VaelStanding::new, CODEC, null);

	private final Map<UUID, Entry> players = new HashMap<>();

	public static VaelStanding get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/** The player's entry, its daily counters reset when a new day has come. */
	public static Entry of(ServerPlayer player) {
		VaelStanding s = get(player.level().getServer());
		Entry e = s.players.computeIfAbsent(player.getUUID(), id -> new Entry());
		long day = player.level().getServer().overworld().getGameTime() / 24000L;
		if (e.day != day) {
			e.day = day;
			e.tradeToday = 0;
			e.giftToday = 0;
			e.doneToday = 0;
			s.setDirty();
		}
		return e;
	}

	public static Tier tier(ServerPlayer player) {
		return of(player).tier();
	}

	public static void touch(ServerPlayer player) {
		get(player.level().getServer()).setDirty();
	}

	/**
	 * Changes a player's standing and tells them so (a tier crossed is announced with a chime and, rising, the
	 * advancement); returns the change actually made after the caps.
	 */
	public static int change(ServerPlayer player, int delta, String reason) {
		Entry e = of(player);
		Tier before = e.tier();
		int was = e.rep;
		e.rep = Math.max(MIN, Math.min(MAX, e.rep + delta));
		int made = e.rep - was;
		touch(player);
		if (made != 0 && reason != null) {
			player.sendSystemMessage(Component.translatable("vael.intersolarsystem.standing.change",
					Component.literal((made > 0 ? "+" : "") + made).withStyle(made > 0 ? ChatFormatting.GREEN
							: ChatFormatting.RED),
					Component.translatable("vael.intersolarsystem.reason." + reason)).withStyle(ChatFormatting.GRAY));
		}
		Tier after = e.tier();
		if (after != before) {
			announce(player, before, after);
		}
		return made;
	}

	static void announce(ServerPlayer player, Tier before, Tier after) {
		boolean up = after.ordinal() > before.ordinal();
		player.sendSystemMessage(Component.translatable(up ? "vael.intersolarsystem.tier.up"
				: "vael.intersolarsystem.tier.down", after.title()).withStyle(up ? ChatFormatting.LIGHT_PURPLE
						: ChatFormatting.RED));
		player.level().playSound(null, player.blockPosition(), up
				? net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE
				: net.minecraft.sounds.SoundEvents.BEACON_DEACTIVATE, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F,
				up ? 1.2F : 0.8F);
		if (up) {
			hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/" + after.name().toLowerCase());
		}
		if (up && after.understands > before.understands) {
			player.sendSystemMessage(Component.translatable("vael.intersolarsystem.tongue.clearer")
					.withStyle(ChatFormatting.DARK_AQUA));
		}
	}

	/** Sets the standing outright (the {@code /iss vael} command and the tests). */
	public static void set(ServerPlayer player, int rep) {
		Entry e = of(player);
		Tier before = e.tier();
		e.rep = Math.max(MIN, Math.min(MAX, rep));
		touch(player);
		if (e.tier() != before) {
			announce(player, before, e.tier());
		}
	}

	/** Forgets a player entirely (tests). */
	public static void forget(ServerPlayer player) {
		get(player.level().getServer()).players.remove(player.getUUID());
		touch(player);
	}

	/** Raises the long-task stage (tests and the command). */
	public static void stage(ServerPlayer player, int stage) {
		Entry e = of(player);
		Tier before = e.tier();
		e.stage = stage;
		e.progress = 0;
		touch(player);
		if (e.tier() != before) {
			announce(player, before, e.tier());
		}
	}

	static void penthouse(ServerPlayer player, int tower, BlockPos at) {
		Entry e = of(player);
		e.penthouseTower = tower;
		e.penthouse = at;
		touch(player);
	}

	/** The best of every player's value (for the crew's objectives). */
	public static int best(MinecraftServer server, java.util.function.ToIntFunction<Entry> value) {
		return get(server).players.values().stream().mapToInt(value).max().orElse(0);
	}

	/** Every player's entry, for the warden's eye and the penthouses. */
	public Map<UUID, Entry> all() {
		return players;
	}
}
