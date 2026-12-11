package sg.events.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.rendertype.RenderType;

/** 1.21.11 has no StagedVertexBuffer or PreparedRenderType. Retain the
 * queued RenderType order, sorting quads just before immediate drawing. */
public interface WorldGeometryBuffer {
   VertexConsumer getBuffer(RenderType renderType);

   static StagedBuffer getShared() {
      return Holder.INSTANCE;
   }

   final class Holder {
      private static final StagedBuffer INSTANCE = new StagedBuffer();
   }

   final class StagedBuffer implements AutoCloseable, WorldGeometryBuffer {
      private final List<PendingDraw> pending = new ArrayList<>();
      private RenderType currentType;
      private BufferBuilder currentBuilder;
      private ByteBufferBuilder currentStorage;

      private record PendingDraw(RenderType type, MeshData mesh, ByteBufferBuilder storage) {
      }

      @Override
      public VertexConsumer getBuffer(RenderType type) {
         if (currentBuilder == null || type != currentType || !type.canConsolidateConsecutiveGeometry()) {
            finishCurrent();
            currentType = type;
            currentStorage = new ByteBufferBuilder(Math.max(4096, type.bufferSize()));
            currentBuilder = new BufferBuilder(currentStorage, type.mode(), type.format());
         }
         return currentBuilder;
      }

      private void finishCurrent() {
         if (currentBuilder != null) {
            MeshData mesh = currentBuilder.build();
            if (mesh != null) {
               pending.add(new PendingDraw(currentType, mesh, currentStorage));
            } else {
               currentStorage.close();
            }
            currentType = null;
            currentBuilder = null;
            currentStorage = null;
         }
      }

      public void flush(RenderType ignored) {
         flush();
      }

      public void flush() {
         finishCurrent();
         int index = 0;
         try {
            for (; index < pending.size(); index++) {
               PendingDraw draw = pending.get(index);
               ByteBufferBuilder sortedIndices = null;
               boolean handedToRenderer = false;
               try {
                  if (draw.type.sortOnUpload()) {
                     sortedIndices = new ByteBufferBuilder(Math.max(4096,
                        draw.mesh.drawState().indexCount() * draw.mesh.drawState().indexType().bytes));
                     draw.mesh.sortQuads(sortedIndices, RenderSystem.getProjectionType().vertexSorting());
                  }
                  // RenderType.draw owns and closes the mesh, even on failure.
                  handedToRenderer = true;
                  draw.type.draw(draw.mesh);
               } finally {
                  if (!handedToRenderer) draw.mesh.close();
                  if (sortedIndices != null) sortedIndices.close();
                  draw.storage.close();
               }
            }
         } finally {
            for (int remaining = index + 1; remaining < pending.size(); remaining++) {
               PendingDraw draw = pending.get(remaining);
               draw.mesh.close();
               draw.storage.close();
            }
            pending.clear();
         }
      }

      public void finishFrame() {
         flush();
      }

      @Override
      public void close() {
         if (currentStorage != null) currentStorage.close();
         currentType = null;
         currentBuilder = null;
         currentStorage = null;
         for (PendingDraw draw : pending) {
            draw.mesh.close();
            draw.storage.close();
         }
         pending.clear();
      }
   }
}
