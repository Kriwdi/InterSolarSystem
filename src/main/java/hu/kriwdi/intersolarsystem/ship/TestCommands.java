package hu.kriwdi.intersolarsystem.ship;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.progress.ObjectiveList;
import hu.kriwdi.intersolarsystem.progress.Objectives;
import hu.kriwdi.intersolarsystem.spaceport.Mothership;
import hu.kriwdi.intersolarsystem.spaceport.ResearchShip;
import hu.kriwdi.intersolarsystem.spaceport.SpaceCrane;
import hu.kriwdi.intersolarsystem.travel.CelestialBody;
import hu.kriwdi.intersolarsystem.travel.Discoveries;
import hu.kriwdi.intersolarsystem.travel.SolarSystem;

/**
 * Operator commands for testing: skip any part of the game.
 * <ul>
 * <li>{@code /iss mothership summon <station> [tier] [equipment]}: the mothership built and parked there (equipment:
 * {@code all}, {@code none}, or names joined with +: shielding, tanks, dome, wing, shuttle), you aboard.</li>
 * <li>{@code /iss mothership tier <1-7>}, {@code /iss mothership board}.</li>
 * <li>{@code /iss unlock}: every hidden body revealed.</li>
 * <li>{@code /iss objectives complete <id|all>}, {@code /iss objectives reset}.</li>
 * <li>{@code /iss kit <name>}: a bundle of gear.</li>
 * </ul>
 * {@code /iss goto <body>} (TestTeleport) goes to any world.
 */
public final class TestCommands {
	private static final Map<String, List<String>> KITS = new LinkedHashMap<>();

	static {
		KITS.put("suit", List.of("space_helmet", "space_suit", "space_pants", "space_boots", "oxygen_canister*8",
				"thermal_module", "pressure_module", "radiation_module", "tank_module", "safety_tether", "tether_spool",
				"mmu_pack", "nitrogen_tank*4", "clean_water_canister*4"));
		KITS.put("tools", List.of("titanium_pickaxe", "titanium_axe", "titanium_shovel", "titanium_hoe",
				"titanium_sword", "multitool", "cutting_torch", "soldering_iron", "sealant*8", "fire_extinguisher",
				"repair_kit*16", "air_filter*4", "scrap_sensor"));
		KITS.put("drives", List.of("ion_drive_kit", "fusion_drive_kit", "plasma_drive_kit",
				"metallic_hydrogen_drive_kit", "deuterium_drive_kit", "turbo_drive_kit", "research_ship_kit"));
		KITS.put("materials", List.of("aluminium_ingot*64", "titanium_plate*64", "titanium_ingot*64",
				"iridium_ingot*32", "salvaged_circuit*64", "cable*64", "pipe*64", "truss*64", "battery_cell*32",
				"solar_cell*32", "rare_earth_magnet*32", "uranium_fuel_rod*16", "station_glass*64",
				"helium3_regolith*64", "mare_basalt*64", "minecraft:iron_block*16"));
		KITS.put("vael", List.of("graviton_chip*64", "habitat_key", "singularity_lens", "lumen_fruit*16",
				"flare_shard*32", "cryo_pearl*32", "glow_frond*16", "lumen_soil*16"));
	}

	private TestCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
				Commands.literal("iss")
						.then(Commands.literal("mothership")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.then(Commands.literal("summon")
										.then(Commands.argument("station", StringArgumentType.word())
												.suggests((c, b) -> SharedSuggestionProvider.suggest(stations(), b))
												.executes(c -> summon(c, 7, "all"))
												.then(Commands.argument("tier", IntegerArgumentType.integer(3, 7))
														.executes(c -> summon(c, IntegerArgumentType.getInteger(c, "tier"),
																"none"))
														.then(Commands.argument("equipment", StringArgumentType.word())
																.suggests((c, b) -> SharedSuggestionProvider.suggest(
																		List.of("all", "none", "shuttle",
																				"shielding+tanks+dome+wing",
																				"tanks+shuttle"), b))
																.executes(c -> summon(c,
																		IntegerArgumentType.getInteger(c, "tier"),
																		StringArgumentType.getString(c, "equipment")))))))
								.then(Commands.literal("tier")
										.then(Commands.argument("tier", IntegerArgumentType.integer(1, 7))
												.executes(TestCommands::tier)))
								.then(Commands.literal("board").executes(c -> {
									if (!Mothership.get(c.getSource().getServer()).built()) {
										c.getSource().sendFailure(Component.literal("No mothership yet: /iss mothership summon"));
										return 0;
									}
									Mothership.board(c.getSource().getPlayerOrException());
									return 1;
								})))
						.then(Commands.literal("unlock")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.executes(TestCommands::unlock))
						.then(Commands.literal("wing")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.then(Commands.argument("kind", StringArgumentType.word())
										.suggests((c, b) -> SharedSuggestionProvider.suggest(
												java.util.Arrays.stream(ShipWing.Kind.values()).map(ShipWing.Kind::id), b))
										.executes(TestCommands::wing)))
						.then(Commands.literal("codex")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.then(Commands.literal("research").executes(c -> codex(c, 2)))
								.then(Commands.literal("discover").executes(c -> codex(c, 1)))
								.then(Commands.literal("reset").executes(c -> codex(c, 0))))
						.then(Commands.literal("objectives")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.then(Commands.literal("complete")
										.then(Commands.argument("id", StringArgumentType.word())
												.suggests((c, b) -> SharedSuggestionProvider.suggest(objectiveIds(), b))
												.executes(TestCommands::complete)))
								.then(Commands.literal("reset").executes(c -> {
									Objectives.testReset(c.getSource().getServer());
									c.getSource().sendSuccess(() -> Component.literal("Objectives reset"), true);
									return 1;
								})))
						.then(Commands.literal("kit")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.then(Commands.argument("name", StringArgumentType.word())
										.suggests((c, b) -> SharedSuggestionProvider.suggest(kits(), b))
										.executes(TestCommands::kit)))));
	}

	/** Builds a wing onto the ship (removing the class it had), as the expansion kit would. */
	private static int wing(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c) {
		String id = StringArgumentType.getString(c, "kind");
		ShipWing.Kind kind = null;
		for (ShipWing.Kind k : ShipWing.Kind.values()) {
			if (k.id().equals(id)) {
				kind = k;
			}
		}
		if (kind == null) {
			c.getSource().sendFailure(Component.literal("Unknown wing: " + id));
			return 0;
		}
		var server = c.getSource().getServer();
		var interior = server.getLevel(ShipDimensions.INTERIOR);
		ShipInteriorBuilder.ensureStation(interior);
		ShipStateAccess.get(server).setHullClass(ShipHullClass.RESCUE_CAPSULE);
		Component refused = ShipWing.install(interior, kind);
		if (refused != null) {
			c.getSource().sendFailure(refused);
			return 0;
		}
		ShipWing.Kind built = kind;
		c.getSource().sendSuccess(() -> Component.literal("Wing built: " + built.id()), true);
		return 1;
	}

	/** Every mothership station: the two near Earth, then each body's (hidden ones too). */
	public static List<String> stations() {
		List<String> out = new ArrayList<>(Mothership.DESTINATIONS);
		for (CelestialBody b : SolarSystem.bodies()) {
			if (b.viaMothership() && !out.contains(b.station())) {
				out.add(b.station());
			}
		}
		return out;
	}

	private static List<String> objectiveIds() {
		List<String> out = new ArrayList<>(List.of("all"));
		ObjectiveList.ALL.forEach(o -> out.add(o.id()));
		return out;
	}

	/** Every codex entry researched (2), discovered (1) or forgotten (0), for the player running it. */
	private static int codex(CommandContext<CommandSourceStack> ctx, int state) throws CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		var data = new hu.kriwdi.intersolarsystem.gear.CodexData();
		if (state > 0) {
			data.discovered.addAll(hu.kriwdi.intersolarsystem.gear.Codex.allKeys());
		}
		if (state > 1) {
			data.researched.addAll(hu.kriwdi.intersolarsystem.gear.Codex.allKeys());
		}
		player.setAttached(hu.kriwdi.intersolarsystem.gear.Codex.DATA, data);
		ctx.getSource().sendSuccess(() -> Component.literal("Codex: " + (state == 2 ? "everything researched"
				: state == 1 ? "everything discovered" : "forgotten")), true);
		return 1;
	}

	private static List<String> kits() {
		List<String> out = new ArrayList<>(KITS.keySet());
		out.add("all");
		return out;
	}

	private static int summon(CommandContext<CommandSourceStack> ctx, int tier, String equipment)
			throws CommandSyntaxException {
		MinecraftServer server = ctx.getSource().getServer();
		String station = StringArgumentType.getString(ctx, "station");
		if (!stations().contains(station)) {
			ctx.getSource().sendFailure(Component.literal("Unknown station: " + station + " (" + String.join(", ",
					stations()) + ")"));
			return 0;
		}
		EnumSet<SpaceCrane.Module> modules = EnumSet.noneOf(SpaceCrane.Module.class);
		boolean shuttle = false;
		for (String part : equipment.toLowerCase(Locale.ROOT).split("\\+")) {
			switch (part) {
				case "all" -> {
					modules = EnumSet.allOf(SpaceCrane.Module.class);
					shuttle = true;
				}
				case "none", "" -> {
				}
				case "shuttle" -> shuttle = true;
				default -> {
					SpaceCrane.Module found = null;
					for (SpaceCrane.Module m : SpaceCrane.Module.values()) {
						if (m.id().equals(part)) {
							found = m;
						}
					}
					if (found == null) {
						ctx.getSource().sendFailure(Component.literal("Unknown equipment: " + part
								+ " (all, none, shuttle, shielding, tanks, dome, wing; join with +)"));
						return 0;
					}
					modules.add(found);
				}
			}
		}
		// A hidden station's bodies are revealed, so the helm and the lift know them.
		for (CelestialBody b : SolarSystem.bodies()) {
			if (b.station().equals(station) && SolarSystem.hidden(b.id())) {
				Discoveries.discover(server, b.id());
			}
		}
		if (!Mothership.testSummon(server, station, tier)) {
			ctx.getSource().sendFailure(Component.literal("The mothership's world is not loaded"));
			return 0;
		}
		SpaceCrane.testBuild(server, modules);
		boolean assembling = shuttle && ResearchShip.testAssemble(server);
		if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
			Mothership.board(player);
		}
		String summary = "Mothership at " + station + ", drive tier " + Math.clamp(tier, 1, 7) + ", modules "
				+ (modules.isEmpty() ? "none" : modules.toString().toLowerCase(Locale.ROOT))
				+ (assembling ? ", shuttle being assembled in the hangar" : "");
		ctx.getSource().sendSuccess(() -> Component.literal(summary), true);
		return 1;
	}

	private static int tier(CommandContext<CommandSourceStack> ctx) {
		int tier = IntegerArgumentType.getInteger(ctx, "tier");
		Mothership.testTier(ctx.getSource().getServer(), tier);
		ctx.getSource().sendSuccess(() -> Component.literal("Mothership drive tier " + tier), true);
		return 1;
	}

	private static int unlock(CommandContext<CommandSourceStack> ctx) {
		int n = 0;
		for (CelestialBody b : SolarSystem.bodies()) {
			if (SolarSystem.hidden(b.id()) && Discoveries.discover(ctx.getSource().getServer(), b.id())) {
				n++;
			}
		}
		int found = n;
		ctx.getSource().sendSuccess(() -> Component.literal(found + " hidden bodies revealed"), true);
		return found;
	}

	private static int complete(CommandContext<CommandSourceStack> ctx) {
		String id = StringArgumentType.getString(ctx, "id");
		int n = Objectives.testComplete(ctx.getSource().getServer(), id);
		ctx.getSource().sendSuccess(() -> Component.literal(n + " objective(s) completed"), true);
		return n;
	}

	private static int kit(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		String name = StringArgumentType.getString(ctx, "name");
		List<String> items = new ArrayList<>();
		if (name.equals("all")) {
			KITS.values().forEach(items::addAll);
		} else if (KITS.containsKey(name)) {
			items.addAll(KITS.get(name));
		} else {
			ctx.getSource().sendFailure(Component.literal("Unknown kit: " + name + " (" + String.join(", ", kits()) + ")"));
			return 0;
		}
		for (String entry : items) {
			ItemStack stack = stack(entry);
			if (!stack.isEmpty()) {
				player.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
			}
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Kit " + name + " given"), true);
		return 1;
	}

	/** "item*count", the namespace defaulting to the mod's. */
	static ItemStack stack(String entry) {
		String[] parts = entry.split("\\*");
		String id = parts[0].contains(":") ? parts[0] : hu.kriwdi.intersolarsystem.core.ModIds.MOD_ID + ":" + parts[0];
		int count = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
		return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).map(item -> new ItemStack(item, count))
				.orElse(ItemStack.EMPTY);
	}

	/** For the smoke test: kit entries that name no item. */
	public static List<String> missingKitItems() {
		List<String> out = new ArrayList<>();
		KITS.values().forEach(list -> list.stream().filter(e -> stack(e).isEmpty()).forEach(out::add));
		return out;
	}
}
