package hu.kriwdi.intersolarsystem.spaceport;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.spaceport.Facility.Need;
import hu.kriwdi.intersolarsystem.travel.CelestialBody;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;

/**
 * The space crane: the mothership's own crane, run from a console in the hangar. It takes the materials for an add-on
 * module (no kit, no trip back to Earth) and builds the module on the hull's mount points, block by block, wherever
 * the mothership is. Blueprints: tools/worldgen/wheel_ship.py (the ring sectors the base wheel leaves open).
 *
 * <ul>
 * <li><b>Radiation shielding</b>: solar flares and micrometeor showers no longer break anything aboard.</li>
 * <li><b>Extra tanks and cargo hold</b>: journeys take a quarter less time; a hold full of chests under the belly.</li>
 * <li><b>Observation dome and lab</b>: the telescope shows the bodies and sites at the station, and every station
 * with its travel time and the engine tier it needs.</li>
 * <li><b>Solar and RTG wing</b>: the power bus no longer fails.</li>
 * </ul>
 */
public final class SpaceCrane extends SavedData {
	public enum Module {
		SHIELDING("shielding", List.of(new Need("intersolarsystem:titanium_plate", 32),
				new Need("intersolarsystem:mare_basalt", 32), new Need("intersolarsystem:iridium_ingot", 8),
				new Need("intersolarsystem:truss", 16))),
		TANKS("tanks", List.of(new Need("intersolarsystem:aluminium_ingot", 48),
				new Need("intersolarsystem:titanium_plate", 16), new Need("intersolarsystem:pipe", 24),
				new Need("minecraft:iron_block", 8))),
		DOME("dome", List.of(new Need("intersolarsystem:station_glass", 48), new Need("intersolarsystem:truss", 12),
				new Need("intersolarsystem:lab_bench", 2), new Need("intersolarsystem:specimen_tank", 2),
				new Need("intersolarsystem:salvaged_circuit", 12))),
		WING("wing", List.of(new Need("intersolarsystem:solar_cell", 24), new Need("intersolarsystem:truss", 24),
				new Need("intersolarsystem:cable", 32), new Need("intersolarsystem:uranium_fuel_rod", 4)));

		private final String id;
		private final List<Need> needs;

		Module(String id, List<Need> needs) {
			this.id = id;
			this.needs = needs;
		}

		public String id() {
			return id;
		}

		public List<Need> needs() {
			return needs;
		}

		public String blueprint() {
			return "module_" + id;
		}

		Component title() {
			return Component.translatable("space_crane.intersolarsystem.module." + id);
		}
	}

	/** The console's place aboard: in the hangar, two blocks from the hangar console. */
	public static final BlockPos CONSOLE = Mothership.template(242, 36, 17);
	/** Blocks the crane sets per tick (the shielding is ~25 000 blocks: half a minute). */
	private static final int BLOCKS_PER_TICK = 40;
	/** A quarter off every journey with the extra tanks. */
	public static final double TANK_SPEEDUP = 0.75;

	public static final Codec<SpaceCrane> CODEC = CompoundTag.CODEC.xmap(SpaceCrane::load, SpaceCrane::save);
	public static final SavedDataType<SpaceCrane> TYPE = new SavedDataType<>(ModIds.id("space_crane"), SpaceCrane::new, CODEC,
			null);

	private final EnumSet<Module> built = EnumSet.noneOf(Module.class);
	private final EnumMap<Module, Map<String, Integer>> delivered = new EnumMap<>(Module.class);
	private int selected;
	private int building = -1;
	private int buildIndex;

	public static SpaceCrane get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> get(server).tick(server));
		ServerLifecycleEvents.SERVER_STARTED.register(SpaceCrane::ensureConsole);
	}

	public static boolean has(MinecraftServer server, Module module) {
		return get(server).built.contains(module);
	}

	/** Testing: the modules placed at once (modules already built stay; nothing is taken down). */
	public static void testBuild(MinecraftServer server, java.util.Set<Module> modules) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		SpaceCrane c = get(server);
		if (space == null || !Mothership.get(server).built()) {
			return;
		}
		for (Module m : modules) {
			if (c.built.add(m)) {
				Mothership.buildBlueprint(space, m.blueprint());
			}
			if (c.building == m.ordinal()) {
				c.building = -1;
				c.buildIndex = 0;
			}
		}
		c.setDirty();
	}

	public java.util.Set<Module> built() {
		return java.util.Collections.unmodifiableSet(built);
	}

	/** Puts the console in the hangar (a mothership launched before the crane existed gets it on the next start). */
	public static void ensureConsole(MinecraftServer server) {
		if (!Mothership.get(server).built()) {
			return;
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return;
		}
		space.getChunk(CONSOLE.getX() >> 4, CONSOLE.getZ() >> 4);
		if (!space.getBlockState(CONSOLE).is(UrbanBlocks.SPACE_CRANE_CONSOLE)) {
			space.setBlock(CONSOLE, UrbanBlocks.SPACE_CRANE_CONSOLE.defaultBlockState()
					.setValue(ShipFacingBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		}
	}

	// ---------------------------------------------------------------- the console
	public void console(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
		if (level.dimension().equals(ShipDimensions.OUTPOST)) {
			// A deep-space station's own crane, in its hub.
			Stations.console(level, pos, player);
			return;
		}
		if (!level.dimension().equals(ShipDimensions.MOTHERSHIP) || !Mothership.get(level.getServer()).built()) {
			player.sendOverlayMessage(Component.translatable("space_crane.intersolarsystem.not_aboard"));
			return;
		}
		if (building >= 0) {
			Module m = Module.values()[building];
			int size = Blueprint.of(m.blueprint()).size();
			player.sendOverlayMessage(Component.translatable("space_crane.intersolarsystem.building", m.title(),
					buildIndex * 100 / Math.max(1, size)));
			return;
		}
		if (built.size() == Module.values().length) {
			ConsolePanel panel = ConsolePanel.of(Component.translatable("space_crane.intersolarsystem.panel.title"))
					.sub(Component.translatable("space_crane.intersolarsystem.all_built"));
			for (Module m : Module.values()) {
				panel.check(true, m.title()).line(ConsolePanel.Tone.HINT,
						Component.translatable("space_crane.intersolarsystem.effect." + m.id()));
			}
			if (Stations.siteHere(level.getServer())) {
				panel.button(Component.translatable("station.intersolarsystem.button.station"),
						() -> Stations.mothershipPanel(level, pos, player));
			}
			if (Terraforming.here(level.getServer())) {
				panel.button(Component.translatable("terraform.intersolarsystem.button"), () -> Terraforming.panel(player));
			}
			panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
			return;
		}
		Module[] all = Module.values();
		if (built.contains(all[Math.floorMod(selected, all.length)])) {
			selected = next(selected);
		}
		if (held.isEmpty() && player.isShiftKeyDown()) {
			selected = next(selected);
			setDirty();
		}
		Module module = all[Math.floorMod(selected, all.length)];
		Map<String, Integer> have = delivered.computeIfAbsent(module, k -> new HashMap<>());
		if (!held.isEmpty()) {
			String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
			for (Need need : module.needs()) {
				if (need.item().equals(id)) {
					int got = have.getOrDefault(id, 0);
					int take = Math.min(need.count() - got, held.getCount());
					held.shrink(take);
					have.put(id, got + take);
					setDirty();
					player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.delivered",
							held.getItem().getDefaultInstance().getHoverName(), got + take, need.count()));
					break;
				}
			}
		}
		boolean done = true;
		for (Need need : module.needs()) {
			done &= have.getOrDefault(need.item(), 0) >= need.count();
		}
		if (!done) {
			if (held.isEmpty()) {
				panel(level, pos, player);
			}
			return;
		}
		delivered.remove(module);
		building = module.ordinal();
		buildIndex = 0;
		setDirty();
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.7F);
		broadcast(level.getServer(), Component.translatable("space_crane.intersolarsystem.started", module.title(),
				Component.translatable("space_crane.intersolarsystem.where." + module.id())).withStyle(ChatFormatting.AQUA));
	}

	/** The console's panel: the selected module, what it does, its materials, and a button to pick another one. */
	private void panel(ServerLevel level, BlockPos pos, ServerPlayer player) {
		Module[] all = Module.values();
		Module module = all[Math.floorMod(selected, all.length)];
		ConsolePanel panel = ConsolePanel.of(Component.translatable("space_crane.intersolarsystem.panel.title"))
				.sub(Component.translatable("space_crane.intersolarsystem.header", module.title(), built.size(), all.length))
				.line(ConsolePanel.Tone.INFO, Component.translatable("space_crane.intersolarsystem.effect." + module.id()));
		for (Module m : all) {
			if (built.contains(m)) {
				panel.check(true, m.title());
			}
		}
		Spaceports.materials(panel, module.needs(), delivered.computeIfAbsent(module, k -> new HashMap<>()));
		panel.gap().line(ConsolePanel.Tone.HINT, Component.translatable("space_crane.intersolarsystem.hint"));
		if (built.size() < all.length - 1) {
			panel.button(Component.translatable("space_crane.intersolarsystem.panel.next_module"), () -> {
				if (building < 0 && player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 64) {
					selected = next(selected);
					setDirty();
					panel(level, pos, player);
				}
			});
		}
		if (Stations.siteHere(level.getServer())) {
			panel.button(Component.translatable("station.intersolarsystem.button.station"),
					() -> Stations.mothershipPanel(level, pos, player));
		}
		if (Terraforming.here(level.getServer())) {
			panel.button(Component.translatable("terraform.intersolarsystem.button"), () -> Terraforming.panel(player));
		}
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** The next module not built yet after {@code from}. */
	private int next(int from) {
		Module[] all = Module.values();
		for (int i = 1; i <= all.length; i++) {
			int n = Math.floorMod(from + i, all.length);
			if (!built.contains(all[n])) {
				return n;
			}
		}
		return from;
	}

	private void tick(MinecraftServer server) {
		if (building < 0) {
			return;
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			return;
		}
		Module module = Module.values()[building];
		List<Blueprint.Entry> blocks = Blueprint.of(module.blueprint());
		for (int i = 0; i < BLOCKS_PER_TICK && buildIndex < blocks.size(); i++) {
			Blueprint.Entry e = blocks.get(buildIndex++);
			BlockPos p = Blueprint.place(Mothership.ORIGIN, Rotation.NONE, e);
			space.getChunk(p.getX() >> 4, p.getZ() >> 4);
			space.setBlock(p, e.state(), Block.UPDATE_CLIENTS);
			if (i == 0 && buildIndex % 8 == 0) {
				space.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3,
						0.3, 0.3, 0.05);
				space.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6F, 0.7F);
			}
		}
		if (buildIndex >= blocks.size()) {
			built.add(module);
			building = -1;
			buildIndex = 0;
			broadcast(server, Component.translatable("space_crane.intersolarsystem.done", module.title())
					.withStyle(ChatFormatting.GREEN));
			broadcast(server, Component.translatable("space_crane.intersolarsystem.effect." + module.id())
					.withStyle(ChatFormatting.GREEN));
		}
		setDirty();
	}

	private static void broadcast(MinecraftServer server, Component message) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space != null) {
			space.players().forEach(p -> p.sendSystemMessage(message));
		}
	}

	// ---------------------------------------------------------------- the telescope
	/** What the dome's telescope shows: the bodies here, then every station with its trip time and engine tier. */
	public static void telescope(ServerLevel level, BlockPos pos, ServerPlayer player) {
		MinecraftServer server = level.getServer();
		// A telescope on a world (Helios' coronagraph) only observes; the deck's also shows the mothership's routes.
		if (!level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP)) {
			ConsolePanel.of(Component.translatable("space_crane.intersolarsystem.scope.title"))
					.primary(Component.translatable("space_crane.intersolarsystem.scope.observe"),
							() -> hu.kriwdi.intersolarsystem.science.Observatory.observe(level, player))
					.button(Component.translatable("space_crane.intersolarsystem.scope.skyview"),
							() -> hu.kriwdi.intersolarsystem.science.SkyView.open(level, player))
					.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
			return;
		}
		Mothership m = Mothership.get(server);
		long now = server.overworld().getGameTime();
		if (!m.built()) {
			return;
		}
		level.playSound(null, pos, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
		ConsolePanel panel = ConsolePanel.of(Component.translatable("space_crane.intersolarsystem.scope.title"));
		if (!m.target().isEmpty()) {
			panel.sub(Component.translatable("space_crane.intersolarsystem.scope.travelling",
					Component.translatable("mothership.intersolarsystem.place." + m.target()),
					Math.max(0, (m.arrival() - now) / 1200)))
					.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
			return;
		}
		String station = m.station();
		panel.sub(Component.translatable("space_crane.intersolarsystem.scope.header",
				Component.translatable("mothership.intersolarsystem.place." + station)));
		for (String body : bodiesAround(station)) {
			panel.line(ConsolePanel.Tone.TEXT, Component.translatable("space_crane.intersolarsystem.scope.body",
					Component.translatable("body.intersolarsystem." + body),
					String.format(java.util.Locale.ROOT, "%.2f", ResearchShip.gravity(body)), SurveySite.on(body).size()));
		}
		panel.gap().header(Component.translatable("space_crane.intersolarsystem.scope.routes"));
		for (String dest : Mothership.destinations()) {
			if (dest.equals(station)) {
				continue;
			}
			int tier = Mothership.tierFor(dest);
			boolean ok = tier <= m.driveTier();
			Component route = Component.translatable("space_crane.intersolarsystem.scope.route",
					Component.translatable("mothership.intersolarsystem.place." + dest),
					hu.kriwdi.intersolarsystem.travel.TravelMath.formatDuration(m.legTicks(station, dest, now)), tier);
			if (ok) {
				panel.check(true, route);
			} else {
				panel.line(ConsolePanel.Tone.BAD, route);
			}
		}
		panel.primary(Component.translatable("space_crane.intersolarsystem.scope.observe"),
				() -> hu.kriwdi.intersolarsystem.science.Observatory.observe(level, player));
		panel.button(Component.translatable("space_crane.intersolarsystem.scope.skyview"),
				() -> hu.kriwdi.intersolarsystem.science.SkyView.open(level, player));
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** Every body at a station, gas giants and fields included. */
	static List<String> bodiesAround(String station) {
		if (station.equals("earth_orbit")) {
			return List.of("earth");
		}
		if (station.equals("moon_orbit")) {
			return List.of("moon");
		}
		return SolarSystem.bodies().stream().filter(b -> b.viaMothership() && b.station().equals(station)
				&& b.status() != CelestialBody.Status.LOCKED).map(CelestialBody::id).toList();
	}

	// ---------------------------------------------------------------- saving
	private static SpaceCrane load(CompoundTag t) {
		SpaceCrane c = new SpaceCrane();
		for (Module m : Module.values()) {
			if (t.getBooleanOr("built_" + m.id(), false)) {
				c.built.add(m);
			}
			CompoundTag d = t.getCompoundOrEmpty("delivered_" + m.id());
			if (!d.isEmpty()) {
				Map<String, Integer> map = new HashMap<>();
				for (String k : d.keySet()) {
					map.put(k, d.getIntOr(k, 0));
				}
				c.delivered.put(m, map);
			}
		}
		c.selected = t.getIntOr("selected", 0);
		c.building = t.getIntOr("building", -1);
		c.buildIndex = t.getIntOr("buildIndex", 0);
		return c;
	}

	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		for (Module m : Module.values()) {
			t.putBoolean("built_" + m.id(), built.contains(m));
			Map<String, Integer> map = delivered.get(m);
			if (map != null && !map.isEmpty()) {
				CompoundTag d = new CompoundTag();
				map.forEach(d::putInt);
				t.put("delivered_" + m.id(), d);
			}
		}
		t.putInt("selected", selected);
		t.putInt("building", building);
		t.putInt("buildIndex", buildIndex);
		return t;
	}
}
