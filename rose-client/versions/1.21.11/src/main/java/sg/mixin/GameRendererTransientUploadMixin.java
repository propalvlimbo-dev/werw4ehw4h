package sg.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.TransientGpuUpload;

/** Called after the 1.21.11 world and GUI have both finished rendering. */
@Mixin(GameRenderer.class)
public class GameRendererTransientUploadMixin {
   @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("RETURN"))
   private void rose$releaseUploads(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
      TransientGpuUpload.finishFrame();
   }
}
