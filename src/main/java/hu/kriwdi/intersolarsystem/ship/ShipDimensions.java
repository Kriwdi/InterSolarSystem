package hu.kriwdi.intersolarsystem.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import hu.kriwdi.intersolarsystem.core.ModIds;

public final class ShipDimensions {
	/** The ship's interior dimension (defined by datapack JSON). */
	public static final ResourceKey<Level> INTERIOR = ResourceKey.create(Registries.DIMENSION, ModIds.id("ship_interior"));

	/** Earth orbit: the shared space dimension with the ISS (defined by datapack JSON). */
	public static final ResourceKey<Level> ORBIT = ResourceKey.create(Registries.DIMENSION, ModIds.id("orbit"));

	/** The Moon (defined by datapack JSON). */
	public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION, ModIds.id("moon"));
	public static final ResourceKey<Level> MARS = ResourceKey.create(Registries.DIMENSION, ModIds.id("mars"));

	/** The mothership, once launched from a Kármán spaceport (defined by datapack JSON). */
	public static final ResourceKey<Level> MOTHERSHIP = ResourceKey.create(Registries.DIMENSION, ModIds.id("mothership"));

	/** The deep-space stations, one region per site (spaceport/Stations.java; defined by datapack JSON). */
	public static final ResourceKey<Level> OUTPOST = ResourceKey.create(Registries.DIMENSION, ModIds.id("outpost"));

	/** Indoors in the crew's own hulls: the small ship, the mothership and the stations (air, warmth, shielding). */
	public static boolean pressurized(ResourceKey<Level> dim) {
		return dim.equals(INTERIOR) || dim.equals(MOTHERSHIP) || dim.equals(OUTPOST)
				|| dim.equals(hu.kriwdi.intersolarsystem.vael.HorizonExpedition.HORIZON);
	}

	/** Lowest corner of the interior room inside {@link #INTERIOR}. */
	public static final BlockPos ANCHOR = new BlockPos(0, 64, 0);

	private ShipDimensions() {
	}
}
