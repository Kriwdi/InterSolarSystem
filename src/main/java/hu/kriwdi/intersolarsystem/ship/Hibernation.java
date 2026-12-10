package hu.kriwdi.intersolarsystem.ship;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.spaceport.Mothership;

/**
 * Hibernation pods (the cryo pod, aboard the ship or the mothership). A sleeper blacks out where they lie: held in
 * place, breathing a tenth of the air, eating a fraction of the food, and the body still drifting in zero g. When
 * everyone aboard sleeps, the voyage runs three times as fast; otherwise only the sleeper skips ahead. Anyone awake can
 * open a sleeper's pod and wake them; a sleeper wakes themselves by sneaking, when hurt, or at the arrival.
 * <p>
 * Pods wear: a minute of sleep costs a point of condition. Below a quarter a pod may fault mid-sleep and throw its
 * sleeper out sick (nausea, weakness, a wasted body); a power fault aboard does the same to every pod. A repair kit
 * brings a pod back to full. The cabins found adrift have pods that are nearly gone.
 */
public final class Hibernation {
	public static final double SPEEDUP = 3.0;
	/** Below this a pod may fault. */
	public static final int WORN = 25;
	/** The chance a worn pod faults, per minute asleep. */
	public static final double FAULT_CHANCE = 0.06;
	/** Food: one point every this many ticks asleep (awake, a point lasts a few hundred ticks of activity). */
	public static final int FOOD_TICKS = 4800;

	private record Sleep(ResourceKey<Level> level, BlockPos pod, Vec3 at, long since, int food) {
	}

	private static final Map<UUID, Sleep> SLEEPERS = new HashMap<>();
	private static boolean announced;

	private Hibernation() {
	}

	public static boolean asleep(ServerPlayer player) {
		return SLEEPERS.containsKey(player.getUUID());
	}

	/** Everyone on the server who is playing is asleep (and there is someone). */
	public static boolean allAsleep(MinecraftServer server) {
		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		int playing = 0;
		for (ServerPlayer p : players) {
			if (p.isSpectator()) {
				continue;
			}
			playing++;
			if (!asleep(p)) {
				return false;
			}
		}
		return playing > 0;
	}

	public static int sleepers() {
		return SLEEPERS.size();
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!level.getBlockState(hit.getBlockPos()).is(UrbanBlocks.CRYO_POD) || !aboard(level)) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer sp) {
				panel(sp, hit.getBlockPos());
			}
			return InteractionResult.SUCCESS;
		});
		ServerTickEvents.END_SERVER_TICK.register(Hibernation::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SLEEPERS.remove(handler.getPlayer().getUUID()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			SLEEPERS.clear();
			announced = false;
		});
	}

	/** The pods that count: in the ship's interior and aboard the mothership. */
	public static boolean aboard(Level level) {
		return level.dimension() == ShipDimensions.INTERIOR || level.dimension() == ShipDimensions.MOTHERSHIP;
	}

	private static ServerPlayer sleeperIn(MinecraftServer server, ResourceKey<Level> level, BlockPos pod) {
		for (Map.Entry<UUID, Sleep> e : SLEEPERS.entrySet()) {
			if (e.getValue().level() == level && e.getValue().pod().equals(pod)) {
				return server.getPlayerList().getPlayer(e.getKey());
			}
		}
		return null;
	}

	/** The pod's panel: its condition, who sleeps in it, and what can be done. */
	private static void panel(ServerPlayer player, BlockPos pod) {
		MinecraftServer server = player.level().getServer();
		ServerLevel level = (ServerLevel) player.level();
		int condition = Pods.get(server).condition(level.dimension(), pod);
		ServerPlayer inside = sleeperIn(server, level.dimension(), pod);
		ConsolePanel panel = ConsolePanel.of(Component.translatable("hibernation.intersolarsystem.title"))
				.sub(Component.translatable("hibernation.intersolarsystem.sub"))
				.bar(Component.translatable("hibernation.intersolarsystem.condition", condition), condition, 100, "intersolarsystem:cryo_pod");
		if (condition < WORN) {
			panel.line(ConsolePanel.Tone.BAD, Component.translatable("hibernation.intersolarsystem.worn"));
		}
		Mothership m = Mothership.get(server);
		boolean all = allAsleep(server);
		panel.line(ConsolePanel.Tone.INFO, Component.translatable(m.target().isEmpty()
				? "hibernation.intersolarsystem.at_rest" : "hibernation.intersolarsystem.travelling",
				(int) SPEEDUP));
		if (SLEEPERS.size() > 0) {
			panel.line(all ? ConsolePanel.Tone.GOOD : ConsolePanel.Tone.HINT,
					Component.translatable("hibernation.intersolarsystem.asleep", SLEEPERS.size(),
							server.getPlayerList().getPlayerCount()));
		}
		if (inside != null) {
			panel.line(ConsolePanel.Tone.WARN, Component.translatable("hibernation.intersolarsystem.occupied",
					inside.getDisplayName()));
			panel.primary(Component.translatable("hibernation.intersolarsystem.wake", inside.getDisplayName()),
					() -> wake(inside, false, "woken"));
		} else {
			panel.primary(Component.translatable("hibernation.intersolarsystem.sleep"), () -> sleep(player, pod));
		}
		if (condition < 100) {
			boolean kit = player.getInventory().contains(new ItemStack(ModItems.REPAIR_KIT));
			panel.check(kit, Component.translatable("hibernation.intersolarsystem.repair_needs"));
			if (kit) {
				panel.button(Component.translatable("hibernation.intersolarsystem.repair"), () -> repair(player, pod));
			}
		}
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	private static void repair(ServerPlayer player, BlockPos pod) {
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(ModItems.REPAIR_KIT)) {
				inv.getItem(i).shrink(1);
				Pods.get(player.level().getServer()).set(player.level().dimension(), pod, 100);
				player.sendSystemMessage(Component.translatable("hibernation.intersolarsystem.repaired")
						.withStyle(ChatFormatting.GREEN));
				return;
			}
		}
	}

	/** Into the pod: the lid closes and the lights go out. */
	public static void sleep(ServerPlayer player, BlockPos pod) {
		if (asleep(player) || !aboard(player.level())) {
			return;
		}
		if (player.getFoodData().getFoodLevel() < 6) {
			player.sendSystemMessage(Component.translatable("hibernation.intersolarsystem.too_hungry")
					.withStyle(ChatFormatting.RED));
			return;
		}
		MinecraftServer server = player.level().getServer();
		SLEEPERS.put(player.getUUID(), new Sleep(player.level().dimension(), pod.immutable(), player.position(),
				server.overworld().getGameTime(), player.getFoodData().getFoodLevel()));
		blackout(player);
		player.sendSystemMessage(Component.translatable("hibernation.intersolarsystem.sleeping")
				.withStyle(ChatFormatting.AQUA));
		ShipLog.record(server, "sleep", player.getName().getString());
	}

	private static void blackout(ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, false));
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, false));
		player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 6, false, false, false));
	}

	/**
	 * Out of the pod. A clean wake leaves a short haze; a fault (or a power cut) throws the sleeper out sick.
	 * {@code why}: woken (by someone), self, hurt, arrival, fault, power.
	 */
	public static void wake(ServerPlayer player, boolean faulty, String why) {
		Sleep sleep = SLEEPERS.remove(player.getUUID());
		if (sleep == null) {
			return;
		}
		MinecraftServer server = player.level().getServer();
		long slept = server.overworld().getGameTime() - sleep.since();
		player.removeEffect(MobEffects.DARKNESS);
		player.removeEffect(MobEffects.BLINDNESS);
		player.removeEffect(MobEffects.SLOWNESS);
		player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, true));
		player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 0, false, false, true));
		if (faulty) {
			player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 400, 0, false, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1800, 1, false, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 1200, 1, false, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 1200, 1, false, false, true));
			player.getFoodData().setFoodLevel(Math.max(1, player.getFoodData().getFoodLevel() - 6));
			player.hurtServer((ServerLevel) player.level(), player.damageSources().generic(), 4.0F);
			ShipLog.record(server, "pod_fault", player.getName().getString());
		}
		player.sendSystemMessage(Component.translatable("hibernation.intersolarsystem.woke." + why,
				Math.max(1, slept / 1200)).withStyle(faulty ? ChatFormatting.RED : ChatFormatting.AQUA));
		ShipLog.record(server, "wake", player.getName().getString(), String.valueOf(Math.max(1, slept / 1200)));
	}

	/** At the arrival every sleeper aboard is brought round. */
	public static void wakeAll(MinecraftServer server, String why) {
		for (UUID id : List.copyOf(SLEEPERS.keySet())) {
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			if (p != null) {
				wake(p, false, why);
			}
		}
	}

	private static void tick(MinecraftServer server) {
		if (SLEEPERS.isEmpty()) {
			announced = false;
			return;
		}
		long now = server.overworld().getGameTime();
		Mothership m = Mothership.get(server);
		boolean power = m.fault().equals("power");
		for (Iterator<Map.Entry<UUID, Sleep>> it = SLEEPERS.entrySet().iterator(); it.hasNext();) {
			Map.Entry<UUID, Sleep> e = it.next();
			ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
			Sleep s = e.getValue();
			if (p == null || p.isRemoved() || p.level().dimension() != s.level() || !p.isAlive()) {
				it.remove();
				continue;
			}
			// Held in the pod.
			if (p.position().distanceToSqr(s.at()) > 0.04) {
				p.teleportTo(s.at().x, s.at().y, s.at().z);
			}
			p.setDeltaMovement(Vec3.ZERO);
			if (now % 20 != 0) {
				continue;
			}
			ServerLevel level = (ServerLevel) p.level();
			blackout(p);
			// Metabolism slowed: the food the sleeper went in with lasts many times longer.
			int food = s.food() - (int) ((now - s.since()) / FOOD_TICKS);
			if (p.getFoodData().getFoodLevel() < food) {
				p.getFoodData().setFoodLevel(Math.max(1, food));
			}
			if (now % 100 == 0) {
				p.sendOverlayMessage(Component.translatable("hibernation.intersolarsystem.overlay",
						(now - s.since()) / 1200).withStyle(ChatFormatting.DARK_AQUA));
			}
		}
		if (now % 20 != 0) {
			return;
		}
		// Wakes: sneaking (after a few seconds), hurt, the pod gone, or a fault.
		for (UUID id : List.copyOf(SLEEPERS.keySet())) {
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			Sleep s = SLEEPERS.get(id);
			if (p == null || s == null) {
				continue;
			}
			ServerLevel level = (ServerLevel) p.level();
			if (!level.getBlockState(s.pod()).is(UrbanBlocks.CRYO_POD)) {
				wake(p, true, "fault");
			} else if (p.hurtTime > 0) {
				wake(p, false, "hurt");
			} else if (p.isShiftKeyDown() && now - s.since() > 60) {
				wake(p, false, "self");
			} else if (power) {
				wake(p, true, "power");
			} else if ((now - s.since()) % 1200 == 0 && now > s.since()) {
				Pods pods = Pods.get(server);
				int c = pods.condition(level.dimension(), s.pod());
				pods.set(level.dimension(), s.pod(), Math.max(0, c - 1));
				if (c - 1 < WORN && level.getRandom().nextDouble() < FAULT_CHANCE * (1.0 + (WORN - c) / 10.0)) {
					wake(p, true, "fault");
				}
			}
		}
		// Everyone asleep: the voyage slips by (Mothership shortens its leg; ShipLife speeds the small ship).
		if (allAsleep(server)) {
			if (!m.target().isEmpty()) {
				m.shorten((long) (20 * (SPEEDUP - 1.0)), now);
				if (!announced) {
					announced = true;
					ShipLog.record(server, "all_asleep");
				}
			}
		} else {
			announced = false;
		}
	}

	/** The pods' condition, per dimension and position (100 unless worn or found adrift). */
	public static final class Pods extends SavedData {
		private static final Codec<Pods> CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(Pods::new,
				p -> p.wear);
		public static final SavedDataType<Pods> TYPE = new SavedDataType<>(ModIds.id("cryo_pods"), Pods::new, CODEC,
				null);

		private final Map<String, Integer> wear;

		public Pods() {
			this(Map.of());
		}

		private Pods(Map<String, Integer> wear) {
			this.wear = new HashMap<>(wear);
		}

		public static Pods get(MinecraftServer server) {
			return server.getDataStorage().computeIfAbsent(TYPE);
		}

		private static String key(ResourceKey<Level> level, BlockPos pos) {
			return level.identifier().getPath() + "@" + pos.asLong();
		}

		public int condition(ResourceKey<Level> level, BlockPos pos) {
			return wear.getOrDefault(key(level, pos), 100);
		}

		public void set(ResourceKey<Level> level, BlockPos pos, int condition) {
			if (condition >= 100) {
				wear.remove(key(level, pos));
			} else {
				wear.put(key(level, pos), Math.max(0, condition));
			}
			setDirty();
		}
	}
}
