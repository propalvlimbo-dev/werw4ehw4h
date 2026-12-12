package sg.mixinbridge;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import sg.client.RoseClient;
import sg.mixin.RenderPipelinesAccessor;
import sg.mixin.RenderSetupAccessor;
import sg.mixin.RenderSetupTextureBindingAccessor;
import sg.mixin.RenderTypeAccessor;
import sg.modules.impl.render.EntityESP;
import sg.render.pipeline.RenderPipelineBuilder;

/** Replaces the missing PreparedRenderType hook with immediate RenderType
 * draw-state capture while preserving the outline texture and pipeline. */
public final class EntityEspOutlineRenderTypes {
   private static final RenderPipeline CAPTURE_PIPELINE = RenderPipelinesAccessor.register(
      RenderPipelineBuilder.builder(RenderPipelinesAccessor.getOutlineSnippet())
         .withLocation(Identifier.fromNamespaceAndPath("rose", "pipeline/entity_esp1_outline_complete"))
         .withDepthTest(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build());
   private static final Function<Identifier, RenderType> OUTLINE_TYPES = Util.memoize(EntityEspOutlineRenderTypes::create);
   private static final Map<RenderType, RenderType> REPLACEMENTS = new ConcurrentHashMap<>();

   private EntityEspOutlineRenderTypes() {
   }

   public static void 必З() {
      REPLACEMENTS.clear();
   }

   public static boolean method_9Ц() {
      if (RoseClient.getInstance() == null || RoseClient.getInstance().getServices() == null ||
          RoseClient.getInstance().getServices().getModules() == null) return false;
      EntityESP esp = RoseClient.getInstance().getServices().getModules().getEntityESP();
      return esp != null && esp.isEnabled() && esp.getSurfaceRenderer() != null && esp.getSurfaceRenderer().shouldUseCustomOutline();
   }

   public static RenderType б(Identifier texture) {
      return OUTLINE_TYPES.apply(texture);
   }

   public static boolean isCaptureType(RenderType type) {
      return type.pipeline() == CAPTURE_PIPELINE && method_9Ц();
   }

   public static void capture(PreparedRenderTypeAdapter draw, GpuBuffer vertices, GpuBuffer indices,
                              VertexFormat.IndexType indexType, int baseVertex, int firstIndex, int indexCount) {
      if (draw.pipeline() == CAPTURE_PIPELINE && method_9Ц()) {
         RoseClient.getInstance().getServices().getModules().getEntityESP().getSurfaceRenderer()
            .captureEntitySurfaces(draw, vertices, indices, indexType, baseVertex, firstIndex, indexCount);
      }
   }

   public static RenderType Ь_15b47058(RenderType original) {
      if (original == null || !original.isOutline() || !method_9Ц()) return original;
      RenderType cached = REPLACEMENTS.get(original);
      if (cached != null) return cached;
      RenderSetup setup = ((RenderTypeAccessor)original).getRenderSetup();
      Object binding = ((RenderSetupAccessor)(Object)setup).rose$getTextureBindings().get("Sampler0");
      Identifier texture = binding == null ? null : ((RenderSetupTextureBindingAccessor)binding).rose$location();
      RenderType replacement = texture == null ? original : OUTLINE_TYPES.apply(texture);
      if (REPLACEMENTS.size() >= 1024) REPLACEMENTS.clear();
      REPLACEMENTS.put(original, replacement);
      REPLACEMENTS.put(replacement, replacement);
      return replacement;
   }

   private static RenderType create(Identifier texture) {
      return RenderTypeAccessor.create("rose_entity_esp1_outline_complete",
         RenderSetup.builder(CAPTURE_PIPELINE).withTexture("Sampler0", texture)
            .setOutputTarget(OutputTarget.OUTLINE_TARGET)
            .setOutline(RenderSetup.OutlineProperty.IS_OUTLINE).createRenderSetup());
   }
}
