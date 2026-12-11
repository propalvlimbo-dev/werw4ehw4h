package sg.mixin;

import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sg.mixinbridge.EntityEspOutlineRenderTypes;

/** 1.21.11 chooses outlines in OutlineBufferSource, not the removed
 * RenderTypeFeatureRenderer.getVertexBuilder method. */
@Mixin(OutlineBufferSource.class)
public class RenderTypeFeatureRendererEntityEspMixin {
   @ModifyVariable(method = "getBuffer", at = @At("HEAD"), argsOnly = true)
   private RenderType rose$selectOutline(RenderType type) {
      return EntityEspOutlineRenderTypes.Ь_15b47058(type);
   }
}
