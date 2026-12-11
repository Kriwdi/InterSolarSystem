package hu.kriwdi.intersolarsystem.vael;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;
import hu.kriwdi.intersolarsystem.spaceport.Blueprint;

/**
 * The last expedition: down Umbra's well in the Vael's horizon ship, which the Council lends only to Kin.
 *
 * <p>The ship hangs at three depths ({@link Zone}), each a deck in the {@code horizon} dimension: the photon ring,
 * where light itself orbits and the radiation is fierce outside the dome; the lensed deep, where the sky is the
 * whole universe bent round the dark, again and again; the horizon's edge, where the tides would pull a body apart
 * a few steps beyond the deck. Down there time runs slow: every second aboard is six, sixty or six hundred seconds
 * outside. The outside clock goes on for everyone else: the Earth's days turn, the stations keep working
 * ({@link #offset}), the Vael grow old. A clock on the screen shows both.
 *
 * <p>At the edge the expedition ends one of two ways: cross over (the crossing is the last thing anyone hears of
 * that voyager, and the Halo keeps a light for them) or turn back with what the Vael sent down the well long ago,
 * and bring it home.
 */
public final class HorizonExpedition extends SavedData {
	public static final ResourceKey<Level> HORIZON = ResourceKey.create(Registries.DIMENSION, ModIds.id("horizon"));
	public static final int DECK_Y = 100;
	/** How far from the deck's centre the dome shelters (the tides and the light take the rest). */
	public static final double SHELTER = 9.5;

	public enum Zone {
		RING("ring", 0, 6), LENS("lens", 4096, 60), EDGE("edge", 8192, 600);

		public final String id;
		public final int x;
		/** Seconds outside per second aboard. */
		public final int factor;

		Zone(String id, int x, int factor) {
			this.id = id;
			this.x = x;
			this.factor = factor;
		}

		public BlockPos deck() {
			return new BlockPos(x, DECK_Y, 0);
		}

		public Component title() {
			return Component.translatable("horizon.intersolarsystem.zone." + id);
		}

		/** The zone a position is in (the decks are far apart). */
		public static Zone at(double x) {
			Zone best = RING;
			for (Zone z : values()) {
				if (Math.abs(x - z.x) < Math.abs(x - best.x)) {
					best = z;
				}
			}
			return best;
		}
	}

	public static final Codec<HorizonExpedition> CODEC = CompoundTag.CODEC.xmap(HorizonExpedition::load,
			HorizonExpedition::save);
	public static final SavedDataType<HorizonExpedition> TYPE = new SavedDataType<>(ModIds.id("horizon"),
			HorizonExpedition::new, CODEC, null);

	/** Extra ticks the outside world has lived through while voyagers were deep in the well. */
	private long outside;
	private int built;
	private final Map<UUID, long[]> voyages = new HashMap<>();
	private final Map<UUID, String> endings = new HashMap<>();

	public static HorizonExpedition get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/** Ticks of outside time the deep voyages added (the stations count their days by it as well). */
	public static long offset(MinecraftServer server) {
		return get(server).outside;
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 0) {
				get(server).tick(server);
			}
		});
		// Died down the well: the body stays, the voyager wakes at home to find how long they were gone.
		net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register((old, now, alive) -> {
			HorizonExpedition h = get(now.level().getServer());
			long[] v = h.voyages.remove(now.getUUID());
			if (v != null && !now.level().dimension().equals(HORIZON)) {
				h.setDirty();
				report(now, v);
			} else if (v != null) {
				h.voyages.put(now.getUUID(), v);
			}
		});
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (level.dimension().equals(HORIZON) && level.getBlockState(hit.getBlockPos()).is(ModBlocks.NAVIGATION_CONSOLE)) {
				if (player instanceof ServerPlayer sp) {
					helm(sp, hit.getBlockPos());
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}

	// ---------------------------------------------------------------- boarding (from the Kin's panel at the Halo)
	public static boolean allowed(ServerPlayer player) {
		return VaelStanding.tier(player) == VaelStanding.Tier.KIN;
	}

	/** The Council's horizon ship: what it is, what it costs, and the way down. */
	public static void offer(ServerPlayer player) {
		ConsolePanel p = ConsolePanel.of(Component.translatable("horizon.intersolarsystem.title"))
				.sub(Component.translatable("horizon.intersolarsystem.offer_sub"));
		p.text(Component.translatable("horizon.intersolarsystem.offer_1"));
		p.line(Tone.WARN, Component.translatable("horizon.intersolarsystem.offer_2"));
		p.line(Tone.INFO, Component.translatable("horizon.intersolarsystem.offer_3"));
		String ending = get(player.level().getServer()).endings.get(player.getUUID());
		if (ending != null) {
			p.line(Tone.GOOD, Component.translatable("horizon.intersolarsystem.done_" + ending));
		}
		int cells = VaelPanels.count(player, VaelTech.SINGULARITY_CELL.asItem());
		p.bar(Component.translatable("horizon.intersolarsystem.cells", cells), Math.min(cells, 1), 1,
				"intersolarsystem:singularity_cell");
		if (allowed(player) && cells > 0) {
			p.primary(Component.translatable("horizon.intersolarsystem.descend"), () -> {
				if (allowed(player) && VaelPanels.take(player, VaelTech.SINGULARITY_CELL.asItem(), 1)) {
					descend(player, Zone.RING);
				}
			});
		}
		p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** Takes a voyager to a zone's deck (building the deck the first time). */
	public static void descend(ServerPlayer player, Zone zone) {
		MinecraftServer server = player.level().getServer();
		ServerLevel deep = server.getLevel(HORIZON);
		if (deep == null) {
			return;
		}
		HorizonExpedition h = get(server);
		ensureDeck(deep, zone);
		h.voyages.computeIfAbsent(player.getUUID(), k -> new long[] {0L, 0L});
		h.setDirty();
		player.teleport(new TeleportTransition(deep, Vec3.atBottomCenterOf(zone.deck().offset(0, 1, 3)), Vec3.ZERO,
				180.0F, 0.0F, TeleportTransition.DO_NOTHING));
		deep.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 0.5F);
		player.sendSystemMessage(Component.translatable("horizon.intersolarsystem.arrive." + zone.id)
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		ModAdvancements.award(player, "vael/horizon_" + zone.id);
	}

	/** Builds a zone's deck the first time anyone goes there. */
	public static void ensureDeck(ServerLevel deep, Zone zone) {
		HorizonExpedition h = get(deep.getServer());
		if ((h.built & (1 << zone.ordinal())) != 0) {
			return;
		}
		for (Blueprint.Entry e : Blueprint.of("station_horizon_deck")) {
			BlockPos p = Blueprint.place(zone.deck(), Rotation.NONE, e);
			deep.getChunk(p.getX() >> 4, p.getZ() >> 4);
			deep.setBlock(p, e.state(), Block.UPDATE_CLIENTS);
		}
		h.built |= 1 << zone.ordinal();
		h.setDirty();
	}

	/** The helm on each deck: deeper, back up, and at the edge the last choice. */
	static void helm(ServerPlayer player, BlockPos pos) {
		Zone zone = Zone.at(pos.getX());
		HorizonExpedition h = get(player.level().getServer());
		long[] v = h.voyages.getOrDefault(player.getUUID(), new long[] {0L, 0L});
		ConsolePanel p = ConsolePanel.of(Component.translatable("horizon.intersolarsystem.helm", zone.title()))
				.sub(Component.translatable("horizon.intersolarsystem.clock", clock(v[0]), days(v[1])));
		p.text(Component.translatable("horizon.intersolarsystem.zone_info." + zone.id));
		if (zone != Zone.EDGE) {
			Zone next = Zone.values()[zone.ordinal() + 1];
			p.line(Tone.WARN, Component.translatable("horizon.intersolarsystem.deeper_warn", next.factor));
			p.primary(Component.translatable("horizon.intersolarsystem.deeper", next.title()), () -> descend(player, next));
		} else {
			p.line(Tone.INFO, Component.translatable("horizon.intersolarsystem.choice"));
			p.button(Component.translatable("horizon.intersolarsystem.cross"), () -> end(player, "cross"));
			p.button(Component.translatable("horizon.intersolarsystem.return"), () -> end(player, "return"));
		}
		if (zone != Zone.EDGE) {
			p.button(Component.translatable("horizon.intersolarsystem.ascend"), () -> ascend(player, false));
		}
		p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** Back up the well to the Halo; the voyager learns how long they were gone. */
	static void ascend(ServerPlayer player, boolean quiet) {
		MinecraftServer server = player.level().getServer();
		HorizonExpedition h = get(server);
		long[] v = h.voyages.remove(player.getUUID());
		h.setDirty();
		ServerLevel umbra = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.UMBRA.dimension());
		if (umbra != null) {
			player.teleport(new TeleportTransition(umbra, Vec3.atBottomCenterOf(new BlockPos(0, UmbraStation.DECK_Y + 1, 6)),
					Vec3.ZERO, 0.0F, 0.0F, TeleportTransition.DO_NOTHING));
		}
		if (v != null && !quiet) {
			report(player, v);
		}
	}

	/** What the outside world went through: the clock, then a line on what that means. */
	static void report(ServerPlayer player, long[] v) {
		long outsideDays = v[1] / 24_000L;
		player.sendSystemMessage(Component.translatable("horizon.intersolarsystem.back", clock(v[0]), days(v[1]))
				.withStyle(ChatFormatting.GOLD));
		String key = outsideDays >= 3650 ? "decades" : outsideDays >= 365 ? "years" : outsideDays >= 30 ? "months"
				: outsideDays >= 1 ? "days" : "hours";
		player.sendSystemMessage(Component.translatable("horizon.intersolarsystem.aftermath." + key)
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		if (outsideDays >= 365) {
			ModAdvancements.award(player, "vael/horizon_years");
		}
	}

	/** The end of the expedition: the ending's text, then the Halo (and the world goes on). */
	static void end(ServerPlayer player, String ending) {
		MinecraftServer server = player.level().getServer();
		HorizonExpedition h = get(server);
		h.endings.put(player.getUUID(), ending);
		h.setDirty();
		long[] v = h.voyages.getOrDefault(player.getUUID(), new long[] {0L, 0L});
		ModAdvancements.award(player, "vael/ending_" + ending);
		hu.kriwdi.intersolarsystem.progress.ShipLog.record(server, "horizon", "@horizon.intersolarsystem.log." + ending);
		ascend(player, true);
		report(player, v);
		if (ending.equals("return")) {
			VaelStanding.change(player, 40, "horizon");
			server.getPlayerList().broadcastSystemMessage(Component.translatable("horizon.intersolarsystem.broadcast.return",
					player.getDisplayName()).withStyle(ChatFormatting.GOLD), false);
		} else {
			server.getPlayerList().broadcastSystemMessage(Component.translatable("horizon.intersolarsystem.broadcast.cross",
					player.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE), false);
		}
		ServerPlayNetworking.send(player, new hu.kriwdi.intersolarsystem.lore.LoreOpenPayload("terminal",
				"horizon_" + ending));
	}

	// ---------------------------------------------------------------- the slow clock and the well's dangers
	private void tick(MinecraftServer server) {
		ServerLevel deep = server.getLevel(HORIZON);
		if (deep == null) {
			return;
		}
		long added = 0;
		List<ServerPlayer> players = deep.players();
		for (ServerPlayer player : players) {
			Zone zone = Zone.at(player.getX());
			long[] v = voyages.computeIfAbsent(player.getUUID(), k -> new long[] {0L, 0L});
			v[0] += 20;
			v[1] += 20L * zone.factor;
			added = Math.max(added, 20L * (zone.factor - 1));
			player.sendOverlayMessage(Component.translatable("horizon.intersolarsystem.hud", zone.title(), clock(v[0]),
					days(v[1])).withStyle(ChatFormatting.LIGHT_PURPLE));
			double off = Math.hypot(player.getX() - zone.x, player.getZ());
			boolean outsideDome = off > SHELTER || player.getY() > DECK_Y + 8 || player.getY() < DECK_Y - 1;
			if (player.isCreative() || player.isSpectator()) {
				continue;
			}
			if (player.getY() < DECK_Y - 40) {
				// Fallen off the deck: the well takes what falls.
				player.hurtServer(deep, deep.damageSources().fellOutOfWorld(), 1000.0F);
				continue;
			}
			if (!outsideDome) {
				continue;
			}
			switch (zone) {
				case RING -> hu.kriwdi.intersolarsystem.body.Body.irradiate(player, 40.0F);
				case LENS -> {
					player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, false));
					hu.kriwdi.intersolarsystem.body.Body.irradiate(player, 10.0F);
				}
				case EDGE -> {
					// The tides: the feet pulled harder than the head.
					player.hurtServer(deep, deep.damageSources().magic(), 3.0F + (float) (off - SHELTER));
					player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2, false, false));
					deep.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 12,
							0.4, 0.8, 0.4, 0.05);
				}
			}
		}
		if (added > 0) {
			// The world outside lives through the voyager's seconds many times over: its days turn on.
			outside += added;
			ServerLevel overworld = server.overworld();
			long left = added;
			var clock = overworld.dimensionType().defaultClock();
			while (clock.isPresent() && left > 0) {
				int step = (int) Math.min(left, Integer.MAX_VALUE);
				overworld.clockManager().addTicks(clock.get(), step);
				left -= step;
			}
			setDirty();
		} else if (!players.isEmpty()) {
			setDirty();
		}
	}

	static String clock(long ticks) {
		long s = ticks / 20;
		return String.format(java.util.Locale.ROOT, "%d:%02d", s / 60, s % 60);
	}

	static Component days(long ticks) {
		long d = ticks / 24_000L;
		if (d >= 365) {
			return Component.translatable("horizon.intersolarsystem.years", String.format(java.util.Locale.ROOT, "%.1f",
					d / 365.25));
		}
		if (d >= 1) {
			return Component.translatable("horizon.intersolarsystem.days", d);
		}
		return Component.translatable("horizon.intersolarsystem.hours", ticks / 1000L);
	}

	// ---------------------------------------------------------------- testing
	public static long[] testVoyage(ServerPlayer player, Zone zone, int seconds) {
		descend(player, zone);
		HorizonExpedition h = get(player.level().getServer());
		for (int i = 0; i < seconds; i++) {
			h.tick(player.level().getServer());
		}
		return h.voyages.getOrDefault(player.getUUID(), new long[] {0L, 0L}).clone();
	}

	public static void testEnd(ServerPlayer player, String ending) {
		end(player, ending);
	}

	/** Whether anyone has ended the expedition yet (objectives). */
	public static boolean anyEnding(MinecraftServer server) {
		return !get(server).endings.isEmpty();
	}

	public static String ending(ServerPlayer player) {
		return get(player.level().getServer()).endings.get(player.getUUID());
	}

	// ---------------------------------------------------------------- saving
	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		t.putLong("outside", outside);
		t.putInt("built", built);
		CompoundTag ends = new CompoundTag();
		endings.forEach((k, v) -> ends.putString(k.toString(), v));
		t.put("endings", ends);
		CompoundTag voy = new CompoundTag();
		voyages.forEach((k, v) -> {
			CompoundTag c = new CompoundTag();
			c.putLong("aboard", v[0]);
			c.putLong("outside", v[1]);
			voy.put(k.toString(), c);
		});
		t.put("voyages", voy);
		return t;
	}

	private static HorizonExpedition load(CompoundTag t) {
		HorizonExpedition h = new HorizonExpedition();
		h.outside = t.getLongOr("outside", 0L);
		h.built = t.getIntOr("built", 0);
		CompoundTag ends = t.getCompoundOrEmpty("endings");
		for (String k : ends.keySet()) {
			try {
				h.endings.put(UUID.fromString(k), ends.getStringOr(k, "return"));
			} catch (IllegalArgumentException e) {
				// skip a bad key
			}
		}
		CompoundTag voy = t.getCompoundOrEmpty("voyages");
		for (String k : voy.keySet()) {
			try {
				CompoundTag c = voy.getCompoundOrEmpty(k);
				h.voyages.put(UUID.fromString(k), new long[] {c.getLongOr("aboard", 0L), c.getLongOr("outside", 0L)});
			} catch (IllegalArgumentException e) {
				// skip a bad key
			}
		}
		return h;
	}
}
