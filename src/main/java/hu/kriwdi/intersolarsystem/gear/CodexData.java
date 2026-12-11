package hu.kriwdi.intersolarsystem.gear;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * What one player knows: every codex entry seen ({@code discovered}) and studied ({@code researched}). Keys:
 * {@code item:<id>}, {@code world:<body>}, {@code creature:<entity id>}.
 */
public final class CodexData {
	public static final Codec<CodexData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.STRING.listOf().fieldOf("discovered").forGetter(d -> new ArrayList<>(d.discovered)),
			Codec.STRING.listOf().fieldOf("researched").forGetter(d -> new ArrayList<>(d.researched)),
			Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("watched", java.util.Map.of())
					.forGetter(d -> new java.util.HashMap<>(d.watched)))
			.apply(i, CodexData::new));

	public final Set<String> discovered = new LinkedHashSet<>();
	public final Set<String> researched = new LinkedHashSet<>();
	/** Seconds each creature has been watched (in sight within 20 blocks): the bestiary's pages open with it. */
	public final java.util.Map<String, Integer> watched = new java.util.HashMap<>();

	public CodexData() {
	}

	private CodexData(List<String> discovered, List<String> researched, java.util.Map<String, Integer> watched) {
		this.discovered.addAll(discovered);
		this.researched.addAll(researched);
		this.watched.putAll(watched);
	}

	public int watched(String key) {
		return watched.getOrDefault(key, 0);
	}

	public boolean discovered(String key) {
		return discovered.contains(key);
	}

	public boolean researched(String key) {
		return researched.contains(key);
	}
}
