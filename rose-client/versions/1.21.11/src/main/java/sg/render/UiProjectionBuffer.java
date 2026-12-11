package sg.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;

/** 1.21.11 caches the orthographic projection UBO directly, with no
 * Projection or ProjectionMatrixBuffer intermediary. */
public final class UiProjectionBuffer implements AutoCloseable {
   private final CachedOrthoProjectionMatrixBuffer buffer;

   public UiProjectionBuffer(String label, float near, float far, boolean invertY) {
      buffer = new CachedOrthoProjectionMatrixBuffer(label, near, far, invertY);
   }

   public GpuBufferSlice а(float width, float height) {
      return buffer.getBuffer(width, height);
   }

   @Override
   public void close() {
      buffer.close();
   }
}
