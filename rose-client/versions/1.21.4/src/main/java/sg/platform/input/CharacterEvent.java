package sg.platform.input;

public record CharacterEvent(int codepoint, int modifiers) {
   public String codepointAsString() {
      return new String(Character.toChars(codepoint));
   }
}
