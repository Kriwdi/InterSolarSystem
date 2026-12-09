package hu.kriwdi.intersolarsystem.worldgen;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * The mod's biomes may borrow vanilla features, but none that places a vanilla ore: the dead Earth and the
 * other worlds hand out their minerals through the mod's own ores. Vanilla fossils are out too: their overlay
 * puts coal (and, deep down, diamonds) into the skeleton.
 */
class BiomeFeaturesTest {
	/** Vanilla "ore_*" features that only lay down stone, dirt or gravel blobs. */
	private static final Set<String> STONE_BLOBS = Set.of("ore_tuff", "ore_gravel", "ore_dirt", "ore_clay",
			"ore_granite_upper", "ore_granite_lower", "ore_diorite_upper", "ore_diorite_lower",
			"ore_andesite_upper", "ore_andesite_lower");

	@Test
	void noVanillaOreFeatures() throws IOException {
		Pattern id = Pattern.compile("\"minecraft:([a-z0-9_/]+)\"");
		List<String> bad = new ArrayList<>();
		List<Path> biomes;
		try (Stream<Path> files = Files.list(Path.of("src/main/resources/data/intersolarsystem/worldgen/biome"))) {
			biomes = files.toList();
		}
		for (Path biome : biomes) {
			String json = Files.readString(biome);
			int features = json.indexOf("\"features\"");
			if (features < 0) {
				continue;
			}
			Matcher m = id.matcher(json.substring(features));
			while (m.find()) {
				String f = m.group(1);
				boolean ore = f.startsWith("ore_") && !STONE_BLOBS.contains(f);
				if (ore || f.startsWith("fossil") || f.contains("geode") || f.contains("ancient_debris")) {
					bad.add(biome.getFileName() + ": minecraft:" + f);
				}
			}
		}
		assertTrue(bad.isEmpty(), "vanilla ore features in mod biomes: " + bad);
	}
}
