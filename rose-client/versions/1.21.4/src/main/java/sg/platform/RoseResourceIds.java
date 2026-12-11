package sg.platform;

import net.minecraft.resources.ResourceLocation;

/** Minecraft 1.21.4 exposes resource addresses as ResourceLocation. */
public final class RoseResourceIds {
   private RoseResourceIds() {
   }

   public static ResourceLocation of(RoseResourceKey key) {
      return ResourceLocation.fromNamespaceAndPath(key.namespace(), key.path());
   }
}
