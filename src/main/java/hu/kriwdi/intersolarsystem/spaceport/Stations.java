package hu.kriwdi.intersolarsystem.spaceport;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.RepairMinigame;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipRepairBoards;
import hu.kriwdi.intersolarsystem.spaceport.Facility.Need;

/**
 * Deep-space stations: one per site (Earth orbit, Mars, Jupiter, Saturn, and Proxima b, c and d), built where the
 * mothership is parked. The mothership's crane lays the hub; then the station's own crane, at the console in the hub,
 * adds ten modules on spokes round it (tools/worldgen/station_modules.py), each from materials the player brings.
 *
 * <p>A station lives on while nobody is aboard: once a day (the overworld's clock) its modules wear, draw power and
 * work. Power comes from the solar wing (weaker the farther from the Sun; at Proxima from its red dwarf) and from the
 * reactor while it has fuel rods; every other module draws one share. Short of power, nothing produces. A worn module
 * can fail (a popup to everyone): it stops until a crew member repairs it at the console (a repair board and a repair
 * kit). The point-defence mast halves the wear and the failures. What the modules make goes into the station's hold,
 * collected at the console; the storage module makes the hold large. With the dock, a shuttle runs between stations
 * and to the mothership, for fuel.
 *
 * <p>All stations stand in one dimension ({@link ShipDimensions#OUTPOST}), each site in its own region.
 */
public final class Stations extends SavedData {
	/** The sites, in region order: a station can only be founded where the mothership is parked at one of these. */
	public static final List<String> SITES = List.of("earth_orbit", "mars_orbit", "jupiter_orbit", "saturn_orbit",
			"proxima_b_orbit", "proxima_c_orbit", "proxima_d_orbit");
	public static final int HUB_Y = 90;
	private static final int REGION = 4096;
	private static final int BLOCKS_PER_TICK = 48;
	private static final int DAY = 24_000;
	/** Items the hold keeps: without the storage module, then with it. */
	public static final int HOLD_SMALL = 384;
	public static final int HOLD_LARGE = 4_096;
	/** Days of power from one uranium fuel rod. */
	public static final int ROD_DAYS = 6;

	/** What it takes to lay the hub. */
	public static final List<Need> CORE = List.of(new Need("intersolarsystem:titanium_plate", 24),
			new Need("intersolarsystem:truss", 32), new Need("intersolarsystem:station_glass", 16),
			new Need("intersolarsystem:salvaged_circuit", 8), new Need("intersolarsystem:aluminium_ingot", 16));

	public enum Module {
		LIVING("living", 1, RepairMinigame.WIRING, List.of(need("titanium_plate", 12), need("station_glass", 8),
				need("minecraft:white_wool", 8), need("salvaged_circuit", 2))),
		FACTORY("factory", 2, RepairMinigame.PRESSURE, List.of(need("titanium_plate", 16), need("pipe", 12),
				need("minecraft:iron_block", 4), need("salvaged_circuit", 6))),
		STORAGE("storage", 0, RepairMinigame.VALVE, List.of(need("titanium_plate", 12), need("truss", 16),
				need("minecraft:chest", 8))),
		GREENHOUSE("greenhouse", 1, RepairMinigame.VALVE, List.of(need("station_glass", 24), need("pipe", 8),
				need("clean_water_canister", 6), need("minecraft:wheat_seeds", 16))),
		SOLAR("solar", -1, RepairMinigame.WIRING, List.of(need("solar_cell", 16), need("truss", 16),
				need("cable", 24))),
		REACTOR("reactor", -1, RepairMinigame.PRESSURE, List.of(need("titanium_plate", 24), need("pipe", 16),
				need("uranium_fuel_rod", 2), need("salvaged_circuit", 8))),
		LAB("lab", 1, RepairMinigame.WIRING, List.of(need("station_glass", 8), need("salvaged_circuit", 10),
				need("lab_bench", 2))),
		DOCK("dock", 1, RepairMinigame.PRESSURE, List.of(need("titanium_plate", 20), need("truss", 24),
				need("refined_fuel", 8), need("salvaged_circuit", 4))),
		DEFENCE("defence", 1, RepairMinigame.WIRING, List.of(need("titanium_plate", 16), need("iridium_ingot", 6),
				need("truss", 12), need("salvaged_circuit", 6))),
		MEDBAY("medbay", 1, RepairMinigame.VALVE, List.of(need("titanium_plate", 10), need("medkit", 4),
				need("station_glass", 6)));

		private final String id;
		/** Power shares it draws (negative: a producer, see {@link #produced}). */
		private final int draw;
		private final RepairMinigame board;
		private final List<Need> needs;

		Module(String id, int draw, RepairMinigame board, List<Need> needs) {
			this.id = id;
			this.draw = draw;
			this.board = board;
			this.needs = needs;
		}

		public String id() {
			return id;
		}

		public List<Need> needs() {
			return needs;
		}

		public String blueprint() {
			return "station_" + id;
		}

		public Component title() {
			return Component.translatable("station.intersolarsystem.module." + id);
		}
	}

	private static Need need(String item, int count) {
		return new Need(item.contains(":") ? item : "intersolarsystem:" + item, count);
	}

	/** One station. {@code building}: -1 idle, -2 the hub, else a module's ordinal. */
	public static final class Station {
		final String site;
		final EnumSet<Module> built = EnumSet.noneOf(Module.class);
		final EnumMap<Module, Integer> wear = new EnumMap<>(Module.class);
		final EnumSet<Module> faulty = EnumSet.noneOf(Module.class);
		final Map<String, Integer> hold = new LinkedHashMap<>();
		int building = -2;
		int index;
		long lastDay = -1;
		int fuelDays;
		int labData;
		boolean powered = true;
		int selected;

		Station(String site) {
			this.site = site;
		}

		public boolean ready() {
			return building != -2;
		}

		public java.util.Set<Module> built() {
			return java.util.Collections.unmodifiableSet(built);
		}

		public java.util.Set<Module> faulty() {
			return java.util.Collections.unmodifiableSet(faulty);
		}

		public Map<String, Integer> hold() {
			return java.util.Collections.unmodifiableMap(hold);
		}

		public int wear(Module m) {
			return wear.getOrDefault(m, 0);
		}

		public boolean powered() {
			return powered;
		}

		public int fuelDays() {
			return fuelDays;
		}

		boolean works(Module m) {
			return built.contains(m) && !faulty.contains(m);
		}

		int holdCount() {
			return hold.values().stream().mapToInt(Integer::intValue).sum();
		}

		int capacity() {
			return works(Module.STORAGE) ? HOLD_LARGE : HOLD_SMALL;
		}

		void store(String item, int count) {
			int room = capacity() - holdCount();
			if (room > 0 && count > 0) {
				hold.merge(item, Math.min(room, count), Integer::sum);
			}
		}

		/** Power made and drawn today (shares). */
		int[] power() {
			int made = 0;
			if (works(Module.SOLAR)) {
				made += solarShares(site);
			}
			if (works(Module.REACTOR) && fuelDays > 0) {
				made += 8;
			}
			int drawn = 1;
			for (Module m : built) {
				drawn += Math.max(0, m.draw);
			}
			return new int[] {made, drawn};
		}
	}

	public static final Codec<Stations> CODEC = CompoundTag.CODEC.xmap(Stations::load, Stations::save);
	public static final SavedDataType<Stations> TYPE = new SavedDataType<>(ModIds.id("stations"), Stations::new, CODEC,
			null);

	private final Map<String, Station> stations = new LinkedHashMap<>();

	public static Stations get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/** The outside clock: game time plus whatever the horizon voyages added (days at home pass while they are deep). */
	static long now(MinecraftServer server) {
		return server.overworld().getGameTime() + hu.kriwdi.intersolarsystem.vael.HorizonExpedition.offset(server);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> get(server).tick(server));
	}

	public Station station(String site) {
		return stations.get(site);
	}

	public List<Station> all() {
		return List.copyOf(stations.values());
	}

	/** Solar power at a site: full at Earth, falling off with the square of the distance; Proxima's dim red dwarf. */
	static int solarShares(String site) {
		return switch (site) {
			case "earth_orbit" -> 6;
			case "mars_orbit" -> 4;
			case "jupiter_orbit" -> 2;
			case "saturn_orbit" -> 1;
			default -> 3;
		};
	}

	public static BlockPos hub(String site) {
		return new BlockPos(SITES.indexOf(site) * REGION, HUB_Y, 0);
	}

	public static BlockPos console(String site) {
		return hub(site).offset(0, 1, -3);
	}

	static Vec3 arrival(String site) {
		return Vec3.atBottomCenterOf(hub(site).offset(0, 1, 2));
	}

	/** The site whose region a position in the outpost dimension lies in. */
	public static String siteAt(BlockPos pos) {
		int i = Math.floorDiv(pos.getX() + REGION / 2, REGION);
		return i >= 0 && i < SITES.size() ? SITES.get(i) : "";
	}

	// ---------------------------------------------------------------- founding (from the mothership's crane)
	/** The mothership's crane console offers this where a station can stand. */
	public static boolean siteHere(MinecraftServer server) {
		return SITES.contains(Mothership.get(server).station());
	}

	/** The mothership's panel for the station at its site: found one, or go aboard. */
	public static void mothershipPanel(ServerLevel level, BlockPos pos, ServerPlayer player) {
		MinecraftServer server = level.getServer();
		String site = Mothership.get(server).station();
		if (!SITES.contains(site)) {
			return;
		}
		Stations s = get(server);
		Station st = s.stations.get(site);
		ConsolePanel panel = ConsolePanel.of(Component.translatable("station.intersolarsystem.title", place(site)));
		if (st != null && st.ready()) {
			panel.sub(Component.translatable("station.intersolarsystem.summary", st.built.size(), Module.values().length))
					.line(ConsolePanel.Tone.INFO, Component.translatable("station.intersolarsystem.aboard_hint"));
			panel.primary(Component.translatable("station.intersolarsystem.go_aboard"), () -> {
				if (near(player, pos)) {
					board(server, player, site);
				}
			});
		} else if (st != null) {
			panel.sub(Component.translatable("station.intersolarsystem.hub_building",
					st.index * 100 / Math.max(1, Blueprint.of("station_core").size())));
		} else {
			panel.sub(Component.translatable("station.intersolarsystem.found_sub"))
					.line(ConsolePanel.Tone.INFO, Component.translatable("station.intersolarsystem.found_info"));
			boolean all = carried(panel, player, CORE);
			panel.gap().line(ConsolePanel.Tone.HINT, Component.translatable("station.intersolarsystem.from_inventory"));
			if (all) {
				panel.primary(Component.translatable("station.intersolarsystem.found"), () -> {
					if (near(player, pos) && s.stations.get(site) == null && take(player, CORE)) {
						s.found(server, site);
					}
				});
			}
		}
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** Starts the hub at a site (the crane lays it over the next minute). */
	public Station found(MinecraftServer server, String site) {
		Station st = new Station(site);
		st.lastDay = now(server) / DAY;
		st.building = -2;
		st.index = 0;
		stations.put(site, st);
		setDirty();
		broadcast(server, Component.translatable("station.intersolarsystem.founded", place(site))
				.withStyle(ChatFormatting.AQUA));
		return st;
	}

	/** Takes a player to a station's arrival pad. */
	public static void board(MinecraftServer server, ServerPlayer player, String site) {
		ServerLevel outpost = server.getLevel(ShipDimensions.OUTPOST);
		if (outpost == null) {
			return;
		}
		BlockPos hub = hub(site);
		outpost.getChunk(hub.getX() >> 4, hub.getZ() >> 4);
		player.teleport(new TeleportTransition(outpost, arrival(site), Vec3.ZERO, 180.0F, 0.0F,
				TeleportTransition.DO_NOTHING));
		hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/station_aboard");
	}

	// ---------------------------------------------------------------- the station's console
	public static void console(ServerLevel level, BlockPos pos, ServerPlayer player) {
		MinecraftServer server = level.getServer();
		String site = siteAt(pos);
		Station st = get(server).stations.get(site);
		if (st == null) {
			player.sendOverlayMessage(Component.translatable("station.intersolarsystem.no_station"));
			return;
		}
		get(server).catchUp(server, st);
		int[] power = st.power();
		ConsolePanel panel = ConsolePanel.of(Component.translatable("station.intersolarsystem.title", place(site)))
				.sub(Component.translatable("station.intersolarsystem.status", st.built.size(), Module.values().length,
						power[0], power[1], st.holdCount(), st.capacity()));
		if (st.building >= 0) {
			Module m = Module.values()[st.building];
			panel.bar(Component.translatable("station.intersolarsystem.crane_building", m.title()), st.index,
					Blueprint.of(m.blueprint()).size());
		}
		if (!st.powered && !st.built.isEmpty()) {
			panel.line(ConsolePanel.Tone.BAD, Component.translatable("station.intersolarsystem.power_short"));
		}
		if (st.built.contains(Module.REACTOR)) {
			panel.line(st.fuelDays > 0 ? ConsolePanel.Tone.TEXT : ConsolePanel.Tone.WARN,
					Component.translatable("station.intersolarsystem.fuel", st.fuelDays));
		}
		for (Module m : st.built) {
			if (st.faulty.contains(m)) {
				panel.line(ConsolePanel.Tone.BAD, Component.translatable("station.intersolarsystem.faulty", m.title()));
			} else {
				panel.bar(m.title(), 100 - st.wear(m), 100);
			}
		}
		if (st.built.isEmpty()) {
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("station.intersolarsystem.empty_hint"));
		}
		panel.button(Component.translatable("station.intersolarsystem.button.build"), () -> {
			if (near(player, pos)) {
				buildPanel(level, pos, player, st);
			}
		});
		panel.button(Component.translatable("station.intersolarsystem.button.service"), () -> {
			if (near(player, pos)) {
				servicePanel(level, pos, player, st);
			}
		});
		panel.button(Component.translatable("station.intersolarsystem.button.collect"), () -> {
			if (near(player, pos)) {
				get(server).collect(player, st);
				console(level, pos, player);
			}
		});
		panel.button(Component.translatable("station.intersolarsystem.button.travel"), () -> {
			if (near(player, pos)) {
				travelPanel(level, pos, player, st);
			}
		});
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	private static void buildPanel(ServerLevel level, BlockPos pos, ServerPlayer player, Station st) {
		MinecraftServer server = level.getServer();
		Module[] all = Module.values();
		if (st.built.size() == all.length) {
			ConsolePanel.of(Component.translatable("station.intersolarsystem.build_title"))
					.sub(Component.translatable("station.intersolarsystem.all_built"))
					.button(Component.translatable("panel.intersolarsystem.back"), () -> console(level, pos, player))
					.open(player);
			return;
		}
		while (st.built.contains(all[Math.floorMod(st.selected, all.length)])) {
			st.selected++;
		}
		Module m = all[Math.floorMod(st.selected, all.length)];
		ConsolePanel panel = ConsolePanel.of(Component.translatable("station.intersolarsystem.build_title"))
				.sub(m.title())
				.line(ConsolePanel.Tone.INFO, Component.translatable("station.intersolarsystem.effect." + m.id()));
		boolean all2 = carried(panel, player, m.needs());
		if (st.building != -1) {
			panel.line(ConsolePanel.Tone.WARN, Component.translatable("station.intersolarsystem.crane_busy"));
		} else if (all2) {
			panel.primary(Component.translatable("station.intersolarsystem.build"), () -> {
				if (near(player, pos) && st.building == -1 && !st.built.contains(m) && take(player, m.needs())) {
					st.building = m.ordinal();
					st.index = 0;
					get(server).setDirty();
					level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.7F);
					player.sendSystemMessage(Component.translatable("station.intersolarsystem.started", m.title())
							.withStyle(ChatFormatting.AQUA));
				}
			});
		}
		panel.button(Component.translatable("station.intersolarsystem.next_module"), () -> {
			st.selected++;
			buildPanel(level, pos, player, st);
		});
		panel.button(Component.translatable("panel.intersolarsystem.back"), () -> console(level, pos, player)).open(player);
	}

	private static void servicePanel(ServerLevel level, BlockPos pos, ServerPlayer player, Station st) {
		MinecraftServer server = level.getServer();
		ConsolePanel panel = ConsolePanel.of(Component.translatable("station.intersolarsystem.service_title"));
		Module broken = st.faulty.isEmpty() ? null : st.faulty.iterator().next();
		int kits = count(player, "intersolarsystem:repair_kit");
		int rods = count(player, "intersolarsystem:uranium_fuel_rod");
		panel.sub(Component.translatable("station.intersolarsystem.service_sub", kits, rods));
		if (broken != null) {
			panel.line(ConsolePanel.Tone.BAD, Component.translatable("station.intersolarsystem.fault." + broken.id()));
			if (kits > 0) {
				panel.primary(Component.translatable("station.intersolarsystem.repair", broken.title()), () -> {
					if (!near(player, pos)) {
						return;
					}
					ShipRepairBoards.openExternal(server, player, broken.board, 2 + Math.min(3, st.wear(broken) / 30),
							solved -> {
								if (solved && st.faulty.contains(broken) && take(player,
										List.of(new Need("intersolarsystem:repair_kit", 1)))) {
									st.faulty.remove(broken);
									st.wear.put(broken, 10);
									get(server).setDirty();
									player.sendSystemMessage(Component.translatable("station.intersolarsystem.repaired",
											broken.title()).withStyle(ChatFormatting.GREEN));
									hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player,
											"shiplife/station_repair");
								}
							});
				});
			} else {
				panel.line(ConsolePanel.Tone.WARN, Component.translatable("station.intersolarsystem.need_kit"));
			}
		} else {
			panel.line(ConsolePanel.Tone.GOOD, Component.translatable("station.intersolarsystem.no_faults"));
			if (kits > 0 && st.wear.values().stream().anyMatch(w -> w > 20)) {
				panel.button(Component.translatable("station.intersolarsystem.overhaul"), () -> {
					if (near(player, pos) && take(player, List.of(new Need("intersolarsystem:repair_kit", 1)))) {
						st.wear.replaceAll((k, w) -> Math.max(0, w - 40));
						get(server).setDirty();
						servicePanel(level, pos, player, st);
					}
				});
			}
		}
		if (st.built.contains(Module.REACTOR) && rods > 0) {
			panel.button(Component.translatable("station.intersolarsystem.refuel"), () -> {
				int n = Math.min(4, count(player, "intersolarsystem:uranium_fuel_rod"));
				if (near(player, pos) && n > 0 && take(player, List.of(new Need("intersolarsystem:uranium_fuel_rod", n)))) {
					st.fuelDays += n * ROD_DAYS;
					get(server).setDirty();
					servicePanel(level, pos, player, st);
				}
			});
		}
		if (st.works(Module.LIVING) || st.works(Module.MEDBAY)) {
			panel.button(Component.translatable("station.intersolarsystem.rest"), () -> {
				if (near(player, pos)) {
					rest(player, st);
				}
			});
		}
		panel.button(Component.translatable("panel.intersolarsystem.back"), () -> console(level, pos, player)).open(player);
	}

	/** A bunk (the living module) or the medbay: whole again, and the station is where the player wakes after death. */
	private static void rest(ServerPlayer player, Station st) {
		if (st.works(Module.LIVING)) {
			player.setHealth(player.getMaxHealth());
			player.getFoodData().eat(6, 0.6F);
			player.setRespawnPosition(new ServerPlayer.RespawnConfig(
					net.minecraft.world.level.storage.LevelData.RespawnData.of(ShipDimensions.OUTPOST,
							BlockPos.containing(arrival(st.site)), 180.0F, 0.0F), true), false);
		}
		if (st.works(Module.MEDBAY)) {
			player.setHealth(player.getMaxHealth());
			hu.kriwdi.intersolarsystem.body.Body.treat(player, true);
		}
		player.sendSystemMessage(Component.translatable(st.works(Module.MEDBAY) ? "station.intersolarsystem.rested_med"
				: "station.intersolarsystem.rested").withStyle(ChatFormatting.GREEN));
	}

	private static void travelPanel(ServerLevel level, BlockPos pos, ServerPlayer player, Station st) {
		MinecraftServer server = level.getServer();
		ConsolePanel panel = ConsolePanel.of(Component.translatable("station.intersolarsystem.travel_title"));
		String mothership = Mothership.get(server).station();
		boolean liftHere = st.site.equals(mothership);
		int fuel = count(player, "intersolarsystem:refined_fuel");
		panel.sub(Component.translatable("station.intersolarsystem.travel_sub", fuel));
		if (liftHere) {
			panel.primary(Component.translatable("station.intersolarsystem.to_mothership_free"), () -> {
				if (near(player, pos)) {
					toMothership(server, player);
				}
			});
		}
		if (!st.works(Module.DOCK)) {
			panel.line(ConsolePanel.Tone.WARN, Component.translatable("station.intersolarsystem.no_dock"));
		} else {
			if (!liftHere && !mothership.isEmpty()) {
				int cost = shuttleCost(st.site, mothership);
				panel.line(ConsolePanel.Tone.TEXT, Component.translatable("station.intersolarsystem.shuttle_line",
						Component.translatable("station.intersolarsystem.mothership"), place(mothership), cost));
				panel.button(Component.translatable("station.intersolarsystem.to_mothership"), () -> {
					if (near(player, pos) && take(player, List.of(new Need("intersolarsystem:refined_fuel", cost)))) {
						shuttleFx(level, player);
						toMothership(server, player);
					}
				});
			}
			int shown = 0;
			for (Station other : get(server).stations.values()) {
				if (other == st || !other.ready() || shown >= 3) {
					continue;
				}
				int cost = shuttleCost(st.site, other.site);
				panel.line(ConsolePanel.Tone.TEXT, Component.translatable("station.intersolarsystem.shuttle_line",
						Component.translatable("station.intersolarsystem.station"), place(other.site), cost));
				panel.button(place(other.site), () -> {
					if (near(player, pos) && take(player, List.of(new Need("intersolarsystem:refined_fuel", cost)))) {
						shuttleFx(level, player);
						board(server, player, other.site);
						hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/station_shuttle");
					}
				});
				shown++;
			}
		}
		panel.button(Component.translatable("panel.intersolarsystem.back"), () -> console(level, pos, player)).open(player);
	}

	/** Fuel for a shuttle hop: within a star's system by distance, across the gap between the stars a great deal. */
	public static int shuttleCost(String from, String to) {
		boolean a = from.startsWith("proxima");
		boolean b = to.startsWith("proxima") || to.equals("umbra_orbit");
		if (a != b) {
			return 24;
		}
		if (a) {
			return 2;
		}
		double au = Math.abs(au(from) - au(to));
		return Math.max(1, (int) Math.ceil(Math.sqrt(au) * 1.5));
	}

	private static double au(String site) {
		return switch (site) {
			case "earth_orbit", "moon_orbit" -> 1.0;
			case "mars_orbit" -> 1.52;
			case "jupiter_orbit" -> 5.2;
			case "saturn_orbit" -> 9.5;
			case "uranus_orbit" -> 19.2;
			case "neptune_orbit" -> 30.1;
			default -> 40.0;
		};
	}

	private static void shuttleFx(ServerLevel level, ServerPlayer player) {
		level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.6F);
	}

	private static void toMothership(MinecraftServer server, ServerPlayer player) {
		ServerLevel space = server.getLevel(ShipDimensions.MOTHERSHIP);
		if (space == null || !Mothership.get(server).built()) {
			return;
		}
		player.teleport(new TeleportTransition(space, Mothership.hangar(), Vec3.ZERO, player.getYRot(), 0.0F,
				TeleportTransition.DO_NOTHING));
	}

	// ---------------------------------------------------------------- the hold
	private void collect(ServerPlayer player, Station st) {
		catchUp(player.level().getServer(), st);
		int given = 0;
		for (var it = st.hold.entrySet().iterator(); it.hasNext();) {
			var e = it.next();
			Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(e.getKey()));
			int left = e.getValue();
			while (left > 0) {
				int n = Math.min(left, item.getDefaultMaxStackSize());
				ItemStack stack = new ItemStack(item, n);
				if (!player.getInventory().add(stack)) {
					left -= n - stack.getCount();
					break;
				}
				left -= n;
				given += n;
			}
			if (left <= 0) {
				it.remove();
			} else {
				e.setValue(left);
				break;
			}
		}
		if (st.labData > 0) {
			hu.kriwdi.intersolarsystem.science.LabBench.xp(player, st.labData);
			st.labData = 0;
		}
		setDirty();
		player.sendSystemMessage(Component.translatable(given > 0 ? "station.intersolarsystem.collected"
				: "station.intersolarsystem.hold_empty", given));
	}

	// ---------------------------------------------------------------- the days
	private void tick(MinecraftServer server) {
		ServerLevel outpost = server.getLevel(ShipDimensions.OUTPOST);
		for (Station st : stations.values()) {
			if (st.building != -1 && outpost != null) {
				crane(server, outpost, st);
			}
		}
		if (server.getTickCount() % 200 == 0) {
			for (Station st : stations.values()) {
				catchUp(server, st);
			}
		}
	}

	private void crane(MinecraftServer server, ServerLevel outpost, Station st) {
		String name = st.building == -2 ? "station_core" : Module.values()[st.building].blueprint();
		List<Blueprint.Entry> blocks = Blueprint.of(name);
		BlockPos origin = hub(st.site);
		for (int i = 0; i < BLOCKS_PER_TICK && st.index < blocks.size(); i++) {
			Blueprint.Entry e = blocks.get(st.index++);
			BlockPos p = Blueprint.place(origin, Rotation.NONE, e);
			outpost.getChunk(p.getX() >> 4, p.getZ() >> 4);
			outpost.setBlock(p, e.state(), Block.UPDATE_CLIENTS);
			if (i == 0 && st.index % 10 == 0) {
				outpost.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4,
						0.3, 0.3, 0.3, 0.05);
				outpost.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.5F, 0.7F);
			}
		}
		if (st.index >= blocks.size()) {
			if (st.building == -2) {
				broadcast(server, Component.translatable("station.intersolarsystem.hub_done", place(st.site))
						.withStyle(ChatFormatting.GREEN));
			} else {
				Module m = Module.values()[st.building];
				st.built.add(m);
				st.wear.put(m, 0);
				broadcast(server, Component.translatable("station.intersolarsystem.module_done", m.title(),
						place(st.site)).withStyle(ChatFormatting.GREEN));
				if (st.built.size() == Module.values().length) {
					for (ServerPlayer p : server.getPlayerList().getPlayers()) {
						hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(p, "shiplife/station_complete");
					}
				}
			}
			st.building = -1;
			st.index = 0;
		}
		setDirty();
	}

	/** Runs the days that passed since the station last ran (at most thirty at once). */
	void catchUp(MinecraftServer server, Station st) {
		long today = now(server) / DAY;
		if (st.lastDay < 0) {
			st.lastDay = today;
		}
		int days = 0;
		while (st.lastDay < today && days < 30) {
			st.lastDay++;
			days++;
			day(server, st, server.overworld().getRandom());
		}
		if (st.lastDay < today) {
			st.lastDay = today;
		}
		if (days > 0) {
			setDirty();
		}
	}

	/** One day aboard: power, wear and failures, then what the working modules make. */
	void day(MinecraftServer server, Station st, RandomSource r) {
		if (!st.ready() || st.built.isEmpty()) {
			return;
		}
		int[] power = st.power();
		if (st.works(Module.REACTOR) && st.fuelDays > 0) {
			st.fuelDays--;
		}
		boolean was = st.powered;
		st.powered = power[0] >= power[1];
		if (was && !st.powered) {
			broadcast(server, Component.translatable("station.intersolarsystem.alert.power", place(st.site))
					.withStyle(ChatFormatting.GOLD));
		}
		boolean shielded = st.works(Module.DEFENCE);
		for (Module m : st.built) {
			int w = Math.min(100, st.wear(m) + (shielded ? 1 + r.nextInt(2) : 2 + r.nextInt(4)));
			st.wear.put(m, w);
			if (st.faulty.contains(m) || w < 45) {
				continue;
			}
			float chance = (w - 40) / 160.0F * (shielded ? 0.5F : 1.0F);
			if (r.nextFloat() < chance) {
				st.faulty.add(m);
				broadcast(server, Component.translatable("station.intersolarsystem.alert.fault", place(st.site),
						Component.translatable("station.intersolarsystem.fault." + m.id())).withStyle(ChatFormatting.RED));
			}
		}
		// Without the defence mast, now and then a micrometeoroid hits a module outright.
		if (!shielded && r.nextInt(20) == 0) {
			Module hit = st.built.stream().skip(r.nextInt(st.built.size())).findFirst().orElse(null);
			if (hit != null && st.faulty.add(hit)) {
				broadcast(server, Component.translatable("station.intersolarsystem.alert.meteor", place(st.site),
						hit.title()).withStyle(ChatFormatting.RED));
			}
		}
		if (!st.powered) {
			return;
		}
		if (st.works(Module.GREENHOUSE)) {
			st.store("minecraft:bread", 3 + r.nextInt(3));
			st.store("minecraft:baked_potato", 2 + r.nextInt(3));
			st.store("minecraft:carrot", 2 + r.nextInt(3));
			st.store("intersolarsystem:oxygen_canister", 1);
			if (r.nextInt(4) == 0) {
				st.store("intersolarsystem:biosample", 1);
			}
		}
		if (st.works(Module.FACTORY)) {
			st.store("intersolarsystem:titanium_plate", 2);
			st.store("intersolarsystem:truss", 3);
			st.store("intersolarsystem:pipe", 2);
			st.store("intersolarsystem:cable", 2);
			if (r.nextInt(3) == 0) {
				st.store("intersolarsystem:salvaged_circuit", 1);
			}
		}
		if (st.works(Module.LAB)) {
			st.labData = Math.min(1_000, st.labData + 25 + (st.site.startsWith("proxima") ? 15 : 0));
		}
		if (st.works(Module.DOCK)) {
			st.store("intersolarsystem:oxygen_canister", 2);
			st.store("intersolarsystem:clean_water_canister", 2);
			st.store("intersolarsystem:refined_fuel", 1 + r.nextInt(2));
			if (r.nextInt(4) == 0) {
				st.store("intersolarsystem:repair_kit", 1);
			}
			if (r.nextInt(5) == 0) {
				st.store("intersolarsystem:medkit", 1);
			}
		}
		if (st.works(Module.MEDBAY) && r.nextInt(3) == 0) {
			st.store("intersolarsystem:medkit", 1);
		}
	}

	// ---------------------------------------------------------------- materials from the inventory
	/** Bars of what the player carries against the needs; whether everything is there. */
	static boolean carried(ConsolePanel panel, Player player, List<Need> needs) {
		boolean all = true;
		panel.header(Component.translatable("spaceport.intersolarsystem.panel.materials"));
		for (Need need : needs) {
			int have = Math.min(need.count(), count(player, need.item()));
			all &= have >= need.count();
			panel.bar(Spaceports.name(need.item()), have, need.count(), need.item());
		}
		return all;
	}

	static int count(Player player, String id) {
		Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
		int n = 0;
		Inventory inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(item)) {
				n += s.getCount();
			}
		}
		return n;
	}

	/** Takes every need from the player's inventory (all or nothing; creative players pay nothing). */
	static boolean take(Player player, List<Need> needs) {
		if (player.getAbilities().instabuild) {
			return true;
		}
		for (Need need : needs) {
			if (count(player, need.item()) < need.count()) {
				return false;
			}
		}
		Inventory inv = player.getInventory();
		for (Need need : needs) {
			Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(need.item()));
			int left = need.count();
			for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
				ItemStack s = inv.getItem(i);
				if (s.is(item)) {
					int n = Math.min(left, s.getCount());
					s.shrink(n);
					left -= n;
				}
			}
		}
		return true;
	}

	private static boolean near(ServerPlayer player, BlockPos pos) {
		return player.distanceToSqr(Vec3.atCenterOf(pos)) <= 64;
	}

	static Component place(String site) {
		String body = site.endsWith("_orbit") ? site.substring(0, site.length() - "_orbit".length()) : site;
		return Component.translatable("body.intersolarsystem." + body);
	}

	private static void broadcast(MinecraftServer server, Component message) {
		server.getPlayerList().getPlayers().forEach(p -> p.sendSystemMessage(message));
	}

	// ---------------------------------------------------------------- testing
	/** Testing: a finished station at a site with the given modules (the blocks placed at once). */
	public static Station testBuild(MinecraftServer server, String site, java.util.Set<Module> modules) {
		Stations s = get(server);
		Station st = s.stations.computeIfAbsent(site, Station::new);
		ServerLevel outpost = server.getLevel(ShipDimensions.OUTPOST);
		List<String> parts = new ArrayList<>();
		if (!st.ready()) {
			parts.add("station_core");
		}
		for (Module m : modules) {
			if (!st.built.contains(m)) {
				parts.add(m.blueprint());
				st.built.add(m);
				st.wear.put(m, 0);
			}
		}
		if (outpost != null) {
			for (String part : parts) {
				for (Blueprint.Entry e : Blueprint.of(part)) {
					BlockPos p = Blueprint.place(hub(site), Rotation.NONE, e);
					outpost.getChunk(p.getX() >> 4, p.getZ() >> 4);
					outpost.setBlock(p, e.state(), Block.UPDATE_CLIENTS);
				}
			}
		}
		st.building = -1;
		st.index = 0;
		st.lastDay = now(server) / DAY;
		s.setDirty();
		return st;
	}

	/** Testing: runs days at a station. */
	public static void testDays(MinecraftServer server, String site, int days, long seed) {
		Stations s = get(server);
		Station st = s.stations.get(site);
		RandomSource r = RandomSource.create(seed);
		for (int i = 0; i < days && st != null; i++) {
			s.day(server, st, r);
		}
		s.setDirty();
	}

	/** Testing: fuel and a fault cleared without the board. */
	public static void testService(MinecraftServer server, String site, int fuelDays) {
		Station st = get(server).stations.get(site);
		if (st != null) {
			st.fuelDays = fuelDays;
			st.faulty.clear();
			st.wear.replaceAll((k, w) -> 0);
			get(server).setDirty();
		}
	}

	public static void testCollect(ServerPlayer player, String site) {
		Station st = get(player.level().getServer()).stations.get(site);
		if (st != null) {
			get(player.level().getServer()).collect(player, st);
		}
	}

	// ---------------------------------------------------------------- saving
	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		ListTag list = new ListTag();
		for (Station st : stations.values()) {
			CompoundTag s = new CompoundTag();
			s.putString("site", st.site);
			s.putInt("building", st.building);
			s.putInt("index", st.index);
			s.putLong("last_day", st.lastDay);
			s.putInt("fuel", st.fuelDays);
			s.putInt("lab", st.labData);
			s.putBoolean("powered", st.powered);
			CompoundTag mods = new CompoundTag();
			for (Module m : st.built) {
				mods.putInt(m.id(), st.wear(m) + (st.faulty.contains(m) ? 1000 : 0));
			}
			s.put("modules", mods);
			CompoundTag hold = new CompoundTag();
			st.hold.forEach(hold::putInt);
			s.put("hold", hold);
			list.add(s);
		}
		t.put("stations", list);
		return t;
	}

	private static Stations load(CompoundTag t) {
		Stations out = new Stations();
		for (var e : t.getListOrEmpty("stations")) {
			if (!(e instanceof CompoundTag s)) {
				continue;
			}
			String site = s.getStringOr("site", "");
			if (!SITES.contains(site)) {
				continue;
			}
			Station st = new Station(site);
			st.building = s.getIntOr("building", -1);
			st.index = s.getIntOr("index", 0);
			st.lastDay = s.getLongOr("last_day", -1L);
			st.fuelDays = s.getIntOr("fuel", 0);
			st.labData = s.getIntOr("lab", 0);
			st.powered = s.getBooleanOr("powered", true);
			CompoundTag mods = s.getCompoundOrEmpty("modules");
			for (Module m : Module.values()) {
				if (mods.contains(m.id())) {
					int v = mods.getIntOr(m.id(), 0);
					st.built.add(m);
					st.wear.put(m, v % 1000);
					if (v >= 1000) {
						st.faulty.add(m);
					}
				}
			}
			CompoundTag hold = s.getCompoundOrEmpty("hold");
			for (String k : hold.keySet()) {
				st.hold.put(k, hold.getIntOr(k, 0));
			}
			out.stations.put(site, st);
		}
		return out;
	}
}
