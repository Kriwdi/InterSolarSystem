package hu.kriwdi.intersolarsystem.mixin;

import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import hu.kriwdi.intersolarsystem.worldgen.SiteSpacing;

/**
 * Vanilla seeds every concentric-ring set with the world seed alone, so all of them start at the same angle with the
 * same jitter: our unique ruins all lay on the same three rays from the world centre, the bigger ones crowding each
 * other. Our sets get the seed mixed with their salt (vanilla's own sets keep theirs).
 */
@Mixin(ChunkGeneratorStructureState.class)
public abstract class RingSeedMixin {
	@WrapOperation(method = "generateRingPositions", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;setSeed(J)V"))
	private void intersolarsystem$saltedRings(final RandomSource random, final long seed, final Operation<Void> original,
			@Local(argsOnly = true) final Holder<StructureSet> set,
			@Local(argsOnly = true) final ConcentricRingsStructurePlacement placement) {
		original.call(random, SiteSpacing.ringSeed(set, placement, seed));
	}
}
