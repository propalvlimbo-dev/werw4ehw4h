package sg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.mixinbridge.EntityEspOutlineRenderTypes;
import sg.mixinbridge.PreparedRenderTypeAdapter;

/**
 * 1.21.11 uploads meshes inside RenderType.draw. Capture the buffer bindings
 * from the actual RenderPass calls, not from compiler-dependent local slots:
 * the latter have no reliable LVT and crash MixinExtras at client startup.
 */
@Mixin(RenderType.class)
public abstract class PreparedRenderTypeEntityEspMixin {
   @Shadow @Final private RenderSetup state;
   @Unique private GpuBuffer rose$vertices;
   @Unique private GpuBuffer rose$indices;
   @Unique private VertexFormat.IndexType rose$indexType;
   @Unique private GpuBufferSlice rose$dynamicTransforms;

   @Inject(method = "draw(Lcom/mojang/blaze3d/vertex/MeshData;)V", at = @At("HEAD"))
   private void rose$beginDraw(CallbackInfo ci) {
      this.rose$vertices = null;
      this.rose$indices = null;
      this.rose$indexType = null;
      this.rose$dynamicTransforms = null;
   }

   @WrapOperation(method = "draw(Lcom/mojang/blaze3d/vertex/MeshData;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;setVertexBuffer(ILcom/mojang/blaze3d/buffers/GpuBuffer;)V"))
   private void rose$rememberVertices(RenderPass pass, int slot, GpuBuffer buffer, Operation<Void> original) {
      original.call(pass, slot, buffer);
      if (slot == 0) this.rose$vertices = buffer;
   }

   @WrapOperation(method = "draw(Lcom/mojang/blaze3d/vertex/MeshData;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;setIndexBuffer(Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;)V"))
   private void rose$rememberIndices(RenderPass pass, GpuBuffer buffer, VertexFormat.IndexType type, Operation<Void> original) {
      original.call(pass, buffer, type);
      this.rose$indices = buffer;
      this.rose$indexType = type;
   }

   @WrapOperation(method = "draw(Lcom/mojang/blaze3d/vertex/MeshData;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"))
   private void rose$rememberTransforms(RenderPass pass, String name, GpuBufferSlice slice, Operation<Void> original) {
      original.call(pass, name, slice);
      if ("DynamicTransforms".equals(name)) this.rose$dynamicTransforms = slice;
   }

   @WrapOperation(method = "draw(Lcom/mojang/blaze3d/vertex/MeshData;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;drawIndexed(IIII)V"))
   private void rose$captureSurface(RenderPass pass, int baseVertex, int firstIndex, int indexCount, int instanceCount,
                                    Operation<Void> original) {
      original.call(pass, baseVertex, firstIndex, indexCount, instanceCount);
      RenderType renderType = (RenderType)(Object)this;
      if (!EntityEspOutlineRenderTypes.isCaptureType(renderType) || this.rose$vertices == null ||
          this.rose$indices == null || this.rose$indexType == null || this.rose$dynamicTransforms == null) return;
      Map<String, RenderSetup.TextureAndSampler> textures = this.state.getTextures();
      List<PreparedRenderTypeAdapter.TextureBinding> bindings = new ArrayList<>(textures.size());
      textures.forEach((name, binding) -> bindings.add(new PreparedRenderTypeAdapter.TextureBinding(name, binding.textureView(), binding.sampler())));
      ScissorState scissor = RenderSystem.getScissorStateForRenderTypeDraws();
      EntityEspOutlineRenderTypes.capture(new PreparedRenderTypeAdapter(renderType.pipeline(), scissor, this.rose$dynamicTransforms, bindings),
         this.rose$vertices, this.rose$indices, this.rose$indexType, baseVertex, firstIndex, indexCount);
   }
}
