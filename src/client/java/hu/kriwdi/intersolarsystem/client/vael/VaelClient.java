package hu.kriwdi.intersolarsystem.client.vael;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import hu.kriwdi.intersolarsystem.vael.VaelTech;

/**
 * The gravity soles' second jump: the jump key pressed again while in the air asks the server for it (which checks the
 * soles and that the player is really off the ground). One air jump until the player stands on something again.
 */
public final class VaelClient {
	private static boolean wasDown;
	private static boolean used;

	private VaelClient() {
	}

	public static void initialize() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			var player = client.player;
			if (player == null) {
				wasDown = false;
				return;
			}
			boolean down = client.options.keyJump.isDown();
			if (player.onGround() || player.isInWater() || player.isPassenger()) {
				used = false;
			} else if (down && !wasDown && !used && client.gui.screen() == null && !player.getAbilities().flying
					&& VaelTech.hasSoles(player)) {
				used = true;
				ClientPlayNetworking.send(new VaelTech.AirJump());
			}
			wasDown = down;
		});
	}
}
