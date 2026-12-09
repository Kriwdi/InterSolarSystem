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

	private static void steer(Minecraft client) {
		if (client.player != null && client.player.getVehicle() instanceof Rover rover
				&& rover.getControllingPassenger() == client.player) {
			Input keys = client.player.input.keyPresses;
			rover.setInput(keys.left(), keys.right(), keys.forward(), keys.backward(), keys.jump());
		}
	}
}
