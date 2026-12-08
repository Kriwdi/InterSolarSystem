package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import hu.kriwdi.intersolarsystem.worldgen.BigStructures;

/** Places the parts of the big structures that lie beyond vanilla's 8-chunk reach (see {@link BigStructures}). */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
	@Inject(method = "applyBiomeDecoration", at = @At("TAIL"))
	private void intersolarsystem$bigStructures(final WorldGenLevel level, final ChunkAccess chunk,
			final StructureManager structureManager, final CallbackInfo ci) {
		BigStructures.decorate(level, chunk, structureManager, (ChunkGenerator) (Object) this);
	}
}
