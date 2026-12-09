package hu.kriwdi.intersolarsystem.worldgen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Keeps the dead Earth's ruins apart. Every structure set rolls its sites on its own, so without this an oasis refuge
 * could stand inside a hospital and a farmhouse in the middle of an airport.
 * <ul>
 * <li>The unique sites (on rings) rank by {@link #RINGS}: a site within {@link #RING_GAP} chunks of a site of a higher
 * ranked set is dropped.</li>
 * <li>The common sites ({@code earth_sites}, one set, so they never meet each other) keep {@link #SITE_GAP} chunks away
 * from every unique site.</li>
 * </ul>
 * The underground networks (metro, bunker network) may run under anything and are left alone.
 */
public final class SiteSpacing {
	/** Unique surface sites, the most important first. */
	private static final List<String> RINGS = List.of("karman_spaceport", "space_center", "airport", "dead_city",
			"verdant_lab", "hospital", "dam", "seed_bank", "colony_burnt", "colony_overgrown", "colony_frozen",
			"oasis_refuge");
	private static final String SITES = "earth_sites";
	/** Chunks between two unique sites (their placement chunks; the flattest-spot search moves them up to 8). */
	private static final int RING_GAP = 16;
	/** Chunks between a common site and a unique one. */
	private static final int SITE_GAP = 12;

	private static final Map<ChunkGeneratorStructureState, Info> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

	private SiteSpacing() {
	}

	/** The seed a ring set of ours is laid out with: the world seed mixed with the set's own salt. */
	public static long ringSeed(Holder<StructureSet> set, ConcentricRingsStructurePlacement placement, long seed) {
		ResourceKey<StructureSet> key = set.unwrapKey().orElse(null);
		if (key == null || !key.identifier().getNamespace().equals(ModIds.MOD_ID)) {
			return seed;
		}
		long salt = key.identifier().getPath().hashCode();
		return seed ^ (salt * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L);
	}

	/** True if a site of this placement at chunk (x, z) would crowd a more important one. */
	public static boolean crowded(ChunkGeneratorStructureState state, StructurePlacement placement, int x, int z) {
		Info info = CACHE.computeIfAbsent(state, Info::new);
		Integer rank = info.rank.get(placement);
		if (rank == null) {
			return false;
		}
		int gap = rank == Integer.MAX_VALUE ? SITE_GAP : RING_GAP;
		int limit = Math.min(rank, info.rings.size());
		for (int i = 0; i < limit; i++) {
			List<ChunkPos> sites = state.getRingPositionsFor(info.rings.get(i));
			if (sites == null) {
				continue;
			}
			for (ChunkPos site : sites) {
				if (Math.abs(site.x() - x) <= gap && Math.abs(site.z() - z) <= gap) {
					return true;
				}
			}
		}
		return false;
	}

	/** Which of a level's placements are ours, and their rank (common sites rank below every ring). */
	private static final class Info {
		final Map<StructurePlacement, Integer> rank = new IdentityHashMap<>();
		final List<ConcentricRingsStructurePlacement> rings = new ArrayList<>();

		Info(ChunkGeneratorStructureState state) {
			ConcentricRingsStructurePlacement[] ordered = new ConcentricRingsStructurePlacement[RINGS.size()];
			for (Holder<StructureSet> set : state.possibleStructureSets()) {
				ResourceKey<StructureSet> key = set.unwrapKey().orElse(null);
				if (key == null || !key.identifier().getNamespace().equals(ModIds.MOD_ID)) {
					continue;
				}
				String name = key.identifier().getPath();
				StructurePlacement placement = set.value().placement();
				int index = RINGS.indexOf(name);
				if (index >= 0 && placement instanceof ConcentricRingsStructurePlacement ring) {
					ordered[index] = ring;
				} else if (name.equals(SITES) && placement instanceof RandomSpreadStructurePlacement) {
					rank.put(placement, Integer.MAX_VALUE);
				}
			}
			for (ConcentricRingsStructurePlacement ring : ordered) {
				if (ring != null) {
					rank.put(ring, rings.size());
					rings.add(ring);
				}
			}
		}
	}
}
