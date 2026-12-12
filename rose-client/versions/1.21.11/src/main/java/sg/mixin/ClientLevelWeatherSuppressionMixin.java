package sg.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.server.level.ParticleStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.mixinbridge.RenderSuppressionQueries;

/** Rain particles moved from ClientLevel to WeatherEffectRenderer. */
@Mixin(WeatherEffectRenderer.class)
public class ClientLevelWeatherSuppressionMixin {
   @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
   private void rose$weatherParticles(ClientLevel level, Camera camera, int ticks,
                                      ParticleStatus particleStatus, int weatherRadius, CallbackInfo ci) {
      if (RenderSuppressionQueries.дЕ()) {
         ci.cancel();
      }
   }
}
