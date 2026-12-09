package hu.kriwdi.intersolarsystem.vael;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/**
 * Vael'eth, the Vael tongue: some sixty words in five grades of difficulty, written in the Vael glyphs (one glyph to
 * a letter of the romanisation), and the phrases the Vael say.
 *
 * <p>What a player reads depends on what they understand: a word is clear when its grade is within what the player's
 * tier understands (a Visitor the plainest words, a Guest most of them, a Friend nearly all, Kin everything) or when
 * the player has learnt it. Clear words are shown in the player's own language, the rest in glyphs; a phrase whose
 * every word is clear is given whole, as a sentence. Every time a player hears a word they do not know it sticks a
 * little: five hearings teach it, if it is at most one grade above what their tier understands. The archivists also
 * give lessons, and the primer lists what one knows.
 */
public final class VaelTongue {
	/** The glyphs, a to z. */
	public static final String GLYPHS = "⏃⏚☊⎅⟒⎎☌⊑⟟⟊☍⌰⋔⋏⍜⌿⍾⍀⌇⏁⎍⎐⍙⌖⊬⋉";
	/** Hearings that teach a word. */
	public static final int HEARINGS = 5;

	public record Word(String id, int grade) {
		public String key() {
			return "vael.intersolarsystem.word." + id.replace('\'', '_');
		}

		public Component gloss() {
			return Component.translatable(key());
		}

		public String glyphs() {
			return VaelTongue.glyphs(id);
		}
	}

	public record Phrase(String id, List<String> words) {
		public String key() {
			return "vael.intersolarsystem.phrase." + id;
		}
	}

	public static final Map<String, Word> WORDS = new LinkedHashMap<>();
	public static final Map<String, Phrase> PHRASES = new LinkedHashMap<>();

	static {
		words(1, "sha", "ren", "ith", "ka", "nu", "tal", "chi", "ama", "lu", "ves", "om", "dal", "sel", "mar", "vael");
		words(2, "halo", "umbra", "kesh", "tor", "ora", "vel", "seth", "kai", "dun", "ulm", "nev", "mir", "tash", "rhe",
				"ekh");
		words(3, "senn", "ithra", "korre", "hask", "voll", "eth", "lir", "ombrel", "tess", "zhar", "kael", "veyl",
				"dren", "sor", "nim");
		words(4, "naeth", "shael", "vorrin", "astre", "qin", "maru", "holl", "dyss", "ilun", "keth");
		words(5, "vael'shi", "oruun", "seyr", "threnn", "ithrael", "anhel");

		phrase("greet.0", "sha ren");
		phrase("greet.1", "sha ren ves dal halo");
		phrase("greet.2", "sha senn halo om ren");
		phrase("greet.3", "sha naeth lu ren kael");
		phrase("greet.4", "sha vael'shi ithrael holl");
		phrase("hostile.0", "nu tal keth dal");
		phrase("hostile.1", "zhar ren dyss halo");
		phrase("role.provisioner", "kesh om ama lu tal");
		phrase("role.artificer", "hask voll tal chi");
		phrase("role.archivist", "korre ithra sel ren");
		phrase("role.builder", "tor nev tash om");
		phrase("role.concierge", "seth halo senn");
		phrase("role.warden", "keth nu dal ekh");
		phrase("ambient.0", "umbra mir eth dun");
		phrase("ambient.1", "mar rhe umbra kesh");
		phrase("ambient.2", "vel tess ulm sor");
		phrase("ambient.3", "ombrel tash voll zhar");
		phrase("ambient.4", "lir lu ora");
		phrase("ambient.5", "eth ekh dun eth sor kai");
		phrase("ambient.6", "nim vael sel veyl");
		phrase("ambient.7", "maru qin tess vel");
		phrase("ambient.8", "shael ka naeth om");
		phrase("ambient.9", "anhel oruun veyl");
		phrase("thanks", "ves ren om");
		phrase("gift.great", "ves ilun om naeth");
		phrase("gift.ok", "ves ilun");
		phrase("gift.none", "nu ilun");
		phrase("gift.enough", "ves qin seth");
		phrase("request.done", "ves tash om");
		phrase("penance", "seyr ren dren holl");
		phrase("council", "vorrin astre ren vael'shi threnn");
		phrase("farewell", "dal lu");
		phrase("lesson", "ith sel ren korre");
		phrase("task.cores", "korre tess vel rhe sor");
		phrase("task.collector", "ombrel dyss tash ren");
		phrase("task.ship", "vel ulm tess ithra korre");
		phrase("task.council", "vorrin sel ren");
	}

	private VaelTongue() {
	}

	private static void words(int grade, String... ids) {
		for (String id : ids) {
			WORDS.put(id, new Word(id, grade));
		}
	}

	private static void phrase(String id, String words) {
		List<String> list = List.of(words.split(" "));
		for (String w : list) {
			if (!WORDS.containsKey(w)) {
				throw new IllegalStateException("Vael phrase " + id + " uses an unknown word " + w);
			}
		}
		PHRASES.put(id, new Phrase(id, list));
	}

	/** The glyph spelling of a romanised word (letters outside a-z stay as they are). */
	public static String glyphs(String roman) {
		StringBuilder b = new StringBuilder();
		roman.codePoints().forEach(c -> {
			int i = Character.toLowerCase(c) - 'a';
			b.append(i >= 0 && i < 26 ? GLYPHS.substring(i, i + 1) : Character.toString(c));
		});
		return b.toString();
	}

	public static boolean knows(VaelStanding.Entry e, Word w) {
		return w.grade() <= e.tier().understands || e.learned.contains(w.id());
	}

	/** Whether a player understands the whole phrase. */
	public static boolean understands(VaelStanding.Entry e, String phrase) {
		Phrase p = PHRASES.get(phrase);
		return p != null && p.words().stream().allMatch(w -> knows(e, WORDS.get(w)));
	}

	/**
	 * A phrase as this player reads it: the full sentence when every word is clear, otherwise word by word, glyphs for
	 * what is not. With {@code hear} the unknown words are heard (and may be learnt, with a note to the player).
	 */
	public static Component say(ServerPlayer player, String phrase, boolean hear) {
		Phrase p = PHRASES.get(phrase);
		if (p == null) {
			return Component.literal(phrase);
		}
		VaelStanding.Entry e = VaelStanding.of(player);
		if (understands(e, phrase)) {
			return Component.literal("“").append(Component.translatable(p.key())).append("”")
					.withStyle(ChatFormatting.WHITE);
		}
		MutableComponent out = Component.empty();
		List<Word> learnt = new ArrayList<>();
		boolean first = true;
		for (String id : p.words()) {
			Word w = WORDS.get(id);
			if (!first) {
				out.append(" ");
			}
			first = false;
			if (knows(e, w)) {
				out.append(w.gloss().copy().withStyle(ChatFormatting.AQUA));
			} else {
				out.append(Component.literal(w.glyphs()).withStyle(ChatFormatting.LIGHT_PURPLE));
				if (hear && hearWord(e, w)) {
					learnt.add(w);
				}
			}
		}
		if (hear) {
			VaelStanding.touch(player);
		}
		for (Word w : learnt) {
			player.sendSystemMessage(Component.translatable("vael.intersolarsystem.tongue.learnt",
					Component.literal(w.glyphs()).withStyle(ChatFormatting.LIGHT_PURPLE),
					Component.literal(w.id()).withStyle(ChatFormatting.GRAY),
					w.gloss().copy().withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.DARK_AQUA));
			if (e.learned.size() >= 30) {
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/tongue");
			}
		}
		return out;
	}

	/** One more hearing of an unknown word; true when it has now been learnt. */
	static boolean hearWord(VaelStanding.Entry e, Word w) {
		int n = e.heard.merge(w.id(), 1, Integer::sum);
		if (n >= HEARINGS && w.grade() <= e.tier().understands + 1) {
			e.learned.add(w.id());
			e.heard.remove(w.id());
			return true;
		}
		return false;
	}

	/**
	 * A lesson: up to {@code n} words the player does not know yet, of a grade at most one above what their tier
	 * understands (the easiest first); returns what was taught.
	 */
	public static List<Word> teach(ServerPlayer player, int n, RandomSource random) {
		VaelStanding.Entry e = VaelStanding.of(player);
		List<Word> open = new ArrayList<>();
		for (Word w : WORDS.values()) {
			if (!knows(e, w) && w.grade() <= e.tier().understands + 1) {
				open.add(w);
			}
		}
		open.sort(java.util.Comparator.comparingInt(Word::grade));
		int lowest = open.isEmpty() ? 0 : open.get(0).grade();
		List<Word> pool = new ArrayList<>(open.stream().filter(w -> w.grade() == lowest).toList());
		if (pool.size() < n) {
			pool = open;
		}
		List<Word> taught = new ArrayList<>();
		while (taught.size() < n && !pool.isEmpty()) {
			Word w = pool.remove(random.nextInt(pool.size()));
			e.learned.add(w.id());
			e.heard.remove(w.id());
			taught.add(w);
		}
		VaelStanding.touch(player);
		return taught;
	}

	/** How many words the player can read now (learnt or within the tier), of all. */
	public static int known(VaelStanding.Entry e) {
		return (int) WORDS.values().stream().filter(w -> knows(e, w)).count();
	}
}
