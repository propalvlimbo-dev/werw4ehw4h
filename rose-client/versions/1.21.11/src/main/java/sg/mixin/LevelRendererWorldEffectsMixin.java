package sg.mixin;

import sg.mixinbridge.WorldEffectsRendererAccess;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.modules.impl.misc.Optimization;
import sg.modules.impl.render.CustomCrystal;
import sg.modules.impl.render.EntityESP;
import sg.modules.impl.render.ImpactNova;
import sg.client.RoseClient;
import sg.render.pipeline.EntityEspSurface;

@Mixin(LevelRenderer.class)
public class LevelRendererWorldEffectsMixin {
   @Shadow
   private RenderTarget entityOutlineTarget;
   @Inject(method = "addCloudsPass", at = @At("HEAD"), cancellable = true, require = 0)
   private void skipClouds(CallbackInfo var1) {
      if (Optimization.method_76()) {
         var1.cancel();
      }
   }

   // A synthetic lambda name is not stable across Loom remapping. Wrap the
   // registered main pass instead: effects now render after translucent terrain,
   // but still before particles/weather and exactly once per world frame.
   @ModifyArg(method = "addMainPass", at = @At(value = "INVOKE",
      target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"), index = 0)
   private Runnable rose$worldEffectsAfterMainPass(Runnable mainPass) {
      return () -> {
         mainPass.run();
         ((WorldEffectsRendererAccess)Minecraft.getInstance().gameRenderer).rose$renderWorldEffects();
      };
   }

   @ModifyExpressionValue(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ShaderManager;getPostChain(Lnet/minecraft/resources/Identifier;Ljava/util/Set;)Lnet/minecraft/client/renderer/PostChain;"
      )
   )
   private PostChain keepRawEntityEspMask(PostChain var1) {
      if (RoseClient.getInstance() != null && RoseClient.getInstance().getServices() != null && RoseClient.getInstance().getServices().getModules() != null) {
         EntityESP var2 = RoseClient.getInstance().getServices().getModules().getEntityESP();
         EntityEspSurface var3 = var2 != null ? var2.getSurfaceRenderer() : null;
         ImpactNova var4 = RoseClient.getInstance().getServices().getModules().getImpactNova();
         CustomCrystal var5 = RoseClient.getInstance().getServices().getModules().getCustomCrystal();
         boolean var6 = var2 != null && var2.isEnabled() && var3 != null && var3.shouldUseCustomOutline();
         boolean var7 = var4 != null && var4.фо();
         boolean var8 = var5 != null && var5.isEnabled();
         return !var6 && !var7 && !var8 ? var1 : null;
      } else {
         return var1;
      }
   }

   @Inject(method = "doEntityOutline", at = @At("HEAD"), cancellable = true)
   private void drawEntityEspEffects(CallbackInfo var1) {
      if (RoseClient.getInstance() != null
         && RoseClient.getInstance().getServices() != null
         && RoseClient.getInstance().getServices().getModules() != null
         && this.entityOutlineTarget != null) {
         EntityESP var2 = RoseClient.getInstance().getServices().getModules().getEntityESP();
         EntityEspSurface var3 = var2 != null ? var2.getSurfaceRenderer() : null;
         ImpactNova var4 = RoseClient.getInstance().getServices().getModules().getImpactNova();
         CustomCrystal var5 = RoseClient.getInstance().getServices().getModules().getCustomCrystal();
         boolean var6 = var2 != null && var2.isEnabled() && var3 != null && var3.shouldUseCustomOutline();
         boolean var7 = var6 && var3.hasRenderedEntities();
         boolean var8 = var4 != null && var4.фо();
         boolean var9 = var5 != null && var5.isEnabled() && var5.З2();
         if (var7 || var8 || var9) {
            RenderTarget var10 = Minecraft.getInstance().getMainRenderTarget();
            if (var10 != null && var10.getColorTextureView() != null && this.entityOutlineTarget.getColorTextureView() != null) {
               var1.cancel();
               if (var7) {
                  var3.compositeWorldEffects(this.entityOutlineTarget, var10);
               }

               if (var8) {
                  var4.Ш(this.entityOutlineTarget, var10);
               }

               if (var9) {
                  var5.л(this.entityOutlineTarget, var10);
               }
            }
         }
      }
   }

}
