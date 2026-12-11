package sg.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.events.impl.RenderSuppressionQuery;
import sg.mixinbridge.RenderSuppressionQueries;

/** Overlay geometry now writes into MultiBufferSource instead of submit nodes. */
@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererSuppressionMixin {
   @Inject(method = "renderFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V",
      at = @At("HEAD"), cancellable = true)
   private static void rose$skipFire(PoseStack stack, MultiBufferSource buffers,
      TextureAtlasSprite sprite, CallbackInfo ci) {
      if (RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.FIRE)) ci.cancel();
   }

   @Inject(method = "renderTex(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("HEAD"), cancellable = true)
   private static void rose$skipInWall(TextureAtlasSprite sprite, PoseStack stack,
      MultiBufferSource buffers, CallbackInfo ci) {
      if (RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.CAMERA_CLIP)) ci.cancel();
   }

   @Inject(method = "renderWater(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("HEAD"), cancellable = true)
   private static void rose$skipWater(Minecraft client, PoseStack stack,
      MultiBufferSource buffers, CallbackInfo ci) {
      if (RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.UNDERWATER_BLUR)) ci.cancel();
   }
}
