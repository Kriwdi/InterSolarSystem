package hu.kriwdi.intersolarsystem.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import hu.kriwdi.intersolarsystem.content.ShipFurniture;

/**
 * A short line under the crosshair when it rests on something that does a thing on right-click: "Right-click: sit
 * down", "...: sleep (sets your spawn)", "...: open the storage", "...: set course". Only the mod's own machines and
 * furniture (and beds); it fades in after a moment of looking so it does not flicker while you turn.
 */
public final class LookHint implements HudElement {
	private static BlockState last;
	private static long since;

	/** The hint key of a block, or null when it has none. */
	static String hint(BlockState state) {
		Block b = state.getBlock();
		ShipFurniture.Kind kind = ShipFurniture.kind(state);
		if (kind != null) {
			return switch (kind) {
				case STORAGE -> "storage";
				case SEAT -> "sit";
				case REST -> "sleep";
				case MEDICAL -> "medical";
				case VENDING -> "vending";
				case STATUS -> "status";
				case INFO -> "info";
			};
		}
		if (b instanceof BedBlock || b instanceof hu.kriwdi.intersolarsystem.content.ShipBedBlock) {
			return "sleep";
		}
		String cls = b.getClass().getSimpleName();
		return switch (cls) {
			case "AstronautSeatBlock" -> "sit";
			case "MothershipHelmBlock", "NavigationConsoleBlock" -> "helm";
			case "RepairStationBlock" -> "repair";
			case "DiagnosticConsoleBlock", "StatusDisplayBlock" -> "diagnose";
			case "RadioSetBlock" -> "radio";
			case "DataTerminalBlock", "ManualPrinterBlock" -> "read";
			case "HangarLiftBlock" -> "lift";
			case "SonicDeterrentBlock" -> "deterrent";
			case "WaterRecyclerBlock" -> "recycler";
			case "FaultBlock" -> "fault";
			case "ShipHatchBlock", "ShipHatchTopBlock" -> "hatch";
			case "FacilityCabinetBlock", "FabricatorBlock", "CraneConsoleBlock", "SpaceCraneBlock", "PowerPanelBlock",
					"FlightPanelBlock", "HabitatConsoleBlock", "ShipMachineBlock", "SalvageMachineBlock",
					"ThrottleBlock", "ResearchShipBlock", "ReturnCollarBlock", "MiningDroneBlock", "DragonflyBlock" -> "panel";
			case "Forecaster", "WeatherStation" -> "forecast";
			default -> state.is(hu.kriwdi.intersolarsystem.content.ModBlocks.ARCADE_CABINET) ? "arcade" : null;
		};
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.gui.screen() != null) {
			return;
		}
		HitResult hit = mc.hitResult;
		if (!(hit instanceof BlockHitResult bh) || hit.getType() != HitResult.Type.BLOCK) {
			last = null;
			return;
		}
		BlockState state = mc.level.getBlockState(bh.getBlockPos());
		String key = hint(state);
		if (key == null) {
			last = null;
			return;
		}
		long now = System.currentTimeMillis();
		if (last == null || last.getBlock() != state.getBlock()) {
			last = state;
			since = now;
		}
		float alpha = Math.min(1F, Math.max(0F, (now - since - 250) / 250F));
		if (alpha <= 0.05F) {
			return;
		}
		Font font = mc.font;
		Component text = Component.translatable("hint.intersolarsystem.look." + key);
		float scale = 0.75F;
		int w = Math.round(font.width(text) * scale);
		int x = g.guiWidth() / 2 - w / 2;
		int y = g.guiHeight() / 2 + 9;
		int a = Math.round(alpha * 0xB0) << 24;
		g.fill(x - 3, y - 2, x + w + 3, y + 8, a);
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		g.text(font, text, 0, 0, (Math.round(alpha * 255) << 24) | 0xE8F4FF, false);
		g.pose().popMatrix();
	}
}
