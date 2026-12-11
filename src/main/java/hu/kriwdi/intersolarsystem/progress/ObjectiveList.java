package hu.kriwdi.intersolarsystem.progress;

import java.util.List;
import java.util.function.ToIntFunction;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.spaceport.Facility;
import hu.kriwdi.intersolarsystem.spaceport.Mothership;
import hu.kriwdi.intersolarsystem.spaceport.ResearchShip;
import hu.kriwdi.intersolarsystem.spaceport.Section;
import hu.kriwdi.intersolarsystem.spaceport.SpaceCrane;
import hu.kriwdi.intersolarsystem.spaceport.SpaceportState;

/**
 * Every objective, in the order the game is played. The main track walks from the dead Earth to Proxima; the side
 * tracks open on the way (the mothership's extras once it flies, the Vael once Proxima b is reached). Each objective
 * reads the world's own state, so it follows what the players did however they did it.
 */
public final class ObjectiveList {
	public enum Track { MAIN, SHIP, VAEL, GEAR, SURVIVAL, SCIENCE, VOYAGE }

	/** {@code progress} is clamped to {@code goal}; the objective is done when it reaches it. */
	public record Objective(String id, Track track, String chapter, int goal, ToIntFunction<Objectives.Context> progress) {
	}

	/** Items whose holding an objective watches (Objectives tracks these in the players' inventories). */
	static final java.util.Set<String> HELD = new java.util.HashSet<>();

	private ObjectiveList() {
	}

	private static Objective main(String id, String chapter, int goal, ToIntFunction<Objectives.Context> p) {
		return new Objective(id, Track.MAIN, chapter, goal, p);
	}

	private static ToIntFunction<Objectives.Context> visit(ResourceKey<Level> dim) {
		return c -> c.visited(dim) ? 1 : 0;
	}

	private static ToIntFunction<Objectives.Context> visit(String body) {
		return c -> Worlds.byBody(body).map(w -> c.visited(w.dimension()) ? 1 : 0).orElse(0);
	}

	private static ToIntFunction<Objectives.Context> held(String item) {
		String id = item.contains(":") ? item : "intersolarsystem:" + item;
		HELD.add(id);
		return c -> c.held(id) ? 1 : 0;
	}

	/** How many of these items have been held (each counts once). */
	private static ToIntFunction<Objectives.Context> heldAll(String... items) {
		List<ToIntFunction<Objectives.Context>> each = java.util.Arrays.stream(items).map(ObjectiveList::held).toList();
		return c -> each.stream().mapToInt(f -> f.applyAsInt(c)).sum();
	}

	private static ToIntFunction<Objectives.Context> anyOf(ToIntFunction<Objectives.Context> count) {
		return c -> Math.min(1, count.applyAsInt(c));
	}

	private static Objective gear(String id, int goal, ToIntFunction<Objectives.Context> p) {
		return new Objective(id, Track.GEAR, "gear", goal, p);
	}

	private static ToIntFunction<Objectives.Context> shipTier(int tier) {
		return c -> c.shipTier() >= tier ? 1 : 0;
	}

	private static ToIntFunction<Objectives.Context> driveTier(int tier) {
		return c -> Mothership.get(c.server()).built() && Mothership.get(c.server()).driveTier() >= tier ? 1 : 0;
	}

	private static Objective survival(String id, int goal, ToIntFunction<Objectives.Context> p) {
		return new Objective(id, Track.SURVIVAL, "survival", goal, p);
	}

	private static Objective science(String id, int goal, ToIntFunction<Objectives.Context> p) {
		return new Objective(id, Track.SCIENCE, "science", goal, p);
	}

	private static Objective voyage(String id, int goal, ToIntFunction<Objectives.Context> p) {
		return new Objective(id, Track.VOYAGE, "voyage", goal, p);
	}

	/** Codex entries researched, by the crew member who has the most (online). */
	private static ToIntFunction<Objectives.Context> researched() {
		return c -> c.server().getPlayerList().getPlayers().stream()
				.mapToInt(p -> hu.kriwdi.intersolarsystem.gear.Codex.of(p).researched.size()).max().orElse(0);
	}

	private static ToIntFunction<Objectives.Context> logEntries() {
		return c -> ShipLog.get(c.server()).entries().size();
	}

	private static ToIntFunction<Objectives.Context> found(String body) {
		return c -> hu.kriwdi.intersolarsystem.travel.SolarSystem.discovered().contains(body) ? 1 : 0;
	}

	public static final List<Objective> ALL = List.of(
			// The dead Earth.
			main("board_ship", "earth", 1, visit(ShipDimensions.INTERIOR)),
			main("salvage", "earth", 3, heldAll("scrap_metal", "salvaged_wiring", "salvaged_circuit")),
			main("aluminium", "earth", 1, held("aluminium_ingot")),
			main("titanium", "earth", 1, held("titanium_plate")),
			main("suit", "earth", 2, heldAll("space_helmet", "space_suit")),
			main("ion_parts", "earth", 3, heldAll("rare_earth_magnet", "battery_cell", "solar_cell")),
			main("ion_drive", "earth", 1, shipTier(2)),
			main("orbit", "earth", 1, visit(ShipDimensions.ORBIT)),
			main("moon", "earth", 1, visit(ShipDimensions.MOON)),
			main("fusion_parts", "earth", 2, heldAll("helium3_regolith", "uranium_fuel_rod")),
			main("fusion_drive", "earth", 1, shipTier(3)),
			// The Kármán spaceport and the mothership.
			main("spaceport", "spaceport", 1, c -> SpaceportState.get(c.server()).sites().isEmpty() ? 0 : 1),
			main("facilities", "spaceport", Facility.values().length, c -> SpaceportState.get(c.server()).sites()
					.stream().mapToInt(s -> (int) java.util.Arrays.stream(Facility.values())
							.filter(f -> s.facility(f).calibrated).count()).max().orElse(0)),
			main("sections", "spaceport", Section.mothershipSections(), c -> SpaceportState.get(c.server()).sites()
					.stream().mapToInt(s -> s.sectionsDone).max().orElse(0)),
			main("launch", "spaceport", 1, c -> Mothership.get(c.server()).built() ? 1 : 0),
			// The inner planets.
			main("mars", "inner", 1, visit(ShipDimensions.MARS)),
			main("belt", "inner", 1, visit("asteroid_belt")),
			main("iridium", "inner", 1, held("iridium_ingot")),
			main("plasma_drive", "inner", 1, driveTier(4)),
			// The giants.
			main("pressure_suit", "giants", 1, held("pressure_module")),
			main("jupiter", "giants", 1, visit("jupiter")),
			main("metallic_hydrogen", "giants", 1, held("metallic_hydrogen")),
			main("hydrogen_drive", "giants", 1, driveTier(5)),
			main("saturn", "giants", 1, visit("saturn")),
			main("deuterium", "giants", 2, heldAll("deuterium_ice", "tholin_resin")),
			main("deuterium_drive", "giants", 1, driveTier(6)),
			main("ice_giants", "giants", 2, c -> visit("uranus").applyAsInt(c) + visit("neptune").applyAsInt(c)),
			// The edge of the Solar System.
			main("pluto", "edge", 1, visit("pluto")),
			main("silent_crystal", "edge", 1, held("silent_crystal")),
			main("turbo_drive", "edge", 1, driveTier(7)),
			main("oort", "edge", 1, visit("oort_cloud")),
			main("proxima_found", "edge", 1, found("proxima_b")),
			// Proxima.
			main("proxima_b", "proxima", 1, visit("proxima_b")),
			main("proxima_cd", "proxima", 2, c -> visit("proxima_c").applyAsInt(c) + visit("proxima_d").applyAsInt(c)),
			// The mothership's extras (open once it flies).
			new Objective("research_ship", Track.SHIP, "ship", 1,
					c -> ResearchShip.get(c.server()).phase() == ResearchShip.Phase.NONE ? 0 : 1),
			new Objective("modules", Track.SHIP, "ship", SpaceCrane.Module.values().length,
					c -> SpaceCrane.get(c.server()).built().size()),
			new Objective("station", Track.SHIP, "ship", 1,
					c -> hu.kriwdi.intersolarsystem.spaceport.Stations.get(c.server()).all().isEmpty() ? 0 : 1),
			new Objective("terraform", Track.SHIP, "ship", 4,
					c -> hu.kriwdi.intersolarsystem.spaceport.Terraforming.stage(c.server())),
			new Objective("elder_vaults", Track.SHIP, "ship", 2, c -> {
				int n = 0;
				for (var v : hu.kriwdi.intersolarsystem.ruins.ElderVaults.ALL) {
					n += hu.kriwdi.intersolarsystem.ruins.ElderVaults.open(c.server(), v) ? 1 : 0;
				}
				return n;
			}),
			// Survival gear (open once aboard): better tools, the suit's modules, field repairs.
			gear("scrap_sensor", 1, held("scrap_sensor")),
			gear("titanium_tools", 1, held("titanium_pickaxe")),
			gear("multitool", 1, held("multitool")),
			gear("repair_kit", 1, held("repair_kit")),
			gear("suit_modules", 3, heldAll("thermal_module", "pressure_module", "radiation_module")),
			gear("eva", 2, heldAll("safety_tether", "mmu_pack")),
			gear("graffiti", 1, held("spray_can")),
			gear("rover", 1, anyOf(heldAll("scout_rover", "hauler_rover"))),
			gear("holomap", 1, held("holomap")),
			gear("scanner", 1, anyOf(heldAll("resource_scanner", "deep_scanner"))),
			gear("expedition", hu.kriwdi.intersolarsystem.survey.Expeditions.SITES,
					c -> hu.kriwdi.intersolarsystem.survey.Expeditions.bestSites(c.server())),
			// Staying alive (open once aboard): radiation, wounds, water, news from the camps, weather, a home.
			survival("survive_dosimeter", 1, held("dosimeter")),
			survival("survive_medicine", 2, heldAll("medkit", "splint")),
			survival("survive_water", 1, held("clean_water_canister")),
			survival("survive_radio", 1, held("field_radio")),
			survival("survive_weather", 1, held("weather_station")),
			survival("survive_habitat", 1, held("habitat_kit")),
			survival("survive_air", 2, heldAll("oxygen_generator", "hydroponic_tray")),
			// Knowing things (open once in orbit): the codex, the lab, the sky, and something for the long nights.
			science("science_codex", 10, researched()),
			science("science_lab", 1, held("lab_bench")),
			science("science_codex_more", 30, researched()),
			science("science_telescope", 1, held("observatory_telescope")),
			science("science_arcade", 1, held("arcade_cabinet")),
			science("science_cartridges", 3, heldAll("cartridge_orbit_courier", "cartridge_wreck_runner",
					"cartridge_hull_patcher")),
			science("science_codex_all", 60, researched()),
			// The long voyage (open once the mothership flies): fit, logged, armed against the giants of Alpha Centauri.
			voyage("voyage_fitness", 1, held("exercise_band")),
			voyage("voyage_log", 5, logEntries()),
			voyage("voyage_deterrent", 1, held("sonic_deterrent")),
			voyage("voyage_resonator", 1, held("hand_resonator")),
			voyage("voyage_rime", 1, visit("rime")),
			voyage("voyage_choir", 1, held("choir_pearl")),
			voyage("voyage_hollow", 1, visit("hollow")),
			voyage("voyage_burrower", 1, held("burrower_tooth")),
			// The Vael (open once Proxima b is reached).
			new Objective("umbra_found", Track.VAEL, "vael", 1, found("umbra")),
			new Objective("umbra_visit", Track.VAEL, "vael", 1, visit("umbra")),
			new Objective("vael_trade", Track.VAEL, "vael", 1, c -> c.marked("vael_trade") ? 1 : 0),
			new Objective("vael_home", Track.VAEL, "vael", 1,
					c -> hu.kriwdi.intersolarsystem.vael.UmbraHomes.get(c.server()).total() > 0 ? 1 : 0),
			// Standing with the Vael and their tongue (the best of the crew counts).
			new Objective("vael_guest", Track.VAEL, "vael", hu.kriwdi.intersolarsystem.vael.VaelStanding.AT[1],
					c -> hu.kriwdi.intersolarsystem.vael.VaelStanding.best(c.server(), e -> e.rep())),
			new Objective("vael_tongue", Track.VAEL, "vael", 30,
					c -> hu.kriwdi.intersolarsystem.vael.VaelStanding.best(c.server(), e -> e.learned().size())),
			new Objective("vael_tasks", Track.VAEL, "vael", 3,
					c -> hu.kriwdi.intersolarsystem.vael.VaelStanding.best(c.server(), e -> Math.min(3, e.stage() / 2))),
			new Objective("vael_kin", Track.VAEL, "vael", 1,
					c -> hu.kriwdi.intersolarsystem.vael.VaelStanding.best(c.server(), e -> e.kin() ? 1 : 0)),
			new Objective("horizon", Track.VAEL, "vael", 1,
					c -> hu.kriwdi.intersolarsystem.vael.HorizonExpedition.anyEnding(c.server()) ? 1 : 0));

	/** Whether a side track has opened (the main track is always open). */
	static boolean open(Track track, java.util.Set<String> done) {
		return switch (track) {
			case MAIN -> true;
			case SHIP -> done.contains("launch");
			case VAEL -> done.contains("proxima_b") || done.contains("umbra_found");
			case GEAR, SURVIVAL -> done.contains("board_ship");
			case SCIENCE -> done.contains("orbit");
			case VOYAGE -> done.contains("launch");
		};
	}
}
