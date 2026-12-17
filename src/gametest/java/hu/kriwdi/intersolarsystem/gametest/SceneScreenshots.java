package hu.kriwdi.intersolarsystem.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;

import hu.kriwdi.intersolarsystem.client.NavigationScreen;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.client.repair.PressureScreen;
import hu.kriwdi.intersolarsystem.client.repair.ValveScreen;
import hu.kriwdi.intersolarsystem.client.repair.WiringScreen;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.MoonSites;
import hu.kriwdi.intersolarsystem.space.OrbitStation;

/**
 * Not a pass/fail test: it starts a real client, builds the mod's scenes and takes screenshots, so the art, the screens
 * and the sky can be checked without playing. CI publishes the screenshots to the ci-screens branch.
 */
public class SceneScreenshots implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().setUseConsistentSettings(false).create()) {
			context.waitTicks(60);
			game.getServer().runCommand("gamemode creative @a");
			game.getServer().runCommand("gamerule doDaylightCycle false");
			game.getServer().runCommand("effect give @a minecraft:night_vision infinite 0 true");
			gallery(context);

			// ISS_ONLY=giants: only the giants and the ship-life blocks (a quick look at this round's work).
			// ISS_ONLY=gas: only the gas giants' decks and Saturn from inside its rings. Both may be given, comma-separated.
			String only = System.getenv("ISS_ONLY");
			if (only != null) {
				if (only.contains("giants")) {
					giants(context, game);
					shipLife(context, game);
				}
				if (only.contains("gas")) {
					gasWorlds(context, game);
				}
				if (only.contains("sky")) {
					skyViewer(context);
				}
				if (only.contains("station")) {
					stations(context, game);
				}
				if (only.contains("horizon")) {
					horizon(context, game);
				}
				if (only.contains("elder")) {
					elders(context, game);
				}
				return;
			}
			// The played screens (Minigames) and the worlds round the stars; ISS_QUICK=1 stops after them.
			minigames(context);
			fresh(context, game);
			stars(context, game);
			if (System.getenv("ISS_QUICK") != null) {
				return;
			}
			// The ship's screens.
			context.setScreen(() -> new NavigationScreen(1, 30_000L, "", "earth", ""));
			context.waitTicks(20);
			context.takeScreenshot("03_navigation");
			context.setScreen(() -> new NavigationScreen(1, 30_000L, "command.intersolarsystem.ship.fly_too_damaged",
					"earth", ""));
			context.waitTicks(10);
			context.takeScreenshot("03b_navigation_blocked");
			context.setScreen(() -> new WiringScreen(42L, 5));
			context.waitTicks(5);
			context.takeScreenshot("04_wiring");
			context.setScreen(() -> new ValveScreen(42L, 3));
			context.waitTicks(30);
			context.takeScreenshot("05_valve");
			context.setScreen(() -> new PressureScreen(42L, 4));
			context.waitTicks(5);
			context.takeScreenshot("06_pressure");
			context.setScreen(() -> null);

			// The objectives: the card on the HUD, a completion banner, the journal, the HUD editor.
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 0 120 0 -60 10");
			context.waitTicks(40);
			context.takeScreenshot("06u_objectives_card");
			context.runOnClient(client -> hu.kriwdi.intersolarsystem.client.progress.ClientObjectives.accept(
					fakeProgress(java.util.Set.of("board_ship", "aluminium", "titanium", "ion_drive", "orbit"))));
			context.waitTicks(10);
			context.takeScreenshot("06v_objective_complete");
			context.setScreen(() -> {
				var screen = new hu.kriwdi.intersolarsystem.client.progress.ObjectivesScreen();
				screen.select("earth");
				return screen;
			});
			context.waitTicks(10);
			context.takeScreenshot("06w_objectives_journal");
			context.runOnClient(client -> {
				hu.kriwdi.intersolarsystem.client.hud.HudEditorScreen.place("objectives", -150, 60, 0.9F);
				hu.kriwdi.intersolarsystem.client.hud.HudEditorScreen.place("hotbar", 0, -20, 1.2F);
			});
			context.setScreen(() -> new hu.kriwdi.intersolarsystem.client.hud.HudEditorScreen(null));
			context.waitTicks(10);
			context.takeScreenshot("06x_hud_editor");
			context.setScreen(() -> null);
			context.runOnClient(client -> {
				for (var slot : hu.kriwdi.intersolarsystem.client.hud.HudLayout.slots()) {
					slot.reset();
				}
			});

			// The codex and the backpack: the gear slots in the inventory (survival and creative), the codex open on
			// an item and on a world, a worn backpack open.
			game.getServer().runCommand("execute as @a run iss codex discover");
			game.getServer().runOnServer(server -> {
				for (var p : server.getPlayerList().getPlayers()) {
					var bag = new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.gear.Gear.BACKPACK);
					hu.kriwdi.intersolarsystem.gear.BackpackMenu.roundTrip(bag,
							new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 12));
					p.inventoryMenu.getSlot(hu.kriwdi.intersolarsystem.gear.Gear.BACKPACK_SLOT).setByPlayer(bag);
					for (String key : java.util.List.of("item:intersolarsystem:aluminium_ingot",
							"item:intersolarsystem:repair_kit", "world:mars", "world:proxima_b")) {
						hu.kriwdi.intersolarsystem.gear.Codex.research(p, key);
					}
				}
			});
			game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
			context.waitTicks(10);
			context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(
					net.minecraft.client.Minecraft.getInstance().player));
			context.waitTicks(10);
			context.takeScreenshot("06z_inventory_gear");
			context.setScreen(() -> null);
			game.getServer().runCommand("gamemode creative @a");
			context.waitTicks(10);
			context.runOnClient(client -> client.setScreenAndShow(
					new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(client.player,
							client.player.connection.enabledFeatures(), false)));
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (client.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
						screen) {
					hu.kriwdi.intersolarsystem.client.gear.GearClient.selectInventoryTab(screen);
				}
			});
			context.waitTicks(10);
			context.takeScreenshot("06z_creative_gear");
			context.setScreen(() -> null);
			context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
					new hu.kriwdi.intersolarsystem.gear.GearPayloads.Open(0)));
			context.waitTicks(20);
			context.runOnClient(client -> {
				if (client.gui.screen() instanceof hu.kriwdi.intersolarsystem.client.gear.CodexScreen codex) {
					codex.show(0, "item:intersolarsystem:aluminium_ingot");
				}
			});
			context.waitTicks(10);
			context.takeScreenshot("06z_codex_item");
			context.runOnClient(client -> {
				if (client.gui.screen() instanceof hu.kriwdi.intersolarsystem.client.gear.CodexScreen codex) {
					codex.show(0, "item:intersolarsystem:refined_fuel");
				}
			});
			context.waitTicks(10);
			context.takeScreenshot("06z_codex_item_use");
			context.runOnClient(client -> {
				if (client.gui.screen() instanceof hu.kriwdi.intersolarsystem.client.gear.CodexScreen codex) {
					codex.show(1, "world:proxima_b");
				}
			});
			context.waitTicks(10);
			context.takeScreenshot("06z_codex_world");
			context.setScreen(() -> null);
			context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
					new hu.kriwdi.intersolarsystem.gear.GearPayloads.Open(1)));
			context.waitTicks(20);
			context.takeScreenshot("06z_backpack");
			context.setScreen(() -> null);

			// The advancements: the journey up to the launch, then both lives at Proxima.
			game.getServer().runCommand("advancement grant @a until intersolarsystem:story/mars");
			game.getServer().runCommand("advancement grant @a through intersolarsystem:redwell/root");
			game.getServer().runCommand("advancement grant @a only intersolarsystem:redwell/trade");
			game.getServer().runCommand("advancement grant @a through intersolarsystem:vael/root");
			game.getServer().runCommand("advancement grant @a only intersolarsystem:vael/chips");
			context.waitTicks(20);
			context.waitTicks(100);
			context.runOnClient(client -> client.gui.toastManager().clear());
			context.setScreen(() -> new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(
					net.minecraft.client.Minecraft.getInstance().getConnection().getAdvancements()));
			context.waitTicks(10);
			for (String tab : new String[] {"story", "redwell", "vael"}) {
				// The open screen listens: selecting a tab now switches it.
				context.runOnClient(client -> client.getConnection().getAdvancements().setSelectedTab(
						client.getConnection().getAdvancements().get(
								hu.kriwdi.intersolarsystem.core.ModIds.id(tab + "/root")), false));
				context.waitTicks(10);
				context.takeScreenshot("06y_advancements_" + tab);
			}
			context.setScreen(() -> null);
			game.getServer().runCommand("advancement revoke @a everything");

			// The story: a note, a manual, a terminal, a data tape playing.
			context.runOnClient(client -> hu.kriwdi.intersolarsystem.client.lore.LoreClient.open("notes", "bunker7"));
			context.waitTicks(10);
			context.takeScreenshot("06b_lore_note");
			context.runOnClient(client -> hu.kriwdi.intersolarsystem.client.lore.LoreClient.open("manuals", "launch_checklist"));
			context.waitTicks(10);
			context.takeScreenshot("06c_lore_manual");
			context.runOnClient(client -> hu.kriwdi.intersolarsystem.client.lore.LoreClient.open("terminals", "terminal_9"));
			context.waitTicks(10);
			context.takeScreenshot("06d_lore_terminal");
			context.setScreen(() -> null);
			context.runOnClient(client -> hu.kriwdi.intersolarsystem.client.lore.TapePlayer.play(
					hu.kriwdi.intersolarsystem.client.lore.LoreLibrary.get("tapes", "mars_last"), client.player.getX(),
					client.player.getY(), client.player.getZ()));
			context.waitTicks(80);
			context.takeScreenshot("06e_lore_tape");

			// Skeletons in a row on a concrete plate (teleport first so the chunks are loaded).
			context.runOnClient(client -> hu.kriwdi.intersolarsystem.client.lore.TapePlayer.stop());
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 15 221 -5 0 30");
			context.waitTicks(60);
			game.getServer().runCommand("fill 0 219 -8 30 219 8 minecraft:gray_concrete");
			game.getServer().runCommand("fill 0 220 -8 30 224 8 minecraft:air");
			String[] skeletons = {"skeleton_lying", "skeleton_sitting", "skeleton_curled", "skeleton_suited", "dog_skeleton",
					"cow_skeleton", "horse_skeleton"};
			for (int i = 0; i < skeletons.length; i++) {
				game.getServer().runCommand("setblock " + (2 + i * 4) + " 220 3 intersolarsystem:" + skeletons[i] + "[facing=north]");
			}
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 15 221 -5 0 30");
			context.waitTicks(40);
			context.takeScreenshot("06f_skeletons");
			// The Earth's creatures in a row (frozen, turned three-quarters to the camera), then in profile.
			String[] creatures = {"rustback_boar", "rustback_boar", "ash_ram", "ash_ram", "acid_toad", "sentry_drone",
					"survivor", "rot_hound", "scrap_crawler", "dust_moth"};
			String[] creatureTags = {"", ",Age:-24000", "", ",Sheared:1b", "", "", "", "", "", ""};
			for (int i = 0; i < creatures.length; i++) {
				boolean flies = creatures[i].equals("sentry_drone") || creatures[i].equals("dust_moth");
				game.getServer().runCommand("summon intersolarsystem:" + creatures[i] + " " + (2.5 + i * 2.8) + " "
						+ (flies ? 221.2 : 220.0) + " -1.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[150f,0f]"
						+ creatureTags[i] + "}");
			}
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 15 224.5 -19 0 14");
			context.waitTicks(40);
			context.takeScreenshot("06f2_creatures");
			game.getServer().runCommand("execute as @e[type=!player,x=0,y=215,z=-8,dx=32,dy=10,dz=8] run "
					+ "data merge entity @s {Rotation:[90f,0f]}");
			context.waitTicks(10);
			context.takeScreenshot("06f3_creatures_profile");
			game.getServer().runCommand("kill @e[type=!player,x=0,y=215,z=-8,dx=32,dy=10,dz=8]");
			game.getServer().runCommand("kill @e[type=item]");
			// The rovers: the scout with a driver and the hauler with a full crew, three-quarters to the camera.
			game.getServer().runCommand("summon intersolarsystem:scout_rover 8 220 0 {Rotation:[150f,0f]}");
			game.getServer().runCommand("summon intersolarsystem:hauler_rover 21 220 0 {Rotation:[210f,0f]}");
			game.getServer().runCommand("summon intersolarsystem:survivor 8 221 0 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
			for (int i = 0; i < 4; i++) {
				game.getServer().runCommand("summon intersolarsystem:survivor 21 221 0 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
			}
			context.waitTicks(5);
			game.getServer().runCommand("ride @e[type=intersolarsystem:survivor,limit=1,sort=nearest,x=8,y=221,z=0] mount "
					+ "@e[type=intersolarsystem:scout_rover,limit=1]");
			game.getServer().runCommand("execute as @e[type=intersolarsystem:survivor,x=18,y=215,z=-3,dx=6,dy=10,dz=6] run "
					+ "ride @s mount @e[type=intersolarsystem:hauler_rover,limit=1]");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 14.5 222.5 -6.5 0 18");
			context.waitTicks(40);
			context.takeScreenshot("06f4_rovers");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 2.5 221.6 -1 -90 8");
			context.waitTicks(20);
			context.takeScreenshot("06f5_scout_side");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 27.5 221.8 -1 90 8");
			context.waitTicks(20);
			context.takeScreenshot("06f6_hauler_side");
			// The dashboard from the scout's passenger seat, headlights on, with a charging station and a roller
			// garage door ahead.
			game.getServer().runCommand("setblock 9 220 6 intersolarsystem:rover_charger[facing=north]");
			game.getServer().runCommand("fill 6 220 9 11 222 9 intersolarsystem:garage_door[facing=north]");
			game.getServer().runCommand("data merge entity @e[type=intersolarsystem:scout_rover,limit=1] "
					+ "{lights:1b,charge:0.62f,Rotation:[0f,0f]}");
			game.getServer().runCommand("ride @p mount @e[type=intersolarsystem:scout_rover,limit=1]");
			// Riding keeps the last look; face forward over the bonnet.
			game.getServer().runCommand("rotate @p 0 12");
			context.waitTicks(30);
			context.takeScreenshot("06f8_rover_dashboard");
			game.getServer().runCommand("ride @p dismount");
			game.getServer().runCommand("fill 6 220 6 11 222 9 minecraft:air");
			game.getServer().runCommand("kill @e[type=!player,x=0,y=215,z=-8,dx=32,dy=10,dz=16]");
			// The body panel: a dose of radiation sickness (read on a dosimeter), a chill, a splinted leg, weeks
			// afloat, iodine working, and a worn-out suit.
			game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
			game.getServer().runOnServer(server -> {
				for (var p : server.getPlayerList().getPlayers()) {
					p.getInventory().add(new net.minecraft.world.item.ItemStack(
							hu.kriwdi.intersolarsystem.body.MedicalItems.DOSIMETER));
					var suit = new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.content.ModItems.SPACE_SUIT);
					hu.kriwdi.intersolarsystem.body.SuitWear.set(suit, 0.24F);
					p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, suit);
					hu.kriwdi.intersolarsystem.body.Body.set(p, new hu.kriwdi.intersolarsystem.body.BodyState(1840.0F,
							34.6F, 2700, 640, true, 420, 0, 0, 90, 0.0F, (byte) 0, -0.01F, -12.0F, 52.0F,
							(byte) hu.kriwdi.intersolarsystem.body.Infection.Germ.ASHLUNG.ordinal(), 0));
				}
			});
			game.getServer().runCommand("execute in minecraft:overworld run fill 10 220 -13 18 220 -5 minecraft:smooth_stone replace minecraft:air");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 14.5 221 -9 0 10");
			context.waitTicks(30);
			context.takeScreenshot("06f7_body_panel");
			game.getServer().runOnServer(server -> {
				for (var p : server.getPlayerList().getPlayers()) {
					hu.kriwdi.intersolarsystem.body.Body.set(p, hu.kriwdi.intersolarsystem.body.BodyState.DEFAULT);
					p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
				}
			});
			// A blizzard up on the heights: the fog closes in white, the snow drives sideways.
			game.getServer().runCommand("iss weather blizzard 5");
			context.waitTicks(160);
			context.takeScreenshot("06f9_blizzard");
			game.getServer().runCommand("iss weather clear");
			context.waitTicks(120);
			// A habitat on the Moon: the module behind its airlock, a greenhouse with wheat beside it, two RTGs on the
			// power port; outside, then from inside under pressure.
			int[] hab = game.getServer().computeOnServer(server -> {
				var moon = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON);
				BlockPos o = MoonSites.surface(moon, 2400, 2400).above();
				for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -1, -6), o.offset(14, -1, 14))) {
					moon.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
				}
				for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, 0, -6), o.offset(14, 8, 14))) {
					moon.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
				}
				hu.kriwdi.intersolarsystem.habitat.HabitatKit.build(moon, hu.kriwdi.intersolarsystem.habitat.HabitatKit.plan(
						hu.kriwdi.intersolarsystem.habitat.HabitatKit.Kind.HABITAT, o, net.minecraft.core.Direction.NORTH));
				BlockPos g = o.offset(8, 0, -2);
				hu.kriwdi.intersolarsystem.habitat.HabitatKit.build(moon, hu.kriwdi.intersolarsystem.habitat.HabitatKit.plan(
						hu.kriwdi.intersolarsystem.habitat.HabitatKit.Kind.GREENHOUSE, g, net.minecraft.core.Direction.NORTH));
				for (int z = 1; z <= 4; z++) {
					for (int x : new int[] {-2, 2}) {
						moon.setBlock(g.offset(x, 2, -z), net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState()
								.setValue(net.minecraft.world.level.block.CropBlock.AGE, 3 + z), 2);
					}
				}
				// The generator is at (-2, 1, 7) of the kit, its port one further west.
				BlockPos gen = o.offset(-2, 1, -7);
				moon.setBlock(gen.offset(-2, 0, 0), hu.kriwdi.intersolarsystem.content.UrbanBlocks.RTG.defaultBlockState(), 3);
				moon.setBlock(gen.offset(-2, 0, 1), hu.kriwdi.intersolarsystem.content.UrbanBlocks.RTG.defaultBlockState(), 3);
				var store = hu.kriwdi.intersolarsystem.salvage.MachineStore.get(server);
				hu.kriwdi.intersolarsystem.salvage.Machines.enlist(moon, gen);
				store.machine(moon.dimension(), gen).fuel = 3000;
				store.machine(moon.dimension(), gen).charge = 950;
				return new int[] {o.getX(), o.getY(), o.getZ()};
			});
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (hab[0] + 14) + " " + (hab[1] + 7)
					+ " " + (hab[2] + 6) + " facing " + (hab[0] + 3) + " " + (hab[1] + 2) + " " + (hab[2] - 5));
			context.waitTicks(100);
			context.takeScreenshot("06h1_moon_habitat");
			game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (hab[0] + 1.5) + " " + (hab[1] + 1)
					+ " " + (hab[2] - 3.5) + " facing " + (hab[0] - 2) + " " + (hab[1] + 1.5) + " " + (hab[2] - 7));
			context.waitTicks(60);
			context.takeScreenshot("06h2_habitat_inside");
			// SELENE-4, the lost expedition on the Moon: the crashed rover, then down in the shelter; the holomap with
			// its markers, the scanner's pulse panel, and the minimap in the corner.
			int[][] exp = game.getServer().computeOnServer(server -> {
				var moon = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON);
				var selene = hu.kriwdi.intersolarsystem.survey.Expeditions.ALL.get(0);
				int[][] out = new int[4][];
				for (int s = 0; s < 3; s++) {
					BlockPos b = hu.kriwdi.intersolarsystem.survey.Expeditions.ensure(moon, selene, s);
					out[s] = new int[] {b.getX(), b.getY(), b.getZ()};
				}
				// In the shelter: the open floor furthest from the transponder, inside the room.
				BlockPos b = new BlockPos(out[2][0], out[2][1], out[2][2]);
				BlockPos eye = b;
				for (BlockPos q : BlockPos.betweenClosed(b.offset(-7, 0, -7), b.offset(7, 0, 7))) {
					if (moon.getBlockState(q).isAir() && moon.getBlockState(q.above()).isAir()
							&& !moon.getBlockState(q.below()).isAir() && q.distSqr(b) <= 49 && q.distSqr(b) > eye.distSqr(b)
							&& !moon.getBlockState(q.above(2)).isAir()) {
						eye = q.immutable();
					}
				}
				out[3] = new int[] {eye.getX(), eye.getY(), eye.getZ()};
				return out;
			});
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (exp[0][0] + 9) + " " + (exp[0][1] + 6)
					+ " " + (exp[0][2] + 9) + " facing " + exp[0][0] + " " + exp[0][1] + " " + exp[0][2]);
			context.waitTicks(100);
			context.takeScreenshot("06h3_expedition_crash");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (exp[1][0] + 8) + " " + (exp[1][1] + 5)
					+ " " + (exp[1][2] - 8) + " facing " + exp[1][0] + " " + exp[1][1] + " " + exp[1][2]);
			context.waitTicks(80);
			context.takeScreenshot("06h4_expedition_camp");
			game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (exp[3][0] + 0.5) + " " + exp[3][1]
					+ " " + (exp[3][2] + 0.5) + " facing " + (exp[2][0] + 0.5) + " " + (exp[2][1] + 0.5) + " "
					+ (exp[2][2] + 0.5));
			game.getServer().runCommand("effect give @a minecraft:night_vision 60 0 true");
			context.waitTicks(60);
			context.takeScreenshot("06h5_expedition_shelter");
			game.getServer().runCommand("gamemode creative @a");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (exp[0][0] + 30) + " " + (exp[0][1] + 2)
					+ " " + (exp[0][2] + 30));
			game.getServer().runCommand("give @a intersolarsystem:holomap");
			game.getServer().runCommand("give @a intersolarsystem:resource_scanner");
			context.waitTicks(40);
			game.getServer().runOnServer(server -> {
				var moon = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOON);
				for (var p : server.getPlayerList().getPlayers()) {
					hu.kriwdi.intersolarsystem.survey.Charts.chartAround(moon, p.blockPosition(), 24);
					var marks = hu.kriwdi.intersolarsystem.survey.SurveyMarks.of(p);
					marks.waypoints.add(new hu.kriwdi.intersolarsystem.survey.SurveyMarks.Waypoint("moon",
							p.getBlockX() - 120, p.getBlockZ() + 60, marks.freeLetter("moon")));
					hu.kriwdi.intersolarsystem.survey.HoloMap.open(p);
				}
			});
			context.waitTicks(40);
			context.takeScreenshot("06h6_holomap");
			context.setScreen(() -> null);
			context.waitTicks(10);
			game.getServer().runOnServer(server -> {
				for (var p : server.getPlayerList().getPlayers()) {
					p.getInventory().setSelectedSlot(0);
					p.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(
							hu.kriwdi.intersolarsystem.survey.Survey.RESOURCE_SCANNER));
					var stack = p.getMainHandItem();
					hu.kriwdi.intersolarsystem.survey.Scanner.pulse(p, stack,
							(hu.kriwdi.intersolarsystem.survey.Scanner.Device) stack.getItem());
				}
			});
			context.waitTicks(30);
			context.takeScreenshot("06h7_scanner_panel");
			context.setScreen(() -> null);
			context.waitTicks(30);
			context.takeScreenshot("06h8_minimap");
			game.getServer().runCommand("gamemode creative @a");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 14.5 221 -9 0 10");
			context.waitTicks(40);
			game.getServer().runCommand("gamemode creative @a");
			// The salvage chain: diesel generator -> cable -> recycler (with a shredder) -> chest; four scrap metal in,
			// iron nuggets out.
			game.getServer().runCommand("setblock 2 220 -6 intersolarsystem:diesel_generator[facing=north]");
			game.getServer().runCommand("setblock 3 220 -6 intersolarsystem:cable");
			game.getServer().runCommand("setblock 4 220 -6 intersolarsystem:recycler[facing=north]");
			game.getServer().runCommand("setblock 4 220 -5 intersolarsystem:shredder_module[facing=north]");
			game.getServer().runCommand("setblock 5 220 -6 minecraft:chest[facing=north]");
			game.getServer().runOnServer(server -> {
				net.minecraft.server.level.ServerLevel earth = server.overworld();
				net.minecraft.server.level.ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				hu.kriwdi.intersolarsystem.salvage.Machines.interact(earth, new BlockPos(2, 220, -6), player,
						new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 4));
				hu.kriwdi.intersolarsystem.salvage.Machines.interact(earth, new BlockPos(4, 220, -6), player,
						new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.content.ModItems.SCRAP_METAL, 4));
			});
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 4 221 -10 0 25");
			context.waitTicks(420);
			context.takeScreenshot("06g_recycler");
			game.getServer().runOnServer(server -> {
				var be = server.overworld().getBlockEntity(new BlockPos(5, 220, -6));
				int nuggets = 0;
				if (be instanceof net.minecraft.world.Container c) {
					for (int i = 0; i < c.getContainerSize(); i++) {
						if (c.getItem(i).is(net.minecraft.world.item.Items.IRON_NUGGET)) {
							nuggets += c.getItem(i).getCount();
						}
					}
				}
				org.slf4j.LoggerFactory.getLogger("salvage-test").info("[SALVAGE] chest holds {} iron nuggets", nuggets);
			});

			showcase(game, context);

			// A backpack worn in the backpack slot shows on the player's back (third person, from behind).
			game.getServer().runCommand("gamemode creative @a");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 60 175 76 facing 60 175 60");
			game.getServer().runOnServer(server -> server.getPlayerList().getPlayers().get(0).setAttached(
					hu.kriwdi.intersolarsystem.gear.Gear.WORN_BACKPACK,
					new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.gear.Gear.BACKPACK)));
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
			context.waitTicks(40);
			context.takeScreenshot("06g9_backpack_worn");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

			// The spaceport's crane builds the mothership's keel (facilities restored by hand here), then the finished
			// ship launches into its own dimension.
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("setblock 60 170 60 intersolarsystem:crane_console[facing=north]");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a 60 245 75 facing 60 205 -8");
			context.waitTicks(80);
			game.getServer().runOnServer(server -> {
				net.minecraft.server.level.ServerLevel earth = server.overworld();
				var site = hu.kriwdi.intersolarsystem.spaceport.SpaceportState.get(server).site(
						earth.dimension().identifier().toString(), new BlockPos(60, 170, 60));
				for (hu.kriwdi.intersolarsystem.spaceport.Facility f : hu.kriwdi.intersolarsystem.spaceport.Facility.values()) {
					site.facility(f).calibrated = true;
				}
				site.reactorFuel = 1_000_000L;
				site.reactorFault = false;
				site.nextFaultCheck = Long.MAX_VALUE;
				net.minecraft.server.level.ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				hu.kriwdi.intersolarsystem.spaceport.Spaceports.crane(earth, new BlockPos(60, 170, 60), player,
						new net.minecraft.world.item.ItemStack(hu.kriwdi.intersolarsystem.content.ModItems.KEEL_KIT));
			});
			context.waitTicks(300);
			context.takeScreenshot("06h_crane_building_keel");
			context.waitTicks(700);
			context.takeScreenshot("06i_keel_built");
			// The crane console's panel: sections built, the next kit, where the fabricator is.
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.spaceport.Spaceports.crane(server.overworld(),
					new BlockPos(60, 170, 60), server.getPlayerList().getPlayers().get(0),
					net.minecraft.world.item.ItemStack.EMPTY));
			context.waitTicks(20);
			context.takeScreenshot("06i2_crane_panel");
			context.setScreen(() -> null);
			game.getServer().runOnServer(server -> {
				net.minecraft.server.level.ServerLevel earth = server.overworld();
				var site = hu.kriwdi.intersolarsystem.spaceport.SpaceportState.get(server).site(
						earth.dimension().identifier().toString(), new BlockPos(60, 170, 60));
				org.slf4j.LoggerFactory.getLogger("spaceport-test").info("[SPACEPORT] sections done {}", site.sectionsDone);
				site.sectionsDone = hu.kriwdi.intersolarsystem.spaceport.Section.mothershipSections();
				net.minecraft.server.level.ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				boolean ok = hu.kriwdi.intersolarsystem.spaceport.Mothership.launch(earth, new BlockPos(60, 170, 60), player);
				org.slf4j.LoggerFactory.getLogger("spaceport-test").info("[SPACEPORT] mothership launched {}", ok);
			});
			context.waitTicks(60);
			context.takeScreenshot("06j_mothership_hangar");
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 51 96 -24 facing 62 96 -18");
			context.waitTicks(60);
			context.takeScreenshot("06k_mothership_bridge");
			// The hub's junction where the crew comes aboard: the floor lights and the BRIDGE sign over its spoke.
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 6 97 -20 facing 18 97 -20");
			context.waitTicks(40);
			context.takeScreenshot("06k1_mothership_hub_signs");
			// Graffiti: the drawing panel, then a 2x2 mural (a ringed planet) sprayed on the hub's wall.
			String[] mural = mural();
			context.setScreen(() -> new hu.kriwdi.intersolarsystem.client.ui.GraffitiScreen(
					new hu.kriwdi.intersolarsystem.content.Graffiti.Open(new BlockPos(16, 98, -24), 4, mural[0])));
			context.waitTicks(10);
			context.takeScreenshot("06k1b_graffiti_panel");
			context.setScreen(() -> null);
			game.getServer().runOnServer(server -> {
				var space = server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
				int i = 0;
				for (int dy : new int[] {1, 0}) {
					for (int dz : new int[] {-1, 0}) {
						BlockPos p = new BlockPos(16, 98 + dy, -24 + dz);
						space.setBlock(p, hu.kriwdi.intersolarsystem.content.UrbanBlocks.GRAFFITI.defaultBlockState()
								.setValue(hu.kriwdi.intersolarsystem.content.GraffitiBlock.FACING,
										net.minecraft.core.Direction.WEST), 3);
						if (space.getBlockEntity(p) instanceof hu.kriwdi.intersolarsystem.content.GraffitiBlockEntity g) {
							g.setArt(mural[i]);
						}
						i++;
					}
				}
			});
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 11 98 -24.5 facing 16 98.5 -24.5");
			context.waitTicks(40);
			context.takeScreenshot("06k1c_graffiti_mural");
			// The deck directory and the helm's course panel.
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.spaceport.MothershipServices.directory(
					server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP),
					server.getPlayerList().getPlayers().get(0)));
			context.waitTicks(20);
			context.takeScreenshot("06k2_deck_directory");
			context.setScreen(() -> null);
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.spaceport.Mothership.get(server).helm(
					server.getLevel(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP), new BlockPos(62, 95, -20),
					server.getPlayerList().getPlayers().get(0)));
			context.waitTicks(20);
			context.takeScreenshot("06k3_helm_panel");
			context.setScreen(() -> null);
			context.runOnClient(client -> client.options.renderDistance().set(12));
			// The server sends chunks only within its own view distance: widen it for the far shot.
			game.getServer().runOnServer(server -> server.getPlayerList().setViewDistance(12));
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 88 140 70 facing 5 94 -20");
			// The whole wheel is a long way off: give the far chunks time to load and mesh.
			context.waitTicks(200);
			context.takeScreenshot("06l_mothership_outside");
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 8 96 -20 facing 40 96 -20");
			context.waitTicks(40);
			context.takeScreenshot("06m_mothership_inside");
			// The small ship docked at the side port.
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.spaceport.Mothership.dockShip(
					server.getLevel(ShipDimensions.MOTHERSHIP)));
			BlockPos port = hu.kriwdi.intersolarsystem.spaceport.Mothership.dockingPort();
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a " + (port.getX() + 30) + " "
					+ (port.getY() + 10) + " " + (port.getZ() - 2) + " facing " + port.getX() + " " + (port.getY() + 6)
					+ " " + (port.getZ() - 2));
			context.waitTicks(60);
			context.takeScreenshot("06n_ship_docked_at_mothership");
			// Walking out along the boarding bridge to the hatch.
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a " + port.getX() + " "
					+ port.getY() + " " + (port.getZ() - hu.kriwdi.intersolarsystem.spaceport.Mothership.BRIDGE) + " facing "
					+ port.getX() + " " + (port.getY() + 1) + " " + port.getZ());
			context.waitTicks(30);
			context.takeScreenshot("06n2_boarding_bridge");
			// The research shuttle in its hangar berth, from the hangar console and from inside.
			game.getServer().runOnServer(server -> {
				var hangar = server.getLevel(ShipDimensions.MOTHERSHIP);
				hu.kriwdi.intersolarsystem.spaceport.ResearchShip.ensureConsole(server);
				hu.kriwdi.intersolarsystem.spaceport.ResearchShip.putUp(hangar,
						hu.kriwdi.intersolarsystem.spaceport.ResearchShip.BERTH, java.util.List.of());
			});
			BlockPos berth = hu.kriwdi.intersolarsystem.spaceport.ResearchShip.BERTH;
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a " + (berth.getX() - 2) + " "
					+ (berth.getY() + 2) + " " + (berth.getZ() + 5) + " facing " + (berth.getX() + 8) + " "
					+ (berth.getY() + 2) + " " + berth.getZ());
			context.waitTicks(60);
			context.takeScreenshot("06o_research_shuttle_berth");
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a " + (berth.getX() + 3.5) + " "
					+ (berth.getY() + 1) + " " + (berth.getZ() + 0.5) + " -90 10");
			context.waitTicks(40);
			context.takeScreenshot("06p_research_shuttle_inside");
			// The space crane's four modules close the wheel (placed at once here): the whole wheel, the wing, the dome, the hold.
			game.getServer().runOnServer(server -> {
				var space = server.getLevel(ShipDimensions.MOTHERSHIP);
				hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.ensureConsole(server);
				for (var module : hu.kriwdi.intersolarsystem.spaceport.SpaceCrane.Module.values()) {
					for (var e : hu.kriwdi.intersolarsystem.spaceport.Blueprint.of(module.blueprint())) {
						BlockPos p = hu.kriwdi.intersolarsystem.spaceport.Blueprint.place(
								hu.kriwdi.intersolarsystem.spaceport.Mothership.ORIGIN,
								net.minecraft.world.level.block.Rotation.NONE, e);
						space.getChunk(p.getX() >> 4, p.getZ() >> 4);
						space.setBlock(p, e.state(), 2);
					}
				}
			});
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 95 184 70 facing 5 90 -20");
			context.waitTicks(100);
			context.takeScreenshot("06q_mothership_modules");
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a -40 140 60 facing -60 103 20");
			context.waitTicks(60);
			context.takeScreenshot("06r_mothership_wing_rtg");
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 25 97 18 facing 31 98 26");
			context.waitTicks(40);
			context.takeScreenshot("06s_observation_dome");
			game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a 44 96 -38 facing 56 96 -52");
			context.waitTicks(40);
			context.takeScreenshot("06t_cargo_hold");
			game.getServer().runCommand("gamemode creative @a");

			// The ship's wings (ship classes): each kit's room, from its doorway corner, and the doorway from the ship.
			for (String wing : new String[] {"cargo", "lab", "observation"}) {
				game.getServer().runCommand("iss wing " + wing);
				game.getServer().runCommand("execute in intersolarsystem:ship_interior run tp @a 9.5 65 5.5 facing 15 65 13");
				context.waitTicks(40);
				context.takeScreenshot("06t2_ship_wing_" + wing);
				// The wing's pod on the hull, seen from beside the boarding bridge.
				game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.spaceport.Mothership.dockShip(
						server.getLevel(ShipDimensions.MOTHERSHIP)));
				BlockPos dock = hu.kriwdi.intersolarsystem.spaceport.Mothership.dockingPort();
				game.getServer().runCommand("execute in intersolarsystem:mothership run tp @a " + (dock.getX() + 22) + " "
						+ (dock.getY() + 12) + " " + (dock.getZ() + 18) + " facing " + dock.getX() + " " + (dock.getY() + 8)
						+ " " + (dock.getZ() + 3));
				context.waitTicks(40);
				context.takeScreenshot("06t2_ship_pod_" + wing);
			}
			game.getServer().runCommand("execute in intersolarsystem:ship_interior run tp @a 4.5 65 9.5 facing 12 65.5 10");
			context.waitTicks(30);
			context.takeScreenshot("06t3_ship_wing_doorway");

			// Earth orbit: the ISS, the Earth below, and the night sky.
			game.getServer().runOnServer(server -> OrbitStation.build(server.getLevel(ShipDimensions.ORBIT)));
			game.getServer().runCommand("time set noon");
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 48 140 -66 facing 0 121 -10");
			context.waitTicks(120);
			context.takeScreenshot("07_orbit_iss");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 30 112 -70 -20 70");
			context.waitTicks(20);
			context.takeScreenshot("08_orbit_earth_below");
			game.getServer().runCommand("time set midnight");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 48 140 -66 30 -30");
			context.waitTicks(40);
			context.takeScreenshot("09_orbit_night_sky");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 0 119 -27 0 5");
			game.getServer().runCommand("time set noon");
			context.waitTicks(40);
			context.takeScreenshot("10_iss_inside");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a -6 116 -9 30 80");
			context.waitTicks(20);
			context.takeScreenshot("10b_iss_cupola");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a -40 135 -60 facing -40 126 -16");
			context.waitTicks(30);
			context.takeScreenshot("10c_iss_solar_wings");
			game.getServer().runCommand("gamemode creative @a");

			// The space suit, seen from the front.
			game.getServer().runCommand("item replace entity @a armor.head with intersolarsystem:space_helmet");
			game.getServer().runCommand("item replace entity @a armor.chest with intersolarsystem:space_suit");
			game.getServer().runCommand("item replace entity @a armor.legs with intersolarsystem:space_pants");
			game.getServer().runCommand("item replace entity @a armor.feet with intersolarsystem:space_boots");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 0 119 -17 0 10");
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(30);
			context.takeScreenshot("11_space_suit");
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			// The helmet display in survival, then a punctured suit, then an empty tank (hypoxia), then no helmet
			// (decompression).
			game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
			game.getServer().runCommand("effect give @a minecraft:resistance infinite 4 true");
			context.waitTicks(30);
			context.takeScreenshot("11b_helmet_hud");
			game.getServer().runCommand("item replace entity @a armor.chest with intersolarsystem:space_suit[custom_data={leak:1b}]");
			context.waitTicks(30);
			context.takeScreenshot("11c_suit_leak");
			game.getServer().runCommand("item replace entity @a armor.chest with intersolarsystem:space_suit[damage=592]");
			context.waitTicks(200);
			context.takeScreenshot("11d_hypoxia");
			game.getServer().runCommand("item replace entity @a armor.head with minecraft:air");
			game.getServer().runCommand("item replace entity @a armor.chest with intersolarsystem:space_suit");
			context.waitTicks(60);
			context.takeScreenshot("11e_decompression");
			game.getServer().runCommand("effect clear @a");
			game.getServer().runCommand("gamemode creative @a");
			game.getServer().runCommand("item replace entity @a armor.head with intersolarsystem:space_helmet");
			game.getServer().runCommand("item replace entity @a armor.chest with intersolarsystem:space_suit");

			// The wreck field round the ISS, the HALCYON lab inside, then a tethered spacewalk with the manoeuvring
			// unit and a debris stream passing.
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.space.SpaceSites.ensureOrbit(
					server.getLevel(ShipDimensions.ORBIT)));
			game.getServer().runCommand("time set 6000");
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 62 132 -4 -110 8");
			context.waitTicks(100);
			context.takeScreenshot("11f_orbit_wreck_field");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 110 128 -30 -90 10");
			context.waitTicks(40);
			context.takeScreenshot("11g_halcyon_inside");
			game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
			game.getServer().runCommand("effect give @a minecraft:resistance infinite 4 true");
			game.getServer().runCommand("give @a intersolarsystem:mmu_pack");
			game.getServer().runCommand("give @a intersolarsystem:safety_tether");
			game.getServer().runCommand("execute in intersolarsystem:orbit run tp @a 70 126 2 200 15");
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.space.OrbitalEva.testClip(
					server.getPlayerList().getPlayers().get(0), new BlockPos(75, 124, -10)));
			context.waitTicks(40);
			context.takeScreenshot("11h_eva_tether");
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.space.OrbitalEva.startStreamNow(
					server.getLevel(ShipDimensions.ORBIT)));
			context.waitTicks(40);
			context.takeScreenshot("11i_debris_stream");
			game.getServer().runCommand("effect clear @a");
			game.getServer().runCommand("gamemode creative @a");

			// The Moon: Apollo 11, Tranquility Base, the landscape and the Earth in the sky (lunar noon, then night).
			game.getServer().runOnServer(server -> MoonSites.ensureBuilt(server.getLevel(ShipDimensions.MOON)));
			game.getServer().runCommand("time set 17700");
			game.getServer().runCommand("effect clear @a minecraft:night_vision"); // real lunar lighting
			MoonSites.Apollo a11 = MoonSites.APOLLO.get(0);
			int y = surfaceY(game, a11.x(), a11.z());
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (a11.x() + 7) + " " + (y + 2)
					+ " " + (a11.z() + 6) + " 135 20");
			context.waitTicks(160);
			context.takeScreenshot("12_moon_apollo11");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (MoonSites.BASE[0] - 16) + " "
					+ (surfaceY(game, MoonSites.BASE[0] - 16, MoonSites.BASE[1] - 14) + 6) + " " + (MoonSites.BASE[1] - 14) + " -45 25");
			context.waitTicks(80);
			context.takeScreenshot("13_moon_tranquility_base");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + a11.x() + " " + (y + 18) + " "
					+ (a11.z() - 30) + " 0 25");
			context.waitTicks(120);
			context.takeScreenshot("14_moon_landscape");
			for (int yaw : new int[] {0, 90, 180, 270}) {
				game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + a11.x() + " " + (y + 4) + " "
						+ a11.z() + " " + yaw + " -45");
				context.waitTicks(20);
				context.takeScreenshot("15_moon_sky_yaw" + yaw);
			}
			game.getServer().runCommand("time set 53100");
			context.waitTicks(40);
			context.takeScreenshot("16_moon_night_sky");
			// The Ark-1 colony at Shackleton and a historic mission (Lunokhod 1).
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("time set 17700");
			int arkZ = (int) Math.round(89.2 * MoonSites.BLOCKS_PER_DEGREE);
			BlockPos arkAt = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get("moon/ark1_colony");
			int arkY = arkAt != null ? arkAt.getY() : surfaceY(game, 0, arkZ);
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a 70 " + (arkY + 40) + " " + (arkZ - 70)
					+ " 45 28");
			context.waitTicks(200);
			context.takeScreenshot("17_moon_ark1_colony");
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a 0 " + (arkY + 9) + " " + (arkZ - 12)
					+ " 180 10");
			context.waitTicks(60);
			context.takeScreenshot("17b_moon_ark1_bridge");
			int lx = (int) Math.round(-35.0 * MoonSites.BLOCKS_PER_DEGREE);
			int lz = (int) Math.round(-38.28 * MoonSites.BLOCKS_PER_DEGREE);
			int ly = surfaceY(game, lx, lz);
			game.getServer().runCommand("execute in intersolarsystem:moon run tp @a " + (lx + 12) + " " + (ly + 7) + " "
					+ (lz + 14) + " 140 25");
			context.waitTicks(120);
			context.takeScreenshot("17c_moon_lunokhod1");

			// Mars: the landing plain at noon, the Ark-2 colony and its dig, Curiosity on Mount Sharp, the night sky.
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.space.MarsSites.ensureBuilt(
					server.getLevel(ShipDimensions.MARS)));
			game.getServer().runCommand("time set 6000");
			int[] mz = hu.kriwdi.intersolarsystem.space.MarsSites.LANDING_ZONE;
			int my = game.getServer().computeOnServer(server -> MoonSites.surface(server.getLevel(ShipDimensions.MARS),
					mz[0], mz[1]).getY());
			game.getServer().runCommand("execute in intersolarsystem:mars run tp @a " + mz[0] + " " + (my + 3) + " "
					+ mz[1] + " 180 5");
			context.waitTicks(160);
			context.takeScreenshot("18_mars_landing_plain");
			BlockPos ark2 = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get("mars/ark2_colony");
			if (ark2 != null) {
				game.getServer().runCommand("execute in intersolarsystem:mars run tp @a " + (ark2.getX() + 50) + " "
						+ (ark2.getY() + 34) + " " + (ark2.getZ() + 50) + " 135 30");
				context.waitTicks(160);
				context.takeScreenshot("18b_mars_ark2_colony");
				game.getServer().runCommand("execute in intersolarsystem:mars run tp @a " + (ark2.getX() + 4) + " "
						+ (ark2.getY() + 2) + " " + (ark2.getZ() - 36) + " 180 40");
				context.waitTicks(60);
				context.takeScreenshot("18c_mars_dig");
			}
			BlockPos cur = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get("mars/curiosity");
			if (cur != null) {
				game.getServer().runCommand("execute in intersolarsystem:mars run tp @a " + (cur.getX() - 9) + " "
						+ (cur.getY() + 5) + " " + (cur.getZ() + 8) + " -135 20");
				context.waitTicks(120);
				context.takeScreenshot("18d_mars_curiosity");
			}
			game.getServer().runCommand("time set 18000");
			game.getServer().runCommand("execute in intersolarsystem:mars run tp @a " + mz[0] + " " + (my + 3) + " "
					+ mz[1] + " 0 -50");
			context.waitTicks(40);
			context.takeScreenshot("18e_mars_night_sky");

			// The worlds beyond Mars: each arrival site from above, then one view at eye level.
			game.getServer().runCommand("time set 6000");
			int shot = 0;
			for (var w : hu.kriwdi.intersolarsystem.space.Worlds.ALL) {
				game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(
						server.getLevel(w.dimension()), w));
				int wy = game.getServer().computeOnServer(server -> MoonSites.surface(server.getLevel(w.dimension()),
						w.landX(), w.landZ()).getY());
				String dim = w.dimension().identifier().toString();
				String tag = String.format("%02d", shot++); // ASCII: past z a char name breaks on a non-UTF-8 file system
				game.getServer().runCommand("execute in " + dim + " run tp @a " + (w.landX() + 38) + " " + (wy + 26)
						+ " " + (w.landZ() + 38) + " 135 28");
				context.waitTicks(160);
				context.takeScreenshot("19" + tag + "_" + w.body() + "_site");
				game.getServer().runCommand("execute in " + dim + " run tp @a " + (w.landX() + 12) + " " + (wy + 2)
						+ " " + (w.landZ() + 6) + " 120 -5");
				context.waitTicks(60);
				context.takeScreenshot("19" + tag + "_" + w.body() + "_eye");
			}
			// The giants' weather: over the decks away from the aerostat (bands, ovals, thunderheads), then inside the
			// middle deck among the towers.
			for (String giant : new String[] {"jupiter", "saturn", "uranus", "neptune"}) {
				String in = "execute in intersolarsystem:" + giant + " run tp @a ";
				game.getServer().runCommand(in + "700 260 700 135 30");
				context.waitTicks(200);
				context.takeScreenshot("19g_" + giant + "_weather_above");
				game.getServer().runCommand(in + "900 150 900 45 -8");
				context.waitTicks(120);
				context.takeScreenshot("19g_" + giant + "_weather_inside");
			}
			// Jupiter between the decks (cumulus heaps, fall streaks) and down in the murk under the water clouds.
			game.getServer().runCommand("execute in intersolarsystem:jupiter run tp @a 1300 180 1300 30 6");
			context.waitTicks(160);
			context.takeScreenshot("19g_jupiter_between_decks");
			game.getServer().runCommand("execute in intersolarsystem:jupiter run tp @a 1500 46 1500 -60 -4");
			context.waitTicks(120);
			context.takeScreenshot("19g_jupiter_deep");
			// Charon hanging still in Pluto's sky, and Pluto in Charon's.
			for (var w : java.util.List.of(hu.kriwdi.intersolarsystem.space.Worlds.PLUTO,
					hu.kriwdi.intersolarsystem.space.Worlds.CHARON)) {
				int wy = game.getServer().computeOnServer(server -> MoonSites.surface(server.getLevel(w.dimension()),
						w.landX(), w.landZ()).getY());
				game.getServer().runCommand("execute in " + w.dimension().identifier() + " run tp @a " + w.landX() + " "
						+ (wy + 3) + " " + (w.landZ() + 20) + " 0 -55");
				context.waitTicks(60);
				context.takeScreenshot("19z_" + w.body() + "_sky_south");
				game.getServer().runCommand("execute in " + w.dimension().identifier() + " run tp @a " + w.landX() + " "
						+ (wy + 3) + " " + (w.landZ() + 20) + " 180 -55");
				context.waitTicks(20);
				context.takeScreenshot("19z_" + w.body() + "_sky_north");
			}
			// Redwell on Proxima b: from above the south gate, from the bell tower, a street, the temple nave, the market
			// well, and the Seed Sower's hull out in the meadows.
			BlockPos city = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get(
					hu.kriwdi.intersolarsystem.space.ProximaCity.CITY);
			if (city != null) {
				String pb = "execute in intersolarsystem:proxima_b run tp @a ";
				// By day: the long red-dwarf afternoon, not the violet night.
				game.getServer().runCommand("time set 6000");
				game.getServer().runCommand(pb + city.getX() + " " + (city.getY() + 80) + " " + (city.getZ() + 190)
						+ " facing " + city.getX() + " " + city.getY() + " " + (city.getZ() - 10));
				context.waitTicks(240);
				context.takeScreenshot("19y_redwell_aerial");
				game.getServer().runCommand(pb + city.getX() + " " + (city.getY() + 39) + " " + (city.getZ() - 37)
						+ " facing " + (city.getX() + 40) + " " + city.getY() + " " + (city.getZ() + 30));
				context.waitTicks(100);
				context.takeScreenshot("19y_redwell_from_tower");
				game.getServer().runCommand(pb + (city.getX() - 30) + " " + (city.getY() + 2) + " " + (city.getZ() + 40)
						+ " facing " + (city.getX() - 30) + " " + (city.getY() + 3) + " " + (city.getZ() + 80));
				context.waitTicks(60);
				context.takeScreenshot("19y_redwell_street");
				game.getServer().runCommand(pb + city.getX() + " " + (city.getY() + 3) + " " + (city.getZ() - 46)
						+ " facing " + city.getX() + " " + (city.getY() + 4) + " " + (city.getZ() - 98));
				context.waitTicks(40);
				context.takeScreenshot("19y_redwell_temple");
				// From above the stalls' canopies, looking down on the market square and its well.
				game.getServer().runCommand(pb + (city.getX() + 38) + " " + (city.getY() + 14) + " " + (city.getZ() + 22)
						+ " facing " + (city.getX() + 58) + " " + city.getY() + " " + city.getZ());
				context.waitTicks(40);
				context.takeScreenshot("19y_redwell_market");
				BlockPos hull = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get("proxima_b/sower_hull");
				if (hull != null) {
					game.getServer().runCommand(pb + (hull.getX() + 30) + " " + (hull.getY() + 20) + " "
							+ (hull.getZ() + 40) + " facing " + hull.getX() + " " + hull.getY() + " " + hull.getZ());
					context.waitTicks(100);
					context.takeScreenshot("19y_sower_hull");
				}
				game.getServer().runCommand("time set 1000");
				game.getServer().runCommand(pb + city.getX() + " " + (city.getY() + 2) + " " + city.getZ() + " -90 -15");
				context.waitTicks(40);
				context.takeScreenshot("19y_proxima_sunrise");
				game.getServer().runCommand("time set 6000");
			}
			// The Vael: the flare harvester on Proxima d, the listening array on Proxima c, and the Halo station round
			// Umbra (from above, the market, a suite, the garden dome, and the black hole from the observatory).
			String[][] vael = {{"proxima_d", hu.kriwdi.intersolarsystem.vael.UmbraStation.HARVESTER, "19v_vael_harvester"},
					{"proxima_c", hu.kriwdi.intersolarsystem.vael.UmbraStation.ARRAY, "19v_vael_array"}};
			for (String[] v : vael) {
				BlockPos at = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get(v[1]);
				if (at != null) {
					game.getServer().runCommand("execute in intersolarsystem:" + v[0] + " run tp @a " + (at.getX() + 10)
							+ " " + (at.getY() + 14) + " " + (at.getZ() + 40) + " facing " + at.getX() + " "
							+ (at.getY() + 12) + " " + (at.getZ() - 10));
					context.waitTicks(160);
					context.takeScreenshot(v[2]);
				}
			}
			BlockPos halo = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get(
					hu.kriwdi.intersolarsystem.vael.UmbraStation.STATION);
			if (halo != null) {
				String um = "execute in intersolarsystem:umbra run tp @a ";
				int hx = halo.getX(), hy = halo.getY(), hz = halo.getZ();
				game.getServer().runCommand(um + (hx + 60) + " " + (hy + 95) + " " + (hz + 210) + " facing " + hx + " "
						+ (hy + 10) + " " + (hz - 60));
				context.waitTicks(200);
				context.takeScreenshot("19v_halo_aerial");
				game.getServer().runCommand(um + (hx + 22) + " " + (hy + 2) + " " + hz + " facing " + (hx + 60) + " "
						+ (hy + 2) + " " + hz);
				context.waitTicks(60);
				context.takeScreenshot("19v_halo_market");
				game.getServer().runCommand(um + (hx - 27) + " " + (hy + 2) + " " + (hz + 47) + " facing " + (hx - 27) + " "
						+ (hy + 2) + " " + (hz + 55));
				context.waitTicks(40);
				context.takeScreenshot("19v_halo_suite");
				game.getServer().runCommand(um + (hx - 34) + " " + (hy + 3) + " " + hz + " facing " + (hx - 50) + " "
						+ (hy + 2) + " " + hz);
				context.waitTicks(40);
				context.takeScreenshot("19v_halo_garden");
				// A tower, the boom and the collector ring from the deck's north-east.
				game.getServer().runCommand(um + (hx + 50) + " " + (hy + 12) + " " + (hz - 100) + " facing " + hx + " "
						+ (hy + 30) + " " + (hz - 200));
				context.waitTicks(100);
				context.takeScreenshot("19v_halo_collector");
				// On the collector's platform, looking north and up at the black hole through the ring.
				game.getServer().runCommand(um + hx + " " + (hy + 2) + " " + (hz - 205) + " 180 -30");
				context.waitTicks(60);
				context.takeScreenshot("19v_umbra_black_hole");
				// The Vael city round the station: from high over its south-east, then down on an avenue under the maglev.
				game.getServer().runCommand(um + (hx + 260) + " " + (hy + 70) + " " + (hz + 330) + " facing " + (hx + 200)
						+ " " + (hy + 20) + " " + (hz + 200));
				context.waitTicks(260);
				context.takeScreenshot("19v_umbra_city_aerial");
				game.getServer().runCommand(um + (hx + 200) + " " + (hy + 4) + " " + (hz + 263) + " facing " + (hx + 300)
						+ " " + (hy + 20) + " " + (hz + 263));
				context.waitTicks(140);
				context.takeScreenshot("19v_umbra_city_street");
				// Talking with a Vael as a Visitor: the greeting half in glyphs, half understood; then the primer.
				game.getServer().runCommand("gamemode survival @a"); // Survival only for the HUD and panels: never a death that would freeze every shot after it.
			game.getServer().runCommand("effect give @a minecraft:resistance 300 4 true");
				game.getServer().runCommand(um + (hx + 24.5) + " " + (hy + 1) + " " + (hz + 0.5) + " 90 5");
				context.waitTicks(40);
				game.getServer().runOnServer(server -> {
					var umbra = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.UMBRA.dimension());
					var p = server.getPlayerList().getPlayers().get(0);
					hu.kriwdi.intersolarsystem.vael.VaelStanding.forget(p);
					hu.kriwdi.intersolarsystem.vael.VaelStanding.set(p, 34);
					for (int i = 0; i < 5; i++) {
						hu.kriwdi.intersolarsystem.vael.VaelTongue.say(p, "ambient." + i, true);
						hu.kriwdi.intersolarsystem.vael.VaelTongue.say(p, "role.artificer", true);
					}
					var v = hu.kriwdi.intersolarsystem.creature.Creatures.VAEL.create(umbra,
							net.minecraft.world.entity.EntitySpawnReason.COMMAND);
					v.snapTo(hx + 22.5, hy + 1, hz + 0.5, -90.0F, 0.0F);
					v.setRole(1);
					v.setNoAi(true);
					umbra.addFreshEntity(v);
					hu.kriwdi.intersolarsystem.vael.VaelPanels.main(v, p);
				});
				context.waitTicks(30);
				context.takeScreenshot("19v_vael_panel");
				game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.vael.VaelPanels.primer(
						server.getPlayerList().getPlayers().get(0)));
				context.waitTicks(20);
				context.takeScreenshot("19v_vael_primer");
				context.setScreen(() -> null);
				game.getServer().runCommand("kill @e[type=intersolarsystem:vael,x=" + (hx + 22) + ",y=" + hy + ",z=" + hz
						+ ",distance=..3]");
				// A shuttle wreck past the rim with its trail of debris, the Tessaral further out, a Kin's penthouse.
				int[][] wrecks = game.getServer().computeOnServer(server -> {
					var umbra = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.UMBRA.dimension());
					int[][] out = new int[3][];
					for (int k = 0; k < 2; k++) {
						int i = k == 0 ? 0 : hu.kriwdi.intersolarsystem.vael.VaelWrecks.TESSARAL;
						hu.kriwdi.intersolarsystem.vael.VaelWrecks.ensure(umbra, i);
						var s = hu.kriwdi.intersolarsystem.vael.VaelWrecks.site(umbra, i);
						out[k] = new int[] {s.centre().getX(), s.centre().getY(), s.centre().getZ()};
					}
					var t = hu.kriwdi.intersolarsystem.vael.VaelPenthouse.grant(umbra,
							server.getPlayerList().getPlayers().get(0));
					out[2] = new int[] {t.x(), t.roof(), t.z()};
					return out;
				});
				game.getServer().runCommand("gamemode spectator @a");
				for (int k = 0; k < 2; k++) {
					int[] w = wrecks[k];
					double d = Math.hypot(w[0], w[2]);
					double ux = w[0] / d, uz = w[2] / d;
					int back = k == 0 ? 26 : 44;
					game.getServer().runCommand(um + Math.round(w[0] - ux * back - uz * 8) + " " + (w[1] + (k == 0 ? 9 : 14))
							+ " " + Math.round(w[2] - uz * back + ux * 8) + " facing " + w[0] + " " + w[1] + " " + w[2]);
					context.waitTicks(160);
					context.takeScreenshot(k == 0 ? "19v_vael_wreck" : "19v_tessaral");
				}
				int[] ph = wrecks[2];
				game.getServer().runCommand(um + (ph[0] + 11) + " " + (ph[1] + 9) + " " + (ph[2] + 11) + " facing " + ph[0]
						+ " " + (ph[1] + 1) + " " + ph[2]);
				context.waitTicks(120);
				context.takeScreenshot("19v_kin_penthouse");
				game.getServer().runCommand(um + (ph[0] + 1.5) + " " + ph[1] + " " + (ph[2] + 2.5) + " facing " + (ph[0] - 4)
						+ " " + (ph[1] + 1) + " " + (ph[2] - 3));
				context.waitTicks(60);
				context.takeScreenshot("19v_penthouse_inside");
				game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.vael.VaelStanding.forget(
						server.getPlayerList().getPlayers().get(0)));
			}
			BlockPos foot = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get("venus/venera13");
			if (foot != null) {
				game.getServer().runCommand("execute in intersolarsystem:venus run tp @a " + (foot.getX() + 7) + " "
						+ (foot.getY() + 4) + " " + (foot.getZ() + 7) + " 135 20");
				context.waitTicks(120);
				context.takeScreenshot("19h_venus_surface_venera13");
			}

			// The dead Earth: every biome and the main structures, at noon.
			game.getServer().runCommand("time set 6000");
			game.getServer().runCommand("effect give @a minecraft:night_vision infinite 0 true");
			// Spectators fly: the camera stays where it is put instead of falling to the ground.
			game.getServer().runCommand("gamemode spectator @a");
			context.runOnClient(client -> client.options.renderDistance().set(10));
			game.getServer().runCommand("item replace entity @a armor.head with minecraft:air");
			for (var biome : hu.kriwdi.intersolarsystem.worldgen.DeadEarth.ALL) {
				BlockPos at = game.getServer().computeOnServer(server -> {
					ServerLevel earth = server.overworld();
					var hit = earth.findClosestBiome3d(h -> h.is(biome), BlockPos.ZERO, 4000, 32, 64);
					if (hit == null) {
						return null;
					}
					// Step 40 blocks further in, away from the biome's edge nearest to the origin.
					BlockPos p = hit.getFirst();
					double len = Math.max(1.0, Math.sqrt((double) p.getX() * p.getX() + (double) p.getZ() * p.getZ()));
					int x = p.getX() + (int) Math.round(p.getX() / len * 40);
					int z = p.getZ() + (int) Math.round(p.getZ() / len * 40);
					return MoonSites.surface(earth, x, z);
				});
				if (at == null) {
					continue;
				}
				game.getServer().runCommand("execute in minecraft:overworld run tp @a " + at.getX() + " " + (at.getY() + 16)
						+ " " + at.getZ() + " -45 30");
				context.waitTicks(160);
				context.takeScreenshot("20_earth_" + biome.identifier().getPath());
			}
			for (String name : new String[] {"dead_city", "space_center", "hospital", "seed_bank", "colony_overgrown",
					"oil_pumpjack", "dry_shipwreck", "oasis_refuge", "terraformer", "farmhouse", "radio_tower", "airport", "barracks",
					"verdant_lab", "bunker_network", "karman_spaceport", "survivor_camp"}) {
				BlockPos at = game.getServer().computeOnServer(server -> {
					ServerLevel earth = server.overworld();
					var structure = server.registryAccess().lookupOrThrow(Registries.STRUCTURE)
							.getOrThrow(ResourceKey.create(Registries.STRUCTURE, ModIds.id(name)));
					BlockPos found = earth.findNearestMapStructure(HolderSet.direct(structure), BlockPos.ZERO, 120, false);
					return found == null ? null : MoonSites.surface(earth, found.getX() - 14, found.getZ() - 14);
				});
				if (at == null) {
					continue;
				}
				game.getServer().runCommand("execute in minecraft:overworld run tp @a " + at.getX() + " " + (at.getY() + 18)
						+ " " + at.getZ() + " -45 32");
				context.waitTicks(160);
				context.takeScreenshot("30_structure_" + name);
				if (name.equals("dead_city") || name.equals("airport") || name.equals("hospital") || name.equals("verdant_lab") || name.equals("karman_spaceport") || name.equals("survivor_camp")) {
					// The big ones also from high above, looking both ways.
					game.getServer().runCommand("execute in minecraft:overworld run tp @a " + (at.getX() - 30) + " "
							+ (at.getY() + 70) + " " + (at.getZ() - 30) + " -45 40");
					context.waitTicks(200);
					context.takeScreenshot("31_aerial_" + name + "_a");
					game.getServer().runCommand("execute in minecraft:overworld run tp @a " + (at.getX() + 90) + " "
							+ (at.getY() + 70) + " " + (at.getZ() + 90) + " 135 40");
					context.waitTicks(200);
					context.takeScreenshot("31_aerial_" + name + "_b");
					game.getServer().runCommand("execute in minecraft:overworld run tp @a " + (at.getX() + 14) + " "
							+ (at.getY() + 150) + " " + (at.getZ() + 14) + " 0 90");
					context.waitTicks(200);
					context.takeScreenshot("31_aerial_" + name + "_top");
				}
			}
		}
	}

	/**
	 * The reworked ruins placed side by side high above the ground (no terrain in the way), each shot from outside and
	 * from one room inside. Rows: template, camera inside (template coordinates), yaw.
	 */
	private static final Object[][] SHOWCASE = {
		{"bunker_small", 7, 3, 10, -45}, {"bunker_large", 2, 9, 8, -135}, {"farmhouse", 12, 3, 15, 90},
		{"radio_tower", 29, 3, 22, 45}, {"barracks", 16, 3, 14, 90}, {"oil_pumpjack", 5, 3, 18, 90},
		{"solar_farm", 49, 3, 25, -45}, {"space_center", 11, 7, 26, 0}, {"research_lab", 7, 3, 21, -45},
		{"research_station", 13, 6, 8, -90}, {"seed_bank", 27, 3, 62, 0}, {"terraformer", 16, 3, 36, -45},
		{"dam", 44, 4, 22, 0}, {"cargo_capsule", 16, 4, 8, 90}, {"crashed_satellite", 28, 6, 15, 135},
		{"rocket_stage", 29, 9, 14, 90}, {"drone_site", 20, 2, 12, -90}, {"colony_overgrown", 25, 3, 25, -45},
		{"colony_frozen", 25, 3, 25, -45}, {"dry_shipwreck", 47, 25, 12, 90}, {"whale_skeleton", 22, 4, 14, 180},
	};

	static void showcase(TestSingleplayerContext game, ClientGameTestContext context) {
		game.getServer().runCommand("time set noon");
		game.getServer().runCommand("gamemode spectator @a");
		for (int i = 0; i < SHOWCASE.length; i++) {
			Object[] row = SHOWCASE[i];
			String name = (String) row[0];
			int x0 = 3000 + i * 130;
			int z0 = 3000;
			game.getServer().runCommand("forceload add " + x0 + " " + z0 + " " + (x0 + 110) + " " + (z0 + 85));
			game.getServer().runCommand("place template intersolarsystem:" + name + " " + x0 + " 200 " + z0);
			game.getServer().runCommand("execute in minecraft:overworld run tp @a " + (x0 - 14) + " 222 " + (z0 - 14)
					+ " -45 30");
			context.waitTicks(120);
			context.takeScreenshot("32_show_" + name + "_out");
			game.getServer().runCommand("execute in minecraft:overworld run tp @a " + (x0 + (int) row[1]) + " "
					+ (200 + (int) row[2]) + " " + (z0 + (int) row[3]) + " " + row[4] + " 15");
			context.waitTicks(60);
			context.takeScreenshot("32_show_" + name + "_in");
			game.getServer().runCommand("forceload remove " + x0 + " " + z0 + " " + (x0 + 110) + " " + (z0 + 85));
		}
	}

	/** The objective list as the server would send it, with {@code done} finished (the last one just now). */
	private static hu.kriwdi.intersolarsystem.progress.ObjectivesPayload fakeProgress(java.util.Set<String> done) {
		var out = new java.util.ArrayList<hu.kriwdi.intersolarsystem.progress.ObjectivesPayload.Entry>();
		for (var e : hu.kriwdi.intersolarsystem.client.progress.ClientObjectives.all()) {
			int state = done.contains(e.id()) ? 2 : e.track() == 0 ? 1 : 0;
			out.add(new hu.kriwdi.intersolarsystem.progress.ObjectivesPayload.Entry(e.id(), e.track(), e.chapter(), state,
					state == 2 ? e.goal() : 0, e.goal()));
		}
		return new hu.kriwdi.intersolarsystem.progress.ObjectivesPayload(out, false);
	}

	/** Surface height of a Moon column. Level#getHeight does not load chunks (it returns the world bottom), so load first. */
	private static int surfaceY(TestSingleplayerContext game, int x, int z) {
		return game.getServer().computeOnServer(server -> {
			return MoonSites.surface(server.getLevel(ShipDimensions.MOON), x, z).getY();
		});
	}

	/** A ringed planet on stars, 64 pixels square, cut into four 32-pixel pictures (top left, top right, ...). */
	private static String[] mural() {
		int n = 64;
		int[] px = new int[n * n];
		java.util.Random r = new java.util.Random(7);
		for (int y = 0; y < n; y++) {
			for (int x = 0; x < n; x++) {
				double dx = x - 32;
				double dy = y - 33;
				double d = Math.hypot(dx, dy);
				double ring = Math.hypot(dx / 28.0, (dy + dx * 0.25) / 7.0);
				int c = r.nextInt(40) == 0 ? 7 : 4;
				boolean front = dy + dx * 0.25 > 0;
				if (d < 17) {
					c = ((int) (dy + 17) / 4) % 2 == 0 ? 11 : 12;
					if (d > 15) {
						c = 10;
					}
				}
				if (ring > 0.85 && ring < 1.05 && (front || d >= 17)) {
					c = ring < 0.95 ? 6 : 7;
				}
				px[y * n + x] = c;
			}
		}
		String[] out = new String[4];
		for (int q = 0; q < 4; q++) {
			StringBuilder sb = new StringBuilder();
			for (int y = 0; y < 32; y++) {
				for (int x = 0; x < 32; x++) {
					sb.append(Character.forDigit(px[(y + (q / 2) * 32) * n + x + (q % 2) * 32], 16));
				}
			}
			out[q] = sb.toString();
		}
		return out;
	}

	private static void minigames(ClientGameTestContext context) {
		Object[][] games = {
				{"40_flyby", "flyby", java.util.List.of(1, 1)},
				{"41_spectrum", "spectrum", java.util.List.of(
						hu.kriwdi.intersolarsystem.science.SpectrumRules.composition("singing_crystal_shard"), 1, 90, 0)},
				{"42_crystal", "crystal", java.util.List.of(1)},
				{"43_telescope", "telescope", java.util.List.of(0)},
				{"44_coronagraph", "telescope", java.util.List.of(1)},
				{"49_vent_drone", "vent_drone", java.util.List.of(2, 6)},
				{"50_treadmill", "workout", java.util.List.of(0, 1)},
				{"51_rig", "workout", java.util.List.of(1, 0)},
				{"52_orbit_courier", "arcade_orbit_courier", java.util.List.of(1240)},
				{"53_wreck_runner", "arcade_wreck_runner", java.util.List.of(860)},
				{"54_hull_patcher", "arcade_hull_patcher", java.util.List.of(410)}};
		for (Object[] gm : games) {
			@SuppressWarnings("unchecked")
			var open = new hu.kriwdi.intersolarsystem.core.Minigames.Open((String) gm[1], 0, 42L,
					(java.util.List<Integer>) gm[2]);
			context.setScreen(() -> switch (open.kind()) {
				case "flyby" -> new hu.kriwdi.intersolarsystem.client.game.FlybyScreen(open);
				case "spectrum" -> new hu.kriwdi.intersolarsystem.client.game.SpectrumScreen(open);
				case "crystal" -> new hu.kriwdi.intersolarsystem.client.game.CrystalScreen(open);
				case "vent_drone" -> new hu.kriwdi.intersolarsystem.client.game.VentDroneScreen(open);
				case "workout" -> new hu.kriwdi.intersolarsystem.client.game.WorkoutScreen(open);
				case "arcade_orbit_courier" -> new hu.kriwdi.intersolarsystem.client.game.OrbitCourierScreen(open);
				case "arcade_wreck_runner" -> new hu.kriwdi.intersolarsystem.client.game.WreckRunnerScreen(open);
				case "arcade_hull_patcher" -> new hu.kriwdi.intersolarsystem.client.game.HullPatcherScreen(open);
				default -> new hu.kriwdi.intersolarsystem.client.game.TelescopeScreen(open);
			});
			// The spectrum with two elements switched on; the crystal part-grown; the telescope on its plates.
			context.waitTicks(open.kind().equals("crystal") ? 220 : open.kind().equals("workout") ? 75
					: open.kind().startsWith("arcade") ? 40 : 10);
			if (open.kind().equals("spectrum")) {
				context.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_8);
				context.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_5);
				context.waitTicks(5);
			}
			if (open.kind().equals("telescope")) {
				context.takeScreenshot(gm[0] + "_aim");
				context.runOnClient(mc -> {
					if (hu.kriwdi.intersolarsystem.client.game.GameScreen.current
							instanceof hu.kriwdi.intersolarsystem.client.game.TelescopeScreen t) {
						t.skipToBlinkForTest();
					}
				});
				context.waitTicks(14);
			}
			if (open.kind().equals("vent_drone")) {
				context.takeScreenshot(gm[0] + "_duct");
				context.runOnClient(mc -> {
					if (hu.kriwdi.intersolarsystem.client.game.GameScreen.current
							instanceof hu.kriwdi.intersolarsystem.client.game.VentDroneScreen v) {
						v.faceCrawlerForTest();
					}
				});
				context.waitTicks(2);
			}
			context.takeScreenshot((String) gm[0]);
		}
		context.setScreen(() -> null);
	}

	/** Helios, Rime and Hollow: their sites from outside, and Hollow's caverns. */
	/** This round's new screens: popups instead of chat lines, and the notification log. */
	/**
	 * ISS_GALLERY=1: clean shots for the mod's page, at 1920 x 1080 with the HUD hidden (F1); screens still draw.
	 * Run under an X screen at least that big.
	 */
	static void gallery(ClientGameTestContext context) {
		if (System.getenv("ISS_GALLERY") != null) {
			context.getInput().resizeWindow(1920, 1080);
			context.runOnClient(client -> {
				if (!client.gui.hud.isHidden()) {
					client.gui.hud.toggle();
				}
			});
			context.waitTicks(5);
		}
	}

	private static void fresh(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 0 120 0 facing 30 110 30");
		context.waitTicks(20);
		game.getServer().runCommand("tellraw @a {\"translate\":\"message.intersolarsystem.landed.europa\",\"with\":[\"412\",\"-88\"]}");
		context.waitTicks(6);
		game.getServer().runCommand("tellraw @a {\"translate\":\"message.intersolarsystem.hazard.radiation\",\"color\":\"gold\"}");
		context.waitTicks(6);
		game.getServer().runCommand("tellraw @a {\"translate\":\"message.intersolarsystem.engine.not_landed\",\"color\":\"red\"}");
		game.getServer().runCommand("tellraw @a {\"translate\":\"message.intersolarsystem.engine.not_landed\",\"color\":\"red\"}");
		context.waitTicks(10);
		context.takeScreenshot("59_popups");
		context.setScreen(hu.kriwdi.intersolarsystem.client.hud.NotificationLogScreen::new);
		context.waitTicks(10);
		context.takeScreenshot("59b_notification_log");
		context.setScreen(() -> null);
		context.waitTicks(5);
	}

	/** The giants on a platform in the sky: the new Deep Choir and the Solar System's five. */
	private static void giants(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runCommand("gamemode spectator @a");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 60 236 -30 facing 60 232 0");
		context.waitTicks(60);
		game.getServer().runCommand("fill 20 229 -20 100 229 30 minecraft:polished_deepslate");
		game.getServer().runCommand("fill 70 229 -4 80 229 6 intersolarsystem:tholin_sand");
		String frozen = "NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b";
		game.getServer().runCommand("summon intersolarsystem:deep_choir 36 233 4 {" + frozen + ",Rotation:[90f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:sky_whale 58 236 14 {" + frozen + ",Rotation:[60f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:sulfur_colossus 88 230 6 {" + frozen + ",Rotation:[200f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:dune_trap 75.5 228.4 0.5 {" + frozen + ",Rotation:[180f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:acid_swarm 52 233 -6 {" + frozen + "}");
		for (int i = 0; i < 4; i++) {
			game.getServer().runCommand("summon intersolarsystem:ice_medusa " + (64 + i * 1.6) + " " + (231 + (i % 2))
					+ " -10 {" + frozen + "}");
		}
		context.waitTicks(40);
		context.takeScreenshot("60_giants");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 44 234 -10 facing 36 232 4");
		context.waitTicks(20);
		context.takeScreenshot("60b_deep_choir");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 74 236 -18 facing 64 234 10");
		context.waitTicks(20);
		context.takeScreenshot("60c_whale_colossus");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 62 232.5 -16 facing 65 231 -10");
		context.waitTicks(20);
		context.takeScreenshot("60d_medusae_swarm");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 75.5 232 -5 facing 75.5 229 0.5");
		context.waitTicks(20);
		context.takeScreenshot("60e_dune_trap");
		game.getServer().runCommand("kill @e[type=!player,x=15,y=220,z=-30,dx=100,dy=30,dz=70]");
		game.getServer().runCommand("gamemode creative @a");
	}

	/** The telescope's sky viewer: wide Orion, Andromeda, Jupiter and its moons, Saturn, Venus's crescent, Umbra. */
	private static void skyViewer(ClientGameTestContext context) {
		String[][] views = {
				{"0", "", "84", "2", "70", "66_sky_orion"},
				{"0", "andromeda", "", "", "6", "66b_sky_andromeda"},
				{"0", "jupiter", "", "", "0.25", "66c_sky_jupiter"},
				{"0", "saturn", "", "", "0.12", "66d_sky_saturn"},
				{"0", "venus", "", "", "0.12", "66e_sky_venus"},
				{"0", "pleiades", "", "", "5", "66f_sky_pleiades"},
				{"0", "", "266", "-29", "50", "66g_sky_milky_way"},
				{"12", "umbra", "", "", "60", "66h_sky_umbra_from_proxima"}};
		for (String[] v : views) {
			context.setScreen(() -> new hu.kriwdi.intersolarsystem.client.game.SkyViewerScreen(
					new hu.kriwdi.intersolarsystem.core.Minigames.Open("skyview", 0, 1L,
							java.util.List.of(Integer.parseInt(v[0]), 40, 9))));
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (hu.kriwdi.intersolarsystem.client.game.GameScreen.current instanceof hu.kriwdi.intersolarsystem.client.game.SkyViewerScreen sky) {
					if (v[1].isEmpty()) {
						sky.look(Double.parseDouble(v[2]), Double.parseDouble(v[3]), Double.parseDouble(v[4]));
					} else {
						sky.lookAt(v[1], Double.parseDouble(v[4]));
					}
				}
			});
			context.waitTicks(3);
			context.takeScreenshot(v[5]);
		}
		context.setScreen(() -> null);
	}

	/** The gas giants' decks (Saturn, Uranus, Neptune) and Saturn from inside its rings. */
	private static void gasWorlds(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runCommand("gamemode spectator @a");
		game.getServer().runCommand("time set 6000");
		game.getServer().runCommand("execute in intersolarsystem:saturn_rings run tp @a 0 126 0 facing 0 126 100");
		context.waitTicks(100);
		context.takeScreenshot("62_saturn_from_rings");
		game.getServer().runCommand("execute in intersolarsystem:saturn_rings run tp @a 0 126 0 facing 0 160 100");
		context.waitTicks(20);
		context.takeScreenshot("62b_saturn_from_rings_up");
		// Helios: which way the Sun hangs (the star well's axis follows it).
		String[][] faces = {{"30 121 1000", "south"}, {"1030 121 0", "east"}, {"-970 121 0", "west"}, {"30 121 -1000", "north"}};
		for (String[] f : faces) {
			game.getServer().runCommand("execute in intersolarsystem:sun run tp @a 30 121 0 facing " + f[0]);
			context.waitTicks(f[1].equals("south") ? 100 : 20);
			context.takeScreenshot("67_helios_" + f[1]);
		}
		String[][] decks = {{"saturn", "63"}, {"uranus", "64"}, {"neptune", "65"}};
		for (String[] d : decks) {
			game.getServer().runCommand("execute in intersolarsystem:" + d[0] + " run tp @a 300 215 300 facing 380 195 380");
			context.waitTicks(140);
			context.takeScreenshot(d[1] + "_" + d[0] + "_decks");
			game.getServer().runCommand("execute in intersolarsystem:" + d[0] + " run tp @a 300 40 300 facing 380 40 380");
			context.waitTicks(100);
			context.takeScreenshot(d[1] + "b_" + d[0] + "_deep");
		}
		game.getServer().runCommand("gamemode creative @a");
	}

	/** A deep-space station with every module (from the hub, from outside) and the four deep-field worlds' probes. */
	private static void stations(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.spaceport.Stations.testBuild(server,
				"earth_orbit", java.util.EnumSet.allOf(hu.kriwdi.intersolarsystem.spaceport.Stations.Module.class)));
		game.getServer().runCommand("gamemode spectator @a");
		game.getServer().runCommand("execute in intersolarsystem:outpost run tp @a 0 92 3 facing 0 92 -3");
		context.waitTicks(100);
		context.takeScreenshot("68_station_hub");
		game.getServer().runCommand("execute in intersolarsystem:outpost run tp @a 0 150 70 facing 0 90 0");
		context.waitTicks(60);
		context.takeScreenshot("68b_station_outside");
		game.getServer().runCommand("execute in intersolarsystem:outpost run tp @a 0 110 0 facing 30 90 0");
		context.waitTicks(30);
		context.takeScreenshot("68c_station_spoke");
		String[] modules = {"24 92 18 facing 24 91 22", "-9 92 28 facing -9 91 33", "-24 92 -18 facing -28 91 -21",
				"9 92 -28 facing 9 91 -33"};
		for (int i = 0; i < modules.length; i++) {
			game.getServer().runCommand("execute in intersolarsystem:outpost run tp @a " + modules[i]);
			context.waitTicks(30);
			context.takeScreenshot("68d_station_module_" + i);
		}
		for (int i = 1; i <= 4; i++) {
			String body = "deep_" + i;
			game.getServer().runOnServer(server -> hu.kriwdi.intersolarsystem.space.Worlds.byBody(body).ifPresent(w ->
					hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(server.getLevel(w.dimension()), w)));
			game.getServer().runCommand("execute in intersolarsystem:deep_" + i + " run tp @a 34 105 34 facing 0 60 -8");
			context.waitTicks(160);
			context.takeScreenshot("69_deep_" + i);
		}
		game.getServer().runCommand("gamemode creative @a");
	}

	/** The Kuiper vault of the Elders (from the gate, the light wall, the sound wall) and the assistant drone. */
	private static void elders(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runOnServer(server -> {
			var v = hu.kriwdi.intersolarsystem.ruins.ElderVaults.KUIPER;
			hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(server.getLevel(v.world().dimension()), v.world());
		});
		game.getServer().runCommand("gamemode spectator @a");
		game.getServer().runCommand("execute in intersolarsystem:kuiper_belt run tp @a 180.5 116 -126.5 facing 180.5 112 -148");
		context.waitTicks(100);
		context.takeScreenshot("71_elder_hall");
		game.getServer().runCommand("execute in intersolarsystem:kuiper_belt run tp @a 170.5 113 -140 facing 164 113 -140");
		context.waitTicks(30);
		context.takeScreenshot("71b_elder_light");
		game.getServer().runCommand("execute in intersolarsystem:kuiper_belt run tp @a 190.5 113 -140 facing 196 112 -140");
		context.waitTicks(30);
		context.takeScreenshot("71c_elder_sound");
		game.getServer().runCommand("execute in intersolarsystem:kuiper_belt run tp @a 180.5 118 -110 facing 180.5 100 -140");
		context.waitTicks(30);
		context.takeScreenshot("71d_elder_outside");
		game.getServer().runCommand("execute in intersolarsystem:kuiper_belt run summon intersolarsystem:assistant_drone 182 112 -134");
		game.getServer().runCommand("execute in intersolarsystem:kuiper_belt run tp @a 182.5 112.5 -131 facing 182 112 -134");
		context.waitTicks(30);
		context.takeScreenshot("72_assistant_drone");
		game.getServer().runCommand("gamemode creative @a");
	}

	/** The horizon ship's three decks down Umbra's well, each with its own sky. */
	private static void horizon(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runOnServer(server -> {
			var deep = server.getLevel(hu.kriwdi.intersolarsystem.vael.HorizonExpedition.HORIZON);
			for (var zone : hu.kriwdi.intersolarsystem.vael.HorizonExpedition.Zone.values()) {
				hu.kriwdi.intersolarsystem.vael.HorizonExpedition.ensureDeck(deep, zone);
			}
		});
		game.getServer().runCommand("gamemode spectator @a");
		for (var zone : hu.kriwdi.intersolarsystem.vael.HorizonExpedition.Zone.values()) {
			int x = zone.x;
			game.getServer().runCommand("execute in intersolarsystem:horizon run tp @a " + x + " 102 6 facing " + x
					+ " 102 -5");
			context.waitTicks(80);
			context.takeScreenshot("70_horizon_" + zone.id);
			game.getServer().runCommand("execute in intersolarsystem:horizon run tp @a " + x + " 104 0 facing " + x
					+ " 100 -40");
			context.waitTicks(30);
			context.takeScreenshot("70b_horizon_" + zone.id + "_north");
			game.getServer().runCommand("execute in intersolarsystem:horizon run tp @a " + (x + 30) + " 104 0 facing "
					+ x + " 104 0");
			context.waitTicks(30);
			context.takeScreenshot("70c_horizon_" + zone.id + "_outside");
		}
		game.getServer().runCommand("gamemode creative @a");
	}

	/** This round's ship-life blocks: the status wall, a two-block bunk, the look hint and the storm forecast chip. */
	private static void shipLife(ClientGameTestContext context, TestSingleplayerContext game) {
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 200 241 200 facing 200 241 195");
		context.waitTicks(40);
		game.getServer().runCommand("fill 195 239 192 205 245 205 minecraft:air");
		game.getServer().runCommand("fill 195 239 192 205 239 205 intersolarsystem:station_hull");
		game.getServer().runCommand("fill 195 240 194 205 244 194 intersolarsystem:station_hull");
		game.getServer().runCommand("setblock 200 241 195 intersolarsystem:status_display[facing=south]");
		game.getServer().runCommand("setblock 197 240 196 intersolarsystem:locker[facing=east]");
		game.getServer().runCommand("setblock 203 240 197 intersolarsystem:storm_forecaster");
		game.getServer().runCommand("item replace entity @a hotbar.0 with intersolarsystem:storm_forecaster");
		context.waitTicks(60);
		context.takeScreenshot("61_status_wall_forecast");
		game.getServer().runCommand("tp @a 199 241 199 facing 197 240.5 196");
		context.waitTicks(30);
		context.takeScreenshot("61b_look_hint");
	}

	private static void stars(ClientGameTestContext context, TestSingleplayerContext game) {
		// Alpha Centauri's creatures on a platform in the sky: the Deep Choir, the Burrower, an eel, a glider and a
		// charged sonic deterrent; in profile, then three-quarters with the Burrower rearing up.
		game.getServer().runCommand("gamemode spectator @a");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 113 234.5 -19 facing 113 232.5 0");
		context.waitTicks(60);
		game.getServer().runCommand("fill 90 229 -14 136 229 10 minecraft:polished_deepslate");
		game.getServer().runCommand("setblock 113 230 -6 intersolarsystem:sonic_deterrent[charge=6,facing=north]");
		String frozen = "NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b";
		game.getServer().runCommand("summon intersolarsystem:deep_choir 104 231 2 {" + frozen + ",Rotation:[90f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:burrower 122 231.5 2 {" + frozen + ",Rotation:[90f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:brine_eel 112 231 -6 {" + frozen + ",Rotation:[60f,0f]}");
		game.getServer().runCommand("summon intersolarsystem:cave_glider 116 233 -7 {" + frozen + ",Rotation:[200f,0f]}");
		context.waitTicks(40);
		context.takeScreenshot("57_alien_creatures");
		game.getServer().runCommand("execute as @e[type=intersolarsystem:deep_choir] run data merge entity @s"
				+ " {Rotation:[150f,-8f]}");
		game.getServer().runCommand("execute as @e[type=intersolarsystem:burrower] run data merge entity @s"
				+ " {Rotation:[200f,-70f]}");
		game.getServer().runCommand("execute in minecraft:overworld run tp @a 104 234 -13 facing 112 232 0");
		context.waitTicks(20);
		context.takeScreenshot("58_alien_creatures_close");
		game.getServer().runCommand("kill @e[type=!player,x=85,y=225,z=-20,dx=60,dy=20,dz=40]");
		game.getServer().runCommand("gamemode creative @a");
		String[][] views = {{"sun", "sun/helios_observatory", "45_helios", "-40 6 30", "0 0 0"},
				{"rime", "rime/ice_well", "46_rime_ice_well", "20 14 30", "-12 0 0"},
				{"hollow", "hollow/worm_watch", "47_hollow_worm_watch", "-10 12 26", "12 0 -10"}};
		for (String[] v : views) {
			game.getServer().runOnServer(server -> {
				var w = hu.kriwdi.intersolarsystem.space.Worlds.byBody(v[0]).orElseThrow();
				hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(server.getLevel(w.dimension()), w);
			});
			context.waitTicks(5);
			net.minecraft.core.BlockPos at = hu.kriwdi.intersolarsystem.space.SpaceSites.PLACED_AT.get(v[1]);
			if (at == null) {
				continue;
			}
			String[] eye = v[3].split(" ");
			String[] look = v[4].split(" ");
			game.getServer().runCommand("execute in intersolarsystem:" + v[0] + " run tp @a "
					+ (at.getX() + Integer.parseInt(eye[0])) + " " + (at.getY() + Integer.parseInt(eye[1])) + " "
					+ (at.getZ() + Integer.parseInt(eye[2])) + " facing " + (at.getX() + Integer.parseInt(look[0])) + " "
					+ (at.getY() + Integer.parseInt(look[1])) + " " + (at.getZ() + Integer.parseInt(look[2])));
			context.waitTicks(160);
			context.takeScreenshot(v[2]);
		}
		// Down in Hollow's caverns: find an open cavern under the plain near the landing site.
		game.getServer().runOnServer(server -> {
			var level = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.HOLLOW.dimension());
			long seed = level.getSeed() ^ 0x401L;
			outer:
			for (int r = 20; r < 400; r += 7) {
				for (int a = 0; a < 16; a++) {
					int x = (int) (Math.cos(a * Math.PI / 8) * r);
					int z = (int) (Math.sin(a * Math.PI / 8) * r);
					for (int y = 30; y < 70; y++) {
						if (hu.kriwdi.intersolarsystem.worldgen.HollowCavernsFeature.hollow(seed, x, y, z)
								&& hu.kriwdi.intersolarsystem.worldgen.HollowCavernsFeature.hollow(seed, x, y + 1, z)
								&& hu.kriwdi.intersolarsystem.worldgen.HollowCavernsFeature.hollow(seed, x + 6, y + 3, z)) {
							server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
									"execute in intersolarsystem:hollow run tp @a " + x + " " + (y + 1) + " " + z
											+ " -90 10");
							break outer;
						}
					}
				}
			}
		});
		context.waitTicks(200);
		context.takeScreenshot("48_hollow_caverns");
		// Umbra's Ring: along the promenade, and from the parapet back over the city to the black hole.
		game.getServer().runOnServer(server -> {
			var w = hu.kriwdi.intersolarsystem.space.Worlds.byBody("umbra").orElseThrow();
			hu.kriwdi.intersolarsystem.space.Worlds.ensureSites(server.getLevel(w.dimension()), w);
		});
		context.waitTicks(5);
		double a = Math.toRadians(120);
		int deck = hu.kriwdi.intersolarsystem.worldgen.UmbraCityFeature.DECK;
		int px = (int) Math.round(Math.cos(a) * 930);
		int pz = (int) Math.round(Math.sin(a) * 930);
		int lx = (int) Math.round(Math.cos(a + 0.09) * 950);
		int lz = (int) Math.round(Math.sin(a + 0.09) * 950);
		game.getServer().runCommand("execute in intersolarsystem:umbra run tp @a " + px + " " + (deck + 2) + " " + pz
				+ " facing " + lx + " " + (deck + 14) + " " + lz);
		context.waitTicks(260);
		context.takeScreenshot("55_umbra_ring_promenade");
		double b = Math.toRadians(185);
		game.getServer().runCommand("execute in intersolarsystem:umbra run tp @a " + (int) Math.round(Math.cos(b) * 880)
				+ " " + (deck + 30) + " " + (int) Math.round(Math.sin(b) * 880) + " facing 0 " + (deck + 120) + " -400");
		context.waitTicks(200);
		context.takeScreenshot("56_umbra_ring_bridge");
	}
}
