package sg.mixinbridge;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.List;

/** Draw state formerly supplied by the removed 26.2 PreparedRenderType.
 * Valid only during the synchronous RenderType.draw call. */
public record PreparedRenderTypeAdapter(RenderPipeline pipeline, ScissorState scissorState,
                                        GpuBufferSlice dynamicTransforms, List<TextureBinding> textures) {
   public record TextureBinding(String name, GpuTextureView textureView, GpuSampler sampler) {
   }
}
