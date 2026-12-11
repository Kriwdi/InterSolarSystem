package hu.kriwdi.intersolarsystem.spaceport;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.DeckSignBlock;
import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.SeatEntity;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * Smoke test of the summoned mothership: every piece of equipment and furniture that looks like it can be used is
 * clicked once with an empty hand, and must answer (a panel, a popup, a seat, a store); the bridge's consoles face
 * their seats; the mess has its arcade with the three cartridges; the shuttle's door is clear of its wing.
 */
public final class MothershipChecks {
	private MothershipChecks() {
	}

	public static void check(MinecraftServer server, Logger log) {
		StringBuilder bad = new StringBuilder();
		String summary = "";
		try {
			summary = run(server, bad);
		} catch (RuntimeException e) {
			bad.append(" threw ").append(e);
			log.error("mothership check", e);
		}
		if (bad.length() > 0) {
			log.error("[SMOKETEST-FAIL] mothership:{}", bad);
		} else {
			log.info("[SMOKETEST] mothership OK: {}", summary);
		}
	}

	private static String run(MinecraftServer server, StringBuilder bad) {
		if (!Mothership.testSummon(server, "earth_orbit", 7)) {
			bad.append(" could not summon");
			return "";
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		FakePlayer p = FakePlayer.get(space);
		p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		List<String> names = new ArrayList<>();
		for (Section s : Section.values()) {
			if (s.mothership()) {
				names.add(s.id());
			}
		}
		for (SpaceCrane.Module m : SpaceCrane.Module.values()) {
			names.add(m.blueprint());
			Mothership.buildBlueprint(space, m.blueprint());
		}
		// One of each kind of fitting, clicked where it stands.
		Map<String, BlockPos> first = new TreeMap<>();
		int helms = 0;
		int beds = 0;
		for (String name : names) {
			for (Blueprint.Entry e : Blueprint.of(name)) {
				BlockState st = e.state();
				if (st.getBlock() instanceof hu.kriwdi.intersolarsystem.content.ShipBedBlock) {
					// Every bed aboard is a real two-block bed: the other half stands where the facing says.
					BlockPos pos = Blueprint.place(Mothership.ORIGIN, Rotation.NONE, e);
					if (st.getValue(hu.kriwdi.intersolarsystem.content.ShipBedBlock.SINGLE)) {
						bad.append(" single bed at ").append(pos.toShortString());
					} else if (st.getValue(net.minecraft.world.level.block.BedBlock.PART)
							== net.minecraft.world.level.block.state.properties.BedPart.HEAD) {
						beds++;
						BlockPos foot = pos.relative(st.getValue(ShipFacingBlock.FACING).getOpposite());
						BlockState other = space.getBlockState(foot);
						if (!other.is(st.getBlock()) || other.getValue(net.minecraft.world.level.block.BedBlock.PART)
								!= net.minecraft.world.level.block.state.properties.BedPart.FOOT) {
							bad.append(" bed without foot at ").append(pos.toShortString());
						}
					}
					continue;
				}
				if (!(st.getBlock() instanceof ShipFacingBlock) || st.getBlock() instanceof DeckSignBlock
						|| st.is(UrbanBlocks.WARNING_SIGN)) {
					continue;
				}
				BlockPos pos = Blueprint.place(Mothership.ORIGIN, Rotation.NONE, e);
				if (st.is(UrbanBlocks.MOTHERSHIP_HELM)) {
					helms++;
					// Sector 0 lies along +x: the helm's front (its facing) must look back in, to the west.
					if (st.getValue(ShipFacingBlock.FACING) != Direction.WEST) {
						bad.append(" helm faces ").append(st.getValue(ShipFacingBlock.FACING));
					}
				}
				first.putIfAbsent(BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath(), pos);
			}
		}
		if (beds < 15) {
			bad.append(" beds=").append(beds);
		}
		if (helms != 1) {
			bad.append(" helms=").append(helms);
		}
		List<String> dead = new ArrayList<>();
		for (Map.Entry<String, BlockPos> en : first.entrySet()) {
			BlockPos pos = en.getValue();
			space.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
			BlockState st = space.getBlockState(pos);
			p.snapTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() - 1.5, 0.0F, 30.0F);
			BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
			InteractionResult r = UseBlockCallback.EVENT.invoker().interact(p, space, InteractionHand.MAIN_HAND, hit);
			if (r == InteractionResult.PASS) {
				r = st.useWithoutItem(space, p, hit);
			}
			// Seats: the test's fake player is not in the world and cannot ride, so a seat counts by being one.
			boolean seat = st.getBlock() instanceof hu.kriwdi.intersolarsystem.content.AstronautSeatBlock
					|| hu.kriwdi.intersolarsystem.content.ShipFurniture.kind(st)
							== hu.kriwdi.intersolarsystem.content.ShipFurniture.Kind.SEAT;
			if (!seat && (r == InteractionResult.PASS || r == InteractionResult.TRY_WITH_EMPTY_HAND)) {
				dead.add(en.getKey());
			}
			if (p.getVehicle() instanceof SeatEntity ridden) {
				p.stopRiding();
				ridden.discard();
			}
			p.closeContainer();
		}
		if (!dead.isEmpty()) {
			bad.append(" no answer from ").append(dead);
		}
		// The mess's arcade with all three games.
		BlockState arcade = space.getBlockState(Mothership.ARCADE);
		if (!arcade.is(ModBlocks.ARCADE_CABINET)) {
			bad.append(" no arcade");
		} else if (hu.kriwdi.intersolarsystem.arcade.Arcade.Data.get(server).carts(space, Mothership.ARCADE).size() != 3) {
			bad.append(" arcade carts=")
					.append(hu.kriwdi.intersolarsystem.arcade.Arcade.Data.get(server).carts(space, Mothership.ARCADE));
		}
		// The shuttle's doorway: open two high, nothing of the ship in front of it (the wing ends short of it).
		for (ResearchShip.Part part : ResearchShip.PARTS) {
			boolean doorway = part.x() == ResearchShip.DOOR_X && part.z() == 3 && part.y() >= 1 && part.y() <= 2;
			boolean front = part.x() == ResearchShip.DOOR_X && part.z() >= 4 && part.y() >= 0 && part.y() <= 3;
			if (doorway || front) {
				bad.append(" shuttle door blocked at ").append(part.x()).append(',').append(part.y()).append(',')
						.append(part.z());
			}
		}
		return first.size() + " kinds of fittings all answer (" + String.join(",", first.keySet()) + "), helm faces in, " + beds + " two-block beds, "
				+ "arcade with 3 cartridges, shuttle door clear";
	}
}
