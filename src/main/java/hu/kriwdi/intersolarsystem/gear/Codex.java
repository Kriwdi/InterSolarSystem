package hu.kriwdi.intersolarsystem.gear;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * The codex: a book every player carries in a slot of its own (see {@link Gear}). It lists what the player has come
 * across: the mod's items, the worlds and the creatures. An entry is discovered when the item is first in the
 * inventory, the world first visited, the creature first seen; it is researched when the item is studied at a lab
 * bench, the world visited (at once), the creature killed. A researched item shows what it is made from, what it
 * goes into and what it smelts into, read from the recipes themselves.
 */
public final class Codex {
	public static final AttachmentType<CodexData> DATA = AttachmentRegistry.create(ModIds.id("codex"),
			b -> b.persistent(CodexData.CODEC).copyOnDeath().initializer(CodexData::new));

	private static final List<String> NEAR_WORLDS = List.of("earth", "earth_orbit", "moon", "mars");

	private Codex() {
	}

	public static CodexData of(ServerPlayer player) {
		return player.getAttachedOrCreate(DATA);
	}

	// ---------------------------------------------------------------- the entries that exist
	/** Every key the codex knows about, in book order: items, worlds, creatures. */
	public static List<String> allKeys() {
		List<String> out = new ArrayList<>();
		for (Item item : BuiltInRegistries.ITEM) {
			Identifier id = BuiltInRegistries.ITEM.getKey(item);
			if (id.getNamespace().equals(ModIds.MOD_ID) && !(item instanceof SpawnEggItem) && item != Gear.CODEX) {
				out.add("item:" + id);
			}
		}
		for (String body : worlds()) {
			out.add("world:" + body);
		}
		for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			if (id.getNamespace().equals(ModIds.MOD_ID) && DefaultAttributes.hasSupplier(type)) {
				out.add("creature:" + id);
			}
		}
		return out;
	}

	static List<String> worlds() {
		List<String> out = new ArrayList<>(NEAR_WORLDS);
		Worlds.ALL.forEach(w -> out.add(w.body()));
		return out;
	}

	// ---------------------------------------------------------------- learning
	/** Returns whether the entry was new; tells the player. */
	public static boolean discover(ServerPlayer player, String key) {
		CodexData d = of(player);
		if (!d.discovered.add(key)) {
			return false;
		}
		player.setAttached(DATA, d);
		player.sendOverlayMessage(Component.translatable("codex.intersolarsystem.new_entry", name(key))
				.withStyle(ChatFormatting.AQUA));
		return true;
	}

	public static boolean research(ServerPlayer player, String key) {
		CodexData d = of(player);
		boolean fresh = d.discovered.add(key) | d.researched.add(key);
		if (fresh) {
			player.setAttached(DATA, d);
			if (key.startsWith("creature:")) {
				bestiaryAdvancements(player, d);
			}
		}
		return fresh;
	}

	/** Every second or so: what the player carries, where they are, what lives near them. */
	static void look(ServerPlayer player) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (!stack.isEmpty()) {
				Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
				if (id.getNamespace().equals(ModIds.MOD_ID) && stack.getItem() != Gear.CODEX) {
					discover(player, "item:" + id);
				}
			}
		}
		String body = bodyOf(player);
		if (body != null && !of(player).researched("world:" + body)) {
			research(player, "world:" + body);
			player.sendOverlayMessage(Component.translatable("codex.intersolarsystem.new_entry", name("world:" + body))
					.withStyle(ChatFormatting.AQUA));
		}
		Set<String> seen = new LinkedHashSet<>();
		for (var e : player.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
				player.getBoundingBox().inflate(20), m -> !m.isInvisible())) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
			if (id.getNamespace().equals(ModIds.MOD_ID) && player.hasLineOfSight(e)) {
				discover(player, "creature:" + id);
				seen.add("creature:" + id);
			}
		}
		// The bestiary: every second a creature stays in sight adds to what is known of it.
		if (!seen.isEmpty()) {
			CodexData d = of(player);
			for (String key : seen) {
				int before = d.watched(key);
				int after = before + 1;
				d.watched.put(key, after);
				for (int page = 2; page <= PAGES; page++) {
					if (before < WATCH[page - 1] && after >= WATCH[page - 1] && !d.researched(key)) {
						player.sendSystemMessage(Component.translatable("bestiary.intersolarsystem.page_opened", name(key),
								Component.translatable("bestiary.intersolarsystem.heading." + page)));
					}
				}
				if (before < WATCH[PAGES - 1] && after >= WATCH[PAGES - 1]) {
					bestiaryAdvancements(player, d);
				}
			}
			player.setAttached(DATA, d);
		}
	}

	/** A full bestiary entry (watched long enough, or studied by a kill), and all of them. */
	static void bestiaryAdvancements(ServerPlayer player, CodexData d) {
		int full = 0;
		int all = 0;
		for (String key : allKeys()) {
			if (key.startsWith("creature:")) {
				all++;
				if (d.researched(key) || d.watched(key) >= WATCH[PAGES - 1]) {
					full++;
				}
			}
		}
		if (full > 0) {
			hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/bestiary");
		}
		if (full == all) {
			hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "shiplife/bestiary_all");
		}
	}

	/** The bestiary's pages per creature, and how many seconds of watching open each (the last also by a kill). */
	public static final int PAGES = 3;
	static final int[] WATCH = {0, 20, 60};

	/** The pages of a creature's bestiary entry the player has opened, each headed. */
	static List<Component> bestiary(CodexData d, String key) {
		List<Component> out = new ArrayList<>();
		String id = key.substring(key.indexOf(':') + 1);
		String path = Identifier.parse(id).getPath();
		int watched = d.watched(key);
		boolean all = d.researched(key);
		for (int page = 1; page <= PAGES; page++) {
			if (all || watched >= WATCH[page - 1]) {
				out.add(Component.translatable("bestiary.intersolarsystem.heading." + page)
						.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
				out.add(Component.translatable("bestiary.intersolarsystem." + path + "." + page));
			} else {
				out.add(Component.translatable("bestiary.intersolarsystem.locked",
						Component.translatable("bestiary.intersolarsystem.heading." + page), watched, WATCH[page - 1])
						.withStyle(ChatFormatting.DARK_GRAY));
				break;
			}
		}
		return out;
	}

	static String bodyOf(ServerPlayer player) {
		var dim = player.level().dimension();
		if (dim.equals(net.minecraft.world.level.Level.OVERWORLD)) {
			return "earth";
		}
		if (dim.equals(ShipDimensions.ORBIT)) {
			return "earth_orbit";
		}
		if (dim.equals(ShipDimensions.MOON)) {
			return "moon";
		}
		if (dim.equals(ShipDimensions.MARS)) {
			return "mars";
		}
		return Worlds.byDimension(dim).map(Worlds.World::body).orElse(null);
	}

	public static Component name(String key) {
		String id = key.substring(key.indexOf(':') + 1);
		if (key.startsWith("item:")) {
			return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).map(i -> new ItemStack(i).getHoverName())
					.orElse(Component.literal(id));
		}
		if (key.startsWith("world:")) {
			return Component.translatable("body.intersolarsystem." + id);
		}
		return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(id)).map(EntityType::getDescription)
				.orElse(Component.literal(id));
	}

	// ---------------------------------------------------------------- the book, as sent
	public static GearPayloads.Codex book(ServerPlayer player) {
		CodexData d = of(player);
		MinecraftServer server = player.level().getServer();
		Recipes recipes = Recipes.of(server);
		List<GearPayloads.Entry> out = new ArrayList<>();
		for (String key : allKeys()) {
			int state = d.researched(key) ? 2 : d.discovered(key) ? 1 : 0;
			if (state == 1 && key.startsWith("creature:")) {
				out.add(new GearPayloads.Entry(key, 1, List.of(), List.of(), "", bestiary(d, key)));
				continue;
			}
			if (state < 2) {
				out.add(new GearPayloads.Entry(key, state, List.of(), List.of(), "", List.of()));
				continue;
			}
			String id = key.substring(key.indexOf(':') + 1);
			if (key.startsWith("item:")) {
				out.add(new GearPayloads.Entry(key, 2, recipes.madeFrom.getOrDefault(id, List.of()),
						recipes.usedIn.getOrDefault(id, List.of()), recipes.smelts.getOrDefault(id, ""), List.of()));
			} else if (key.startsWith("world:")) {
				out.add(new GearPayloads.Entry(key, 2, List.of(), List.of(), "", worldFacts(id)));
			} else {
				List<Component> facts = new ArrayList<>(creatureFacts(id));
				facts.addAll(bestiary(d, key));
				out.add(new GearPayloads.Entry(key, 2, List.of(), List.of(), "", facts));
			}
		}
		// The ship's log, newest first: one entry per line written.
		List<hu.kriwdi.intersolarsystem.progress.ShipLog.Entry> log = hu.kriwdi.intersolarsystem.progress.ShipLog
				.get(server).entries();
		for (int i = log.size() - 1; i >= 0; i--) {
			var line = log.get(i);
			out.add(new GearPayloads.Entry("log:" + i, 2, List.of(), List.of(), "", List.of(line.stamp(), line.text())));
		}
		return new GearPayloads.Codex(out);
	}

	/** For the smoke test: what an item is made from and goes into, as the codex reads it. */
	public static List<String> madeFrom(MinecraftServer server, String id) {
		return Recipes.of(server).madeFrom.getOrDefault(id, List.of());
	}

	public static List<String> usedIn(MinecraftServer server, String id) {
		return Recipes.of(server).usedIn.getOrDefault(id, List.of());
	}

	private static List<Component> worldFacts(String body) {
		List<Component> facts = new ArrayList<>();
		var world = Worlds.byBody(body);
		double gravity = switch (body) {
			case "earth" -> 1.0;
			case "earth_orbit" -> 0.0;
			case "moon" -> 0.165;
			case "mars" -> 0.38;
			default -> world.map(w -> 1.0 + w.gravity()).orElse(1.0);
		};
		boolean zeroG = body.equals("earth_orbit") || world.map(Worlds.World::zeroG).orElse(false);
		facts.add(Component.translatable("codex.intersolarsystem.gravity", zeroG ? "0"
				: String.format(java.util.Locale.ROOT, "%.2f", gravity)));
		boolean air = body.equals("earth") || world.map(Worlds::breathable).orElse(false);
		facts.add(Component.translatable(air ? "codex.intersolarsystem.air_yes" : "codex.intersolarsystem.air_no"));
		world.ifPresent(w -> facts.add(Component.translatable("codex.intersolarsystem.size", w.size())));
		world.ifPresent(w -> facts.add(Component.translatable("codex.intersolarsystem.sites", w.sites().size())));
		return facts;
	}

	private static List<Component> creatureFacts(String id) {
		List<Component> facts = new ArrayList<>();
		BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(id)).ifPresent(type -> {
			@SuppressWarnings("unchecked")
			var cast = (EntityType<? extends net.minecraft.world.entity.LivingEntity>) type;
			if (DefaultAttributes.hasSupplier(type)) {
				var attrs = DefaultAttributes.getSupplier(cast);
				facts.add(Component.translatable("codex.intersolarsystem.health",
						Math.round(attrs.getValue(Attributes.MAX_HEALTH))));
				if (attrs.hasAttribute(Attributes.ATTACK_DAMAGE)) {
					facts.add(Component.translatable("codex.intersolarsystem.attack",
							Math.round(attrs.getValue(Attributes.ATTACK_DAMAGE))));
				}
			}
			facts.add(Component.translatable(type.getCategory() == MobCategory.MONSTER
					? "codex.intersolarsystem.hostile" : "codex.intersolarsystem.peaceful"));
		});
		return facts;
	}

	/** What every item is made from, goes into and smelts into, read once from the server's recipes. */
	static final class Recipes {
		final Map<String, List<String>> madeFrom = new LinkedHashMap<>();
		final Map<String, List<String>> usedIn = new LinkedHashMap<>();
		final Map<String, String> smelts = new LinkedHashMap<>();
		private static Recipes cached;
		private static Object cachedFor;

		static synchronized Recipes of(MinecraftServer server) {
			var manager = server.getRecipeManager();
			if (cached == null || cachedFor != manager) {
				cached = new Recipes(manager.getRecipes());
				cachedFor = manager;
			}
			return cached;
		}

		private Recipes(java.util.Collection<RecipeHolder<?>> all) {
			Map<String, Set<String>> uses = new LinkedHashMap<>();
			for (RecipeHolder<?> holder : all) {
				Recipe<?> recipe = holder.value();
				String result = result(recipe);
				if (result == null) {
					continue;
				}
				List<String> inputs = new ArrayList<>();
				if (!recipe.placementInfo().isImpossibleToPlace()) {
					for (Ingredient ing : recipe.placementInfo().ingredients()) {
						ing.items().findFirst().ifPresent(h -> {
							String in = BuiltInRegistries.ITEM.getKey(h.value()).toString();
							if (!inputs.contains(in)) {
								inputs.add(in);
							}
						});
					}
				}
				if (recipe instanceof AbstractCookingRecipe && !inputs.isEmpty()) {
					smelts.putIfAbsent(inputs.getFirst(), result);
					// An ingot is made from its ore, by smelting: shown under "made from" as well.
					madeFrom.putIfAbsent(result, inputs);
				} else if (!inputs.isEmpty()) {
					madeFrom.putIfAbsent(result, inputs);
				}
				for (String in : inputs) {
					uses.computeIfAbsent(in, k -> new LinkedHashSet<>()).add(result);
				}
			}
			uses.forEach((k, v) -> usedIn.put(k, new ArrayList<>(v).subList(0, Math.min(24, v.size()))));
		}

		private static String result(Recipe<?> recipe) {
			for (RecipeDisplay display : recipe.display()) {
				SlotDisplay r = display.result();
				if (r instanceof SlotDisplay.ItemStackSlotDisplay s) {
					return BuiltInRegistries.ITEM.getKey(s.stack().item().value()).toString();
				}
				if (r instanceof SlotDisplay.ItemSlotDisplay s) {
					return BuiltInRegistries.ITEM.getKey(s.item().value()).toString();
				}
			}
			return null;
		}
	}
}
