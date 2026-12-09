package hu.kriwdi.intersolarsystem.content;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * Graffiti: the spray can, used on a surface, opens a drawing panel on the client (with what is already there); the
 * finished picture comes back and is painted on that face. A blank picture washes the face clean.
 */
public final class Graffiti {
	private static final int MAX_STRING = GraffitiBlockEntity.PIXELS;

	/** Server to client: draw on this face (pos is the cell in front of the surface), starting from {@code art}. */
	public record Open(BlockPos pos, int face, String art) implements CustomPacketPayload {
		public static final Type<Open> TYPE = new Type<>(ModIds.id("graffiti_open"));
		public static final StreamCodec<ByteBuf, Open> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Open::pos,
				ByteBufCodecs.VAR_INT, Open::face, ByteBufCodecs.stringUtf8(MAX_STRING), Open::art, Open::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Client to server: the finished picture. */
	public record Paint(BlockPos pos, int face, String art) implements CustomPacketPayload {
		public static final Type<Paint> TYPE = new Type<>(ModIds.id("graffiti_paint"));
		public static final StreamCodec<ByteBuf, Paint> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Paint::pos,
				ByteBufCodecs.VAR_INT, Paint::face, ByteBufCodecs.stringUtf8(MAX_STRING), Paint::art, Paint::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private Graffiti() {
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(Open.TYPE, Open.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Paint.TYPE, Paint.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Paint.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> paint(player, payload));
		});
	}

	/** The spray can: one use per picture. */
	public static class SprayCanItem extends Item {
		public SprayCanItem(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult useOn(UseOnContext context) {
			Direction face = context.getClickedFace();
			BlockPos target = context.getClickedPos().relative(face);
			var level = context.getLevel();
			BlockState there = level.getBlockState(target);
			boolean free = there.isAir() || there.is(UrbanBlocks.GRAFFITI) && there.getValue(GraffitiBlock.FACING) == face;
			if (!free || !GraffitiBlock.surface(level, target, face)) {
				if (context.getPlayer() instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("message.intersolarsystem.graffiti.no_surface"));
				}
				return InteractionResult.FAIL;
			}
			if (context.getPlayer() instanceof ServerPlayer sp) {
				String art = level.getBlockEntity(target) instanceof GraffitiBlockEntity g ? g.art()
						: GraffitiBlockEntity.BLANK;
				ServerPlayNetworking.send(sp, new Open(target, face.get3DDataValue(), art));
			}
			return InteractionResult.SUCCESS;
		}
	}

	private static void paint(ServerPlayer player, Paint payload) {
		if (!GraffitiBlockEntity.valid(payload.art()) || payload.face() < 0 || payload.face() > 5) {
			return;
		}
		InteractionHand hand = player.getMainHandItem().is(ModItems.SPRAY_CAN) ? InteractionHand.MAIN_HAND
				: player.getOffhandItem().is(ModItems.SPRAY_CAN) ? InteractionHand.OFF_HAND : null;
		BlockPos pos = payload.pos();
		if (hand == null || player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64) {
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		Direction face = Direction.from3DDataValue(payload.face());
		BlockState there = level.getBlockState(pos);
		boolean ours = there.is(UrbanBlocks.GRAFFITI) && there.getValue(GraffitiBlock.FACING) == face;
		if (!(there.isAir() || ours) || !GraffitiBlock.surface(level, pos, face)) {
			return;
		}
		if (GraffitiBlockEntity.blank(payload.art())) {
			if (ours) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			}
			return;
		}
		if (!ours) {
			level.setBlock(pos, UrbanBlocks.GRAFFITI.defaultBlockState().setValue(GraffitiBlock.FACING, face), 3);
		}
		if (level.getBlockEntity(pos) instanceof GraffitiBlockEntity g) {
			g.setArt(payload.art());
		}
		ItemStack can = player.getItemInHand(hand);
		can.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.6F);
	}
}
