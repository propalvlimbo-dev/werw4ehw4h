package sg.platform;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import sg.platform.input.MouseButtonEvent;

/** Hand editor base: 1.21.4 has no chat draft constructor flag. */
public abstract class RoseChatScreen extends ChatScreen {
   protected RoseChatScreen(String initialText, boolean ignoredDraftFlag) {
      super(initialText);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      extractRenderState(graphics, mouseX, mouseY, delta);
   }

   public void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      super.render(graphics, mouseX, mouseY, delta);
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      return mouseClicked(new MouseButtonEvent(x, y, button), false);
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      return super.mouseClicked(event.x(), event.y(), event.button());
   }

   @Override
   public boolean mouseReleased(double x, double y, int button) {
      return mouseReleased(new MouseButtonEvent(x, y, button));
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      return super.mouseReleased(event.x(), event.y(), event.button());
   }

   @Override
   public boolean mouseDragged(double x, double y, int button, double deltaX, double deltaY) {
      return mouseDragged(new MouseButtonEvent(x, y, button), deltaX, deltaY);
   }

   public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
      return super.mouseDragged(event.x(), event.y(), event.button(), deltaX, deltaY);
   }
}
