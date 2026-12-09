package hu.kriwdi.intersolarsystem.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import hu.kriwdi.intersolarsystem.gear.Gear;

/** The creative menu sets slots by number and the server takes only 1..45: also the backpack slot, never the codex. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CreativeGearSlotMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V",
			shift = At.Shift.AFTER), cancellable = true)
	private void intersolarsystem$gearSlot(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
		if (packet.slotNum() == Gear.CODEX_SLOT) {
			ci.cancel();
		} else if (packet.slotNum() == Gear.BACKPACK_SLOT) {
			if (player.hasInfiniteMaterials() && (packet.itemStack().isEmpty() || packet.itemStack().is(Gear.BACKPACK))) {
				player.inventoryMenu.getSlot(Gear.BACKPACK_SLOT).setByPlayer(packet.itemStack());
				player.inventoryMenu.setRemoteSlot(Gear.BACKPACK_SLOT, packet.itemStack());
				player.inventoryMenu.broadcastChanges();
			}
			ci.cancel();
		}
	}
}
