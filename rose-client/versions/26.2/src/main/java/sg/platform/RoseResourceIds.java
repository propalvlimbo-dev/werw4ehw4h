package sg.platform;

import net.minecraft.resources.Identifier;

/** The 26.2 implementation of the shared Rose resource-address contract. */
public final class RoseResourceIds {
   private RoseResourceIds() {
   }

   public static Identifier of(RoseResourceKey key) {
      return Identifier.fromNamespaceAndPath(key.namespace(), key.path());
   }
}
