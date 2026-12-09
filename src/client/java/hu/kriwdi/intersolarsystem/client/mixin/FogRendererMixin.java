package hu.kriwdi.intersolarsystem.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;

import hu.kriwdi.intersolarsystem.client.weather.WeatherClient;

/** The dead Earth's storms close the fog in and tint it (see WeatherClient). */
@Mixin(FogRenderer.class)
public class FogRendererMixin {
	@Inject(method = "setupFog", at = @At("RETURN"))
	private void intersolarsystem$weatherFog(Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker,
			float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
		WeatherClient.fog(cir.getReturnValue(), camera, deltaTracker.getGameTimeDeltaPartialTick(false));
	}
}
