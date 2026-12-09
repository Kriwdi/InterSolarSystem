package hu.kriwdi.intersolarsystem.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;

/** For the screenshot test: open the creative menu's inventory tab. */
@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeScreenInvoker {
	@Invoker("selectTab")
	void intersolarsystem$selectTab(CreativeModeTab tab);
}
