package sg.modules.impl.init;

import net.minecraft.client.Minecraft;
import sg.network.ClientChat;
import sg.network.irc.RoseIrc;

/** LWJGL 1.21.11 cannot query a GLFW window title; let Minecraft rebuild it
 * when Rose's temporary unhook title is removed. */
final class UnhookDisplayState {
   private RoseIrc irc;
   private boolean restoreIrc;

   static String Д() {
      return "Rose";
   }

   void method_2() {
      Minecraft.getInstance().getWindow().setTitle(Д());
      this.irc = RoseIrc.З_3e6e5516();
      this.restoreIrc = this.irc != null && !this.irc.Щl();
      if (this.irc != null) this.irc.ьЮ(true);
      ClientChat.вТ();
   }

   void method_4() {
      ClientChat.вТ();
      Minecraft.getInstance().updateTitle();
      if (this.restoreIrc && this.irc == RoseIrc.З_3e6e5516()) this.irc.ьЮ(false);
      this.irc = null;
      this.restoreIrc = false;
   }
}
