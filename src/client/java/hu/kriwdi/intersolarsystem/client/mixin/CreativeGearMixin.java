package hu.kriwdi.intersolarsystem.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;

import hu.kriwdi.intersolarsystem.client.gear.GearClient;
import hu.kriwdi.intersolarsystem.gear.Gear;

/** The creative inventory tab: the codex and backpack slots right of the armour, not over the hotbar. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeGearMixin {
	@Shadow
	private static CreativeModeTab selectedTab;

	@ModifyArg(method = "selectTab", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"),
			index = 2)
	private int intersolarsystem$gearX(Slot target, int index, int x, int y) {
		return index == Gear.CODEX_SLOT ? GearClient.CREATIVE_X : index == Gear.BACKPACK_SLOT
				? GearClient.CREATIVE_X + 18 : x;
	}

	@ModifyArg(method = "selectTab", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"),
			index = 3)
	private int intersolarsystem$gearY(Slot target, int index, int x, int y) {
		return index == Gear.CODEX_SLOT || index == Gear.BACKPACK_SLOT ? GearClient.CREATIVE_Y : y;
	}

	@Inject(method = "extractBackground", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/EditBox;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
	private void intersolarsystem$gearFrames(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a,
			CallbackInfo ci) {
		if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
			var self = (AbstractContainerScreen<?>) (Object) this;
			GearClient.creativeFrames(graphics, ((AbstractContainerScreenAccessor) self).intersolarsystem$left(),
					((AbstractContainerScreenAccessor) self).intersolarsystem$top());
		}
	}
}
