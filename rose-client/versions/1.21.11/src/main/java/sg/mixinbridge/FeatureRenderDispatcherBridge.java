package sg.mixinbridge;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

/** Older FeatureRenderDispatcher binds its storage in the constructor; Rose's
 * offscreen passes must submit and flush their own storage without touching the
 * main scene's pending nodes. */
public interface FeatureRenderDispatcherBridge {
   void rose$renderStorage(SubmitNodeStorage storage);

   static void render(FeatureRenderDispatcher dispatcher, SubmitNodeStorage storage) {
      ((FeatureRenderDispatcherBridge) dispatcher).rose$renderStorage(storage);
   }
}
