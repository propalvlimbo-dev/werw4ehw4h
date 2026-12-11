package sg.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.client.RoseClient;
import sg.ec.HatPreviewRenderState;
import sg.ec.UnhookState;
import sg.ec.WingPreviewRenderState;
import sg.events.impl.HudRenderEvent;
import sg.gui.BackpackPreviewRenderState;
import sg.gui.autobuy.AutoBuyPanel;
import sg.render.BackpackPreview;
import sg.render.HatPreview;
import sg.render.WingPreview;
import sg.render.avatar.MainMenuLoadingRenderer;
import sg.render.pipeline.UiDrawing;

/** The PiP renderer constructor now receives the shared BufferSource and
 * GuiRenderer.render requires an explicit fog buffer. */
@Mixin(GuiRenderer.class)
public class GuiRendererCosmeticsEventsMixin {
   @Shadow @Final @Mutable
   private Map<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> pictureInPictureRenderers;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void rose$registerPreviews(GuiRenderState renderState, MultiBufferSource.BufferSource bufferSource,
                                      SubmitNodeCollector submitNodeCollector, FeatureRenderDispatcher dispatcher,
                                      List<PictureInPictureRenderer<?>> renderers, CallbackInfo ci) {
      Map<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> all = new HashMap<>(pictureInPictureRenderers);
      all.put(WingPreviewRenderState.class, new WingPreview(bufferSource));
      all.put(HatPreviewRenderState.class, new HatPreview(bufferSource));
      all.put(BackpackPreviewRenderState.class, new BackpackPreview(bufferSource));
      pictureInPictureRenderers = Map.copyOf(all);
   }

   @Inject(method = "render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", at = @At("TAIL"))
   private void rose$afterGuiRender(GpuBufferSlice fog, CallbackInfo ci) {
      RoseClient rose = RoseClient.getInstance();
      if (!UnhookState.ые() && rose != null && rose.getEventBus() != null) {
         HudRenderEvent.GuiRender event = new HudRenderEvent.GuiRender(
            (float)Minecraft.getInstance().mouseHandler.xpos(), (float)Minecraft.getInstance().mouseHandler.ypos());
         rose.getEventBus().post(event);
         AutoBuyPanel.Вй();
         MainMenuLoadingRenderer.рЕ();
      }
      UiDrawing.advanceItemFrame();
   }
}
