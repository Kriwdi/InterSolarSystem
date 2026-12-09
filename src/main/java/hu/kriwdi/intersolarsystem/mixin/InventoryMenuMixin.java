package hu.kriwdi.intersolarsystem.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.gear.Gear;
import hu.kriwdi.intersolarsystem.gear.GearContainer;

/** The codex and backpack slots (46, 47), beside the offhand; shift-clicks into and out of the backpack slot. */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractCraftingMenu {
	private InventoryMenuMixin(MenuType<?> type, int id, int w, int h) {
		super(type, id, w, h);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void intersolarsystem$gearSlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
		GearContainer gear = new GearContainer(owner);
		addSlot(new GearContainer.GearSlot(gear, 0, 77, 26));
		addSlot(new GearContainer.GearSlot(gear, 1, 77, 44));
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$gearQuickMove(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (index == Gear.CODEX_SLOT) {
			cir.setReturnValue(ItemStack.EMPTY);
		} else if (index == Gear.BACKPACK_SLOT) {
			var slot = slots.get(index);
			ItemStack stack = slot.getItem();
			if (!stack.isEmpty() && moveItemStackTo(stack, 9, 45, false)) {
				slot.setByPlayer(ItemStack.EMPTY);
			}
			cir.setReturnValue(ItemStack.EMPTY);
		} else if (index >= 9 && index <= 45 && slots.get(index).getItem().is(Gear.BACKPACK)
				&& !slots.get(Gear.BACKPACK_SLOT).hasItem()) {
			slots.get(Gear.BACKPACK_SLOT).setByPlayer(slots.get(index).getItem().copy());
			slots.get(index).setByPlayer(ItemStack.EMPTY);
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
