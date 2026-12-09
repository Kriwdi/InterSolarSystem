package hu.kriwdi.intersolarsystem.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.DeckSignBlock;
import hu.kriwdi.intersolarsystem.content.DeckSignBlockEntity;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;

/** Writes a deck sign's label (and arrow) on its plate, lit, in the player's language. */
public class DeckSignRenderer implements BlockEntityRenderer<DeckSignBlockEntity, DeckSignRenderer.State> {
	/** The plate's front face, from the block's centre (the plate is the back pixel of the block). */
	private static final float FRONT = 0.5F - 1.0F / 16.0F - 0.006F;
	/** The text may fill this much of the plate (two blocks wide, 10 pixels tall). */
	private static final float MAX_WIDTH = 1.8F;
	private static final float MAX_HEIGHT = 0.36F;
	private static final int FULL_BRIGHT = 0xF000F0;

	public static class State extends BlockEntityRenderState {
		Direction facing = Direction.NORTH;
		DeckSignBlock.Label label = DeckSignBlock.Label.HUB;
		DeckSignBlock.Arrow arrow = DeckSignBlock.Arrow.NONE;
	}

	private final Font font;

	public DeckSignRenderer(BlockEntityRendererProvider.Context context) {
		this.font = context.font();
	}

	public static void register() {
		BlockEntityRendererRegistry.register(UrbanBlocks.DECK_SIGN_ENTITY, DeckSignRenderer::new);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DeckSignBlockEntity sign, State state, float partialTicks, Vec3 camera,
			ModelFeatureRenderer.CrumblingOverlay breaking) {
		BlockEntityRenderState.extractBase(sign, state, breaking);
		var block = sign.getBlockState();
		if (block.hasProperty(DeckSignBlock.LABEL)) {
			state.facing = block.getValue(ShipFacingBlock.FACING);
			state.label = block.getValue(DeckSignBlock.LABEL);
			state.arrow = block.getValue(DeckSignBlock.ARROW);
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		String arrowLeft = switch (state.arrow) {
			case LEFT -> "◀ ";
			case UP -> "▲ ";
			case DOWN -> "▼ ";
			default -> "";
		};
		String arrowRight = state.arrow == DeckSignBlock.Arrow.RIGHT ? " ▶" : "";
		Component text = Component.literal(arrowLeft)
				.append(Component.translatable("sign.intersolarsystem.deck." + state.label.getSerializedName()))
				.append(arrowRight);
		FormattedCharSequence line = text.getVisualOrderText();
		int width = Math.max(1, font.width(line));
		float scale = Math.min(MAX_HEIGHT / 9.0F, MAX_WIDTH / width);
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
		poseStack.translate(0.0F, 0.0F, -FRONT);
		poseStack.scale(scale, -scale, scale);
		collector.submitText(poseStack, -width / 2.0F, -4.0F, line, false, Font.DisplayMode.POLYGON_OFFSET, FULL_BRIGHT,
				state.label.colour(), 0, 0);
		poseStack.popPose();
	}

	@Override
	public int getViewDistance() {
		return 48;
	}
}
