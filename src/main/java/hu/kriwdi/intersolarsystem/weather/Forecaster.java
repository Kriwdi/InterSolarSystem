package hu.kriwdi.intersolarsystem.weather;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.MarsWeather;
import hu.kriwdi.intersolarsystem.space.PlanetHazards;
import hu.kriwdi.intersolarsystem.spaceport.VoyageEvents;

/**
 * The storm forecaster: a little barometric mast and radio receiver that takes the feeds the old satellites and the
 * ship's own sensors still send. Carried in the inventory, or placed within ten blocks (on the ship, in a base), it
 * puts a countdown on the HUD to the next danger of the world you are on: an acid-rain front on Earth (or ash, snow,
 * fallout), the dust storm on Mars, Mercury's solar flares, the ring storms in Saturn's rings, the solar storm out on a
 * mothership voyage. Clicked, it reads out every forecast it can hear.
 */
public final class Forecaster extends Block {
	private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 15, 12);

	public static final Block BLOCK = ModBlocks.registerExternal("storm_forecaster", Forecaster::new,
			BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 4));

	/** Server -> client each second while a forecaster is near: the hazard ("" none), 0 none / 1 coming / 2 now. */
	public record Payload(String hazard, int state, int seconds) implements CustomPacketPayload {
		public static final Type<Payload> TYPE = new Type<>(ModIds.id("forecast"));
		public static final StreamCodec<ByteBuf, Payload> CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, Payload::hazard, ByteBufCodecs.VAR_INT, Payload::state, ByteBufCodecs.VAR_INT,
				Payload::seconds, Payload::new);
		/** Sent once when the player no longer has a forecaster: hide the countdown. */
		public static final Payload NONE = new Payload("", -1, 0);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private static final Map<UUID, Boolean> HAD = new HashMap<>();
	private static final Map<UUID, Boolean> NEAR = new HashMap<>();

	public Forecaster(BlockBehaviour.Properties properties) {
		super(properties);
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(Payload.TYPE, Payload.CODEC);
		ServerTickEvents.END_SERVER_TICK.register(Forecaster::tick);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			report(sp);
			level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
		}
		return InteractionResult.SUCCESS;
	}

	// ---------------------------------------------------------------- what is coming where
	/** The hazard of the player's world: {key, state, seconds}. */
	static Payload forecast(ServerPlayer player) {
		ServerLevel level = player.level();
		MinecraftServer server = level.getServer();
		long now = level.getGameTime();
		var dim = level.dimension();
		if (dim.equals(Level.OVERWORLD)) {
			EarthWeather w = EarthWeather.get(server);
			long t = server.overworld().getGameTime();
			if (w.front() != Front.CLEAR && t < w.end()) {
				return new Payload(w.front().key("name"), 2, secs(w.end() - t));
			}
			if (w.nextStart() >= 0 && w.next() != Front.CLEAR) {
				return new Payload(w.next().key("name"), 1, secs(w.nextStart() - t));
			}
			return new Payload("forecast.intersolarsystem.hazard.calm", 0, 0);
		}
		if (dim.equals(ShipDimensions.MARS)) {
			if (MarsWeather.storming(now)) {
				return new Payload("forecast.intersolarsystem.hazard.dust_storm", 2, secs(MarsWeather.stormEnd() - now));
			}
			long next = MarsWeather.nextStorm();
			return next > now ? new Payload("forecast.intersolarsystem.hazard.dust_storm", 1, secs(next - now))
					: new Payload("forecast.intersolarsystem.hazard.calm", 0, 0);
		}
		String body = hu.kriwdi.intersolarsystem.space.Worlds.byDimension(dim).map(w -> w.body()).orElse("");
		if (body.equals("mercury")) {
			return scheduled("forecast.intersolarsystem.hazard.solar_flare", now, false);
		}
		if (body.equals("saturn_rings")) {
			return scheduled("forecast.intersolarsystem.hazard.ring_storm", now, true);
		}
		if (dim.equals(ShipDimensions.MOTHERSHIP) || dim.equals(ShipDimensions.ORBIT)
				|| dim.equals(ShipDimensions.INTERIOR)) {
			long t = server.overworld().getGameTime();
			if (VoyageEvents.storming(t)) {
				return new Payload("forecast.intersolarsystem.hazard.solar_storm", 2, secs(VoyageEvents.stormLeft(t)));
			}
			if (VoyageEvents.stormWarning(t)) {
				return new Payload("forecast.intersolarsystem.hazard.solar_storm", 1, secs(VoyageEvents.stormLeft(t)));
			}
			return new Payload("forecast.intersolarsystem.hazard.quiet_space", 0, 0);
		}
		return new Payload("forecast.intersolarsystem.hazard.no_feed", 0, 0);
	}

	/** Mercury's flares and the ring storms run on a fixed schedule: look ahead (up to 40 minutes) for the change. */
	private static Payload scheduled(String key, long now, boolean rings) {
		boolean on = (rings ? PlanetHazards.ringStorm(now) : PlanetHazards.flare(now)) == 2;
		for (long t = now + 20; t < now + 48_000; t += 20) {
			boolean s = (rings ? PlanetHazards.ringStorm(t) : PlanetHazards.flare(t)) == 2;
			if (s != on) {
				return new Payload(key, on ? 2 : 1, secs(t - now));
			}
		}
		return new Payload(key, 0, 0);
	}

	private static int secs(long ticks) {
		return (int) Math.max(0, ticks / 20);
	}

	// ---------------------------------------------------------------- who has one
	private static boolean carries(ServerPlayer player) {
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(BLOCK.asItem())) {
				return true;
			}
		}
		return false;
	}

	private static boolean near(ServerPlayer player) {
		BlockPos at = player.blockPosition();
		for (BlockPos p : BlockPos.betweenClosed(at.offset(-10, -4, -10), at.offset(10, 4, 10))) {
			if (player.level().getBlockState(p).is(BLOCK)) {
				return true;
			}
		}
		return false;
	}

	private static void tick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		if (now % 20 != 0) {
			return;
		}
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			UUID id = p.getUUID();
			if (now % 100 == 0 || !NEAR.containsKey(id)) {
				NEAR.put(id, near(p));
			}
			boolean has = carries(p) || NEAR.getOrDefault(id, false);
			if (has) {
				ServerPlayNetworking.send(p, forecast(p));
			} else if (HAD.getOrDefault(id, false)) {
				ServerPlayNetworking.send(p, Payload.NONE);
			}
			HAD.put(id, has);
		}
	}

	/** Every forecast it can hear, read out. */
	static void report(ServerPlayer player) {
		var panel = hu.kriwdi.intersolarsystem.core.ConsolePanel.of(
				Component.translatable("block.intersolarsystem.storm_forecaster"));
		Payload here = forecast(player);
		panel.sub(Component.translatable("forecast.intersolarsystem.here"));
		panel.line(here.state() == 2 ? hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.BAD
				: here.state() == 1 ? hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.INFO
				: hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.GOOD, line(here));
		panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.INFO,
				Component.translatable("forecast.intersolarsystem.earth_feed").append(" ")
						.append(EarthWeather.forecast(player.level().getServer()).copy().withStyle(ChatFormatting.GRAY)));
		panel.line(hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone.INFO,
				Component.translatable("forecast.intersolarsystem.how"));
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** One forecast as a line: "Dust storm in 3:12", "Dust storm: 1:40 left", "Calm". */
	public static Component line(Payload p) {
		Component name = Component.translatable(p.hazard());
		String time = String.format(java.util.Locale.ROOT, "%d:%02d", p.seconds() / 60, p.seconds() % 60);
		return switch (p.state()) {
			case 2 -> Component.translatable("forecast.intersolarsystem.now", name, time);
			case 1 -> Component.translatable("forecast.intersolarsystem.coming", name, time);
			default -> name;
		};
	}
}
