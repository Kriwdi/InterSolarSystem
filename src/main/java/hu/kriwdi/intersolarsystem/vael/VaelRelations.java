package hu.kriwdi.intersolarsystem.vael;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.creature.Creatures;
import hu.kriwdi.intersolarsystem.creature.Vael;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * How the Vael live with you: what they say as you pass (and so what you learn of their tongue), what they make of a
 * trade, and what they do about a blow or a theft.
 *
 * <p>A blow struck at a Vael costs 15 standing, a killing 60. Breaking open a container or Vael building on the station
 * or in the city (not in your own suite or penthouse) costs 8 or 3, if a Vael sees it: the first time in a day only
 * earns a warning. An Outcast is refused everywhere, and the wardens come: two at a time, while the Outcast stays on
 * the deck, until penance is done.
 */
public final class VaelRelations {
	public static final int STRUCK = 15;
	public static final int KILLED = 60;
	public static final int THEFT_CONTAINER = 8;
	public static final int THEFT_BLOCK = 3;
	private static final int WITNESS = 24;
	private static final double CITY = 660.0;
	private static final int WARDENS = 2;
	private static final int WARDEN_COOLDOWN = 600;
	private static final int SPEECH_MIN = 360;
	private static final int SPEECH_SPREAD = 480;
	private static final int WARNED_BIT = 5;

	private static final Map<UUID, Long> NEXT_SPEECH = new HashMap<>();
	private static final Map<UUID, Long> NEXT_WARDEN = new HashMap<>();

	private VaelRelations() {
	}

	public static void register() {
		VaelTech.register();
		VaelWrecks.register();
		ServerTickEvents.END_SERVER_TICK.register(VaelRelations::tick);
		net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
			dispatcher.register(net.minecraft.commands.Commands.literal("iss").then(
					net.minecraft.commands.Commands.literal("vael")
							.requires(net.minecraft.commands.Commands.hasPermission(
									net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
							.then(net.minecraft.commands.Commands.literal("standing").then(
									net.minecraft.commands.Commands.argument("value",
											com.mojang.brigadier.arguments.IntegerArgumentType.integer(-100, 400))
											.executes(c -> command(c.getSource(), "standing",
													com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,
															"value")))))
							.then(net.minecraft.commands.Commands.literal("stage").then(
									net.minecraft.commands.Commands.argument("value",
											com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 7))
											.executes(c -> command(c.getSource(), "stage",
													com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,
															"value")))))
							.then(net.minecraft.commands.Commands.literal("wreck").then(
									net.minecraft.commands.Commands.argument("value",
											com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 5))
											.executes(c -> command(c.getSource(), "wreck",
													com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,
															"value")))))
							.then(net.minecraft.commands.Commands.literal("forget")
									.executes(c -> command(c.getSource(), "forget", 0)))));
		});
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> {
			if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
				return !tamper(sp, sl, pos, state);
			}
			return true;
		});
	}

	/**
	 * Test command: sets the standing or the long-task stage, forgets the player, or takes them to a wreck (built
	 * first; 5 is the Tessaral).
	 */
	private static int command(net.minecraft.commands.CommandSourceStack source, String what, int value)
			throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		switch (what) {
			case "standing" -> VaelStanding.set(player, value);
			case "stage" -> VaelStanding.stage(player, value);
			case "forget" -> VaelStanding.forget(player);
			default -> {
				ServerLevel umbra = source.getServer().getLevel(Worlds.UMBRA.dimension());
				if (umbra == null) {
					return 0;
				}
				VaelWrecks.ensure(umbra, value);
				BlockPos at = VaelWrecks.site(umbra, value).socket();
				player.teleport(new net.minecraft.world.level.portal.TeleportTransition(umbra,
						net.minecraft.world.phys.Vec3.atBottomCenterOf(at.above()).add(0, 0, 1), net.minecraft.world.phys.Vec3.ZERO,
						player.getYRot(), 0.0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
			}
		}
		source.sendSuccess(() -> Component.literal("Vael: " + what + " " + value), true);
		return 1;
	}

	/** Forgets the timers when a world closes. */
	public static void reset() {
		NEXT_SPEECH.clear();
		NEXT_WARDEN.clear();
	}

	// ---- trades

	/** A trade made: a point of standing, up to six a day. */
	public static void traded(ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		if (e.tradeToday < VaelStanding.TRADE_CAP) {
			e.tradeToday++;
			VaelStanding.change(player, 1, null);
			player.sendOverlayMessage(Component.translatable("vael.intersolarsystem.standing.trade", e.tradeToday,
					VaelStanding.TRADE_CAP).withStyle(ChatFormatting.LIGHT_PURPLE));
		}
	}

	/** The share of the price a tier pays: dearer for strangers (more for the distrusted), less for friends. */
	public static float priceFactor(VaelStanding.Entry e) {
		return switch (e.tier()) {
			case OUTCAST -> 2.0F;
			case STRANGER -> e.rep() < 0 ? 1.5F : 1.25F;
			case VISITOR -> 1.0F;
			case GUEST -> 0.9F;
			case FRIEND -> 0.8F;
			case KIN -> 0.7F;
		};
	}

	// ---- offences

	/** A blow at a Vael (or its death) by a player. */
	public static void struck(ServerPlayer player, Vael vael, boolean killed) {
		if (player.isCreative()) {
			return;
		}
		VaelStanding.Entry e = VaelStanding.of(player);
		VaelStanding.Tier before = e.tier();
		if (vael.isWarden() && before == VaelStanding.Tier.OUTCAST && !killed) {
			// Fighting the wardens does not make an Outcast any more cast out than they are.
			return;
		}
		e.offences++;
		VaelStanding.change(player, -(killed ? KILLED : STRUCK), killed ? "killed" : "struck");
		alarm(player, vael.blockPosition());
	}

	/**
	 * Whether breaking (or lifting) a block here is a theft the Vael see; if so, the standing is taken (or the warning
	 * given). Returns true when the act should be stopped: never (a theft is still a theft), except that an Outcast
	 * cannot break into containers at all while a warden stands near.
	 */
	public static boolean tamper(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
		if (player.isCreative() || !onStation(level, pos)) {
			return false;
		}
		boolean container = level.getBlockEntity(pos) instanceof Container;
		boolean vaelMade = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().startsWith("vael_")
				|| state.getBlock() == hu.kriwdi.intersolarsystem.content.VaelBlocks.HABITAT_CONSOLE
				|| state.getBlock() == hu.kriwdi.intersolarsystem.content.VaelBlocks.FLARE_CRYSTAL;
		if (!container && !vaelMade) {
			return false;
		}
		if (ownGround(level, pos, player)) {
			return false;
		}
		if (level.getEntitiesOfClass(Vael.class, new AABB(pos).inflate(WITNESS), v -> v.isAlive()
				&& v.hasLineOfSight(player)).isEmpty()) {
			return false;
		}
		VaelStanding.Entry e = VaelStanding.of(player);
		if (!e.done(WARNED_BIT)) {
			e.doneToday |= 1 << WARNED_BIT;
			VaelStanding.touch(player);
			player.sendSystemMessage(Component.translatable("vael.intersolarsystem.theft.warning")
					.withStyle(ChatFormatting.GOLD));
			return false;
		}
		e.offences++;
		VaelStanding.change(player, -(container ? THEFT_CONTAINER : THEFT_BLOCK), "theft");
		return false;
	}

	/** On the Halo's deck or in its city (not out past the rim, where the wrecks are). */
	public static boolean onStation(Level level, BlockPos pos) {
		return level.dimension().equals(Worlds.UMBRA.dimension()) && Math.hypot(pos.getX(), pos.getZ()) < CITY
				&& pos.getY() > UmbraStation.DECK_Y - 30;
	}

	/** In a suite the player holds or in their penthouse. */
	static boolean ownGround(ServerLevel level, BlockPos pos, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		if (e.penthouseTower >= 0) {
			VaelPenthouse.Tower t = VaelPenthouse.tower(e.penthouseTower);
			if (Math.hypot(pos.getX() - t.x(), pos.getZ() - t.z()) < 7 && pos.getY() >= t.roof() - 1) {
				return true;
			}
		}
		return UmbraHomes.get(level.getServer()).ownsNear(level, pos, player.getUUID(), 9);
	}

	/** Everyone near looks round; the struck flee. */
	private static void alarm(ServerPlayer player, BlockPos at) {
		ServerLevel level = player.level();
		level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.NEUTRAL, 1.2F, 0.6F);
		for (Vael v : level.getEntitiesOfClass(Vael.class, new AABB(at).inflate(16), Vael::isAlive)) {
			v.getLookControl().setLookAt(player);
		}
	}

	// ---- the tick: speech, wardens

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 != 7) {
			return;
		}
		long now = server.overworld().getGameTime();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) {
				continue;
			}
			ServerLevel level = player.level();
			List<Vael> near = level.getEntitiesOfClass(Vael.class, player.getBoundingBox().inflate(7),
					v -> v.isAlive() && v.hasLineOfSight(player));
			if (!near.isEmpty() && now >= NEXT_SPEECH.getOrDefault(player.getUUID(), 0L)) {
				Vael speaker = near.get(level.getRandom().nextInt(near.size()));
				speak(player, speaker);
				NEXT_SPEECH.put(player.getUUID(), now + SPEECH_MIN + level.getRandom().nextInt(SPEECH_SPREAD));
			}
			VaelStanding.Entry e = VaelStanding.of(player);
			if (e.tier() == VaelStanding.Tier.OUTCAST) {
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/outcast");
				if (onStation(level, player.blockPosition())
						&& now >= NEXT_WARDEN.getOrDefault(player.getUUID(), 0L)) {
					summonWardens(player, level);
					NEXT_WARDEN.put(player.getUUID(), now + WARDEN_COOLDOWN);
				}
			}
		}
	}

	/** What a Vael says to a passing player, as the player reads it. */
	public static void speak(ServerPlayer player, Vael speaker) {
		VaelStanding.Entry e = VaelStanding.of(player);
		var random = player.getRandom();
		String phrase;
		if (speaker.isWarden() || e.tier() == VaelStanding.Tier.OUTCAST) {
			phrase = speaker.isWarden() ? "role.warden" : "hostile." + random.nextInt(2);
		} else if (random.nextFloat() < 0.35F) {
			phrase = "role." + speaker.roleName();
		} else if (random.nextFloat() < 0.3F) {
			phrase = greeting(e);
		} else {
			// The last two ambient lines are for those close to them.
			int n = e.tier().atLeast(VaelStanding.Tier.FRIEND) ? 10 : 8;
			phrase = "ambient." + random.nextInt(n);
		}
		Component said = VaelTongue.say(player, phrase, true);
		player.sendSystemMessage(Component.empty().append(speaker.getDisplayName().copy()
				.withStyle(ChatFormatting.DARK_PURPLE)).append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY))
				.append(said));
		speaker.playAmbientSound();
	}

	/** The greeting a player's tier earns. */
	public static String greeting(VaelStanding.Entry e) {
		return switch (e.tier()) {
			case OUTCAST -> "hostile.0";
			case STRANGER -> "greet.0";
			case VISITOR -> "greet.1";
			case GUEST -> "greet.2";
			case FRIEND -> "greet.3";
			case KIN -> "greet.4";
		};
	}

	/** Wardens out of the nearest lift or doorway: up to two near an Outcast. */
	static void summonWardens(ServerPlayer player, ServerLevel level) {
		long have = level.getEntitiesOfClass(Vael.class, player.getBoundingBox().inflate(48), Vael::isWarden).size();
		var random = player.getRandom();
		for (long n = have; n < WARDENS; n++) {
			for (int tries = 0; tries < 12; tries++) {
				double a = random.nextDouble() * Math.PI * 2;
				BlockPos at = BlockPos.containing(player.getX() + Math.cos(a) * 10, player.getY(), player.getZ()
						+ Math.sin(a) * 10);
				if (level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir()
						&& !level.getBlockState(at.below()).isAir()) {
					Vael w = Creatures.VAEL.create(level, EntitySpawnReason.EVENT);
					if (w == null) {
						return;
					}
					w.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
					w.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.EVENT, null);
					w.setRole(Vael.WARDEN);
					w.setTarget(player);
					level.addFreshEntity(w);
					level.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, w.getX(),
							w.getY() + 1, w.getZ(), 40, 0.3, 0.9, 0.3, 0.05);
					level.playSound(null, at, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.0F, 0.6F);
					break;
				}
			}
		}
		if (have < WARDENS) {
			player.sendSystemMessage(Component.translatable("vael.intersolarsystem.wardens")
					.withStyle(ChatFormatting.RED));
		}
	}
}
