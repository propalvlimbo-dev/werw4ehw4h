package sg.mixin;

import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import sg.client.RoseClient;
import sg.modules.impl.render.FullBright;

/** 1.21.11 writes sky-light color and then ambient color directly to the
 * lightmap UBO. Adapt only the second putVec3 (ambient) to FullBright. */
@Mixin(LightTexture.class)
public class LightmapRenderStateExtractorFullBrightMixin {
   @ModifyArg(method = "updateLightTexture(F)V", at = @At(value = "INVOKE", target =
      "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 1), index = 0)
   private Vector3fc rose$ambientFullBright(Vector3fc ambient) {
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getServices() == null || rose.getServices().getModules() == null) return ambient;
      FullBright bright = rose.getServices().getModules().getFullBright();
      if (bright == null) return ambient;
      return new Vector3f(bright.б(ambient.x()), bright.б(ambient.y()), bright.б(ambient.z()));
   }
}
