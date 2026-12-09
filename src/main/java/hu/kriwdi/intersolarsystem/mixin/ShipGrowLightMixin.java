package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * A ship's farm is under grow lights: a crop sown aboard (the ship's interior, the mothership) neither pops off for
 * want of daylight nor waits for it to grow.
 */
@Mixin({CropBlock.class, StemBlock.class})
public abstract class ShipGrowLightMixin {
	@org.spongepowered.asm.mixin.Unique
	private static boolean intersolarsystem$aboard(LevelReader level) {
		return level instanceof Level l && (l.dimension().equals(ShipDimensions.INTERIOR)
				|| l.dimension().equals(ShipDimensions.MOTHERSHIP));
	}

	@Redirect(method = "randomTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
	private int intersolarsystem$growLight(ServerLevel level, BlockPos pos, int darkening) {
		return intersolarsystem$aboard(level) ? 15 : level.getRawBrightness(pos, darkening);
	}
}
