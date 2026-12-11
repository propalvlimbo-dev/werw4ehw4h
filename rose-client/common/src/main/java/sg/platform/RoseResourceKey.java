package sg.platform;

import java.util.Objects;

/** A Minecraft-independent resource address shared by all Rose targets. */
public record RoseResourceKey(String namespace, String path) {
   public RoseResourceKey {
      Objects.requireNonNull(namespace, "namespace");
      Objects.requireNonNull(path, "path");
      if (namespace.isEmpty() || path.isEmpty()) {
         throw new IllegalArgumentException("A resource namespace and path are required");
      }
   }
}
