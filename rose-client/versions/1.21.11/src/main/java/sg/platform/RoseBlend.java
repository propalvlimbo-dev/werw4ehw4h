package sg.platform;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;

/** Map the 26.2 unified blend factor enum to 1.21.11's source/dest enums. */
public final class RoseBlend {
   private RoseBlend() {
   }

   public enum Factor {
      DST_COLOR, ONE, ONE_MINUS_SRC_ALPHA, SRC_ALPHA, SRC_COLOR, ZERO
   }

   public static BlendFunction of(Factor source, Factor dest) {
      return new BlendFunction(SourceFactor.valueOf(source.name()), DestFactor.valueOf(dest.name()));
   }

   public static BlendFunction of(Factor srcColor, Factor dstColor, Factor srcAlpha, Factor dstAlpha) {
      return new BlendFunction(SourceFactor.valueOf(srcColor.name()), DestFactor.valueOf(dstColor.name()),
         SourceFactor.valueOf(srcAlpha.name()), DestFactor.valueOf(dstAlpha.name()));
   }
}
