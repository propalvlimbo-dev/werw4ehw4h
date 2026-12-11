package sg.platform;

import net.minecraft.resources.Identifier;

/** Minecraft 1.21.11 still exposes resource addresses as Identifier. */
public final class RoseResourceIds {
   private RoseResourceIds() {
   }

   public static Identifier of(RoseResourceKey key) {
      return Identifier.fromNamespaceAndPath(key.namespace(), key.path());
   }
}
