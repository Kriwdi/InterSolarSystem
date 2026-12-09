package hu.kriwdi.intersolarsystem.progress;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The ship's log: the crew's voyage written down as it happens (launches and landings, the mothership's legs,
 * flybys, storms, signals, sleep in the pods), one log for the world, read in the codex's log tab. An argument
 * starting with {@code @} is a translation key (a body's name), any other is shown as it is.
 */
public final class ShipLog extends SavedData {
	public static final int MAX = 200;

	public record Entry(long day, long time, String kind, List<String> args) {
		static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.LONG.fieldOf("day").forGetter(Entry::day),
				Codec.LONG.optionalFieldOf("time", 0L).forGetter(Entry::time),
				Codec.STRING.fieldOf("kind").forGetter(Entry::kind),
				Codec.STRING.listOf().optionalFieldOf("args", List.of()).forGetter(Entry::args)).apply(i, Entry::new));

		public Component text() {
			Object[] parts = new Object[args.size()];
			for (int i = 0; i < parts.length; i++) {
				String a = args.get(i);
				parts[i] = a.startsWith("@") ? Component.translatable(a.substring(1)) : a;
			}
			return Component.translatable("log.intersolarsystem." + kind, parts);
		}

		public Component stamp() {
			long hour = (time / 1000 + 6) % 24;
			return Component.translatable("log.intersolarsystem.stamp", day + 1, String.format("%02d:00", hour));
		}
	}

	private static final Codec<ShipLog> CODEC = Entry.CODEC.listOf().xmap(ShipLog::new, l -> l.entries);
	public static final SavedDataType<ShipLog> TYPE = new SavedDataType<>(ModIds.id("ship_log"), ShipLog::new, CODEC,
			null);

	private final List<Entry> entries;

	public ShipLog() {
		this(List.of());
	}

	private ShipLog(List<Entry> entries) {
		this.entries = new ArrayList<>(entries);
	}

	public static ShipLog get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public List<Entry> entries() {
		return entries;
	}

	/** Writes a line (the oldest falls out past {@link #MAX}). */
	public static void record(MinecraftServer server, String kind, String... args) {
		ShipLog log = get(server);
		long t = server.overworld().getGameTime();
		log.entries.add(new Entry(t / 24000L, t % 24000L, kind, List.of(args)));
		while (log.entries.size() > MAX) {
			log.entries.remove(0);
		}
		log.setDirty();
	}
}
