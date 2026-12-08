package hu.kriwdi.intersolarsystem.vael;

import hu.kriwdi.intersolarsystem.creature.Creatures;
import hu.kriwdi.intersolarsystem.creature.Vael;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;

/**
 * The Vael's people (templates: tools/worldgen/vael_sites.py). The Halo station round Umbra gets its traders at the
 * market kiosks, a concierge at each row of suites and a crowd on the promenade; the outposts on Proxima c and d
 * each get a keeper. Spawned once, when the site is placed. A player who falls off the station's deck into the dark
 * is caught by the station's tractor field and set down on the dock.
 */
public final class UmbraStation {
	public static final String STATION = "umbra/halo_station";
	public static final String HARVESTER = "proxima_d/vael_harvester";
	public static final String ARRAY = "proxima_c/vael_array";
	/** The station deck's height (its floor). */
	public static final int DECK_Y = 100;
	private static final int DECK_R = 74;
	/** How far below the deck the tractor field catches a falling player. */
	private static final int CATCH = 24;
	private static final int WANDERERS = 18;

	private UmbraStation() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(UmbraStation::tick);
	}

	/** Called by SpaceSites once the template is placed; {@code origin} is the template's centre. */
	public static void populate(ServerLevel level, String template, BlockPos origin) {
		RandomSource random = RandomSource.create(level.getSeed() ^ template.hashCode());
		switch (template) {
			case STATION -> station(level, origin, random);
			case HARVESTER -> add(level, origin.offset(-19, 1, 2), 1, 4, random);
			case ARRAY -> add(level, origin.offset(-2, 1, 20), 2, 3, random);
			default -> {
			}
		}
	}

	private static void station(ServerLevel level, BlockPos origin, RandomSource random) {
		// The kiosks, in the order vael_sites.market() lays them out: their goods give the trader's role.
		int i = 0;
		for (int x = 30; x < 66; x += 8) {
			for (int z : new int[] {-8, 8}) {
				if (Math.hypot(x, z) < DECK_R - 8) {
					add(level, origin.offset(x, 1, z), i % Vael.ROLES.length, 1, random);
					i++;
				}
			}
		}
		// A concierge by each row of suites, at the signs.
		add(level, origin.offset(2, 1, -36), 4, 4, random);
		add(level, origin.offset(2, 1, 36), 4, 4, random);
		// The archivist in the observatory.
		add(level, origin.offset(0, 1, -60), 2, 5, random);
		// The crowd on the promenade and in the garden.
		for (int n = 0; n < WANDERERS; n++) {
			double a = random.nextDouble() * Math.PI * 2;
			double r = 19 + random.nextDouble() * 6;
			BlockPos at = origin.offset((int) Math.round(Math.cos(a) * r), 1, (int) Math.round(Math.sin(a) * r));
			if (!level.getBlockState(at).isAir()) {
				at = at.above();
			}
			add(level, at, random.nextInt(Vael.ROLES.length), 40, random);
		}
	}

	private static void add(ServerLevel level, BlockPos at, int role, int range, RandomSource random) {
		Vael vael = Creatures.VAEL.create(level, EntitySpawnReason.STRUCTURE);
		if (vael == null) {
			return;
		}
		vael.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
		vael.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
		vael.setRole(role);
		vael.setHomeTo(at, range);
		vael.setPersistenceRequired();
		level.addFreshEntity(vael);
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 5 != 0) {
			return;
		}
		ServerLevel umbra = server.getLevel(hu.kriwdi.intersolarsystem.space.Worlds.UMBRA.dimension());
		if (umbra == null) {
			return;
		}
		for (ServerPlayer player : umbra.players()) {
			if (player.getY() < DECK_Y - CATCH && !player.isSpectator()) {
				var w = hu.kriwdi.intersolarsystem.space.Worlds.UMBRA;
				player.teleportTo(w.landX() + 0.5, DECK_Y + 1, w.landZ() + 3.5);
				player.setDeltaMovement(0, 0, 0);
				player.resetFallDistance();
				umbra.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT,
						net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.4F);
				player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(
						"message.intersolarsystem.umbra.caught"));
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/caught");
			}
		}
	}
}
