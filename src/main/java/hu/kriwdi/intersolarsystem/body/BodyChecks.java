package hu.kriwdi.intersolarsystem.body;

import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import hu.kriwdi.intersolarsystem.gear.Codex;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.Worlds;

/** Smoke test of the body rules on a running server (see core.SmokeTest). */
public final class BodyChecks {
	private BodyChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		for (String item : new String[] {"medkit", "splint", "iodine_tablets", "prussian_blue", "rad_injector",
				"antibiotics", "heat_pack", "cooling_pack", "exercise_band", "dosimeter", "hospital_bed",
				"medical_cabinet"}) {
			if (Codex.madeFrom(server, "intersolarsystem:" + item).isEmpty()) {
				bad.append(" no recipe for ").append(item);
			}
		}
		ServerLevel moon = server.getLevel(ShipDimensions.MOON);
		ServerLevel io = server.getLevel(Worlds.IO.dimension());
		ServerLevel venus = server.getLevel(Worlds.VENUS.dimension());
		ServerLevel interior = server.getLevel(ShipDimensions.INTERIOR);
		long now = server.overworld().getGameTime();
		if (moon == null || io == null || venus == null || interior == null) {
			bad.append(" missing worlds");
		} else {
			Exposure.Reading moonOpen = Exposure.raw(moon, new BlockPos(0, 80, 0), true, now);
			Exposure.Reading ioOpen = Exposure.raw(io, new BlockPos(0, 80, 0), true, now);
			if (moonOpen.rate() <= 0.0F || moonOpen.source() == Exposure.Source.NONE) {
				bad.append(" moon gives no dose");
			}
			if (ioOpen.source() != Exposure.Source.BELTS || ioOpen.rate() < 50.0F) {
				bad.append(" io belts ").append(ioOpen);
			}
			float venusFloor = Climate.surroundings(venus, new BlockPos(0, 40, 0), true, now);
			float cabin = Climate.surroundings(interior, new BlockPos(0, 64, 0), false, now);
			if (venusFloor < 400.0F || Math.abs(cabin - 21.0F) > 0.1F) {
				bad.append(" climate venus ").append(venusFloor).append(" cabin ").append(cabin);
			}
		}
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] body:{}", bad);
		} else {
			log.info("[SMOKETEST] body OK: medical recipes, dose sources and climates");
		}
	}
}
