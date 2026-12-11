package hu.kriwdi.intersolarsystem.body;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.content.ModArmor;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.PlanetHazards;
import hu.kriwdi.intersolarsystem.space.SuitModules;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.worldgen.DeadEarth;

/**
 * The temperature the body feels and how fast it gives or takes heat:
 * <ul>
 * <li>the dead Earth: every biome has its day and its night (the ash deserts and salt flats are ovens at noon, the
 * frozen city is deadly after dark); the midday sun adds to it under the open sky, rain takes from it, a cave or a
 * house evens it out, the heights are colder;</li>
 * <li>the airless worlds swing between their sunlit and their night side (the Moon from +110 to -150 °C, Mercury
 * from +430 to -180); the icy moons and the outer system are always deadly cold; Venus's surface and the gas giants'
 * depths are furnaces;</li>
 * <li>inside the ships it is always room temperature;</li>
 * <li>a fire, a campfire, lava or a lit furnace nearby warms; water carries heat away three times as fast;</li>
 * <li>clothes help: leather keeps the cold out, the sealed suit insulates against both, and its heat shield module
 * keeps the body at a comfortable temperature anywhere (while the suit holds together).</li>
 * </ul>
 */
public final class Climate {
	/** The band of felt temperatures the body handles without effort. */
	public static final float COMFORT_LOW = 10.0F;
	public static final float COMFORT_HIGH = 28.0F;
	/** Heat flow per degree outside the comfort band, per second, unclothed. */
	static final float BASE_CONDUCTANCE = 0.0010F;

	/** The felt temperature and how readily heat flows between it and the body (1 = bare skin in air). */
	public record Feel(float ambient, float conductance) {
	}

	private Climate() {
	}

	/** How bright the sky is: 0 at night, 1 at noon (0.5 where time stands still). */
	public static float daylight(Level level) {
		if (level.dimensionType().hasFixedTime()) {
			return 0.5F;
		}
		return Math.max(0.0F, Math.min(1.0F, 1.0F - level.getSkyDarken() / 11.0F));
	}

	private static float mix(float night, float day, float daylight) {
		return night + (day - night) * daylight;
	}

	/** The surroundings' temperature at a spot (before heat sources, water and clothes). */
	static float surroundings(ServerLevel level, BlockPos pos, boolean open, long now) {
		ResourceKey<Level> dim = level.dimension();
		float light = daylight(level);
		if (ShipDimensions.pressurized(dim)) {
			return 21.0F;
		}
		if (hu.kriwdi.intersolarsystem.habitat.Habitats.pressurized(level, pos)) {
			// A habitat's generator keeps it warm.
			return 20.0F;
		}
		if (dim.equals(Level.OVERWORLD)) {
			return earth(level, pos, open, light);
		}
		if (dim.equals(ShipDimensions.MOON)) {
			return open ? mix(-150.0F, 110.0F, light) : -20.0F;
		}
		if (dim.equals(ShipDimensions.MARS)) {
			return hu.kriwdi.intersolarsystem.spaceport.Terraforming.temperature(level.getServer(), open, light);
		}
		if (dim.equals(ShipDimensions.ORBIT)) {
			return open ? mix(-120.0F, 100.0F, light) : 0.0F;
		}
		var far = Worlds.byDimension(dim);
		if (far.isEmpty()) {
			return 20.0F;
		}
		String body = far.get().body();
		int y = pos.getY();
		return switch (body) {
			case "proxima_b" -> mix(8.0F, 22.0F, light);
			case "umbra" -> 21.0F;
			// Helios: in the sunshield's shadow the station is cold; in the Sun's glare anything melts.
			case "sun" -> {
				// Closer in, the glare climbs with the inverse square, and even shade warms.
				float k = hu.kriwdi.intersolarsystem.space.StarWell.intensity(
						hu.kriwdi.intersolarsystem.space.StarWell.distance(pos.getX(), pos.getZ()));
				yield open ? Math.min(6000.0F, 900.0F * k) : 18.0F + Math.max(0.0F, k - 1.0F) * 30.0F;
			}
			case "deep_1", "deep_2", "deep_3", "deep_4" -> hu.kriwdi.intersolarsystem.space.DeepSystems.temperature(body, open, light, y);
			case "rime" -> y < 70 ? 2.0F : open ? -210.0F : -50.0F;
			// Hollow: a thin cold air above, warm and damp in the caverns (the burrowers' heat).
			case "hollow" -> open ? mix(-40.0F, 5.0F, light) : 14.0F;
			case "venus" -> y < PlanetHazards.VENUS_CLOUD_BASE ? 465.0F : open ? 45.0F : 25.0F;
			case "mercury" -> open ? mix(-180.0F, 430.0F, light) : 20.0F;
			case "jupiter", "saturn", "uranus", "neptune" -> y < PlanetHazards.JUPITER_HEAT ? 300.0F
					: y < PlanetHazards.JUPITER_CRUSH ? 40.0F : -60.0F;
			case "proxima_d" -> open ? mix(-40.0F, 60.0F, light) : 15.0F;
			case "io" -> open ? -140.0F : -40.0F;
			case "titan", "enceladus", "miranda", "titania", "europa", "ganymede", "callisto" -> open ? -180.0F : -40.0F;
			case "triton", "nameless", "pluto", "charon", "kuiper_belt", "oort_cloud", "proxima_c" -> open ? -230.0F
					: -60.0F;
			case "ceres", "asteroid_belt", "saturn_rings" -> open ? mix(-140.0F, 20.0F, light) : -30.0F;
			default -> open ? -100.0F : -30.0F;
		};
	}

	private static float earth(ServerLevel level, BlockPos pos, boolean open, float light) {
		Holder<Biome> biome = level.getBiome(pos);
		float day;
		float night;
		if (biome.is(DeadEarth.SALT_FLATS)) {
			day = 56.0F;
			night = 4.0F;
		} else if (biome.is(DeadEarth.ASH_DESERT)) {
			day = 52.0F;
			night = 2.0F;
		} else if (biome.is(DeadEarth.DRIED_SEABED)) {
			day = 46.0F;
			night = 6.0F;
		} else if (biome.is(DeadEarth.OIL_FIELD)) {
			day = 42.0F;
			night = 10.0F;
		} else if (biome.is(DeadEarth.IRRADIATED_CRATER)) {
			day = 38.0F;
			night = 10.0F;
		} else if (biome.is(DeadEarth.DEEP_CANYONS)) {
			day = 36.0F;
			night = 12.0F;
		} else if (biome.is(DeadEarth.ACID_SWAMP)) {
			day = 34.0F;
			night = 20.0F;
		} else if (biome.is(DeadEarth.FROZEN_MEGALOPOLIS)) {
			day = -22.0F;
			night = -40.0F;
		} else if (biome.is(DeadEarth.JUNK_MOUNTAINS)) {
			day = 26.0F;
			night = 0.0F;
		} else if (biome.is(DeadEarth.OASIS)) {
			day = 27.0F;
			night = 15.0F;
		} else {
			day = 30.0F;
			night = 8.0F;
		}
		float t = mix(night, day, light);
		if (open && light > 0.6F) {
			// Standing in the midday sun.
			t += 8.0F * (light - 0.6F) / 0.4F;
		}
		if (open && level.isRainingAt(pos.above())) {
			t -= 5.0F;
		}
		if (pos.getY() > 120) {
			t -= (pos.getY() - 120) / 12.0F;
		}
		if (!open) {
			// Indoors and underground the day's swing is damped: walls and rock keep their own temperature.
			float shelter = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos.above()) > 0 ? 0.55F : 0.3F;
			t = 14.0F + (t - 14.0F) * shelter;
		}
		return t;
	}

	/** Heat sources within a few blocks. */
	static boolean nearHeat(ServerLevel level, BlockPos pos) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = -3; dx <= 3; dx++) {
			for (int dy = -1; dy <= 2; dy++) {
				for (int dz = -3; dz <= 3; dz++) {
					p.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
					BlockState s = level.getBlockState(p);
					if (s.is(BlockTags.FIRE) || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK)
							|| s.getBlock() instanceof CampfireBlock && s.getValue(CampfireBlock.LIT)
							|| s.getBlock() instanceof AbstractFurnaceBlock && s.getValue(AbstractFurnaceBlock.LIT)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/** What this player feels now. */
	static Feel at(ServerPlayer player, BodyState state, long now) {
		ServerLevel level = (ServerLevel) player.level();
		BlockPos pos = player.blockPosition();
		boolean open = level.canSeeSky(pos.above());
		float ambient = surroundings(level, pos, open, now);
		float conductance = 1.0F;
		if (level.dimension().equals(Level.OVERWORLD)) {
			ambient += hu.kriwdi.intersolarsystem.weather.EarthWeather.chill(level, pos, open);
			conductance *= hu.kriwdi.intersolarsystem.weather.EarthWeather.wind(level, pos, open);
		}
		boolean vacuum = !level.dimension().equals(Level.OVERWORLD) && !ShipDimensions.pressurized(level.dimension())
				&& Worlds.byDimension(level.dimension()).map(w -> !Worlds.breathable(w)).orElse(true);
		if (nearHeat(level, pos)) {
			// A fire's warmth; in a vacuum only radiant heat, and much less of it.
			ambient += vacuum ? 12.0F : 30.0F;
		}
		if (player.isInWater()) {
			float water = level.dimension().equals(Level.OVERWORLD)
					? level.getBiome(pos).is(DeadEarth.FROZEN_MEGALOPOLIS) ? 1.0F : 14.0F : ambient;
			ambient = water;
			conductance *= 3.0F;
		} else if (player.isInPowderSnow) {
			ambient = Math.min(ambient, -10.0F);
			conductance *= 2.0F;
		}
		if (state.warmth() > 0) {
			ambient += 25.0F;
		} else if (state.warmth() < 0) {
			ambient -= 25.0F;
		}
		ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
		if (ModArmor.fullSuit(player)) {
			if (SuitModules.has(suit, SuitModules.THERMAL)) {
				float integrity = SuitWear.integrity(suit);
				float comfort = (COMFORT_LOW + COMFORT_HIGH) / 2.0F;
				// The heat shield holds the suit at room temperature; a failing suit only partly.
				float hold = integrity >= SuitWear.FAILING ? 1.0F : 0.5F + 0.5F * integrity / SuitWear.FAILING;
				ambient = comfort + (ambient - comfort) * (1.0F - hold);
			}
			conductance *= 0.3F;
		} else {
			float cold = ambient < COMFORT_LOW ? 1.0F : 0.0F;
			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
					EquipmentSlot.FEET}) {
				ItemStack piece = player.getItemBySlot(slot);
				if (isLeather(piece)) {
					conductance -= 0.15F * cold;
				} else if (ModArmor.isSuitPiece(piece)) {
					conductance -= 0.1F;
				}
			}
			conductance = Math.max(0.25F, conductance);
		}
		return new Feel(ambient, conductance);
	}

	private static boolean isLeather(ItemStack stack) {
		return stack.is(Items.LEATHER_HELMET) || stack.is(Items.LEATHER_CHESTPLATE) || stack.is(Items.LEATHER_LEGGINGS)
				|| stack.is(Items.LEATHER_BOOTS);
	}

	/** Degrees outside the comfort band (negative: too cold). */
	static float gap(float ambient) {
		return ambient < COMFORT_LOW ? ambient - COMFORT_LOW : ambient > COMFORT_HIGH ? ambient - COMFORT_HIGH : 0.0F;
	}
	/**
	 * One second of the body's heat balance: the flow from outside against the body's own regulation (which pulls
	 * back towards 37 °C, but at most {@code 0.03} °C a second). Returns {new temperature, change}.
	 */
	public static float[] stepTemperature(float temp, float ambient, float conductance, float scale) {
		float flow = BASE_CONDUCTANCE * conductance * scale * gap(ambient);
		float dev = temp - BodyState.NORMAL_TEMP;
		float pull = Math.signum(dev) * Math.min(Math.abs(dev) * 0.05F, 0.03F);
		float next = Math.max(20.0F, Math.min(46.0F, temp + flow - pull));
		return new float[] {next, next - temp};
	}

}
