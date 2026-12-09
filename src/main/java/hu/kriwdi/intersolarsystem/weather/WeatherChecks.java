package hu.kriwdi.intersolarsystem.weather;

import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import hu.kriwdi.intersolarsystem.body.Body;
import hu.kriwdi.intersolarsystem.body.Infection;
import hu.kriwdi.intersolarsystem.gear.Codex;

/** Smoke test of the weather and the infections on a running server (see core.SmokeTest). */
public final class WeatherChecks {
	private WeatherChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		for (String item : new String[] {"weather_station", "respirator"}) {
			if (Codex.madeFrom(server, "intersolarsystem:" + item).isEmpty()) {
				bad.append(" no recipe for ").append(item);
			}
		}
		ServerLevel earth = server.overworld();
		long now = earth.getGameTime();
		EarthWeather w = EarthWeather.get(server);
		w.set(Front.BLIZZARD, now, 2400, earth.getRandom(), Body.difficulty(server));
		BlockPos high = new BlockPos(6000, 200, 6000);
		float chill = EarthWeather.chill(earth, high, true);
		if (w.intensity(now) < 0.99F || chill > -5.0F) {
			bad.append(" blizzard intensity ").append(w.intensity(now)).append(" chill ").append(chill);
		}
		if (!EarthWeather.forecast(server).getString().contains("\n")) {
			bad.append(" forecast");
		}
		// Acid rain spoils a field: the wheat dies, the farmland turns to coarse dirt, copper ages.
		BlockPos field = new BlockPos(6000, 150, 6010);
		earth.setBlock(field, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_CLIENTS);
		earth.setBlock(field.above(), Blocks.WHEAT.defaultBlockState(), Block.UPDATE_CLIENTS);
		EarthWeather.spoil(earth, field);
		boolean cropGone = earth.getBlockState(field.above()).isAir();
		EarthWeather.spoil(earth, field);
		boolean soilSpoilt = earth.getBlockState(field).is(Blocks.COARSE_DIRT);
		BlockPos copper = field.east(2);
		earth.setBlock(copper, Blocks.COPPER_BLOCK.weathering().unaffected().defaultBlockState(), Block.UPDATE_CLIENTS);
		EarthWeather.spoil(earth, copper);
		boolean aged = earth.getBlockState(copper).is(Blocks.COPPER_BLOCK.weathering().exposed());
		if (!cropGone || !soilSpoilt || !aged) {
			bad.append(" acid crop ").append(cropGone).append(" soil ").append(soilSpoilt).append(" copper ")
					.append(aged);
		}
		w.set(Front.CLEAR, now, 0, earth.getRandom(), Body.difficulty(server));
		if (w.front() != Front.CLEAR || w.next() == Front.CLEAR || w.nextStart() <= now) {
			bad.append(" not replanned");
		}
		// Infections: untreated it grows, a course drives it back and clears it.
		float[] sick = Infection.step(30.0F, (byte) Infection.Germ.ASHLUNG.ordinal(), 0, 10, 1.0F);
		float[] cured = Infection.step(30.0F, (byte) Infection.Germ.WOUND.ordinal(), 100, 10, 1.0F);
		float[] fought = Infection.step(0.3F, (byte) Infection.Germ.ASHLUNG.ordinal(), 50, 20, 1.0F);
		if (sick[0] <= 30.0F || cured[0] >= 30.0F || fought[1] != 0.0F) {
			bad.append(" infection steps ").append(sick[0]).append('/').append(cured[0]).append('/').append(fought[1]);
		}
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] weather:{}", bad);
		} else {
			log.info("[SMOKETEST] weather OK: blizzard chill {}, acid rain spoils crops, soil and copper, infections "
					+ "grow, heal and clear", chill);
		}
	}
}
