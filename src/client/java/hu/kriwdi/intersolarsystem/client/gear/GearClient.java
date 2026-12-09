package hu.kriwdi.intersolarsystem.client.gear;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import hu.kriwdi.intersolarsystem.client.ui.ShipPanel;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.gear.Gear;
import hu.kriwdi.intersolarsystem.gear.GearContainer;
import hu.kriwdi.intersolarsystem.gear.GearPayloads;

/** The client side of the codex and backpack slots: their frames, their clicks, the codex key. */
public final class GearClient {
	public static final int CREATIVE_X = 127;
	public static final int CREATIVE_Y = 20;
	private static final Identifier FRAME = ModIds.id("container/gear_slot");
	private static KeyMapping codexKey;

	private GearClient() {
	}

	public static void initialize(KeyMapping.Category category) {
		codexKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.intersolarsystem.codex",
				InputConstants.KEY_K, category));
		ClientPlayNetworking.registerGlobalReceiver(GearPayloads.Codex.TYPE, (payload, context) -> context.client().execute(() -> {
			var screen = context.client().gui.screen();
			if (screen instanceof CodexScreen codex) {
				codex.update(payload);
			} else {
				context.client().setScreenAndShow(new CodexScreen(payload));
			}
		}));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (codexKey.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					ClientPlayNetworking.send(new GearPayloads.Open(0));
				}
			}
		});
	}

	/** A click on a gear slot: true if it was taken (the codex opened, the worn backpack opened). */
	public static boolean click(Slot slot, int button) {
		if (slot == null || !(slot.container instanceof GearContainer)) {
			return false;
		}
		int which = slot.getContainerSlot() == 0 || slot.getContainerSlot() == Gear.CODEX_SLOT ? 0 : 1;
		var player = Minecraft.getInstance().player;
		if (which == 0) {
			ClientPlayNetworking.send(new GearPayloads.Open(0));
			return true;
		}
		if (button != ShipPanel.LEFT_BUTTON && slot.hasItem() && player != null
				&& player.containerMenu.getCarried().isEmpty()) {
			ClientPlayNetworking.send(new GearPayloads.Open(1));
			return true;
		}
		return false;
	}

	public static void frames(GuiGraphicsExtractor g, AbstractContainerMenu menu, int left, int top) {
		for (Slot slot : menu.slots) {
			if (slot.container instanceof GearContainer) {
				g.blitSprite(RenderPipelines.GUI_TEXTURED, FRAME, left + slot.x - 1, top + slot.y - 1, 18, 18);
			}
		}
	}

	public static void creativeFrames(GuiGraphicsExtractor g, int left, int top) {
		g.blitSprite(RenderPipelines.GUI_TEXTURED, FRAME, left + CREATIVE_X - 1, top + CREATIVE_Y - 1, 18, 18);
		g.blitSprite(RenderPipelines.GUI_TEXTURED, FRAME, left + CREATIVE_X + 17, top + CREATIVE_Y - 1, 18, 18);
	}

	/** For the screenshot test: the creative menu on its inventory tab. */
	public static void selectInventoryTab(net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen) {
		((hu.kriwdi.intersolarsystem.client.mixin.CreativeScreenInvoker) screen).intersolarsystem$selectTab(
				net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(
						net.minecraft.world.item.CreativeModeTabs.INVENTORY));
	}
}
