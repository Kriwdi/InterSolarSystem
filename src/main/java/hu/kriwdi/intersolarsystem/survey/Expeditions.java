package hu.kriwdi.intersolarsystem.survey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.BlockHitResult;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.lore.LoreItems;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.MarsSites;
import hu.kriwdi.intersolarsystem.space.MoonSites;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * Five crews who went out and never came back, each lost on its own world, each leaving three places behind: where
 * they came down (a lander, a rover, a gondola, a pod), where they made camp and found what they found, and the
 * shelter where they ended. At each one a transponder still runs; downloading it gives the crew's log (two written
 * logs and, in the shelter, the last recording to play in the radio set there), one crew member's ID tag, and points
 * the way on. The first site's signal is heard over the whole world (a wide circle on the holomap; the survey scanner's
 * signal mode narrows it to a bearing); the next ones only once the log names them.
 *
 * <p>All three found: the expedition's mission patch, and what they left in the shelter's locker.
 */
public final class Expeditions {
	public static final int SITES = 3;
	private static final int BUILD_REACH = 200;
	private static final int PLUME_REACH = 280;
	/** How far the signal mode hears a transponder: the first site's over the world, the others closer. */
	private static final int FIRST_RANGE = 4000;
	private static final int NEXT_RANGE = 900;
	/** The circles drawn on the map: the first signal, and where a log points. */
	private static final int FIRST_ZONE = 260;
	private static final int NEXT_ZONE = 90;

	/** A crew member: name and role (the role's translation key ends in it). */
	public record Crew(String name, String role) {
	}

	/**
	 * An expedition. {@code craft}: what the first site is (lander, rover, gondola, pod); {@code camp}: what stands
	 * at the second (drill, mast, borehole, shore, watch). {@code loot}: item id and count per site (A's barrel, B's
	 * crate, the shelter's locker).
	 */
	public record Expedition(int index, String id, ResourceKey<Level> dimension, int colour, String craft, String camp,
			DyeColor hull, DyeColor trim, DyeColor tent, List<Crew> crew, List<List<String>> loot) {
		public Component name() {
			return Component.translatable("expedition.intersolarsystem." + id);
		}

		public Component siteName(int site) {
			return Component.translatable("expedition.intersolarsystem." + id + ".site." + site);
		}
	}

	public static final List<Expedition> ALL = List.of(
			new Expedition(0, "selene4", ShipDimensions.MOON, 0xFFF2E6A8, "lander", "drill", DyeColor.WHITE,
					DyeColor.LIGHT_GRAY, DyeColor.WHITE,
					List.of(new Crew("Ilse Brandt", "commander"), new Crew("Tomás Ortega", "geologist"),
							new Crew("Nkem Adeyemi", "engineer")),
					List.of(List.of("intersolarsystem:oxygen_canister 2", "intersolarsystem:salvaged_circuit 3",
							"intersolarsystem:battery_cell 1"),
							List.of("minecraft:packed_ice 6", "intersolarsystem:titanium_plate 3",
									"intersolarsystem:medkit 1"),
							List.of("intersolarsystem:rare_earth_magnet 3", "intersolarsystem:uranium_fuel_rod 1",
									"intersolarsystem:oxygen_canister 4", "intersolarsystem:repair_kit 2"))),
			new Expedition(1, "ares7", ShipDimensions.MARS, 0xFFFF9A5A, "rover", "mast", DyeColor.WHITE,
					DyeColor.ORANGE, DyeColor.ORANGE,
					List.of(new Crew("Yusuf Kaya", "commander"), new Crew("Mei Lin", "medic"),
							new Crew("Rafael Duarte", "pilot")),
					List.of(List.of("intersolarsystem:oxygen_canister 2", "intersolarsystem:splint 1",
							"intersolarsystem:salvaged_circuit 2"),
							List.of("intersolarsystem:oxygen_canister 3", "intersolarsystem:antibiotics 1",
									"intersolarsystem:respirator 1"),
							List.of("intersolarsystem:medkit 2", "intersolarsystem:antibiotics 2",
									"intersolarsystem:rad_injector 2", "intersolarsystem:battery_cell 3"))),
			new Expedition(2, "vega", Worlds.EUROPA.dimension(), 0xFF8AD8FF, "lander", "borehole", DyeColor.WHITE,
					DyeColor.LIGHT_BLUE, DyeColor.LIGHT_BLUE,
					List.of(new Crew("Anja Petrova", "investigator"), new Crew("Kofi Mensah", "driller"),
							new Crew("Hana Sato", "comms")),
					List.of(List.of("intersolarsystem:rad_injector 1", "intersolarsystem:iodine_tablets 3",
							"intersolarsystem:battery_cell 1"),
							List.of("intersolarsystem:heat_pack 3", "intersolarsystem:salvaged_circuit 4",
									"intersolarsystem:oxygen_canister 2"),
							List.of("intersolarsystem:deuterium_ice 8", "intersolarsystem:rad_injector 2",
									"intersolarsystem:rare_earth_magnet 2", "intersolarsystem:repair_kit 2"))),
			new Expedition(3, "kraken", Worlds.TITAN.dimension(), 0xFFFFC34A, "gondola", "shore", DyeColor.YELLOW,
					DyeColor.GRAY, DyeColor.YELLOW,
					List.of(new Crew("Lars Ekdahl", "captain"), new Crew("Amara Okafor", "chemist"),
							new Crew("Jun Park", "balloonist")),
					List.of(List.of("intersolarsystem:heat_pack 2", "intersolarsystem:oxygen_canister 2",
							"intersolarsystem:salvaged_circuit 2"),
							List.of("intersolarsystem:tholin_resin 4", "intersolarsystem:heat_pack 3",
									"intersolarsystem:repair_kit 1"),
							List.of("intersolarsystem:tholin_resin 8", "intersolarsystem:heat_pack 4",
									"intersolarsystem:battery_cell 3", "intersolarsystem:titanium_plate 6"))),
			new Expedition(4, "longnight", Worlds.PROXIMA_D.dimension(), 0xFFC9A7FF, "pod", "watch",
					DyeColor.LIGHT_GRAY, DyeColor.CYAN, DyeColor.GRAY,
					List.of(new Crew("Odile Marchand", "commander"), new Crew("Ravi Iyer", "linguist"),
							new Crew("Senna Holt", "pilot")),
					List.of(List.of("intersolarsystem:oxygen_canister 2", "intersolarsystem:battery_cell 2",
							"intersolarsystem:salvaged_circuit 3"),
							List.of("intersolarsystem:graviton_chip 3", "intersolarsystem:lumen_fruit 2",
									"intersolarsystem:medkit 1"),
							List.of("intersolarsystem:graviton_chip 10", "intersolarsystem:flare_shard 4",
									"intersolarsystem:cryo_pearl 3", "intersolarsystem:rare_earth_magnet 2"))));

	// ---- saved state: where each site was built (its transponder), and what each player has found

	public static final class State extends SavedData {
		private record Saved(Map<String, BlockPos> beacons, List<Found> found) {
			static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
					Codec.unboundedMap(Codec.STRING, BlockPos.CODEC).fieldOf("beacons").forGetter(Saved::beacons),
					Found.CODEC.listOf().fieldOf("found").forGetter(Saved::found)).apply(i, Saved::new));
		}

		private record Found(UUID id, int bits) {
			static final Codec<Found> CODEC = RecordCodecBuilder.create(i -> i.group(
					UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(Found::id),
					Codec.INT.fieldOf("bits").forGetter(Found::bits)).apply(i, Found::new));
		}

		public static final Codec<State> CODEC = Saved.CODEC.xmap(s -> {
			State st = new State();
			st.beacons.putAll(s.beacons());
			s.found().forEach(f -> st.found.put(f.id(), f.bits()));
			return st;
		}, st -> new Saved(Map.copyOf(st.beacons), st.found.entrySet().stream()
				.map(e -> new Found(e.getKey(), e.getValue())).toList()));
		public static final SavedDataType<State> TYPE = new SavedDataType<>(ModIds.id("expeditions"), State::new,
				CODEC, null);

		final Map<String, BlockPos> beacons = new HashMap<>();
		final Map<UUID, Integer> found = new HashMap<>();

		public static State get(MinecraftServer server) {
			return server.getDataStorage().computeIfAbsent(TYPE);
		}

		public BlockPos beacon(Expedition e, int site) {
			return beacons.get(e.id() + ":" + site);
		}

		public int found(UUID player) {
			return found.getOrDefault(player, 0);
		}
	}

	/** The most sites of one expedition any one of the crew has found (the objective's progress). */
	public static int bestSites(MinecraftServer server) {
		int best = 0;
		for (int bits : State.get(server).found.values()) {
			for (Expedition e : ALL) {
				int n = 0;
				for (int s = 0; s < SITES; s++) {
					n += found(bits, e, s) ? 1 : 0;
				}
				best = Math.max(best, n);
			}
		}
		return best;
	}

	public static boolean found(int bits, Expedition e, int site) {
		return (bits & (1 << (e.index() * SITES + site))) != 0;
	}

	public static boolean complete(int bits, Expedition e) {
		return found(bits, e, 0) && found(bits, e, 1) && found(bits, e, 2);
	}

	private Expeditions() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(Expeditions::tick);
	}

	// ---- where the sites are

	/** Where an expedition's crew set out from: the world's landing zone. */
	static int[] origin(Expedition e) {
		if (e.dimension().equals(ShipDimensions.MOON)) {
			return MoonSites.LANDING_ZONE;
		}
		if (e.dimension().equals(ShipDimensions.MARS)) {
			return MarsSites.LANDING_ZONE;
		}
		Worlds.World w = Worlds.byDimension(e.dimension()).orElseThrow();
		return new int[] {w.landX(), w.landZ()};
	}

	/**
	 * A site's planned column (the same for the same seed): the craft 380-520 blocks from the landing zone, the camp
	 * 260-360 on, the shelter 200-300 beyond, each leg turning at most 70 degrees, all kept well inside the border.
	 */
	public static int[] plan(long seed, Expedition e, int site, int border) {
		RandomSource r = RandomSource.create(seed ^ (0xE4FED1L * (e.index() + 3)));
		int[] at = origin(e);
		double x = at[0];
		double z = at[1];
		double heading = r.nextDouble() * Math.PI * 2.0;
		double limit = border / 2.0 - 160.0;
		for (int i = 0; i <= site; i++) {
			double d = i == 0 ? 380 + r.nextInt(140) : i == 1 ? 260 + r.nextInt(100) : 200 + r.nextInt(100);
			if (i > 0) {
				heading += (r.nextDouble() - 0.5) * Math.toRadians(140);
			}
			double nx = x + Math.sin(heading) * d;
			double nz = z - Math.cos(heading) * d;
			// Turn back from the border.
			if (Math.abs(nx) > limit || Math.abs(nz) > limit) {
				heading += Math.PI;
				nx = x + Math.sin(heading) * d;
				nz = z - Math.cos(heading) * d;
			}
			x = Math.max(-limit, Math.min(limit, nx));
			z = Math.max(-limit, Math.min(limit, nz));
		}
		return new int[] {(int) Math.round(x), (int) Math.round(z)};
	}

	public static int[] plan(ServerLevel level, Expedition e, int site) {
		return plan(level.getSeed(), e, site, (int) level.getWorldBorder().getSize());
	}

	/** Where a site is: its transponder once built, else the planned column. */
	public static BlockPos where(ServerLevel level, Expedition e, int site) {
		BlockPos b = State.get(level.getServer()).beacon(e, site);
		if (b != null) {
			return b;
		}
		int[] p = plan(level, e, site);
		return new BlockPos(p[0], level.getSeaLevel(), p[1]);
	}

	/** The circle drawn round a site not yet found: offset so the site is somewhere inside, not at its middle. */
	static int[] zone(ServerLevel level, Expedition e, int site) {
		BlockPos at = where(level, e, site);
		int radius = site == 0 ? FIRST_ZONE : NEXT_ZONE;
		RandomSource r = RandomSource.create(level.getSeed() ^ (e.index() * 31L + site * 7L));
		double a = r.nextDouble() * Math.PI * 2.0;
		double d = radius * (0.25 + r.nextDouble() * 0.45);
		return new int[] {(int) Math.round(at.getX() + Math.cos(a) * d), (int) Math.round(at.getZ() + Math.sin(a) * d),
				radius};
	}

	public static List<Expedition> on(Level level) {
		return ALL.stream().filter(e -> e.dimension().equals(level.dimension())).toList();
	}

	/** The next site of an expedition a player has not found and has a lead on (the first is always heard). */
	static int lead(int bits, Expedition e) {
		for (int s = 0; s < SITES; s++) {
			if (!found(bits, e, s)) {
				return s == 0 || found(bits, e, s - 1) ? s : -1;
			}
		}
		return -1;
	}

	// ---- ticking: building near players, the plumes

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 7) {
			return;
		}
		State state = State.get(server);
		for (Expedition e : ALL) {
			ServerLevel level = server.getLevel(e.dimension());
			if (level == null || level.players().isEmpty()) {
				continue;
			}
			for (int s = 0; s < SITES; s++) {
				int[] p = plan(level, e, s);
				for (ServerPlayer player : level.players()) {
					double d = Math.hypot(player.getX() - p[0], player.getZ() - p[1]);
					if (state.beacon(e, s) == null && d < BUILD_REACH) {
						build(level, e, s);
					}
					BlockPos b = state.beacon(e, s);
					int bits = state.found(player.getUUID());
					if (b != null && d < PLUME_REACH && !found(bits, e, s) && lead(bits, e) == s) {
						plume(level, player, b, e.colour());
					}
				}
			}
		}
	}

	/** A slow column of light over a transponder (a red flare overhead), for those who still have it to find. */
	private static void plume(ServerLevel level, ServerPlayer player, BlockPos at, int colour) {
		DustParticleOptions dust = new DustParticleOptions(colour & 0xFFFFFF, 2.2F);
		for (int k = 0; k < 7; k++) {
			level.sendParticles(player, dust, true, true, at.getX() + 0.5, at.getY() + 5 + k * 5, at.getZ() + 0.5, 3,
					0.2, 2.0, 0.2, 0.0);
		}
		if (level.getGameTime() % 160 < 40) {
			level.sendParticles(player, ParticleTypes.FIREWORK, true, true, at.getX() + 0.5, at.getY() + 40,
					at.getZ() + 0.5, 6, 0.4, 0.4, 0.4, 0.02);
		}
	}

	/** Builds a site now, wherever the players are (tests and the command). */
	public static BlockPos ensure(ServerLevel level, Expedition e, int site) {
		BlockPos b = State.get(level.getServer()).beacon(e, site);
		return b != null ? b : build(level, e, site);
	}

	// ---- building

	/** The ground at a column (above Titan's seas; on the deck of the world's surface elsewhere). */
	public static BlockPos ground(ServerLevel level, int x, int z) {
		level.getChunk(x >> 4, z >> 4);
		// WORLD_SURFACE: the motion-blocking maps read 0 on the airless worlds' generated ground. Down through
		// leaves, plants and snow to what can be stood on.
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE,
				x, z) - 1, z);
		while (p.getY() > level.getMinY()) {
			BlockState s = level.getBlockState(p);
			if (!s.isAir() && !s.is(net.minecraft.tags.BlockTags.LEAVES) && !s.canBeReplaced()
					&& s.isSolid() || !s.getFluidState().isEmpty()) {
				break;
			}
			p.move(Direction.DOWN);
		}
		return p.immutable().above();
	}

	/** A column near the planned one standing out of the sea (Titan's seas; elsewhere the planned one). */
	static BlockPos land(ServerLevel level, int x, int z) {
		Worlds.World w = Worlds.byDimension(level.dimension()).orElse(null);
		// Deep enough under a site for the shelter dug in beneath it, and never an empty column.
		int floor = Math.max(w == null ? Integer.MIN_VALUE : Worlds.siteFloor(w), level.getMinY() + 12);
		BlockPos g = ground(level, x, z);
		if (g.getY() > floor && level.getBlockState(g.below()).getFluidState().isEmpty()) {
			return g;
		}
		for (int ring = 8; ring <= 160; ring += 8) {
			for (int k = 0; k < 16; k++) {
				double a = Math.PI * 2.0 * k / 16.0;
				BlockPos c = ground(level, x + (int) Math.round(Math.cos(a) * ring),
						z + (int) Math.round(Math.sin(a) * ring));
				if (c.getY() > floor && level.getBlockState(c.below()).getFluidState().isEmpty()) {
					return c;
				}
			}
		}
		return g.getY() > floor ? g : new BlockPos(x, floor + 1, z);
	}

	static BlockPos build(ServerLevel level, Expedition e, int site) {
		int[] p = plan(level, e, site);
		for (int cx = (p[0] - 180) >> 4; cx <= (p[0] + 180) >> 4; cx += 2) {
			// The ring search for land may reach out: load what it may need, sparsely.
			level.getChunk(cx, p[1] >> 4);
		}
		BlockPos g = land(level, p[0], p[1]);
		for (int cx = (g.getX() - 24) >> 4; cx <= (g.getX() + 24) >> 4; cx++) {
			for (int cz = (g.getZ() - 24) >> 4; cz <= (g.getZ() + 24) >> 4; cz++) {
				level.getChunk(cx, cz);
			}
		}
		RandomSource r = RandomSource.create(level.getSeed() ^ (e.index() * 977L + site * 131L));
		Direction facing = Direction.from2DDataValue(r.nextInt(4));
		BlockPos beacon = switch (site) {
			case 0 -> craft(level, g, facing, e, r);
			case 1 -> camp(level, g, facing, e, r);
			default -> shelter(level, g, facing, e, r);
		};
		State state = State.get(level.getServer());
		state.beacons.put(e.id() + ":" + site, beacon);
		state.setDirty();
		return beacon;
	}

	private static void set(ServerLevel level, BlockPos p, BlockState s) {
		level.setBlock(p, s, 2);
	}

	private static BlockState hull(Expedition e) {
		return Blocks.CONCRETE.pick(e.hull()).defaultBlockState();
	}

	private static BlockState trim(Expedition e) {
		return Blocks.CONCRETE.pick(e.trim()).defaultBlockState();
	}

	private static BlockState beaconState(Direction facing) {
		return Survey.TRANSPONDER.defaultBlockState();
	}

	/** Fills a container with the site's loot. */
	private static void stock(ServerLevel level, BlockPos at, Expedition e, int site, RandomSource r) {
		if (!(level.getBlockEntity(at) instanceof Container box)) {
			return;
		}
		int slot = 0;
		for (String line : e.loot().get(site)) {
			String[] parts = line.split(" ");
			Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(parts[0]));
			if (item == null || item == net.minecraft.world.item.Items.AIR) {
				continue;
			}
			box.setItem(slot, new ItemStack(item, Integer.parseInt(parts[1])));
			slot += 2 + r.nextInt(3);
		}
	}

	/** Scorched ground and scattered panels round a crash. */
	private static void scatter(ServerLevel level, BlockPos g, Expedition e, RandomSource r, int n, int spread) {
		for (int i = 0; i < n; i++) {
			BlockPos c = ground(level, g.getX() + r.nextInt(spread * 2 + 1) - spread,
					g.getZ() + r.nextInt(spread * 2 + 1) - spread);
			if (!level.getBlockState(c).isAir()) {
				continue;
			}
			BlockState s = switch (r.nextInt(5)) {
				case 0 -> Blocks.IRON_TRAPDOOR.defaultBlockState();
				case 1 -> Blocks.DAYLIGHT_DETECTOR.defaultBlockState();
				case 2 -> trim(e);
				case 3 -> Blocks.IRON_BARS.defaultBlockState();
				default -> Blocks.BLACKSTONE.defaultBlockState();
			};
			set(level, c, s);
		}
		for (int i = 0; i < n * 2; i++) {
			BlockPos c = ground(level, g.getX() + r.nextInt(9) - 4, g.getZ() + r.nextInt(9) - 4).below();
			if (level.getBlockState(c).isSolid()) {
				set(level, c, r.nextBoolean() ? Blocks.BLACKSTONE.defaultBlockState()
						: Blocks.BASALT.defaultBlockState());
			}
		}
	}

	/** A hollow box (floor, walls, roof) from a corner, {@code len} along {@code facing}; a door gap at the front. */
	private static void box(ServerLevel level, BlockPos corner, Direction facing, int len, int wid, int hei,
			BlockState wall, BlockState stripe, BlockState floor) {
		Direction side = facing.getClockWise();
		for (int a = 0; a < len; a++) {
			for (int b = 0; b < wid; b++) {
				for (int h = 0; h < hei; h++) {
					BlockPos p = corner.relative(facing, a).relative(side, b).above(h);
					boolean edge = a == 0 || a == len - 1 || b == 0 || b == wid - 1 || h == 0 || h == hei - 1;
					if (!edge) {
						set(level, p, Blocks.AIR.defaultBlockState());
					} else if (h == 0) {
						set(level, p, floor);
					} else {
						set(level, p, h == 1 ? stripe : wall);
					}
				}
			}
		}
	}

	/** The first site: what brought them down. The transponder by its controls, a barrel of what was aboard. */
	static BlockPos craft(ServerLevel level, BlockPos g, Direction facing, Expedition e, RandomSource r) {
		Direction side = facing.getClockWise();
		BlockState glass = Blocks.STAINED_GLASS.pick(e.trim()).defaultBlockState();
		BlockPos inside;
		switch (e.craft()) {
			case "rover" -> {
				// On its back in the sand: the cabin upside down, wheels in the air.
				BlockPos c = g.below();
				box(level, c, facing, 7, 5, 4, hull(e), trim(e), hull(e));
				for (int a : new int[] {1, 5}) {
					for (int b : new int[] {-1, 5}) {
						BlockPos w = c.relative(facing, a).relative(side, b).above(3);
						set(level, w, Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState());
						set(level, w.above(), Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState());
					}
				}
				set(level, c.relative(facing, 6).relative(side, 2).above(2), glass);
				// The door, wrenched open.
				set(level, c.relative(side, 2).above(1), Blocks.AIR.defaultBlockState());
				set(level, c.relative(side, 2).above(2), Blocks.AIR.defaultBlockState());
				inside = c.relative(facing, 3).relative(side, 2).above(1);
			}
			case "gondola" -> {
				// A gondola on its side; the torn envelope draped over the ground for twenty blocks.
				box(level, g, facing, 6, 5, 4, hull(e), trim(e), Blocks.SPRUCE_PLANKS.defaultBlockState());
				set(level, g.relative(side, 2).above(1), Blocks.AIR.defaultBlockState());
				set(level, g.relative(side, 2).above(2), Blocks.AIR.defaultBlockState());
				set(level, g.relative(facing, 5).relative(side, 2).above(2), glass);
				BlockState cloth = Blocks.WOOL.pick(e.tent()).defaultBlockState();
				for (int k = 0; k < 120; k++) {
					int a = 6 + r.nextInt(18);
					int b = r.nextInt(13) - 4;
					BlockPos c = ground(level, g.relative(facing, a).relative(side, b).getX(),
							g.relative(facing, a).relative(side, b).getZ());
					if (level.getBlockState(c).isAir() && r.nextFloat() < 0.7F) {
						set(level, c, Blocks.CARPET.pick(e.tent()).defaultBlockState());
					} else if (level.getBlockState(c).isAir()) {
						set(level, c, cloth);
					}
				}
				for (int k = 0; k < 6; k++) {
					set(level, g.relative(facing, 6 + k).above(4 - Math.min(3, k / 2)),
							Blocks.IRON_CHAIN.defaultBlockState());
				}
				inside = g.relative(facing, 3).relative(side, 2).above(1);
			}
			case "pod" -> {
				// A pod on a broken skid, tipped into the rock.
				BlockPos c = g.below();
				for (int dx = -2; dx <= 2; dx++) {
					for (int dy = 0; dy <= 4; dy++) {
						for (int dz = -2; dz <= 2; dz++) {
							double d = Math.sqrt(dx * dx + (dy - 2) * (dy - 2) * 1.2 + dz * dz);
							if (d > 2.7) {
								continue;
							}
							BlockPos p = c.offset(dx, dy, dz);
							set(level, p, d > 1.7 ? (dy == 3 ? glass : (dx + dz) % 2 == 0 ? hull(e) : trim(e))
									: Blocks.AIR.defaultBlockState());
						}
					}
				}
				set(level, c.above(1).relative(facing, 2), Blocks.AIR.defaultBlockState());
				set(level, c.above(2).relative(facing, 2), Blocks.AIR.defaultBlockState());
				for (int k = 1; k <= 3; k++) {
					set(level, c.relative(side, 3).relative(facing.getOpposite(), k - 1), Blocks.IRON_BARS
							.defaultBlockState());
				}
				inside = c.above(1).relative(facing.getOpposite());
			}
			default -> {
				// A lander on three legs, the fourth crushed into a hole: the body sits a block lower at one corner.
				for (int leg = 0; leg < 4; leg++) {
					int a = leg < 2 ? -1 : 5;
					int b = leg % 2 == 0 ? -1 : 5;
					BlockPos foot = g.relative(facing, a).relative(side, b);
					if (leg == 3) {
						set(level, foot.below(), Blocks.AIR.defaultBlockState());
						set(level, foot.below(2), Blocks.AIR.defaultBlockState());
						set(level, foot.below(2), Blocks.IRON_BARS.defaultBlockState());
						continue;
					}
					for (int h = 0; h < 2; h++) {
						set(level, foot.above(h), Blocks.IRON_BARS.defaultBlockState());
					}
				}
				box(level, g.above(2), facing, 5, 5, 4, hull(e), trim(e), Blocks.POLISHED_ANDESITE.defaultBlockState());
				// Sagging toward the broken leg.
				set(level, g.above(2).relative(facing, 4).relative(side, 4), Blocks.AIR.defaultBlockState());
				set(level, g.above(1).relative(facing, 4).relative(side, 4), hull(e));
				// Gold foil on the descent stage, the hatch and its ladder.
				for (int a = 0; a < 5; a++) {
					set(level, g.above(2).relative(facing, a).relative(side, -1),
							Blocks.DYED_TERRACOTTA.pick(DyeColor.YELLOW).defaultBlockState());
				}
				set(level, g.above(3).relative(side, 2), Blocks.AIR.defaultBlockState());
				set(level, g.above(4).relative(side, 2), Blocks.AIR.defaultBlockState());
				for (int h = 0; h < 3; h++) {
					set(level, g.above(h).relative(facing.getOpposite()).relative(side, 2), Blocks.LADDER
							.defaultBlockState().setValue(LadderBlock.FACING, facing.getOpposite()));
				}
				set(level, g.above(5).relative(facing, 2).relative(side, 2), glass);
				set(level, g.above(6).relative(facing, 2).relative(side, 2), Blocks.END_ROD.defaultBlockState());
				inside = g.above(3).relative(facing, 2).relative(side, 2);
			}
		}
		BlockPos beacon = inside.relative(facing, 1);
		set(level, beacon.below(), trim(e));
		set(level, beacon, beaconState(facing));
		BlockPos barrel = inside.relative(facing.getOpposite(), 1);
		if (level.getBlockState(barrel).isAir()) {
			set(level, barrel, Blocks.BARREL.defaultBlockState());
			stock(level, barrel, e, 0, r);
		}
		scatter(level, g, e, r, 10, 9);
		return beacon;
	}

	/** A tent: a wool ridge over a floor, open at one end. */
	private static void tent(ServerLevel level, BlockPos g, Direction facing, Expedition e) {
		Direction side = facing.getClockWise();
		BlockState cloth = Blocks.WOOL.pick(e.tent()).defaultBlockState();
		for (int a = 0; a < 5; a++) {
			for (int b = -2; b <= 2; b++) {
				BlockPos base = g.relative(facing, a).relative(side, b);
				int h = 2 - Math.abs(b);
				for (int y = 0; y <= 2; y++) {
					BlockPos p = base.above(y);
					boolean wall = y == h || (a == 4 && y < h);
					set(level, p, wall ? cloth : Blocks.AIR.defaultBlockState());
				}
			}
		}
	}

	/** The second site: their camp and what they worked at. The transponder on a crate in the tent. */
	static BlockPos camp(ServerLevel level, BlockPos g, Direction facing, Expedition e, RandomSource r) {
		Direction side = facing.getClockWise();
		tent(level, g, facing, e);
		BlockPos crate = g.relative(facing, 3);
		set(level, crate, Blocks.BARREL.defaultBlockState());
		stock(level, crate, e, 1, r);
		BlockPos beacon = g.relative(facing, 2).relative(side, 1);
		set(level, beacon.below(), trim(e));
		set(level, beacon, beaconState(facing));
		BlockPos work = ground(level, g.relative(side, 7).getX(), g.relative(side, 7).getZ());
		switch (e.camp()) {
			case "drill" -> {
				// A drill tower over its hole, the chain still down it; ice cores racked beside it.
				for (int h = 0; h < 7; h++) {
					set(level, work.relative(facing).above(h), Blocks.IRON_BARS.defaultBlockState());
					set(level, work.relative(facing.getOpposite()).above(h), Blocks.IRON_BARS.defaultBlockState());
				}
				set(level, work.above(6), Blocks.IRON_BLOCK.defaultBlockState());
				for (int d = 0; d < 9; d++) {
					set(level, work.below(d), d < 6 ? Blocks.IRON_CHAIN.defaultBlockState()
							: Blocks.AIR.defaultBlockState());
				}
				for (int y = 1; y < 6; y++) {
					set(level, work.above(y), Blocks.IRON_CHAIN.defaultBlockState());
				}
				set(level, work.below(9), Blocks.PACKED_ICE.defaultBlockState());
				for (int k = 0; k < 4; k++) {
					set(level, work.relative(side, 2).relative(facing, k - 2), Blocks.PACKED_ICE.defaultBlockState());
				}
			}
			case "mast" -> {
				// A weather mast, its vane still turning (an end rod), supply crates round its foot.
				for (int h = 0; h < 8; h++) {
					set(level, work.above(h), Blocks.IRON_BARS.defaultBlockState());
				}
				set(level, work.above(8), Blocks.DAYLIGHT_DETECTOR.defaultBlockState());
				set(level, work.above(9), Blocks.END_ROD.defaultBlockState());
				set(level, work.relative(facing).above(6), Blocks.END_ROD.defaultBlockState());
				set(level, work.relative(side), Blocks.BARREL.defaultBlockState());
				set(level, work.relative(side.getOpposite()), Blocks.BARREL.defaultBlockState());
			}
			case "borehole" -> {
				// The borehole: a winch over a shaft into the ice, a ladder down it to a small melt chamber.
				set(level, work.above(), Blocks.GRINDSTONE.defaultBlockState());
				set(level, work.relative(side).above(), trim(e));
				for (int d = 1; d <= 16; d++) {
					set(level, work.relative(facing).below(d - 1), Blocks.AIR.defaultBlockState());
					set(level, work.relative(facing, 2).below(d - 1), Blocks.LADDER.defaultBlockState()
							.setValue(LadderBlock.FACING, facing.getOpposite()));
				}
				BlockPos melt = work.relative(facing).below(16);
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						for (int dy = 0; dy < 3; dy++) {
							set(level, melt.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
						}
						set(level, melt.offset(dx, -1, dz), Blocks.BLUE_ICE.defaultBlockState());
					}
				}
				set(level, melt.offset(1, 0, 1), Blocks.LANTERN.defaultBlockState());
			}
			case "shore" -> {
				// A boat pulled up on the shore, its net spread out to dry.
				for (int a = 0; a < 5; a++) {
					for (int b = -1; b <= 1; b++) {
						BlockPos p = work.relative(facing, a).relative(side, b);
						boolean edge = b != 0 || a == 0 || a == 4;
						set(level, p, edge ? Blocks.SPRUCE_PLANKS.defaultBlockState()
								: Blocks.SPRUCE_SLAB.defaultBlockState());
					}
				}
				for (int k = 0; k < 6; k++) {
					set(level, work.relative(side, 3).relative(facing, k - 1), Blocks.COBWEB.defaultBlockState());
				}
			}
			default -> {
				// A watch post facing the horizon: a tripod, a lectern of notes, a lamp left on.
				for (int h = 0; h < 3; h++) {
					set(level, work.above(h), Blocks.END_ROD.defaultBlockState());
				}
				set(level, work.relative(side), Blocks.LECTERN.defaultBlockState());
				set(level, work.relative(side.getOpposite()), Blocks.LANTERN.defaultBlockState());
			}
		}
		// The camp's lamp and a dead campfire ring.
		set(level, g.relative(side, -3), Blocks.LANTERN.defaultBlockState());
		for (Direction d : Direction.Plane.HORIZONTAL) {
			set(level, g.relative(facing.getOpposite(), 3).relative(d), Blocks.COBBLESTONE_SLAB.defaultBlockState());
		}
		return beacon;
	}

	/**
	 * The third site: a shelter dug in under the ground, a mast over its hatch, a ladder down. Three bunks, the radio
	 * set the last recording plays in, a suit on its stand, the locker of what they kept.
	 */
	static BlockPos shelter(ServerLevel level, BlockPos g, Direction facing, Expedition e, RandomSource r) {
		Direction side = facing.getClockWise();
		int floor = Math.max(g.getY() - 8, level.getMinY() + 2);
		BlockPos corner = new BlockPos(g.getX(), floor, g.getZ());
		// The room: 9 long, 6 wide, 4 high inside a shell.
		for (int a = -1; a <= 9; a++) {
			for (int b = -1; b <= 6; b++) {
				for (int h = -1; h <= 4; h++) {
					BlockPos p = corner.relative(facing, a).relative(side, b).above(h);
					boolean shell = a == -1 || a == 9 || b == -1 || b == 6 || h == -1 || h == 4;
					if (shell) {
						set(level, p, h == -1 ? Blocks.POLISHED_ANDESITE.defaultBlockState()
								: h == 1 && (a == -1 || a == 9) ? trim(e) : hull(e));
					} else {
						set(level, p, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		// The hatch shaft from the surface to the room's corner, with a ladder.
		BlockPos shaft = corner.relative(side, 1);
		for (int y = floor; y <= g.getY() + 1; y++) {
			BlockPos p = new BlockPos(shaft.getX(), y, shaft.getZ());
			set(level, p, Blocks.AIR.defaultBlockState());
			if (y > floor + 3) {
				set(level, p.relative(facing.getOpposite()), hull(e));
			}
			if (y < g.getY() + 1) {
				set(level, p, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing));
			}
		}
		set(level, new BlockPos(shaft.getX(), g.getY(), shaft.getZ()), Blocks.IRON_TRAPDOOR.defaultBlockState()
				.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, facing));
		// The mast over the hatch, so it is found.
		BlockPos mast = ground(level, shaft.relative(side, 2).getX(), shaft.relative(side, 2).getZ());
		for (int h = 0; h < 6; h++) {
			set(level, mast.above(h), Blocks.IRON_BARS.defaultBlockState());
		}
		set(level, mast.above(6), Blocks.END_ROD.defaultBlockState());
		set(level, mast.above(5).relative(facing), Blocks.END_ROD.defaultBlockState());
		// Bunks along the back wall.
		for (int k = 0; k < 3; k++) {
			BlockPos foot = corner.relative(facing, 1 + k * 3).relative(side, 4);
			BlockState bed = Blocks.BED.pick(e.tent()).defaultBlockState().setValue(BedBlock.FACING, side);
			set(level, foot, bed.setValue(BedBlock.PART, BedPart.FOOT));
			set(level, foot.relative(side), bed.setValue(BedBlock.PART, BedPart.HEAD));
		}
		// The radio set (the deck for the last tape), the transponder beside it; a table; lamps.
		BlockPos radio = corner.relative(facing, 8).relative(side, 2);
		set(level, radio, hu.kriwdi.intersolarsystem.content.UrbanBlocks.RADIO_SET.defaultBlockState());
		BlockPos beacon = corner.relative(facing, 8).relative(side, 3);
		set(level, beacon, beaconState(facing));
		set(level, corner.relative(facing, 5).relative(side, 1), Blocks.SPRUCE_SLAB.defaultBlockState());
		set(level, corner.relative(facing, 2).above(3).relative(side, 2), Blocks.LANTERN.defaultBlockState()
				.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
		set(level, corner.relative(facing, 6).above(3).relative(side, 2), Blocks.SOUL_LANTERN.defaultBlockState()
				.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
		BlockPos locker = corner.relative(facing, 8).relative(side, 5);
		set(level, locker, Blocks.CHEST.defaultBlockState());
		stock(level, locker, e, 2, r);
		// A suit on its stand by the hatch, its visor cracked.
		ArmorStand stand = new ArmorStand(level, corner.relative(facing, 3).relative(side, 1).getX() + 0.5, floor,
				corner.relative(facing, 3).relative(side, 1).getZ() + 0.5);
		stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SPACE_HELMET));
		stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.SPACE_SUIT));
		stand.setYRot(side.toYRot());
		stand.setNoBasePlate(true);
		level.addFreshEntity(stand);
		return beacon;
	}

	// ---- the transponder

	public static class Transponder extends Block {
		public Transponder(BlockBehaviour.Properties properties) {
			super(properties);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
				BlockHitResult hit) {
			if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
				download(sl, pos, sp);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
			if (level.getGameTime() % 20 < 4) {
				level.addParticle(new DustParticleOptions(0xFF3A2E, 0.9F), pos.getX() + 0.5, pos.getY() + 0.9,
						pos.getZ() + 0.5, 0.0, 0.0, 0.0);
			}
		}
	}

	/** Which site a transponder is (by where it stands), or null. */
	static int[] siteAt(ServerLevel level, BlockPos pos) {
		State state = State.get(level.getServer());
		for (Expedition e : on(level)) {
			for (int s = 0; s < SITES; s++) {
				BlockPos b = state.beacon(e, s);
				if (b != null && b.distSqr(pos) < 4) {
					return new int[] {e.index(), s};
				}
			}
		}
		return null;
	}

	/** A player downloads a transponder: the log, a crew tag, the way on; the patch when all three are found. */
	static void download(ServerLevel level, BlockPos pos, ServerPlayer player) {
		int[] at = siteAt(level, pos);
		if (at == null) {
			player.sendOverlayMessage(Component.translatable("expedition.intersolarsystem.dead_beacon"));
			return;
		}
		Expedition e = ALL.get(at[0]);
		int site = at[1];
		State state = State.get(level.getServer());
		int bits = state.found(player.getUUID());
		if (found(bits, e, site)) {
			player.sendOverlayMessage(Component.translatable("expedition.intersolarsystem.downloaded"));
			return;
		}
		boolean first = bits == 0;
		bits |= 1 << (e.index() * SITES + site);
		state.found.put(player.getUUID(), bits);
		state.setDirty();
		ItemStack log = LoreItems.with(new ItemStack(site == 2 ? ModItems.DATA_TAPE : ModItems.NOTE),
				"exp_" + e.id() + "_" + site);
		give(player, log);
		give(player, tag(e, site));
		level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.2F);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20,
				0.3, 0.3, 0.3, 0.1);
		player.sendSystemMessage(Component.translatable("expedition.intersolarsystem.found", e.name(),
				e.siteName(site), e.crew().get(site).name()).withStyle(ChatFormatting.GOLD));
		if (first) {
			ModAdvancements.award(player, "expedition/first");
		}
		if (site < 2 && !found(bits, e, site + 1)) {
			// The log names the next place: a rough bearing and distance.
			BlockPos next = where(level, e, site + 1);
			int d = (int) Math.round(Math.hypot(next.getX() - pos.getX(), next.getZ() - pos.getZ()) / 50.0) * 50;
			player.sendSystemMessage(Component.translatable("expedition.intersolarsystem.lead", e.siteName(site + 1),
					Math.max(50, d), Scanner.point(pos, next)).withStyle(ChatFormatting.YELLOW));
		}
		if (site == 2) {
			player.sendSystemMessage(Component.translatable("expedition.intersolarsystem.tape_hint")
					.withStyle(ChatFormatting.GRAY));
		}
		if (complete(bits, e)) {
			give(player, patch(e));
			ModAdvancements.award(player, "expedition/" + e.id());
			player.sendSystemMessage(Component.translatable("expedition.intersolarsystem.complete", e.name())
					.withStyle(ChatFormatting.LIGHT_PURPLE));
			boolean all = ALL.stream().allMatch(x -> complete(state.found(player.getUUID()), x));
			if (all) {
				ModAdvancements.award(player, "expedition/all");
			}
		}
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.spawnAtLocation(player.level(), stack);
		}
	}

	/** A crew member's ID tag: name, role, expedition. */
	public static ItemStack tag(Expedition e, int member) {
		Crew c = e.crew().get(member);
		ItemStack stack = new ItemStack(Survey.CREW_TAG);
		stack.set(DataComponents.ITEM_NAME, Component.translatable("item.intersolarsystem.crew_tag.named", c.name()));
		stack.set(DataComponents.LORE, new ItemLore(List.of(
				Component.translatable("expedition.intersolarsystem.role." + c.role()).withStyle(ChatFormatting.GRAY),
				e.name().copy().withStyle(ChatFormatting.DARK_AQUA))));
		return stack;
	}

	public static ItemStack patch(Expedition e) {
		ItemStack stack = new ItemStack(Survey.MISSION_PATCH);
		stack.set(DataComponents.ITEM_NAME, Component.translatable("item.intersolarsystem.mission_patch.named",
				e.name()));
		stack.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable(
				"expedition.intersolarsystem." + e.id() + ".motto").withStyle(ChatFormatting.GRAY))));
		return stack;
	}

	// ---- the map and the scanner's signal mode

	static void markers(ServerPlayer player, ServerLevel level, List<SurveyPayloads.Marker> out) {
		int bits = State.get(level.getServer()).found(player.getUUID());
		for (Expedition e : on(level)) {
			for (int s = 0; s < SITES; s++) {
				if (found(bits, e, s)) {
					BlockPos b = where(level, e, s);
					out.add(new SurveyPayloads.Marker(HoloMap.EXPEDITION, b.getX(), b.getZ(), 0, e.colour(), -1,
							e.siteName(s), Component.translatable("expedition.intersolarsystem.marker_found",
									e.name(), e.crew().get(s).name())));
				} else if (lead(bits, e) == s) {
					int[] z = zone(level, e, s);
					out.add(new SurveyPayloads.Marker(HoloMap.SIGNAL, z[0], z[1], z[2], e.colour(), -1,
							s == 0 ? Component.translatable("expedition.intersolarsystem.signal")
									: e.siteName(s),
							Component.translatable(s == 0 ? "expedition.intersolarsystem.signal_detail"
									: "expedition.intersolarsystem.lead_detail", e.name())));
				}
			}
		}
	}

	/** Signal mode: what transponders the survey scanner hears from here, nearest first; the guide to the nearest. */
	static void signal(ServerPlayer player) {
		ServerLevel level = player.level();
		int bits = State.get(level.getServer()).found(player.getUUID());
		BlockPos from = player.blockPosition();
		record Heard(Expedition e, int site, BlockPos at, double d) {
		}
		List<Heard> heard = new ArrayList<>();
		for (Expedition e : on(level)) {
			int s = lead(bits, e);
			if (s < 0) {
				continue;
			}
			BlockPos at = where(level, e, s);
			double d = Math.hypot(at.getX() - from.getX(), at.getZ() - from.getZ());
			if (d <= (s == 0 ? FIRST_RANGE : NEXT_RANGE)) {
				heard.add(new Heard(e, s, at, d));
			}
		}
		heard.sort(java.util.Comparator.comparingDouble(Heard::d));
		ConsolePanel p = ConsolePanel.of(Component.translatable("scanner.intersolarsystem.signal_title"));
		p.sub(Component.translatable("scanner.intersolarsystem.signal_sub", heard.size()));
		if (heard.isEmpty()) {
			p.line(ConsolePanel.Tone.HINT, Component.translatable("scanner.intersolarsystem.static"));
		}
		for (Heard h : heard) {
			// Far off, the bearing only; within 600 blocks, the distance too.
			int d = (int) Math.round(h.d());
			Component where = d > 600 ? Component.translatable("scanner.intersolarsystem.signal_far",
					Scanner.point(from, h.at())) : Component.translatable("scanner.intersolarsystem.signal_near",
							d, Scanner.point(from, h.at()));
			p.line(d > 600 ? ConsolePanel.Tone.TEXT : ConsolePanel.Tone.GOOD,
					Component.translatable("scanner.intersolarsystem.signal_line", h.e().name(),
							h.e().siteName(h.site()), where));
		}
		if (!heard.isEmpty()) {
			ModAdvancements.award(player, "survey/signal");
			Heard n = heard.get(0);
			// The guide points the way; its distance shows only once the signal is strong.
			Scanner.track(player, n.at(), n.d() <= 600, n.e().colour(), n.e().name(), 6000);
		}
		p.open(player);
	}
}
