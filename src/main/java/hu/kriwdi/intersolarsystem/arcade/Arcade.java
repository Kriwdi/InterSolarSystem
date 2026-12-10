package hu.kriwdi.intersolarsystem.arcade;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.Minigames;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The arcade cabinet: built from a salvaged screen, a stick and a board, it plays the cartridges slotted into it
 * (found in old stores and wrecks). Pályafutár (orbit courier), Roncsfutó (wreck runner) and Burokfoltozó (hull
 * patcher); every world keeps one high-score table per game, shared by every cabinet in it.
 */
public final class Arcade {
	public static final List<String> GAMES = List.of("orbit_courier", "wreck_runner", "hull_patcher");
	public static final int TABLE = 8;

	private Arcade() {
	}

	public static Item cartridge(String game) {
		return switch (game) {
			case "orbit_courier" -> ModItems.CARTRIDGE_ORBIT_COURIER;
			case "wreck_runner" -> ModItems.CARTRIDGE_WRECK_RUNNER;
			default -> ModItems.CARTRIDGE_HULL_PATCHER;
		};
	}

	static String gameOf(ItemStack stack) {
		for (String g : GAMES) {
			if (stack.is(cartridge(g))) {
				return g;
			}
		}
		return null;
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!level.getBlockState(hit.getBlockPos()).is(ModBlocks.ARCADE_CABINET)) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer sp) {
				use(sp, hit.getBlockPos(), player.getItemInHand(hand));
			}
			return InteractionResult.SUCCESS;
		});
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, entity) -> {
			if (state.is(ModBlocks.ARCADE_CABINET) && level instanceof ServerLevel sl) {
				Data data = Data.get(sl.getServer());
				for (String g : data.eject(sl, pos)) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
							new ItemStack(cartridge(g)));
				}
			}
		});
	}

	static void use(ServerPlayer player, BlockPos pos, ItemStack held) {
		ServerLevel level = (ServerLevel) player.level();
		Data data = Data.get(level.getServer());
		String game = gameOf(held);
		if (game != null) {
			if (data.insert(level, pos, game)) {
				held.shrink(1);
				player.sendSystemMessage(Component.translatable("arcade.intersolarsystem.inserted",
						Component.translatable("arcade.intersolarsystem.game." + game)).withStyle(ChatFormatting.GREEN));
			} else {
				player.sendOverlayMessage(Component.translatable("arcade.intersolarsystem.already"));
			}
			return;
		}
		panel(player, pos);
	}

	private static void panel(ServerPlayer player, BlockPos pos) {
		ServerLevel level = (ServerLevel) player.level();
		Data data = Data.get(level.getServer());
		List<String> carts = data.carts(level, pos);
		ConsolePanel panel = ConsolePanel.of(Component.translatable("arcade.intersolarsystem.title"))
				.sub(Component.translatable("arcade.intersolarsystem.sub"));
		if (carts.isEmpty()) {
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("arcade.intersolarsystem.empty"));
		}
		for (String g : GAMES) {
			if (!carts.contains(g)) {
				continue;
			}
			panel.header(Component.translatable("arcade.intersolarsystem.game." + g));
			panel.line(ConsolePanel.Tone.HINT, Component.translatable("arcade.intersolarsystem.about." + g));
			List<Score> table = data.table(g);
			if (table.isEmpty()) {
				panel.line(ConsolePanel.Tone.TEXT, Component.translatable("arcade.intersolarsystem.no_scores"));
			}
			for (int i = 0; i < Math.min(5, table.size()); i++) {
				Score s = table.get(i);
				panel.line(i == 0 ? ConsolePanel.Tone.GOOD : ConsolePanel.Tone.TEXT,
						Component.translatable("arcade.intersolarsystem.row", i + 1, s.name(), s.score()));
			}
			panel.primary(Component.translatable("arcade.intersolarsystem.play",
					Component.translatable("arcade.intersolarsystem.game." + g)), () -> play(player, g));
		}
		if (!carts.isEmpty()) {
			panel.button(Component.translatable("arcade.intersolarsystem.eject"), () -> {
				for (String g : data.eject(level, pos)) {
					ItemStack stack = new ItemStack(cartridge(g));
					if (!player.getInventory().add(stack)) {
						Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), stack);
					}
				}
			});
		}
		panel.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	static void play(ServerPlayer player, String game) {
		if (Minigames.playing(player)) {
			return;
		}
		Data data = Data.get(player.level().getServer());
		List<Score> table = data.table(game);
		int best = table.isEmpty() ? 0 : table.get(0).score();
		Minigames.open(player, "arcade_" + game, ((ServerLevel) player.level()).getRandom().nextLong(), List.of(best),
				(p, seed, args, values) -> finish(p, game, values));
	}

	static void finish(ServerPlayer player, String game, List<Integer> values) {
		int score = values.isEmpty() ? 0 : Math.clamp(values.get(0), 0, 9_999_999);
		if (score <= 0) {
			return;
		}
		MinecraftServer server = player.level().getServer();
		int place = Data.get(server).record(game, player.getName().getString(), score);
		Component name = Component.translatable("arcade.intersolarsystem.game." + game);
		if (place == 1) {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				p.sendSystemMessage(Component.translatable("arcade.intersolarsystem.record", player.getDisplayName(),
						score, name).withStyle(ChatFormatting.GOLD));
			}
			hu.kriwdi.intersolarsystem.progress.ShipLog.record(server, "arcade_record", player.getName().getString(),
					"@arcade.intersolarsystem.game." + game, String.valueOf(score));
		} else if (place > 0) {
			player.sendSystemMessage(Component.translatable("arcade.intersolarsystem.placed", score, place, name)
					.withStyle(ChatFormatting.YELLOW));
		} else {
			player.sendSystemMessage(Component.translatable("arcade.intersolarsystem.scored", score, name)
					.withStyle(ChatFormatting.GRAY));
		}
	}

	public record Score(String name, int score) {
		static final Codec<Score> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.STRING.fieldOf("name").forGetter(Score::name),
				Codec.INT.fieldOf("score").forGetter(Score::score)).apply(i, Score::new));
	}

	/** The world's cabinets (which cartridges each holds) and its high-score tables. */
	public static final class Data extends SavedData {
		private static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).optionalFieldOf("cabinets", Map.of())
						.forGetter(d -> d.cabinets),
				Codec.unboundedMap(Codec.STRING, Score.CODEC.listOf()).optionalFieldOf("scores", Map.of())
						.forGetter(d -> d.scores)).apply(i, Data::new));
		public static final SavedDataType<Data> TYPE = new SavedDataType<>(ModIds.id("arcade"), Data::new, CODEC, null);

		private final Map<String, List<String>> cabinets = new HashMap<>();
		private final Map<String, List<Score>> scores = new HashMap<>();

		public Data() {
		}

		private Data(Map<String, List<String>> cabinets, Map<String, List<Score>> scores) {
			cabinets.forEach((k, v) -> this.cabinets.put(k, new ArrayList<>(v)));
			scores.forEach((k, v) -> this.scores.put(k, new ArrayList<>(v)));
		}

		public static Data get(MinecraftServer server) {
			return server.getDataStorage().computeIfAbsent(TYPE);
		}

		private static String key(Level level, BlockPos pos) {
			return level.dimension().identifier() + "@" + pos.asLong();
		}

		public List<String> carts(Level level, BlockPos pos) {
			return cabinets.getOrDefault(key(level, pos), List.of());
		}

		public boolean insert(Level level, BlockPos pos, String game) {
			List<String> list = cabinets.computeIfAbsent(key(level, pos), k -> new ArrayList<>());
			if (list.contains(game)) {
				return false;
			}
			list.add(game);
			setDirty();
			return true;
		}

		public List<String> eject(Level level, BlockPos pos) {
			List<String> out = cabinets.remove(key(level, pos));
			setDirty();
			return out == null ? List.of() : out;
		}

		public List<Score> table(String game) {
			return scores.getOrDefault(game, List.of());
		}

		/** Records a score; returns its place (1 = new record) or 0 if it did not make the table. */
		public int record(String game, String name, int score) {
			List<Score> list = scores.computeIfAbsent(game, k -> new ArrayList<>());
			Score s = new Score(name, score);
			list.add(s);
			list.sort(Comparator.comparingInt(Score::score).reversed());
			while (list.size() > TABLE) {
				list.remove(list.size() - 1);
			}
			setDirty();
			int place = list.indexOf(s);
			return place < 0 ? 0 : place + 1;
		}
	}
}
