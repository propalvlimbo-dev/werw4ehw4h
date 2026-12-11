package sg.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatMessageCopy;
import sg.network.NameProtectionTextRewriter;

/** Pre-26.2 chat renders directly and has no DisplayMode. */
@Mixin(ChatComponent.class)
public class ChatComponentNameProtectionMixin {
   @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
      at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private Component rose$protectWholeChatMessage(Component message) {
      return NameProtectionTextRewriter.Е(message);
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("HEAD"))
   private void rose$clearChatHover(GuiGraphics graphics, int ticks, int mouseX,
      int mouseY, boolean focused, CallbackInfo ci) {
      ChatMessageCopy.Чэ();
   }
}
