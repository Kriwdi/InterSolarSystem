package hu.kriwdi.intersolarsystem.body;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import hu.kriwdi.intersolarsystem.content.ModArmor;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.PlanetHazards;
import hu.kriwdi.intersolarsystem.space.SuitModules;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.worldgen.DeadEarth;

/**
 * Where radiation comes from and how much of it reaches the body (millisieverts per second):
 * <ul>
 * <li><b>Solar wind</b> on the airless inner worlds by day (Mercury worst, then orbit, the Moon and thin-aired
 * Mars), gusting from hour to hour ({@link #solarWind});</li>
 * <li><b>Cosmic rays</b> on every airless world, day and night, weaker;</li>
 * <li><b>Radiation belts</b>: Jupiter's around Io, Europa and Ganymede's poles, Proxima d's star;</li>
 * <li><b>Flares</b>: Mercury's scheduled solar flares;</li>
 * <li><b>Fallout</b>: the irradiated crater on Earth (a roof halves it: the dust is everywhere).</li>
 * </ul>
 * A roof stops the belts and flares and most of the wind; the suit's fabric stops a third, the radiation shielding
 * module almost all of it (as long as the suit holds together); radioprotective tablets halve what is taken up.
 */
public final class Exposure {
	public enum Source { NONE, SOLAR_WIND, COSMIC, BELTS, FLARE, FALLOUT, RTG, REACTOR;

		public String key() {
			return "body.intersolarsystem.source." + name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public record Reading(float rate, Source source) {
		static final Reading NONE = new Reading(0.0F, Source.NONE);
	}

	/** What the suit's fabric lets through, and what the radiation shielding module does. */
	static final float SUIT_FACTOR = 0.7F;
	static final float SHIELD_FACTOR = 0.06F;
	static final float ROOF_FACTOR = 0.15F;
	static final float BLOCKER_FACTOR = 0.5F;
	static final float HABITAT_FACTOR = 0.4F;

	private Exposure() {
	}

	/**
	 * The solar wind's strength in a given in-game hour: 0.5 (calm) to 2.0 (a gale). Deterministic, so a forecast is
	 * possible and every player in a world feels the same gusts.
	 */
	public static float solarWind(long time) {
		long hour = Math.floorDiv(time, 1000L);
		long h = (hour ^ 0x50_1A7L) * 0x9E3779B97F4A7C15L;
		h ^= h >>> 31;
		float u = (Math.floorMod(h, 1000L)) / 1000.0F;
		// Mostly moderate, now and then strong.
		return 0.5F + 1.5F * u * u;
	}

	/** The unshielded dose rate at a spot (before suit, roof and tablets) and where it comes from. */
	static Reading raw(ServerLevel level, BlockPos pos, boolean open, long now) {
		ResourceKey<Level> dim = level.dimension();
		boolean day = Climate.daylight(level) > 0.35F;
		float wind = solarWind(now);
		if (dim.equals(ShipDimensions.ORBIT)) {
			return day ? new Reading(0.5F * wind, Source.SOLAR_WIND) : new Reading(0.15F, Source.COSMIC);
		}
		if (dim.equals(ShipDimensions.MOON)) {
			return day ? new Reading(0.4F * wind, Source.SOLAR_WIND) : new Reading(0.12F, Source.COSMIC);
		}
		if (dim.equals(ShipDimensions.MARS)) {
			// A thicker atmosphere (Terraforming) stops more of it.
			float thin = hu.kriwdi.intersolarsystem.spaceport.Terraforming.shielding(level.getServer());
			return day ? new Reading(0.22F * wind * thin, Source.SOLAR_WIND) : new Reading(0.08F * thin, Source.COSMIC);
		}
		if (dim.equals(Level.OVERWORLD)) {
			float ground = level.getBiome(pos).is(DeadEarth.IRRADIATED_CRATER) ? open ? 4.0F : 2.0F : 0.0F;
			float cloud = hu.kriwdi.intersolarsystem.weather.EarthWeather.fallout(level, pos, open);
			return ground + cloud > 0.0F ? new Reading(ground + cloud, Source.FALLOUT) : Reading.NONE;
		}
		var far = Worlds.byDimension(dim);
		if (far.isEmpty() || Worlds.breathable(far.get())) {
			return Reading.NONE;
		}
		String body = far.get().body();
		PlanetHazards.Zone zone = PlanetHazards.zone(body, pos.getY(), pos.getZ(), true, day, now);
		if (zone == PlanetHazards.Zone.FLARE) {
			return new Reading(120.0F, Source.FLARE);
		}
		if (zone == PlanetHazards.Zone.RADIATION) {
			float belts = switch (body) {
				case "io" -> 80.0F;
				case "proxima_d" -> 30.0F;
				case "europa" -> 25.0F;
				default -> 15.0F;
			};
			return new Reading(belts, Source.BELTS);
		}
		return switch (body) {
			case "mercury" -> day ? new Reading(2.0F * wind, Source.SOLAR_WIND) : new Reading(0.3F, Source.COSMIC);
			// Thick air or deep cloud decks: nothing gets through.
			case "venus", "titan", "jupiter", "saturn", "uranus", "neptune" -> Reading.NONE;
			// Helios, a tenth of an AU from the Sun: the wind is a gale of protons wherever the hull does not stop it.
			case "sun" -> new Reading(18.0F * wind * hu.kriwdi.intersolarsystem.space.StarWell.intensity(
					hu.kriwdi.intersolarsystem.space.StarWell.distance(pos.getX(), pos.getZ())), Source.SOLAR_WIND);
			// Rime orbits inside Toliman's magnetosphere; under the ice the sea shields everything.
			case "deep_1", "deep_2", "deep_3", "deep_4" -> {
				float dose = hu.kriwdi.intersolarsystem.space.DeepSystems.radiation(body, open, day);
				yield dose > 0 ? new Reading(dose, Source.COSMIC) : Reading.NONE;
			}
			case "rime" -> pos.getY() < 70 ? Reading.NONE : new Reading(1.2F, Source.BELTS);
			// Hollow: a thin air and a strong field; the caverns are safe.
			case "hollow" -> open ? new Reading(0.08F, Source.COSMIC) : Reading.NONE;
			case "ceres", "asteroid_belt" -> day ? new Reading(0.18F * wind, Source.SOLAR_WIND)
					: new Reading(0.12F, Source.COSMIC);
			// Far from the Sun the wind is a breeze, but nothing stops the cosmic rays.
			default -> new Reading(0.14F, Source.COSMIC);
		};
	}

	/** The dose rate reaching this player now. */
	static Reading at(ServerPlayer player, BodyState state, long now) {
		ServerLevel level = (ServerLevel) player.level();
		ResourceKey<Level> dim = level.dimension();
		if (ShipDimensions.pressurized(dim)) {
			// The hull is shielded (the water tanks sit around the crew quarters).
			return Reading.NONE;
		}
		BlockPos head = player.blockPosition().above();
		boolean open = level.canSeeSky(head);
		Reading raw = raw(level, player.blockPosition(), open, now);
		float rtg = hu.kriwdi.intersolarsystem.habitat.Habitats.rtgDose(level, player.blockPosition());
		if (rtg > raw.rate()) {
			raw = new Reading(raw.rate() + rtg, Source.RTG);
		} else if (rtg > 0.0F) {
			raw = new Reading(raw.rate() + rtg, raw.source());
		}
		// The lost Vael ship's broken reactor, out past the Halo's rim.
		float leak = hu.kriwdi.intersolarsystem.vael.VaelWrecks.leak(level, player.blockPosition());
		if (leak > 0.0F) {
			raw = new Reading(raw.rate() + leak, leak > raw.rate() ? Source.REACTOR : raw.source());
		}
		if (raw.rate() <= 0.0F) {
			return raw;
		}
		float rate = raw.rate();
		if (raw.source() != Source.RTG && hu.kriwdi.intersolarsystem.habitat.Habitats.pressurized(level,
				player.blockPosition())) {
			// A habitat's hull, with its water jacket, stops more than a plain roof.
			rate *= HABITAT_FACTOR;
		}
		if (!open) {
			switch (raw.source()) {
				// The belts and flares are stopped by any roof (and the zone rules say so already for the visor).
				case BELTS, FLARE -> rate = 0.0F;
				case FALLOUT, REACTOR -> {
				}
				default -> rate *= ROOF_FACTOR;
			}
		}
		ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
		if (ModArmor.fullSuit(player)) {
			if (SuitModules.has(suit, SuitModules.RADIATION)) {
				// A worn-out suit's shielding has gaps.
				float integrity = SuitWear.integrity(suit);
				rate *= integrity >= SuitWear.FAILING ? SHIELD_FACTOR
						: SHIELD_FACTOR + (1.0F - integrity / SuitWear.FAILING) * 0.4F;
			} else {
				rate *= SUIT_FACTOR;
			}
		} else if (suit.getItem() == ModItems.SPACE_SUIT) {
			rate *= 0.85F;
		}
		if (state.blocker() > 0) {
			rate *= BLOCKER_FACTOR;
		}
		return new Reading(rate, rate > 0.0F ? raw.source() : Source.NONE);
	}
}
