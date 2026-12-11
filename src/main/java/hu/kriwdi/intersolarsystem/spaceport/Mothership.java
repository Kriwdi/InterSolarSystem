package hu.kriwdi.intersolarsystem.spaceport;

import java.util.List;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.MoonSites;

/**
 * The mothership after launch: it lives in its own dimension (built from the same blueprints as in the assembly
 * hall), orbits a body and travels between them from the helm on the bridge. It is a wheel
 * (tools/worldgen/wheel_ship.py): a hub on an axle and a ring of twelve sectors, each joined to the hub by a spoke;
 * the space crane's four modules fill the ring's last gaps. The hangar lift takes the crew down to
 * the body below and back up. One mothership per world (the first one launched); a second launch is refused.
 *
 * <p>Places: "earth_orbit", "moon_orbit", and the parking orbit of every body that is reached only through the
 * mothership ({@link #destinations()}, from solar_system.json). The mothership is the mobile base: the small ship docks
 * at its side port ({@link #dockingPort()}) and lands on the body below from there.
 */
public final class Mothership extends SavedData {
	/** The Earth-Moon stations; the far ones come from the solar system catalogue. */
	public static final List<String> DESTINATIONS = List.of("earth_orbit", "moon_orbit");
	/**
	 * The Ark-class engines: fusion (tier 3) from the start; the belt's drive kit makes them tier 4, Jupiter's metallic
	 * hydrogen 5, Saturn's heavy water 6, and the turbo drive 7.
	 */
	public static final int BASE_TIER = 3;
	/** The crane console's place in the mothership dimension: the blueprints are laid out around it. */
	public static final BlockPos ORIGIN = new BlockPos(5, 60, 48);
	/**
	 * The ship's layout: 1 the old tube hull (before the wheel), 2 the wheel, 3 the wheel refitted (brighter decks,
	 * signposts, the workshop, the library, irrigated farms). A mothership launched in the old layout is rebuilt as
	 * the wheel at the next start, and a wheel of layout 2 is refitted in place ({@link #migrate}).
	 */
	public static final int LAYOUT = 4;
	/** A template position (the frame of the blueprints, tools/worldgen/wheel_ship.py) in the mothership dimension. */
	public static BlockPos template(int x, int y, int z) {
		return ORIGIN.offset(x - 235, y - 1, z - 132);
	}

	/** Travel time between two places (ticks). */
	public static final long LEG_TICKS = 12_000L;

	public static final Codec<Mothership> CODEC = CompoundTag.CODEC.xmap(Mothership::load, Mothership::save);
	public static final SavedDataType<Mothership> TYPE = new SavedDataType<>(ModIds.id("mothership"), Mothership::new, CODEC,
			null);

	private boolean built;
	private int layout = LAYOUT;
	private String location = "earth_orbit";
	private String target = "";
	private long arrival;
	private int selected;
	private int driveTier = BASE_TIER;
	/** A fault aboard during a journey ("" none): the ship holds its course until it is repaired at the helm. */
	private String fault = "";
	/** When the current leg started (0: unknown, an older save), and whether its gravity assist was flown. */
	private long departed;
	private boolean assistDone;
	/** Faults the journey can throw, and the repair board each needs. */
	private static final List<String> FAULTS = List.of("coolant", "power", "air");

	public static Mothership get(MinecraftServer server) {
		Mothership m = server.getDataStorage().computeIfAbsent(TYPE);
		m.server = server;
		return m;
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 0) {
				get(server).tick(server);
			}
		});
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(Mothership::migrate);
	}

	/**
	 * A mothership launched as the old tube hull becomes the wheel: what was in its chests (and the research ship's
	 * cargo) is kept, the tube is cleared, the wheel is built with the modules already added, the stores go into
	 * chests on the hub's upper deck, and the research ship, the docked small ship and the people aboard are moved
	 * to their new places.
	 */
	public static void migrate(MinecraftServer server) {
		Mothership m = get(server);
		if (!m.built || m.layout >= LAYOUT) {
			return;
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return;
		}
		if (m.layout >= 2) {
			refit(server, space);
			m.layout = LAYOUT;
			m.setDirty();
			return;
		}
		java.util.List<net.minecraft.world.item.ItemStack> stores = new java.util.ArrayList<>();
		ResearchShip research = ResearchShip.get(server);
		java.util.List<java.util.List<net.minecraft.world.item.ItemStack>> cargo = research.leaveOldBerth(space);
		// The old hull: x 40..420, y 8..80, z 8..152 in the template frame (the wings reached 70 to either side).
		BlockPos lo = template(40, 8, 8);
		BlockPos hi = template(420, 80, 152);
		net.minecraft.world.level.block.state.BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
		for (int cx = lo.getX() >> 4; cx <= hi.getX() >> 4; cx++) {
			for (int cz = lo.getZ() >> 4; cz <= hi.getZ() >> 4; cz++) {
				space.getChunk(cx, cz);
				for (int x = Math.max(lo.getX(), cx << 4); x <= Math.min(hi.getX(), (cx << 4) + 15); x++) {
					for (int z = Math.max(lo.getZ(), cz << 4); z <= Math.min(hi.getZ(), (cz << 4) + 15); z++) {
						for (int y = lo.getY(); y <= hi.getY(); y++) {
							BlockPos p = new BlockPos(x, y, z);
							if (space.getBlockState(p).isAir()) {
								continue;
							}
							if (space.getBlockEntity(p) instanceof net.minecraft.world.Container c) {
								for (int i = 0; i < c.getContainerSize(); i++) {
									if (!c.getItem(i).isEmpty()) {
										stores.add(c.getItem(i).copy());
									}
								}
								c.clearContent();
							}
							space.setBlock(p, air, 2 | 16);
						}
					}
				}
			}
		}
		for (Section s : Section.values()) {
			if (s.mothership()) {
				buildBlueprint(space, s.id());
			}
		}
		for (SpaceCrane.Module module : SpaceCrane.get(server).built()) {
			buildBlueprint(space, module.blueprint());
		}
		// The stores: chests round the axle on the hub's upper deck.
		int chest = 0;
		for (int i = 0; i < stores.size(); i += 27) {
			double a = Math.toRadians(chest * 20.0);
			BlockPos p = template(235 + (int) Math.round(Math.cos(a) * 6), 45, 64 + (int) Math.round(Math.sin(a) * 6));
			if (chest >= 18) {
				p = template(235 + (int) Math.round(Math.cos(a) * 4), 45 + (chest / 18), 64 + (int) Math.round(Math.sin(a) * 4));
			}
			chest++;
			space.setBlock(p, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
			if (space.getBlockEntity(p) instanceof net.minecraft.world.Container c) {
				for (int j = 0; j < 27 && i + j < stores.size(); j++) {
					c.setItem(j, stores.get(i + j));
				}
			}
		}
		research.enterNewBerth(space, cargo);
		ResearchShip.ensureConsole(server);
		SpaceCrane.ensureConsole(server);
		var state = hu.kriwdi.intersolarsystem.ship.ShipStateAccess.get(server);
		if (state.landingSite().map(site -> site.dimension().equals(ShipDimensions.MOTHERSHIP.identifier().toString()))
				.orElse(false)) {
			BlockPos hatch = dockShip(space);
			state.setLandingSite(new hu.kriwdi.intersolarsystem.ship.ShipState.LandingSite(
					ShipDimensions.MOTHERSHIP.identifier().toString(), hatch.getX(), hatch.getY(), hatch.getZ()));
		}
		for (ServerPlayer p : java.util.List.copyOf(space.players())) {
			p.teleportTo(hangar().x, hangar().y, hangar().z);
		}
		m.layout = LAYOUT;
		m.setDirty();
		hu.kriwdi.intersolarsystem.InterSolarSystem.LOGGER.info("Rebuilt the mothership as the wheel ({} stacks kept)",
				stores.size());
	}

	/**
	 * Lays the wheel's blueprints over the ship again: the new lights, signs and fittings appear, what the blueprints
	 * do not touch stays (the crew's own blocks between the furniture, the chests' contents). The docked ship's
	 * passage is cut again.
	 */
	static void refit(MinecraftServer server, ServerLevel space) {
		for (Section s : Section.values()) {
			if (s.mothership()) {
				buildBlueprint(space, s.id());
			}
		}
		for (SpaceCrane.Module module : SpaceCrane.get(server).built()) {
			buildBlueprint(space, module.blueprint());
		}
		ResearchShip.ensureConsole(server);
		ResearchShip.fixDoor(server);
		SpaceCrane.ensureConsole(server);
		var state = hu.kriwdi.intersolarsystem.ship.ShipStateAccess.get(server);
		if (state.landingSite().map(site -> site.dimension().equals(ShipDimensions.MOTHERSHIP.identifier().toString()))
				.orElse(false)) {
			dockShip(space);
		} else {
			buildBridge(space, true);
		}
		hu.kriwdi.intersolarsystem.InterSolarSystem.LOGGER.info("Refitted the mothership (layout {})", LAYOUT);
	}

	/** Smoke test: pretends an old tube-hull mothership was launched ({@code on}) or forgets it again. */
	public static void smokeOldLayout(MinecraftServer server, boolean on) {
		Mothership m = get(server);
		m.built = on;
		m.layout = on ? 1 : LAYOUT;
		m.setDirty();
	}

	/** Places one blueprint (a section or a module) at once. */
	public static void buildBlueprint(ServerLevel space, String name) {
		for (Blueprint.Entry e : Blueprint.of(name)) {
			BlockPos p = Blueprint.place(ORIGIN, Rotation.NONE, e);
			space.getChunk(p.getX() >> 4, p.getZ() >> 4);
			space.setBlock(p, e.state(), 2);
		}
	}

	public boolean built() {
		return built;
	}

	/** Where the small ship can find the mothership: its station, or "" while it travels (or before it exists). */
	public String station() {
		return built && target.isEmpty() ? location : "";
	}

	/** The station the mothership is flying to ("" at rest). */
	public String target() {
		return target;
	}

	public String location() {
		return location;
	}

	/** How far along the current leg is, 0..1 (-1: not travelling or unknown). */
	public double progress(long now) {
		if (target.isEmpty() || departed <= 0 || arrival <= departed) {
			return -1;
		}
		return Math.clamp((double) (now - departed) / (arrival - departed), 0.0, 1.0);
	}

	public boolean assistDone() {
		return assistDone;
	}

	public void markAssist() {
		assistDone = true;
		setDirty();
	}

	/** Brings the arrival forward (a gravity assist, a crew asleep), never past now. */
	public void shorten(long ticks, long now) {
		if (target.isEmpty() || ticks <= 0) {
			return;
		}
		arrival = Math.max(now + 20, arrival - ticks);
		setDirty();
	}

	public String fault() {
		return fault;
	}

	/** Clears the open fault (the vent drone cleared the ducts). */
	public void clearFault(MinecraftServer server) {
		if (fault.isEmpty()) {
			return;
		}
		broadcast(server, Component.translatable("mothership.intersolarsystem.fault_fixed",
				Component.translatable("mothership.intersolarsystem.fault." + fault)).withStyle(ChatFormatting.GREEN));
		fault = "";
		setDirty();
		var space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space != null) {
			space.players().forEach(p -> hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(p,
					"shiplife/fix_fault"));
		}
	}

	/** Breaks something aboard (a fault from {@code coolant}, {@code power}, {@code air}) unless one is already open. */
	public void breakDown(MinecraftServer server, String what) {
		if (!fault.isEmpty()) {
			return;
		}
		fault = what;
		setDirty();
		broadcast(server, Component.translatable("mothership.intersolarsystem.fault_new",
				Component.translatable("mothership.intersolarsystem.fault." + fault)).withStyle(ChatFormatting.RED));
	}

	/** When it arrives (overworld game time). */
	public long arrival() {
		return arrival;
	}

	public int driveTier() {
		return driveTier;
	}

	public void setDriveTier(int tier) {
		driveTier = Math.max(driveTier, tier);
		setDirty();
	}

	/** The engine tier a drive kit gives (0: not a drive kit). */
	public static int kitTier(net.minecraft.world.item.ItemStack stack) {
		if (stack.is(hu.kriwdi.intersolarsystem.content.ModItems.PLASMA_DRIVE_KIT)) {
			return 4;
		}
		if (stack.is(hu.kriwdi.intersolarsystem.content.ModItems.METALLIC_HYDROGEN_DRIVE_KIT)) {
			return 5;
		}
		if (stack.is(hu.kriwdi.intersolarsystem.content.ModItems.DEUTERIUM_DRIVE_KIT)) {
			return 6;
		}
		return stack.is(hu.kriwdi.intersolarsystem.content.ModItems.TURBO_DRIVE_KIT) ? 7 : 0;
	}

	/** Every station the mothership can be sent to, nearest first. */
	public static List<String> destinations() {
		java.util.List<String> out = new java.util.ArrayList<>(DESTINATIONS);
		hu.kriwdi.intersolarsystem.travel.SolarSystem.bodies().stream()
				.filter(b -> b.viaMothership() && b.status() != hu.kriwdi.intersolarsystem.travel.CelestialBody.Status.LOCKED)
				.sorted(java.util.Comparator.comparingDouble(hu.kriwdi.intersolarsystem.travel.CelestialBody::transferDays))
				.map(hu.kriwdi.intersolarsystem.travel.CelestialBody::station)
				.distinct().forEach(out::add);
		return out;
	}

	/** The engine tier a station needs (the hardest body there). */
	static int tierFor(String station) {
		return hu.kriwdi.intersolarsystem.travel.SolarSystem.bodies().stream()
				.filter(b -> b.viaMothership() && b.station().equals(station))
				.mapToInt(hu.kriwdi.intersolarsystem.travel.CelestialBody::minTier).min().orElse(1);
	}

	/** Place id of a station for the travel maths ("moon_orbit" lies at the Moon). */
	private static String placeOf(String station) {
		return "moon_orbit".equals(station) ? "moon" : station;
	}

	/** Ticks the mothership takes between two stations. */
	long legTicks(String from, String to, long now) {
		long ticks = hu.kriwdi.intersolarsystem.travel.TravelMath.legTicks(placeOf(from), placeOf(to), driveTier, now)
				/ hu.kriwdi.intersolarsystem.travel.TravelMath.MOTHERSHIP_SPEEDUP;
		ticks = Math.max(LEG_TICKS / 2, ticks);
		if (server != null && SpaceCrane.has(server, SpaceCrane.Module.TANKS)) {
			ticks = (long) (ticks * SpaceCrane.TANK_SPEEDUP);
		}
		return ticks;
	}

	/** Set while the mothership is saved data of a running server (the tank module shortens journeys). */
	private transient MinecraftServer server;

	/** Length of the boarding bridge between the ring's outer wall and the docked ship's hatch. */
	public static final int BRIDGE = 9;

	/**
	 * The port where the small ship docks: off the gateway sector (south) on the main deck's level, at the end of a
	 * glass boarding bridge that reaches out from the ring's outer wall, so the ship hangs free of the wheel.
	 */
	public static BlockPos dockingPort() {
		return template(235, 36, 126 + BRIDGE);
	}

	/** Docks the small ship at the port (the bridge out to it, hull built around the hatch); returns the hatch. */
	public static BlockPos dockShip(ServerLevel space) {
		BlockPos port = dockingPort();
		// A hull left at the port (an earlier docking, another class's pod) is taken away first.
		hu.kriwdi.intersolarsystem.ship.ShipShell.remove(space, port, net.minecraft.core.Direction.NORTH);
		buildBridge(space, false);
		space.setBlock(port, hu.kriwdi.intersolarsystem.content.ModBlocks.SHIP_HATCH.defaultBlockState()
				.setValue(hu.kriwdi.intersolarsystem.content.ShipFacingBlock.FACING, net.minecraft.core.Direction.NORTH),
				net.minecraft.world.level.block.Block.UPDATE_ALL);
		hu.kriwdi.intersolarsystem.ship.ShipShell.build(space, port, net.minecraft.core.Direction.NORTH,
				hu.kriwdi.intersolarsystem.ship.ShipShell.Mode.DOCKED);
		return port;
	}

	/**
	 * The boarding bridge: a plated tube through the ring's outer wall, then a jet bridge out to the port, three wide
	 * and three high inside, with a lit hull floor, glass walls and roof between frames, and trusses underneath. With
	 * {@code capped} (no ship docked) its end is closed with glass; docking opens it onto the ship's hatch.
	 */
	public static void buildBridge(ServerLevel space, boolean capped) {
		BlockPos port = dockingPort();
		BlockPos wall = template(235, 36, 126);
		var B = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
		var hull = hu.kriwdi.intersolarsystem.content.ModBlocks.STATION_HULL.defaultBlockState();
		var glass = hu.kriwdi.intersolarsystem.content.ModBlocks.STATION_GLASS.defaultBlockState();
		var light = hu.kriwdi.intersolarsystem.content.ModBlocks.STATION_LIGHT.defaultBlockState();
		var truss = hu.kriwdi.intersolarsystem.content.ModBlocks.TRUSS.defaultBlockState();
		// Through the wall: the old one-wide tube, plated where the wall has no blocks.
		for (int z = wall.getZ() - 3; z < wall.getZ(); z++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 3; dy++) {
					BlockPos p = new BlockPos(port.getX() + dx, port.getY() + dy, z);
					space.getChunk(p.getX() >> 4, p.getZ() >> 4);
					boolean inside = dx == 0 && (dy == 0 || dy == 1);
					if (inside) {
						space.setBlock(p, B, 2);
					} else if (space.getBlockState(p).isAir()
							|| hu.kriwdi.intersolarsystem.ship.ShipShell.isHull(space.getBlockState(p))) {
						space.setBlock(p, hull, 2);
					}
				}
			}
		}
		// Out in space: the jet bridge, from the wall to the hatch.
		for (int z = wall.getZ(); z < port.getZ(); z++) {
			boolean frame = (z - wall.getZ()) % 3 == 0;
			for (int dx = -2; dx <= 2; dx++) {
				for (int dy = -2; dy <= 3; dy++) {
					BlockPos p = new BlockPos(port.getX() + dx, port.getY() + dy, z);
					space.getChunk(p.getX() >> 4, p.getZ() >> 4);
					boolean side = Math.abs(dx) == 2;
					net.minecraft.world.level.block.state.BlockState want;
					if (dy == -2) {
						want = dx == 0 || side && frame ? truss : null;
					} else if (dy == -1) {
						want = side ? hull : dx == 0 && frame ? light : hull;
					} else if (dy == 3) {
						want = side || frame ? hull : glass;
					} else if (side) {
						want = frame ? hull : glass;
					} else {
						want = B;
					}
					if (want != null) {
						space.setBlock(p, want, 2);
					}
				}
			}
		}
		// The end: open onto the ship (its hull closes it), or glass while no ship is there.
		for (int dx = -2; dx <= 2; dx++) {
			for (int dy = -1; dy <= 3; dy++) {
				BlockPos p = new BlockPos(port.getX() + dx, port.getY() + dy, port.getZ());
				boolean rim = Math.abs(dx) == 2 || dy == -1 || dy == 3;
				var have = space.getBlockState(p);
				if (rim) {
					if (have.isAir()) {
						space.setBlock(p, hull, 2);
					}
				} else if (capped) {
					if (have.isAir()) {
						space.setBlock(p, glass, 2);
					}
				} else if (have.is(hu.kriwdi.intersolarsystem.content.ModBlocks.STATION_GLASS)) {
					space.setBlock(p, B, 2);
				}
			}
		}
	}

	/** Launch from a spaceport: builds the ship in its dimension and takes everybody near the console aboard. */
	public static boolean launch(ServerLevel hall, BlockPos console, ServerPlayer player) {
		MinecraftServer server = hall.getServer();
		Mothership m = get(server);
		if (m.built) {
			player.sendSystemMessage(Component.translatable("spaceport.intersolarsystem.mothership_exists")
					.withStyle(ChatFormatting.RED));
			return false;
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return false;
		}
		for (Section s : Section.values()) {
			if (!s.mothership()) {
				continue;
			}
			buildBlueprint(space, s.id());
		}
		buildBridge(space, true);
		m.built = true;
		m.layout = LAYOUT;
		m.location = "earth_orbit";
		m.setDirty();
		ResearchShip.ensureConsole(server);
		SpaceCrane.ensureConsole(server);
		for (ServerPlayer p : java.util.List.copyOf(hall.players())) {
			if (p.blockPosition().distSqr(console) < 200 * 200) {
				board(p);
			}
		}
		return true;
	}

	/**
	 * Testing ({@code /iss mothership summon}): the mothership as if it had been launched, parked at {@code station}
	 * with exactly drive tier {@code tier}. Builds the wheel first if there is none.
	 */
	public static boolean testSummon(MinecraftServer server, String station, int tier) {
		Mothership m = get(server);
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return false;
		}
		if (!m.built || m.layout < LAYOUT) {
			for (Section s : Section.values()) {
				if (s.mothership()) {
					buildBlueprint(space, s.id());
				}
			}
			buildBridge(space, true);
			m.built = true;
			m.layout = LAYOUT;
			ResearchShip.ensureConsole(server);
			SpaceCrane.ensureConsole(server);
		}
		m.location = station;
		m.target = "";
		m.driveTier = Math.clamp(tier, 1, 7);
		m.setDirty();
		placeArcade(space);
		return true;
	}

	/** Where a summoned mothership has its arcade: in the mess, by the vending machines, facing the tables. */
	public static final BlockPos ARCADE = template(282, 36, 95);

	/** Testing: the mess's arcade cabinet with all three cartridges in it. */
	public static void placeArcade(ServerLevel space) {
		space.getChunk(ARCADE.getX() >> 4, ARCADE.getZ() >> 4);
		if (!space.getBlockState(ARCADE).is(hu.kriwdi.intersolarsystem.content.ModBlocks.ARCADE_CABINET)) {
			space.setBlock(ARCADE, hu.kriwdi.intersolarsystem.content.ModBlocks.ARCADE_CABINET.defaultBlockState()
					.setValue(hu.kriwdi.intersolarsystem.content.ShipFacingBlock.FACING, net.minecraft.core.Direction.WEST),
					3);
		}
		var data = hu.kriwdi.intersolarsystem.arcade.Arcade.Data.get(space.getServer());
		for (String game : hu.kriwdi.intersolarsystem.arcade.Arcade.GAMES) {
			data.insert(space, ARCADE, game);
		}
	}

	/** Testing: the drive tier, up or down. */
	public static void testTier(MinecraftServer server, int tier) {
		Mothership m = get(server);
		m.driveTier = Math.clamp(tier, 1, 7);
		m.setDirty();
	}

	/** The bridge: where people arrive aboard. */
	public static Vec3 bridge() {
		// The command deck in the east sector, behind the helm.
		return Vec3.atBottomCenterOf(template(285, 36, 64));
	}

	/** Where the crew comes aboard: the hub's main deck, where the spokes meet. */
	public static Vec3 hangar() {
		return Vec3.atBottomCenterOf(template(241, 36, 64));
	}

	public static void board(ServerPlayer player) {
		ServerLevel space = player.level().getServer().getLevel(ShipDimensions.MOTHERSHIP);
		if (space != null) {
			player.teleport(new TeleportTransition(space, hangar(), Vec3.ZERO, player.getYRot(), 0.0F, TeleportTransition.DO_NOTHING));
			player.sendSystemMessage(Component.translatable("mothership.intersolarsystem.aboard").withStyle(ChatFormatting.AQUA));
		}
	}

	// ---------------------------------------------------------------- helm
	public void helm(ServerLevel level, BlockPos pos, ServerPlayer player) {
		long now = level.getServer().overworld().getGameTime();
		if (fixFault(level, pos, player)) {
			return;
		}
		helmRest(level, pos, player, now);
	}

	/**
	 * An open fault is dealt with here (the helm, a repair station, a navigation console all lead to it): the vents
	 * send the drone in, the rest need a repair kit in hand and the repair board. False when nothing is broken.
	 */
	public boolean fixFault(ServerLevel level, BlockPos pos, ServerPlayer player) {
		if (fault.equals("vents")) {
			VentDrone.launch(level, player, this);
			return true;
		}
		if (!fault.isEmpty()) {
			net.minecraft.world.item.ItemStack held = player.getMainHandItem();
			if (!held.is(hu.kriwdi.intersolarsystem.content.ModItems.REPAIR_KIT)) {
				player.sendSystemMessage(Component.translatable("mothership.intersolarsystem.fault_need_kit",
						Component.translatable("mothership.intersolarsystem.fault." + fault)).withStyle(ChatFormatting.RED));
				return true;
			}
			hu.kriwdi.intersolarsystem.ship.RepairMinigame board = switch (fault) {
				case "coolant", "reactor" -> hu.kriwdi.intersolarsystem.ship.RepairMinigame.VALVE;
				case "power" -> hu.kriwdi.intersolarsystem.ship.RepairMinigame.WIRING;
				default -> hu.kriwdi.intersolarsystem.ship.RepairMinigame.PRESSURE;
			};
			MinecraftServer server = level.getServer();
			if (fault.equals("reactor")) {
				coopRepair(level, pos, player, board);
				return true;
			}
			hu.kriwdi.intersolarsystem.ship.ShipRepairBoards.openExternal(server, player, board, 5, ok -> {
				if (ok && !fault.isEmpty()) {
					player.getMainHandItem().shrink(1);
					hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/fix_fault");
					broadcast(server, Component.translatable("mothership.intersolarsystem.fault_fixed",
							Component.translatable("mothership.intersolarsystem.fault." + fault)).withStyle(ChatFormatting.GREEN));
					fault = "";
					setDirty();
				}
			});
			return true;
		}
		return false;
	}

	// ---------------------------------------------------------------- the two-person reactor repair
	/** How long the second crew member has after the first half of the reactor repair (ticks). */
	static final long COOP_WINDOW = 1200;
	/** How far apart the two halves must be done (blocks): two stations, not one. */
	static final int COOP_APART = 12;
	private java.util.UUID coopFirst;
	private BlockPos coopAt;
	private long coopUntil;

	/**
	 * A coolant breach in the reactor takes two: each seals one side of the loop at a different station (the helm,
	 * a repair station, a navigation console...) at least a dozen blocks apart, the second within a minute of the
	 * first. It only happens with two or more aboard (VoyageEvents).
	 */
	private void coopRepair(ServerLevel level, BlockPos pos, ServerPlayer player,
			hu.kriwdi.intersolarsystem.ship.RepairMinigame board) {
		MinecraftServer server = level.getServer();
		long now = server.overworld().getGameTime();
		if (coopFirst != null && now > coopUntil) {
			coopFirst = null;
			broadcast(server, Component.translatable("mothership.intersolarsystem.coop_expired")
					.withStyle(ChatFormatting.RED));
		}
		if (coopFirst != null) {
			if (coopFirst.equals(player.getUUID())) {
				player.sendSystemMessage(Component.translatable("mothership.intersolarsystem.coop_need_other")
						.withStyle(ChatFormatting.GOLD));
				return;
			}
			if (coopAt != null && coopAt.closerThan(pos, COOP_APART)) {
				player.sendSystemMessage(Component.translatable("mothership.intersolarsystem.coop_same_spot", COOP_APART)
						.withStyle(ChatFormatting.GOLD));
				return;
			}
		}
		hu.kriwdi.intersolarsystem.ship.ShipRepairBoards.openExternal(server, player, board, 6, ok -> {
			if (!ok || !fault.equals("reactor")) {
				return;
			}
			long t = server.overworld().getGameTime();
			player.getMainHandItem().shrink(1);
			if (coopFirst == null || t > coopUntil) {
				coopFirst = player.getUUID();
				coopAt = pos.immutable();
				coopUntil = t + COOP_WINDOW;
				broadcast(server, Component.translatable("mothership.intersolarsystem.coop_half", player.getDisplayName(),
						COOP_WINDOW / 20).withStyle(ChatFormatting.GOLD));
				return;
			}
			if (coopFirst.equals(player.getUUID())) {
				return;
			}
			coopFirst = null;
			coopAt = null;
			broadcast(server, Component.translatable("mothership.intersolarsystem.fault_fixed",
					Component.translatable("mothership.intersolarsystem.fault.reactor")).withStyle(ChatFormatting.GREEN));
			fault = "";
			setDirty();
			hu.kriwdi.intersolarsystem.progress.ModAdvancements.coopRepair(server);
		});
	}

	/**
	 * The diagnostic consoles aboard: every system's state, the open fault and how to clear it, the drive, where the
	 * ship is or how far along its leg, the modules, and who is asleep.
	 */
	/** What the bridge's status wall shows: {location, target, fault} and {minutes left, progress %, drive tier}. */
	public String[] statusText() {
		return new String[] {location, target, fault};
	}

	public int[] statusNumbers(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		int left = target.isEmpty() ? 0 : (int) Math.max(0, (arrival - now) / 1200);
		int pct = target.isEmpty() ? 0 : (int) Math.round(Math.max(0, Math.min(1, progress(now))) * 100);
		return new int[] {left, pct, driveTier, SpaceCrane.get(server).built().size(), SpaceCrane.Module.values().length,
				VoyageEvents.storming(now) || VoyageEvents.stormWarning(now) ? 1 : 0};
	}

	public void diagnose(ServerLevel level, ServerPlayer player) {
		MinecraftServer server = level.getServer();
		long now = server.overworld().getGameTime();
		var panel = hu.kriwdi.intersolarsystem.core.ConsolePanel.of(
				Component.translatable("mothership.intersolarsystem.diag.title"));
		if (target.isEmpty()) {
			panel.sub(Component.translatable("mothership.intersolarsystem.diag.parked",
					Component.translatable("mothership.intersolarsystem.place." + location)));
		} else {
			double p = Math.max(0, progress(now));
			panel.sub(Component.translatable("mothership.intersolarsystem.diag.underway",
					Component.translatable("mothership.intersolarsystem.place." + target)));
			panel.bar(Component.translatable("mothership.intersolarsystem.diag.leg", Math.max(0, (arrival - now) / 1200)),
					(int) Math.round(p * 100), 100);
		}
		for (String system : FAULTS) {
			boolean broken = fault.equals(system);
			panel.check(!broken, Component.translatable("mothership.intersolarsystem.diag.system",
					Component.translatable("mothership.intersolarsystem.fault." + system)));
		}
		boolean ventsBad = fault.equals("vents");
		panel.check(!ventsBad, Component.translatable("mothership.intersolarsystem.diag.system",
				Component.translatable("mothership.intersolarsystem.fault.vents")));
		panel.check(!fault.equals("reactor"), Component.translatable("mothership.intersolarsystem.diag.system",
				Component.translatable("mothership.intersolarsystem.fault.reactor")));
		if (fault.equals("reactor")) {
			panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.BAD,
					Component.translatable("mothership.intersolarsystem.diag.fix_coop"));
		}
		if (fault.isEmpty()) {
			panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.GOOD,
					Component.translatable("mothership.intersolarsystem.diag.nominal"));
		} else {
			panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.BAD,
					Component.translatable(ventsBad ? "mothership.intersolarsystem.diag.fix_vents"
							: fault.equals("reactor") ? "mothership.intersolarsystem.diag.fix_reactor"
							: "mothership.intersolarsystem.diag.fix_kit",
							Component.translatable("mothership.intersolarsystem.fault." + fault)));
		}
		panel.bar(Component.translatable("spaceport.intersolarsystem.panel.drive", driveTier), driveTier, 7);
		panel.bar(Component.translatable("spaceport.intersolarsystem.panel.modules"),
				SpaceCrane.get(server).built().size(), SpaceCrane.Module.values().length);
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	private void helmRest(ServerLevel level, BlockPos pos, ServerPlayer player, long now) {
		if (!target.isEmpty()) {
			var panel = hu.kriwdi.intersolarsystem.core.ConsolePanel.of(
					Component.translatable("mothership.intersolarsystem.helm.title"))
					.sub(Component.translatable("mothership.intersolarsystem.travelling",
							Component.translatable("mothership.intersolarsystem.place." + target),
							Math.max(0, (arrival - now) / 1200)));
			Flyby.helmLines(level.getServer(), this, panel, player, now);
			if (VoyageEvents.cabinWaiting() || VoyageEvents.cabinAlongside()) {
				panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.INFO,
						Component.translatable("voyage.intersolarsystem.helm_distress"));
				panel.button(Component.translatable("voyage.intersolarsystem.helm_board"), () -> VoyageEvents.board(player));
			}
			if (VoyageEvents.storming(now) || VoyageEvents.stormWarning(now)) {
				panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.BAD,
						Component.translatable("voyage.intersolarsystem.helm_storm"));
			}
			panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
			return;
		}
		// A drive kit in hand upgrades the engines (each kit is built from the one before it).
		net.minecraft.world.item.ItemStack kit = player.getMainHandItem();
		int kitTier = kitTier(kit);
		if (kitTier > driveTier) {
			kit.shrink(1);
			setDriveTier(kitTier);
			level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 0.6F);
			broadcast(level.getServer(), Component.translatable("mothership.intersolarsystem.drive_upgraded", kitTier)
					.withStyle(ChatFormatting.GREEN));
			if (kitTier >= 7) {
				broadcast(level.getServer(), Component.translatable("mothership.intersolarsystem.turbo_installed")
						.withStyle(ChatFormatting.LIGHT_PURPLE));
			}
			return;
		}
		List<String> all = destinations();
		if (player.isShiftKeyDown()) {
			selected = Math.floorMod(selected + 1, all.size());
			setDirty();
			String choice = all.get(selected);
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.course_time",
					Component.translatable("mothership.intersolarsystem.place." + choice),
					hu.kriwdi.intersolarsystem.travel.TravelMath.formatDuration(legTicks(location, choice, now))));
			return;
		}
		helmPanel(level, pos, player);
	}

	/** The helm's panel: every station with its trip time and engine tier, the chosen course, and the buttons. */
	private void helmPanel(ServerLevel level, BlockPos pos, ServerPlayer player) {
		long now = level.getServer().overworld().getGameTime();
		List<String> all = destinations();
		int chosen = Math.floorMod(selected, all.size());
		var panel = hu.kriwdi.intersolarsystem.core.ConsolePanel.of(
				Component.translatable("mothership.intersolarsystem.helm.title"))
				.sub(Component.translatable("mothership.intersolarsystem.helm.status",
						Component.translatable("mothership.intersolarsystem.place." + location), driveTier));
		for (int i = 0; i < all.size(); i++) {
			String dest = all.get(i);
			Component name = Component.translatable("mothership.intersolarsystem.place." + dest);
			Component row;
			if (dest.equals(location)) {
				row = Component.translatable("mothership.intersolarsystem.helm.row_here", name);
			} else {
				row = Component.translatable("mothership.intersolarsystem.helm.row", name,
						hu.kriwdi.intersolarsystem.travel.TravelMath.formatDuration(legTicks(location, dest, now)),
						tierFor(dest));
			}
			if (i == chosen) {
				panel.check(true, Component.literal("▶ ").append(row));
			} else if (tierFor(dest) > driveTier) {
				panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.BAD, row);
			} else if (dest.equals(location)) {
				panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.HINT, row);
			} else {
				panel.text(row);
			}
		}
		panel.gap().line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.HINT,
				Component.translatable("mothership.intersolarsystem.helm.hint"));
		panel.button(Component.translatable("mothership.intersolarsystem.helm.next"), () -> {
			if (target.isEmpty()) {
				selected = Math.floorMod(chosen + 1, all.size());
				setDirty();
				helmPanel(level, pos, player);
			}
		});
		panel.button(Component.translatable("mothership.intersolarsystem.helm.previous"), () -> {
			if (target.isEmpty()) {
				selected = Math.floorMod(chosen - 1, all.size());
				setDirty();
				helmPanel(level, pos, player);
			}
		});
		panel.primary(Component.translatable("mothership.intersolarsystem.helm.engage"),
				() -> engage(level, pos, player, all.get(chosen)));
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	private void engage(ServerLevel level, BlockPos pos, ServerPlayer player, String choice) {
		long now = level.getServer().overworld().getGameTime();
		if (!target.isEmpty() || !fault.isEmpty()) {
			return;
		}
		if (tierFor(choice) > driveTier) {
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.needs_tier", tierFor(choice))
					.withStyle(ChatFormatting.RED));
			return;
		}
		if (choice.equals(location)) {
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.here",
					Component.translatable("mothership.intersolarsystem.place." + location)));
			return;
		}
		long leg = legTicks(location, choice, now);
		target = choice;
		arrival = now + leg;
		departed = now;
		assistDone = false;
		setDirty();
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.5F);
		hu.kriwdi.intersolarsystem.progress.ShipLog.record(level.getServer(), "depart",
				"@mothership.intersolarsystem.place." + location, "@mothership.intersolarsystem.place." + target,
				String.valueOf(Math.max(1, leg / 1200)));
		broadcast(level.getServer(), Component.translatable("mothership.intersolarsystem.departing",
				Component.translatable("mothership.intersolarsystem.place." + target), Math.max(1, leg / 1200)));
	}

	private void tick(MinecraftServer server) {
		if (target.isEmpty()) {
			return;
		}
		long now = server.overworld().getGameTime();
		long left = arrival - now;
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (!fault.isEmpty()) {
			VoyageEvents.stormOnly(server, now);
			// Holding course until the fault is fixed: the arrival moves back with the clock.
			arrival += 20;
			setDirty();
			if (now % 600 < 20) {
				broadcast(server, Component.translatable("mothership.intersolarsystem.fault_reminder",
						Component.translatable("mothership.intersolarsystem.fault." + fault)).withStyle(ChatFormatting.RED));
			}
			return;
		}
		// Something may happen on the way: how likely and what depends on where along the leg (VoyageEvents).
		VoyageEvents.tick(server, this, now);
		if (left <= 0) {
			hu.kriwdi.intersolarsystem.progress.ShipLog.record(server, "arrive",
					"@mothership.intersolarsystem.place." + target);
			location = target;
			target = "";
			setDirty();
			hu.kriwdi.intersolarsystem.ship.Hibernation.wakeAll(server, "arrival");
			// From Proxima the long-range scope resolves Alpha Centauri's planets, a fifth of a light year away.
			if (location.startsWith("proxima") || location.equals("umbra_orbit")) {
				hu.kriwdi.intersolarsystem.travel.Discoveries.discover(server, "rime");
				hu.kriwdi.intersolarsystem.travel.Discoveries.discover(server, "hollow");
			}
			broadcast(server, Component.translatable("mothership.intersolarsystem.arrived",
					Component.translatable("mothership.intersolarsystem.place." + location)).withStyle(ChatFormatting.GREEN));
		}
	}

	static void broadcast(MinecraftServer server, Component message) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space != null) {
			space.players().forEach(p -> p.sendSystemMessage(message));
		}
	}

	// ---------------------------------------------------------------- hangar lift
	/** Down to the body the mothership orbits (aboard: down; elsewhere: back up to the hangar). */
	public void lift(ServerLevel level, ServerPlayer player) {
		MinecraftServer server = level.getServer();
		if (!level.dimension().equals(ShipDimensions.MOTHERSHIP)) {
			board(player);
			return;
		}
		if (!target.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("mothership.intersolarsystem.lift_travelling"));
			return;
		}
		if ("mars_orbit".equals(location)) {
			ServerLevel mars = server.getLevel(ShipDimensions.MARS);
			if (mars != null) {
				hu.kriwdi.intersolarsystem.space.MarsSites.ensureBuilt(mars);
				int[] zone = hu.kriwdi.intersolarsystem.space.MarsSites.LANDING_ZONE;
				BlockPos at = MoonSites.surface(mars, zone[0] - 8, zone[1]);
				player.teleport(new TeleportTransition(mars, Vec3.atBottomCenterOf(at), Vec3.ZERO, player.getYRot(), 0.0F,
						TeleportTransition.DO_NOTHING));
			}
		} else if (hu.kriwdi.intersolarsystem.space.Worlds.byStation(location).isPresent()) {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.byStation(location).get();
			ServerLevel far = server.getLevel(w.dimension());
			if (far != null) {
				hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(far, w);
				BlockPos at = MoonSites.surface(far, w.landX() - 8, w.landZ());
				if (at.getY() <= far.getMinY() + 1) {
					at = hu.kriwdi.intersolarsystem.space.Worlds.emergencyPad(far, w);
				}
				player.teleport(new TeleportTransition(far, Vec3.atBottomCenterOf(at), Vec3.ZERO, player.getYRot(), 0.0F,
						TeleportTransition.DO_NOTHING));
			}
		} else if ("moon_orbit".equals(location)) {
			ServerLevel moon = server.getLevel(ShipDimensions.MOON);
			if (moon != null) {
				int[] zone = MoonSites.LANDING_ZONE;
				BlockPos at = MoonSites.surface(moon, zone[0] + 6, zone[1] + 6);
				player.teleport(new TeleportTransition(moon, Vec3.atBottomCenterOf(at.above()), Vec3.ZERO, player.getYRot(), 0.0F,
						TeleportTransition.DO_NOTHING));
			}
		} else {
			ServerLevel orbit = server.getLevel(ShipDimensions.ORBIT);
			if (orbit != null) {
				player.teleport(new TeleportTransition(orbit, new Vec3(0.5, 119, -17.5), Vec3.ZERO, player.getYRot(), 0.0F,
						TeleportTransition.DO_NOTHING));
			}
		}
		player.sendSystemMessage(Component.translatable("mothership.intersolarsystem.lift_down"));
	}

	private static Mothership load(CompoundTag t) {
		Mothership m = new Mothership();
		m.built = t.getBooleanOr("built", false);
		m.location = t.getStringOr("location", "earth_orbit");
		m.target = t.getStringOr("target", "");
		m.arrival = t.getLongOr("arrival", 0L);
		m.selected = t.getIntOr("selected", 0);
		m.fault = t.getStringOr("fault", "");
		m.driveTier = t.getIntOr("driveTier", BASE_TIER);
		m.layout = t.getIntOr("layout", 1);
		m.departed = t.getLongOr("departed", 0L);
		m.assistDone = t.getBooleanOr("assistDone", false);
		return m;
	}

	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		t.putBoolean("built", built);
		t.putString("location", location);
		t.putString("target", target);
		t.putLong("arrival", arrival);
		t.putInt("selected", selected);
		t.putString("fault", fault);
		t.putInt("driveTier", driveTier);
		t.putInt("layout", layout);
		t.putLong("departed", departed);
		t.putBoolean("assistDone", assistDone);
		return t;
	}
}
