package hu.kriwdi.intersolarsystem.weather;

import java.util.Locale;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

import hu.kriwdi.intersolarsystem.worldgen.DeadEarth;

/**
 * The dead Earth's weather fronts. One front at a time sweeps the whole map, but each biome feels it differently
 * ({@link #local}): acid rain falls where there is still moisture to carry it, the ash storms roll over the dry
 * lands, the blizzards belong to the frozen city and the heights, and the fallout cloud blows out of the crater over
 * everything.
 */
public enum Front {
	CLEAR(0, 0, 0, 0x000000, 0.0F),
	/** Sulphuric rain from the burnt oil fields: eats armour, skin, crops and copper. */
	ACID_RAIN(34, 3600, 8400, 0x6E7F3A, 48.0F),
	/** A wall of ash and dust: a few blocks of sight, spores in every breath, grit in the suit's joints. */
	ASH_STORM(30, 3000, 7200, 0x8A7560, 10.0F),
	/** Snow sideways: wind chill takes the felt temperature down by twenty degrees and more. */
	BLIZZARD(22, 3600, 9600, 0xD8DEE6, 7.0F),
	/** The crater's dust carried on the wind: radioactive fallout settling over everything. */
	FALLOUT(14, 2400, 6000, 0x9CA85A, 64.0F);

	/** How often it comes, relative to the others. */
	final int weight;
	final int minTicks;
	final int maxTicks;
	/** Fog colour and how far one sees at full strength (blocks). */
	public final int colour;
	public final float sight;

	Front(int weight, int minTicks, int maxTicks, int colour, float sight) {
		this.weight = weight;
		this.minTicks = minTicks;
		this.maxTicks = maxTicks;
		this.colour = colour;
		this.sight = sight;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Front of(int ordinal) {
		return ordinal <= 0 || ordinal >= values().length ? CLEAR : values()[ordinal];
	}

	public static Front byId(String id) {
		for (Front f : values()) {
			if (f.id().equals(id)) {
				return f;
			}
		}
		return null;
	}

	/** How hard this front hits a biome (0: passes it by, 1: full force), at height {@code y}. */
	public float local(Holder<Biome> biome, int y) {
		return switch (this) {
			case CLEAR -> 0.0F;
			case ACID_RAIN -> biome.is(DeadEarth.ACID_SWAMP) || biome.is(DeadEarth.OIL_FIELD) ? 1.0F
					: biome.is(DeadEarth.JUNK_MOUNTAINS) ? 0.85F
					: biome.is(DeadEarth.ABANDONED_FARMLAND) || biome.is(DeadEarth.PETRIFIED_FOREST) ? 0.75F
					: biome.is(DeadEarth.OASIS) ? 0.6F
					: biome.is(DeadEarth.DRIED_SEABED) || biome.is(DeadEarth.IRRADIATED_CRATER) ? 0.45F
					: biome.is(DeadEarth.FROZEN_MEGALOPOLIS) ? 0.0F : 0.3F;
			case ASH_STORM -> biome.is(DeadEarth.ASH_DESERT) ? 1.0F
					: biome.is(DeadEarth.SALT_FLATS) || biome.is(DeadEarth.DRIED_SEABED) ? 0.85F
					: biome.is(DeadEarth.IRRADIATED_CRATER) || biome.is(DeadEarth.DEEP_CANYONS) ? 0.7F
					: biome.is(DeadEarth.ABANDONED_FARMLAND) || biome.is(DeadEarth.JUNK_MOUNTAINS) ? 0.5F
					: biome.is(DeadEarth.ACID_SWAMP) || biome.is(DeadEarth.FROZEN_MEGALOPOLIS) ? 0.0F : 0.3F;
			case BLIZZARD -> biome.is(DeadEarth.FROZEN_MEGALOPOLIS) ? 1.0F
					: y > 150 ? Math.min(0.8F, (y - 150) / 40.0F + 0.3F)
					: biome.is(DeadEarth.PETRIFIED_FOREST) || biome.is(DeadEarth.JUNK_MOUNTAINS) ? 0.25F : 0.0F;
			case FALLOUT -> biome.is(DeadEarth.IRRADIATED_CRATER) ? 1.0F
					: biome.is(DeadEarth.FROZEN_MEGALOPOLIS) ? 0.35F : 0.6F;
		};
	}

	/** Pre-warning message key ({@code .omen}), start and end keys. */
	public String key(String what) {
		return "weather.intersolarsystem." + id() + "." + what;
	}
}
