package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import hu.kriwdi.intersolarsystem.worldgen.SiteSpacing;

/** Keeps the Earth's ruins out of each other (see {@link SiteSpacing}). */
@Mixin(AbstractSpreadingStructurePlacement.class)
public abstract class SiteSpacingMixin {
	@Inject(method = "applyInteractionsWithOtherStructures", at = @At("RETURN"), cancellable = true)
	private void intersolarsystem$spacing(final ChunkGeneratorStructureState state, final int x, final int z,
			final CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && SiteSpacing.crowded(state, (AbstractSpreadingStructurePlacement) (Object) this, x, z)) {
			cir.setReturnValue(false);
		}
	}
}
