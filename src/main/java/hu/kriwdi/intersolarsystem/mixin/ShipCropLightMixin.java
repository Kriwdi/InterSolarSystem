package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/** Grow lights aboard (see {@link ShipGrowLightMixin}): a crop sown in a ship's farm has light enough to stay. */
@Mixin(CropBlock.class)
public abstract class ShipCropLightMixin {
	@Inject(method = "hasSufficientLight", at = @At("HEAD"), cancellable = true)
	private static void intersolarsystem$growLight(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (level instanceof Level l && (l.dimension().equals(ShipDimensions.INTERIOR)
				|| l.dimension().equals(ShipDimensions.MOTHERSHIP))) {
			cir.setReturnValue(true);
		}
	}
}
