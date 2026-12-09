package hu.kriwdi.intersolarsystem.survey;

import java.util.function.Function;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Finding one's way and what is out there: the holomap, the resource scanners and the lost expeditions. Registers
 * their items, the expeditions' transponder, the packets, the charting and building ticks and the test command
 * ({@code /iss survey chart|expedition ...}).
 */
public final class Survey {
	public static final Block TRANSPONDER = ModBlocks.registerExternal("expedition_transponder",
			Expeditions.Transponder::new, BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F)
					.sound(SoundType.METAL).lightLevel(s -> 7).noLootTable());

	public static final Item HOLOMAP = item("holomap", HoloMap.Slate::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.UNCOMMON));
	public static final Item RESOURCE_SCANNER = item("resource_scanner", p -> new Scanner.Device(p, false),
			new Item.Properties().durability(41));
	public static final Item SURVEY_SCANNER = item("deep_scanner", p -> new Scanner.Device(p, true),
			new Item.Properties().durability(65).rarity(Rarity.UNCOMMON));
	public static final Item CREW_TAG = item("crew_tag", Item::new, new Item.Properties().stacksTo(1));
	public static final Item MISSION_PATCH = item("mission_patch", Item::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.EPIC));

	private Survey() {
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(SurveyPayloads.Cells.TYPE, SurveyPayloads.Cells.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SurveyPayloads.Open.TYPE, SurveyPayloads.Open.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SurveyPayloads.Track.TYPE, SurveyPayloads.Track.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SurveyPayloads.Pulse.TYPE, SurveyPayloads.Pulse.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SurveyPayloads.Request.TYPE, SurveyPayloads.Request.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SurveyPayloads.Request.TYPE, (payload, context) -> context
				.server().execute(() -> HoloMap.request(context.player(), payload)));
		ServerTickEvents.END_SERVER_TICK.register(Charts::tick);
		Expeditions.register();
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer player) {
				SurveyMarks.died(player);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Charts.forget(handler.getPlayer()
				.getUUID()));
		CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(Commands
				.literal("iss").then(Commands.literal("survey")
						.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.literal("chart").then(Commands.argument("radius",
								IntegerArgumentType.integer(1, 12)).executes(c -> chart(c.getSource(),
										IntegerArgumentType.getInteger(c, "radius")))))
						.then(Commands.literal("expedition")
								.then(Commands.literal("list").executes(c -> list(c.getSource())))
								.then(Commands.literal("goto").then(Commands.argument("id", StringArgumentType.word())
										.then(Commands.argument("site", IntegerArgumentType.integer(0, 2))
												.executes(c -> go(c.getSource(), StringArgumentType.getString(c,
														"id"), IntegerArgumentType.getInteger(c, "site"))))))
								.then(Commands.literal("reset").executes(c -> reset(c.getSource())))))));
	}

	private static int chart(CommandSourceStack source, int radius) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		int n = Charts.chartAround(player.level(), player.blockPosition(), radius);
		source.sendSuccess(() -> Component.literal("Charted " + n + " new chunks; "
				+ Charts.of(player.level()).size() + " in this world."), false);
		return n;
	}

	private static int list(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		int bits = player == null ? 0 : Expeditions.State.get(source.getServer()).found(player.getUUID());
		for (Expeditions.Expedition e : Expeditions.ALL) {
			ServerLevel level = source.getServer().getLevel(e.dimension());
			StringBuilder line = new StringBuilder(e.id() + " (" + e.dimension().identifier().getPath() + "):");
			for (int s = 0; s < Expeditions.SITES; s++) {
				int[] p = level == null ? new int[] {0, 0} : Expeditions.plan(level, e, s);
				BlockPos b = Expeditions.State.get(source.getServer()).beacon(e, s);
				line.append(" [").append(s).append(' ').append(p[0]).append(',').append(p[1])
						.append(b == null ? " planned" : " built").append(Expeditions.found(bits, e, s) ? " found"
								: "").append(']');
			}
			source.sendSuccess(() -> Component.literal(line.toString()), false);
		}
		return 1;
	}

	private static int go(CommandSourceStack source, String id, int site) {
		ServerPlayer player = source.getPlayer();
		Expeditions.Expedition e = Expeditions.ALL.stream().filter(x -> x.id().equals(id)).findFirst().orElse(null);
		if (player == null || e == null) {
			source.sendFailure(Component.literal("No such expedition: " + id));
			return 0;
		}
		ServerLevel level = source.getServer().getLevel(e.dimension());
		if (level == null) {
			return 0;
		}
		BlockPos b = Expeditions.ensure(level, e, site);
		player.teleport(new net.minecraft.world.level.portal.TeleportTransition(level,
				net.minecraft.world.phys.Vec3.atBottomCenterOf(Expeditions.ground(level, b.getX() + 3, b.getZ() + 3)),
				net.minecraft.world.phys.Vec3.ZERO, player.getYRot(), 0.0F,
				net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
		return 1;
	}

	private static int reset(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player != null) {
			Expeditions.State st = Expeditions.State.get(source.getServer());
			st.found.remove(player.getUUID());
			st.setDirty();
			source.sendSuccess(() -> Component.literal("Expedition finds forgotten."), false);
		}
		return 1;
	}
}
