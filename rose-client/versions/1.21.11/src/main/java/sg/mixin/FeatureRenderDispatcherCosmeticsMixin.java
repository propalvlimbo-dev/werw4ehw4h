package sg.mixin;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settings.render.HmiHeldItemQueue;
import sg.ec.HmiHandSwitchQueue;
import sg.mixinbridge.FeatureRenderDispatcherBridge;
import sg.render.WingOutlineQueue;

/** 1.21.11 no longer has prepareFrame: enqueue wing geometry before renderAllFeatures. */
@Mixin(FeatureRenderDispatcher.class)
public class FeatureRenderDispatcherCosmeticsMixin implements FeatureRenderDispatcherBridge {
   @Shadow @Final @Mutable private SubmitNodeStorage submitNodeStorage;

   @Override
   public void rose$renderStorage(SubmitNodeStorage storage) {
      SubmitNodeStorage previous = this.submitNodeStorage;
      try {
         this.submitNodeStorage = storage;
         ((FeatureRenderDispatcher)(Object)this).renderAllFeatures();
      } finally {
         this.submitNodeStorage = previous;
      }
   }

   @Inject(method = "renderAllFeatures", at = @At("HEAD"))
   private void rose$submitWingOutlines(CallbackInfo ci) {
      WingOutlineQueue.flush(this.submitNodeStorage);
   }

   @Inject(method = "renderAllFeatures", at = @At("TAIL"))
   private void rose$clearRenderStorage(CallbackInfo ci) {
      HmiHeldItemQueue.н3();
      HmiHandSwitchQueue.фс();
   }
}
