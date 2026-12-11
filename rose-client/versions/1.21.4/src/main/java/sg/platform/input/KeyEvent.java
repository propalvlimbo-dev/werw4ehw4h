package sg.platform.input;

/** Input value used by Rose's screen handlers on the primitive-input client. */
public record KeyEvent(int key, int scancode, int modifiers) {
   public int input() {
      return key;
   }
}
