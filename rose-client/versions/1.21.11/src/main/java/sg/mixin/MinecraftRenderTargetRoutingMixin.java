package sg.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.modules.impl.render.Hands;
import sg.modules.impl.render.Rain;
import sg.modules.impl.render.ViewModel;

/** Main framebuffer ownership moved from GameRenderer to Minecraft. */
@Mixin(Minecraft.class)
public class MinecraftRenderTargetRoutingMixin {
   @Inject(method = "getMainRenderTarget", at = @At("RETURN"), cancellable = true)
   private void rose$routeHandsFramebuffer(CallbackInfoReturnable<RenderTarget> callback) {
      if (Rain.Пз() && Rain.method_8_68bfbb94() != null) {
         callback.setReturnValue(Rain.method_8_68bfbb94());
      } else if (ViewModel.АI && ViewModel.Ъ != null) {
         callback.setReturnValue(ViewModel.Ъ);
      } else if (Hands.captureActive && Hands.activeCaptureTarget != null) {
         callback.setReturnValue(Hands.activeCaptureTarget);
      }
   }
}
