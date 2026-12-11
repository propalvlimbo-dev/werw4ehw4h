package sg.render.pipeline;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.PolygonMode;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;

/** 1.21.11 specifies render state directly on the pipeline builder, rather
 * than with 26.2's bind groups and color/depth target state descriptors. */
public final class RenderPipelineBuilder {
   public static final VertexFormat EMPTY_VERTEX_FORMAT = DefaultVertexFormat.EMPTY;
   public static final RenderPipeline.Snippet PROJECTION_SNIPPET = RenderPipeline.builder()
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .buildSnippet();

   private final RenderPipeline.Builder builder;
   private final Set<String> bindings = new HashSet<>();

   private RenderPipelineBuilder(RenderPipeline.Snippet... snippets) {
      builder = RenderPipeline.builder(snippets);
      for (RenderPipeline.Snippet snippet : snippets) {
         snippet.samplers().ifPresent(names -> {
            for (Object name : (Iterable<?>) names) bindings.add((String) name);
         });
         snippet.uniforms().ifPresent(uniforms -> {
            for (Object uniform : (Iterable<?>) uniforms)
               bindings.add(((RenderPipeline.UniformDescription) uniform).name());
         });
      }
   }

   public static RenderPipelineBuilder builder(RenderPipeline.Snippet... snippets) {
      return new RenderPipelineBuilder(snippets);
   }

   public RenderPipelineBuilder withLocation(String location) {
      builder.withLocation(location);
      return this;
   }

   public RenderPipelineBuilder withLocation(Identifier location) {
      builder.withLocation(location);
      return this;
   }

   public RenderPipelineBuilder withVertexShader(String shader) {
      builder.withVertexShader(shader);
      return this;
   }

   public RenderPipelineBuilder withVertexShader(Identifier shader) {
      builder.withVertexShader(shader);
      return this;
   }

   public RenderPipelineBuilder withFragmentShader(String shader) {
      builder.withFragmentShader(shader);
      return this;
   }

   public RenderPipelineBuilder withFragmentShader(Identifier shader) {
      builder.withFragmentShader(shader);
      return this;
   }

   public RenderPipelineBuilder withShaderDefine(String name) {
      builder.withShaderDefine(name);
      return this;
   }

   public RenderPipelineBuilder withShaderDefine(String name, int value) {
      builder.withShaderDefine(name, value);
      return this;
   }

   public RenderPipelineBuilder withShaderDefine(String name, float value) {
      builder.withShaderDefine(name, value);
      return this;
   }

   public RenderPipelineBuilder withSampler(String name) {
      if (bindings.add(name)) builder.withSampler(name);
      return this;
   }

   public RenderPipelineBuilder withUniform(String name, UniformType type) {
      if (bindings.add(name)) builder.withUniform(name, type);
      return this;
   }

   public RenderPipelineBuilder withDepthTest(DepthTestFunction depth) {
      builder.withDepthTestFunction(depth);
      return this;
   }

   public RenderPipelineBuilder withDepthWrite(boolean writeDepth) {
      builder.withDepthWrite(writeDepth);
      return this;
   }

   public RenderPipelineBuilder withDepthBias(float scaleFactor, float constant) {
      builder.withDepthBias(scaleFactor, constant);
      return this;
   }

   public RenderPipelineBuilder withColorWrite(boolean writeRgb, boolean writeAlpha) {
      builder.withColorWrite(writeRgb, writeAlpha);
      return this;
   }

   /** The render target itself owns the format in 1.21.11. This method
    * cannot create missing HDR texture formats; those callers need a port. */
   public RenderPipelineBuilder withColorTargetFormat(TextureFormat format) {
      if (format == null) throw new IllegalArgumentException("Missing color target format");
      return this;
   }

   public RenderPipelineBuilder withPolygonMode(PolygonMode mode) {
      builder.withPolygonMode(mode);
      return this;
   }

   public RenderPipelineBuilder withCull(boolean cull) {
      builder.withCull(cull);
      return this;
   }

   public RenderPipelineBuilder withBlend(BlendFunction blend) {
      builder.withBlend(blend);
      return this;
   }

   public RenderPipelineBuilder withoutBlend() {
      builder.withoutBlend();
      return this;
   }

   public RenderPipelineBuilder withVertexFormat(VertexFormat format, VertexFormat.Mode mode) {
      builder.withVertexFormat(format, mode);
      return this;
   }

   public RenderPipeline build() {
      return builder.build();
   }

   public RenderPipeline.Snippet buildSnippet() {
      return builder.buildSnippet();
   }
}
