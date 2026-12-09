package hu.kriwdi.intersolarsystem.spaceport;

import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.lore.LoreItems;
import hu.kriwdi.intersolarsystem.ship.ShipRepairBoards;
import hu.kriwdi.intersolarsystem.spaceport.Facility.Need;
import hu.kriwdi.intersolarsystem.spaceport.SpaceportState.FacilityState;
import hu.kriwdi.intersolarsystem.spaceport.SpaceportState.Site;

/**
 * Restoring a Kármán spaceport and building the mothership.
 *
 * <ul>
 * <li><b>Control cabinets</b> (one per facility): empty hand shows the checklist (the facility before it, debris,
 * materials, calibration); with a needed item it takes it; when everything else is done an empty hand starts the
 * calibration board. The power plant then burns uranium fuel rods (given to its cabinet) and now and then breaks
 * down (a repair kit at the cabinet and a valve board fix it). The fuel depot takes bitumen and helium-3 regolith as
 * propellant for the mothership.</li>
 * <li><b>Fabricator</b> (needs the fabrication hall working): sneak to choose what to make; deliver the materials;
 * the kit comes out.</li>
 * <li><b>Crane console</b> (needs the crane working): give it the next section's kit and the crane builds the
 * section in the assembly hall, block by block.</li>
 * <li><b>Manual printer</b> (needs launch control working): prints the manuals, one sheet of paper each.</li>
 * </ul>
 */
public final class Spaceports {
	/** Debris (rubble and broken concrete) must be cleared within this distance of a cabinet. */
	public static final int DEBRIS_RADIUS = 8;
	public static final long FUEL_ROD_TICKS = 72_000L;
	private static final int BLOCKS_PER_TICK = 12;
	private static final int PROPELLANT_MAX = 1000;
	public static final int PROPELLANT_TO_LAUNCH = 600;
	public static final List<String> MANUALS = List.of("nav_console", "launch_checklist", "meteor_piloting", "repairs",
			"ship_systems", "space_suit", "diagnostics", "drive_kits", "ship_farm", "salvage", "spaceport", "mothership");

	private Spaceports() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(Spaceports::tick);
	}

	private static Site site(ServerLevel level, BlockPos pos) {
		return SpaceportState.get(level.getServer()).site(level.dimension().identifier().toString(), pos);
	}

	private static void changed(ServerLevel level) {
		SpaceportState.get(level.getServer()).changed();
	}

	private static Item item(String id) {
		return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
	}

	private static Component name(String id) {
		return item(id).getDefaultInstance().getHoverName();
	}

	// ---------------------------------------------------------------- cabinets
	public static void cabinet(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held, Facility facility) {
		if (level.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP)) {
			// Aboard, the cabinets are the ship's own systems: they report, they take nothing.
			Mothership m = Mothership.get(level.getServer());
			String station = m.station();
			ConsolePanel.of(Component.translatable("spaceport.intersolarsystem.panel.status"))
					.sub(Component.translatable("spaceport.intersolarsystem.facility." + facility.id()))
					.check(true, Component.translatable("spaceport.intersolarsystem.panel.nominal"))
					.line(ConsolePanel.Tone.INFO, Component.translatable("spaceport.intersolarsystem.panel.location",
							station.isEmpty() ? Component.translatable("research_ship.intersolarsystem.scan.in_transit")
									: Component.translatable("mothership.intersolarsystem.place." + station)))
					.bar(Component.translatable("spaceport.intersolarsystem.panel.drive", m.driveTier()), m.driveTier(), 3)
					.bar(Component.translatable("spaceport.intersolarsystem.panel.modules"),
							SpaceCrane.get(level.getServer()).built().size(), SpaceCrane.Module.values().length)
					.line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.panel.modules_hint"))
					.button(close(), () -> {})
					.open(player);
			return;
		}
		if (SpaceportGuide.frame(level, pos).isEmpty() && !SpaceportState.get(level.getServer()).hasSite(
				level.dimension().identifier().toString(), pos)) {
			// A cabinet in a bunker, a city or on another world: dead equipment, not a spaceport to restore.
			player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.not_spaceport"));
			return;
		}
		Site site = site(level, pos);
		FacilityState state = site.facility(facility);
		Component title = Component.translatable("spaceport.intersolarsystem.facility." + facility.id());
		if (state.calibrated) {
			running(level, pos, player, held, facility, site, title);
			return;
		}
		Facility previous = facility.previous();
		if (!held.isEmpty()) {
			String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
			for (Need need : facility.needs()) {
				if (need.item().equals(id)) {
					int have = state.delivered.getOrDefault(id, 0);
					int take = Math.min(need.count() - have, held.getCount());
					if (take > 0) {
						held.shrink(take);
						state.delivered.put(id, have + take);
						changed(level);
						level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.8F, 0.8F);
						player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.delivered", name(id),
								have + take, need.count()));
					} else {
						player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.enough", name(id)));
					}
					return;
				}
			}
			player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.not_needed", title));
			return;
		}
		boolean previousOk = previous == null || site.working(previous);
		int debris = debris(level, pos);
		ConsolePanel panel = ConsolePanel.of(title)
				.sub(Component.translatable("spaceport.intersolarsystem.panel.checklist"));
		if (previous != null) {
			panel.check(previousOk, withWhere(level, pos, previousOk, Component.translatable(
					"spaceport.intersolarsystem.needs_previous",
					Component.translatable("spaceport.intersolarsystem.facility." + previous.id())), previous));
		}
		panel.check(debris == 0, Component.translatable("spaceport.intersolarsystem.debris", debris, DEBRIS_RADIUS));
		boolean materials = materials(panel, facility.needs(), state.delivered);
		boolean ready = previousOk && debris == 0 && materials;
		panel.gap().line(ready ? ConsolePanel.Tone.GOOD : ConsolePanel.Tone.HINT, Component.translatable(ready
				? "spaceport.intersolarsystem.panel.ready" : "spaceport.intersolarsystem.panel.not_ready"));
		if (ready) {
			panel.primary(Component.translatable("spaceport.intersolarsystem.panel.calibrate"),
					() -> calibrate(level, pos, player, facility, site, state, title));
		}
		panel.button(close(), () -> {}).open(player);
	}

	private static Component close() {
		return Component.translatable("panel.intersolarsystem.close");
	}

	/** Material bars with icons, and where the missing ones come from; true when everything is delivered. */
	static boolean materials(ConsolePanel panel, List<Need> needs, java.util.Map<String, Integer> delivered) {
		boolean all = true;
		panel.header(Component.translatable("spaceport.intersolarsystem.panel.materials"));
		for (Need need : needs) {
			int have = delivered.getOrDefault(need.item(), 0);
			all &= have >= need.count();
			panel.bar(name(need.item()), have, need.count(), need.item());
			if (have < need.count() && SOURCES.contains(need.item())) {
				panel.line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.source."
						+ need.item().substring(need.item().indexOf(':') + 1)));
			}
		}
		return all;
	}

	/** The calibration board: run again from the panel's button, so the state is checked once more. */
	private static void calibrate(ServerLevel level, BlockPos pos, ServerPlayer player, Facility facility, Site site,
			FacilityState state, Component title) {
		if (state.calibrated || player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 64) {
			return;
		}
		ShipRepairBoards.openExternal(level.getServer(), player, facility.calibration(), facility.boardSize(), solved -> {
			if (solved) {
				state.calibrated = true;
				if (facility == Facility.POWER && site.reactorFuel <= 0) {
					site.reactorFuel = FUEL_ROD_TICKS * 2;
				}
				site.nextFaultCheck = level.getGameTime() + 24000;
				changed(level);
				level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
				player.sendSystemMessage(Component.translatable("spaceport.intersolarsystem.online", title)
						.withStyle(ChatFormatting.GREEN));
			} else {
				level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
				player.sendSystemMessage(Component.translatable("spaceport.intersolarsystem.calibration_failed")
						.withStyle(ChatFormatting.RED));
			}
		});
	}

	static void line(ServerPlayer player, boolean ok, Component text) {
		player.sendSystemMessage(Component.literal(ok ? " ✔ " : " • ").withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.GRAY)
				.append(text.copy().withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.WHITE)));
	}

	/** A material line: name, delivered / needed, and where it comes from (for the ones that are not obvious). */
	static Component material(Need need, int have) {
		Component text = Component.translatable("spaceport.intersolarsystem.material", name(need.item()), have, need.count());
		String key = "spaceport.intersolarsystem.source." + need.item().substring(need.item().indexOf(':') + 1);
		if (have >= need.count() || !SOURCES.contains(need.item())) {
			return text;
		}
		return text.copy().append(Component.literal(" – ").withStyle(ChatFormatting.DARK_GRAY))
				.append(Component.translatable(key).withStyle(ChatFormatting.GRAY));
	}

	/** Items whose checklist line says where to find them. */
	static final java.util.Set<String> SOURCES = java.util.Set.of("intersolarsystem:salvaged_circuit",
			"intersolarsystem:salvaged_wiring", "intersolarsystem:glass_shards", "intersolarsystem:scrap_metal",
			"intersolarsystem:helium3_regolith", "intersolarsystem:ilmenite_ore", "intersolarsystem:mare_basalt",
			"intersolarsystem:living_soil", "intersolarsystem:clean_water_canister", "minecraft:white_wool",
			"minecraft:iron_block", "minecraft:iron_ingot", "intersolarsystem:aluminium_ingot",
			"intersolarsystem:titanium_plate", "intersolarsystem:uranium_fuel_rod", "intersolarsystem:rare_earth_magnet",
			"intersolarsystem:crane_hook", "intersolarsystem:truss", "intersolarsystem:station_glass",
			"intersolarsystem:station_window", "intersolarsystem:lab_bench", "intersolarsystem:specimen_tank",
			"intersolarsystem:bunk_bed", "intersolarsystem:office_desk", "intersolarsystem:vending_machine",
			"intersolarsystem:navigation_console", "intersolarsystem:diagnostic_console", "intersolarsystem:air_filter",
			"minecraft:glass", "intersolarsystem:iridium_ingot", "intersolarsystem:solar_cell", "intersolarsystem:pipe",
			"intersolarsystem:cable");

	/** Appends where a facility's cabinet is, while it is not working yet. */
	private static Component withWhere(ServerLevel level, BlockPos pos, boolean ok, Component text, Facility facility) {
		if (ok) {
			return text;
		}
		return SpaceportGuide.whereCabinet(level, pos, facility)
				.map(w -> (Component) text.copy().append(Component.literal(" (").append(w).append(")")
						.withStyle(ChatFormatting.AQUA)))
				.orElse(text);
	}

	/** The next thing to do at this spaceport, and where: the first facility not restored, or the fabricator. */
	private static Component nextStep(ServerLevel level, BlockPos pos, Site site) {
		for (Facility f : Facility.values()) {
			if (!site.facility(f).calibrated) {
				Component where = SpaceportGuide.whereCabinet(level, pos, f).orElse(Component.empty());
				return Component.translatable("spaceport.intersolarsystem.next_facility",
						Component.translatable("spaceport.intersolarsystem.facility." + f.id()), where);
			}
		}
		Component fab = SpaceportGuide.where(level, pos, SpaceportGuide.FABRICATOR).orElse(Component.empty());
		Component crane = SpaceportGuide.where(level, pos, SpaceportGuide.CRANE_CONSOLE).orElse(Component.empty());
		return Component.translatable("spaceport.intersolarsystem.next_build", fab, crane);
	}

	/** Rubble and broken concrete left near the cabinet. */
	private static int debris(ServerLevel level, BlockPos pos) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-DEBRIS_RADIUS, -2, -DEBRIS_RADIUS),
				pos.offset(DEBRIS_RADIUS, 4, DEBRIS_RADIUS))) {
			Block b = level.getBlockState(p).getBlock();
			if (b == ModBlocks.RUBBLE || b == hu.kriwdi.intersolarsystem.content.UrbanBlocks.REBAR_CONCRETE) {
				n++;
			}
		}
		return n;
	}

	/** A restored facility: status, and what it still takes (fuel rods, propellant, repairs). */
	private static void running(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held, Facility facility,
			Site site, Component title) {
		if (facility == Facility.POWER) {
			if (held.getItem() == ModItems.URANIUM_FUEL_ROD) {
				held.shrink(1);
				site.reactorFuel += FUEL_ROD_TICKS;
				changed(level);
				level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.6F);
			} else if (held.getItem() == ModItems.REPAIR_KIT && site.reactorFault) {
				ShipRepairBoards.openExternal(level.getServer(), player, hu.kriwdi.intersolarsystem.ship.RepairMinigame.VALVE, 3,
						solved -> {
							if (solved) {
								held.shrink(1);
								site.reactorFault = false;
								changed(level);
								player.sendSystemMessage(Component.translatable("spaceport.intersolarsystem.reactor_repaired")
										.withStyle(ChatFormatting.GREEN));
							}
						});
				return;
			}
			if (!held.isEmpty()) {
				player.sendOverlayMessage(Component.translatable(site.reactorFault ? "spaceport.intersolarsystem.reactor_fault"
						: "spaceport.intersolarsystem.reactor_status", site.reactorFuel / 1200));
				return;
			}
		}
		if (facility == Facility.FUEL) {
			int add = held.getItem() == ModItems.BITUMEN ? 2 : held.getItem() == ModItems.REFINED_FUEL ? 8
					: held.is(item("intersolarsystem:helium3_regolith")) ? 12 : 0;
			if (add > 0 && site.propellant < PROPELLANT_MAX) {
				int n = Math.min(held.getCount(), (PROPELLANT_MAX - site.propellant + add - 1) / add);
				held.shrink(n);
				site.propellant = Math.min(PROPELLANT_MAX, site.propellant + n * add);
				changed(level);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 0.7F);
			}
			if (!held.isEmpty()) {
				player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.propellant", site.propellant,
						PROPELLANT_MAX, PROPELLANT_TO_LAUNCH));
				return;
			}
		}
		if (!held.isEmpty()) {
			player.sendOverlayMessage(Component.translatable(site.working(facility) ? "spaceport.intersolarsystem.working"
					: "spaceport.intersolarsystem.no_power", title));
			return;
		}
		boolean working = site.working(facility);
		ConsolePanel panel = ConsolePanel.of(title).sub(Component.translatable(working
				? "spaceport.intersolarsystem.panel.online" : "spaceport.intersolarsystem.panel.offline"));
		panel.check(working, Component.translatable(working ? "spaceport.intersolarsystem.working"
				: "spaceport.intersolarsystem.no_power", title));
		if (facility == Facility.POWER) {
			if (site.reactorFault) {
				panel.line(ConsolePanel.Tone.BAD, Component.translatable("spaceport.intersolarsystem.reactor_fault"));
			}
			int minutes = (int) (site.reactorFuel / 1200);
			panel.bar(Component.translatable("spaceport.intersolarsystem.panel.reactor_fuel"), minutes,
					Math.max(minutes, (int) (FUEL_ROD_TICKS * 2 / 1200)), "intersolarsystem:uranium_fuel_rod")
					.line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.panel.reactor_hint"));
		}
		if (facility == Facility.FUEL) {
			panel.bar(Component.translatable("spaceport.intersolarsystem.panel.propellant", PROPELLANT_TO_LAUNCH),
					site.propellant, PROPELLANT_MAX, "intersolarsystem:refined_fuel")
					.line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.panel.propellant_hint"));
		}
		panel.gap().header(Component.translatable("spaceport.intersolarsystem.panel.next"))
				.line(ConsolePanel.Tone.INFO, nextStep(level, pos, site))
				.button(close(), () -> {}).open(player);
	}

	// ---------------------------------------------------------------- fabricator
	public static void fabricator(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
		Site site = site(level, pos);
		Section[] all = Section.values();
		Section recipe = all[Math.floorMod(site.recipe, all.length)];
		if (!site.working(Facility.FABRICATION)) {
			player.sendSystemMessage(withWhere(level, pos, false, Component.translatable(
					"spaceport.intersolarsystem.needs_working",
					Component.translatable("spaceport.intersolarsystem.facility.fabrication")), Facility.FABRICATION));
			return;
		}
		if (held.isEmpty() && player.isShiftKeyDown()) {
			site.recipe = (site.recipe + 1) % all.length;
			site.fabricatorDelivered.clear();
			changed(level);
			recipe = all[site.recipe];
		}
		boolean loaded = false;
		if (!held.isEmpty()) {
			String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
			for (Need need : recipe.needs()) {
				if (need.item().equals(id)) {
					int have = site.fabricatorDelivered.getOrDefault(id, 0);
					int take = Math.min(need.count() - have, held.getCount());
					held.shrink(take);
					site.fabricatorDelivered.put(id, have + take);
					changed(level);
					player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.delivered", name(id),
							have + take, need.count()));
					loaded = true;
					break;
				}
			}
			if (!loaded) {
				player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.not_needed",
						name(recipe.kit())));
			}
		}
		boolean done = true;
		for (Need need : recipe.needs()) {
			done &= site.fabricatorDelivered.getOrDefault(need.item(), 0) >= need.count();
		}
		if (held.isEmpty() && !done) {
			fabricatorPanel(level, pos, player, site, recipe);
		}
		if (done) {
			site.fabricatorDelivered.clear();
			changed(level);
			ItemStack kit = new ItemStack(item(recipe.kit()));
			level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, kit));
			level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 30, 0.6, 0.4,
					0.6, 0.1);
			player.sendSystemMessage(Component.translatable("spaceport.intersolarsystem.made", name(recipe.kit()))
					.withStyle(ChatFormatting.GREEN));
		}
	}

	private static void fabricatorPanel(ServerLevel level, BlockPos pos, ServerPlayer player, Site site, Section recipe) {
		ConsolePanel panel = ConsolePanel.of(Component.translatable("spaceport.intersolarsystem.panel.fabricator"))
				.sub(Component.translatable("spaceport.intersolarsystem.recipe", name(recipe.kit())));
		if (recipe.mothership() && site.sectionsDone < Section.mothershipSections()
				&& Section.values()[site.sectionsDone] == recipe) {
			panel.line(ConsolePanel.Tone.GOOD, Component.translatable("spaceport.intersolarsystem.panel.crane_needs"));
		}
		materials(panel, recipe.needs(), site.fabricatorDelivered);
		panel.gap().line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.panel.fabricator_hint"))
				.button(Component.translatable("spaceport.intersolarsystem.panel.next_recipe"), () -> {
					if (player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 64) {
						return;
					}
					Section[] all = Section.values();
					site.recipe = (site.recipe + 1) % all.length;
					site.fabricatorDelivered.clear();
					changed(level);
					fabricatorPanel(level, pos, player, site, all[site.recipe]);
				})
				.button(close(), () -> {}).open(player);
	}

	// ---------------------------------------------------------------- crane
	public static void crane(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
		Site site = site(level, pos);
		if (!site.working(Facility.CRANE)) {
			player.sendSystemMessage(withWhere(level, pos, false, Component.translatable(
					"spaceport.intersolarsystem.needs_working",
					Component.translatable("spaceport.intersolarsystem.facility.crane")), Facility.CRANE));
			return;
		}
		int total = Section.mothershipSections();
		if (site.building >= 0) {
			int size = Blueprint.of(Section.values()[site.building].id()).size();
			player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.crane_building",
					name(Section.values()[site.building].kit()), site.buildIndex * 100 / Math.max(1, size)));
			return;
		}
		if (site.sectionsDone >= total) {
			if (held.isEmpty() && player.isShiftKeyDown() && !site.launched && site.propellant >= PROPELLANT_TO_LAUNCH) {
				if (Mothership.launch(level, pos, player)) {
					site.launched = true;
					site.clearing = 0L;
					site.propellant -= PROPELLANT_TO_LAUNCH;
					changed(level);
				}
				return;
			}
			if (!held.isEmpty()) {
				player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.mothership_complete",
						site.propellant, PROPELLANT_TO_LAUNCH));
				return;
			}
			ConsolePanel panel = ConsolePanel.of(Component.translatable("spaceport.intersolarsystem.panel.crane"))
					.sub(Component.translatable("spaceport.intersolarsystem.panel.complete"))
					.bar(Component.translatable("spaceport.intersolarsystem.panel.sections"), total, total)
					.bar(Component.translatable("spaceport.intersolarsystem.panel.propellant", PROPELLANT_TO_LAUNCH),
							site.propellant, PROPELLANT_TO_LAUNCH, "intersolarsystem:refined_fuel");
			if (site.launched) {
				panel.line(ConsolePanel.Tone.INFO, Component.translatable("spaceport.intersolarsystem.panel.launched"));
			} else if (site.propellant >= PROPELLANT_TO_LAUNCH) {
				panel.line(ConsolePanel.Tone.GOOD, Component.translatable("spaceport.intersolarsystem.panel.launch_ready"))
						.primary(Component.translatable("spaceport.intersolarsystem.panel.launch"), () -> {
							if (!site.launched && site.propellant >= PROPELLANT_TO_LAUNCH
									&& player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 64 && Mothership.launch(level, pos, player)) {
								site.launched = true;
								site.clearing = 0L;
								site.propellant -= PROPELLANT_TO_LAUNCH;
								changed(level);
							}
						});
			} else {
				panel.line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.panel.propellant_hint"));
			}
			panel.button(close(), () -> {}).open(player);
			return;
		}
		Section next = Section.values()[site.sectionsDone];
		if (held.isEmpty() || !held.is(item(next.kit()))) {
			ConsolePanel panel = ConsolePanel.of(Component.translatable("spaceport.intersolarsystem.panel.crane"))
					.sub(Component.translatable("spaceport.intersolarsystem.crane_next", site.sectionsDone, total,
							name(next.kit())))
					.bar(Component.translatable("spaceport.intersolarsystem.panel.sections"), site.sectionsDone, total)
					.header(Component.translatable("spaceport.intersolarsystem.panel.next"))
					.bar(name(next.kit()), 0, 1, next.kit())
					.line(ConsolePanel.Tone.HINT, Component.translatable("spaceport.intersolarsystem.panel.crane_hint"));
			SpaceportGuide.where(level, pos, SpaceportGuide.FABRICATOR).ifPresent(w -> panel.line(ConsolePanel.Tone.INFO,
					Component.translatable("spaceport.intersolarsystem.crane_next_where", w)));
			panel.button(close(), () -> {}).open(player);
			return;
		}
		held.shrink(1);
		site.building = site.sectionsDone;
		site.buildIndex = 0;
		site.consolePos = pos.immutable();
		BlockState console = level.getBlockState(pos);
		Direction facing = console.hasProperty(ShipFacingBlock.FACING) ? console.getValue(ShipFacingBlock.FACING) : Direction.NORTH;
		site.consoleRotation = switch (facing) {
			case EAST -> 1;
			case SOUTH -> 2;
			case WEST -> 3;
			default -> 0;
		};
		changed(level);
		level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 0.6F);
		player.sendSystemMessage(Component.translatable("spaceport.intersolarsystem.crane_started", name(next.kit()))
				.withStyle(ChatFormatting.GREEN));
	}

	// ---------------------------------------------------------------- printer
	public static void printer(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack held) {
		Site site = site(level, pos);
		if (!site.working(Facility.CONTROL)) {
			player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.needs_working",
					Component.translatable("spaceport.intersolarsystem.facility.control")));
			return;
		}
		if (!held.is(Items.PAPER)) {
			player.sendOverlayMessage(Component.translatable("spaceport.intersolarsystem.printer_paper"));
			return;
		}
		held.shrink(1);
		int index = Math.floorMod(site.printed++, MANUALS.size());
		changed(level);
		ItemStack manual = LoreItems.with(new ItemStack(ModItems.MANUAL), MANUALS.get(index));
		level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, manual));
		level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	// ---------------------------------------------------------------- ticking
	private static void tick(MinecraftServer server) {
		SpaceportState state = SpaceportState.get(server);
		long now = server.overworld().getGameTime();
		for (Site site : state.sites()) {
			ServerLevel level = server.getLevel(net.minecraft.resources.ResourceKey.create(
					net.minecraft.core.registries.Registries.DIMENSION, Identifier.parse(site.dimension)));
			if (level == null) {
				continue;
			}
			if (site.online(Facility.POWER)) {
				site.reactorFuel--;
				if (site.nextFaultCheck == 0L) {
					// Freshly started: the first wear check comes a day later.
					site.nextFaultCheck = now + 24000;
				} else if (now >= site.nextFaultCheck) {
					site.nextFaultCheck = now + 24000;
					if (level.getRandom().nextFloat() < 0.3F) {
						site.reactorFault = true;
						broadcast(level, site, Component.translatable("spaceport.intersolarsystem.reactor_fault", 0)
								.withStyle(ChatFormatting.RED));
					}
					state.changed();
				}
				if (site.reactorFuel == 0) {
					broadcast(level, site, Component.translatable("spaceport.intersolarsystem.reactor_empty")
							.withStyle(ChatFormatting.RED));
					state.changed();
				}
			}
			if (site.building >= 0 && site.working(Facility.CRANE) && level.isLoaded(site.consolePos)) {
				build(level, site, state);
			}
			if (site.clearing >= 0) {
				clearHall(level, site, state);
			}
		}
	}

	/** The launched ship leaves the hall: its blocks there go, section by section, a few hundred per tick. */
	private static void clearHall(ServerLevel level, Site site, SpaceportState state) {
		Section[] all = Section.values();
		int sec = (int) (site.clearing / 1_000_000L);
		int index = (int) (site.clearing % 1_000_000L);
		Rotation rotation = Rotation.values()[site.consoleRotation & 3];
		int budget = 600;
		while (budget > 0 && sec < all.length) {
			if (!all[sec].mothership()) {
				sec++;
				index = 0;
				continue;
			}
			List<Blueprint.Entry> blocks = Blueprint.of(all[sec].id());
			while (budget > 0 && index < blocks.size()) {
				BlockPos p = Blueprint.place(site.consolePos, rotation, blocks.get(index++));
				level.getChunk(p.getX() >> 4, p.getZ() >> 4);
				level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
				budget--;
			}
			if (index >= blocks.size()) {
				sec++;
				index = 0;
			}
		}
		site.clearing = sec >= all.length ? -1L : sec * 1_000_000L + index;
		state.changed();
	}

	private static void build(ServerLevel level, Site site, SpaceportState state) {
		Section section = Section.values()[site.building];
		List<Blueprint.Entry> blocks = Blueprint.of(section.id());
		Rotation rotation = Rotation.values()[site.consoleRotation & 3];
		for (int i = 0; i < BLOCKS_PER_TICK && site.buildIndex < blocks.size(); i++) {
			Blueprint.Entry e = blocks.get(site.buildIndex++);
			BlockPos p = Blueprint.place(site.consolePos, rotation, e);
			// The hall is longer than a view distance: the crane works on unloaded ends too.
			level.getChunk(p.getX() >> 4, p.getZ() >> 4);
			level.setBlock(p, e.state().rotate(rotation), 2);
			if (i == 0 && site.buildIndex % 6 == 0) {
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3,
						0.3, 0.05);
				level.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6F, 0.7F);
			}
		}
		if (site.buildIndex >= blocks.size()) {
			site.building = -1;
			site.buildIndex = 0;
			site.sectionsDone++;
			broadcast(level, site, Component.translatable("spaceport.intersolarsystem.section_done", name(section.kit()),
					site.sectionsDone, Section.mothershipSections()).withStyle(ChatFormatting.GREEN));
		}
		state.changed();
	}

	private static void broadcast(ServerLevel level, Site site, Component message) {
		for (ServerPlayer p : level.players()) {
			if (Math.abs(p.getX() - site.x) < SpaceportState.SITE_RADIUS && Math.abs(p.getZ() - site.z) < SpaceportState.SITE_RADIUS) {
				p.sendSystemMessage(message);
			}
		}
	}
}
