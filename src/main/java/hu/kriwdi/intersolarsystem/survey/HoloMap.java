package hu.kriwdi.intersolarsystem.survey;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import hu.kriwdi.intersolarsystem.camp.Camp;
import hu.kriwdi.intersolarsystem.camp.Camps;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipStateAccess;
import hu.kriwdi.intersolarsystem.spaceport.SurveySite;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * The holomap: a slate that projects the charted ground of the world one stands on, with what is known on it: the
 * ship, the sites the research ship has on file, the survivor camps one has met, the deposits one's scanner found,
 * signals, expedition sites, the crew, one's own waypoints and where one last fell. Opened from the item (or its key);
 * a right click on the map sets a waypoint there.
 */
public final class HoloMap {
	public static final int PLAYER = 1;
	public static final int SHIP = 2;
	public static final int SITE = 3;
	public static final int CAMP = 4;
	public static final int WAYPOINT = 5;
	public static final int DEPOSIT = 6;
	public static final int SIGNAL = 7;
	public static final int EXPEDITION = 8;
	public static final int DEATH = 9;
	public static final int WRECK = 10;
	/** Chunks sent round the player when the map opens (each way). */
	public static final int OPEN_RADIUS = 40;

	private HoloMap() {
	}

	/** The slate itself. */
	public static class Slate extends Item {
		public Slate(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer sp) {
				open(sp);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Whether a player carries a holomap (anywhere in the inventory). */
	public static boolean carries(Player player) {
		return player.getInventory().contains(s -> s.is(Survey.HOLOMAP));
	}

	/** The body a world is (for names and the research ship's site list). */
	public static String body(ServerLevel level) {
		if (level.dimension().equals(Level.OVERWORLD)) {
			return "earth";
		}
		if (level.dimension().equals(ShipDimensions.MOON)) {
			return "moon";
		}
		if (level.dimension().equals(ShipDimensions.MARS)) {
			return "mars";
		}
		return Worlds.byDimension(level.dimension()).map(Worlds.World::body)
				.orElse(level.dimension().identifier().getPath());
	}

	public static String world(Level level) {
		return level.dimension().identifier().toString();
	}

	/** Opens the map for a player (or refreshes its markers if it is open). */
	public static void open(ServerPlayer player) {
		send(player, true);
	}

	static void send(ServerPlayer player, boolean open) {
		ServerLevel level = player.level();
		if (!Charts.chartable(level) || level.dimension().equals(ShipDimensions.INTERIOR)
				|| level.dimension().equals(ShipDimensions.ORBIT)) {
			player.sendOverlayMessage(Component.translatable("holomap.intersolarsystem.no_ground")
					.withStyle(ChatFormatting.GRAY));
			return;
		}
		Charts charts = Charts.of(level);
		if (open) {
			// The ground right here first (so a new map is never blank), then all that is charted round.
			Charts.chartAround(level, player.blockPosition(), 1);
			ServerPlayNetworking.send(player, new SurveyPayloads.Cells(world(level),
					charts.around(player.getBlockX() >> 4, player.getBlockZ() >> 4, OPEN_RADIUS)));
			level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.35F,
					1.9F);
			hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "survey/holomap");
		}
		String body = body(level);
		ServerPlayNetworking.send(player, new SurveyPayloads.Open(world(level),
				Component.translatable("body.intersolarsystem." + body), (int) level.getWorldBorder().getSize(),
				charts.size(), open, markers(player, level, body)));
	}

	private static SurveyPayloads.Marker point(int kind, int x, int z, int colour, Component label, Component detail) {
		return new SurveyPayloads.Marker(kind, x, z, 0, colour, -1, label, detail);
	}

	/** Everything this player knows of on this world. */
	static List<SurveyPayloads.Marker> markers(ServerPlayer player, ServerLevel level, String body) {
		List<SurveyPayloads.Marker> out = new ArrayList<>();
		String world = world(level);
		// The crew.
		for (ServerPlayer p : level.players()) {
			if (p != player && !p.isSpectator()) {
				out.add(point(PLAYER, p.getBlockX(), p.getBlockZ(), 0xFF7FD8FF, p.getDisplayName(),
						Component.translatable("holomap.intersolarsystem.crew")));
			}
		}
		// The ship.
		ShipStateAccess.get(level.getServer()).landingSite().ifPresent(site -> {
			if (site.dimension().equals(world)) {
				out.add(point(SHIP, site.x(), site.z(), 0xFF5DFA98,
						Component.translatable("holomap.intersolarsystem.ship"),
						Component.translatable("holomap.intersolarsystem.ship_detail")));
			}
		});
		// The research ship's file on this body.
		for (SurveySite s : SurveySite.on(body)) {
			out.add(point(SITE, s.x(), s.z(), 0xFFE8D27A, s.name(),
					Component.translatable("holomap.intersolarsystem.site")));
		}
		// Survivor camps one has dealings with (Earth).
		if (level.dimension().equals(Level.OVERWORLD)) {
			for (Camp camp : Camps.get(level.getServer()).all()) {
				int rep = camp.reputation(player.getUUID());
				if (rep == 0) {
					continue;
				}
				int colour = rep <= Camp.HOSTILE ? 0xFFFF5A4A : rep >= Camp.TRUSTED ? 0xFF8CFF7A : 0xFFFFB45A;
				out.add(point(CAMP, camp.board().getX(), camp.board().getZ(), colour,
						Component.translatable("camp.intersolarsystem.name." + camp.name()),
						Component.translatable("holomap.intersolarsystem.camp", rep)));
			}
		}
		// The Vael wrecks one has found (Umbra).
		if (level.dimension().equals(Worlds.UMBRA.dimension())) {
			int found = hu.kriwdi.intersolarsystem.vael.VaelStanding.of(player).found();
			for (int i = 0; i <= hu.kriwdi.intersolarsystem.vael.VaelWrecks.TESSARAL; i++) {
				if ((found & (1 << i)) != 0) {
					BlockPos c = hu.kriwdi.intersolarsystem.vael.VaelWrecks.site(level, i).centre();
					out.add(point(WRECK, c.getX(), c.getZ(), 0xFFC9A7FF,
							Component.translatable(i == hu.kriwdi.intersolarsystem.vael.VaelWrecks.TESSARAL
									? "holomap.intersolarsystem.tessaral" : "holomap.intersolarsystem.wreck"),
							Component.translatable("holomap.intersolarsystem.wreck_detail")));
				}
			}
		}
		// Expeditions: signals heard, sites found, where the logs point.
		Expeditions.markers(player, level, out);
		SurveyMarks.Entry marks = SurveyMarks.of(player);
		long now = level.getGameTime();
		for (SurveyMarks.Deposit d : marks.deposits) {
			if (!d.world().equals(world) || now - d.time() > SurveyMarks.DEPOSIT_LIFE) {
				continue;
			}
			Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(d.block()));
			int colour = 0xFF000000 | block.defaultMapColor().col;
			out.add(point(DEPOSIT, d.x(), d.z(), colour, block.getName(),
					Component.translatable("holomap.intersolarsystem.deposit", d.count(), d.y())));
		}
		for (SurveyMarks.Death d : marks.deaths) {
			if (d.world().equals(world)) {
				out.add(point(DEATH, d.x(), d.z(), 0xFFFF4040,
						Component.translatable("holomap.intersolarsystem.death"),
						Component.translatable("holomap.intersolarsystem.death_detail", d.y())));
			}
		}
		for (SurveyMarks.Waypoint w : marks.waypoints(world)) {
			out.add(new SurveyPayloads.Marker(WAYPOINT, w.x(), w.z(), 0, 0xFFFFFFFF, w.n(),
					Component.translatable("holomap.intersolarsystem.waypoint", letter(w.n())),
					Component.translatable("holomap.intersolarsystem.waypoint_detail")));
		}
		return out;
	}

	public static String letter(int n) {
		return String.valueOf((char) ('A' + n));
	}

	/** What the open map asks of the server. */
	static void request(ServerPlayer player, SurveyPayloads.Request r) {
		ServerLevel level = player.level();
		String world = world(level);
		switch (r.action()) {
			case 0 -> {
				if (!carries(player)) {
					return;
				}
				ServerPlayNetworking.send(player, new SurveyPayloads.Cells(world,
						Charts.of(level).around(r.x() >> 4, r.z() >> 4, OPEN_RADIUS)));
			}
			case 1 -> {
				SurveyMarks.Entry e = SurveyMarks.of(player);
				int n = e.freeLetter(world);
				if (n < 0) {
					player.sendOverlayMessage(Component.translatable("holomap.intersolarsystem.waypoints_full",
							SurveyMarks.WAYPOINTS).withStyle(ChatFormatting.YELLOW));
					return;
				}
				e.waypoints.add(new SurveyMarks.Waypoint(world, r.x(), r.z(), n));
				send(player, false);
			}
			case 2 -> {
				SurveyMarks.of(player).waypoints.removeIf(w -> w.world().equals(world) && w.n() == r.id());
				send(player, false);
			}
			case 3 -> {
				if (carries(player)) {
					open(player);
				} else {
					player.sendOverlayMessage(Component.translatable("holomap.intersolarsystem.none")
							.withStyle(ChatFormatting.GRAY));
				}
			}
			case 4 -> {
				for (SurveyMarks.Waypoint w : SurveyMarks.of(player).waypoints(world)) {
					if (w.n() == r.id()) {
						Scanner.track(player, Expeditions.ground(level, w.x(), w.z()), false, 0xFFFFFFFF,
								Component.translatable("holomap.intersolarsystem.waypoint", letter(w.n())), 24_000);
					}
				}
			}
			default -> {
			}
		}
	}
}
