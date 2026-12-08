package hu.kriwdi.intersolarsystem.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Finishes structures larger than vanilla allows. A chunk only learns of the structures that start at most 8 chunks
 * away (ChunkGenerator.createReferences, and the chunk pyramid behind it), so a 460 x 340 spaceport placed from its
 * corner was built only near its start chunk: most of the assembly hall, the power plant and the fuel depot never
 * appeared. Here every chunk further out works the start out itself (the same pure calculation the start chunk makes,
 * kept in a cache), places its share of the structure, and records the reference so that the structure is found there
 * as everywhere else (the spaceport's checklists, /locate, the empty spawn lists).
 */
public final class BigStructures {
	/** The structures that reach further than 8 chunks from their start. */
	public static final List<ResourceKey<Structure>> BIG = List.of(
			ResourceKey.create(Registries.STRUCTURE, ModIds.id("karman_spaceport")),
			ResourceKey.create(Registries.STRUCTURE, ModIds.id("airport")));
	/** How far (in chunks) a big structure may reach from its start chunk (a flat site may also move 8 chunks away). */
	private static final int REACH = 48;
	/** Vanilla's own reach: chunks this close already place the structure. */
	private static final int VANILLA_REACH = 8;

	private record Key(ResourceKey<net.minecraft.world.level.Level> dimension, ResourceKey<Structure> structure, long chunk) {
	}

	private static final Map<Key, StructureStart> STARTS = new ConcurrentHashMap<>();

	private BigStructures() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> STARTS.clear());
	}

	/** Called after a chunk's features are placed (ChunkGeneratorMixin). */
	public static void decorate(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager,
			ChunkGenerator generator) {
		if (!(level instanceof WorldGenRegion region) || !structureManager.shouldGenerateStructures()) {
			return;
		}
		ServerLevel server = region.getLevel();
		ChunkPos pos = chunk.getPos();
		BoundingBox box = new BoundingBox(pos.getMinBlockX(), level.getMinY() + 1, pos.getMinBlockZ(),
				pos.getMaxBlockX(), level.getMaxY(), pos.getMaxBlockZ());
		for (StructureStart start : startsReaching(server, generator, pos)) {
			ChunkPos from = start.getChunkPos();
			if (Math.max(Math.abs(from.x() - pos.x()), Math.abs(from.z() - pos.z())) <= VANILLA_REACH
					|| !start.getBoundingBox().intersects(box.minX(), box.minZ(), box.maxX(), box.maxZ())) {
				continue;
			}
			WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(level.getSeed()));
			random.setDecorationSeed(level.getSeed(), pos.getMinBlockX(), pos.getMinBlockZ());
			start.placeInChunk(level, structureManager, generator, random, box, pos);
			chunk.addReferenceForStructure(start.getStructure(), from.pack());
		}
	}

	/** The big structures (valid starts) whose start chunk lies within reach of a chunk. */
	private static List<StructureStart> startsReaching(ServerLevel level, ChunkGenerator generator, ChunkPos pos) {
		List<StructureStart> found = new ArrayList<>();
		ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
		var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (ResourceKey<Structure> key : BIG) {
			var holder = structures.get(key);
			if (holder.isEmpty()) {
				continue;
			}
			for (StructurePlacement placement : state.getPlacementsForStructure(holder.get())) {
				for (ChunkPos from : candidates(state, placement, pos)) {
					StructureStart start = STARTS.computeIfAbsent(new Key(level.dimension(), key, from.pack()),
							k -> generate(level, generator, state, holder.get(), from));
					if (start.isValid()) {
						found.add(start);
					}
				}
			}
		}
		return found;
	}

	/** The structure chunks of a placement within reach. */
	private static List<ChunkPos> candidates(ChunkGeneratorStructureState state, StructurePlacement placement, ChunkPos pos) {
		List<ChunkPos> out = new ArrayList<>();
		if (placement instanceof ConcentricRingsStructurePlacement rings) {
			List<ChunkPos> ring = state.getRingPositionsFor(rings);
			if (ring != null) {
				for (ChunkPos c : ring) {
					if (Math.abs(c.x() - pos.x()) <= REACH && Math.abs(c.z() - pos.z()) <= REACH) {
						out.add(c);
					}
				}
			}
		} else if (placement instanceof RandomSpreadStructurePlacement spread) {
			int spacing = spread.spacing();
			for (int rx = Math.floorDiv(pos.x() - REACH, spacing); rx <= Math.floorDiv(pos.x() + REACH, spacing); rx++) {
				for (int rz = Math.floorDiv(pos.z() - REACH, spacing); rz <= Math.floorDiv(pos.z() + REACH, spacing); rz++) {
					ChunkPos c = spread.getPotentialStructureChunk(state.getLevelSeed(), rx * spacing, rz * spacing);
					if (Math.abs(c.x() - pos.x()) <= REACH && Math.abs(c.z() - pos.z()) <= REACH
							&& spread.isStructureChunk(state, c.x(), c.z())) {
						out.add(c);
					}
				}
			}
		}
		return out;
	}

	/** The start the start chunk itself makes (ChunkGenerator.tryGenerateStructure, without the chunk). */
	private static StructureStart generate(ServerLevel level, ChunkGenerator generator, ChunkGeneratorStructureState state,
			Holder<Structure> structure, ChunkPos from) {
		var randomState = state.randomState();
		return structure.value().generate(structure, level.dimension(), level.registryAccess(), generator,
				generator.getBiomeSource(), randomState.createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder().enableCaches().build()),
				randomState, level.getStructureTemplateManager(),
				state.getLevelSeed(), from, 0, level, structure.value().biomes()::contains);
	}
}
