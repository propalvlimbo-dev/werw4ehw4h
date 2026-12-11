package sg.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.modules.impl.misc.Optimization;

/** Shader transparency was moved back to Minecraft's static graphics gate. */
@Mixin(Minecraft.class)
public abstract class GameRenderStateTransparencyMixin {
   @ModifyReturnValue(method = "useShaderTransparency()Z", at = @At("RETURN"))
   private static boolean rose$fastTransparency(boolean original) {
      return Optimization.г(original);
   }
}
