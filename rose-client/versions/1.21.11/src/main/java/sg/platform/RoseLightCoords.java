package sg.platform;

import net.minecraft.client.renderer.LightTexture;

/** Minecraft 1.21.11 keeps packed lighting helpers on LightTexture. */
public final class RoseLightCoords {
   private RoseLightCoords() {
   }

   public static int pack(int block, int sky) {
      return LightTexture.pack(block, sky);
   }

   public static int block(int packed) {
      return LightTexture.block(packed);
   }

   public static int sky(int packed) {
      return LightTexture.sky(packed);
   }

   public static int lightCoordsWithEmission(int packed, int emission) {
      return LightTexture.lightCoordsWithEmission(packed, emission);
   }
}
