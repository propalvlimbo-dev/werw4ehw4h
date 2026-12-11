package sg.platform;

import net.minecraft.util.LightCoordsUtil;

/** Packed lighting facade for the 26.2 renderer. */
public final class RoseLightCoords {
   private RoseLightCoords() {
   }

   public static int pack(int block, int sky) {
      return LightCoordsUtil.pack(block, sky);
   }

   public static int block(int packed) {
      return LightCoordsUtil.block(packed);
   }

   public static int sky(int packed) {
      return LightCoordsUtil.sky(packed);
   }
}
