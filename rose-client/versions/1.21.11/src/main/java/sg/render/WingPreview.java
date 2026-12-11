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
import sg.ec.WingModel;
import sg.ec.WingPreviewRenderState;

/** 1.21.11 builds preview geometry directly into the PiP BufferSource. */
public final class WingPreview extends PictureInPictureRenderer<WingPreviewRenderState> {
   private final Map<WingModel, GeometryBoundsConsumer> modelBounds = new WeakHashMap<>();

   public WingPreview(MultiBufferSource.BufferSource bufferSource) {
      super(bufferSource);
   }

   @Override
   protected float getTranslateY(int height, int guiScale) {
      return 0.0F;
   }

   @Override
   protected String getTextureLabel() {
      return "wing preview";
   }

   private GeometryBoundsConsumer measure(AnimatedWingVariant variant) {
      GeometryBoundsConsumer bounds = new GeometryBoundsConsumer();
      PoseStack matrices = new PoseStack();
      GeometryBoundsConsumer.orient(matrices, 24.0F, 200.0F, false);
      WingAnimator animator = variant.createAnimator();
      animator.setFoldedIdle();
      for (int sample = 0; sample < 17; sample++) {
         variant.getModel().render(animator, 1.0F, matrices, bounds, 15728880, OverlayTexture.NO_OVERLAY,
            1.0F, 1.0F, 1.0F, 1.0F);
         for (int tick = 0; tick < 8; tick++) animator.tick();
      }
      return bounds;
   }

   @Override
   protected void renderToTexture(WingPreviewRenderState state, PoseStack matrices) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Entry.ENTITY_IN_UI);
      for (WingPreviewRenderState.WingDraw draw : state.wings()) {
         AnimatedWingVariant variant = draw.type();
         matrices.pushPose();
         modelBounds.computeIfAbsent(variant.getModel(), model -> measure(variant))
            .fit(matrices, draw.x() - (state.x1() - state.x0()) * 0.5F,
               draw.y(), draw.width() * 0.96F, draw.height() * 0.96F);
         GeometryBoundsConsumer.orient(matrices, 24.0F, 200.0F, false);
         variant.getModel().render(draw.animator(), draw.delta(), matrices,
            bufferSource.getBuffer(RenderTypes.entityTranslucent(variant.getTextureId())),
            15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, draw.alpha());
         matrices.popPose();
      }
   }

   @Override
   public Class<WingPreviewRenderState> getRenderStateClass() {
      return WingPreviewRenderState.class;
   }
}
