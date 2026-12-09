package hu.kriwdi.intersolarsystem.client.vehicle;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Input;

import hu.kriwdi.intersolarsystem.vehicle.Rover;
import hu.kriwdi.intersolarsystem.vehicle.Rovers;

/** Rover rendering, and the driver's keys handed to the rover each tick (as the client does for boats). */
public final class RoverClient {
	private RoverClient() {
	}

	public static void register() {
		ModelLayerRegistry.registerModelLayer(RoverRenderer.SCOUT, RoverModel::scout);
		ModelLayerRegistry.registerModelLayer(RoverRenderer.HAULER, RoverModel::hauler);
		EntityRendererRegistry.register(Rovers.SCOUT_ROVER, c -> new RoverRenderer(c, RoverRenderer.SCOUT, "scout"));
		EntityRendererRegistry.register(Rovers.HAULER_ROVER, c -> new RoverRenderer(c, RoverRenderer.HAULER, "hauler"));
		ClientTickEvents.START_CLIENT_TICK.register(RoverClient::steer);
	}

	private static net.minecraft.client.KeyMapping lightsKey;
	private static net.minecraft.client.KeyMapping hornKey;
	private static net.minecraft.client.KeyMapping drillKey;
	private static net.minecraft.client.KeyMapping towKey;

	/** The driver's switches: headlights (N) and horn (G). */
	public static void keys(net.minecraft.client.KeyMapping.Category category) {
		lightsKey = net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
				new net.minecraft.client.KeyMapping("key.intersolarsystem.rover_lights",
						com.mojang.blaze3d.platform.InputConstants.KEY_N, category));
		hornKey = net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
				new net.minecraft.client.KeyMapping("key.intersolarsystem.rover_horn",
						com.mojang.blaze3d.platform.InputConstants.KEY_G, category));
		drillKey = net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
				new net.minecraft.client.KeyMapping("key.intersolarsystem.rover_drill",
						com.mojang.blaze3d.platform.InputConstants.KEY_V, category));
		towKey = net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
				new net.minecraft.client.KeyMapping("key.intersolarsystem.rover_tow",
						com.mojang.blaze3d.platform.InputConstants.KEY_B, category));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			boolean driving = client.player != null && client.player.getVehicle() instanceof Rover rover
					&& rover.getControllingPassenger() == client.player;
			while (lightsKey.consumeClick()) {
				if (driving) {
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
							new hu.kriwdi.intersolarsystem.vehicle.RoverControls.Press(
									hu.kriwdi.intersolarsystem.vehicle.RoverControls.Action.LIGHTS.ordinal()));
				}
			}
			while (drillKey.consumeClick()) {
				if (driving) {
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
							new hu.kriwdi.intersolarsystem.vehicle.RoverControls.Press(
									hu.kriwdi.intersolarsystem.vehicle.RoverControls.Action.DRILL.ordinal()));
				}
			}
			while (towKey.consumeClick()) {
				if (driving) {
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
							new hu.kriwdi.intersolarsystem.vehicle.RoverControls.Press(
									hu.kriwdi.intersolarsystem.vehicle.RoverControls.Action.TOW.ordinal()));
				}
			}
			while (hornKey.consumeClick()) {
				if (driving) {
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
							new hu.kriwdi.intersolarsystem.vehicle.RoverControls.Press(
									hu.kriwdi.intersolarsystem.vehicle.RoverControls.Action.HORN.ordinal()));
				}
			}
		});
	}

	private static void steer(Minecraft client) {
		if (client.player != null && client.player.getVehicle() instanceof Rover rover
				&& rover.getControllingPassenger() == client.player) {
			Input keys = client.player.input.keyPresses;
			rover.setInput(keys.left(), keys.right(), keys.forward(), keys.backward(), keys.jump());
		}
	}
}
