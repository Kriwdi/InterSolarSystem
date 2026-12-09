package hu.kriwdi.intersolarsystem.habitat;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.content.ModBlocks;

/**
 * A folded habitat module: used on the ground, it unfolds in front of the player, facing away from them. It needs the
 * room clear and most of its floor on solid ground.
 * <ul>
 * <li><b>Habitat:</b> a 7 × 5 × 7 module (5 × 3 × 5 inside) behind a one-person airlock, with an oxygen generator,
 * two light panels, windows, and a power port in the wall beside the generator.</li>
 * <li><b>Greenhouse:</b> a glass module with eight hydroponic trays wired to a power port and a hatch at the front;
 * set it against a habitat and open a doorway between them, or give it a generator of its own.</li>
 * <li><b>Airlock:</b> the airlock alone, for walls of your own.</li>
 * </ul>
 */
public final class HabitatKit extends Item {
	public enum Kind { HABITAT, GREENHOUSE, AIRLOCK }

	private final Kind kind;

	public HabitatKit(Item.Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)) {
			return InteractionResult.SUCCESS;
		}
		if (context.getClickedFace() != Direction.UP) {
			player.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.kit.ground"));
			return InteractionResult.FAIL;
		}
		Direction facing = context.getHorizontalDirection();
		BlockPos origin = context.getClickedPos().above();
		Map<BlockPos, BlockState> plan = plan(kind, origin, facing);
		int blocked = 0;
		int floor = 0;
		int supported = 0;
		for (Map.Entry<BlockPos, BlockState> e : plan.entrySet()) {
			BlockPos p = e.getKey();
			if (!level.getBlockState(p).canBeReplaced()) {
				blocked++;
			}
			if (p.getY() == origin.getY()) {
				floor++;
				if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) {
					supported++;
				}
			}
		}
		if (blocked > 0) {
			player.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.kit.blocked", blocked)
					.withStyle(ChatFormatting.GOLD));
			return InteractionResult.FAIL;
		}
		if (supported * 10 < floor * 6) {
			player.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.kit.uneven")
					.withStyle(ChatFormatting.GOLD));
			return InteractionResult.FAIL;
		}
		build(level, plan);
		level.playSound(null, origin, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.6F, 0.7F);
		level.playSound(null, origin, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0F, 0.6F);
		player.sendOverlayMessage(Component.translatable("habitat.intersolarsystem.kit.deployed." + kind.name()
				.toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.AQUA));
		if (!player.getAbilities().instabuild) {
			context.getItemInHand().shrink(1);
		}
		return InteractionResult.SUCCESS;
	}

	/** Puts the blocks down and lets each one fit itself to its neighbours (cables join up). */
	public static void build(ServerLevel level, Map<BlockPos, BlockState> plan) {
		for (Map.Entry<BlockPos, BlockState> e : plan.entrySet()) {
			level.setBlock(e.getKey(), e.getValue(), Block.UPDATE_ALL);
		}
		for (BlockPos p : plan.keySet()) {
			BlockState s = level.getBlockState(p);
			BlockState fitted = Block.updateFromNeighbourShapes(s, level, p);
			if (fitted != s) {
				level.setBlock(p, fitted, Block.UPDATE_ALL);
			}
		}
	}

	/** Where each block goes: x to the right, y up, z away from the player. */
	public static Map<BlockPos, BlockState> plan(Kind kind, BlockPos origin, Direction facing) {
		Map<BlockPos, BlockState> plan = new LinkedHashMap<>();
		Direction right = facing.getClockWise();
		Placer put = (x, y, z, state) -> plan.put(origin.relative(right, x).relative(Direction.UP, y)
				.relative(facing, z), state);
		BlockState panel = HabitatBlocks.PANEL.defaultBlockState();
		BlockState window = HabitatBlocks.WINDOW.defaultBlockState();
		BlockState hatch = HabitatBlocks.HATCH.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
		switch (kind) {
			case AIRLOCK -> airlock(put, panel, hatch, 0);
			case HABITAT -> {
				shell(put, 3, 2, 8, 4, (x, y, z, edge) -> {
					boolean side = Math.abs(x) == 3 && z >= 4 && z <= 6 && y == 2;
					boolean back = z == 8 && Math.abs(x) <= 1 && y == 2;
					return side || back ? window : panel;
				});
				airlock(put, panel, hatch, 0);
				put.at(-1, 4, 5, HabitatBlocks.LIGHT.defaultBlockState());
				put.at(1, 4, 5, HabitatBlocks.LIGHT.defaultBlockState());
				put.at(-2, 1, 7, HabitatBlocks.OXYGEN_GENERATOR.defaultBlockState()
						.setValue(HorizontalDirectionalBlock.FACING, right));
				put.at(-3, 1, 7, HabitatBlocks.POWER_PORT.defaultBlockState());
			}
			case GREENHOUSE -> {
				shell(put, 3, 0, 6, 4, (x, y, z, edge) -> y == 0 || y == 1 || edge ? panel : window);
				put.at(0, 1, 0, hatch);
				put.at(0, 2, 0, hatch);
				put.at(0, 4, 2, HabitatBlocks.LIGHT.defaultBlockState());
				put.at(0, 4, 4, HabitatBlocks.LIGHT.defaultBlockState());
				for (int z = 1; z <= 4; z++) {
					put.at(-2, 1, z, HabitatBlocks.HYDROPONIC_TRAY.defaultBlockState());
					put.at(2, 1, z, HabitatBlocks.HYDROPONIC_TRAY.defaultBlockState());
				}
				for (int x = -2; x <= 2; x++) {
					put.at(x, 1, 5, ModBlocks.CABLE.defaultBlockState());
				}
				put.at(3, 1, 5, HabitatBlocks.POWER_PORT.defaultBlockState());
			}
		}
		return plan;
	}

	@FunctionalInterface
	interface Placer {
		void at(int x, int y, int z, BlockState state);
	}

	@FunctionalInterface
	interface Skin {
		BlockState at(int x, int y, int z, boolean edge);
	}

	/** A box from -w..w, z0..z1, 0..h: the walls, floor and roof by {@code skin}, the inside cleared to air. */
	private static void shell(Placer put, int w, int z0, int z1, int h, Skin skin) {
		for (int x = -w; x <= w; x++) {
			for (int y = 0; y <= h; y++) {
				for (int z = z0; z <= z1; z++) {
					boolean wx = Math.abs(x) == w;
					boolean wy = y == 0 || y == h;
					boolean wz = z == z0 || z == z1;
					int faces = (wx ? 1 : 0) + (wy ? 1 : 0) + (wz ? 1 : 0);
					if (faces == 0) {
						put.at(x, y, z, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
					} else {
						put.at(x, y, z, skin.at(x, y, z, faces >= 2));
					}
				}
			}
		}
	}

	/** A one-person airlock from z to z + 2: a hatch at each end, the chamber between. */
	private static void airlock(Placer put, BlockState panel, BlockState hatch, int z) {
		for (int x = -1; x <= 1; x++) {
			for (int y = 0; y <= 3; y++) {
				for (int dz = 0; dz <= 2; dz++) {
					boolean inside = x == 0 && (y == 1 || y == 2);
					if (inside && dz == 1) {
						put.at(x, y, z + dz, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
					} else if (inside) {
						put.at(x, y, z + dz, hatch);
					} else {
						put.at(x, y, z + dz, panel);
					}
				}
			}
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("item.intersolarsystem." + switch (kind) {
			case HABITAT -> "habitat_kit";
			case GREENHOUSE -> "greenhouse_kit";
			case AIRLOCK -> "airlock_kit";
		} + ".desc").withStyle(ChatFormatting.GRAY));
	}
}
