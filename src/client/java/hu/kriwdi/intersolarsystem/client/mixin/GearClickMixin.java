package hu.kriwdi.intersolarsystem.client.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;

import hu.kriwdi.intersolarsystem.client.gear.GearClient;

/** A click on the codex slot opens the codex; a right click on a worn backpack opens it. */
@Mixin(AbstractContainerScreen.class)
public abstract class GearClickMixin {
	@Shadow
	private @Nullable Slot getHoveredSlot(double x, double y) {
		throw new AssertionError();
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$gearClick(MouseButtonEvent event, boolean doubleClick,
			CallbackInfoReturnable<Boolean> cir) {
		if (GearClient.click(getHoveredSlot(event.x(), event.y()), event.button())) {
			cir.setReturnValue(true);
		}
	}
}
