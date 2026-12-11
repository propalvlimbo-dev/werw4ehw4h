package sg.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import sg.client.RoseClient;
import sg.modules.impl.misc.Optimization;

/** Entity extraction moved from LevelExtractor to LevelRenderer in 1.21.11. */
@Mixin(LevelRenderer.class)
public class LevelExtractorEntityVisibilityMixin {
   @ModifyArg(method = "extractVisibleEntities",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setViewScale(D)V"),
      index = 0, require = 0)
   private double rose$scaleEntityDistance(double scale) {
      return Optimization.мш(scale);
   }

   @Redirect(method = "extractVisibleEntities",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z", ordinal = 0),
      require = 1)
   private boolean rose$freecamDetached(Camera camera) {
      return camera.isDetached() || RoseClient.getInstance() != null
         && RoseClient.getInstance().getServices().getModules().getFreeCam().isEnabled();
   }
}
