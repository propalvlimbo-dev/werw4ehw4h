package sg.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.client.RoseClient;
import sg.events.impl.InputEvent;
import sg.modules.impl.misc.ClientSounds;
import sg.network.ScoreboardValueEditor;

/** 1.21.4 GLFW callback has primitive keys, not KeyEvent records. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerInputEventsMixin {
   @Inject(method = "keyPress(JIIII)V", at = @At("HEAD"), cancellable = true)
   private void rose$onKey(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (window != minecraft.getWindow().getWindow()) return;
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getEventBus() == null || rose.getServices() == null
          || rose.getServices().getModules() == null || rose.getServices().getUnhookFiles() == null) return;
      rose.getEventBus().post(new InputEvent(key, action));
      var clickGui = rose.getServices().getModules().getClickGui();
      if (clickGui != null && !rose.getServices().getUnhookFiles().аА()
          && (key == 344 || key == clickGui.getKeybind().getKeyCode())) ci.cancel();
   }

   @Inject(method = "charTyped(JII)V", at = @At("HEAD"), cancellable = true)
   private void rose$onChar(long window, int codepoint, int modifiers, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (window != minecraft.getWindow().getWindow() || !Character.isValidCodePoint(codepoint)) return;
      if (ScoreboardValueEditor.с(new String(Character.toChars(codepoint)))) {
         ci.cancel();
      } else {
         Screen screen = minecraft.screen;
         if (screen != null && screen.getFocused() instanceof EditBox) ClientSounds.Чж();
      }
   }
}
