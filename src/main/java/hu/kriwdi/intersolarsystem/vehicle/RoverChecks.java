package hu.kriwdi.intersolarsystem.vehicle;

import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Smoke test of the rover gear (see core.SmokeTest): the vehicle hold, the charging station, the garage door. */
public final class RoverChecks {
	private RoverChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		ServerLevel level = server.overworld();
		StringBuilder bad = new StringBuilder();
		BlockPos hatch = new BlockPos(5000, 200, 5000);
		level.getChunk(hatch);
		for (int dx = -14; dx <= 14; dx++) {
			for (int dz = -14; dz <= 14; dz++) {
				level.setBlock(hatch.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
		// A hauler with cargo and half a charge goes into the hold and comes out again, all kept.
		Rover rover = Rovers.HAULER_ROVER.create(level, EntitySpawnReason.TRIGGERED);
		rover.snapTo(hatch.getX() + 3.5, hatch.getY(), hatch.getZ() + 0.5, 0.0F, 0.0F);
		rover.setCharge(0.5F);
		rover.cargo().setItem(4, new ItemStack(Items.DIAMOND, 5));
		level.addFreshEntity(rover);
		int stowed = RoverBay.stow(level, hatch);
		int unloaded = RoverBay.unload(level, hatch, Direction.NORTH);
		var out = level.getEntitiesOfClass(Rover.class, new AABB(hatch).inflate(24));
		if (stowed != 1 || unloaded != 1 || out.size() != 1 || Math.abs(out.get(0).charge() - 0.5F) > 0.01F
				|| out.get(0).cargo().getItem(4).getCount() != 5) {
			bad.append(" hold: stowed ").append(stowed).append(" unloaded ").append(unloaded).append(" found ")
					.append(out.size());
		}
		// The charging station is found from a rover parked beside it.
		// The charging station is found from a rover parked beside it, but gives nothing without power; an RTG
		// beside it is enough.
		BlockPos charger = hatch.offset(0, 0, -3);
		level.setBlock(charger, RoverCharger.CHARGER.defaultBlockState(), Block.UPDATE_ALL);
		Rover parked = Rovers.SCOUT_ROVER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		parked.setPos(hatch.getX() + 0.5, hatch.getY(), hatch.getZ() + 0.5);
		parked.setCharge(0.2F);
		level.addFreshEntity(parked);
		var store = hu.kriwdi.intersolarsystem.salvage.MachineStore.get(level.getServer());
		hu.kriwdi.intersolarsystem.salvage.Machines.solve(level, charger, store);
		float dark = RoverCharger.near(level, hatch);
		level.setBlock(charger.east(), hu.kriwdi.intersolarsystem.content.UrbanBlocks.RTG.defaultBlockState(),
				Block.UPDATE_ALL);
		hu.kriwdi.intersolarsystem.salvage.Machines.solve(level, charger, store);
		float lit = RoverCharger.near(level, hatch);
		if (dark != 0.0F || lit < 0.49F) {
			bad.append(" charger power ").append(dark).append('/').append(lit);
		}
		parked.discard();
		// A 3 x 2 garage door is one door.
		for (int x = 0; x < 3; x++) {
			for (int y = 0; y < 2; y++) {
				level.setBlock(hatch.offset(x - 1, y, 6), RoverCharger.GARAGE_DOOR.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		int door = GarageDoor.door(level, hatch.offset(0, 0, 6)).size();
		if (door != 6) {
			bad.append(" garage door of ").append(door);
		}
		// The drill bores through the stone in front of a scout into its locker.
		Rover scout = Rovers.SCOUT_ROVER.create(level, EntitySpawnReason.TRIGGERED);
		BlockPos at = hatch.offset(8, 0, -8);
		scout.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
		level.addFreshEntity(scout);
		BlockPos rock = at.south(2);
		level.setBlock(rock, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
		scout.testDrill(level, 200);
		boolean cut = level.getBlockState(rock).isAir();
		boolean kept = scout.cargo().countItem(Items.COBBLESTONE) == 1;
		if (!cut || !kept) {
			bad.append(" drill: cut ").append(cut).append(" kept ").append(kept);
		}
		scout.discard();
		out.forEach(r -> r.discard());
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] rover gear:{}", bad);
		} else {
			log.info("[SMOKETEST] rover gear OK: the hold keeps cargo and charge, charger in reach, 3x2 door is one, the drill cuts into the locker");
		}
	}
}
