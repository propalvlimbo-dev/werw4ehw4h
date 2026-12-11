package sg.platform;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import sg.platform.input.CharacterEvent;
import sg.platform.input.KeyEvent;
import sg.platform.input.MouseButtonEvent;

/** Bridges 1.21.4's immediate rendering and primitive input callbacks to
 * Rose's newer screen entry points. Calls to super from a Rose handler go
 * straight to the native Screen implementation. */
public abstract class RoseScreen extends Screen {
   private long lastClickTime;
   private double lastClickX;
   private double lastClickY;
   private int lastClickButton = -1;

   protected RoseScreen(Component title) {
      super(title);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      extractRenderState(graphics, mouseX, mouseY, delta);
   }

   public void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      super.render(graphics, mouseX, mouseY, delta);
   }

   @Override
   public boolean keyPressed(int key, int scanCode, int modifiers) {
      return keyPressed(new KeyEvent(key, scanCode, modifiers));
   }

   public boolean keyPressed(KeyEvent event) {
      return super.keyPressed(event.key(), event.scancode(), event.modifiers());
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      return charTyped(new CharacterEvent(character, modifiers));
   }

   public boolean charTyped(CharacterEvent event) {
      return super.charTyped((char)event.codepoint(), event.modifiers());
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      long now = System.currentTimeMillis();
      boolean doubleClick = button == lastClickButton && now - lastClickTime < 250L
         && Math.abs(x - lastClickX) < 5.0 && Math.abs(y - lastClickY) < 5.0;
      lastClickTime = now;
      lastClickX = x;
      lastClickY = y;
      lastClickButton = button;
      return mouseClicked(new MouseButtonEvent(x, y, button), doubleClick);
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
