package sg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restore world depth after 1.21.11's late-debug always-on-top gizmos. */
@Mixin(LevelRenderer.class)
public class LevelRendererGizmoDepthMixin {
   @Unique private TextureTarget rose$gizmoDepthBackup;
   @Unique private boolean rose$restoreGizmoDepth;

   @WrapOperation(method = "lambda$addLateDebugPass$0", at = @At(value = "INVOKE", target =
      "Lcom/mojang/blaze3d/systems/CommandEncoder;clearDepthTexture(Lcom/mojang/blaze3d/textures/GpuTexture;D)V"))
   private void rose$saveDepthBeforeGizmos(CommandEncoder encoder, GpuTexture texture, double depth, Operation<Void> original) {
      RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
      if (main != null && main.getDepthTexture() == texture && !texture.isClosed()) {
         this.rose$ensureGizmoDepthBackup(main);
         if (this.rose$gizmoDepthBackup != null && this.rose$gizmoDepthBackup.getDepthTexture() != null
            && !this.rose$gizmoDepthBackup.getDepthTexture().isClosed()) {
            this.rose$gizmoDepthBackup.copyDepthFrom(main);
            this.rose$restoreGizmoDepth = true;
         }
      }
      original.call(encoder, texture, depth);
   }

   @Inject(method = "lambda$addLateDebugPass$0", at = @At("RETURN"))
   private void rose$restoreDepthAfterGizmos(CallbackInfo ci) {
      if (this.rose$restoreGizmoDepth && this.rose$gizmoDepthBackup != null) {
         this.rose$restoreGizmoDepth = false;
         RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
         if (main != null && main.getDepthTexture() != null && !main.getDepthTexture().isClosed()) {
            main.copyDepthFrom(this.rose$gizmoDepthBackup);
         }
      }
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void rose$releaseGizmoDepthBackup(CallbackInfo ci) {
      this.rose$restoreGizmoDepth = false;
      if (this.rose$gizmoDepthBackup != null) {
         this.rose$gizmoDepthBackup.destroyBuffers();
         this.rose$gizmoDepthBackup = null;
      }
   }

   @Unique
   private void rose$ensureGizmoDepthBackup(RenderTarget main) {
      int width = Math.max(1, main.width);
      int height = Math.max(1, main.height);
      if (this.rose$gizmoDepthBackup == null) {
         this.rose$gizmoDepthBackup = new TextureTarget("rose-gizmo-depth", width, height, true);
      } else if (this.rose$gizmoDepthBackup.width != width || this.rose$gizmoDepthBackup.height != height) {
         this.rose$gizmoDepthBackup.resize(width, height);
      }
   }
}
