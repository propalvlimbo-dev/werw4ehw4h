package sg.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.ec.GuiRenderFlush;

/** Keep oversized item renderers until the final GUI pass. */
@Mixin(GuiRenderer.class)
public class GuiRendererPassCleanupMixin {
   @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/gui/render/GuiRenderer;clearUnusedOversizedItemRenderers()V"))
   private boolean rose$releaseAfterFinalPass(GuiRenderer renderer) {
      return !GuiRenderFlush.ьд();
   }
}
