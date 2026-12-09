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
			Codec.STRING.listOf().fieldOf("researched").forGetter(d -> new ArrayList<>(d.researched)))
			.apply(i, CodexData::new));

	public final Set<String> discovered = new LinkedHashSet<>();
	public final Set<String> researched = new LinkedHashSet<>();

	public CodexData() {
	}

	private CodexData(List<String> discovered, List<String> researched) {
		this.discovered.addAll(discovered);
		this.researched.addAll(researched);
	}

	public boolean discovered(String key) {
		return discovered.contains(key);
	}

	public boolean researched(String key) {
		return researched.contains(key);
	}
}
