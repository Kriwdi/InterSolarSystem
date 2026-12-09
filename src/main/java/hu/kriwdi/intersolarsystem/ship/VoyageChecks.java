package hu.kriwdi.intersolarsystem.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.slf4j.Logger;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ShipMachineBlock;

/** Smoke checks of the long-voyage content (ship life, power, and what came after). */
public final class VoyageChecks {
	private VoyageChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		checkLife(server, log);
	}

	/**
	 * The recycler and the power panel stand in the ship; a cartridge scrubs the air, an empty unit barely; the power
	 * panel refuses more than the reactor gives; shields soften hits.
	 */
	private static void checkLife(MinecraftServer server, Logger log) {
		ServerLevel interior = server.getLevel(ShipDimensions.INTERIOR);
		ShipInteriorBuilder.ensureStation(interior);
		ShipInteriorLayout layout = ShipInteriorLayout.capsule();
		boolean recycler = interior.getBlockState(ShipInteriorBuilder.at(layout.recycler())).is(ModBlocks.WATER_RECYCLER);
		boolean panel = interior.getBlockState(ShipInteriorBuilder.at(layout.powerPanel())).is(ModBlocks.POWER_PANEL);
		ShipLife life = ShipLife.get(server);
		BlockPos unitPos = ShipInteriorBuilder.at(layout.lifeSupport());
		BlockState unit = interior.getBlockState(unitPos);
		interior.setBlock(unitPos, unit.setValue(ShipMachineBlock.LEVEL, 4), Block.UPDATE_ALL);
		life.setCo2(8000);
		life.simulate(server, 1);
		int withFilter = life.co2();
		interior.setBlock(unitPos, unit.setValue(ShipMachineBlock.LEVEL, 0), Block.UPDATE_ALL);
		life.setCo2(8000);
		life.simulate(server, 1);
		int without = life.co2();
		interior.setBlock(unitPos, unit, Block.UPDATE_ALL);
		life.setCo2(ShipLife.BASELINE);
		int budget = ShipLife.budget(server);
		int moved = 0;
		while (life.shift(server, ShipLife.LAB, 1)) {
			moved++;
		}
		boolean capped = life.used() <= budget;
		double shield = ShipLife.shieldFactor(server);
		life.resetShares();
		int filled = life.fill(500);
		if (!recycler || !panel || withFilter >= 8000 - 10 || without <= withFilter || !capped || shield >= 1.25) {
			log.error("[SMOKETEST-FAIL] ship life: recycler {}, panel {}, co2 8000 -> {} (filter) / {} (none),"
					+ " power capped {}, shield factor {}", recycler, panel, withFilter, without, capped, shield);
		} else {
			log.info("[SMOKETEST] ship life OK: co2 8000 -> {} with a cartridge, {} without; budget {} (lab took {}),"
					+ " tank +{} cL", withFilter, without, budget, moved, filled);
		}
	}
}
