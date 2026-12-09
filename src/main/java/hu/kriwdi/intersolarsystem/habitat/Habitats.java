package hu.kriwdi.intersolarsystem.habitat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.ModSounds;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.salvage.MachineStore;
import hu.kriwdi.intersolarsystem.salvage.Machines;
import hu.kriwdi.intersolarsystem.salvage.PowerGrid;
import hu.kriwdi.intersolarsystem.space.SpaceEnvironment;

/**
 * Pressurised habitats. Every second each oxygen generator floods the room it stands in: the air spreads to every
 * block that is not a full block (doors, slabs, panes, cables and open hatches let it through). A room that closes
 * within {@link #MAX_VOLUME} blocks is sealed; one that does not leaks.
 *
 * <p>In a sealed room the generator splits water into oxygen (power from its grid, {@link #MAKE} m³ a second at full
 * power, one unit of water a cubic metre) until the room is at full pressure. The air seeps away slowly through the
 * hull ({@link #SEEP}), each person breathes some ({@link #BREATH}), and every ripe-growing crop on a hydroponic tray
 * gives some back ({@link #PLANT}). Generators sharing a room share its air.
 *
 * <p>Inside a pressurised room (half pressure or more) the air is breathable: no suit needed, the suit's tank refills,
 * the room is heated, and its hull takes the edge off the radiation. Break a wall and the air rushes out through the
 * hole in a few seconds, dragging loose people with it, while the alarm sounds.
 *
 * <p>Pressure and water are kept in the generator's {@link MachineStore} entry (charge: pressure ×1000; fuel: water;
 * progress: water used, thousandths); the rooms themselves are worked out again each second.
 */
public final class Habitats {
	public static final int MAX_VOLUME = 1500;
	public static final int WATER_MAX = 4000;
	static final float MAKE = 2.0F;
	static final float SEEP = 0.08F;
	static final float BREATH = 0.03F;
	static final float PLANT = 0.03F;
	/** A breached room loses this much pressure a second. */
	static final float VENT = 0.34F;
	public static final float GEN_KW = 3.0F;
	public static final float IDLE_KW = 0.4F;

	/** A room as flooded from a generator. {@code leak}: where the air gets out (null if unknown or sealed). */
	public record Room(Set<Long> cells, boolean sealed, BlockPos leak) {
		public int volume() {
			return cells.size();
		}

		public boolean contains(BlockPos pos) {
			return cells.contains(pos.asLong());
		}
	}

	/** A generator's room and the pressure in it, as of the last second. */
	private record State(String dimension, BlockPos generator, Room room, float pressure, int people, int plants) {
	}

	private static final Map<String, State> STATES = new HashMap<>();
	private static final Set<UUID> INSIDE = new HashSet<>();

	private Habitats() {
	}

	public static void register() {
		HabitatBlocks.initialize();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 7) {
				tick(server);
			}
		});
	}

	// ---------------------------------------------------------------- queries
	public static boolean airless(ServerLevel level) {
		return SpaceEnvironment.airless(level.dimension());
	}

	/** Whether a block keeps air in: any full block. */
	public static boolean seals(ServerLevel level, BlockPos pos, BlockState state) {
		return state.isCollisionShapeFullBlock(level, pos);
	}

	/**
	 * Whether a spot is inside a habitat with air: sealed, at half pressure or more (on a world with air of its own:
	 * sealed with its generator running, so the air is filtered).
	 */
	public static boolean pressurized(ServerLevel level, BlockPos pos) {
		State s = at(level, pos);
		return s != null;
	}

	private static State at(ServerLevel level, BlockPos pos) {
		String dim = level.dimension().identifier().toString();
		long key = pos.asLong();
		for (State s : STATES.values()) {
			if (s.dimension.equals(dim) && s.room.sealed() && s.pressure >= 0.5F && s.room.cells().contains(key)) {
				return s;
			}
		}
		return null;
	}

	/** The pressure at a spot (0..1), 0 outside every habitat. */
	public static float pressureAt(ServerLevel level, BlockPos pos) {
		String dim = level.dimension().identifier().toString();
		long key = pos.asLong();
		float best = 0.0F;
		for (State s : STATES.values()) {
			if (s.dimension.equals(dim) && s.room.cells().contains(key)) {
				best = Math.max(best, s.room.sealed() ? s.pressure : 0.0F);
			}
		}
		return best;
	}

	/** What a generator draws: full power while it has water to split and the room is short of air. */
	public static float demand(ServerLevel level, BlockPos pos) {
		State s = STATES.get(MachineStore.key(level.dimension(), pos));
		MachineStore.Machine m = MachineStore.get(level.getServer()).peek(level.dimension(), pos);
		if (s == null || m == null || !airless(level)) {
			return IDLE_KW;
		}
		return s.room.sealed() && s.pressure < 0.999F && m.fuel > 0 ? GEN_KW : IDLE_KW;
	}

	/** How many units of water an item gives the generator (one unit: a cubic metre of oxygen). */
	public static int waterIn(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		if (stack.is(ModItems.CLEAN_WATER_CANISTER)) {
			return 250;
		}
		if (stack.is(ModItems.POLLUTED_WATER_CANISTER)) {
			return 200;
		}
		if (stack.is(Items.BLUE_ICE)) {
			return 900;
		}
		if (stack.is(Items.PACKED_ICE)) {
			return 300;
		}
		if (stack.is(Items.ICE)) {
			return 100;
		}
		if (stack.is(Items.SNOW_BLOCK)) {
			return 40;
		}
		if (stack.is(Items.SNOWBALL)) {
			return 10;
		}
		if (stack.getItem() instanceof BlockItem block) {
			String path = BuiltInRegistries.BLOCK.getKey(block.getBlock()).getPath();
			// Water ice from the worlds out there (not the frozen nitrogen, methane or carbon dioxide).
			if (path.endsWith("_ice") && !path.startsWith("nitrogen") && !path.startsWith("methane")) {
				return 100;
			}
		}
		return 0;
	}

	// ---------------------------------------------------------------- the rooms
	/** Floods the room around {@code start}. {@code before}: the room as it was, to find the hole if it now leaks. */
	public static Room fill(ServerLevel level, BlockPos start, Room before) {
		Set<Long> cells = new HashSet<>();
		ArrayDeque<BlockPos> open = new ArrayDeque<>();
		cells.add(start.asLong());
		open.add(start);
		BlockPos leak = null;
		boolean sealed = true;
		while (!open.isEmpty()) {
			BlockPos pos = open.poll();
			for (Direction d : Direction.values()) {
				BlockPos next = pos.relative(d);
				long key = next.asLong();
				if (cells.contains(key)) {
					continue;
				}
				if (next.getY() < level.getMinY() || next.getY() > level.getMaxY() || !level.isLoaded(next)) {
					sealed = false;
					leak = leak == null ? pos : leak;
					continue;
				}
				if (seals(level, next, level.getBlockState(next))) {
					continue;
				}
				cells.add(key);
				if (leak == null && before != null && before.sealed() && !before.cells().contains(key)) {
					// The first breath of air outside the old walls: that is where the hole is.
					leak = pos;
				}
				if (cells.size() > MAX_VOLUME) {
					return new Room(cells, false, leak);
				}
				open.add(next);
			}
		}
		return new Room(cells, sealed, sealed ? null : leak);
	}

	private static void tick(MinecraftServer server) {
		MachineStore store = MachineStore.get(server);
		Set<String> seen = new HashSet<>();
		for (ServerLevel level : server.getAllLevels()) {
			String dim = level.dimension().identifier().toString();
			List<String> gens = new ArrayList<>();
			for (String key : store.machines().keySet()) {
				if (MachineStore.dimension(key).equals(dim)) {
					BlockPos pos = MachineStore.pos(key);
					if (level.isLoaded(pos) && level.getBlockState(pos).is(HabitatBlocks.OXYGEN_GENERATOR)) {
						gens.add(key);
					}
				}
			}
			// Group the generators by room.
			List<List<String>> groups = new ArrayList<>();
			List<Room> rooms = new ArrayList<>();
			for (String key : gens) {
				BlockPos pos = MachineStore.pos(key);
				int found = -1;
				for (int i = 0; i < rooms.size(); i++) {
					if (rooms.get(i).contains(pos)) {
						found = i;
						break;
					}
				}
				if (found >= 0) {
					groups.get(found).add(key);
					continue;
				}
				State old = STATES.get(key);
				rooms.add(fill(level, pos, old == null ? null : old.room));
				groups.add(new ArrayList<>(List.of(key)));
			}
			for (int i = 0; i < rooms.size(); i++) {
				update(level, store, groups.get(i), rooms.get(i));
				seen.addAll(groups.get(i));
			}
		}
		STATES.keySet().retainAll(seen);
		players(server);
	}

	private static void update(ServerLevel level, MachineStore store, List<String> keys, Room room) {
		List<MachineStore.Machine> machines = new ArrayList<>();
		float pressure = 0.0F;
		boolean wasSealed = false;
		float wasPressure = 0.0F;
		for (String key : keys) {
			MachineStore.Machine m = store.machine(level.dimension(), MachineStore.pos(key));
			machines.add(m);
			pressure += m.charge / 1000.0F;
			State old = STATES.get(key);
			if (old != null) {
				wasSealed |= old.room.sealed();
				wasPressure = Math.max(wasPressure, old.pressure);
			}
		}
		pressure /= keys.size();
		int people = 0;
		for (ServerPlayer p : level.players()) {
			if (!p.isSpectator() && (room.contains(p.blockPosition()) || room.contains(p.blockPosition().above()))) {
				people++;
			}
		}
		int plants = 0;
		for (long cell : room.cells()) {
			BlockPos pos = BlockPos.of(cell);
			if (level.getBlockState(pos).getBlock() instanceof CropBlock
					&& level.getBlockState(pos.below()).is(HabitatBlocks.HYDROPONIC_TRAY)) {
				plants++;
			}
		}
		if (!airless(level)) {
			// Outside air is breathable: the room is at pressure; the generator only filters it.
			pressure = 1.0F;
		} else if (!room.sealed()) {
			if (wasPressure > 0.02F) {
				breach(level, keys, room, wasSealed, wasPressure);
			}
			pressure = Math.max(0.0F, pressure - VENT);
		} else {
			float volume = room.volume();
			float losses = SEEP + BREATH * people - PLANT * plants;
			float made = 0.0F;
			for (int i = 0; i < keys.size(); i++) {
				MachineStore.Machine m = machines.get(i);
				float power = Machines.supplied(level, MachineStore.pos(keys.get(i)));
				if (m.fuel <= 0 || power <= 0.0F) {
					continue;
				}
				float want = Math.max(0.0F, (1.0F - pressure) * volume + losses - made);
				float make = Math.min(MAKE * power, want);
				made += make;
				m.progress += Math.round(make * 1000.0F);
				m.fuel = Math.max(0, m.fuel - m.progress / 1000);
				m.progress %= 1000;
			}
			pressure = Mth.clamp(pressure + (made - losses) / volume, 0.0F, 1.0F);
		}
		for (int i = 0; i < keys.size(); i++) {
			machines.get(i).charge = Math.round(pressure * 1000.0F);
			STATES.put(keys.get(i), new State(level.dimension().identifier().toString(), MachineStore.pos(keys.get(i)),
					room, pressure, people, plants));
		}
		store.markDirty();
	}

	/** The air rushes out: alarm, a jet of vapour at the hole, and whoever is loose is pulled towards it. */
	private static void breach(ServerLevel level, List<String> keys, Room room, boolean justNow, float pressure) {
		BlockPos gen = MachineStore.pos(keys.get(0));
		level.playSound(null, gen, ModSounds.OXYGEN_ALARM, SoundSource.BLOCKS, 1.2F, 1.0F);
		BlockPos leak = room.leak();
		if (leak == null) {
			return;
		}
		Vec3 hole = Vec3.atCenterOf(leak);
		level.playSound(null, leak, ModSounds.SUIT_LEAK, SoundSource.BLOCKS, 1.5F, 0.5F + pressure * 0.4F);
		level.sendParticles(ParticleTypes.CLOUD, hole.x, hole.y, hole.z, (int) (25 * pressure), 0.3, 0.3, 0.3, 0.15);
		level.sendParticles(ParticleTypes.POOF, hole.x, hole.y, hole.z, 6, 0.2, 0.2, 0.2, 0.05);
		for (ServerPlayer p : level.players()) {
			if (p.isSpectator() || p.position().distanceTo(hole) > 24) {
				continue;
			}
			if (justNow) {
				p.sendSystemMessage(Component.translatable("habitat.intersolarsystem.breach", leak.getX(), leak.getY(),
						leak.getZ()).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
			}
			Vec3 to = hole.subtract(p.position());
			double d = to.length();
			if (d > 0.5 && d < 12) {
				Vec3 pull = to.normalize().scale(0.35 * pressure * (1.0 - d / 12.0) + 0.05);
				p.setDeltaMovement(p.getDeltaMovement().add(pull.x, pull.y * 0.5, pull.z));
				p.needsSync = true;
				p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
			}
		}
	}

	/** Says so when a player steps into or out of the air. */
	private static void players(MinecraftServer server) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			ServerLevel level = p.level();
			boolean in = airless(level) && pressurized(level, p.blockPosition());
			if (in && INSIDE.add(p.getUUID())) {
				p.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.entered",
						Math.round(100 * pressureAt(level, p.blockPosition()))).withStyle(ChatFormatting.AQUA));
			} else if (!in && INSIDE.remove(p.getUUID())) {
				p.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.left")
						.withStyle(ChatFormatting.GOLD));
			}
		}
	}

	// ---------------------------------------------------------------- the generator
	static void feed(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack stack) {
		Machines.enlist(level, pos);
		MachineStore store = MachineStore.get(level.getServer());
		MachineStore.Machine m = store.machine(level.dimension(), pos);
		int per = waterIn(stack);
		int take = Math.min(stack.getCount(), (WATER_MAX - m.fuel) / per);
		if (take <= 0) {
			player.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.water_full"));
			return;
		}
		boolean canister = stack.is(ModItems.CLEAN_WATER_CANISTER) || stack.is(ModItems.POLLUTED_WATER_CANISTER);
		m.fuel += take * per;
		if (!player.getAbilities().instabuild) {
			stack.shrink(take);
			if (canister) {
				ItemStack empty = new ItemStack(ModItems.WATER_CANISTER, take);
				if (!player.getInventory().add(empty)) {
					player.spawnAtLocation(level, empty);
				}
			}
		}
		store.markDirty();
		level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.1F);
		player.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.water_added", take * per, m.fuel,
				WATER_MAX));
	}

	/** The generator's panel: the room, the pressure, the water, the power. */
	static void panel(ServerLevel level, BlockPos pos, ServerPlayer player) {
		Machines.enlist(level, pos);
		MachineStore store = MachineStore.get(level.getServer());
		MachineStore.Machine m = store.machine(level.dimension(), pos);
		State s = STATES.get(MachineStore.key(level.dimension(), pos));
		ConsolePanel p = ConsolePanel.of(Component.translatable("block.intersolarsystem.oxygen_generator"));
		if (s == null) {
			p.sub(Component.translatable("habitat.intersolarsystem.panel.starting"));
		} else if (!airless(level)) {
			p.sub(Component.translatable("habitat.intersolarsystem.panel.outside_air"));
			p.check(s.room.sealed(), Component.translatable(s.room.sealed() ? "habitat.intersolarsystem.panel.sealed"
					: "habitat.intersolarsystem.panel.open", s.room.volume()));
		} else if (s.room.sealed()) {
			p.sub(Component.translatable("habitat.intersolarsystem.panel.sealed", s.room.volume()));
		} else {
			p.sub(Component.translatable("habitat.intersolarsystem.panel.open", s.room.volume()));
			if (s.room.leak() != null) {
				BlockPos l = s.room.leak();
				p.line(Tone.BAD, Component.translatable("habitat.intersolarsystem.panel.leak", l.getX(), l.getY(), l.getZ()));
			}
		}
		float pressure = s == null ? m.charge / 1000.0F : s.pressure;
		p.bar(Component.translatable("habitat.intersolarsystem.panel.pressure", Math.round(pressure * 100)),
				Math.round(pressure * 100), 100, "minecraft:glass_bottle");
		p.bar(Component.translatable("habitat.intersolarsystem.panel.water", m.fuel, WATER_MAX), m.fuel, WATER_MAX,
				"minecraft:blue_ice");
		float power = Machines.supplied(level, pos);
		PowerGrid grid = PowerGrid.trace(level, pos);
		p.bar(Component.translatable("habitat.intersolarsystem.panel.power", Math.round(power * 100),
				String.format("%.1f", grid.capacity(level, store)), String.format("%.1f", demand(level, pos))),
				Math.round(power * 100), 100, "intersolarsystem:solar_panel");
		if (s != null) {
			p.line(Tone.INFO, Component.translatable("habitat.intersolarsystem.panel.life", s.people, s.plants));
			if (airless(level) && s.room.sealed()) {
				float use = SEEP + BREATH * s.people - PLANT * s.plants;
				p.line(Tone.TEXT, Component.translatable("habitat.intersolarsystem.panel.use",
						String.format("%.2f", Math.max(0.0F, use)),
						use <= 0.0F ? "∞" : String.valueOf(Math.round(m.fuel / use / 60.0F))));
			}
		}
		if (m.fuel <= 0) {
			p.line(Tone.WARN, Component.translatable("habitat.intersolarsystem.panel.no_water"));
		}
		if (power <= 0.0F) {
			p.line(Tone.WARN, Component.translatable("habitat.intersolarsystem.panel.no_power"));
		}
		p.line(Tone.HINT, Component.translatable("habitat.intersolarsystem.panel.hint"));
		p.button(Component.translatable("camp.intersolarsystem.close"), () -> {
		});
		p.open(player);
	}

	// ---------------------------------------------------------------- radiation from an RTG
	/** The dose rate (mSv/s) from RTGs within three blocks: 0.4 at arm's length, falling with the square of distance. */
	public static float rtgDose(ServerLevel level, BlockPos pos) {
		float dose = 0.0F;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 3, 3))) {
			if (level.getBlockState(p).is(hu.kriwdi.intersolarsystem.content.UrbanBlocks.RTG)) {
				double d2 = Math.max(1.0, p.distToCenterSqr(Vec3.atBottomCenterOf(pos).add(0, 1, 0)));
				dose += (float) (0.4 / d2);
			}
		}
		return dose;
	}

	/** Test hook: the room and pressure a generator last saw. */
	public static Room roomForTest(ServerLevel level, BlockPos generator) {
		State s = STATES.get(MachineStore.key(level.dimension(), generator));
		return s == null ? null : s.room;
	}

	/** Test hook: one second of every habitat at once. */
	public static void tickForTest(MinecraftServer server) {
		tick(server);
	}
}
