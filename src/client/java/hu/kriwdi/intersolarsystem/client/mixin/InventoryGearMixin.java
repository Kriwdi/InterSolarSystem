package hu.kriwdi.intersolarsystem.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import hu.kriwdi.intersolarsystem.client.gear.GearClient;

/** The frames of the codex and backpack slots, above the offhand. */
@Mixin(InventoryScreen.class)
public abstract class InventoryGearMixin {
	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void intersolarsystem$gearFrames(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a,
			CallbackInfo ci) {
		var self = (AbstractContainerScreen<?>) (Object) this;
		GearClient.frames(graphics, self.getMenu(), ((AbstractContainerScreenAccessor) self).intersolarsystem$left(),
				((AbstractContainerScreenAccessor) self).intersolarsystem$top());
	}
}
