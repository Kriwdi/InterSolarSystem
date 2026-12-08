package hu.kriwdi.intersolarsystem.spaceport;

import java.util.Map;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Finds things inside a Kármán spaceport: whether a position belongs to one, and where its cabinets, fabricator and
 * crane console stand (their places in the template, tools/worldgen/karman.py, turned and moved as the structure was
 * placed). The checklists use it to say where to go next ("the power plant: 140 m east").
 */
public final class SpaceportGuide {
	public static final ResourceKey<Structure> KARMAN = ResourceKey.create(Registries.STRUCTURE, ModIds.id("karman_spaceport"));

	/** Template positions (x, z) of the cabinets. */
	static final Map<Facility, BlockPos> CABINETS = Map.of(
			Facility.POWER, new BlockPos(404, 1, 203),
			Facility.CONTROL, new BlockPos(306, 1, 176),
			Facility.FABRICATION, new BlockPos(240, 1, 178),
			Facility.FUEL, new BlockPos(276, 1, 279),
			Facility.CRANE, new BlockPos(238, 1, 133));
	public static final BlockPos FABRICATOR = new BlockPos(249, 1, 200);
	public static final BlockPos CRANE_CONSOLE = new BlockPos(235, 1, 132);

	/** How the spaceport's template was placed: where its corner went and how it was turned. */
	public record Frame(BlockPos origin, Rotation rotation) {
		public BlockPos toWorld(BlockPos template) {
			return origin.offset(StructureTemplate.transform(template, Mirror.NONE, rotation, BlockPos.ZERO));
		}
	}

	private SpaceportGuide() {
	}

	/** The spaceport a position lies in (empty: none, e.g. a cabinet in a bunker or on another world). */
	public static Optional<Frame> frame(ServerLevel level, BlockPos pos) {
		Optional<Structure> karman = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOptional(KARMAN);
		if (karman.isEmpty()) {
			return Optional.empty();
		}
		StructureStart start = level.structureManager().getStructureAt(pos, karman.get());
		if (start == null || !start.isValid()) {
			return Optional.empty();
		}
		for (StructurePiece piece : start.getPieces()) {
			if (piece instanceof PoolElementStructurePiece p) {
				return Optional.of(new Frame(p.getPosition(), p.getRotation()));
			}
		}
		return Optional.empty();
	}

	/** "140 m east" from a position to a template position of the spaceport around it (empty outside one). */
	public static Optional<Component> where(ServerLevel level, BlockPos from, BlockPos template) {
		return frame(level, from).map(f -> distance(from, f.toWorld(template)));
	}

	public static Optional<Component> whereCabinet(ServerLevel level, BlockPos from, Facility facility) {
		return where(level, from, CABINETS.get(facility));
	}

	static Component distance(BlockPos from, BlockPos to) {
		int dx = to.getX() - from.getX();
		int dz = to.getZ() - from.getZ();
		int metres = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
		if (metres < 6) {
			return Component.translatable("spaceport.intersolarsystem.guide.here");
		}
		return Component.translatable("spaceport.intersolarsystem.guide.distance", metres,
				Component.translatable("research_ship.intersolarsystem.dir." + ResearchShip.compass(dx, dz)));
	}
}
