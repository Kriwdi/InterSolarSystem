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
		checkFlyby(log);
		checkEvents(server, log);
		checkRest(server, log);
		checkArcade(server, log);
		checkGiants(server, log);
	}

	/**
	 * Alpha Centauri's giants: a pulse turns both of them, the Burrower cannot be hurt inside the rock, and a charged
	 * deterrent keeps creatures from being born near it (and not far away).
	 */
	private static void checkGiants(MinecraftServer server, Logger log) {
		ServerLevel level = server.overworld();
		var choir = hu.kriwdi.intersolarsystem.creature.Creatures.DEEP_CHOIR.create(level,
				net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		var worm = hu.kriwdi.intersolarsystem.creature.Creatures.BURROWER.create(level,
				net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		if (choir == null || worm == null) {
			log.error("[SMOKETEST-FAIL] giants: could not create them");
			return;
		}
		choir.snapTo(4, 200, 4, 0, 0);
		worm.snapTo(-6, 200, 2, 0, 0);
		var far = hu.kriwdi.intersolarsystem.creature.Creatures.BURROWER.create(level,
				net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		if (far != null) {
			far.snapTo(60, 200, 0, 0, 0);
		}
		int heard = hu.kriwdi.intersolarsystem.creature.Giant.scare(far == null ? java.util.List.of(choir, worm) : java.util.List.of(choir, worm, far),
				new net.minecraft.world.phys.Vec3(0, 200, 0), 30, 100);
		boolean added = far != null && !far.isDeterred();
		boolean turned = choir.isDeterred() && worm.isDeterred();
		float before = worm.getHealth();
		boolean hit = worm.hurtServer(level, level.damageSources().generic(), 10.0F);
		boolean armoured = !hit && worm.getHealth() == before;
		BlockPos at = new BlockPos(0, -58, 40);
		var block = hu.kriwdi.intersolarsystem.content.ModBlocks.SONIC_DETERRENT;
		var silent = level.getBlockState(at);
		level.setBlock(at, block.defaultBlockState()
				.setValue(hu.kriwdi.intersolarsystem.creature.SonicDeterrentBlock.CHARGE, 6), 3);
		level.getBlockState(at).tick(level, at, level.getRandom());
		boolean near = hu.kriwdi.intersolarsystem.creature.SonicDeterrentBlock.near(level, at.offset(40, 0, 0));
		boolean farAway = hu.kriwdi.intersolarsystem.creature.SonicDeterrentBlock.near(level, at.offset(90, 0, 0));
		level.setBlock(at, silent, 3);
		int crystal = hu.kriwdi.intersolarsystem.creature.SonicDeterrentBlock.fuel(
				new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.content.ModItems.RESONATOR_CRYSTAL));
		int pearl = hu.kriwdi.intersolarsystem.creature.SonicDeterrentBlock.fuel(
				new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.creature.CreatureItems.CHOIR_PEARL));
		if (heard != 2 || !turned || !armoured || !near || farAway || !added || crystal != 6 || pearl != 12) {
			log.error("[SMOKETEST-FAIL] giants: out of range {}, heard {}, turned {}, armoured {}, deterrent near {} far {},"
					+ " fuel {}/{}", added, heard, turned, armoured, near, farAway, crystal, pearl);
		} else {
			log.info("[SMOKETEST] giants OK: a pulse turns the Deep Choir and the Burrower, the Burrower is untouchable"
					+ " in the rock, a deterrent quiets 64 blocks (crystal {}, pearl {} steps)", crystal, pearl);
		}
	}

	/** A cabinet holds each cartridge once and gives them back; the table keeps the best eight, best first. */
	private static void checkArcade(MinecraftServer server, Logger log) {
		var data = hu.kriwdi.intersolarsystem.arcade.Arcade.Data.get(server);
		ServerLevel level = server.overworld();
		BlockPos pos = new BlockPos(0, -60, 0);
		boolean first = data.insert(level, pos, "wreck_runner");
		boolean twice = data.insert(level, pos, "wreck_runner");
		data.insert(level, pos, "hull_patcher");
		int held = data.carts(level, pos).size();
		int ejected = data.eject(level, pos).size();
		int places = 0;
		for (int i = 1; i <= 10; i++) {
			places = data.record("smoke_test", "p" + i, i * 100);
		}
		var table = data.table("smoke_test");
		int low = data.record("smoke_test", "low", 50);
		boolean ok = first && !twice && held == 2 && ejected == 2 && data.carts(level, pos).isEmpty() && places == 1
				&& table.size() == hu.kriwdi.intersolarsystem.arcade.Arcade.TABLE && table.get(0).score() == 1000
				&& low == 0;
		if (!ok) {
			log.error("[SMOKETEST-FAIL] arcade: insert {} / again {}, held {}, ejected {}, last place {}, table {},"
					+ " low {}", first, twice, held, ejected, places, table, low);
		} else {
			log.info("[SMOKETEST] arcade OK: cartridges in and out, the table keeps the best {} ({} on top)",
					table.size(), table.get(0).score());
		}
	}

	/** Pods remember wear per place and repair back to full; a good workout protects, a sloppy one does not. */
	private static void checkRest(MinecraftServer server, Logger log) {
		Hibernation.Pods pods = Hibernation.Pods.get(server);
		BlockPos pod = new BlockPos(3, 64, 3);
		int fresh = pods.condition(ShipDimensions.INTERIOR, pod);
		pods.set(ShipDimensions.INTERIOR, pod, 12);
		int worn = pods.condition(ShipDimensions.INTERIOR, pod);
		int elsewhere = pods.condition(ShipDimensions.MOTHERSHIP, pod);
		pods.set(ShipDimensions.INTERIOR, pod, 100);
		int repaired = pods.condition(ShipDimensions.INTERIOR, pod);
		int[] good = Exercise.effect(90);
		int[] poor = Exercise.effect(10);
		boolean nobody = !Hibernation.allAsleep(server) || !server.getPlayerList().getPlayers().isEmpty();
		if (fresh != 100 || worn != 12 || elsewhere != 100 || repaired != 100 || good[0] < 1200 || poor[0] != 0
				|| !nobody) {
			log.error("[SMOKETEST-FAIL] rest: pod {} -> {} (elsewhere {}) -> {}, workout 90% {} / 10% {}", fresh, worn,
					elsewhere, repaired, good, poor);
		} else {
			log.info("[SMOKETEST] rest OK: pod wear kept per place and repaired, a 90% workout protects {} min and"
					+ " works off {} s, a 10% one nothing", good[0] / 60, good[1]);
		}
	}

	/**
	 * Events by region (the belt busier than the inner system), every crawler nest reachable from the drone's panel,
	 * and a distress cabin that stands with its log, its locker and the collar home.
	 */
	private static void checkEvents(MinecraftServer server, Logger log) {
		var inner = hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.Region.at(1.0);
		var belt = hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.Region.at(
				hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.au("mars_orbit", "jupiter_orbit", 0.5));
		var deep = hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.Region.at(
				hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.au("pluto_orbit", "proxima_b_orbit", 0.5));
		java.util.Set<String> picked = new java.util.TreeSet<>();
		for (int i = 0; i < 40; i++) {
			picked.add(hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.pick(belt, i / 40.0));
		}
		boolean reachable = true;
		int crawlers = 0;
		for (long seed = 1; seed <= 20; seed++) {
			int[][] maze = hu.kriwdi.intersolarsystem.science.VentRules.maze(seed);
			int[][] d = hu.kriwdi.intersolarsystem.science.VentRules.distances(maze, 1, 1);
			int n = hu.kriwdi.intersolarsystem.science.VentRules.crawlers(seed, 4);
			crawlers += n;
			for (int[] nest : hu.kriwdi.intersolarsystem.science.VentRules.nests(seed, n)) {
				reachable &= d[nest[1]][nest[0]] > 0;
			}
		}
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		BlockPos c = hu.kriwdi.intersolarsystem.spaceport.Mothership.ORIGIN
				.offset(hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.CABIN_OFFSET).offset(0, 40, 0);
		hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.buildCabin(space, c, 55);
		boolean terminal = space.getBlockState(c.offset(-1, 1, -3)).is(ModBlocks.DATA_TERMINAL);
		boolean collar = space.getBlockState(c.offset(0, 1, 3)).is(ModBlocks.RETURN_COLLAR);
		boolean chest = space.getBlockState(c.offset(3, 1, 2)).is(net.minecraft.world.level.block.Blocks.CHEST);
		if (inner != hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.Region.INNER
				|| belt != hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.Region.BELT
				|| deep != hu.kriwdi.intersolarsystem.spaceport.VoyageEvents.Region.DEEP || belt.chance <= inner.chance
				|| !picked.contains("micrometeors") || !reachable || !terminal || !collar || !chest) {
			log.error("[SMOKETEST-FAIL] voyage events: regions {}/{}/{}, belt events {}, nests reachable {}, cabin"
					+ " terminal {} collar {} chest {}", inner, belt, deep, picked, reachable, terminal, collar, chest);
		} else {
			log.info("[SMOKETEST] voyage events OK: inner {}/min, belt {}/min, belt events {}, {} crawlers over 20"
					+ " ducts all reachable, distress cabin built", inner.chance, belt.chance, picked, crawlers);
		}
	}

	/** Which legs offer a gravity assist, and that a matched pass saves time while a crash saves nothing. */
	private static void checkFlyby(Logger log) {
		var jupiter = hu.kriwdi.intersolarsystem.spaceport.Flyby.assistFor("earth_orbit", "saturn_orbit");
		var sun = hu.kriwdi.intersolarsystem.spaceport.Flyby.assistFor("jupiter_orbit", "proxima_b_orbit");
		var venus = hu.kriwdi.intersolarsystem.spaceport.Flyby.assistFor("earth_orbit", "mercury_orbit");
		var none = hu.kriwdi.intersolarsystem.spaceport.Flyby.assistFor("earth_orbit", "mars_orbit");
		var body = hu.kriwdi.intersolarsystem.spaceport.FlybyRules.Body.JUPITER;
		double aim = hu.kriwdi.intersolarsystem.spaceport.FlybyRules.aimFor(body, 80);
		var pass = hu.kriwdi.intersolarsystem.spaceport.FlybyRules.simulate(body, aim, new int[0]);
		double saving = hu.kriwdi.intersolarsystem.spaceport.FlybyRules.saving(body, pass, 80);
		if (jupiter != body || sun != hu.kriwdi.intersolarsystem.spaceport.FlybyRules.Body.SUN
				|| venus != hu.kriwdi.intersolarsystem.spaceport.FlybyRules.Body.VENUS || none != null || saving < 0.08) {
			log.error("[SMOKETEST-FAIL] flyby: earth->saturn {}, jupiter->proxima {}, earth->mercury {}, earth->mars {},"
					+ " saving {}", jupiter, sun, venus, none, saving);
		} else {
			log.info("[SMOKETEST] flyby OK: assists by Jupiter, the Sun and Venus; an 80 degree pass at {} radii saves"
					+ " {}%", String.format("%.2f", pass.periapsis()), Math.round(saving * 100));
		}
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
