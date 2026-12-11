package hu.kriwdi.intersolarsystem.client.render;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.content.StatusDisplayBlockEntity;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;

/**
 * Writes the ship's status on the bridge's status wall: three blocks wide, a little under two high, lit, in the
 * player's language.
 */
public class StatusDisplayRenderer implements BlockEntityRenderer<StatusDisplayBlockEntity, StatusDisplayRenderer.State> {
	private static final float FRONT = 0.5F - 1.0F / 16.0F - 0.006F;
	private static final float SCREEN_W = 2.8F;
	private static final float SCREEN_H = 1.6F;
	/** The text's wrap width in font pixels. */
	private static final int WRAP = 230;
	private static final int FULL_BRIGHT = 0xF000F0;
	private static final String[] SYSTEMS = {"coolant", "power", "air", "vents", "reactor"};

	public static class State extends BlockEntityRenderState {
		Direction facing = Direction.NORTH;
		boolean linked;
		String location = "";
		String target = "";
		String fault = "";
		int[] numbers = new int[6];
		long time;
	}

	private final Font font;

	public StatusDisplayRenderer(BlockEntityRendererProvider.Context context) {
		this.font = context.font();
	}

	public static void register() {
		BlockEntityRendererRegistry.register(UrbanBlocks.STATUS_DISPLAY_ENTITY, StatusDisplayRenderer::new);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(StatusDisplayBlockEntity display, State state, float partialTicks, Vec3 camera,
			ModelFeatureRenderer.CrumblingOverlay breaking) {
		BlockEntityRenderState.extractBase(display, state, breaking);
		var block = display.getBlockState();
		if (block.hasProperty(ShipFacingBlock.FACING)) {
			state.facing = block.getValue(ShipFacingBlock.FACING);
		}
		state.linked = display.linked();
		state.location = display.location();
		state.target = display.target();
		state.fault = display.fault();
		for (int i = 0; i < 6; i++) {
			state.numbers[i] = display.number(i);
		}
		state.time = display.getLevel() == null ? 0 : display.getLevel().getGameTime();
	}

	/** The screen's lines, each with its colour. */
	static List<Object[]> lines(State s) {
		List<Object[]> out = new ArrayList<>();
		if (!s.linked) {
			out.add(new Object[] {Component.translatable("status_display.intersolarsystem.title"), 0xFF7FD8FF});
			out.add(new Object[] {Component.translatable("status_display.intersolarsystem.no_link"), 0xFFFFB74D});
			return out;
		}
		out.add(new Object[] {Component.translatable("status_display.intersolarsystem.title"), 0xFF7FD8FF});
		if (s.target.isEmpty()) {
			out.add(new Object[] {Component.translatable("mothership.intersolarsystem.diag.parked",
					Component.translatable("mothership.intersolarsystem.place." + s.location)), 0xFFE8F4FF});
		} else {
			out.add(new Object[] {Component.translatable("mothership.intersolarsystem.diag.underway",
					Component.translatable("mothership.intersolarsystem.place." + s.target)), 0xFFE8F4FF});
			int pct = s.numbers[1];
			int filled = Math.round(pct / 5F);
			MutableComponent bar = Component.literal("█".repeat(filled)).withStyle(ChatFormatting.AQUA)
					.append(Component.literal("░".repeat(20 - filled)).withStyle(ChatFormatting.DARK_GRAY))
					.append(Component.literal(" " + pct + "%  ").withStyle(ChatFormatting.WHITE))
					.append(Component.translatable("mothership.intersolarsystem.diag.leg", s.numbers[0])
							.withStyle(ChatFormatting.GRAY));
			out.add(new Object[] {bar, 0xFFFFFFFF});
		}
		for (String system : SYSTEMS) {
			boolean ok = !s.fault.equals(system);
			out.add(new Object[] {Component.literal(ok ? "✔ " : "✘ ")
					.append(Component.translatable("mothership.intersolarsystem.fault." + system)),
					ok ? 0xFF81C784 : ((s.time / 10) % 2 == 0 ? 0xFFEF5350 : 0xFFB71C1C)});
		}
		if (s.fault.isEmpty()) {
			out.add(new Object[] {Component.translatable("mothership.intersolarsystem.diag.nominal"), 0xFF81C784});
		} else {
			out.add(new Object[] {Component.translatable(s.fault.equals("vents")
					? "mothership.intersolarsystem.diag.fix_vents" : s.fault.equals("reactor")
					? "mothership.intersolarsystem.diag.fix_reactor" : "mothership.intersolarsystem.diag.fix_kit",
					Component.translatable("mothership.intersolarsystem.fault." + s.fault)), 0xFFEF5350});
		}
		out.add(new Object[] {Component.translatable("spaceport.intersolarsystem.panel.drive", s.numbers[2])
				.append("  ·  ").append(Component.translatable("spaceport.intersolarsystem.panel.modules"))
				.append(" " + s.numbers[3] + "/" + s.numbers[4]), 0xFFB0BEC5});
		if (s.numbers[5] != 0) {
			out.add(new Object[] {Component.translatable("voyage.intersolarsystem.helm_storm"), 0xFFFFB74D});
		}
		return out;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		List<FormattedCharSequence> rows = new ArrayList<>();
		List<Integer> colours = new ArrayList<>();
		for (Object[] line : lines(state)) {
			for (FormattedCharSequence row : font.split((Component) line[0], WRAP)) {
				rows.add(row);
				colours.add((Integer) line[1]);
			}
		}
		float lineH = 10F;
		float scale = Math.min(SCREEN_W / WRAP, SCREEN_H / (rows.size() * lineH));
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
		// The screen's centre: half a block over the block's centre (it is a little under two blocks high).
		poseStack.translate(0.0F, 0.375F, -FRONT);
		poseStack.scale(scale, -scale, scale);
		float top = -rows.size() * lineH / 2F;
		for (int i = 0; i < rows.size(); i++) {
			collector.submitText(poseStack, -WRAP / 2F, top + i * lineH, rows.get(i), false, Font.DisplayMode.POLYGON_OFFSET,
					FULL_BRIGHT, colours.get(i), 0, 0);
		}
		poseStack.popPose();
	}

	@Override
	public int getViewDistance() {
		return 48;
	}
}
