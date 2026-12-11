package hu.kriwdi.intersolarsystem.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import hu.kriwdi.intersolarsystem.client.hud.HudEditorScreen;
import hu.kriwdi.intersolarsystem.client.hud.HudLayout;
import hu.kriwdi.intersolarsystem.client.progress.ClientObjectives;
import hu.kriwdi.intersolarsystem.client.progress.ObjectivesHud;
import hu.kriwdi.intersolarsystem.client.progress.ObjectivesScreen;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipStatusPayload;
import hu.kriwdi.intersolarsystem.client.repair.PressureScreen;
import hu.kriwdi.intersolarsystem.client.repair.ValveScreen;
import hu.kriwdi.intersolarsystem.client.repair.WiringScreen;
import hu.kriwdi.intersolarsystem.ship.NavigationPayloads;
import hu.kriwdi.intersolarsystem.ship.RepairBoardPayloads;

public class InterSolarSystemClient implements ClientModInitializer {
	/** Items of the long-voyage content with a tooltip under {@code tooltip.intersolarsystem.<id>}. */
	public static final java.util.Set<String> TOOLTIPS = new java.util.HashSet<>(java.util.List.of(
			"recycler_membrane", "water_recycler", "power_panel", "corona_sampler", "solar_plasma_crystal", "resonator_crystal", "vent_drone",
			"sonic_deterrent", "hand_resonator", "choir_pearl", "leviathan_scale", "burrower_tooth", "tooth_blade", "scale_plating",
			"lightning_gland", "bottled_lightning", "sulfur_heart", "medusa_gel", "dune_mandible"));

	@Override
	public void onInitializeClient() {
		// The seat a player rides while sitting is invisible.
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
				hu.kriwdi.intersolarsystem.content.ModEntities.SEAT, net.minecraft.client.renderer.entity.NoopRenderer::new);
		hu.kriwdi.intersolarsystem.client.creature.CreatureClient.register();
		hu.kriwdi.intersolarsystem.client.game.MinigameClient.register();
		hu.kriwdi.intersolarsystem.client.vehicle.RoverClient.register();
		hu.kriwdi.intersolarsystem.client.gear.BackpackLayer.register();
		hu.kriwdi.intersolarsystem.client.render.DeckSignRenderer.register();
		hu.kriwdi.intersolarsystem.client.render.StatusDisplayRenderer.register();
		hu.kriwdi.intersolarsystem.client.render.GraffitiRenderer.register();
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.content.Graffiti.Open.TYPE,
				(payload, context) -> context.client().execute(() -> context.client().setScreenAndShow(
						new hu.kriwdi.intersolarsystem.client.ui.GraffitiScreen(payload))));
		// The server is the only source of truth: the client just stores the last status and draws it.
		ClientPlayNetworking.registerGlobalReceiver(ShipStatusPayload.TYPE, (payload, context) -> {
			Minecraft minecraft = context.client();
			minecraft.execute(() -> {
				if (minecraft.level != null) {
					ClientShipStatus.set(payload.snapshot(), minecraft.level.getGameTime(), minecraft.level);
				}
			});
		});
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.ship.ShipLife.Status.TYPE,
				(payload, context) -> context.client().execute(() -> ClientShipStatus.life = payload));
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.space.VacuumStatusPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (context.client().level != null) {
						HelmetHudElement.update(payload, context.client().level.getGameTime());
					}
				}));
		ClientPlayNetworking.registerGlobalReceiver(RepairBoardPayloads.Open.TYPE, (payload, context) -> {
			Minecraft minecraft = context.client();
			minecraft.execute(() -> minecraft.setScreenAndShow(switch (payload.kind()) {
				case WIRING -> new WiringScreen(payload.seed(), payload.size());
				case VALVE -> new ValveScreen(payload.seed(), payload.size());
				case PRESSURE -> new PressureScreen(payload.seed(), payload.size());
			}));
		});
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.core.ConsolePanel.Show.TYPE,
				(payload, context) -> context.client().execute(() -> context.client().setScreenAndShow(
						new hu.kriwdi.intersolarsystem.client.ui.ConsolePanelScreen(payload))));
		DeepNames.register();
		ClientPlayNetworking.registerGlobalReceiver(NavigationPayloads.Open.TYPE, (payload, context) -> {
			Minecraft minecraft = context.client();
			hu.kriwdi.intersolarsystem.travel.SolarSystem.setDiscovered(payload.discovered());
			minecraft.execute(() -> minecraft.setScreenAndShow(
					new NavigationScreen(payload.engineTier(), payload.gameTime(), payload.blocker(),
							payload.here(), payload.mothershipAt(), payload.visited())));
		});
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.ship.ShipViewPayload.TYPE,
				(payload, context) -> context.client().execute(() -> hu.kriwdi.intersolarsystem.client.sky.ShipView
						.accept(payload)));
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK
				.register(hu.kriwdi.intersolarsystem.client.sky.ShipView::tick);
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(ZeroGravity::tick);
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			var item = stack.getItem();
			String key = item == hu.kriwdi.intersolarsystem.content.ModItems.SAFETY_TETHER ? "safety_tether"
					: item == hu.kriwdi.intersolarsystem.content.ModItems.TETHER_SPOOL ? "tether_spool"
					: item == hu.kriwdi.intersolarsystem.content.ModItems.MMU_PACK ? "mmu_pack"
					: item == hu.kriwdi.intersolarsystem.content.ModItems.NITROGEN_TANK ? "nitrogen_tank"
					: item == hu.kriwdi.intersolarsystem.content.ModItems.OXYGEN_CANISTER ? "oxygen_canister"
					: item == hu.kriwdi.intersolarsystem.content.ModItems.ROVER_MEMORY_CORE ? "rover_memory_core"
					: item == hu.kriwdi.intersolarsystem.body.MedicalItems.RESPIRATOR ? "respirator"
					: item == hu.kriwdi.intersolarsystem.camp.CampItems.FIELD_RADIO ? "field_radio"
					: item == hu.kriwdi.intersolarsystem.content.ModItems.SCRAP_SENSOR ? "scrap_sensor"
					: item == hu.kriwdi.intersolarsystem.survey.Survey.HOLOMAP ? "holomap"
					: item == hu.kriwdi.intersolarsystem.survey.Survey.RESOURCE_SCANNER ? "resource_scanner"
					: item == hu.kriwdi.intersolarsystem.survey.Survey.SURVEY_SCANNER ? "deep_scanner"
					: item == hu.kriwdi.intersolarsystem.survey.Survey.TRANSPONDER.asItem() ? "expedition_transponder"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.DATA_CORE ? "data_core"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.FLIGHT_RECORDER ? "flight_recorder"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.PRIMER ? "vael_primer"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.GRAVITY_SOLES ? "gravity_soles"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.GRAVITY_LIFTER ? "gravity_lifter"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.VAEL_WEAVE ? "vael_weave"
					: item == hu.kriwdi.intersolarsystem.vael.VaelTech.SINGULARITY_CELL.asItem() ? "singularity_cell"
					: item == hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.PANEL.asItem() ? "habitat_panel"
					: item == hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.WINDOW.asItem() ? "habitat_window"
					: item == hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.POWER_PORT.asItem() ? "power_port"
					: item == hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.HATCH.asItem() ? "airlock_hatch"
					: item == hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.OXYGEN_GENERATOR.asItem() ? "oxygen_generator"
					: item == hu.kriwdi.intersolarsystem.habitat.HabitatBlocks.HYDROPONIC_TRAY.asItem() ? "hydroponic_tray"
					: item == hu.kriwdi.intersolarsystem.content.UrbanBlocks.RTG.asItem() ? "rtg"
					: item == hu.kriwdi.intersolarsystem.camp.CampItems.SCOUT_TAGS ? "scout_tags"
					: item == hu.kriwdi.intersolarsystem.camp.CampBoard.BLOCK.asItem() ? "camp_board"
					: item == hu.kriwdi.intersolarsystem.weather.WeatherStation.BLOCK.asItem() ? "weather_station"
					: item == hu.kriwdi.intersolarsystem.vehicle.Rovers.ROVER_DRILL ? "rover_drill"
					: item == hu.kriwdi.intersolarsystem.vehicle.Rovers.ROVER_WINCH ? "rover_winch"
					: item == hu.kriwdi.intersolarsystem.vehicle.Rovers.SCOUT_ROVER_ITEM ? "scout_rover"
					: item == hu.kriwdi.intersolarsystem.vehicle.Rovers.HAULER_ROVER_ITEM ? "hauler_rover" : null;
			if (item instanceof hu.kriwdi.intersolarsystem.body.MedicalItems.MedicalItem medical) {
				key = medical.kind().id();
			} else if (item == hu.kriwdi.intersolarsystem.body.MedicalItems.DOSIMETER) {
				key = "dosimeter";
			} else if (key == null) {
				var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
				if (id.getNamespace().equals(ModIds.MOD_ID) && TOOLTIPS.contains(id.getPath())) {
					key = id.getPath();
				}
			}
			if (key != null) {
				lines.add(net.minecraft.network.chat.Component.translatable("tooltip.intersolarsystem." + key)
						.withStyle(net.minecraft.ChatFormatting.GRAY));
			}
			var custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
			if (custom != null && custom.copyTag().getBooleanOr(hu.kriwdi.intersolarsystem.vael.VaelTech.SOLES, false)) {
				lines.add(net.minecraft.network.chat.Component.translatable("tooltip.intersolarsystem.soles_fitted")
						.withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
			}
			if (item == hu.kriwdi.intersolarsystem.content.ModItems.SPACE_SUIT) {
				float integrity = hu.kriwdi.intersolarsystem.body.SuitWear.integrity(stack);
				lines.add(net.minecraft.network.chat.Component.translatable("tooltip.intersolarsystem.suit_integrity",
						Math.round(integrity * 100)).withStyle(integrity < hu.kriwdi.intersolarsystem.body.SuitWear.FAILING
								? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.space.EvaPayloads.Tether.TYPE,
				(payload, context) -> context.client().execute(() -> ZeroGravity.accept(payload)));
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.space.EvaPayloads.Debris.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (context.client().level != null) {
						ZeroGravity.accept(payload, context.client().level.getGameTime());
					}
				}));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientShipStatus.clear();
			ZeroGravity.clear();
			hu.kriwdi.intersolarsystem.client.sky.ShipView.clear();
			hu.kriwdi.intersolarsystem.client.sky.ClientManeuver.clear();
			ClientObjectives.clear();
			hu.kriwdi.intersolarsystem.client.hud.Notifications.clear();
			hu.kriwdi.intersolarsystem.client.hud.Tips.reset();
			hu.kriwdi.intersolarsystem.client.weather.ForecastHud.clear();
			// A tape still playing would go on over the title screen.
			hu.kriwdi.intersolarsystem.client.lore.TapePlayer.stop();
		});
		// Every HUD piece goes through HudLayout, so the HUD editor (H) can move, scale or hide it.
		HudLayout.add("ship_status", ModIds.id("ship_status"), new ShipHudElement(),
				(w, h) -> new HudLayout.Box(4, 4, 150, 104), ShipHudElement::live);
		HudElementRegistry.addLast(ModIds.id("helmet"), new HelmetHudElement());
		HudElementRegistry.addLast(ModIds.id("look_hint"), new hu.kriwdi.intersolarsystem.client.hud.LookHint());
		HudLayout.add("radar", ModIds.id("radar"), new RadarHudElement(),
				(w, h) -> new HudLayout.Box(w - 104, 8, 96, 132),
				hu.kriwdi.intersolarsystem.client.sky.ClientManeuver::active);
		HudLayout.add("tape", ModIds.id("tape"), new hu.kriwdi.intersolarsystem.client.lore.TapePlayer(),
				(w, h) -> new HudLayout.Box((w - Math.min(320, w - 20)) / 2 - 4, h - 106, Math.min(320, w - 20) + 8, 44),
				hu.kriwdi.intersolarsystem.client.lore.TapePlayer::playing);
		HudLayout.add("objectives", ModIds.id("objectives"), new ObjectivesHud.Card(), ObjectivesHud::cardBox,
				ObjectivesHud::cardLive);
		HudLayout.add("objective_banner", ModIds.id("objective_banner"), new ObjectivesHud.Banner(),
				ObjectivesHud::bannerBox, () -> ClientObjectives.banner() != null);
		HudLayout.add("body", ModIds.id("body"), new hu.kriwdi.intersolarsystem.client.body.BodyHudElement(),
				hu.kriwdi.intersolarsystem.client.body.BodyHudElement::box,
				hu.kriwdi.intersolarsystem.client.body.BodyHudElement::live);
		HudLayout.add("rover", ModIds.id("rover"), new hu.kriwdi.intersolarsystem.client.vehicle.RoverHudElement(),
				hu.kriwdi.intersolarsystem.client.vehicle.RoverHudElement::box,
				hu.kriwdi.intersolarsystem.client.vehicle.RoverHudElement::live);
		hu.kriwdi.intersolarsystem.client.survey.SurveyClient.hud();
		hu.kriwdi.intersolarsystem.client.weather.ForecastHud.register();
		HudLayout.add("notifications", ModIds.id("notifications"),
				new hu.kriwdi.intersolarsystem.client.hud.Notifications.Popups(),
				hu.kriwdi.intersolarsystem.client.hud.Notifications::box,
				hu.kriwdi.intersolarsystem.client.hud.Notifications::live);
		hu.kriwdi.intersolarsystem.client.hud.Notifications.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK
				.register(hu.kriwdi.intersolarsystem.client.hud.Tips::tick);
		HudLayout.registerVanilla();
		HudLayout.load();
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.progress.ObjectivesPayload.TYPE,
				(payload, context) -> context.client().execute(() -> ClientObjectives.accept(payload)));
		KeyMapping.Category category = KeyMapping.Category.register(ModIds.id("main"));
		KeyMapping journal = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.intersolarsystem.objectives",
				InputConstants.KEY_O, category));
		KeyMapping editor = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.intersolarsystem.hud_editor",
				InputConstants.KEY_H, category));
		KeyMapping notes = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.intersolarsystem.notifications",
				InputConstants.KEY_J, category));
		hu.kriwdi.intersolarsystem.client.gear.GearClient.initialize(category);
		hu.kriwdi.intersolarsystem.client.vael.VaelClient.initialize();
		hu.kriwdi.intersolarsystem.client.survey.SurveyClient.initialize(category);
		hu.kriwdi.intersolarsystem.client.vehicle.RoverClient.keys(category);
		hu.kriwdi.intersolarsystem.client.weather.WeatherClient.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (journal.consumeClick()) {
				if (client.gui.screen() == null && client.player != null) {
					client.setScreenAndShow(new ObjectivesScreen());
				}
			}
			while (notes.consumeClick()) {
				if (client.gui.screen() == null && client.player != null) {
					client.setScreenAndShow(new hu.kriwdi.intersolarsystem.client.hud.NotificationLogScreen());
				}
			}
			while (editor.consumeClick()) {
				if (client.gui.screen() == null && client.player != null) {
					client.setScreenAndShow(new HudEditorScreen(null));
				}
			}
		});
		hu.kriwdi.intersolarsystem.client.lore.LoreClient.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK
				.register(client -> hu.kriwdi.intersolarsystem.client.lore.TapePlayer.tick());
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.intersolarsystem.ship.ManeuverPayload.TYPE,
				(payload, context) -> context.client().execute(() -> hu.kriwdi.intersolarsystem.client.sky.ClientManeuver
						.accept(payload)));
	}
}
