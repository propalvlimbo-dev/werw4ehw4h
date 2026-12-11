package sg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.mixinbridge.EntityEspOutlineRenderTypes;
import sg.mixinbridge.PreparedRenderTypeAdapter;

/** 1.21.11 uploads meshes inside RenderType.draw. Capture the immediate
 * buffers before the next draw can reuse them. */
@Mixin(RenderType.class)
public abstract class PreparedRenderTypeEntityEspMixin {
   @WrapOperation(method = "draw(Lcom/mojang/blaze3d/vertex/MeshData;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;drawIndexed(IIII)V"))
   private void rose$captureSurface(RenderPass pass, int baseVertex, int firstIndex, int indexCount, int instanceCount,
                                    Operation<Void> original,
                                    @Local(ordinal = 0) GpuBuffer vertices, @Local(ordinal = 1) GpuBuffer indices,
                                    @Local VertexFormat.IndexType indexType, @Local GpuBufferSlice dynamicTransforms,
                                    @Local ScissorState scissorState,
                                    @Local Map<String, RenderSetup.TextureAndSampler> textures) {
      original.call(pass, baseVertex, firstIndex, indexCount, instanceCount);
      RenderType renderType = (RenderType)(Object)this;
      if (!EntityEspOutlineRenderTypes.isCaptureType(renderType)) return;
      List<PreparedRenderTypeAdapter.TextureBinding> bindings = new ArrayList<>(textures.size());
      textures.forEach((name, binding) -> bindings.add(new PreparedRenderTypeAdapter.TextureBinding(name, binding.textureView(), binding.sampler())));
      EntityEspOutlineRenderTypes.capture(new PreparedRenderTypeAdapter(renderType.pipeline(), scissorState, dynamicTransforms, bindings),
         vertices, indices, indexType, baseVertex, firstIndex, indexCount);
   }
}
