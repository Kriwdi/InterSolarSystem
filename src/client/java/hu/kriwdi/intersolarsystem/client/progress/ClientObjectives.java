package hu.kriwdi.intersolarsystem.client.progress;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import hu.kriwdi.intersolarsystem.progress.ObjectivesPayload;
import hu.kriwdi.intersolarsystem.progress.ObjectivesPayload.Entry;

/** The client's copy of the objective list the server sends, plus the "objective complete" banners still showing. */
public final class ClientObjectives {
	public static final int MAIN = 0;
	public static final int SHIP = 1;
	public static final int VAEL = 2;
	public static final int GEAR = 3;
	public static final int SURVIVAL = 4;
	public static final int SCIENCE = 5;
	public static final int VOYAGE = 6;
	/** The side tracks in the order the card lists them. */
	public static final int[] SIDE = {SURVIVAL, GEAR, SHIP, SCIENCE, VOYAGE, VAEL};
	/** How long a completion banner stays, in milliseconds. */
	public static final long BANNER_MS = 4_500L;

	public record Banner(Entry entry, long since) {
	}

	private static List<Entry> entries = List.of();
	private static final Deque<Banner> BANNERS = new ArrayDeque<>();

	private ClientObjectives() {
	}

	public static void accept(ObjectivesPayload payload) {
		Map<String, Integer> before = new HashMap<>();
		for (Entry e : entries) {
			before.put(e.id(), e.state());
		}
		boolean celebrate = !payload.initial() && !entries.isEmpty();
		entries = List.copyOf(payload.entries());
		if (!celebrate) {
			return;
		}
		long now = System.currentTimeMillis();
		boolean any = false;
		for (Entry e : entries) {
			if (e.state() == 2 && before.getOrDefault(e.id(), 0) != 2) {
				BANNERS.addLast(new Banner(e, now + BANNERS.size() * 900L));
				any = true;
			}
		}
		if (any) {
			Minecraft.getInstance().getSoundManager()
					.play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 0.6F));
		}
	}

	public static void clear() {
		entries = List.of();
		BANNERS.clear();
	}

	public static List<Entry> all() {
		return entries;
	}

	public static boolean known() {
		return !entries.isEmpty();
	}

	/** The first open objective of a track, or null when the track is finished or not open yet. */
	public static Entry current(int track) {
		for (Entry e : entries) {
			if (e.track() == track && e.state() == 1) {
				return e;
			}
		}
		return null;
	}

	public static int done(int track) {
		int n = 0;
		for (Entry e : entries) {
			if (e.track() == track && e.state() == 2) {
				n++;
			}
		}
		return n;
	}

	public static int count(int track) {
		int n = 0;
		for (Entry e : entries) {
			if (e.track() == track) {
				n++;
			}
		}
		return n;
	}

	/** Chapters in list order, each with its objectives. */
	public static List<Map.Entry<String, List<Entry>>> chapters() {
		List<Map.Entry<String, List<Entry>>> out = new ArrayList<>();
		for (Entry e : entries) {
			if (out.isEmpty() || !out.getLast().getKey().equals(e.chapter())) {
				out.add(Map.entry(e.chapter(), new ArrayList<>()));
			}
			out.getLast().getValue().add(e);
		}
		return out;
	}

	/** The banner showing now (dropping the ones that are over), or null. */
	public static Banner banner() {
		long now = System.currentTimeMillis();
		while (!BANNERS.isEmpty() && now - BANNERS.peekFirst().since() > BANNER_MS) {
			BANNERS.removeFirst();
		}
		Banner b = BANNERS.peekFirst();
		return b == null || b.since() > now ? null : b;
	}

	public static int accent(int track) {
		return switch (track) {
			case SHIP -> 0xFFF2B233;
			case VAEL -> 0xFFB388FF;
			case GEAR -> 0xFF81C784;
			case SURVIVAL -> 0xFFE57373;
			case SCIENCE -> 0xFF4DD0E1;
			case VOYAGE -> 0xFFFFD54F;
			default -> 0xFF4FC3F7;
		};
	}

	public static String title(Entry e) {
		return "objective.intersolarsystem." + e.id();
	}

	public static String description(Entry e) {
		return "objective.intersolarsystem." + e.id() + ".desc";
	}

	public static String chapter(String chapter) {
		return "objective.intersolarsystem.chapter." + chapter;
	}
}
