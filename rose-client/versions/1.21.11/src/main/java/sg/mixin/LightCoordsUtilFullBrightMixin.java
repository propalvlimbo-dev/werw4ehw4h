package sg.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.client.RoseClient;
import sg.modules.impl.render.FullBright;

/** The packed world-light helper moved from LightCoordsUtil to LevelRenderer. */
@Mixin(LevelRenderer.class)
public class LightCoordsUtilFullBrightMixin {
   @Inject(method = "getLightColor(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
      at = @At("RETURN"), cancellable = true)
   private static void rose$adaptiveFullBright(LevelRenderer.BrightnessGetter brightness,
      BlockAndTintGetter level, BlockState state, BlockPos position,
      CallbackInfoReturnable<Integer> result) {
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getServices() == null || rose.getServices().getModules() == null) return;
      FullBright fullBright = rose.getServices().getModules().getFullBright();
      if (fullBright != null) result.setReturnValue(fullBright.е(result.getReturnValue(), position));
   }
}
