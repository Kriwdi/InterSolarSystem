package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import hu.kriwdi.intersolarsystem.survival.SurvivalRules;

/**
 * The dead Earth's soil grows nothing, however a plant got there (a ruin's old field, a seed that slipped through):
 * crops, stems, saplings and the rest do not grow outside a ship or a living world.
 */
@Mixin({CropBlock.class, StemBlock.class, SaplingBlock.class, SweetBerryBushBlock.class, SugarCaneBlock.class,
		CocoaBlock.class})
public abstract class BarrenGrowthMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$barren(final BlockState state, final ServerLevel level, final BlockPos pos,
			final RandomSource random, final CallbackInfo ci) {
		if (!SurvivalRules.canGrowHere(level)) {
			ci.cancel();
		}
	}
}
