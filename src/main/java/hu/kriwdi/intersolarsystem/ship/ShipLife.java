package hu.kriwdi.intersolarsystem.ship;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.content.ShipMachineBlock;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The ship as a place to live in on long flights: the air and the water the crew uses up, and how the reactor's
 * output is shared out.
 *
 * <ul>
 * <li><b>CO2:</b> every crew member aboard breathes out about {@link #BREATH} ppm a second while the ship flies. The
 * scrubber in the life support unit takes it out, as fast as the life support's share of power and its condition
 * allow; each cartridge (a level of the unit) is spent after {@link #FILTER_CAPACITY} ppm, and an empty unit only
 * scrubs a fifth. Crops on hydroponic trays aboard take some in as well (and grow faster under light). Too much CO2
 * slows, then sickens, then blinds and hurts. On the ground the ship is aired out.</li>
 * <li><b>Water:</b> the tank holds {@link #TANK} cL; each crew member uses {@link #DRINK} cL a second. The water
 * recycler gives back 85% while its membrane holds and it has power; the membrane wears. The tank is refilled at the
 * recycler (canisters, buckets, ice; polluted water only through a working membrane). With a dry tank the crew gets
 * hungry fast, then weak.</li>
 * <li><b>Power:</b> the reactor gives {@link #budget} units (4, plus up to 6 more by the fuel and energy condition),
 * shared between engine, shields, life support and the lab at the power panel. The engine's share sets the flight's
 * pace (and wears the reactor above the normal share); shields soften meteor hits and solar flares; life support
 * runs the scrubber, the recycler and the plant lights; the lab runs the analysers.</li>
 * </ul>
 */
public final class ShipLife extends SavedData {
	public static final int ENGINE = 0;
	public static final int SHIELD = 1;
	public static final int LIFE = 2;
	public static final int LAB = 3;
	public static final int CHANNELS = 4;
	public static final int MAX_SHARE = 6;
	public static final int[] DEFAULT_SHARES = {2, 1, 2, 0};

	public static final int BASELINE = 600;
	public static final int MAX_CO2 = 40000;
	public static final int BREATH = 12;
	public static final int SCRUB = 30;
	public static final int FILTER_CAPACITY = 18000;
	public static final int PLANT = 2;
	public static final int TANK = 12000;
	public static final int DRINK = 8;
	public static final int MEMBRANE_CAPACITY = 4000;

	private static final Codec<ShipLife> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.optionalFieldOf("co2", BASELINE).forGetter(l -> l.co2),
			Codec.INT.optionalFieldOf("water", TANK).forGetter(l -> l.water),
			Codec.INT.optionalFieldOf("filter_use", 0).forGetter(l -> l.filterUse),
			Codec.INT.optionalFieldOf("recycled", 0).forGetter(l -> l.recycled),
			Codec.INT.listOf().optionalFieldOf("shares", List.of(2, 1, 2, 0)).forGetter(l -> {
				List<Integer> out = new ArrayList<>();
				for (int s : l.shares) {
					out.add(s);
				}
				return out;
			})).apply(i, ShipLife::new));

	public static final SavedDataType<ShipLife> TYPE = new SavedDataType<>(ModIds.id("ship_life"), ShipLife::new,
			CODEC, null);

	private int co2;
	private int water;
	private int filterUse;
	private int recycled;
	private final int[] shares = DEFAULT_SHARES.clone();
	/** Fraction of a tick carried between seconds when the engine share speeds the flight up or slows it down. */
	private double paceCarry;

	/** Seconds each player has been without water (not saved: a reload is a mercy). */
	private static final Map<UUID, Integer> DRY = new HashMap<>();
	private static int plantCount;
	private static final List<BlockPos> PLANTS = new ArrayList<>();

	public ShipLife() {
		this(BASELINE, TANK, 0, 0, List.of(2, 1, 2, 0));
	}

	private ShipLife(int co2, int water, int filterUse, int recycled, List<Integer> shares) {
		this.co2 = co2;
		this.water = water;
		this.filterUse = filterUse;
		this.recycled = recycled;
		for (int c = 0; c < CHANNELS && c < shares.size(); c++) {
			this.shares[c] = Math.clamp(shares.get(c), 0, MAX_SHARE);
		}
	}

	public static ShipLife get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public int co2() {
		return co2;
	}

	public int water() {
		return water;
	}

	public int share(int channel) {
		return shares[channel];
	}

	public void setCo2(int value) {
		co2 = Math.clamp(value, 0, MAX_CO2);
		setDirty();
	}

	public void setWater(int value) {
		water = Math.clamp(value, 0, TANK);
		setDirty();
	}

	/** Adds water to the tank; returns how much went in. */
	public int fill(int centilitres) {
		int before = water;
		setWater(water + centilitres);
		return water - before;
	}

	/** Wears the recycler's membrane by {@code centilitres} of water; true when a membrane level is used up. */
	public boolean wear(int centilitres) {
		recycled += centilitres;
		setDirty();
		if (recycled >= MEMBRANE_CAPACITY) {
			recycled -= MEMBRANE_CAPACITY;
			return true;
		}
		return false;
	}

	/** Moves one unit of power to or from a channel; false when the reactor has nothing left or the share is at 0. */
	public boolean shift(MinecraftServer server, int channel, int delta) {
		int next = shares[channel] + delta;
		if (next < 0 || next > MAX_SHARE) {
			return false;
		}
		if (delta > 0 && used() + delta > budget(server)) {
			return false;
		}
		shares[channel] = next;
		setDirty();
		return true;
	}

	public void resetShares() {
		System.arraycopy(DEFAULT_SHARES, 0, shares, 0, CHANNELS);
		setDirty();
	}

	public int used() {
		int sum = 0;
		for (int s : shares) {
			sum += s;
		}
		return sum;
	}

	/** The reactor's output: 4 units, plus up to 6 by the fuel and energy condition. */
	public static int budget(MinecraftServer server) {
		return 4 + Math.round(6 * ShipStateAccess.get(server).condition(ShipSubsystem.FUEL_ENERGY) / 100f);
	}

	/** A channel's share as it really runs: when the shares add up to more than the reactor gives, all are cut. */
	public double effective(MinecraftServer server, int channel) {
		int used = used();
		int budget = budget(server);
		double cut = used > budget && used > 0 ? (double) budget / used : 1.0;
		return shares[channel] * cut;
	}

	/** The flight's pace: 0.8 with no engine share, 1.0 at the normal 2, up to 1.4 at 6. */
	public static double pace(MinecraftServer server) {
		return 0.8 + 0.1 * get(server).effective(server, ENGINE);
	}

	/** Damage to the hull from meteors and flares is multiplied by this: 1.25 unshielded, 1.0 at 1, 0.25 at 4+. */
	public static double shieldFactor(MinecraftServer server) {
		return Math.max(0.25, 1.25 - 0.25 * get(server).effective(server, SHIELD));
	}

	/** Life support's power: 1.0 at the normal share of 2, up to 2.0. */
	public static double lifeFactor(MinecraftServer server) {
		return Math.min(2.0, get(server).effective(server, LIFE) / 2.0);
	}

	/** The lab's power: 0 to 1 (the analysers need at least one unit). */
	public static double labFactor(MinecraftServer server) {
		return Math.min(1.0, get(server).effective(server, LAB) / 2.0);
	}

	// ---- Ticking.

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(Status.TYPE, Status.CODEC);
		ServerTickEvents.END_SERVER_TICK.register(ShipLife::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			DRY.clear();
			PLANTS.clear();
			plantCount = 0;
		});
	}

	private static void tick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		if (now % 20 != 7) {
			return;
		}
		ServerLevel interior = server.getLevel(ShipDimensions.INTERIOR);
		if (interior == null) {
			return;
		}
		ShipLife life = get(server);
		ShipState state = ShipStateAccess.get(server);
		List<ServerPlayer> crew = crew(interior);
		boolean flying = state.phase() != ShipFlightPhase.LANDED;
		if (now % 200 == 7) {
			scanPlants(interior);
		}
		if (flying) {
			life.breathe(server, interior, state, crew.size(), awake(crew));
			life.drink(server, interior, crew);
			life.pace(server, state);
			life.drawReactor(server, state, now);
		} else if (life.co2 > BASELINE) {
			// On the ground the hatch and the vents air the cabin out.
			life.setCo2(Math.max(BASELINE, life.co2 - 400));
		}
		for (ServerPlayer player : crew) {
			life.affect(player);
		}
		Status status = life.status(server, interior);
		for (ServerPlayer player : interior.players()) {
			ServerPlayNetworking.send(player, status);
		}
	}

	/** Players aboard who use air and water (spectators do not). */
	static List<ServerPlayer> crew(ServerLevel interior) {
		List<ServerPlayer> out = new ArrayList<>();
		for (ServerPlayer p : interior.players()) {
			if (p.isAlive() && !p.isSpectator()) {
				out.add(p);
			}
		}
		return out;
	}

	/** How many of the crew are awake (sleepers in a pod breathe a tenth). */
	private static double awake(List<ServerPlayer> crew) {
		double n = 0;
		for (ServerPlayer p : crew) {
			n += Hibernation.asleep(p) ? 0.1 : 1.0;
		}
		return n;
	}

	private void breathe(MinecraftServer server, ServerLevel interior, ShipState state, int crew, double breathing) {
		int next = co2 + (int) Math.round(BREATH * breathing);
		double power = lifeFactor(server);
		BlockPos unitPos = ShipInteriorBuilder.at(ShipInteriorLayout.capsule().lifeSupport());
		BlockState unit = interior.getBlockState(unitPos);
		boolean cartridge = unit.getBlock() instanceof ShipMachineBlock && unit.getValue(ShipMachineBlock.LEVEL) > 0;
		double scrub = SCRUB * power * state.condition(ShipSubsystem.LIFE_SUPPORT) / 100.0 * (cartridge ? 1.0 : 0.2);
		int taken = (int) Math.min(Math.max(0, next - 400), Math.round(scrub));
		next -= taken;
		if (cartridge) {
			filterUse += taken;
			if (filterUse >= FILTER_CAPACITY) {
				filterUse -= FILTER_CAPACITY;
				int level = unit.getValue(ShipMachineBlock.LEVEL);
				interior.setBlock(unitPos, unit.setValue(ShipMachineBlock.LEVEL, level - 1), Block.UPDATE_ALL);
				if (level - 1 <= 0) {
					ShipFlightController.broadcast(server,
							Component.translatable("message.intersolarsystem.life.filter_spent"));
				}
			}
		}
		// Plants: each takes some in, and grows faster in the light.
		next -= (int) Math.round(Math.min(plantCount, 24) * PLANT * Math.min(1.0, power + 0.25));
		var random = interior.getRandom();
		for (BlockPos pos : PLANTS) {
			BlockState plant = interior.getBlockState(pos);
			if (random.nextDouble() < 0.06 * power && plant.is(BlockTags.CROPS)) {
				plant.randomTick(interior, pos, random);
			}
		}
		if (crew == 0 && next > BASELINE) {
			next -= 50; // an empty ship settles slowly
		}
		setCo2(Math.max(400, next));
	}

	private void drink(MinecraftServer server, ServerLevel interior, List<ServerPlayer> crew) {
		if (crew.isEmpty()) {
			return;
		}
		int use = (int) Math.round(DRINK * awake(crew));
		BlockPos recyclerPos = ShipInteriorBuilder.at(ShipInteriorLayout.capsule().recycler());
		BlockState recycler = interior.getBlockState(recyclerPos);
		boolean membrane = recycler.getBlock() instanceof ShipMachineBlock
				&& recycler.getValue(ShipMachineBlock.LEVEL) > 0;
		int back = membrane ? (int) Math.floor(use * 0.85 * Math.min(1.0, lifeFactor(server))) : 0;
		int before = water;
		setWater(water - use + back);
		if (back > 0) {
			recycled += back;
			if (recycled >= MEMBRANE_CAPACITY) {
				recycled -= MEMBRANE_CAPACITY;
				int level = recycler.getValue(ShipMachineBlock.LEVEL);
				interior.setBlock(recyclerPos, recycler.setValue(ShipMachineBlock.LEVEL, level - 1), Block.UPDATE_ALL);
				if (level - 1 <= 0) {
					ShipFlightController.broadcast(server,
							Component.translatable("message.intersolarsystem.life.membrane_spent"));
				}
			}
		}
		if (before > TANK / 10 && water <= TANK / 10) {
			ShipFlightController.broadcast(server, Component.translatable("message.intersolarsystem.life.water_low"));
		}
	}

	/** The engine's share speeds the flight up or slows it down by moving the start of the flight phase. */
	private void pace(MinecraftServer server, ShipState state) {
		if (state.phase() != ShipFlightPhase.FLIGHT) {
			paceCarry = 0;
			return;
		}
		double sleeping = Hibernation.allAsleep(server) ? Hibernation.SPEEDUP - 1.0 : 0.0;
		paceCarry += 20 * (pace(server) - 1.0 + sleeping);
		long whole = (long) paceCarry;
		if (whole != 0 && state.shiftPhaseStart(whole, server.overworld().getGameTime())) {
			paceCarry -= whole;
		}
	}

	/** Above the normal engine share the reactor wears: a point of fuel and energy a minute for each unit over 2. */
	private void drawReactor(MinecraftServer server, ShipState state, long now) {
		if (now % 1200 != 7 || state.phase() != ShipFlightPhase.FLIGHT) {
			return;
		}
		int over = (int) Math.floor(effective(server, ENGINE)) - DEFAULT_SHARES[ENGINE];
		if (over > 0) {
			state.setCondition(ShipSubsystem.FUEL_ENERGY, state.condition(ShipSubsystem.FUEL_ENERGY) - over);
		}
	}

	private void affect(ServerPlayer player) {
		if (player.isCreative()) {
			return;
		}
		if (co2 > 5000) {
			player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, co2 > 15000 ? 1 : 0, false, false, true));
		}
		if (co2 > 10000) {
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, false, true));
			if (player.getRandom().nextInt(6) == 0) {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, false, true));
			}
		}
		if (co2 > 20000) {
			if (player.getRandom().nextInt(4) == 0) {
				player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, true));
			}
			player.hurtServer(player.level(), player.damageSources().drown(), 1.0F);
		}
		if (co2 > 5000 && player.tickCount % 400 < 20) {
			player.sendOverlayMessage(Component.translatable("message.intersolarsystem.life.co2_high", co2));
		}
		if (water <= 0 && !Hibernation.asleep(player)) {
			int dry = DRY.merge(player.getUUID(), 1, Integer::sum);
			player.causeFoodExhaustion(0.4F);
			if (dry > 90) {
				player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, false, true));
				player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 0, false, false, true));
			}
			if (dry % 60 == 1) {
				player.sendOverlayMessage(Component.translatable("message.intersolarsystem.life.thirsty"));
			}
		} else {
			DRY.remove(player.getUUID());
		}
	}

	/** Crops standing on hydroponic trays inside the ship (and its wing). */
	private static void scanPlants(ServerLevel interior) {
		PLANTS.clear();
		BlockPos a = ShipDimensions.ANCHOR;
		for (BlockPos pos : BlockPos.betweenClosed(a.offset(0, 1, 0), a.offset(ShipWing.X1 + 1, ShipInteriorLayout.SIZE_Y,
				ShipInteriorLayout.SIZE_Z))) {
			BlockState s = interior.getBlockState(pos);
			if (s.is(BlockTags.CROPS) && interior.getBlockState(pos.below())
					.is(hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.HYDROPONIC_TRAY)) {
				PLANTS.add(pos.immutable());
			}
		}
		plantCount = PLANTS.size();
	}

	public static int plants() {
		return plantCount;
	}

	/** Filter use and membrane wear, as percentages of one cartridge / one membrane level. */
	public int filterPercent() {
		return 100 * filterUse / FILTER_CAPACITY;
	}

	public int membranePercent() {
		return 100 * recycled / MEMBRANE_CAPACITY;
	}

	Status status(MinecraftServer server, ServerLevel interior) {
		return new Status(co2, water, TANK, plantCount, Hibernation.allAsleep(server) ? 1 : 0);
	}

	/** One second of life support, run by the smoke test with a given crew size. */
	public void simulate(MinecraftServer server, int crewSize) {
		ServerLevel interior = server.getLevel(ShipDimensions.INTERIOR);
		breathe(server, interior, ShipStateAccess.get(server), crewSize, crewSize);
	}

	/** Server -> client: the cabin air and the water tank, once a second while aboard. */
	public record Status(int co2, int water, int tank, int plants, int sleeping) implements CustomPacketPayload {
		public static final Type<Status> TYPE = new Type<>(ModIds.id("ship_life"));
		public static final StreamCodec<ByteBuf, Status> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT,
				Status::co2, ByteBufCodecs.VAR_INT, Status::water, ByteBufCodecs.VAR_INT, Status::tank,
				ByteBufCodecs.VAR_INT, Status::plants, ByteBufCodecs.VAR_INT, Status::sleeping, Status::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
