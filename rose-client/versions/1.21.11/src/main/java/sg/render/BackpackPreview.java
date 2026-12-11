package sg.render;

import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import sg.gui.BackpackPreviewRenderState;

public final class BackpackPreview extends PictureInPictureRenderer<BackpackPreviewRenderState> {
   private GeometryBoundsConsumer bounds;

   public BackpackPreview(MultiBufferSource.BufferSource bufferSource) {
      super(bufferSource);
   }

   @Override
   protected void renderToTexture(BackpackPreviewRenderState state, PoseStack matrices) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Entry.ENTITY_IN_UI);
      for (BackpackPreviewRenderState.Preview draw : state.previews()) {
         matrices.pushPose();
         if (bounds == null) bounds = measure(draw.variant());
         bounds.fit(matrices, draw.x() - (state.x1() - state.x0()) * 0.5F,
            draw.y(), draw.width(), draw.height());
         GeometryBoundsConsumer.orient(matrices, 15.0F, 205.0F, false);
         BackpackModel.renderBody(matrices, bufferSource.getBuffer(RenderTypes.entityTranslucent(BackpackModel.BODY_TEXTURE)),
            15728880, OverlayTexture.NO_OVERLAY, draw.variant(), draw.alpha());
         BackpackModel.renderOverlay(matrices, bufferSource.getBuffer(RenderTypes.entityTranslucent(BackpackModel.OVERLAY_TEXTURE)),
            15728880, OverlayTexture.NO_OVERLAY, draw.alpha());
         matrices.popPose();
      }
   }

   private GeometryBoundsConsumer measure(BackpackColorVariant variant) {
      GeometryBoundsConsumer result = new GeometryBoundsConsumer();
      PoseStack matrices = new PoseStack();
      GeometryBoundsConsumer.orient(matrices, 15.0F, 205.0F, false);
      BackpackModel.renderBody(matrices, result, 15728880, OverlayTexture.NO_OVERLAY, variant, 1.0F);
      BackpackModel.renderOverlay(matrices, result, 15728880, OverlayTexture.NO_OVERLAY, 1.0F);
      return result;
   }

   @Override
   protected float getTranslateY(int height, int guiScale) {
      return 0.0F;
   }

   @Override
   protected String getTextureLabel() {
      return "backpack preview";
   }

   @Override
   public Class<BackpackPreviewRenderState> getRenderStateClass() {
      return BackpackPreviewRenderState.class;
   }
}
