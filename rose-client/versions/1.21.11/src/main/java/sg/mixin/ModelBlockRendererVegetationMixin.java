package sg.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.events.impl.RenderSuppressionQuery;
import sg.mixinbridge.RenderSuppressionQueries;
import sg.modules.impl.misc.Optimization;

/** 1.21.11 passes model parts and a direct vertex stream to tesselateBlock. */
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererVegetationMixin {
   @Inject(method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Ljava/util/List;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZI)V",
      at = @At("HEAD"), cancellable = true)
   private void rose$cullVegetation(BlockAndTintGetter level, List<?> parts, BlockState state,
      BlockPos pos, PoseStack matrices, VertexConsumer vertices, boolean cull, int overlay,
      CallbackInfo ci) {
      if (state.getBlock() instanceof VegetationBlock
         && (Optimization.method_7М() || RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.GRASS))) ci.cancel();
   }
}
