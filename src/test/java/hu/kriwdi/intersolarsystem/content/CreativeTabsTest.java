package hu.kriwdi.intersolarsystem.content;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** Every item of the mod lands in a tab, and every tab gets a fair share (dumped to build/creative_tabs.txt). */
class CreativeTabsTest {
	@Test
	void everyTabIsUsed() throws IOException {
		Path assets = Path.of("src/main/resources/assets/intersolarsystem");
		Map<ModCreativeTab.Tab, TreeSet<String>> tabs = new EnumMap<>(ModCreativeTab.Tab.class);
		List<Path> items;
		try (Stream<Path> files = Files.list(assets.resolve("items"))) {
			items = files.toList();
		}
		for (Path item : items) {
			String id = item.getFileName().toString().replace(".json", "");
			boolean block = Files.exists(assets.resolve("blockstates/" + id + ".json"));
			tabs.computeIfAbsent(ModCreativeTab.tabOf(id, block), t -> new TreeSet<>()).add(id);
		}
		StringBuilder dump = new StringBuilder();
		tabs.forEach((tab, ids) -> dump.append(tab).append(" (").append(ids.size()).append("): ")
				.append(String.join(" ", ids)).append("\n\n"));
		Files.createDirectories(Path.of("build"));
		Files.writeString(Path.of("build/creative_tabs.txt"), dump);
		for (ModCreativeTab.Tab tab : ModCreativeTab.Tab.values()) {
			assertTrue(tabs.containsKey(tab) && tabs.get(tab).size() >= 10, tab + " has too few items");
		}
	}
}
