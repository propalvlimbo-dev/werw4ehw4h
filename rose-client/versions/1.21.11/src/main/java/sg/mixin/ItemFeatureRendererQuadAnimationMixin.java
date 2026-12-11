package sg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settings.render.HmiHeldItemQueue;
import settings.render.HmiIntegration;
import sg.ec.HmiHandSwitchQueue;
import sg.events.impl.HmiHandRenderContext;
import sg.manager.HmiScriptRegistry;
import sg.manager.ItemQuadAnimationScript;
import sg.mixinbridge.HmiScriptState;

/** 1.21.11 no longer has FeatureFrameContext, Submit or QuadInstance.
 * Render the scripted hand's quads with their individual transformed poses
 * while letting the normal ItemRenderer path handle tint, glint and overlays. */
@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererQuadAnimationMixin {
   @WrapOperation(method = "render", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderItem(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II[ILjava/util/List;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V"))
   private void rose$renderAnimatedQuads(ItemDisplayContext display, PoseStack matrices,
      MultiBufferSource buffers, int light, int overlay, int[] tints, List<BakedQuad> quads,
      RenderType renderType, ItemStackRenderState.FoilType foil, Operation<Void> original) {
      Minecraft client = Minecraft.getInstance();
      if (!HmiIntegration.п弟() || client.player == null || !client.options.getCameraType().isFirstPerson()
         || (display != ItemDisplayContext.THIRD_PERSON_LEFT_HAND
         && display != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)) {
         original.call(display, matrices, buffers, light, overlay, tints, quads, renderType, foil);
         return;
      }

      try {
         HmiHandRenderContext context = HmiHandSwitchQueue.弟();
         ItemStack item = HmiHeldItemQueue.н();
         HmiScriptRegistry.В_673b7c17.с(context, item, client.player, HmiScriptState.В_95877909);
         for (ItemQuadAnimationScript script : HmiScriptRegistry.Ю) {
            script.с(context, item, client.player, HmiScriptState.В_95877909);
         }
         for (int i = 0; i < quads.size(); ++i) {
            matrices.pushPose();
            try {
               HmiScriptState.В_95877909.method_8(i, matrices);
               original.call(display, matrices, buffers, light, overlay, tints,
                  List.of(quads.get(i)), renderType, foil);
            } finally {
               matrices.popPose();
            }
         }
      } finally {
         HmiScriptState.В_95877909.Ну();
      }
   }
}
