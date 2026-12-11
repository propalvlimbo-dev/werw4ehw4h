package sg.mixin;

import net.minecraft.client.renderer.SectionOcclusionGraph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sg.client.RoseClient;
import sg.events.impl.SectionCullEvent;

/** 1.21.11 passes smartCull as a boolean to update rather than storing it
 * on the camera render state. Preserve the event's cancellable meaning. */
@Mixin(SectionOcclusionGraph.class)
public class SectionOcclusionGraphCullEventMixin {
   @ModifyVariable(method = "update", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private boolean rose$smartCull(boolean smartCull) {
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getEventBus() == null) return smartCull;
      SectionCullEvent event = new SectionCullEvent();
      rose.getEventBus().post(event);
      return smartCull && !event.isCancelled();
   }
}
