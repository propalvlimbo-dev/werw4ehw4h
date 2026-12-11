package sg.render;

import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import sg.ec.HatPreviewRenderState;

/** 1.21.11 PiP renders model vertices into its BufferSource directly. */
public final class HatPreview extends PictureInPictureRenderer<HatPreviewRenderState> {
   private final Map<CosmeticModel, GeometryBoundsConsumer> modelBounds = new WeakHashMap<>();

   public HatPreview(MultiBufferSource.BufferSource bufferSource) {
      super(bufferSource);
   }

   @Override
   protected void renderToTexture(HatPreviewRenderState state, PoseStack matrices) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Entry.ENTITY_IN_UI);
      if (!state.hats().isEmpty()) {
         HatPreviewRenderState.HatDraw first = state.hats().getFirst();
         PreviewDiag.rendered(state.hats().size(), first.x(), first.y(), first.width(), first.height());
      }
      for (HatPreviewRenderState.HatDraw draw : state.hats()) {
         HatDefinition hat = draw.hat();
         matrices.pushPose();
         modelBounds.computeIfAbsent(hat.model(), this::measure)
            .fit(matrices, draw.x() - (state.x1() - state.x0()) * 0.5F,
               draw.y(), draw.width(), draw.height());
         GeometryBoundsConsumer.orient(matrices, 15.0F, 205.0F, hat.model().absolutePivotTransforms);
         CosmeticModelRenderer.render(matrices, bufferSource.getBuffer(RenderTypes.entityTranslucent(hat.texture())),
            hat.model(), 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, draw.alpha());
         matrices.popPose();
      }
   }

   private GeometryBoundsConsumer measure(CosmeticModel model) {
      GeometryBoundsConsumer bounds = new GeometryBoundsConsumer();
      PoseStack matrices = new PoseStack();
      GeometryBoundsConsumer.orient(matrices, 15.0F, 205.0F, model.absolutePivotTransforms);
      CosmeticModelRenderer.render(matrices, bounds, model, 15728880, OverlayTexture.NO_OVERLAY,
         1.0F, 1.0F, 1.0F, 1.0F);
      return bounds;
   }

   @Override
   protected String getTextureLabel() {
      return "hat preview";
   }

   @Override
   protected float getTranslateY(int height, int guiScale) {
      return 0.0F;
   }

   @Override
   public Class<HatPreviewRenderState> getRenderStateClass() {
      return HatPreviewRenderState.class;
   }
}
