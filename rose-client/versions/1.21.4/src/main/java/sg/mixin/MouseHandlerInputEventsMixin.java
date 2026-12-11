package sg.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.client.RoseClient;
import sg.events.impl.InputEvent;
import sg.events.impl.MouseButtonEvent;
import sg.events.impl.MouseDeltaEvent;
import sg.events.impl.PlayerTurnEvent;
import sg.render.WorldProjection;

/** The 1.21.4 mouse callback receives primitive button/action/modifier args. */
@Mixin(MouseHandler.class)
public class MouseHandlerInputEventsMixin {
   @Shadow private double accumulatedDX;
   @Shadow private double accumulatedDY;

   @Inject(method = "onPress(JIII)V", at = @At("HEAD"), cancellable = true)
   private void rose$onButton(long window, int button, int action, int modifiers, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (window != minecraft.getWindow().getWindow()) return;
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getEventBus() == null) return;
      rose.getEventBus().post(new InputEvent(button, action));
      if (action == 1 && minecraft.screen != null) {
         Vector2f pos = WorldProjection.guiToScreen(minecraft.mouseHandler.xpos(), minecraft.mouseHandler.ypos());
         MouseButtonEvent event = new MouseButtonEvent(pos.x, pos.y, button);
         rose.getEventBus().post(event);
         if (event.isCancelled()) ci.cancel();
      }
   }

   @Inject(method = "handleAccumulatedMovement()V", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/MouseHandler;turnPlayer(D)V", shift = Shift.AFTER))
   private void rose$onMove(CallbackInfo ci) {
      RoseClient rose = RoseClient.getInstance();
      if (rose != null && rose.getEventBus() != null)
         rose.getEventBus().post(new MouseDeltaEvent(this.accumulatedDX, this.accumulatedDY));
   }

   @Redirect(method = "turnPlayer(D)V", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
   private void rose$turn(LocalPlayer player, double dx, double dy) {
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getEventBus() == null) {
         player.turn(dx, dy);
         return;
      }
      PlayerTurnEvent event = new PlayerTurnEvent((float)dx, (float)dy);
      rose.getEventBus().post(event);
      if (!event.isCancelled()) player.turn(dx, dy);
   }
}
