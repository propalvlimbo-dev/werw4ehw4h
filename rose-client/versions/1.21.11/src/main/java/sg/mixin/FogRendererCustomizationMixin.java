package sg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.nio.ByteBuffer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.client.RoseClient;
import sg.events.impl.FogRenderEvent;
import sg.util.time.ColorMath;

/** In 1.21.11 setupFog returns only a color. Intercept the packed UBO write
 * to preserve both color and distance overrides in the same render frame. */
@Mixin(FogRenderer.class)
public class FogRendererCustomizationMixin {
   @WrapOperation(method = "setupFog", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"))
   private void rose$modifyFog(FogRenderer renderer, ByteBuffer buffer, int offset, Vector4f color,
      float environmentalStart, float environmentalEnd, float renderStart, float renderEnd,
      float skyEnd, float cloudEnd, Operation<Void> original, Camera camera, int renderDistanceInChunks,
      DeltaTracker delta, float darkenWorld, ClientLevel level) {
      RoseClient rose = RoseClient.getInstance();
      if (rose != null && rose.getEventBus() != null) {
         FogRenderEvent event = new FogRenderEvent(camera, Math.max(16.0F, renderEnd));
         rose.getEventBus().post(event);
         if (event.isCancelled()) {
            if (event.hasColorOverride()) {
               color = ColorMath.toRgbaVector(event.getColor());
               if (color.w == 0.0F) color.w = 1.0F;
            }
            if (event.hasDistanceOverride()) {
               environmentalStart = environmentalEnd = 1.0E7F;
               renderStart = event.getStartDistance();
               renderEnd = skyEnd = cloudEnd = event.getEndDistance();
            }
         }
      }
      original.call(renderer, buffer, offset, color, environmentalStart, environmentalEnd,
         renderStart, renderEnd, skyEnd, cloudEnd);
   }
}
