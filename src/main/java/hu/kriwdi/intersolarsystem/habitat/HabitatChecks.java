package hu.kriwdi.intersolarsystem.habitat;

import java.util.Map;

import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.gear.Codex;
import hu.kriwdi.intersolarsystem.salvage.MachineStore;
import hu.kriwdi.intersolarsystem.salvage.Machines;
import hu.kriwdi.intersolarsystem.salvage.PowerGrid;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.MoonSites;

/**
 * Smoke test of the habitats on a running server (see core.SmokeTest): a habitat kit unfolded on the Moon, powered
 * by two RTGs, fed water, pressurised; then a wall knocked out.
 */
public final class HabitatChecks {
	private HabitatChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		for (String item : new String[] {"habitat_panel", "habitat_window", "habitat_light", "power_port",
				"airlock_hatch", "oxygen_generator", "hydroponic_tray", "rtg", "habitat_kit", "greenhouse_kit",
				"airlock_kit"}) {
			if (Codex.madeFrom(server, "intersolarsystem:" + item).isEmpty()) {
				bad.append(" no recipe for ").append(item);
			}
		}
		if (!HabitatBlocks.HYDROPONIC_TRAY.defaultBlockState().is(BlockTags.SUPPORTS_CROPS)) {
			bad.append(" tray takes no crops");
		}
		ServerLevel moon = server.getLevel(ShipDimensions.MOON);
		if (moon == null) {
			log.error("[SMOKETEST-FAIL] habitats: no Moon");
			return;
		}
		BlockPos ground = MoonSites.surface(moon, 1800, 1800);
		BlockPos origin = ground.above();
		// A flat pad to stand it on, and room above.
		for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -2), origin.offset(6, -1, 12))) {
			moon.setBlock(p, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
		for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -2), origin.offset(6, 6, 12))) {
			moon.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
		Map<BlockPos, BlockState> plan = HabitatKit.plan(HabitatKit.Kind.HABITAT, origin, Direction.NORTH);
		BlockPos gen = null;
		BlockPos port = null;
		int hatches = 0;
		for (Map.Entry<BlockPos, BlockState> e : plan.entrySet()) {
			if (e.getValue().is(HabitatBlocks.OXYGEN_GENERATOR)) {
				gen = e.getKey();
			} else if (e.getValue().is(HabitatBlocks.POWER_PORT)) {
				port = e.getKey();
			} else if (e.getValue().is(HabitatBlocks.HATCH)) {
				hatches++;
			}
		}
		if (gen == null || port == null || hatches != 4) {
			log.error("[SMOKETEST-FAIL] habitats: kit plan gen {} port {} hatches {}", gen, port, hatches);
			return;
		}
		HabitatKit.build(moon, plan);
		// Two RTGs outside, against the power port (the port is in the wall to the generator's left).
		Direction out = Direction.NORTH.getCounterClockWise();
		BlockPos rtg = port.relative(out);
		moon.setBlock(rtg, UrbanBlocks.RTG.defaultBlockState(), Block.UPDATE_ALL);
		moon.setBlock(rtg.relative(Direction.NORTH), UrbanBlocks.RTG.defaultBlockState(), Block.UPDATE_ALL);
		MachineStore store = MachineStore.get(server);
		Machines.enlist(moon, gen);
		store.machine(moon.dimension(), gen).fuel = 500;
		store.machine(moon.dimension(), gen).charge = 0;
		boolean dieselHere = PowerGrid.breathes(moon, rtg.relative(out));
		for (int i = 0; i < 45; i++) {
			Machines.solve(moon, gen, store);
			Habitats.tickForTest(server);
		}
		Habitats.Room room = Habitats.roomForTest(moon, gen);
		BlockPos inside = gen.relative(Direction.EAST, 2);
		float pressure = Habitats.pressureAt(moon, inside);
		int water = store.machine(moon.dimension(), gen).fuel;
		if (room == null || !room.sealed() || room.volume() < 60 || room.volume() > 90 || pressure < 0.9F
				|| !Habitats.pressurized(moon, inside) || water >= 500 || dieselHere) {
			bad.append(" pressurise: room ").append(room == null ? "none" : room.volume() + (room.sealed() ? " sealed"
					: " open")).append(" pressure ").append(pressure).append(" water ").append(water)
					.append(" diesel outside ").append(dieselHere);
		}
		float dose = Habitats.rtgDose(moon, rtg.relative(out));
		if (dose <= 0.0F) {
			bad.append(" no RTG dose");
		}
		// Knock a hole in the wall: the air goes, and the hole is found.
		BlockPos hole = gen.relative(Direction.EAST, 5).above();
		moon.setBlock(hole, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		Machines.solve(moon, gen, store);
		Habitats.tickForTest(server);
		Habitats.Room after = Habitats.roomForTest(moon, gen);
		float left = store.machine(moon.dimension(), gen).charge / 1000.0F;
		if (after == null || after.sealed() || after.leak() == null || after.leak().distManhattan(hole) > 3
				|| left > pressure - 0.3F || Habitats.pressurized(moon, inside)) {
			bad.append(" breach: ").append(after == null ? "none" : after.sealed() + " leak " + after.leak())
					.append(" pressure ").append(left);
		}
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] habitats:{}", bad);
		} else {
			log.info("[SMOKETEST] habitats OK: {} m³ pressurised to {}% on two RTGs ({} water used), RTG dose {} "
					+ "mSv/s, breach found at {}", room.volume(), Math.round(pressure * 100), 500 - water,
					String.format("%.2f", dose), after.leak().toShortString());
		}
	}
}
