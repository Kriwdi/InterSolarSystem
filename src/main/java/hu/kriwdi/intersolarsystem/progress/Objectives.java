package hu.kriwdi.intersolarsystem.progress;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The world's progress through the objectives ({@link ObjectiveList}), shared by everyone playing it. Every two seconds
 * it notes where the players are and what they carry, works out each objective's progress, announces the ones just
 * finished and sends the list to the clients (the objectives panel and journal).
 */
public final class Objectives extends SavedData {
	public static final Codec<Objectives> CODEC = CompoundTag.CODEC.xmap(Objectives::load, Objectives::save);
	public static final SavedDataType<Objectives> TYPE = new SavedDataType<>(ModIds.id("objectives"), Objectives::new,
			CODEC, null);
	/** Items whose first appearance in someone's inventory counts. */
	private static final Set<String> WATCHED = ObjectiveList.HELD;
	private static final int CHECK_TICKS = 40;

	private final Set<String> done = new LinkedHashSet<>();
	private final Set<String> visited = new LinkedHashSet<>();
	private final Set<String> held = new LinkedHashSet<>();
	private final Set<String> marks = new LinkedHashSet<>();
	/** Objectives a test command finished. */
	private final Set<String> forced = new LinkedHashSet<>();
	/** False until the first check: an old save then catches up silently instead of announcing everything at once. */
	private boolean seeded;
	private transient List<ObjectivesPayload.Entry> last = List.of();
	private transient boolean seededGrant;

	/** What the objectives read. */
	public record Context(MinecraftServer server, Objectives data) {
		public boolean visited(ResourceKey<Level> dim) {
			return data.visited.contains(dim.identifier().toString());
		}

		public boolean held(String item) {
			return data.held.contains(item);
		}

		public boolean marked(String id) {
			return data.marks.contains(id);
		}

		public int shipTier() {
			return hu.kriwdi.intersolarsystem.ship.ShipStateAccess.get(server).travel().engineTier();
		}
	}

	/** The bodies someone has set foot on (a world's id is its dimension's path; the overworld is Earth). */
	public java.util.Set<String> visitedBodies() {
		java.util.Set<String> out = new java.util.LinkedHashSet<>();
		out.add("earth");
		for (String dim : visited) {
			String path = dim.substring(dim.indexOf(':') + 1);
			out.add(path.equals("overworld") ? "earth" : path);
		}
		return out;
	}

	public static Objectives get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(ObjectivesPayload.TYPE, ObjectivesPayload.CODEC);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % CHECK_TICKS == 0) {
				get(server).update(server);
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
			Objectives o = get(server);
			o.update(server);
			o.grant(handler.player);
			ServerPlayNetworking.send(handler.player, new ObjectivesPayload(o.entries(server), true));
		}));
	}

	/** Testing: mark objectives done ({@code "all"}: every one), announced as usual on the next check. */
	public static int testComplete(MinecraftServer server, String id) {
		Objectives o = get(server);
		int n = 0;
		for (ObjectiveList.Objective ob : ObjectiveList.ALL) {
			if ((id.equals("all") || ob.id().equals(id)) && o.forced.add(ob.id())) {
				n++;
			}
		}
		o.setDirty();
		return n;
	}

	/** Testing: forget every objective (what the world state still proves comes back on the next check). */
	public static void testReset(MinecraftServer server) {
		Objectives o = get(server);
		o.done.clear();
		o.forced.clear();
		o.marks.clear();
		o.visited.clear();
		o.held.clear();
		o.setDirty();
	}

	/** Something that is not in the world's state happened (a trade with the Vael...). */
	public static void mark(MinecraftServer server, String id) {
		Objectives o = get(server);
		if (o.marks.add(id)) {
			o.setDirty();
		}
	}

	public boolean done(String id) {
		return done.contains(id);
	}

	private void update(MinecraftServer server) {
		boolean dirty = false;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			dirty |= visited.add(p.level().dimension().identifier().toString());
			for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
				ItemStack stack = p.getInventory().getItem(i);
				if (!stack.isEmpty()) {
					String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
					if (WATCHED.contains(id)) {
						dirty |= held.add(id);
					}
				}
			}
		}
		Context c = new Context(server, this);
		List<String> finished = new ArrayList<>();
		for (ObjectiveList.Objective o : ObjectiveList.ALL) {
			if (!done.contains(o.id()) && (forced.contains(o.id()) || o.progress().applyAsInt(c) >= o.goal())) {
				done.add(o.id());
				finished.add(o.id());
				dirty = true;
			}
		}
		// The main story is a chain: a later step done means the earlier ones were done too (an old save's
		// ion drive implies the aluminium, even if nobody holds any now).
		int furthest = -1;
		for (int i = 0; i < ObjectiveList.ALL.size(); i++) {
			ObjectiveList.Objective o = ObjectiveList.ALL.get(i);
			if (o.track() == ObjectiveList.Track.MAIN && done.contains(o.id())) {
				furthest = i;
			}
		}
		for (int i = 0; i < furthest; i++) {
			ObjectiveList.Objective o = ObjectiveList.ALL.get(i);
			if (o.track() == ObjectiveList.Track.MAIN && done.add(o.id())) {
				finished.add(o.id());
				dirty = true;
			}
		}
		if (!seeded) {
			seeded = true;
			dirty = true;
			finished.clear();
		}
		if (dirty) {
			setDirty();
		}
		for (String id : finished) {
			server.getPlayerList().broadcastSystemMessage(Component.translatable("objective.intersolarsystem.completed",
					Component.translatable("objective.intersolarsystem." + id)).withStyle(ChatFormatting.GOLD), false);
		}
		if (!finished.isEmpty() || !seededGrant) {
			seededGrant = true;
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				grant(p);
			}
		}
		List<ObjectivesPayload.Entry> now = entries(server);
		if (!now.equals(last)) {
			last = now;
			ObjectivesPayload payload = new ObjectivesPayload(now, false);
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				ServerPlayNetworking.send(p, payload);
			}
		}
	}

	/** The story advancement of every finished main or side objective (the world's progress is everyone's). */
	void grant(ServerPlayer player) {
		for (String id : done) {
			ModAdvancements.award(player, "story/" + id);
		}
	}

	/** For the smoke test: every progress function runs, and a fresh world opens only the first objective. */
	public static List<String> selfTest(MinecraftServer server) {
		List<String> problems = new ArrayList<>();
		Objectives o = get(server);
		Context c = new Context(server, o);
		for (ObjectiveList.Objective ob : ObjectiveList.ALL) {
			try {
				ob.progress().applyAsInt(c);
			} catch (RuntimeException e) {
				problems.add(ob.id() + " threw " + e);
			}
		}
		List<ObjectivesPayload.Entry> list = o.entries(server);
		if (list.size() != ObjectiveList.ALL.size()) {
			problems.add("entries " + list.size());
		}
		for (String id : WATCHED) {
			if (!BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.Identifier.parse(id))) {
				problems.add("watched item " + id + " does not exist");
			}
		}
		if (list.getFirst().state() == 0) {
			problems.add("the first objective is not open");
		}
		for (ObjectivesPayload.Entry e : list) {
			if (e.track() != 0 && e.track() != ObjectiveList.Track.GEAR.ordinal() && e.state() != 0
					&& !o.done.contains("launch") && !o.done.contains("proxima_b")
					&& !o.done.contains("umbra_found")) {
				problems.add(e.id() + " is open too early");
			}
		}
		return problems;
	}

	/** Every objective's state: 0 not open yet, 1 open, 2 done; with its progress. */
	List<ObjectivesPayload.Entry> entries(MinecraftServer server) {
		Context c = new Context(server, this);
		List<ObjectivesPayload.Entry> out = new ArrayList<>();
		for (ObjectiveList.Objective o : ObjectiveList.ALL) {
			boolean isDone = done.contains(o.id());
			int state = isDone ? 2 : ObjectiveList.open(o.track(), done) ? 1 : 0;
			int progress = isDone ? o.goal() : state == 1 ? Math.min(o.goal(), o.progress().applyAsInt(c)) : 0;
			out.add(new ObjectivesPayload.Entry(o.id(), o.track().ordinal(), o.chapter(), state, progress, o.goal()));
		}
		return out;
	}

	private static ListTag list(Set<String> set) {
		ListTag l = new ListTag();
		set.forEach(s -> l.add(StringTag.valueOf(s)));
		return l;
	}

	private static void read(CompoundTag t, String key, Set<String> into) {
		for (var e : t.getListOrEmpty(key)) {
			e.asString().ifPresent(into::add);
		}
	}

	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		t.put("done", list(done));
		t.put("visited", list(visited));
		t.put("held", list(held));
		t.put("marks", list(marks));
		t.put("forced", list(forced));
		t.putBoolean("seeded", seeded);
		return t;
	}

	private static Objectives load(CompoundTag t) {
		Objectives o = new Objectives();
		read(t, "done", o.done);
		read(t, "visited", o.visited);
		read(t, "held", o.held);
		read(t, "marks", o.marks);
		read(t, "forced", o.forced);
		o.seeded = t.getBooleanOr("seeded", false);
		return o;
	}
}
