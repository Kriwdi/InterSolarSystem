package hu.kriwdi.intersolarsystem.science;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;
import hu.kriwdi.intersolarsystem.progress.ShipLog;
import hu.kriwdi.intersolarsystem.space.Worlds;
import hu.kriwdi.intersolarsystem.spaceport.Mothership;
import hu.kriwdi.intersolarsystem.travel.Discoveries;

/**
 * The telescope's sky viewer: the whole sky as it stands from where the telescope is ({@link SkyCatalog}), to pan,
 * zoom and photograph. Each new target photographed goes into the ship's log and this world's album, earns a little
 * experience, and some reveal things: Umbra's ring of bent starlight beside Alpha Centauri puts the black hole on the
 * map. The album drives the sky advancements (a first photo, Andromeda, every galaxy, the dark lens, a catalogue of
 * thirty).
 */
public final class SkyView extends SavedData {
	public static final Codec<SkyView> CODEC = CompoundTag.CODEC.xmap(SkyView::load, SkyView::save);
	public static final SavedDataType<SkyView> TYPE = new SavedDataType<>(ModIds.id("sky_album"), SkyView::new, CODEC,
			null);
	/** Photos in the album for the catalogue advancement. */
	public static final int CATALOGUE = 30;

	private final Set<String> album = new LinkedHashSet<>();

	public static SkyView get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public Set<String> album() {
		return album;
	}

	/** Where the player's telescope is: the world's body, or the mothership's station. */
	public static String place(ServerPlayer player) {
		var world = Worlds.byDimension(player.level().dimension());
		return world.map(w -> w.body()).orElseGet(() -> Mothership.get(player.level().getServer()).station());
	}

	/** The day the sky is drawn for (the planets move with it). */
	public static int day(MinecraftServer server) {
		return (int) (server.overworld().getGameTime() / 24_000L);
	}

	public static void open(ServerLevel level, ServerPlayer player) {
		if (Minigames.playing(player)) {
			return;
		}
		MinecraftServer server = level.getServer();
		SkyCatalog.Observer observer = SkyCatalog.observerOf(place(player));
		level.playSound(null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 1.0F, 1.1F);
		List<Integer> args = new ArrayList<>();
		args.add(observer.ordinal());
		args.add(day(server));
		// What is already in the album, so the viewer can mark it.
		for (String id : get(server).album) {
			int i = SkyCatalog.index(id);
			if (i >= 0) {
				args.add(i);
			}
		}
		Minigames.open(player, "skyview", player.getRandom().nextLong(), args,
				(p, seed, a, values) -> developed(p, observer, day(server), values));
	}

	/** The photos come back: each target index once; the ones that are new go into the album. */
	static void developed(ServerPlayer player, SkyCatalog.Observer observer, int day, List<Integer> values) {
		MinecraftServer server = player.level().getServer();
		SkyView view = get(server);
		int fresh = 0;
		for (int index : new LinkedHashSet<>(values)) {
			if (index < 0 || index >= SkyCatalog.TARGETS.size()) {
				continue;
			}
			SkyCatalog.Target t = SkyCatalog.TARGETS.get(index);
			if (SkyCatalog.seen(t, observer, day) == null) {
				continue;
			}
			ModAdvancements.award(player, "sky/first_photo");
			if (!view.album.add(t.id())) {
				continue;
			}
			fresh++;
			view.setDirty();
			ShipLog.record(server, "sky_photo", "@sky.intersolarsystem.target." + t.id());
			player.sendSystemMessage(Component.translatable("sky.intersolarsystem.photo_new",
					Component.translatable("sky.intersolarsystem.target." + t.id())).withStyle(ChatFormatting.AQUA));
			LabBench.xp(player, switch (t.kind()) {
				case GALAXY, BLACK_HOLE -> 40;
				case NEBULA, CLUSTER -> 25;
				case MOON -> 20;
				default -> 12;
			});
			if (t.id().equals("umbra")) {
				ModAdvancements.award(player, "sky/dark_lens");
				Discoveries.discover(server, "umbra");
			}
			if (hu.kriwdi.intersolarsystem.space.DeepSystems.is(t.id())) {
				// A deep star photographed: its spectrum shows a world worth the trip; the console gets the course.
				ModAdvancements.award(player, "sky/deep_field");
				Discoveries.discover(server, t.id());
			}
			if (t.id().equals("andromeda")) {
				ModAdvancements.award(player, "sky/andromeda");
			}
		}
		if (SkyCatalog.TARGETS.stream().filter(t -> t.kind() == SkyCatalog.Kind.GALAXY)
				.allMatch(t -> view.album.contains(t.id()))) {
			ModAdvancements.award(player, "sky/galaxies");
		}
		if (view.album.size() >= CATALOGUE) {
			ModAdvancements.award(player, "sky/catalogue");
		}
		if (fresh == 0 && !values.isEmpty()) {
			player.sendSystemMessage(Component.translatable("sky.intersolarsystem.photo_known").withStyle(ChatFormatting.GRAY));
		}
	}

	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		ListTag list = new ListTag();
		for (String id : album) {
			list.add(StringTag.valueOf(id));
		}
		t.put("album", list);
		return t;
	}

	private static SkyView load(CompoundTag t) {
		SkyView v = new SkyView();
		t.getListOrEmpty("album").forEach(e -> e.asString().ifPresent(v.album::add));
		return v;
	}
}
