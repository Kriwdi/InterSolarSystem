package hu.kriwdi.intersolarsystem.vehicle;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** The driver's switches: headlights, horn, drill and winch (keys on the client, acted on by the server). */
public final class RoverControls {
	public enum Action { LIGHTS, HORN, DRILL, TOW }

	/** Client -> server: the driver pressed a switch. */
	public record Press(int action) implements CustomPacketPayload {
		public static final Type<Press> TYPE = new Type<>(ModIds.id("rover_control"));
		public static final StreamCodec<ByteBuf, Press> CODEC = ByteBufCodecs.VAR_INT.map(Press::new, Press::action);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private RoverControls() {
	}

	static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Press.TYPE, Press.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Press.TYPE, (payload, context) -> {
			if (payload.action() < 0 || payload.action() >= Action.values().length) {
				return;
			}
			// Only the driver works the switches.
			if (context.player().getVehicle() instanceof Rover rover && rover.getControllingPassenger() == context.player()) {
				rover.control(context.player(), Action.values()[payload.action()]);
			}
		});
	}
}
