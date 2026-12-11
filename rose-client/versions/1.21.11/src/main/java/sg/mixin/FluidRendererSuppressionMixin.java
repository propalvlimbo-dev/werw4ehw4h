package sg.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.modules.impl.misc.Optimization;

/** LiquidBlockRenderer now streams vertices directly instead of using Output. */
@Mixin(LiquidBlockRenderer.class)
public class FluidRendererSuppressionMixin {
   @Inject(method = "tesselate(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V",
      at = @At("HEAD"), cancellable = true)
   private void rose$skipFluid(BlockAndTintGetter level, BlockPos pos, VertexConsumer vertices,
      BlockState block, FluidState fluid, CallbackInfo ci) {
      if ((Optimization.method_7ж() && fluid.is(FluidTags.WATER))
         || (Optimization.method_7ю() && fluid.is(FluidTags.LAVA))) ci.cancel();
   }
}
