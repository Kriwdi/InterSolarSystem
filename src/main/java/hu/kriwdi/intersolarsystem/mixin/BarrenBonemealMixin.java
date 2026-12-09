package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import hu.kriwdi.intersolarsystem.survival.SurvivalRules;

/** Bone meal does not wake a plant on barren ground either (see BarrenGrowthMixin). */
@Mixin({CropBlock.class, StemBlock.class, SaplingBlock.class, SweetBerryBushBlock.class, CocoaBlock.class})
public abstract class BarrenBonemealMixin {
	@Inject(method = "isValidBonemealTarget", at = @At("HEAD"), cancellable = true)
	private void intersolarsystem$barren(final LevelReader level, final BlockPos pos, final BlockState state,
			final BonemealSource source, final CallbackInfoReturnable<Boolean> cir) {
		if (level instanceof Level l && !SurvivalRules.canGrowHere(l)) {
			cir.setReturnValue(false);
		}
	}
}
