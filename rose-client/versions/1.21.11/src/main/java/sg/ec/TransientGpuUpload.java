package sg.ec;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** 1.21.11 has no transientMemory staging allocator. Own each immediate
 * upload until all world and GUI passes for the frame have completed. */
public final class TransientGpuUpload {
   private static final List<GpuBuffer> frameBuffers = new ArrayList<>();

   private TransientGpuUpload() {
   }

   public static GpuBufferSlice uploadVertices(ByteBuffer data, int vertexStride) {
      if (vertexStride <= 0 || data.remaining() % vertexStride != 0) {
         throw new IllegalArgumentException("Vertex data is not a whole number of vertices");
      }
      return stage("Rose transient vertices", GpuBuffer.USAGE_VERTEX, data);
   }

   public static GpuBufferSlice uploadUniform(ByteBuffer data) {
      return stage("Rose transient uniform", GpuBuffer.USAGE_UNIFORM, data);
   }

   private static GpuBufferSlice stage(String name, int usage, ByteBuffer data) {
      RenderSystem.assertOnRenderThread();
      if (!data.hasRemaining()) throw new IllegalArgumentException("Empty GPU upload");
      GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> name, usage, data);
      frameBuffers.add(buffer);
      return buffer.slice();
   }

   public static void finishFrame() {
      RenderSystem.assertOnRenderThread();
      try {
         for (GpuBuffer buffer : frameBuffers) buffer.close();
      } finally {
         frameBuffers.clear();
      }
   }
}
