package sg.ec;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.gui.render.GuiRenderer;

/** Preserve oversized GUI model renderers across Rose's early HUD pass. */
public final class GuiRenderFlush {
   private static boolean earlyPass;

   private GuiRenderFlush() {
   }

   public static void flushEarly(GuiRenderer renderer, GpuBufferSlice fog) {
      earlyPass = true;
      try {
         renderer.render(fog);
      } finally {
         earlyPass = false;
      }
   }

   public static boolean ьд() {
      return earlyPass;
   }
}
