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
	public enum Track { MAIN, SHIP, VAEL }

	/** {@code progress} is clamped to {@code goal}; the objective is done when it reaches it. */
	public record Objective(String id, Track track, String chapter, int goal, ToIntFunction<Objectives.Context> progress) {
	}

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
		return c -> c.held("intersolarsystem:" + item) ? 1 : 0;
	}

	private static ToIntFunction<Objectives.Context> shipTier(int tier) {
		return c -> c.shipTier() >= tier ? 1 : 0;
	}

	private static ToIntFunction<Objectives.Context> driveTier(int tier) {
		return c -> Mothership.get(c.server()).built() && Mothership.get(c.server()).driveTier() >= tier ? 1 : 0;
	}

	private static ToIntFunction<Objectives.Context> found(String body) {
		return c -> hu.kriwdi.intersolarsystem.travel.SolarSystem.discovered().contains(body) ? 1 : 0;
	}

	public static final List<Objective> ALL = List.of(
			// The dead Earth.
			main("board_ship", "earth", 1, visit(ShipDimensions.INTERIOR)),
			main("aluminium", "earth", 1, held("aluminium_ingot")),
			main("titanium", "earth", 1, held("titanium_plate")),
			main("ion_drive", "earth", 1, shipTier(2)),
			main("orbit", "earth", 1, visit(ShipDimensions.ORBIT)),
			main("moon", "earth", 1, visit(ShipDimensions.MOON)),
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
			main("plasma_drive", "inner", 1, driveTier(4)),
			// The giants.
			main("jupiter", "giants", 1, visit("jupiter")),
			main("hydrogen_drive", "giants", 1, driveTier(5)),
			main("saturn", "giants", 1, visit("saturn")),
			main("deuterium_drive", "giants", 1, driveTier(6)),
			main("ice_giants", "giants", 2, c -> visit("uranus").applyAsInt(c) + visit("neptune").applyAsInt(c)),
			// The edge of the Solar System.
			main("pluto", "edge", 1, visit("pluto")),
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
			// The Vael (open once Proxima b is reached).
			new Objective("umbra_found", Track.VAEL, "vael", 1, found("umbra")),
			new Objective("umbra_visit", Track.VAEL, "vael", 1, visit("umbra")),
			new Objective("vael_trade", Track.VAEL, "vael", 1, c -> c.marked("vael_trade") ? 1 : 0),
			new Objective("vael_home", Track.VAEL, "vael", 1,
					c -> hu.kriwdi.intersolarsystem.vael.UmbraHomes.get(c.server()).total() > 0 ? 1 : 0));

	/** Whether a side track has opened (the main track is always open). */
	static boolean open(Track track, java.util.Set<String> done) {
		return switch (track) {
			case MAIN -> true;
			case SHIP -> done.contains("launch");
			case VAEL -> done.contains("proxima_b") || done.contains("umbra_found");
		};
	}
}
