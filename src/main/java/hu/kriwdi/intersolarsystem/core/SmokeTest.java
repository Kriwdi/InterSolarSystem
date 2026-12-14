package hu.kriwdi.intersolarsystem.core;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ModLoot;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipShell;
import hu.kriwdi.intersolarsystem.space.IssLayout;
import hu.kriwdi.intersolarsystem.space.MoonSites;
import hu.kriwdi.intersolarsystem.space.OrbitStation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * CI helper: with {@code -Dintersolarsystem.smoketest=true} the dedicated server stops right after it has fully started
 * (data packs, recipes, loot tables and dimensions loaded). The CI job then checks the log for errors from this mod.
 */
public final class SmokeTest {
	private static final Logger LOGGER = LoggerFactory.getLogger(ModIds.MOD_ID);

	private SmokeTest() {
	}

	public static void register() {
		if (!Boolean.getBoolean("intersolarsystem.smoketest")) {
			return;
		}
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			int injected = ModLoot.INJECTED.get();
			if (injected < ModLoot.SALVAGE_CHESTS.size()) {
				LOGGER.error("[SMOKETEST-FAIL] salvage pool reached {} of {} chest loot tables", injected,
						ModLoot.SALVAGE_CHESTS.size());
			} else {
				LOGGER.info("[SMOKETEST] salvage pool in {} chest loot tables", injected);
			}
			checkStation(server);
			checkMoon(server);
			checkMars(server);
			checkFarWorlds(server);
			checkEarth(server);
			checkFloatingDebris(server);
			checkWheel(server);
			checkResearchShip(server);
			checkSpaceportGuide(server);
			checkSpaceCrane(server);
			checkTestCommands(server);
			checkGear(server);
			checkStartKit(server);
			checkChestLoot(server);
			checkBlockDrops(server);
			hu.kriwdi.intersolarsystem.body.BodyChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.vehicle.RoverChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.weather.WeatherChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.camp.CampChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.habitat.HabitatChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.vael.VaelChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.survey.SurveyChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.comms.CommsChecks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.content.WeatheredBlocks.check(server, LOGGER);
			hu.kriwdi.intersolarsystem.ship.VoyageChecks.check(server, LOGGER);
			checkDrone(server);
			checkWing(server);
			checkRefinery(server);
			checkGrowLights(server);
			checkBlockstates();
			checkGraffiti(server);
			hu.kriwdi.intersolarsystem.spaceport.MothershipChecks.check(server, LOGGER);
			// Where everything ended up, for the TUTORIAL's map of the worlds (tools/docs/site_map.py).
			for (var e : new java.util.TreeMap<>(hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT).entrySet()) {
				LOGGER.info("[SITEMAP] {} {} {} {}", e.getKey(), e.getValue().getX(), e.getValue().getY(),
						e.getValue().getZ());
			}
			for (var w : hu.kriwdi.intersolarsystem.space.Worlds.ALL) {
				LOGGER.info("[SITEMAP-WORLD] {} {} {} {} {} {}", w.body(), w.size(), w.gravity(), w.landX(), w.landZ(),
						w.zeroG());
			}
			LOGGER.info("[SMOKETEST] server started, stopping");
			server.halt(false);
		});
	}

	/**
	 * Ship classes: the lab module builds the wing (shell, doorway open, lab bench), the ship becomes a research
	 * vessel whose life support no longer wears, a second kit is refused, and a repair of the ship keeps the doorway.
	 */
	private static void checkWing(MinecraftServer server) {
		ServerLevel interior = server.getLevel(ShipDimensions.INTERIOR);
		var state = hu.kriwdi.intersolarsystem.ship.ShipStateAccess.get(server);
		var before = state.hullClass();
		hu.kriwdi.intersolarsystem.ship.ShipInteriorBuilder.build(interior, true);
		state.setHullClass(hu.kriwdi.intersolarsystem.ship.ShipHullClass.RESCUE_CAPSULE);
		var refused = hu.kriwdi.intersolarsystem.ship.ShipWing.install(interior,
				hu.kriwdi.intersolarsystem.ship.ShipWing.Kind.LAB);
		var again = hu.kriwdi.intersolarsystem.ship.ShipWing.install(interior,
				hu.kriwdi.intersolarsystem.ship.ShipWing.Kind.CARGO);
		// A repair re-places the wall; the wing's doorway must come back.
		hu.kriwdi.intersolarsystem.ship.ShipInteriorBuilder.build(interior, false);
		hu.kriwdi.intersolarsystem.ship.ShipInteriorBuilder.ensureStation(interior);
		BlockPos door = ShipDimensions.ANCHOR.offset(hu.kriwdi.intersolarsystem.ship.ShipWing.X0, 1, 9);
		BlockPos bench = ShipDimensions.ANCHOR.offset(12, 1, 14);
		BlockPos outer = ShipDimensions.ANCHOR.offset(hu.kriwdi.intersolarsystem.ship.ShipWing.X1, 3, 9);
		boolean doorOpen = interior.getBlockState(door).isAir() && interior.getBlockState(door.above()).isAir();
		boolean hasBench = interior.getBlockState(bench).is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.LAB_BENCH);
		boolean walled = !interior.getBlockState(outer).isAir();
		// The research vessel docked at the mothership carries its greenhouse pod on the starboard (east) side.
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		BlockPos dock = hu.kriwdi.intersolarsystem.spaceport.Mothership.dockShip(space);
		boolean pod = space.getBlockState(dock.offset(6, 9, 3)).is(ModBlocks.SHIP_WINDOW)
				&& space.getBlockState(dock.offset(4, 6, 3)).is(ModBlocks.SHIP_PLATING);
		hu.kriwdi.intersolarsystem.ship.ShipShell.remove(space, dock, net.minecraft.core.Direction.NORTH);
		var hull = state.hullClass();
		var wear = hu.kriwdi.intersolarsystem.ship.ShipWear.forTransition(
				hu.kriwdi.intersolarsystem.ship.ShipFlightPhase.LANDING,
				hu.kriwdi.intersolarsystem.ship.ShipFlightKind.NORMAL, hull);
		if (refused != null || again == null || !doorOpen || !hasBench || !walled || !pod
				|| hull != hu.kriwdi.intersolarsystem.ship.ShipHullClass.RESEARCH_VESSEL
				|| wear.containsKey(hu.kriwdi.intersolarsystem.ship.ShipSubsystem.LIFE_SUPPORT)) {
			LOGGER.error("[SMOKETEST-FAIL] ship wing: refused {}, second kit refused {}, doorway open {}, lab bench {}"
					+ ", outer wall {}, class {}, wear {}, hull pod {}", refused, again != null, doorOpen,
					hasBench, walled, hull, wear, pod);
		} else {
			LOGGER.info("[SMOKETEST] ship wing OK: lab module built a research vessel, doorway kept after a repair");
		}
		state.setHullClass(before);
	}

	/** A recycler with a refinery module turns bitumen into fuel and plastic, into the chest beside it. */
	/**
	 * Every state of every block of the mod has a variant in its blockstate file (a state with none renders as the
	 * missing-model cube: a property value added later, such as a new log number, without its variant).
	 */
	private static void checkBlockstates() {
		int checked = 0;
		java.util.List<String> missing = new java.util.ArrayList<>();
		for (var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
			var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
			if (!id.getNamespace().equals(ModIds.MOD_ID)) {
				continue;
			}
			var in = SmokeTest.class.getResourceAsStream("/assets/" + id.getNamespace() + "/blockstates/" + id.getPath()
					+ ".json");
			if (in == null) {
				missing.add(id.getPath() + " (no file)");
				continue;
			}
			com.google.gson.JsonObject json;
			try (var reader = new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
				json = com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
			} catch (java.io.IOException e) {
				missing.add(id.getPath() + " (unreadable)");
				continue;
			}
			if (!json.has("variants")) {
				continue;
			}
			var keys = json.getAsJsonObject("variants").keySet();
			for (var state : block.getStateDefinition().getPossibleStates()) {
				checked++;
				boolean found = false;
				for (String key : keys) {
					boolean match = true;
					if (!key.isEmpty()) {
						for (String kv : key.split(",")) {
							String[] pair = kv.split("=", 2);
							var property = block.getStateDefinition().getProperty(pair[0]);
							if (property == null || pair.length < 2 || !name(state, property).equals(pair[1])) {
								match = false;
								break;
							}
						}
					}
					if (match) {
						found = true;
						break;
					}
				}
				if (!found) {
					missing.add(state.toString());
					break;
				}
			}
		}
		if (!missing.isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] blockstates: {} without a model, e.g. {}", missing.size(),
					missing.subList(0, Math.min(5, missing.size())));
		} else {
			LOGGER.info("[SMOKETEST] blockstates OK: {} states have a model", checked);
		}
	}

	private static <T extends Comparable<T>> String name(net.minecraft.world.level.block.state.BlockState state,
			net.minecraft.world.level.block.state.properties.Property<T> property) {
		return property.getName(state.getValue(property));
	}

	/** A graffiti keeps its picture, and flakes off when the wall under it goes. */
	private static void checkGraffiti(MinecraftServer server) {
		var level = server.overworld();
		BlockPos wall = new BlockPos(4300, 200, 4000);
		BlockPos pos = wall.north();
		level.getChunk(wall);
		level.setBlock(wall, ModBlocks.STATION_HULL.defaultBlockState(), 3);
		level.setBlock(pos, hu.kriwdi.intersolarsystem.content.UrbanBlocks.GRAFFITI.defaultBlockState()
				.setValue(hu.kriwdi.intersolarsystem.content.GraffitiBlock.FACING, net.minecraft.core.Direction.NORTH), 3);
		String art = "5".repeat(hu.kriwdi.intersolarsystem.content.GraffitiBlockEntity.PIXELS);
		boolean kept = false;
		if (level.getBlockEntity(pos) instanceof hu.kriwdi.intersolarsystem.content.GraffitiBlockEntity g) {
			g.setArt(art);
			kept = level.getBlockEntity(pos) instanceof hu.kriwdi.intersolarsystem.content.GraffitiBlockEntity again
					&& again.art().equals(art);
		}
		level.setBlock(wall, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
		boolean flaked = level.getBlockState(pos).isAir();
		if (!kept || !flaked) {
			LOGGER.error("[SMOKETEST-FAIL] graffiti: picture kept {}, flaked off with the wall {}", kept, flaked);
		} else {
			LOGGER.info("[SMOKETEST] graffiti OK: the picture stays on the wall and goes with it");
		}
	}

	/** Wheat sown in the dark aboard the mothership stays (grow lights); in the dark on Earth it would pop off. */
	private static void checkGrowLights(MinecraftServer server) {
		var space = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
		var earth = server.overworld();
		var wheat = net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState();
		var pos = new BlockPos(4200, 40, 4000);
		boolean aboard = false;
		boolean dark = true;
		if (space != null) {
			space.getChunk(pos);
			space.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(), 3);
			for (BlockPos p : new BlockPos[] {pos.above(), pos.north(), pos.south(), pos.east(), pos.west()}) {
				space.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			}
			aboard = wheat.canSurvive(space, pos);
		}
		earth.getChunk(pos);
		BlockPos deep = new BlockPos(4200, -50, 4000);
		earth.setBlock(deep.below(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(), 3);
		earth.setBlock(deep, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
		dark = !wheat.canSurvive(earth, deep);
		if (!aboard || !dark) {
			LOGGER.error("[SMOKETEST-FAIL] grow lights: wheat aboard {}, popped in the dark on Earth {}", aboard, dark);
		} else {
			LOGGER.info("[SMOKETEST] grow lights OK: wheat stays in the dark aboard the mothership");
		}
	}

	private static void checkRefinery(MinecraftServer server) {
		var level = server.overworld();
		var pos = new BlockPos(4100, 200, 4000);
		level.getChunk(pos);
		level.setBlock(pos, hu.kriwdi.intersolarsystem.content.UrbanBlocks.RECYCLER.defaultBlockState(), 3);
		level.setBlock(pos.east(), hu.kriwdi.intersolarsystem.content.UrbanBlocks.REFINERY_MODULE.defaultBlockState(), 3);
		level.setBlock(pos.west(), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
		boolean refined = true;
		for (int i = 0; i < 20; i++) {
			refined &= hu.kriwdi.intersolarsystem.salvage.Machines.refine(level, pos,
					new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.content.ModItems.BITUMEN));
		}
		boolean ignores = !hu.kriwdi.intersolarsystem.salvage.Machines.refine(level, pos,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE));
		var chest = (net.minecraft.world.Container) level.getBlockEntity(pos.west());
		int fuel = chest.countItem(hu.kriwdi.intersolarsystem.content.ModItems.REFINED_FUEL);
		int plastic = chest.countItem(hu.kriwdi.intersolarsystem.content.ModItems.PLASTIC);
		if (!refined || !ignores || fuel == 0 || plastic == 0) {
			LOGGER.error("[SMOKETEST-FAIL] refinery: refined {}, ignores stone {}, fuel {}, plastic {}", refined, ignores,
					fuel, plastic);
		} else {
			LOGGER.info("[SMOKETEST] refinery OK: 20 bitumen gave {} fuel and {} plastic", fuel, plastic);
		}
	}

	/** A repaired, charged mining drone digs an ore below it into the chest under it and spends a step of charge. */
	private static void checkDrone(MinecraftServer server) {
		var level = server.overworld();
		var pos = new net.minecraft.core.BlockPos(4000, 200, 4000);
		level.getChunk(pos);
		var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = -6; dy <= 0; dy++) {
					level.setBlock(pos.offset(dx, dy, dz), stone, 2);
				}
			}
		}
		level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
		level.setBlock(pos.offset(1, -2, 1), net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 3);
		var drone = hu.kriwdi.intersolarsystem.content.ModBlocks.MINING_DRONE.defaultBlockState()
				.setValue(hu.kriwdi.intersolarsystem.content.MiningDroneBlock.REPAIRED, true)
				.setValue(hu.kriwdi.intersolarsystem.content.MiningDroneBlock.CHARGE, 3);
		level.setBlock(pos, drone, 3);
		boolean dug = false;
		for (int i = 0; i < 200 && !dug; i++) {
			dug = hu.kriwdi.intersolarsystem.content.MiningDroneBlock.dig(level.getBlockState(pos), level, pos,
					level.getRandom());
		}
		var chest = (net.minecraft.world.Container) level.getBlockEntity(pos.below());
		boolean inChest = chest != null && chest.countItem(net.minecraft.world.item.Items.RAW_IRON) > 0;
		int charge = level.getBlockState(pos).getValue(hu.kriwdi.intersolarsystem.content.MiningDroneBlock.CHARGE);
		if (!dug || !inChest || charge != 2) {
			LOGGER.error("[SMOKETEST-FAIL] mining drone: dug {}, raw iron in chest {}, charge {}", dug, inChest, charge);
		} else {
			LOGGER.info("[SMOKETEST] mining drone OK: dug the iron ore into the chest, charge 3 -> 2");
		}
	}

	/** The codex knows the mod's items, worlds and creatures and reads the recipes; a backpack keeps what goes in. */
	/** The start kit's map leads to a spaceport (a filled map with a marker, not a blank one). */
	private static void checkStartKit(MinecraftServer server) {
		var level = server.overworld();
		var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
						net.minecraft.world.phys.Vec3.atCenterOf(level.getRespawnData().pos()))
				.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
		var items = server.reloadableRegistries().getLootTable(hu.kriwdi.intersolarsystem.worldgen.StartSite.START_LOOT)
				.getRandomItems(params, 7L);
		var map = items.stream().filter(i -> i.is(net.minecraft.world.item.Items.FILLED_MAP)).findFirst();
		var marks = map.map(m -> m.get(net.minecraft.core.component.DataComponents.MAP_DECORATIONS)).orElse(null);
		if (map.isEmpty() || marks == null || marks.decorations().isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] start kit: no spaceport map ({})", items);
		} else {
			String heard = hu.kriwdi.intersolarsystem.salvage.ScrapSensor.probe(level, level.getRespawnData().pos());
			String nowhere = hu.kriwdi.intersolarsystem.salvage.ScrapSensor.probe(
					server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON), BlockPos.ZERO);
			if (heard == null || nowhere != null) {
				LOGGER.error("[SMOKETEST-FAIL] scrap sensor: at spawn {}, on the Moon {}", heard, nowhere);
			}
			LOGGER.info("[SMOKETEST] start kit: {} items, spaceport map marks {}; scrap sensor hears {}", items.size(),
					marks.decorations().values().iterator().next().x() + "," + marks.decorations().values().iterator().next().z(), heard);
		}
	}

	/** Every chest table of the mod rolls without errors and gives something. */
	private static void checkChestLoot(MinecraftServer server) {
		var level = server.overworld();
		var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
						net.minecraft.world.phys.Vec3.atCenterOf(level.getRespawnData().pos()))
				.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
		var tables = server.reloadableRegistries().lookup().lookupOrThrow(net.minecraft.core.registries.Registries.LOOT_TABLE).listElements()
				.filter(h -> h.key().identifier().getNamespace().equals(ModIds.MOD_ID)
						&& h.key().identifier().getPath().startsWith("chests/"))
				.toList();
		java.util.List<String> bad = new java.util.ArrayList<>();
		int stacks = 0;
		for (var h : tables) {
			try {
				int got = 0;
				for (long seed = 1; seed <= 4; seed++) {
					got += h.value().getRandomItems(params, seed).size();
				}
				if (got == 0) {
					bad.add(h.key().identifier().getPath() + " empty");
				}
				// Tables with counts (the 26.3 "modifier" form) give a stack of more than one now and then.
				String path = h.key().identifier().getPath();
				if (path.equals("chests/redwell_house") || path.equals("chests/umbra_market")
						|| path.equals("chests/kuiper_depot")) {
					boolean more = false;
					for (long seed = 1; seed <= 8 && !more; seed++) {
						more = h.value().getRandomItems(params, seed).stream().anyMatch(i -> i.getCount() > 1);
					}
					if (!more) {
						bad.add(path + " never more than one of a kind");
					}
				}
				stacks += got;
			} catch (RuntimeException e) {
				bad.add(h.key().identifier().getPath() + " " + e);
			}
		}
		if (tables.size() < 20 || !bad.isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] chest loot: {} tables, problems {}", tables.size(), bad);
		} else {
			LOGGER.info("[SMOKETEST] chest loot: {} tables roll, {} stacks in 4 rolls each", tables.size(), stacks);
		}
	}

	/** Block tables in the 26.3 form: silk touch and explosions are read (an old "conditions" list is ignored). */
	private static void checkBlockDrops(MinecraftServer server) {
		var level = server.overworld();
		var pick = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE);
		var silk = pick.copy();
		silk.enchant(server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
				.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH), 1);
		java.util.function.BiFunction<net.minecraft.world.level.block.Block, net.minecraft.world.item.ItemStack,
				java.util.List<net.minecraft.world.item.ItemStack>> drops = (block, tool) -> block.defaultBlockState()
						.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
								.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
										net.minecraft.world.phys.Vec3.ZERO)
								.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, tool));
		var glass = hu.kriwdi.intersolarsystem.content.WeatheredBlocks.DUSTY_GLASS;
		var hail = hu.kriwdi.intersolarsystem.content.OuterBlocks.DIAMOND_HAIL;
		var concrete = hu.kriwdi.intersolarsystem.content.WeatheredBlocks.WEATHERED_CONCRETE;
		boolean glassBare = drops.apply(glass, pick).isEmpty();
		boolean glassSilk = drops.apply(glass, silk).stream().anyMatch(i -> i.is(glass.asItem()));
		boolean hailSilk = drops.apply(hail, silk).stream().anyMatch(i -> i.is(hail.asItem()));
		boolean hailBare = drops.apply(hail, pick).stream().anyMatch(i -> i.is(net.minecraft.world.item.Items.DIAMOND));
		int blasted = 0;
		for (int i = 0; i < 20; i++) {
			blasted += concrete.defaultBlockState().getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
					.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
							net.minecraft.world.phys.Vec3.ZERO)
					.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL,
							net.minecraft.world.item.ItemStack.EMPTY)
					.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.EXPLOSION_RADIUS,
							1_000_000.0F)).size();
		}
		if (!glassBare || !glassSilk || !hailSilk || !hailBare || blasted > 0) {
			LOGGER.error("[SMOKETEST-FAIL] block drops: dusty glass bare {} silk {}, diamond hail silk {} bare {},"
					+ " concrete through 20 huge blasts {}", glassBare, glassSilk, hailSilk, hailBare, blasted);
		} else {
			LOGGER.info("[SMOKETEST] block drops: silk touch and blast conditions read");
		}
	}

	private static void checkGear(MinecraftServer server) {
		var keys = hu.kriwdi.intersolarsystem.gear.Codex.allKeys();
		long items = keys.stream().filter(k -> k.startsWith("item:")).count();
		long worlds = keys.stream().filter(k -> k.startsWith("world:")).count();
		long creatures = keys.stream().filter(k -> k.startsWith("creature:")).count();
		var made = hu.kriwdi.intersolarsystem.gear.Codex.madeFrom(server, "intersolarsystem:backpack");
		var used = hu.kriwdi.intersolarsystem.gear.Codex.usedIn(server, "intersolarsystem:aluminium_ingot");
		boolean kept = hu.kriwdi.intersolarsystem.gear.BackpackMenu.roundTrip(
				new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.gear.Gear.BACKPACK),
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 7));
		if (items < 100 || worlds < 25 || creatures < 9 || !made.contains("minecraft:leather") || used.isEmpty()
				|| !kept || keys.contains("item:intersolarsystem:codex")) {
			LOGGER.error("[SMOKETEST-FAIL] codex: {} items {} worlds {} creatures, backpack from {}, aluminium into {},"
					+ " backpack keeps {}", items, worlds, creatures, made, used, kept);
		} else {
			LOGGER.info("[SMOKETEST] codex OK: {} items, {} worlds, {} creatures; aluminium goes into {} things;"
					+ " backpack keeps its contents", items, worlds, creatures, used.size());
		}
	}

	/** The test commands do what they say (run last: they change the mothership). */
	private static void checkTestCommands(MinecraftServer server) {
		var source = server.createCommandSourceStack().withSuppressedOutput();
		server.getCommands().performPrefixedCommand(source, "iss mothership summon saturn_orbit 6 all");
		var m = hu.kriwdi.intersolarsystem.spaceport.Mothership.get(server);
		int modules = hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.get(server).built().size();
		var shuttle = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.get(server).phase();
		server.getCommands().performPrefixedCommand(source, "iss unlock");
		boolean umbra = hu.kriwdi.intersolarsystem.travel.SolarSystem.discovered().contains("umbra");
		if (!m.built() || !m.station().equals("saturn_orbit") || m.driveTier() != 6 || modules != 4 || !umbra
				) {
			LOGGER.error("[SMOKETEST-FAIL] test commands: built {} at {} tier {} modules {} shuttle {} umbra {}",
					m.built(), m.station(), m.driveTier(), modules, shuttle, umbra);
		} else {
			LOGGER.info("[SMOKETEST] test commands OK: mothership at saturn_orbit, tier 6, 4 modules, shuttle {}",
					shuttle);
		}
	}

	/**
	 * The mothership wheel: every section and module built in the mothership dimension; the helm on the bridge, the
	 * research ship's berth clear, the consoles' places free on a floor, the boarding spot free, and the docking port's
	 * gangway opening into the gateway sector.
	 */
	private static void checkWheel(MinecraftServer server) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null) {
			LOGGER.error("[SMOKETEST-FAIL] no mothership dimension");
			return;
		}
		for (var s : hu.kriwdi.intersolarsystem.spaceport.Section.values()) {
			if (s.mothership()) {
				hu.kriwdi.intersolarsystem.spaceport.Mothership.buildBlueprint(space, s.id());
			}
		}
		for (var module : hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.Module.values()) {
			hu.kriwdi.intersolarsystem.spaceport.Mothership.buildBlueprint(space, module.blueprint());
		}
		java.util.List<String> problems = new java.util.ArrayList<>();
		BlockPos bridge = BlockPos.containing(hu.kriwdi.intersolarsystem.spaceport.Mothership.bridge());
		boolean helm = false;
		for (BlockPos p : BlockPos.betweenClosed(bridge.offset(-12, -1, -12), bridge.offset(12, 3, 12))) {
			helm |= space.getBlockState(p).is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.MOTHERSHIP_HELM);
		}
		if (!helm) {
			problems.add("no helm near the bridge spot");
		}
		for (net.minecraft.world.phys.Vec3 spot : new net.minecraft.world.phys.Vec3[] {hu.kriwdi.intersolarsystem.spaceport.Mothership.bridge(),
				hu.kriwdi.intersolarsystem.spaceport.Mothership.hangar()}) {
			BlockPos p = BlockPos.containing(spot);
			if (!space.getBlockState(p).isAir() || !space.getBlockState(p.above()).isAir()
					|| space.getBlockState(p.below()).isAir()) {
				problems.add("spot " + p.toShortString() + " is not free on a floor");
			}
		}
		for (BlockPos c : new BlockPos[] {hu.kriwdi.intersolarsystem.spaceport.ResearchShip.CONSOLE,
				hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.CONSOLE}) {
			if (!space.getBlockState(c).canBeReplaced() || space.getBlockState(c.below()).isAir()) {
				problems.add("console place " + c.toShortString() + " is taken or floats");
			}
		}
		BlockPos berth = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.BERTH;
		int blocked = 0;
		for (var part : hu.kriwdi.intersolarsystem.spaceport.ResearchShip.PARTS) {
			if (!space.getBlockState(berth.offset(part.x(), part.y(), part.z())).isAir()) {
				blocked++;
			}
		}
		if (blocked > 0 || space.getBlockState(berth.below()).isAir()) {
			problems.add(blocked + " of the research ship's blocks are taken at the berth");
		}
		// The boarding bridge's space outside the wall is free (nothing of the wheel in the way).
		BlockPos port = hu.kriwdi.intersolarsystem.spaceport.Mothership.dockingPort();
		BlockPos wall = hu.kriwdi.intersolarsystem.spaceport.Mothership.template(235, 36, 126);
		int inTheWay = 0;
		for (int z = wall.getZ() + 1; z <= port.getZ() + 9; z++) {
			for (int dx = -6; dx <= 6; dx++) {
				for (int dy = -3; dy <= 25; dy++) {
					var st = space.getBlockState(new BlockPos(port.getX() + dx, port.getY() + dy, z));
					if (!st.isAir() && !hu.kriwdi.intersolarsystem.ship.ShipShell.isHull(st)
							&& !st.is(ModBlocks.STATION_HULL) && !st.is(ModBlocks.STATION_GLASS)
							&& !st.is(ModBlocks.STATION_LIGHT) && !st.is(ModBlocks.TRUSS)
							&& !st.is(ModBlocks.SHIP_HATCH)) {
						inTheWay++;
					}
				}
			}
		}
		if (inTheWay > 0) {
			problems.add(inTheWay + " blocks of the wheel are in the way of the boarding bridge and the docked ship");
		}
		BlockPos hatch = hu.kriwdi.intersolarsystem.spaceport.Mothership.dockShip(space);
		BlockPos inside = hatch.north(hu.kriwdi.intersolarsystem.spaceport.Mothership.BRIDGE + 4);
		for (int i = 1; i <= hu.kriwdi.intersolarsystem.spaceport.Mothership.BRIDGE + 3; i++) {
			if (!space.getBlockState(hatch.north(i)).isAir() || !space.getBlockState(hatch.north(i).above()).isAir()) {
				problems.add("the boarding bridge is blocked " + i + " blocks from the hatch");
				break;
			}
		}
		if (!space.getBlockState(inside).isAir() || !space.getBlockState(hatch.north(1)).isAir()
				|| space.getBlockState(inside.below()).isAir()) {
			problems.add("the docking gangway does not open into the gateway");
		}
		// An old tube-hull ship with a chest in its hull is rebuilt as the wheel, the chest's contents in the hub.
		BlockPos oldChest = hu.kriwdi.intersolarsystem.spaceport.Mothership.template(120, 40, 140);
		space.setBlock(oldChest, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
		if (space.getBlockEntity(oldChest) instanceof net.minecraft.world.Container c) {
			c.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
		}
		hu.kriwdi.intersolarsystem.spaceport.Mothership.smokeOldLayout(server, true);
		hu.kriwdi.intersolarsystem.spaceport.Mothership.migrate(server);
		hu.kriwdi.intersolarsystem.spaceport.Mothership.smokeOldLayout(server, false);
		BlockPos store = hu.kriwdi.intersolarsystem.spaceport.Mothership.template(241, 45, 64);
		boolean kept = space.getBlockEntity(store) instanceof net.minecraft.world.Container c
				&& c.getItem(0).is(net.minecraft.world.item.Items.DIAMOND);
		if (!kept || !space.getBlockState(oldChest).isAir()) {
			problems.add("the old hull's migration lost the stores (kept " + kept + ")");
		}
		LOGGER.info("[SMOKETEST] mothership wheel: helm {}, berth blocked {}, hatch {}", helm, blocked,
				hatch.toShortString());
		for (String p : problems) {
			LOGGER.error("[SMOKETEST-FAIL] mothership wheel: {}", p);
		}
	}

	/** The space crane's modules: every blueprint has its key blocks, and the dome builds with its telescope. */
	private static void checkSpaceCrane(MinecraftServer server) {
		java.util.Map<String, String> key = java.util.Map.of("shielding", "radiation_shielding", "tanks", "chest",
				"dome", "observatory_telescope", "wing", "rtg");
		StringBuilder out = new StringBuilder();
		for (var module : hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.Module.values()) {
			var blocks = hu.kriwdi.intersolarsystem.spaceport.Blueprint.of(module.blueprint());
			long found = blocks.stream().filter(e -> net.minecraft.core.registries.BuiltInRegistries.BLOCK
					.getKey(e.state().getBlock()).getPath().equals(key.get(module.id()))).count();
			out.append(module.id()).append('=').append(blocks.size()).append('/').append(found).append(' ');
			if (blocks.isEmpty() || found == 0) {
				LOGGER.error("[SMOKETEST-FAIL] space crane: module {} has no {}", module.id(), key.get(module.id()));
			}
		}
		net.minecraft.server.level.ServerLevel space = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
		boolean telescope = false;
		if (space != null) {
			for (var e : hu.kriwdi.intersolarsystem.spaceport.Blueprint.of("module_dome")) {
				BlockPos p = hu.kriwdi.intersolarsystem.spaceport.Blueprint.place(
						hu.kriwdi.intersolarsystem.spaceport.Mothership.ORIGIN, net.minecraft.world.level.block.Rotation.NONE, e);
				space.getChunk(p.getX() >> 4, p.getZ() >> 4);
				space.setBlock(p, e.state(), 2);
				if (e.state().is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.OBSERVATORY_TELESCOPE)) {
					telescope = space.getBlockState(p).is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.OBSERVATORY_TELESCOPE);
				}
			}
		}
		if (!telescope) {
			LOGGER.error("[SMOKETEST-FAIL] space crane: the dome did not build its telescope");
		}
		LOGGER.info("[SMOKETEST] space crane modules (blocks/key blocks): {}telescope {}", out, telescope);
	}

	/**
	 * The spaceport guide: the nearest Kármán spaceport's frame, and the cabinets, the fabricator and the crane console
	 * where the guide says they are.
	 */
	private static void checkSpaceportGuide(MinecraftServer server) {
		net.minecraft.server.level.ServerLevel earth = server.overworld();
		var structure = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
				.getOrThrow(hu.kriwdi.intersolarsystem.spaceport.SpaceportGuide.KARMAN);
		BlockPos near = earth.findNearestMapStructure(net.minecraft.core.HolderSet.direct(structure),
				earth.getRespawnData().pos(), 400, false);
		if (near == null) {
			LOGGER.error("[SMOKETEST-FAIL] spaceport guide: no spaceport found");
			return;
		}
		var start = earth.getChunk(near.getX() >> 4, near.getZ() >> 4,
				net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure.value());
		if (start == null) {
			LOGGER.error("[SMOKETEST-FAIL] spaceport guide: no start at {}", near.toShortString());
			return;
		}
		near = start.getBoundingBox().getCenter();
		earth.getChunk(near.getX() >> 4, near.getZ() >> 4);
		var frame = hu.kriwdi.intersolarsystem.spaceport.SpaceportGuide.frame(earth, near);
		if (frame.isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] spaceport guide: no frame at {}", near.toShortString());
			return;
		}
		StringBuilder found = new StringBuilder();
		java.util.Map<String, BlockPos> targets = new java.util.LinkedHashMap<>();
		targets.put("power_cabinet", new BlockPos(404, 1, 203));
		targets.put("crane_cabinet", new BlockPos(238, 1, 133));
		targets.put("control_cabinet", new BlockPos(306, 1, 176));
		targets.put("fuel_cabinet", new BlockPos(276, 1, 279));
		targets.put("fabrication_cabinet", new BlockPos(240, 1, 178));
		targets.put("fabricator", hu.kriwdi.intersolarsystem.spaceport.SpaceportGuide.FABRICATOR);
		targets.put("crane_console", hu.kriwdi.intersolarsystem.spaceport.SpaceportGuide.CRANE_CONSOLE);
		for (var e : targets.entrySet()) {
			BlockPos at = frame.get().toWorld(e.getValue());
			earth.getChunk(at.getX() >> 4, at.getZ() >> 4);
			boolean ok = false;
			for (int y = at.getY() - 40; y <= at.getY() + 40 && !ok; y++) {
				ok = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(
						earth.getBlockState(new BlockPos(at.getX(), y, at.getZ())).getBlock()).getPath().equals(e.getKey());
			}
			found.append(e.getKey()).append('=').append(ok).append(' ');
			if (!ok) {
				String near2 = "";
				for (int dx = -24; dx <= 24; dx++) for (int dz = -24; dz <= 24; dz++) for (int y = at.getY() - 20; y <= at.getY() + 20; y++) {
					BlockPos q = new BlockPos(at.getX() + dx, y, at.getZ() + dz);
					if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(earth.getBlockState(q).getBlock()).getPath().equals(e.getKey())) near2 += q.toShortString() + ";";
				}
				LOGGER.error("[SMOKETEST-FAIL] spaceport guide: no {} at {} (found {}) state {}", e.getKey(), at.toShortString(), near2, earth.getBlockState(at));
			}
		}
		LOGGER.info("[SMOKETEST] spaceport guide: frame {} {}, {}", frame.get().origin().toShortString(),
				frame.get().rotation(), found);
	}

	/**
	 * The research ship: built in the hangar berth, a stone in its first chest, taken down and put up again beside the
	 * Moon's landing zone; the helm and the cargo must arrive. Also lists what the helm offers at Jupiter.
	 */
	private static void checkResearchShip(MinecraftServer server) {
		net.minecraft.server.level.ServerLevel hangar = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
		net.minecraft.server.level.ServerLevel moon = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON);
		if (hangar == null || moon == null) {
			LOGGER.error("[SMOKETEST-FAIL] research ship: no mothership or moon dimension");
			return;
		}
		BlockPos berth = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.BERTH;
		hu.kriwdi.intersolarsystem.spaceport.ResearchShip.putUp(hangar, berth, java.util.List.of());
		BlockPos chest = berth.offset(1, 1, -2);
		if (hangar.getBlockEntity(chest) instanceof net.minecraft.world.Container c) {
			c.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE, 7));
		}
		var cargo = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.takeDown(hangar, berth);
		hu.kriwdi.intersolarsystem.space.MoonSites.ensureBuilt(moon);
		var dest = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.placesOn(server, "moon").get(0);
		BlockPos spot = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.findSpot(moon, dest);
		if (spot == null) {
			LOGGER.error("[SMOKETEST-FAIL] research ship: no landing spot by the Moon's landing zone");
			return;
		}
		hu.kriwdi.intersolarsystem.spaceport.ResearchShip.putUp(moon, spot, cargo);
		boolean helm = moon.getBlockState(spot.offset(16, 1, 0)).is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.SHUTTLE_HELM);
		boolean stone = moon.getBlockEntity(spot.offset(1, 1, -2)) instanceof net.minecraft.world.Container c
				&& c.getItem(0).getCount() == 7;
		boolean berthEmpty = hangar.getBlockState(berth.offset(16, 1, 0)).isAir();
		if (!helm || !stone || !berthEmpty) {
			LOGGER.error("[SMOKETEST-FAIL] research ship flight: helm {} cargo {} berth cleared {}", helm, stone, berthEmpty);
		}
		hu.kriwdi.intersolarsystem.spaceport.ResearchShip.takeDown(moon, spot);
		StringBuilder jupiter = new StringBuilder();
		for (String body : hu.kriwdi.intersolarsystem.spaceport.ResearchShip.bodiesAt("jupiter_orbit")) {
			jupiter.append(body).append('(').append(hu.kriwdi.intersolarsystem.spaceport.ResearchShip.placesOn(server, body)
					.size()).append(") ");
		}
		LOGGER.info("[SMOKETEST] research ship: {} parts, landed on the Moon at {}, helm {} cargo {}; from Jupiter orbit: {}",
				hu.kriwdi.intersolarsystem.spaceport.ResearchShip.PARTS.size(), spot.toShortString(), helm, stone, jupiter);
	}

	/** Builds the ISS in the real orbit dimension and checks the docking port and the supply containers. */
	private static void checkStation(MinecraftServer server) {
		ServerLevel orbit = server.getLevel(ShipDimensions.ORBIT);
		if (orbit == null) {
			LOGGER.error("[SMOKETEST-FAIL] orbit dimension is missing");
			return;
		}
		BlockPos hatch = OrbitStation.dock(orbit);
		if (orbit.getBlockState(hatch).getBlock() != ModBlocks.SHIP_HATCH) {
			LOGGER.error("[SMOKETEST-FAIL] no hatch at the ISS docking port {}", hatch);
		}
		int supplies = 0;
		for (IssLayout.Placement p : IssLayout.build()) {
			if (p.piece() == IssLayout.Piece.SUPPLY && orbit.getBlockEntity(OrbitStation.CENTRE.offset(p.x(), p.y(), p.z()))
					instanceof RandomizableContainerBlockEntity c && OrbitStation.SUPPLY_LOOT.equals(c.getLootTable())) {
				supplies++;
			}
		}
		long expected = IssLayout.build().stream().filter(p -> p.piece() == IssLayout.Piece.SUPPLY).count();
		if (supplies != expected) {
			LOGGER.error("[SMOKETEST-FAIL] {} of {} ISS supply containers have their loot table", supplies, expected);
		} else {
			LOGGER.info("[SMOKETEST] ISS built, docking port and {} supply containers ready", supplies);
		}
		if (!ShipShell.isHull(orbit.getBlockState(hatch.above()))) {
			LOGGER.error("[SMOKETEST-FAIL] the docked ship has no hull at the ISS");
		}
	}

	/**
	 * The worlds beyond Mars: each dimension exists, its sites are placed, the landing spot has something to stand
	 * on (the floating stations included), the hazards and the border are as listed.
	 */
	private static void checkFarWorlds(MinecraftServer server) {
		for (var w : hu.kriwdi.intersolarsystem.space.Worlds.ALL) {
			ServerLevel level = server.getLevel(w.dimension());
			if (level == null) {
				LOGGER.error("[SMOKETEST-FAIL] {} dimension is missing", w.body());
				continue;
			}
			hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(level, w);
			for (var site : w.sites()) {
				if (!hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.containsKey(site.template())) {
					LOGGER.error("[SMOKETEST-FAIL] {} was not placed", site.template());
				}
			}
			net.minecraft.core.BlockPos land = MoonSites.surface(level, w.landX(), w.landZ());
			String under = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(
					level.getBlockState(land.below()).getBlock()).toString();
			LOGGER.info("[SMOKETEST] {}: landing at {} on {}, border {}", w.body(), land, under,
					level.getWorldBorder().getSize());
			if (land.getY() <= level.getMinY() + 1) {
				LOGGER.error("[SMOKETEST-FAIL] nothing to land on at {}", w.body());
			}
			if (land.getY() < hu.kriwdi.intersolarsystem.space.Worlds.siteFloor(w)) {
				LOGGER.error("[SMOKETEST-FAIL] {} lands below its sea", w.body());
			}
			if (hu.kriwdi.intersolarsystem.travel.SolarSystem.byId(w.body()).isEmpty()) {
				LOGGER.error("[SMOKETEST-FAIL] {} has no row in solar_system.json", w.body());
			}
		}
		checkProxima(server);
		checkUmbra(server);
		checkGiants(server);
		int modAdvancements = 0;
		int vanillaShown = 0;
		for (var holder : server.getAdvancements().getAllAdvancements()) {
			if (holder.id().getNamespace().equals(ModIds.MOD_ID)) {
				modAdvancements++;
			} else if (holder.value().display().isPresent() && holder.id().getNamespace().equals("minecraft")) {
				vanillaShown++;
			}
		}
		if (modAdvancements != 118 || vanillaShown != 0) {
			LOGGER.error("[SMOKETEST-FAIL] advancements: {} of ours (want 118), {} vanilla still shown", modAdvancements,
					vanillaShown);
		} else {
			LOGGER.info("[SMOKETEST] advancements OK: {}", modAdvancements);
		}
		var missingKit = hu.kriwdi.intersolarsystem.ship.TestCommands.missingKitItems();
		if (!missingKit.isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] kit items that do not exist: {}", missingKit);
		}
		var objectiveProblems = hu.kriwdi.intersolarsystem.progress.Objectives.selfTest(server);
		if (objectiveProblems.isEmpty()) {
			LOGGER.info("[SMOKETEST] objectives OK: {}", hu.kriwdi.intersolarsystem.progress.ObjectiveList.ALL.size());
		} else {
			LOGGER.error("[SMOKETEST-FAIL] objectives: {}", objectiveProblems);
		}
		if (hu.kriwdi.intersolarsystem.space.PlanetHazards.zone("venus", 80, true, true, 0)
				!= hu.kriwdi.intersolarsystem.space.PlanetHazards.Zone.VENUS_SURFACE) {
			LOGGER.error("[SMOKETEST-FAIL] Venus surface hazard rule");
		}
	}

	/**
	 * The giants: each can be placed where it lives and survives a few seconds of its own AI there. Rime: there is open
	 * sea under the Ice Well and its resident Choir comes out into it.
	 */
	private static void checkGiants(MinecraftServer server) {
		ServerLevel rime = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.RIME.dimension());
		if (rime != null) {
			var well = hu.kriwdi.intersolarsystem.creature.AlienSpawns.ICE_WELL;
			for (int cx = -4; cx <= 4; cx++) {
				for (int cz = -4; cz <= 4; cz++) {
					rime.getChunk((well.getX() >> 4) + cx, (well.getZ() >> 4) + cz);
				}
			}
			int found = 0;
			net.minecraft.core.BlockPos at = null;
			for (int i = 0; i < 10; i++) {
				var p = hu.kriwdi.intersolarsystem.creature.AlienSpawns.sea(rime, well, 16, 40, rime.getRandom());
				if (p != null) {
					found++;
					at = p;
				}
			}
			LOGGER.info("[SMOKETEST] Rime: open sea under the Ice Well in {} of 10 tries (e.g. {})", found, at);
			if (found < 8 || at == null) {
				LOGGER.error("[SMOKETEST-FAIL] Rime has no open sea under the Ice Well");
			} else {
				var choir = hu.kriwdi.intersolarsystem.creature.Creatures.DEEP_CHOIR.create(rime,
						net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				choir.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
				choir.makeResident(net.minecraft.world.phys.Vec3.atCenterOf(at));
				rime.addFreshEntity(choir);
				for (int t = 0; t < 100; t++) {
					choir.tick();
				}
				boolean ok = choir.isAlive() && choir.isInWater()
						&& hu.kriwdi.intersolarsystem.creature.AlienSpawns.resident(rime) == choir;
				LOGGER.info("[SMOKETEST] Rime resident Choir after 5 s: alive {}, in water {}, at {}", choir.isAlive(),
						choir.isInWater(), choir.blockPosition());
				if (!ok) {
					LOGGER.error("[SMOKETEST-FAIL] the Ice Well's Choir does not live in its sea");
				}
				choir.discard();
			}
		}
		checkSolarGiants(server);
		checkStations(server);
		checkHorizon(server);
		checkElders(server);
		checkTerraforming(server);
		checkAssistant(server);
	}

	/** Each of the Solar System's giants, placed where it lives, survives five seconds of its own AI there. */
	/**
	 * Deep-space stations: a station at Mars with every module stands block for block, runs its days on power
	 * (producing into the hold, wearing, failing), and one without power makes nothing.
	 */
	private static void checkAssistant(MinecraftServer server) {
		ServerLevel level = server.overworld();
		var drone = hu.kriwdi.intersolarsystem.creature.Creatures.ASSISTANT_DRONE.create(level,
				net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		if (drone == null) {
			LOGGER.error("[SMOKETEST-FAIL] the assistant drone could not be created");
			return;
		}
		drone.snapTo(0.5, 200, 0.5, 0, 0);
		level.addFreshEntity(drone);
		double y0 = drone.getY();
		for (int t = 0; t < 100; t++) {
			drone.tick();
		}
		boolean ok = drone.isAlive() && drone.battery() == hu.kriwdi.intersolarsystem.creature.AssistantDrone.MAX_BATTERY
				&& Math.abs(drone.getY() - y0) < 3.0
				&& net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER != null
				&& server.getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(
						net.minecraft.core.registries.Registries.RECIPE, hu.kriwdi.intersolarsystem.core.ModIds.id(
								"assistant_drone"))).isPresent();
		if (!ok) {
			LOGGER.error("[SMOKETEST-FAIL] assistant drone: alive {}, battery {}, drifted {} blocks, or no recipe",
					drone.isAlive(), drone.battery(), drone.getY() - y0);
		} else {
			LOGGER.info("[SMOKETEST] assistant drone OK: hovers, battery {}", drone.battery());
		}
		drone.discard();
	}

	private static void checkTerraforming(MinecraftServer server) {
		var T = hu.kriwdi.intersolarsystem.spaceport.Terraforming.class;
		float cold = hu.kriwdi.intersolarsystem.spaceport.Terraforming.temperature(server, true, 0.0F);
		for (int i = 0; i < 4; i++) {
			hu.kriwdi.intersolarsystem.spaceport.Terraforming.testAdvance(server);
		}
		float level = hu.kriwdi.intersolarsystem.spaceport.Terraforming.level(server);
		float warm = hu.kriwdi.intersolarsystem.spaceport.Terraforming.temperature(server, true, 0.0F);
		boolean air = hu.kriwdi.intersolarsystem.spaceport.Terraforming.breathable(server);
		ServerLevel mars = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MARS);
		int green = 0;
		if (mars != null) {
			BlockPos at = new BlockPos(300, 0, 300);
			for (int cx = -3; cx <= 3; cx++) {
				for (int cz = -3; cz <= 3; cz++) {
					mars.getChunk((at.getX() >> 4) + cx, (at.getZ() >> 4) + cz);
				}
			}
			green = hu.kriwdi.intersolarsystem.spaceport.Terraforming.testGreen(mars, at);
		}
		if (level < 4.0F || !air || warm <= cold + 50.0F || green == 0) {
			LOGGER.error("[SMOKETEST-FAIL] terraforming: level {}, breathable {}, night {} -> {}, {} soil blocks changed",
					level, air, cold, warm, green);
		} else {
			LOGGER.info("[SMOKETEST] terraforming OK: stage {}, nights {} -> {} C, {} soil blocks greened ({})",
					hu.kriwdi.intersolarsystem.spaceport.Terraforming.stage(server), cold, warm, green, T.getSimpleName());
		}
	}

	private static void checkElders(MinecraftServer server) {
		for (var v : hu.kriwdi.intersolarsystem.ruins.ElderVaults.ALL) {
			ServerLevel level = server.getLevel(v.world().dimension());
			if (level == null) {
				LOGGER.error("[SMOKETEST-FAIL] no level for the {} vault", v.id());
				continue;
			}
			hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(level, v.world());
			BlockPos o = v.origin();
			if (!level.getBlockState(o.offset(0, 1, -8)).is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)
					|| !level.getBlockState(o.offset(0, 2, 3)).is(net.minecraft.world.level.block.Blocks.LODESTONE)
					|| !level.getBlockState(o.offset(16, 2, -3)).is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)) {
				LOGGER.error("[SMOKETEST-FAIL] the {} vault is not where ElderVaults expects it ({}: {}, {}, {})", v.id(), o,
						level.getBlockState(o.offset(0, 1, -8)), level.getBlockState(o.offset(0, 2, 3)),
						level.getBlockState(o.offset(16, 2, -3)));
				continue;
			}
			boolean light = hu.kriwdi.intersolarsystem.ruins.ElderVaults.testSolve(level, v,
					hu.kriwdi.intersolarsystem.ruins.ElderVaults.LIGHT);
			boolean weight = hu.kriwdi.intersolarsystem.ruins.ElderVaults.testSolve(level, v,
					hu.kriwdi.intersolarsystem.ruins.ElderVaults.WEIGHT);
			boolean sound = hu.kriwdi.intersolarsystem.ruins.ElderVaults.testSolve(level, v,
					hu.kriwdi.intersolarsystem.ruins.ElderVaults.SOUND);
			boolean open = hu.kriwdi.intersolarsystem.ruins.ElderVaults.open(server, v)
					&& level.getBlockState(o.offset(0, 2, -8)).isAir();
			if (!light || !weight || !sound || !open) {
				LOGGER.error("[SMOKETEST-FAIL] the {} vault: light {}, weight {}, sound {}, door open {}", v.id(), light,
						weight, sound, open);
			} else {
				LOGGER.info("[SMOKETEST] {} vault OK: all three locks solvable, the core opens", v.id());
			}
		}
	}

	private static void checkHorizon(MinecraftServer server) {
		var H = hu.kriwdi.intersolarsystem.vael.HorizonExpedition.class;
		ServerLevel deep = server.getLevel(hu.kriwdi.intersolarsystem.vael.HorizonExpedition.HORIZON);
		if (deep == null) {
			LOGGER.error("[SMOKETEST-FAIL] the horizon dimension is missing");
			return;
		}
		if (hu.kriwdi.intersolarsystem.spaceport.Blueprint.of("station_horizon_deck").isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] the horizon deck blueprint is empty");
			return;
		}
		int consoles = 0;
		for (var zone : hu.kriwdi.intersolarsystem.vael.HorizonExpedition.Zone.values()) {
			hu.kriwdi.intersolarsystem.vael.HorizonExpedition.ensureDeck(deep, zone);
			BlockPos helm = zone.deck().offset(0, 1, -5);
			if (deep.getBlockState(helm).is(hu.kriwdi.intersolarsystem.content.ModBlocks.NAVIGATION_CONSOLE)) {
				consoles++;
			} else {
				LOGGER.error("[SMOKETEST-FAIL] no helm on the {} deck at {} ({})", zone.id, helm, deep.getBlockState(helm));
			}
			if (deep.getBlockState(zone.deck()).isAir() || deep.getBlockState(zone.deck().offset(0, 1, 3)).isSolid()) {
				LOGGER.error("[SMOKETEST-FAIL] the {} deck has no floor or its arrival spot is blocked", zone.id);
			}
			if (hu.kriwdi.intersolarsystem.vael.HorizonExpedition.Zone.at(zone.x + 7) != zone) {
				LOGGER.error("[SMOKETEST-FAIL] horizon zone lookup is wrong for {}", zone.id);
			}
		}
		if (!hu.kriwdi.intersolarsystem.ship.ShipDimensions.pressurized(hu.kriwdi.intersolarsystem.vael.HorizonExpedition.HORIZON)) {
			LOGGER.error("[SMOKETEST-FAIL] the horizon decks are not pressurized");
		}
		LOGGER.info("[SMOKETEST] horizon OK: {} decks with a helm ({})", consoles, H.getSimpleName());
	}

	private static void checkStations(MinecraftServer server) {
		ServerLevel outpost = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.OUTPOST);
		if (outpost == null) {
			LOGGER.error("[SMOKETEST-FAIL] the outpost dimension is missing");
			return;
		}
		var all = java.util.EnumSet.allOf(hu.kriwdi.intersolarsystem.spaceport.Stations.Module.class);
		var st = hu.kriwdi.intersolarsystem.spaceport.Stations.testBuild(server, "mars_orbit", all);
		BlockPos hub = hu.kriwdi.intersolarsystem.spaceport.Stations.hub("mars_orbit");
		int wrong = 0;
		int total = 0;
		for (String part : java.util.List.of("station_core", "station_reactor", "station_solar", "station_dock")) {
			var blocks = hu.kriwdi.intersolarsystem.spaceport.Blueprint.of(part);
			if (blocks.isEmpty()) {
				LOGGER.error("[SMOKETEST-FAIL] station blueprint {} is empty", part);
			}
			java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> last = new java.util.HashMap<>();
			for (var e : blocks) {
				last.put(hu.kriwdi.intersolarsystem.spaceport.Blueprint.place(hub, net.minecraft.world.level.block.Rotation.NONE, e), e.state());
			}
			for (var e : last.entrySet()) {
				total++;
				if (!outpost.getBlockState(e.getKey()).getBlock().equals(e.getValue().getBlock())) {
					wrong++;
				}
			}
		}
		if (!outpost.getBlockState(hu.kriwdi.intersolarsystem.spaceport.Stations.console("mars_orbit"))
				.is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.SPACE_CRANE_CONSOLE)) {
			LOGGER.error("[SMOKETEST-FAIL] the station's console is not in its hub");
		}
		hu.kriwdi.intersolarsystem.spaceport.Stations.testService(server, "mars_orbit", 30);
		hu.kriwdi.intersolarsystem.spaceport.Stations.testDays(server, "mars_orbit", 12, 7L);
		int held = st.hold().values().stream().mapToInt(Integer::intValue).sum();
		int worn = all.stream().mapToInt(st::wear).max().orElse(0);
		LOGGER.info("[SMOKETEST] station at Mars: {} of {} blocks right, powered {}, hold {} items, fuel {} days, "
				+ "most worn {}%, failed {}", total - wrong, total, st.powered(), held, st.fuelDays(), worn, st.faulty());
		if (wrong > total / 20 || !st.powered() || held < 50 || st.fuelDays() != 18 || worn <= 0) {
			LOGGER.error("[SMOKETEST-FAIL] the station does not run");
		}
		var bare = hu.kriwdi.intersolarsystem.spaceport.Stations.testBuild(server, "jupiter_orbit",
				java.util.EnumSet.of(hu.kriwdi.intersolarsystem.spaceport.Stations.Module.GREENHOUSE,
						hu.kriwdi.intersolarsystem.spaceport.Stations.Module.FACTORY));
		hu.kriwdi.intersolarsystem.spaceport.Stations.testDays(server, "jupiter_orbit", 3, 3L);
		if (bare.powered() || !bare.hold().isEmpty()) {
			LOGGER.error("[SMOKETEST-FAIL] a station without power still works");
		} else {
			LOGGER.info("[SMOKETEST] stations OK: one without power stands idle");
		}
		if (hu.kriwdi.intersolarsystem.spaceport.Stations.shuttleCost("earth_orbit", "proxima_b_orbit") <= 10
				|| hu.kriwdi.intersolarsystem.spaceport.Stations.shuttleCost("earth_orbit", "mars_orbit") > 3) {
			LOGGER.error("[SMOKETEST-FAIL] shuttle fares are off");
		}
	}

	private static void checkSolarGiants(MinecraftServer server) {
		// The sky whale over Jupiter's ammonia deck: still aloft after five seconds.
		ServerLevel jupiter = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.JUPITER.dimension());
		if (jupiter != null) {
			int y = hu.kriwdi.intersolarsystem.creature.SolarGiants.WHALE_FLOOR + 12;
			var whale = tryGiant(jupiter, hu.kriwdi.intersolarsystem.creature.Creatures.SKY_WHALE, 60, y, 60);
			if (whale != null) {
				LOGGER.info("[SMOKETEST] sky whale after 5 s: alive {}, y {} (from {})", whale.isAlive(), whale.getY(), y);
				if (!whale.isAlive() || whale.getY() < y - 8) {
					LOGGER.error("[SMOKETEST-FAIL] the sky whale does not stay aloft over Jupiter's deck");
				}
				whale.discard();
			}
		}
		// The colossus on Io's surface: alive and standing on the ground.
		ServerLevel io = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.IO.dimension());
		if (io != null) {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.IO;
			var at = MoonSites.surface(io, w.landX() + 40, w.landZ() + 40);
			var colossus = tryGiant(io, hu.kriwdi.intersolarsystem.creature.Creatures.SULFUR_COLOSSUS, at.getX(),
					at.getY(), at.getZ());
			if (colossus != null) {
				LOGGER.info("[SMOKETEST] sulphur colossus after 5 s: alive {}, at {}", colossus.isAlive(),
						colossus.blockPosition());
				if (!colossus.isAlive() || colossus.getY() < at.getY() - 3) {
					LOGGER.error("[SMOKETEST-FAIL] the sulphur colossus does not stand on Io");
				}
				colossus.discard();
			}
		}
		// A medusa in Europa's sea.
		ServerLevel europa = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.EUROPA.dimension());
		if (europa != null) {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.EUROPA;
			var centre = new net.minecraft.core.BlockPos(w.landX(), 0, w.landZ());
			for (int cx = -3; cx <= 3; cx++) {
				for (int cz = -3; cz <= 3; cz++) {
					europa.getChunk((centre.getX() >> 4) + cx, (centre.getZ() >> 4) + cz);
				}
			}
			var sea = hu.kriwdi.intersolarsystem.creature.AlienSpawns.sea(europa, centre, 8, 40, europa.getRandom());
			if (sea == null) {
				LOGGER.error("[SMOKETEST-FAIL] no open sea under Europa's ice for the medusae");
			} else {
				var medusa = tryGiant(europa, hu.kriwdi.intersolarsystem.creature.Creatures.ICE_MEDUSA, sea.getX(),
						sea.getY(), sea.getZ());
				if (medusa != null) {
					LOGGER.info("[SMOKETEST] ice medusa after 5 s: alive {}, in water {}", medusa.isAlive(),
							medusa.isInWater());
					if (!medusa.isAlive() || !medusa.isInWater()) {
						LOGGER.error("[SMOKETEST-FAIL] the ice medusa does not live in Europa's sea (last hurt by {})",
								medusa.getLastDamageSource() == null ? "nothing" : medusa.getLastDamageSource().getMsgId());
					}
					medusa.discard();
				}
			}
		}
		// A dune trap under Titan's dunes: its pit opens into the sand and fills in again.
		ServerLevel titan = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.TITAN.dimension());
		if (titan != null) {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.TITAN;
			net.minecraft.core.BlockPos dune = null;
			for (int r = 0; r < 1600 && dune == null; r += 48) {
				for (int a = 0; a < 16 && dune == null; a++) {
					int x = w.landX() + (int) (Math.cos(a * Math.PI / 8) * (r + 60));
					int z = w.landZ() + (int) (Math.sin(a * Math.PI / 8) * (r + 60));
					titan.getChunk(x >> 4, z >> 4);
					var top = hu.kriwdi.intersolarsystem.creature.SolarGiants.surface(titan, new net.minecraft.core.BlockPos(x, 0, z))
							.below();
					if (hu.kriwdi.intersolarsystem.creature.DuneTrap.loose(titan.getBlockState(top))
							&& hu.kriwdi.intersolarsystem.creature.DuneTrap.loose(titan.getBlockState(top.below()))) {
						dune = top;
					}
				}
			}
			if (dune == null) {
				java.util.Map<String, Integer> tops = new java.util.TreeMap<>();
				for (int a = 0; a < 16; a++) {
					int x = w.landX() + (int) (Math.cos(a * Math.PI / 8) * 900), z = w.landZ() + (int) (Math.sin(a * Math.PI / 8) * 900);
					titan.getChunk(x >> 4, z >> 4);
					var top = titan.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
							new net.minecraft.core.BlockPos(x, 0, z)).below();
					int scan = 250;
					while (scan > 0 && titan.getBlockState(new net.minecraft.core.BlockPos(x, scan, z)).isAir()) {
						scan--;
					}
					tops.merge(titan.getBlockState(top).getBlock().toString() + "@" + top.getY() + "/scan "
							+ titan.getBlockState(new net.minecraft.core.BlockPos(x, scan, z)).getBlock() + "@" + scan, 1, Integer::sum);
				}
				LOGGER.error("[SMOKETEST-FAIL] no tholin dunes on Titan for a dune trap; tops {}", tops);
			} else {
				var trap = hu.kriwdi.intersolarsystem.creature.Creatures.DUNE_TRAP.create(titan,
						net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				trap.snapTo(dune.getX() + 0.5, dune.getY() - 0.6, dune.getZ() + 0.5, 0, 0);
				titan.addFreshEntity(trap);
				int[] pit = trap.testPit(titan);
				LOGGER.info("[SMOKETEST] dune trap at {}: pit took {} blocks, {} not given back", dune, pit[0], pit[1]);
				if (pit[0] < 10 || pit[1] != 0) {
					LOGGER.error("[SMOKETEST-FAIL] the dune trap's pit does not open and fill in again");
				}
				trap.discard();
			}
		}
		// The acid swarm over Venus's cloud city: still aloft.
		ServerLevel venus = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.VENUS.dimension());
		if (venus != null) {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.VENUS;
			var swarm = tryGiant(venus, hu.kriwdi.intersolarsystem.creature.Creatures.ACID_SWARM, w.landX() + 60, 215,
					w.landZ() + 60);
			if (swarm != null) {
				LOGGER.info("[SMOKETEST] acid swarm after 5 s: alive {}, y {}, motes {}", swarm.isAlive(), swarm.getY(),
						swarm.motes());
				if (!swarm.isAlive() || swarm.getY() < 190) {
					LOGGER.error("[SMOKETEST-FAIL] the acid swarm does not keep to Venus's upper clouds");
				}
				swarm.discard();
			}
		}
	}

	/** Places a creature at a spot (its chunks loaded) and runs a hundred ticks of it. */
	private static <T extends net.minecraft.world.entity.Mob> T tryGiant(ServerLevel level,
			net.minecraft.world.entity.EntityType<T> type, int x, int y, int z) {
		for (int cx = -2; cx <= 2; cx++) {
			for (int cz = -2; cz <= 2; cz++) {
				level.getChunk((x >> 4) + cx, (z >> 4) + cz);
			}
		}
		T mob = type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		if (mob == null) {
			LOGGER.error("[SMOKETEST-FAIL] {} could not be created", type);
			return null;
		}
		mob.snapTo(x + 0.5, y, z + 0.5, 0, 0);
		level.addFreshEntity(mob);
		for (int t = 0; t < 100 && mob.isAlive(); t++) {
			mob.tick();
		}
		return mob;
	}

	/**
	 * Proxima b: the landing was found on open plains, Redwell stands there with its library terminal, its people are
	 * in the streets, and the air is breathable.
	 */
	private static void checkProxima(MinecraftServer server) {
		var w = hu.kriwdi.intersolarsystem.space.Worlds.PROXIMA_B;
		ServerLevel level = server.getLevel(w.dimension());
		if (level == null) {
			return;
		}
		net.minecraft.core.BlockPos city = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get(
				hu.kriwdi.intersolarsystem.space.ProximaCity.CITY);
		LOGGER.info("[SMOKETEST] Proxima b: landing at {} {}, city at {}", w.landX(), w.landZ(), city);
		if (city == null) {
			return;
		}
		var box = new net.minecraft.world.phys.AABB(city).inflate(140, 40, 140);
		int villagers = level.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, box).size();
		int golems = level.getEntitiesOfClass(net.minecraft.world.entity.animal.golem.IronGolem.class, box).size();
		LOGGER.info("[SMOKETEST] Redwell: {} villagers, {} golems", villagers, golems);
		if (villagers < 60) {
			LOGGER.error("[SMOKETEST-FAIL] Redwell has only {} villagers", villagers);
		}
		// The founders' terminal in the temple's bell tower (x -4..4, z -41..-33 in the template).
		boolean terminal = false;
		for (int dx = -4; dx <= 4 && !terminal; dx++) {
			for (int dy = 30; dy <= 44 && !terminal; dy++) {
				for (int dz = -41; dz <= -33 && !terminal; dz++) {
					terminal = level.getBlockState(city.offset(dx, dy, dz)).is(
							hu.kriwdi.intersolarsystem.content.ModBlocks.DATA_TERMINAL);
				}
			}
		}
		if (!terminal) {
			LOGGER.error("[SMOKETEST-FAIL] the bell tower terminal is missing in Redwell");
		}
		// On the surface: no hill left standing over the city's cut, nothing hollow under its ground, and the land
		// round it eased in without a cliff.
		int hills = 0;
		int hollow = 0;
		int columns = 0;
		for (int dx = -128; dx <= 128; dx += 8) {
			for (int dz = -128; dz <= 128; dz += 8) {
				if (dx * dx + dz * dz > 128 * 128) {
					continue;
				}
				columns++;
				int x = city.getX() + dx;
				int z = city.getZ() + dz;
				if (hu.kriwdi.intersolarsystem.space.ProximaCity.natural(level, x, z) > city.getY() + 20) {
					hills++;
				}
				var under = level.getBlockState(new net.minecraft.core.BlockPos(x, city.getY() - 8, z));
				if (under.isAir() || under.canBeReplaced()) {
					hollow++;
				}
			}
		}
		// The edge: just outside the levelled disc the land starts at the city's own level (no cliff, no ditch), and
		// across the first ten blocks of the band it climbs or falls no more than a block a step.
		int worst = 0;
		for (int a = 0; a < 64; a++) {
			double ang = a * Math.PI / 32;
			int prev = city.getY();
			for (int r = 137; r <= 146; r++) {
				int x = city.getX() + (int) Math.round(Math.cos(ang) * r);
				int z = city.getZ() + (int) Math.round(Math.sin(ang) * r);
				if (level.getFluidState(new net.minecraft.core.BlockPos(x,
						level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) - 1, z))
						.isSource()) {
					break;
				}
				int y = hu.kriwdi.intersolarsystem.space.ProximaCity.natural(level, x, z);
				if (Math.abs(y - prev) > worst) {
					worst = Math.abs(y - prev);
					LOGGER.info("[SMOKETEST] Redwell edge step {} at r {} angle {}: {} -> {}", worst, r, a, prev, y);
				}
				prev = y;
			}
		}
		LOGGER.info("[SMOKETEST] Redwell on the surface: {} of {} columns with hill over the cut, {} hollow below, "
				+ "steepest edge step {}", hills, columns, hollow, worst);
		if (hills > 0 || hollow > 0) {
			LOGGER.error("[SMOKETEST-FAIL] Redwell is not set into the land: {} hill columns, {} hollow", hills, hollow);
		}
		if (worst > 3) {
			LOGGER.error("[SMOKETEST-FAIL] Redwell's edge has a {} block step", worst);
		}
		int hanging = hangingLand(level, city, 200).size();
		LOGGER.info("[SMOKETEST] Redwell: {} sampled columns with land hanging in the air", hanging);
		if (hanging > 0) {
			LOGGER.error("[SMOKETEST-FAIL] Redwell's cut left {} pieces of land hanging", hanging);
		}
		checkCityInMountains(level, city);
		var biome = level.getBiome(city);
		LOGGER.info("[SMOKETEST] Redwell biome {}", biome.unwrapKey().map(k -> k.identifier().toString()).orElse("?"));
		if (!hu.kriwdi.intersolarsystem.space.Worlds.breathable(w)) {
			LOGGER.error("[SMOKETEST-FAIL] Proxima b is not breathable");
		}
	}

	/**
	 * Over a city's disc and its band (radius {@code reach}), the topmost land block of a sampled column (stone, snow,
	 * ice, ore) always rests on something: nothing of the cut-away land is left hanging.
	 */
	private static java.util.Set<Long> hangingLand(ServerLevel level, BlockPos city, int reach) {
		int hanging = 0;
		java.util.Set<Long> columns = new java.util.HashSet<>();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = -reach; dx <= reach; dx += 4) {
			for (int dz = -reach; dz <= reach; dz += 4) {
				if (dx * dx + dz * dz > reach * reach) {
					continue;
				}
				int x = city.getX() + dx;
				int z = city.getZ() + dz;
				int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) - 1;
				for (int y = top; y > city.getY() - 8; y--) {
					var st = level.getBlockState(p.set(x, y, z));
					if (st.isAir() || st.is(net.minecraft.tags.BlockTags.LEAVES) || st.is(net.minecraft.tags.BlockTags.LOGS)
							|| st.canBeReplaced() || !st.getFluidState().isEmpty()) {
						continue;
					}
					boolean land = st.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || st.is(net.minecraft.tags.BlockTags.DIRT)
							|| st.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK)
							|| st.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)
							|| st.is(net.minecraft.world.level.block.Blocks.PACKED_ICE)
							|| st.is(net.minecraft.world.level.block.Blocks.CALCITE)
							|| hu.kriwdi.intersolarsystem.space.ProximaCity.ore(st);
					if (land && level.getBlockState(p.set(x, y - 1, z)).isAir()) {
						hanging++;
						columns.add(BlockPos.asLong(x, 0, z));
						if (hanging <= 5) {
							StringBuilder col = new StringBuilder();
							for (int k = -3; k <= 6; k++) {
								col.append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(
										level.getBlockState(new BlockPos(x, y - k, z)).getBlock()).getPath()).append(',');
							}
							LOGGER.info("[SMOKETEST] Redwell: land hanging at {} {} {} (r {}): [{}]", x, y, z,
									(int) Math.hypot(dx, dz), col);
						}
					}
					break;
				}
			}
		}
		return columns;
	}

	/**
	 * Redwell set into the most mountainous country found on Proxima b (a trial copy, far from the real one): the cut
	 * leaves no hill over the disc and no land hanging round it.
	 */
	private static void checkCityInMountains(ServerLevel level, BlockPos real) {
		var gen = level.getChunkSource().getGenerator();
		var rs = level.getChunkSource().randomState();
		int bestX = 0;
		int bestZ = 0;
		int bestRange = -1;
		for (int a = 0; a < 24; a++) {
			for (int ring = 2500; ring <= 4500; ring += 1000) {
				int x = real.getX() + (int) Math.round(Math.cos(a * Math.PI / 12) * ring);
				int z = real.getZ() + (int) Math.round(Math.sin(a * Math.PI / 12) * ring);
				int lo = Integer.MAX_VALUE;
				int hi = Integer.MIN_VALUE;
				for (int dx = -136; dx <= 136; dx += 68) {
					for (int dz = -136; dz <= 136; dz += 68) {
						int y = gen.getBaseHeight(x + dx, z + dz,
								net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, rs);
						lo = Math.min(lo, y);
						hi = Math.max(hi, y);
					}
				}
				if (hi - lo > bestRange) {
					bestRange = hi - lo;
					bestX = x;
					bestZ = z;
				}
			}
		}
		BlockPos at = hu.kriwdi.intersolarsystem.space.ProximaCity.groundLevel(level, bestX, bestZ);
		// The land's own overhangs and thin cave roofs are not the cut's doing: only what hangs after it and did not before.
		// All the country round it generated first (its neighbours' trees planted), so only the cut's doing counts.
		for (int cx = (at.getX() - 300) >> 4; cx <= (at.getX() + 300) >> 4; cx++) {
			for (int cz = (at.getZ() - 300) >> 4; cz <= (at.getZ() + 300) >> 4; cz++) {
				level.getChunk(cx, cz);
			}
		}
		hu.kriwdi.intersolarsystem.space.SiteTemplates.place(level, hu.kriwdi.intersolarsystem.space.ProximaCity.CITY, at);
		java.util.Set<Long> before = hangingLand(level, at, 240);
		hu.kriwdi.intersolarsystem.space.ProximaCity.blend(level, at);
		int hills = 0;
		for (int dx = -128; dx <= 128; dx += 8) {
			for (int dz = -128; dz <= 128; dz += 8) {
				if (dx * dx + dz * dz <= 128 * 128 && hu.kriwdi.intersolarsystem.space.ProximaCity.natural(level,
						at.getX() + dx, at.getZ() + dz) > at.getY() + 20) {
					hills++;
				}
			}
		}
		java.util.Set<Long> after = hangingLand(level, at, 240);
		after.removeAll(before);
		int hanging = after.size();
		LOGGER.info("[SMOKETEST] Redwell trial in the mountains at {} (land spread {} blocks): {} hill columns over the "
				+ "cut, {} pieces of land hanging", at.toShortString(), bestRange, hills, hanging);
		if (hills > 0 || hanging > 0) {
			LOGGER.error("[SMOKETEST-FAIL] Redwell set into mountains leaves {} hill columns and {} hanging pieces", hills,
					hanging);
		}
	}

	/** The Vael: their people on the Halo station, its suites' consoles, the outposts' keepers and terminals. */
	private static void checkUmbra(MinecraftServer server) {
		var vaelClass = hu.kriwdi.intersolarsystem.creature.Vael.class;
		String[][] outposts = {{"proxima_d", hu.kriwdi.intersolarsystem.vael.UmbraStation.HARVESTER, "48"},
				{"proxima_c", hu.kriwdi.intersolarsystem.vael.UmbraStation.ARRAY, "49"},
				{"umbra", hu.kriwdi.intersolarsystem.vael.UmbraStation.STATION, "50"}};
		for (String[] o : outposts) {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.byBody(o[0]).orElseThrow();
			ServerLevel level = server.getLevel(w.dimension());
			net.minecraft.core.BlockPos at = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get(o[1]);
			if (level == null || at == null) {
				LOGGER.error("[SMOKETEST-FAIL] {} was not placed", o[1]);
				continue;
			}
			var box = new net.minecraft.world.phys.AABB(at).inflate(80, 30, 80);
			int vael = level.getEntitiesOfClass(vaelClass, box).size();
			int consoles = 0;
			boolean terminal = false;
			for (int dx = -75; dx <= 75; dx++) {
				for (int dz = -75; dz <= 75; dz++) {
					for (int dy = 0; dy <= 8; dy++) {
						var st = level.getBlockState(at.offset(dx, dy, dz));
						if (st.is(hu.kriwdi.intersolarsystem.content.VaelBlocks.HABITAT_CONSOLE)) {
							consoles++;
						} else if (st.is(hu.kriwdi.intersolarsystem.content.ModBlocks.DATA_TERMINAL)
								&& st.getValue(hu.kriwdi.intersolarsystem.content.DataTerminalBlock.LOG)
										== Integer.parseInt(o[2])) {
							terminal = true;
						}
					}
				}
			}
			LOGGER.info("[SMOKETEST] {} at {}: {} vael, {} habitat consoles, terminal {}", o[1], at, vael, consoles,
					terminal);
			if (!terminal) {
				LOGGER.error("[SMOKETEST-FAIL] log {} is missing at {}", o[2], o[1]);
			}
			if (vael < (o[0].equals("umbra") ? 25 : 1)) {
				LOGGER.error("[SMOKETEST-FAIL] {} has only {} vael", o[1], vael);
			}
			if (o[0].equals("umbra") && (consoles < 12 || !hu.kriwdi.intersolarsystem.space.Worlds.breathable(w))) {
				LOGGER.error("[SMOKETEST-FAIL] the Halo station has {} habitat consoles", consoles);
			}
			if (o[0].equals("umbra")) {
				// The city round it: deck all the way out along the south-east, buildings standing on it.
				int deck = 0;
				int tall = 0;
				for (int r = 125; r < 600; r += 5) {
					var p = at.offset((int) (r * 0.7), 0, (int) (r * 0.7));
					level.getChunk(p);
					if (!level.getBlockState(p).isAir()) {
						deck++;
					}
					if (!level.getBlockState(p.above(20)).isAir()) {
						tall++;
					}
				}
				LOGGER.info("[SMOKETEST] umbra city: deck in {} of 95 samples, buildings over 20 high in {}", deck, tall);
				// The Ring: out along a bridge, onto its promenade, the shield wall beyond.
				double spoke = Math.toRadians(185);
				int bridge = 0;
				for (int r = 700; r < 915; r += 15) {
					var p = at.offset((int) Math.round(Math.cos(spoke) * r), 0, (int) Math.round(Math.sin(spoke) * r));
					level.getChunk(p);
					bridge += level.getBlockState(p).isAir() ? 0 : 1;
				}
				double ra = Math.toRadians(120);
				var walk = at.offset((int) Math.round(Math.cos(ra) * 930), 0, (int) Math.round(Math.sin(ra) * 930));
				var wall = at.offset((int) Math.round(Math.cos(ra) * 981), 20, (int) Math.round(Math.sin(ra) * 981));
				level.getChunk(walk);
				level.getChunk(wall);
				boolean promenade = !level.getBlockState(walk).isAir() && level.getBlockState(walk.above(2)).isAir();
				boolean shield = !level.getBlockState(wall).isAir();
				LOGGER.info("[SMOKETEST] umbra ring: bridge {} of 15, promenade {}, shield wall {}", bridge, promenade,
						shield);
				if (bridge < 14 || !promenade || !shield) {
					LOGGER.error("[SMOKETEST-FAIL] the Umbra ring: bridge {} / 15, promenade {}, wall {}", bridge,
							promenade, shield);
				}
				if (deck < 85 || tall < 5) {
					LOGGER.error("[SMOKETEST-FAIL] the Umbra city is thin: deck {} / 95, tall {}", deck, tall);
				}
			}
		}
	}

	/** Generates the Moon around the landing zone, builds the sites and samples the surface materials. */
	/** Generates Mars around the landing zone, builds the sites and samples the ground. */
	private static void checkMars(MinecraftServer server) {
		ServerLevel mars = server.getLevel(ShipDimensions.MARS);
		if (mars == null) {
			LOGGER.error("[SMOKETEST-FAIL] mars dimension is missing");
			return;
		}
		hu.kriwdi.intersolarsystem.space.MarsSites.ensureBuilt(mars);
		if (!hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.containsKey("mars/ark2_colony")) {
			LOGGER.error("[SMOKETEST-FAIL] the Ark-2 colony was not placed");
		}
		int[] zone = hu.kriwdi.intersolarsystem.space.MarsSites.LANDING_ZONE;
		java.util.Map<String, Integer> tops = new java.util.TreeMap<>();
		int lo = Integer.MAX_VALUE;
		int hi = Integer.MIN_VALUE;
		for (int dx = -48; dx <= 48; dx += 6) {
			for (int dz = -48; dz <= 48; dz += 6) {
				net.minecraft.core.BlockPos top = MoonSites.surface(mars, zone[0] + dx, zone[1] + dz);
				lo = Math.min(lo, top.getY());
				hi = Math.max(hi, top.getY());
				tops.merge(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(
						mars.getBlockState(top.below()).getBlock()).toString(), 1, Integer::sum);
			}
		}
		LOGGER.info("[SMOKETEST] Mars surface heights {}..{}, top blocks {}, border {}", lo, hi, tops,
				mars.getWorldBorder().getSize());
		if (!tops.keySet().stream().anyMatch(k -> k.startsWith("intersolarsystem:mars"))) {
			LOGGER.error("[SMOKETEST-FAIL] Mars ground is not dressed");
		}
	}

	private static void checkMoon(MinecraftServer server) {
		ServerLevel moon = server.getLevel(ShipDimensions.MOON);
		if (moon == null) {
			LOGGER.error("[SMOKETEST-FAIL] moon dimension is missing");
			return;
		}
		MoonSites.ensureBuilt(moon);
		if (!MoonSites.built(moon)) {
			LOGGER.error("[SMOKETEST-FAIL] Tranquility Base was not built");
		}
		{
			int bx = MoonSites.BASE[0];
			int bz = MoonSites.BASE[1];
			moon.getChunk(bx >> 4, bz >> 4);
			LOGGER.info("[SMOKETEST] Moon heightmaps at the base: motion_blocking={} world_surface={} scanned={}",
					moon.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, bx, bz),
					moon.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, bx, bz),
					MoonSites.surface(moon, bx, bz).getY());
			for (MoonSites.Apollo apollo : MoonSites.APOLLO) {
				int ground = MoonSites.surface(moon, apollo.x() + 12, apollo.z() + 12).getY();
				if (ground < 40) {
					LOGGER.error("[SMOKETEST-FAIL] Moon ground near {} is at y={}", apollo, ground);
				}
			}
		}
		java.util.Map<String, Integer> top = new java.util.TreeMap<>();
		int lowest = Integer.MAX_VALUE;
		int highest = Integer.MIN_VALUE;
		for (int x = -256; x <= 256; x += 32) {
			for (int z = -256; z <= 256; z += 32) {
				moon.getChunk(x >> 4, z >> 4);
				int h = moon.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
				lowest = Math.min(lowest, h);
				highest = Math.max(highest, h);
				String block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
						.getKey(moon.getBlockState(new BlockPos(x, h - 1, z)).getBlock()).toString();
				top.merge(block, 1, Integer::sum);
			}
		}
		LOGGER.info("[SMOKETEST] Moon surface heights {}..{}, top blocks {}", lowest, highest, top);
		if (!top.containsKey("intersolarsystem:lunar_regolith") || !top.containsKey("intersolarsystem:mare_regolith")) {
			LOGGER.error("[SMOKETEST-FAIL] the Moon has no regolith highlands and maria");
		}
		LOGGER.info("[SMOKETEST] Moon border {}", moon.getWorldBorder().getSize());
	}

	/** The dead Earth: only the Overworld exists, every biome is ours and generates, and no vanilla ore is left. */
	/**
	 * Nothing scattered on the dead Earth hangs in the air: the scrap, rubble, barrels, wrecks and bones round spawn
	 * (ruins included, which cut and blend the land before the scatter runs) all rest on something.
	 */
	private static void checkFloatingDebris(MinecraftServer server) {
		ServerLevel earth = server.overworld();
		BlockPos spawn = earth.getRespawnData().pos();
		java.util.Set<String> debris = java.util.Set.of("scrap_pile", "rubble", "toxic_barrel", "tar_puddle",
				"car_wreck_red", "car_wreck_blue", "car_wreck_white", "taxi_wreck", "police_car_wreck", "skeleton_lying",
				"skeleton_curled", "shipping_crate", "mining_drone");
		int seen = 0;
		int floating = 0;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int cx = -10; cx <= 10; cx++) {
			for (int cz = -10; cz <= 10; cz++) {
				var chunk = earth.getChunk((spawn.getX() >> 4) + cx, (spawn.getZ() >> 4) + cz);
				int x0 = chunk.getPos().getMinBlockX();
				int z0 = chunk.getPos().getMinBlockZ();
				for (int x = x0; x < x0 + 16; x++) {
					for (int z = z0; z < z0 + 16; z++) {
						int top = earth.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) - 1;
						for (int y = top; y > top - 4; y--) {
							var st = earth.getBlockState(pos.set(x, y, z));
							var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock());
							if (!id.getNamespace().equals("intersolarsystem") || !debris.contains(id.getPath())) {
								continue;
							}
							seen++;
							// Hanging: nothing under it and nothing beside it (a crate built into a wreck's hull wall
							// over a crater is held by the hull).
							boolean held = !earth.getBlockState(pos.set(x, y - 1, z)).isAir();
							for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
								var side = earth.getBlockState(pos.set(x + dir.getStepX(), y, z + dir.getStepZ()));
								held |= side.isSolidRender();
							}
							if (!held) {
								floating++;
								if (floating <= 12) {
									StringBuilder col = new StringBuilder();
									for (int k = 1; k <= 8; k++) {
										col.append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(
												earth.getBlockState(new BlockPos(x, y - k, z)).getBlock()).getPath()).append(',');
									}
									var here = earth.structureManager().getAllStructuresAt(new BlockPos(x, y, z)).keySet().stream()
											.map(sx -> earth.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
													.getKey(sx).toString()).toList();
									LOGGER.info("[SMOKETEST] floating {} at {} {} {} over [{}] in {}", id.getPath(), x, y, z, col,
											here);
								}
							}
						}
					}
				}
			}
		}
		LOGGER.info("[SMOKETEST] Earth debris round spawn: {} pieces, {} hanging in the air", seen, floating);
		if (floating > 0) {
			LOGGER.error("[SMOKETEST-FAIL] {} debris blocks hang in the air round spawn", floating);
		}
	}

	private static void checkEarth(MinecraftServer server) {
		if (server.getLevel(net.minecraft.world.level.Level.NETHER) != null
				|| server.getLevel(net.minecraft.world.level.Level.END) != null) {
			LOGGER.error("[SMOKETEST-FAIL] the Nether or the End still exists");
		}
		ServerLevel earth = server.overworld();
		BlockPos spawn = earth.getRespawnData().pos();
		java.util.Map<String, String> found = new java.util.TreeMap<>();
		for (var key : hu.kriwdi.intersolarsystem.worldgen.DeadEarth.ALL) {
			var hit = earth.findClosestBiome3d(h -> h.is(key), spawn, 6400, 32, 64);
			found.put(key.identifier().getPath(), hit == null ? "MISSING" : hit.getFirst().toShortString());
		}
		// The moon nobody names stays off the console until Triton's log is read.
		var nameless = hu.kriwdi.intersolarsystem.travel.SolarSystem.byId("nameless");
		if (nameless.isEmpty() || !hu.kriwdi.intersolarsystem.travel.SolarSystem.hidden("nameless")
				|| (hu.kriwdi.intersolarsystem.travel.SolarSystem.visible(nameless.get())
						&& !hu.kriwdi.intersolarsystem.travel.SolarSystem.discovered().contains("nameless"))) {
			LOGGER.error("[SMOKETEST-FAIL] the nameless moon is not hidden");
		}
		LOGGER.info("[SMOKETEST] Earth biomes nearest to spawn {}: {}", spawn.toShortString(), found);
		if ("MISSING".equals(found.get("oasis"))) {
			LOGGER.error("[SMOKETEST-FAIL] the guaranteed oasis is missing");
		}
		if (!(earth.getChunkSource().getGenerator().getBiomeSource()
				instanceof hu.kriwdi.intersolarsystem.worldgen.OasisBiomeSource)) {
			LOGGER.error("[SMOKETEST-FAIL] the Earth does not use the oasis biome source");
		}
		if (found.values().stream().filter("MISSING"::equals).count() > 2) {
			LOGGER.error("[SMOKETEST-FAIL] more than two dead Earth biomes are missing within 6400 blocks");
		}
		java.util.Map<String, Integer> biomes = new java.util.TreeMap<>();
		java.util.Map<String, Integer> top = new java.util.TreeMap<>();
		for (int x = -128; x <= 128; x += 64) {
			for (int z = -128; z <= 128; z += 64) {
				int bx = spawn.getX() + x;
				int bz = spawn.getZ() + z;
				earth.getChunk(bx >> 4, bz >> 4);
				int h = earth.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, bx, bz);
				BlockPos pos = new BlockPos(bx, h - 1, bz);
				biomes.merge(earth.getBiome(pos).unwrapKey().map(k -> k.identifier().toString()).orElse("?"), 1,
						Integer::sum);
				top.merge(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(earth.getBlockState(pos).getBlock())
						.toString(), 1, Integer::sum);
			}
		}
		LOGGER.info("[SMOKETEST] Earth around spawn: biomes {}, top blocks {}", biomes, top);
		if (biomes.keySet().stream().anyMatch(b -> b.startsWith("minecraft:"))) {
			LOGGER.error("[SMOKETEST-FAIL] a vanilla biome generated on the dead Earth");
		}
		java.util.Map<String, Integer> ores = new java.util.TreeMap<>();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int cx = -1; cx <= 1; cx++) {
			for (int cz = -1; cz <= 1; cz++) {
				int ox = (spawn.getX() & ~15) + cx * 16;
				int oz = (spawn.getZ() & ~15) + cz * 16;
				earth.getChunk(ox >> 4, oz >> 4);
				for (int x = ox; x < ox + 16; x++) {
					for (int z = oz; z < oz + 16; z++) {
						for (int y = earth.getMinY(); y < 120; y++) {
							String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK
									.getKey(earth.getBlockState(p.set(x, y, z)).getBlock()).toString();
							if (id.endsWith("_ore")) {
								ores.merge(id, 1, Integer::sum);
							}
						}
					}
				}
			}
		}
		LOGGER.info("[SMOKETEST] ores in the 3x3 chunks at spawn: {}", ores);
		if (ores.keySet().stream().anyMatch(o -> o.startsWith("minecraft:"))) {
			LOGGER.error("[SMOKETEST-FAIL] vanilla ore generated on the dead Earth");
		}
		if (!ores.keySet().stream().anyMatch(o -> o.startsWith("intersolarsystem:"))) {
			LOGGER.error("[SMOKETEST-FAIL] no space ore around spawn");
		}
		var site = hu.kriwdi.intersolarsystem.ship.ShipStateAccess.get(server).landingSite();
		if (site.isEmpty() || earth.getBlockState(new BlockPos(site.get().x(), site.get().y(), site.get().z()))
				.getBlock() != ModBlocks.SHIP_HATCH) {
			LOGGER.error("[SMOKETEST-FAIL] the start site (ship hatch near spawn) was not built: {}", site);
		} else {
			LOGGER.info("[SMOKETEST] start site: ship hatch at {} {} {}", site.get().x(), site.get().y(), site.get().z());
		}
		java.util.Map<String, String> structures = new java.util.TreeMap<>();
		server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).listElements()
				.filter(h -> h.key().identifier().getNamespace().equals(ModIds.MOD_ID))
				.filter(h -> !h.key().identifier().getPath().endsWith("_layout"))
				.forEach(h -> {
					BlockPos at = earth.findNearestMapStructure(net.minecraft.core.HolderSet.direct(h), spawn, 100, false);
					if (at == null) {
						// Rare ones: anywhere inside the 20 000-block Earth (625 chunks from the centre).
						at = earth.findNearestMapStructure(net.minecraft.core.HolderSet.direct(h), spawn, 640, false);
					}
					structures.put(h.key().identifier().getPath(), at == null ? "MISSING" : at.toShortString());
				});
		LOGGER.info("[SMOKETEST] Earth structures nearest to spawn: {}", structures);
		// No two surface ruins inside each other (the underground networks may run under anything).
		java.util.List<String> names = new java.util.ArrayList<>(structures.keySet());
		names.removeIf(n -> n.equals("metro") || n.equals("bunker_network") || structures.get(n).equals("MISSING")
				|| n.startsWith("umbra") || n.startsWith("redwell"));
		for (int i = 0; i < names.size(); i++) {
			for (int j = i + 1; j < names.size(); j++) {
				String[] a = structures.get(names.get(i)).split(", ");
				String[] b = structures.get(names.get(j)).split(", ");
				long dx = Long.parseLong(a[0]) - Long.parseLong(b[0]);
				long dz = Long.parseLong(a[2]) - Long.parseLong(b[2]);
				if (dx * dx + dz * dz < 64 * 64) {
					LOGGER.error("[SMOKETEST-FAIL] {} and {} overlap ({} / {})", names.get(i), names.get(j),
							structures.get(names.get(i)), structures.get(names.get(j)));
				}
			}
		}
		LOGGER.info("[SMOKETEST] Earth border {}", earth.getWorldBorder().getSize());
		StringBuilder blueprints = new StringBuilder();
		for (hu.kriwdi.intersolarsystem.spaceport.Section section : hu.kriwdi.intersolarsystem.spaceport.Section.values()) {
			if (section.mothership()) {
				int n = hu.kriwdi.intersolarsystem.spaceport.Blueprint.of(section.id()).size();
				blueprints.append(section.id()).append('=').append(n).append(' ');
				if (n == 0) {
					LOGGER.error("[SMOKETEST-FAIL] blueprint {} is empty", section.id());
				}
			}
		}
		LOGGER.info("[SMOKETEST] mothership blueprints: {}", blueprints);
		StringBuilder sites = new StringBuilder();
		for (var orbitSite : hu.kriwdi.intersolarsystem.space.SpaceSites.ORBIT) {
			if (!hu.kriwdi.intersolarsystem.space.SiteTemplates.exists(earth, orbitSite.template())) {
				LOGGER.error("[SMOKETEST-FAIL] space site template {} is missing", orbitSite.template());
			}
			sites.append(orbitSite.template()).append(' ');
		}
		for (var moonSite : hu.kriwdi.intersolarsystem.space.SpaceSites.MOON) {
			if (!hu.kriwdi.intersolarsystem.space.SiteTemplates.exists(earth, moonSite.template())) {
				LOGGER.error("[SMOKETEST-FAIL] space site template {} is missing", moonSite.template());
			}
			sites.append(moonSite.template()).append(' ');
		}
		for (var marsSite : hu.kriwdi.intersolarsystem.space.MarsSites.SITES) {
			if (!hu.kriwdi.intersolarsystem.space.SiteTemplates.exists(earth, marsSite.template())) {
				LOGGER.error("[SMOKETEST-FAIL] space site template {} is missing", marsSite.template());
			}
			sites.append(marsSite.template()).append(' ');
		}
		LOGGER.info("[SMOKETEST] space site templates: {}", sites);
		long missing = structures.values().stream().filter("MISSING"::equals).count();
		if (structures.size() < 20 || missing > 0) {
			LOGGER.error("[SMOKETEST-FAIL] {} of {} structures not found anywhere on the Earth", missing, structures.size());
		}
		if (earth.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS)) {
			LOGGER.error("[SMOKETEST-FAIL] phantoms still spawn");
		}
	}
}
