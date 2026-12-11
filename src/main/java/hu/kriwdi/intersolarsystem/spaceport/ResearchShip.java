package hu.kriwdi.intersolarsystem.spaceport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.MarsSites;
import hu.kriwdi.intersolarsystem.space.MoonSites;
import hu.kriwdi.intersolarsystem.space.SpaceSites;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.travel.CelestialBody;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;

/**
 * The research ship: a small walk-in craft that lives in the mothership's hangar. The fabricator makes its kit, the
 * hangar console has the hangar crane assemble it in berth 2, and from then on it flies the crew from the hangar down
 * to any solid body at the mothership's station (the planet and its moons, at the landing zone or beside a known
 * site) and back, where the clamps dock it in its berth again. Aboard: the helm in the bow, seats, a laboratory
 * corner, the survey scanner (where the sites are) and two cargo chests that fly with it.
 *
 * <p>The ship is the same set of blocks wherever it is ({@link #PARTS}, bow towards +x, the floor at the anchor's
 * height); a flight takes them down at one place and puts them up at the other, with the chests' contents and the
 * people aboard.
 */
public final class ResearchShip extends SavedData {
	public enum Phase { NONE, BUILDING, DOCKED, LANDED }

	/** One block of the ship relative to its anchor (bow to +x, floor at y 0). */
	public record Part(int x, int y, int z, BlockState state) {
	}

	/** A place the helm can fly to. */
	public record Destination(String id, ResourceKey<Level> dimension, int x, int z, Component name) {
	}

	public static final Codec<ResearchShip> CODEC = CompoundTag.CODEC.xmap(ResearchShip::load, ResearchShip::save);
	public static final SavedDataType<ResearchShip> TYPE = new SavedDataType<>(ModIds.id("research_ship"),
			ResearchShip::new, CODEC, null);

	/** The berth in the hangar sector (tools/worldgen/wheel_ship.py: BERTH; bow to +x, on the bay's floor). */
	public static final BlockPos BERTH = Mothership.template(226, 36, 11);
	/** The hangar console: in the service row on the bay's inner side, facing the berth. */
	public static final BlockPos CONSOLE = Mothership.template(240, 36, 17);
	public static final String HANGAR = "hangar";
	private static final int BUILD_PER_TICK = 2;
	private static final int COUNTDOWN = 100;
	private static final int SKID_DEPTH = 8;

	public static final List<Part> PARTS = layout();

	private Phase phase = Phase.NONE;
	private int buildIndex;
	private String dimension = "";
	private BlockPos anchor = BERTH;
	/** Where it stands: "hangar" or a destination id. */
	private String place = HANGAR;
	private int selected;
	/** A flight under way: the destination id and the game time of lift-off ("" none). */
	private String flightTarget = "";
	private long liftOff;

	public static ResearchShip get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> get(server).tick(server));
		ServerLifecycleEvents.SERVER_STARTED.register(ResearchShip::ensureConsole);
	}

	public Phase phase() {
		return phase;
	}

	public BlockPos anchor() {
		return anchor;
	}

	public String dimension() {
		return dimension;
	}

	// ---------------------------------------------------------------- the shape
	private static BlockState facing(Block block, Direction dir) {
		BlockState s = block.defaultBlockState();
		if (s.hasProperty(ShipFacingBlock.FACING)) {
			return s.setValue(ShipFacingBlock.FACING, dir);
		}
		if (s.hasProperty(ChestBlock.FACING)) {
			return s.setValue(ChestBlock.FACING, dir);
		}
		return s;
	}

	private static BlockState stairs(Direction dir, boolean top) {
		return ModBlocks.SHIP_PLATING_STAIRS.defaultBlockState().setValue(StairBlock.FACING, dir)
				.setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
	}

	private static BlockState slab(boolean top) {
		return ModBlocks.SHIP_PLATING_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
	}

	/**
	 * A 19-block craft: a 7 x 5 fuselage with chamfered edges (x 0..15), a glazed cockpit narrowing to the nose (16..18),
	 * five nozzles at the stern, short wings with navigation lights, a sensor mast, four skids, and a door on the
	 * starboard side (+z). Inside, stern to bow: lockers and two cargo chests, the laboratory corner, seats, the
	 * survey scanner, and the helm.
	 */
	static List<Part> layout() {
		List<Part> parts = new ArrayList<>();
		BlockState plating = ModBlocks.SHIP_PLATING.defaultBlockState();
		BlockState window = ModBlocks.SHIP_WINDOW.defaultBlockState();
		for (int x = 0; x <= 15; x++) {
			for (int z = -2; z <= 2; z++) {
				parts.add(new Part(x, 0, z, plating));
				boolean lamp = z == 0 && (x == 3 || x == 8 || x == 13);
				parts.add(new Part(x, 4, z, lamp ? ModBlocks.STATION_LIGHT.defaultBlockState() : plating));
			}
			for (int side = -1; side <= 1; side += 2) {
				int z = 3 * side;
				Direction in = side < 0 ? Direction.SOUTH : Direction.NORTH;
				parts.add(new Part(x, 0, z, stairs(in, true)));
				parts.add(new Part(x, 4, z, stairs(in, false)));
				for (int y = 1; y <= 3; y++) {
					boolean door = side > 0 && x == DOOR_X && y <= 2;
					if (door) {
						continue;
					}
					BlockState wall = y == 3 ? ModBlocks.SHIP_STRIPE.defaultBlockState()
							: y == 2 && (x == 3 || x == 8 || x == 12) ? ModBlocks.SHIP_PORTHOLE.defaultBlockState() : plating;
					parts.add(new Part(x, y, z, wall));
				}
			}
		}
		// The stern wall and the engines.
		for (int y = 1; y <= 3; y++) {
			for (int z = -2; z <= 2; z++) {
				parts.add(new Part(0, y, z, plating));
			}
		}
		int[][] nozzles = {{1, -2}, {1, 2}, {3, -2}, {3, 2}, {2, 0}};
		for (int[] n : nozzles) {
			parts.add(new Part(-1, n[0], n[1], ModBlocks.SHIP_THRUSTER.defaultBlockState()));
		}
		// The cockpit: a narrower glazed section, then the nose.
		for (int z = -1; z <= 1; z++) {
			parts.add(new Part(16, 0, z, plating));
			parts.add(new Part(16, 4, z, plating));
			parts.add(new Part(17, 0, z, slab(true)));
			parts.add(new Part(17, 4, z, slab(false)));
			parts.add(new Part(17, 1, z, plating));
			parts.add(new Part(17, 2, z, window));
			parts.add(new Part(17, 3, z, window));
		}
		for (int side = -1; side <= 1; side += 2) {
			Direction in = side < 0 ? Direction.SOUTH : Direction.NORTH;
			parts.add(new Part(16, 0, 2 * side, stairs(in, true)));
			parts.add(new Part(16, 4, 2 * side, stairs(in, false)));
			parts.add(new Part(16, 1, 2 * side, plating));
			parts.add(new Part(16, 2, 2 * side, window));
			parts.add(new Part(16, 3, 2 * side, window));
		}
		parts.add(new Part(18, 2, 0, plating));
		parts.add(new Part(18, 3, 0, stairs(Direction.WEST, false)));
		parts.add(new Part(18, 1, 0, stairs(Direction.WEST, true)));
		// Wings with their lights (port red, starboard green), the sensor mast with its beacon.
		for (int side = -1; side <= 1; side += 2) {
			for (int x = 2; x <= 10; x++) {
				parts.add(new Part(x, 1, 4 * side, slab(false)));
			}
			for (int x = 4; x <= 8; x++) {
				parts.add(new Part(x, 1, 5 * side, slab(false)));
			}
			parts.add(new Part(6, 1, 6 * side, (side < 0 ? ModBlocks.SHIP_LIGHT_RED : ModBlocks.SHIP_LIGHT_GREEN)
					.defaultBlockState()));
		}
		parts.add(new Part(10, 5, 0, plating));
		parts.add(new Part(10, 6, 0, ModBlocks.SHIP_LIGHT_RED.defaultBlockState()));
		// Inside: lockers and cargo at the stern, the lab, seats, the scanner and the helm.
		parts.add(new Part(1, 1, 0, facing(UrbanBlocks.LOCKER, Direction.EAST)));
		parts.add(new Part(1, 1, -2, facing(Blocks.CHEST, Direction.EAST)));
		parts.add(new Part(1, 1, 2, facing(Blocks.CHEST, Direction.EAST)));
		parts.add(new Part(8, 1, -2, facing(UrbanBlocks.LAB_BENCH, Direction.SOUTH)));
		parts.add(new Part(9, 1, -2, facing(UrbanBlocks.SPECIMEN_TANK, Direction.SOUTH)));
		parts.add(new Part(8, 1, 2, facing(ModBlocks.ASTRONAUT_SEAT, Direction.NORTH)));
		parts.add(new Part(10, 1, 2, facing(ModBlocks.ASTRONAUT_SEAT, Direction.NORTH)));
		parts.add(new Part(12, 1, -2, facing(UrbanBlocks.SURVEY_SCANNER, Direction.SOUTH)));
		parts.add(new Part(14, 1, -1, facing(ModBlocks.ASTRONAUT_SEAT, Direction.EAST)));
		parts.add(new Part(14, 1, 1, facing(ModBlocks.ASTRONAUT_SEAT, Direction.EAST)));
		parts.add(new Part(16, 1, 0, facing(UrbanBlocks.SHUTTLE_HELM, Direction.WEST)));
		return List.copyOf(parts);
	}

	/**
	 * The door's place along the hull: behind the starboard wing (x 2..10). It used to be at x 5, under the wing,
	 * whose slab lifted a player a half block so the doorway's top caught their head: the shuttle could not be
	 * entered.
	 */
	public static final int DOOR_X = 11;
	private static final int OLD_DOOR_X = 5;

	/** Ships built with the old door: the old doorway closed, the new one cut (wherever the ship stands). */
	public static void fixDoor(MinecraftServer server) {
		ResearchShip r = get(server);
		if (r.phase != Phase.DOCKED && r.phase != Phase.LANDED) {
			return;
		}
		ServerLevel level = levelOf(server, r.dimension);
		if (level == null) {
			return;
		}
		BlockPos a = r.anchor;
		level.getChunk(a.getX() >> 4, a.getZ() >> 4);
		level.getChunk((a.getX() + DOOR_X) >> 4, (a.getZ() + 3) >> 4);
		BlockState plating = ModBlocks.SHIP_PLATING.defaultBlockState();
		for (int y = 1; y <= 2; y++) {
			BlockPos old = a.offset(OLD_DOOR_X, y, 3);
			if (level.getBlockState(old).isAir()) {
				level.setBlock(old, plating, Block.UPDATE_ALL);
			}
			BlockPos cut = a.offset(DOOR_X, y, 3);
			BlockState there = level.getBlockState(cut);
			if (there.is(ModBlocks.SHIP_PLATING) || there.is(ModBlocks.SHIP_PORTHOLE)) {
				level.setBlock(cut, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}

	/** The skids: under these, plating reaches down to the ground. */
	private static final int[][] SKIDS = {{3, -2}, {3, 2}, {13, -2}, {13, 2}};

	private static boolean isChest(BlockState state) {
		return state.is(Blocks.CHEST);
	}

	// ---------------------------------------------------------------- the hangar console
	/** The console aboard: build the ship from its kit, report where it is, recall it (sneak + empty hand). */
	/** Testing: start assembling the shuttle in its berth, as if the kit had been handed in (no-op if it exists). */
	public static boolean testAssemble(MinecraftServer server) {
		ResearchShip r = get(server);
		if (r.phase != Phase.NONE || !Mothership.get(server).built()) {
			return false;
		}
		r.phase = Phase.BUILDING;
		r.buildIndex = 0;
		r.dimension = ShipDimensions.MOTHERSHIP.identifier().toString();
		r.anchor = BERTH;
		r.place = HANGAR;
		r.setDirty();
		return true;
	}

	public void hangarConsole(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
		if (!level.dimension().equals(ShipDimensions.MOTHERSHIP)) {
			player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.hangar.no_mothership"));
			return;
		}
		switch (phase) {
			case NONE -> {
				if (!held.is(ModItems.RESEARCH_SHIP_KIT)) {
					ConsolePanel.of(Component.translatable("research_ship.intersolarsystem.panel.hangar"))
							.sub(Component.translatable("research_ship.intersolarsystem.panel.empty_berth"))
							.bar(ModItems.RESEARCH_SHIP_KIT.getDefaultInstance().getHoverName(), 0, 1,
									"intersolarsystem:research_ship_kit")
							.line(ConsolePanel.Tone.HINT, Component.translatable("research_ship.intersolarsystem.hangar.need_kit"))
							.button(close(), () -> {}).open(player);
					return;
				}
				held.shrink(1);
				phase = Phase.BUILDING;
				buildIndex = 0;
				dimension = level.dimension().identifier().toString();
				anchor = BERTH;
				place = HANGAR;
				setDirty();
				level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 0.6F);
				player.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.hangar.started")
						.withStyle(ChatFormatting.GREEN));
			}
			case BUILDING -> player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.hangar.building",
					buildIndex * 100 / PARTS.size()));
			case DOCKED -> ConsolePanel.of(Component.translatable("research_ship.intersolarsystem.panel.hangar"))
					.sub(Component.translatable("research_ship.intersolarsystem.panel.docked"))
					.check(true, Component.translatable("research_ship.intersolarsystem.hangar.docked"))
					.line(ConsolePanel.Tone.INFO, Component.translatable("research_ship.intersolarsystem.panel.destinations",
							destinations(level.getServer()).size()))
					.button(close(), () -> {}).open(player);
			case LANDED -> {
				if (!player.isShiftKeyDown() || !held.isEmpty()) {
					ConsolePanel panel = ConsolePanel.of(Component.translatable("research_ship.intersolarsystem.panel.hangar"))
							.sub(Component.translatable("research_ship.intersolarsystem.panel.away"))
							.line(ConsolePanel.Tone.WARN, Component.translatable("research_ship.intersolarsystem.hangar.away",
									describe(level.getServer(), place)));
					if (flightTarget.isEmpty()) {
						panel.primary(Component.translatable("research_ship.intersolarsystem.panel.recall"),
								() -> recall(level, pos, player));
					} else {
						panel.line(ConsolePanel.Tone.INFO, Component.translatable("research_ship.intersolarsystem.helm.busy"));
					}
					panel.button(close(), () -> {}).open(player);
					return;
				}
				recall(level, pos, player);
			}
		}
	}

	private static Component close() {
		return Component.translatable("panel.intersolarsystem.close");
	}

	/** Calls the landed ship back to its berth (not with anyone aboard). */
	private void recall(ServerLevel level, BlockPos pos, ServerPlayer player) {
		if (phase != Phase.LANDED) {
			return;
		}
		{
				if (!flightTarget.isEmpty()) {
					player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.helm.busy"));
					return;
				}
				ServerLevel there = levelOf(level.getServer(), dimension);
				if (there != null && !there.getEntitiesOfClass(ServerPlayer.class, cabin(anchor)).isEmpty()) {
					player.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.hangar.crew_aboard")
							.withStyle(ChatFormatting.RED));
					return;
				}
				flightTarget = HANGAR;
				liftOff = level.getServer().overworld().getGameTime() + 40;
				setDirty();
				player.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.hangar.recalled")
						.withStyle(ChatFormatting.AQUA));
		}
	}

	// ---------------------------------------------------------------- the helm
	/** Sneak: the next destination; otherwise lift off for the chosen one. */
	public void helm(ServerLevel level, BlockPos pos, ServerPlayer player) {
		if (phase != Phase.DOCKED && phase != Phase.LANDED) {
			player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.helm.not_ready"));
			return;
		}
		if (!flightTarget.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.helm.busy"));
			return;
		}
		MinecraftServer server = level.getServer();
		List<Destination> all = destinations(server);
		if (all.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.helm.no_targets")
					.withStyle(ChatFormatting.RED));
			return;
		}
		if (player.isShiftKeyDown()) {
			selected = Math.floorMod(selected + 1, all.size());
			setDirty();
			player.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.helm.course",
					all.get(selected).name(), selected + 1, all.size()));
			return;
		}
		helmPanel(level, pos, player);
	}

	/** The helm's panel: every destination, the chosen one ticked, with buttons to change course and lift off. */
	private void helmPanel(ServerLevel level, BlockPos pos, ServerPlayer player) {
		List<Destination> all = destinations(level.getServer());
		if (all.isEmpty() || !flightTarget.isEmpty()) {
			return;
		}
		int chosen = Math.floorMod(selected, all.size());
		ConsolePanel panel = ConsolePanel.of(Component.translatable("research_ship.intersolarsystem.panel.helm"))
				.sub(Component.translatable("research_ship.intersolarsystem.helm.course", all.get(chosen).name(), chosen + 1,
						all.size()));
		for (int i = 0; i < all.size(); i++) {
			if (i == chosen) {
				panel.check(true, all.get(i).name());
			} else {
				panel.line(ConsolePanel.Tone.TEXT, all.get(i).name());
			}
		}
		panel.gap().line(ConsolePanel.Tone.HINT, Component.translatable("research_ship.intersolarsystem.panel.helm_hint"));
		if (all.size() > 1) {
			panel.button(Component.translatable("research_ship.intersolarsystem.panel.next_course"), () -> {
				selected = Math.floorMod(chosen + 1, all.size());
				setDirty();
				helmPanel(level, pos, player);
			});
		}
		panel.primary(Component.translatable("research_ship.intersolarsystem.panel.lift_off"),
				() -> liftOff(level, player, all.get(chosen).id()))
				.button(close(), () -> {}).open(player);
	}

	private void liftOff(ServerLevel level, ServerPlayer player, String id) {
		if ((phase != Phase.DOCKED && phase != Phase.LANDED) || !flightTarget.isEmpty()) {
			return;
		}
		MinecraftServer server = level.getServer();
		Destination choice = destinations(server).stream().filter(d -> d.id().equals(id)).findFirst().orElse(null);
		if (choice == null) {
			return;
		}
		flightTarget = choice.id();
		liftOff = server.overworld().getGameTime() + COUNTDOWN;
		setDirty();
		for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, cabin(anchor))) {
			p.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.helm.countdown", COUNTDOWN / 20,
					choice.name()).withStyle(ChatFormatting.AQUA));
		}
		if (!level.getEntitiesOfClass(ServerPlayer.class, cabin(anchor)).contains(player)) {
			player.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.helm.countdown", COUNTDOWN / 20,
					choice.name()).withStyle(ChatFormatting.AQUA));
		}
	}

	/** Every place the ship can fly to now, the one it is at left out: the hangar, and the bodies at the station. */
	public List<Destination> destinations(MinecraftServer server) {
		List<Destination> out = new ArrayList<>();
		if (phase == Phase.LANDED) {
			out.add(new Destination(HANGAR, ShipDimensions.MOTHERSHIP, BERTH.getX(), BERTH.getZ(),
					Component.translatable("research_ship.intersolarsystem.dest.hangar")));
		}
		String station = Mothership.get(server).station();
		for (String body : bodiesAt(station)) {
			out.addAll(placesOn(server, body));
		}
		out.removeIf(d -> d.id().equals(place));
		return out;
	}

	/** The solid bodies the ship can land on from a station (gas giants and weightless fields are left to the lift). */
	public static List<String> bodiesAt(String station) {
		if (station.isEmpty()) {
			return List.of();
		}
		if (station.equals("earth_orbit")) {
			return List.of("earth");
		}
		if (station.equals("moon_orbit")) {
			return List.of("moon");
		}
		List<String> out = new ArrayList<>();
		for (CelestialBody b : SolarSystem.bodies()) {
			if (!b.viaMothership() || b.status() != CelestialBody.Status.LANDING || !b.station().equals(station)) {
				continue;
			}
			if (b.id().equals("mars")) {
				out.add("mars");
				continue;
			}
			Optional<Worlds.World> w = Worlds.byBody(b.id());
			if (w.isPresent() && !w.get().zeroG() && w.get().landHeight() == 0) {
				out.add(b.id());
			}
		}
		return out;
	}

	/** A body's landing zone and its known sites on the ground. */
	public static List<Destination> placesOn(MinecraftServer server, String body) {
		Component bodyName = Component.translatable("body.intersolarsystem." + body);
		List<Destination> out = new ArrayList<>();
		ResourceKey<Level> dim = dimensionOf(body);
		if (dim == null) {
			return out;
		}
		int[] zone = landingZone(server, body);
		out.add(new Destination(body, dim, zone[0], zone[1],
				Component.translatable("research_ship.intersolarsystem.dest.landing", bodyName)));
		for (SurveySite s : SurveySite.on(body)) {
			if (!s.ground()) {
				continue;
			}
			out.add(new Destination(body + ":" + s.key(), dim, s.x(), s.z(),
					Component.translatable("research_ship.intersolarsystem.dest.site", bodyName, s.name())));
		}
		return out;
	}

	static ResourceKey<Level> dimensionOf(String body) {
		return switch (body) {
			case "earth" -> Level.OVERWORLD;
			case "moon" -> ShipDimensions.MOON;
			case "mars" -> ShipDimensions.MARS;
			default -> Worlds.byBody(body).map(Worlds.World::dimension).orElse(null);
		};
	}

	private static int[] landingZone(MinecraftServer server, String body) {
		return switch (body) {
			case "earth" -> {
				BlockPos spawn = server.getRespawnData().pos();
				yield new int[] {spawn.getX(), spawn.getZ()};
			}
			case "moon" -> MoonSites.LANDING_ZONE;
			case "mars" -> MarsSites.LANDING_ZONE;
			default -> Worlds.byBody(body).map(w -> new int[] {w.landX(), w.landZ()}).orElse(new int[] {0, 0});
		};
	}

	private Component describe(MinecraftServer server, String id) {
		if (id.equals(HANGAR)) {
			return Component.translatable("research_ship.intersolarsystem.dest.hangar");
		}
		String body = id.contains(":") ? id.substring(0, id.indexOf(':')) : id;
		return placesOn(server, body).stream().filter(d -> d.id().equals(id)).findFirst().map(Destination::name)
				.orElse(Component.translatable("body.intersolarsystem." + body));
	}

	// ---------------------------------------------------------------- the wheel (Mothership.migrate)
	/** Takes the ship off the old tube hull's berth (its cargo), or forgets a half-built one. */
	List<List<ItemStack>> leaveOldBerth(ServerLevel space) {
		List<List<ItemStack>> cargo = List.of();
		if (phase == Phase.DOCKED && HANGAR.equals(place) && space.dimension().identifier().toString().equals(dimension)) {
			cargo = takeDown(space, anchor);
		}
		return cargo;
	}

	/** Puts the ship (docked or being built) in the wheel's berth. */
	void enterNewBerth(ServerLevel space, List<List<ItemStack>> cargo) {
		if (HANGAR.equals(place) && phase != Phase.NONE && phase != Phase.LANDED) {
			anchor = BERTH;
			if (phase == Phase.BUILDING) {
				buildIndex = 0;
			} else {
				putUp(space, BERTH, cargo);
			}
			setDirty();
		}
	}

	// ---------------------------------------------------------------- flying
	private void tick(MinecraftServer server) {
		if (phase == Phase.BUILDING) {
			build(server);
			return;
		}
		if (flightTarget.isEmpty()) {
			return;
		}
		ServerLevel here = levelOf(server, dimension);
		long now = server.overworld().getGameTime();
		long left = liftOff - now;
		if (here != null && left > 0 && left % 20 == 0) {
			// The engines spool up: smoke from the nozzles, a rising whine, the count.
			Vec3 stern = Vec3.atCenterOf(anchor.offset(-2, 2, 0));
			here.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, stern.x, stern.y, stern.z, 6, 0.3, 0.8, 1.2, 0.02);
			here.sendParticles(ParticleTypes.FLAME, stern.x, stern.y, stern.z, 8, 0.2, 0.6, 1.0, 0.02);
			here.playSound(null, anchor, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.5F,
					0.6F + 0.15F * (COUNTDOWN / 20 - left / 20));
			for (ServerPlayer p : here.getEntitiesOfClass(ServerPlayer.class, cabin(anchor))) {
				p.sendOverlayMessage(Component.translatable("research_ship.intersolarsystem.helm.t_minus", left / 20));
			}
		}
		if (left > 0) {
			return;
		}
		String target = flightTarget;
		flightTarget = "";
		setDirty();
		fly(server, target);
	}

	/** Takes the ship down where it stands and puts it up at the destination, with its cargo and the people in it. */
	private void fly(MinecraftServer server, String target) {
		ServerLevel from = levelOf(server, dimension);
		Destination dest = target.equals(HANGAR)
				? new Destination(HANGAR, ShipDimensions.MOTHERSHIP, BERTH.getX(), BERTH.getZ(),
						Component.translatable("research_ship.intersolarsystem.dest.hangar"))
				: destinationById(server, target);
		ServerLevel to = dest == null ? null : server.getLevel(dest.dimension());
		if (from == null || to == null) {
			return;
		}
		List<ServerPlayer> crew = from.getEntitiesOfClass(ServerPlayer.class, cabin(anchor));
		ensureSites(to, target);
		BlockPos landing = target.equals(HANGAR) ? BERTH : findSpot(to, dest);
		if (landing == null) {
			for (ServerPlayer p : crew) {
				p.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.helm.no_spot")
						.withStyle(ChatFormatting.RED));
			}
			return;
		}
		List<List<ItemStack>> cargo = takeDown(from, anchor);
		if (!target.equals(HANGAR)) {
			clearSpot(to, landing);
		}
		putUp(to, landing, cargo);
		for (ServerPlayer p : crew) {
			Vec3 offset = p.position().subtract(Vec3.atLowerCornerOf(anchor));
			Vec3 at = Vec3.atLowerCornerOf(landing).add(offset);
			p.teleport(new TeleportTransition(to, at, Vec3.ZERO, p.getYRot(), p.getXRot(), TeleportTransition.DO_NOTHING));
		}
		from.playSound(null, anchor, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 2.0F, 0.5F);
		dimension = to.dimension().identifier().toString();
		anchor = landing;
		place = target;
		phase = target.equals(HANGAR) ? Phase.DOCKED : Phase.LANDED;
		setDirty();
		Vec3 base = Vec3.atCenterOf(landing.offset(8, -1, 0));
		to.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, base.x, base.y, base.z, 60, 6.0, 0.5, 3.0, 0.03);
		to.sendParticles(ParticleTypes.CLOUD, base.x, base.y, base.z, 40, 6.0, 0.3, 3.0, 0.08);
		if (phase == Phase.DOCKED) {
			to.playSound(null, landing, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.5F, 0.5F);
			to.playSound(null, landing, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.5F, 0.6F);
		} else {
			to.playSound(null, landing, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.6F, 1.6F);
		}
		Component message = phase == Phase.DOCKED
				? Component.translatable("research_ship.intersolarsystem.helm.docked")
				: Component.translatable("research_ship.intersolarsystem.helm.landed", dest.name());
		for (ServerPlayer p : crew) {
			p.sendSystemMessage(message.copy().withStyle(ChatFormatting.GREEN));
		}
	}

	private Destination destinationById(MinecraftServer server, String id) {
		String body = id.contains(":") ? id.substring(0, id.indexOf(':')) : id;
		return placesOn(server, body).stream().filter(d -> d.id().equals(id)).findFirst().orElse(null);
	}

	/** The sites of a body are placed before anything lands there (as the lift and the small ship do). */
	private static void ensureSites(ServerLevel level, String target) {
		String body = target.contains(":") ? target.substring(0, target.indexOf(':')) : target;
		switch (body) {
			case "moon" -> {
				MoonSites.ensureBuilt(level);
				SpaceSites.ensureMoon(level);
			}
			case "mars" -> {
				MarsSites.ensureBuilt(level);
				SpaceSites.ensureMars(level);
			}
			case "earth", HANGAR -> {
			}
			default -> Worlds.byBody(body).ifPresent(w -> Worlds.ensureSites(level, w));
		}
	}

	/** Where people count as aboard: the cabin and the doorway. */
	static AABB cabin(BlockPos anchor) {
		return new AABB(anchor.getX() - 1, anchor.getY(), anchor.getZ() - 4, anchor.getX() + 19, anchor.getY() + 5,
				anchor.getZ() + 5);
	}

	/** Removes the ship's blocks at an anchor (only blocks that are still the ship's); returns the chests' contents. */
	public static List<List<ItemStack>> takeDown(ServerLevel level, BlockPos anchor) {
		List<List<ItemStack>> cargo = new ArrayList<>();
		for (Part part : PARTS) {
			BlockPos p = anchor.offset(part.x(), part.y(), part.z());
			level.getChunk(p.getX() >> 4, p.getZ() >> 4);
			BlockState current = level.getBlockState(p);
			if (!current.is(part.state().getBlock())) {
				continue;
			}
			if (isChest(current)) {
				List<ItemStack> items = new ArrayList<>();
				if (level.getBlockEntity(p) instanceof Container c) {
					for (int i = 0; i < c.getContainerSize(); i++) {
						items.add(c.getItem(i).copy());
					}
					c.clearContent();
				}
				cargo.add(items);
			}
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
		for (int[] skid : SKIDS) {
			for (int dy = 1; dy <= SKID_DEPTH; dy++) {
				BlockPos p = anchor.offset(skid[0], -dy, skid[1]);
				if (!level.getBlockState(p).is(ModBlocks.SHIP_PLATING)) {
					break;
				}
				level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
		return cargo;
	}

	/** Builds the ship at an anchor (blocks with contents are left alone) and refills its chests. */
	public static void putUp(ServerLevel level, BlockPos anchor, List<List<ItemStack>> cargo) {
		int chest = 0;
		for (Part part : PARTS) {
			BlockPos p = anchor.offset(part.x(), part.y(), part.z());
			place(level, p, part.state());
			if (isChest(part.state()) && chest < cargo.size() && level.getBlockEntity(p) instanceof Container c) {
				List<ItemStack> items = cargo.get(chest++);
				for (int i = 0; i < items.size() && i < c.getContainerSize(); i++) {
					c.setItem(i, items.get(i));
				}
			}
		}
		skids(level, anchor);
	}

	private static void place(ServerLevel level, BlockPos p, BlockState state) {
		level.getChunk(p.getX() >> 4, p.getZ() >> 4);
		BlockEntity be = level.getBlockEntity(p);
		if (be != null && !isChest(level.getBlockState(p))) {
			return;
		}
		level.setBlock(p, state, Block.UPDATE_ALL);
	}

	private static void skids(ServerLevel level, BlockPos anchor) {
		for (int[] skid : SKIDS) {
			for (int dy = 1; dy <= SKID_DEPTH; dy++) {
				BlockPos p = anchor.offset(skid[0], -dy, skid[1]);
				if (!level.getBlockState(p).canBeReplaced()) {
					break;
				}
				level.setBlock(p, ModBlocks.SHIP_PLATING.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
	}

	/** Clears what stands where the ship goes down (rocks, plants, snow), never blocks with contents. */
	private static void clearSpot(ServerLevel level, BlockPos anchor) {
		for (BlockPos p : BlockPos.betweenClosed(anchor.offset(-2, 0, -6), anchor.offset(19, 6, 6))) {
			BlockState s = level.getBlockState(p);
			if (!s.isAir() && level.getBlockEntity(p) == null && !s.is(Blocks.BEDROCK)) {
				level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
	}

	/**
	 * A flat enough place near a destination: around it at a growing distance (so it does not come down on the site
	 * itself), the ground under the ship's footprint at most 3 blocks uneven, solid and dry.
	 */
	public static BlockPos findSpot(ServerLevel level, Destination dest) {
		Optional<Worlds.World> world = Worlds.byDimension(level.dimension());
		int[] radii = {26, 34, 44, 56, 70};
		for (int r : radii) {
			for (int k = 0; k < 8; k++) {
				double angle = Math.PI / 2 + k * Math.PI / 4;
				int ax = dest.x() + (int) Math.round(Math.cos(angle) * r) - 9;
				int az = dest.z() + (int) Math.round(Math.sin(angle) * r);
				int lo = Integer.MAX_VALUE;
				int hi = Integer.MIN_VALUE;
				boolean ok = true;
				for (int sx : new int[] {-1, 8, 18}) {
					for (int sz : new int[] {-5, 0, 5}) {
						BlockPos g = ground(level, world, ax + sx, az + sz);
						if (g == null) {
							ok = false;
							break;
						}
						lo = Math.min(lo, g.getY());
						hi = Math.max(hi, g.getY());
					}
					if (!ok) {
						break;
					}
				}
				if (ok && hi - lo <= 3) {
					return new BlockPos(ax, hi + 1, az);
				}
			}
		}
		return null;
	}

	/** The first free block above the ground at a column (null: void, liquid, or under Titan's seas). */
	private static BlockPos ground(ServerLevel level, Optional<Worlds.World> world, int x, int z) {
		BlockPos at;
		if (level.dimension().equals(Level.OVERWORLD)) {
			level.getChunk(x >> 4, z >> 4);
			at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
		} else if (world.isPresent()) {
			at = Worlds.surfaceBelow(level, x, z, Worlds.groundScanFrom(world.get()));
		} else {
			at = MoonSites.surface(level, x, z);
		}
		if (at.getY() <= level.getMinY() + 1 || !level.getFluidState(at).isEmpty()
				|| !level.getFluidState(at.below()).isEmpty()) {
			return null;
		}
		if (world.isPresent() && at.getY() <= Worlds.siteFloor(world.get())) {
			return null;
		}
		return at;
	}

	static ServerLevel levelOf(MinecraftServer server, String dimension) {
		if (dimension.isEmpty()) {
			return null;
		}
		return server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(dimension)));
	}

	// ---------------------------------------------------------------- building in the hangar
	private void build(MinecraftServer server) {
		ServerLevel level = levelOf(server, dimension);
		if (level == null) {
			return;
		}
		for (int i = 0; i < BUILD_PER_TICK && buildIndex < PARTS.size(); i++) {
			Part part = PARTS.get(buildIndex++);
			BlockPos p = anchor.offset(part.x(), part.y(), part.z());
			place(level, p, part.state());
			if (buildIndex % 8 == 0) {
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 5, 0.3,
						0.3, 0.3, 0.05);
				level.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.7F, 0.7F);
			}
		}
		if (buildIndex >= PARTS.size()) {
			skids(level, anchor);
			phase = Phase.DOCKED;
			place = HANGAR;
			level.playSound(null, anchor, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.5F, 0.5F);
			for (ServerPlayer p : level.players()) {
				if (p.blockPosition().distSqr(anchor) < 80 * 80) {
					p.sendSystemMessage(Component.translatable("research_ship.intersolarsystem.hangar.done")
							.withStyle(ChatFormatting.GREEN));
				}
			}
		}
		setDirty();
	}

	/** Motherships launched before the hangar had its console get one (and every launch puts it in place). */
	public static void ensureConsole(MinecraftServer server) {
		if (!Mothership.get(server).built()) {
			return;
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return;
		}
		space.getChunk(CONSOLE.getX() >> 4, CONSOLE.getZ() >> 4);
		if (!space.getBlockState(CONSOLE).is(UrbanBlocks.HANGAR_CONSOLE)) {
			space.setBlock(CONSOLE, facing(UrbanBlocks.HANGAR_CONSOLE, Direction.NORTH), Block.UPDATE_ALL);
		}
	}

	// ---------------------------------------------------------------- the survey scanner
	/** Lists the known sites of the world the scanner stands in, nearest first, with distance and direction. */
	public static void scan(ServerLevel level, BlockPos pos, ServerPlayer player) {
		MinecraftServer server = level.getServer();
		String body = bodyOf(level);
		if (body == null) {
			ResearchShip ship = get(server);
			String station = Mothership.get(server).station();
			ConsolePanel.of(Component.translatable("research_ship.intersolarsystem.panel.scanner"))
					.text(Component.translatable("research_ship.intersolarsystem.scan.aboard",
							station.isEmpty() ? Component.translatable("research_ship.intersolarsystem.scan.in_transit")
									: Component.translatable("mothership.intersolarsystem.place." + station),
							ship.destinations(server).size()))
					.button(close(), () -> {}).open(player);
			return;
		}
		level.playSound(null, pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.0F, 1.6F);
		ConsolePanel panel = ConsolePanel.of(Component.translatable("research_ship.intersolarsystem.panel.scanner"))
				.sub(Component.translatable("research_ship.intersolarsystem.scan.title",
						Component.translatable("body.intersolarsystem." + body), String.format(java.util.Locale.ROOT, "%.2f",
								gravity(body))));
		List<SurveySite> sites = new ArrayList<>(SurveySite.on(body));
		sites.sort(Comparator.comparingDouble(s -> s.distance(pos)));
		if (sites.isEmpty()) {
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("research_ship.intersolarsystem.scan.none"));
		}
		for (SurveySite s : sites.subList(0, Math.min(10, sites.size()))) {
			int dx = s.x() - pos.getX();
			int dz = s.z() - pos.getZ();
			panel.line(ConsolePanel.Tone.TEXT, Component.translatable("research_ship.intersolarsystem.scan.line", s.name(),
					(int) s.distance(pos), Component.translatable("research_ship.intersolarsystem.dir." + compass(dx, dz))));
		}
		panel.button(close(), () -> {}).open(player);
	}

	/** The body whose world this is (null aboard the mothership and in Earth orbit). */
	static String bodyOf(ServerLevel level) {
		ResourceKey<Level> dim = level.dimension();
		if (dim.equals(Level.OVERWORLD)) {
			return "earth";
		}
		if (dim.equals(ShipDimensions.MOON)) {
			return "moon";
		}
		if (dim.equals(ShipDimensions.MARS)) {
			return "mars";
		}
		return Worlds.byDimension(dim).map(Worlds.World::body).orElse(null);
	}

	/** Surface gravity in g (the worlds' attribute modifier is g - 1). */
	static double gravity(String body) {
		return switch (body) {
			case "earth" -> 1.0;
			case "moon" -> 0.17;
			case "mars" -> 0.38;
			default -> Worlds.byBody(body).map(w -> w.zeroG() ? 0.0 : 1.0 + w.gravity()).orElse(1.0);
		};
	}

	/** One of eight compass points (north is -z). */
	static String compass(int dx, int dz) {
		if (dx == 0 && dz == 0) {
			return "here";
		}
		double angle = Math.toDegrees(Math.atan2(dx, -dz));
		int sector = Math.floorMod((int) Math.round(angle / 45.0), 8);
		return List.of("n", "ne", "e", "se", "s", "sw", "w", "nw").get(sector);
	}

	// ---------------------------------------------------------------- saving
	private static ResearchShip load(CompoundTag t) {
		ResearchShip s = new ResearchShip();
		s.phase = Phase.valueOf(t.getStringOr("phase", Phase.NONE.name()));
		s.buildIndex = t.getIntOr("buildIndex", 0);
		s.dimension = t.getStringOr("dimension", "");
		s.anchor = new BlockPos(t.getIntOr("x", BERTH.getX()), t.getIntOr("y", BERTH.getY()), t.getIntOr("z", BERTH.getZ()));
		s.place = t.getStringOr("place", HANGAR);
		s.selected = t.getIntOr("selected", 0);
		s.flightTarget = t.getStringOr("flightTarget", "");
		s.liftOff = t.getLongOr("liftOff", 0L);
		return s;
	}

	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		t.putString("phase", phase.name());
		t.putInt("buildIndex", buildIndex);
		t.putString("dimension", dimension);
		t.putInt("x", anchor.getX());
		t.putInt("y", anchor.getY());
		t.putInt("z", anchor.getZ());
		t.putString("place", place);
		t.putInt("selected", selected);
		t.putString("flightTarget", flightTarget);
		t.putLong("liftOff", liftOff);
		return t;
	}
}
