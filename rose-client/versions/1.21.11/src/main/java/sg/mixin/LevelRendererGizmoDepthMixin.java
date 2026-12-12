package sg.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restore world depth after 1.21.11's late-debug always-on-top gizmos. */
@Mixin(LevelRenderer.class)
public class LevelRendererGizmoDepthMixin {
   @Unique private TextureTarget rose$gizmoDepthBackup;

   // The generated late-debug lambda is not a stable named remap target.
   // Back up the frame depth around the registered pass; this costs an extra
   // depth copy per world frame, even when no always-on-top gizmo is visible.
   @ModifyArg(method = "addLateDebugPass", at = @At(value = "INVOKE",
      target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"), index = 0)
   private Runnable rose$preserveDepthAroundLateDebug(Runnable lateDebugPass) {
      return () -> {
         RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
         boolean saved = false;
         if (main != null && main.getDepthTexture() != null && !main.getDepthTexture().isClosed()) {
            this.rose$ensureGizmoDepthBackup(main);
            if (this.rose$gizmoDepthBackup != null && this.rose$gizmoDepthBackup.getDepthTexture() != null
               && !this.rose$gizmoDepthBackup.getDepthTexture().isClosed()) {
               this.rose$gizmoDepthBackup.copyDepthFrom(main);
               saved = true;
            }
         }
         try {
            lateDebugPass.run();
         } finally {
            if (saved && main != null && main.getDepthTexture() != null && !main.getDepthTexture().isClosed()) {
               main.copyDepthFrom(this.rose$gizmoDepthBackup);
            }
         }
      };
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void rose$releaseGizmoDepthBackup(CallbackInfo ci) {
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
