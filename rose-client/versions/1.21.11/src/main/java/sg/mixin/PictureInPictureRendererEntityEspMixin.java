package sg.mixin;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.HatPreviewRenderState;
import sg.gui.cosmetics.CosmeticsPanel;
import sg.render.PreviewDiag;
import sg.render.pipeline.PreviewFade;

/** 1.21.11 PiP prepares three arguments and draws through BufferSource;
 * hook after its geometry flush, before it blits the texture to the GUI. */
@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererEntityEspMixin {
   @Shadow private GpuTexture texture;
   @Shadow private GpuTextureView textureView;
   @Shadow private GpuTextureView depthTextureView;
   @Unique private GpuTextureView rose$originalTextureView;
   @Unique private int rose$previewColor = -1;

   @Inject(method = "prepare", at = @At("HEAD"), cancellable = true)
   private void rose$skipInvalidPreview(PictureInPictureRenderState state, GuiRenderState guiState, int guiScale, CallbackInfo ci) {
      rose$previewColor = -1;
      Window window = Minecraft.getInstance().getWindow();
      long width = (long)state.x1() - state.x0();
      long height = (long)state.y1() - state.y0();
      int maxTextureSize = RenderSystem.getDevice().getMaxTextureSize();
      if (window.isIconified() || window.getScreenWidth() <= 0 || window.getScreenHeight() <= 0
         || guiScale <= 0 || width <= 0 || height <= 0
         || width * guiScale > maxTextureSize || height * guiScale > maxTextureSize
         || !Float.isFinite(state.scale()) || state.scale() <= 0.0F) {
         if (state instanceof HatPreviewRenderState) {
            PreviewDiag.cancelled("iconified=" + window.isIconified() + " guiScale=" + guiScale
               + " size=" + width + "x" + height);
         }
         if (state instanceof GuiEntityRenderState entity) {
            PreviewFade.discardPreview(entity.renderState());
            CosmeticsPanel.ЬО();
         }
         ci.cancel();
      }
   }

   @Inject(method = "prepare", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", shift = Shift.AFTER))
   private void rose$prepareEntityPreview(PictureInPictureRenderState state, GuiRenderState guiState, int guiScale, CallbackInfo ci) {
      if (!(state instanceof GuiEntityRenderState entity)) return;
      float alpha = PreviewFade.getPreviewAlpha(entity.renderState());
      if (alpha >= 0.0F) {
         int channel = Math.clamp(Math.round(alpha * 255.0F), 0, 255);
         rose$previewColor = channel << 24 | channel << 16 | channel << 8 | channel;
         // CachedOrthoProjectionMatrixBuffer uses inverted Y and [-1000, 1000].
         Matrix4f projection = new Matrix4f().setOrtho(0.0F, texture.getWidth(0),
            texture.getHeight(0), 0.0F, -1000.0F, 1000.0F);
         GpuTextureView rendered = PreviewFade.renderRegisteredPreview(entity, texture, textureView,
            depthTextureView, projection, guiScale);
         if (rendered != null) {
            rose$originalTextureView = textureView;
            textureView = rendered;
         }
      }
      float fade = CosmeticsPanel.ЬО();
      if (fade >= 0.0F && fade < 0.999F) {
         if (rose$originalTextureView == null) rose$originalTextureView = textureView;
         GpuTextureView faded = PreviewFade.fadeTexture(texture, textureView, fade);
         if (faded != null) textureView = faded;
      }
   }

   @ModifyArg(method = "blitTexture", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/gui/render/state/BlitRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2f;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"), index = 11)
   private int rose$applyPreviewAlpha(int vanillaColor) {
      return rose$previewColor;
   }

   @Inject(method = "prepare", at = @At("TAIL"))
   private void rose$restorePreviewView(PictureInPictureRenderState state, GuiRenderState guiState, int guiScale, CallbackInfo ci) {
      if (state instanceof HatPreviewRenderState) {
         PreviewDiag.prepared("guiScale=" + guiScale + " rect=" + state.x0() + "," + state.y0()
            + "-" + state.x1() + "," + state.y1());
      }
      if (rose$originalTextureView != null) {
         textureView = rose$originalTextureView;
         rose$originalTextureView = null;
      }
      rose$previewColor = -1;
   }
}
