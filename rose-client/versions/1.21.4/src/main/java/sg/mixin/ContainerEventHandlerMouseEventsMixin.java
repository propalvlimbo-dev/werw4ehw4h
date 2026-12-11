package sg.mixin;

import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.client.RoseClient;
import sg.events.impl.ChatMouseReleaseEvent;

/** The 1.21.4 event interface forwards primitive mouse coordinates. */
@Mixin(ContainerEventHandler.class)
public interface ContainerEventHandlerMouseEventsMixin {
   @Inject(method = "mouseReleased(DDI)Z", at = @At("TAIL"))
   private void rose$chatMouseRelease(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof ChatScreen && button == 0) {
         RoseClient rose = RoseClient.getInstance();
         if (rose != null && rose.getEventBus() != null) rose.getEventBus().post(new ChatMouseReleaseEvent());
      }
   }
}
