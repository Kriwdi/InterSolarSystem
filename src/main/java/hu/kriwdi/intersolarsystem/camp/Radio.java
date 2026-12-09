package hu.kriwdi.intersolarsystem.camp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.loot.LootTable;

import hu.kriwdi.intersolarsystem.content.ModSounds;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.weather.EarthWeather;

/**
 * The radio: a hand-held field radio or the radio sets in the ruins. Tune from 88 to 108 MHz; a few stations are still
 * on the air, clear when tuned exactly, garbled within 0.2 MHz, static otherwise:
 * <ul>
 * <li><b>91.4</b> the Aurora emergency broadcast, on a loop since the Exodus;</li>
 * <li><b>96.8</b> the nearest survivor camp calling, with its position (the field radio reaches 1 500 blocks, a radio
 * set 4 000);</li>
 * <li><b>99.9</b> the automatic weather service: the same forecast a weather station gives;</li>
 * <li><b>103.3</b> a numbers station, reading out coordinates. They lead to real caches (buried chests under a rusted
 * mast), the nearest one not yet emptied;</li>
 * <li><b>107.1</b> near Proxima only: the Vael beacon, in their script.</li>
 * </ul>
 */
public final class Radio extends SavedData {
	public static final int MIN = 880;
	public static final int MAX = 1080;
	static final int EMERGENCY = 914;
	static final int CAMP = 968;
	static final int WEATHER = 999;
	static final int NUMBERS = 1033;
	static final int VAEL = 1071;
	static final int[] STATIONS = {EMERGENCY, CAMP, WEATHER, NUMBERS, VAEL};
	static final int EMERGENCY_LINES = 8;
	static final int VAEL_LINES = 5;
	static final int CACHES = 24;
	public static final ResourceKey<LootTable> CACHE_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
			ModIds.id("chests/number_cache"));

	/** What each player has the dial on (tenths of MHz). */
	private static final Map<UUID, Integer> DIAL = new HashMap<>();

	public static final Codec<Radio> CODEC = Codec.INT.listOf().xmap(list -> {
		Radio r = new Radio();
		r.placed.addAll(list);
		return r;
	}, r -> List.copyOf(r.placed));
	public static final SavedDataType<Radio> TYPE = new SavedDataType<>(ModIds.id("number_caches"), Radio::new, CODEC,
			null);

	/** The caches already dug in (by index). */
	private final Set<Integer> placed = new HashSet<>();

	public static Radio get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/** The hand-held receiver. */
	public static final class FieldRadio extends Item {
		public FieldRadio(Item.Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer sp) {
				open(sp, false);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Opens the tuning panel (a radio set has the longer reach). */
	public static void open(ServerPlayer player, boolean set) {
		int f = DIAL.getOrDefault(player.getUUID(), EMERGENCY - 20);
		ServerLevel level = (ServerLevel) player.level();
		int station = nearestStation(f);
		int off = Math.abs(station - f);
		Reception r = receive(level, player, station, set);
		ConsolePanel p = ConsolePanel.of(Component.translatable(set ? "radio.intersolarsystem.title_set"
				: "radio.intersolarsystem.title", String.format(Locale.ROOT, "%.1f", f / 10.0)));
		if (r == null || off > 2) {
			p.sub(Component.translatable("radio.intersolarsystem.static"));
			p.line(Tone.HINT, Component.translatable("radio.intersolarsystem.static_line." + Math.floorMod(f, 4)));
			level.playSound(null, player.blockPosition(), ModSounds.TAPE_STATIC, SoundSource.PLAYERS, 0.5F,
					0.9F + (f % 7) * 0.03F);
		} else {
			p.sub(Component.translatable("radio.intersolarsystem.station." + r.id()));
			for (Component line : r.lines()) {
				p.line(off == 0 ? Tone.TEXT : Tone.HINT, off == 0 ? line : garble(line, level.getRandom()));
			}
			if (off > 0) {
				p.line(Tone.WARN, Component.translatable("radio.intersolarsystem.fine_tune"));
			}
			level.playSound(null, player.blockPosition(), off == 0 ? ModSounds.TAPE_VOICE : ModSounds.TAPE_STATIC,
					SoundSource.PLAYERS, 0.45F, 1.0F);
		}
		p.button(Component.literal("◀◀ 1"), () -> tune(player, f - 10, set));
		p.button(Component.literal("◀ 0.1"), () -> tune(player, f - 1, set));
		p.button(Component.literal("0.1 ▶"), () -> tune(player, f + 1, set));
		p.button(Component.literal("1 ▶▶"), () -> tune(player, f + 10, set));
		p.primary(Component.translatable("radio.intersolarsystem.scan"), () -> tune(player, scan(f), set));
		p.button(Component.translatable("camp.intersolarsystem.close"), () -> {
		});
		p.open(player);
	}

	private static void tune(ServerPlayer player, int f, boolean set) {
		int wrapped = f < MIN ? MAX : f > MAX ? MIN : f;
		DIAL.put(player.getUUID(), wrapped);
		open(player, set);
	}

	/** The next station up the dial (wrapping round). */
	static int scan(int f) {
		for (int s : STATIONS) {
			if (s > f) {
				return s;
			}
		}
		return STATIONS[0];
	}

	static int nearestStation(int f) {
		int best = STATIONS[0];
		for (int s : STATIONS) {
			if (Math.abs(s - f) < Math.abs(best - f)) {
				best = s;
			}
		}
		return best;
	}

	/** What a station sends: an id for its name and the lines. */
	record Reception(String id, List<Component> lines) {
	}

	/** What is heard on a station from here, or null for static. */
	static Reception receive(ServerLevel level, ServerPlayer player, int station, boolean set) {
		ResourceKey<Level> dim = level.dimension();
		boolean earth = dim.equals(Level.OVERWORLD);
		boolean nearEarth = earth || dim.equals(ShipDimensions.ORBIT) || dim.equals(ShipDimensions.INTERIOR);
		boolean proxima = Worlds.byDimension(dim).map(w -> w.body().startsWith("proxima") || w.body().equals("umbra"))
				.orElse(false);
		long now = level.getGameTime();
		return switch (station) {
			case EMERGENCY -> nearEarth ? new Reception("emergency", List.of(Component.translatable(
					"radio.intersolarsystem.emergency." + (now / 300) % EMERGENCY_LINES))) : null;
			case WEATHER -> nearEarth ? new Reception("weather", List.of(EarthWeather.forecast(level.getServer())))
					: null;
			case CAMP -> earth ? campCall(level, player, set) : null;
			case NUMBERS -> earth ? numbers(level, player) : null;
			case VAEL -> proxima ? new Reception("vael", List.of(Component.translatable(
					"radio.intersolarsystem.vael." + (now / 400) % VAEL_LINES))) : null;
			default -> null;
		};
	}

	private static Reception campCall(ServerLevel level, ServerPlayer player, boolean set) {
		var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		var holder = registry.get(Camps.STRUCTURE);
		if (holder.isEmpty()) {
			return null;
		}
		int reach = set ? 4000 : 1500;
		Pair<BlockPos, Holder<Structure>> found = level.getChunkSource().getGenerator().findNearestMapStructure(level,
				HolderSet.direct(holder.get()), player.blockPosition(), reach / 16, false);
		if (found == null) {
			return new Reception("camp", List.of(Component.translatable("radio.intersolarsystem.camp.none")));
		}
		BlockPos at = found.getFirst();
		double dx = at.getX() - player.getX();
		double dz = at.getZ() - player.getZ();
		if (dx * dx + dz * dz > (double) reach * reach) {
			return new Reception("camp", List.of(Component.translatable("radio.intersolarsystem.camp.none")));
		}
		int name = Camps.nameForChunk(at.getX() >> 4, at.getZ() >> 4);
		long now = level.getGameTime();
		return new Reception("camp", List.of(
				Component.translatable("radio.intersolarsystem.camp.call",
						Component.translatable("camp.intersolarsystem.name." + name), at.getX(), at.getZ()),
				Component.translatable("radio.intersolarsystem.camp.need." + (now / 600 + name) % 4)));
	}

	/** Cache {@code i}'s position, from the world seed: rings from 500 to 3 000 blocks out. */
	static BlockPos cache(long seed, int i) {
		RandomSource r = RandomSource.create(seed ^ (0x5DEECE66DL * (i + 1)));
		double angle = r.nextDouble() * Math.PI * 2;
		int dist = 500 + i * 100 + r.nextInt(150);
		return new BlockPos((int) (Math.cos(angle) * dist), 0, (int) (Math.sin(angle) * dist));
	}

	private static Reception numbers(ServerLevel level, ServerPlayer player) {
		Radio radio = get(level.getServer());
		long seed = level.getSeed();
		int best = -1;
		double bestDist = Double.MAX_VALUE;
		for (int i = 0; i < CACHES; i++) {
			BlockPos c = cache(seed, i);
			if (radio.placed.contains(i) && emptied(level, c)) {
				continue;
			}
			double d = c.distSqr(new BlockPos(player.getBlockX(), 0, player.getBlockZ()));
			if (d < bestDist) {
				bestDist = d;
				best = i;
			}
		}
		if (best < 0) {
			return new Reception("numbers", List.of(Component.translatable("radio.intersolarsystem.numbers.done")));
		}
		BlockPos c = cache(seed, best);
		if (radio.placed.add(best)) {
			dig(level, c);
			radio.setDirty();
		}
		return new Reception("numbers", List.of(
				Component.translatable("radio.intersolarsystem.numbers.intro", best + 1),
				Component.literal(spell(c.getX()) + "   ·   " + spell(c.getZ())),
				Component.translatable("radio.intersolarsystem.numbers.outro")));
	}

	/** "-1 2 0 5" style: digit by digit, the way the station reads them. */
	static String spell(int v) {
		StringBuilder b = new StringBuilder(v < 0 ? "− " : "");
		for (char ch : Integer.toString(Math.abs(v)).toCharArray()) {
			b.append(ch).append(' ');
		}
		return b.toString().trim();
	}

	/** Whether a dug-in cache has been emptied (an unloaded one counts as still full). */
	private static boolean emptied(ServerLevel level, BlockPos column) {
		if (!level.isLoaded(column)) {
			return false;
		}
		BlockPos chest = chestPos(level, column);
		return !(level.getBlockEntity(chest) instanceof ChestBlockEntity c) || c.isEmpty();
	}

	private static BlockPos chestPos(ServerLevel level, BlockPos column) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, column.getX(), column.getZ());
		// The mast stands on the surface; the chest is two blocks below where it stands.
		for (int dy = 0; dy < 6; dy++) {
			BlockPos p = new BlockPos(column.getX(), y - dy, column.getZ());
			if (level.getBlockState(p).is(Blocks.CHEST)) {
				return p;
			}
		}
		return new BlockPos(column.getX(), y - 3, column.getZ());
	}

	/** Buries a cache: a chest two blocks down, a rusted mast with a lightning rod over it. */
	static BlockPos dig(ServerLevel level, BlockPos column) {
		// Usually far from anyone: generate the spot first, or the heightmap reads as the void.
		level.getChunk(column.getX() >> 4, column.getZ() >> 4);
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
		BlockPos chest = new BlockPos(column.getX(), y - 3, column.getZ());
		level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,
				net.minecraft.core.Direction.NORTH), Block.UPDATE_ALL);
		if (level.getBlockEntity(chest) instanceof ChestBlockEntity c) {
			c.setLootTable(CACHE_LOOT, level.getSeed() ^ column.asLong());
		}
		level.setBlock(chest.above(), Blocks.GRAVEL.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(chest.above(2), Blocks.COARSE_DIRT.defaultBlockState(), Block.UPDATE_ALL);
		BlockPos mast = new BlockPos(column.getX(), y, column.getZ());
		level.setBlock(mast, Blocks.IRON_BARS.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(mast.above(), Blocks.IRON_BARS.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(mast.above(2), Blocks.LIGHTNING_ROD.weathering().weathered().defaultBlockState(), Block.UPDATE_ALL);
		return chest;
	}

	/** A badly tuned station: words drop out. */
	static Component garble(Component line, RandomSource random) {
		String s = line.getString();
		StringBuilder b = new StringBuilder();
		for (char ch : s.toCharArray()) {
			b.append(ch != ' ' && random.nextInt(3) == 0 ? '~' : ch);
		}
		return Component.literal(b.toString());
	}

	/** Test hook: forget the caches. */
	public static List<Integer> placedForTest(MinecraftServer server) {
		return new ArrayList<>(get(server).placed);
	}
}
