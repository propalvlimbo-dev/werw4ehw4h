package sg.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.events.impl.RenderSuppressionQuery;
import sg.mixinbridge.RenderSuppressionQueries;
import sg.modules.impl.misc.Optimization;

/** 1.21.4 still tesselates a BakedModel with a per-block RandomSource. */
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererVegetationMixin {
   @Inject(method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V",
      at = @At("HEAD"), cancellable = true)
   private void rose$cullVegetation(BlockAndTintGetter level, BakedModel model, BlockState state,
      BlockPos pos, PoseStack matrices, VertexConsumer vertices, boolean cull, RandomSource random,
      long seed, int overlay, CallbackInfo ci) {
      if (state.getBlock() instanceof BushBlock
         && (Optimization.method_7М() || RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.GRASS))) ci.cancel();
   }
}
