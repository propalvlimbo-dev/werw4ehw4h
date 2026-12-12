# Minecraft 1.21.11 port (work in progress)

The build is an independent Fabric Loom project in the same checkout. It currently
generates target-specific Java from the shared 26.2 sources (adapting entity
registries and inventory click names) and uses the shared resources, rather
than shipping a fake 1.21.11 jar without Rose features. It targets Java 21.
Packed lighting in FullBright, scripted particles and pet animation now uses
a target-specific LightTexture adapter rather than 26.2 LightCoordsUtil.
The remaining packed-light consumers use that adapter too; adaptive FullBright
hooks LevelRenderer.getLightColor, while orthographic UI matrices use the older
CachedOrthoProjectionMatrixBuffer. Generated chat messages and the surviving
camera/level/sky render states use their 1.21.11 package locations.
Adaptive ambient FullBright now adjusts the second lightmap UBO color, and
the old world-clock override reads client overworld day time from Level rather
than the removed ClientClockManager; both mixin points require game validation.
ViewModel readback uses CommandEncoder.mapBuffer and the older pixel-size API.
Fluid suppression now hooks LiquidBlockRenderer's direct VertexConsumer path;
chat protection and hover reset target ChatComponent.addMessage/render rather
than the removed extractor and DisplayMode. Vegetation suppression hooks
the direct ModelBlockRenderer.tesselateBlock path with model-part lists.
Fire, wall, and water overlay suppression now intercept immediate
ScreenEffectRenderer geometry rather than removed submit-node methods.
SectionCullEvent now modifies SectionOcclusionGraph's boolean smartCull
argument instead of the removed camera-state field. The fast-transparency
option hooks Minecraft.useShaderTransparency rather than GameRenderState,
and particle extraction uses the relocated ParticlesRenderState. HMI item
quad animation follows ItemFeatureRenderer's direct ItemRenderer.renderItem
calls, drawing each scripted quad with its own pose instead of using the
removed FeatureFrameContext/QuadInstance path; tint and glint remain delegated
to the vanilla renderer. The generated-item gap fix now adjusts each
BlockElement side face before baking instead of targeting the removed cuboid
FaceBakery signature. Both paths need game and mixin validation.
The 1.21.11 feature dispatcher now has a versioned storage bridge for Rose's
isolated offscreen passes; world-effects hooks now target LevelRenderer.renderLevel,
GameRenderer's direct hand pass, and the Minecraft-owned framebuffer. The
removed GUI extraction callback is not invoked a second time. These mixin
injection points still require in-game validation. Entity visibility hooks moved to LevelRenderer and
block-item geometry uses SubmitNodeStorage.submitBlock. The old Sodium chunk
animation mixins are excluded on this target until the 1.21.11 Sodium pipeline
has an equivalent of its removed BindGroupLayout hook (not silently enabled).
Screen callback names are mapped to the immediate GuiGraphics rendering path,
and the fog mixin modifies the UBO write rather than treating setupFog's color
return value as a FogData object. Rain reflection now invokes the older
LevelRenderer.renderLevel entry point, which extracts while drawing; its
state restoration and resulting visual parity still require a live game test. All of these still need compiler and in-game
validation. Generated draw states use 1.21.11 VertexFormat.Mode/IndexType and the
DrawState.mode() accessor, and model-view snapshots use the older
RenderSystem.getModelViewMatrix() accessor. Supported RGBA8, RED8 and DEPTH32
texture names are translated; HandsItemBloom's explicitly allocated RED8
attachment uses the older two-argument RenderTarget constructor. Minecraft
1.21.11 cannot allocate RGBA16_FLOAT, so item bloom and Entity ESP glow now
use RGBA8 LDR attachments for this target. RED8I is only an internal marker
that keeps the item and scene blur pipeline identities distinct; no RED8I
texture is bound to those pipelines. Additive highlights can clip sooner than
on 26.2, and visual parity still needs shader tuning and in-game tests. TransientGpuUpload has a versioned standalone GPU-buffer
implementation released after GameRenderer.render's GUI pass; its lifetime
still needs in-game verification. RenderPipelineBuilder now delegates state to
the 1.21.11 builder; the old reversed-depth GREATER_OR_EQUAL maps to LEQUAL,
and the old unified blend factors are translated by RoseBlend. The older
render-target format is not a pipeline state; the HDR passes currently fall
back to target-owned RGBA8 buffers on this version. Generated 1.21.11 RenderPass callers now use
packed ARGB/OptionalInt clears, conventional far-depth 1.0, two-argument
non-indexed draws and the older indexed-draw/vertex-buffer signatures.
Supported UI batch vertex attributes use the named VertexFormatElements.
Generated screen, HUD, and main-framebuffer access now follows Minecraft's
1.21.11 ownership: Minecraft.screen, Minecraft.getMainRenderTarget(), Gui,
and Options.hideGui. The HUD's deferred subtitle method is renamed to
renderDeferredSubtitles; the source transformer preserves Rose's sg.gui.hud
package references.
GpuDevice capability queries use its older direct accessors, and the old
non-generic DynamicUniformStorage retains writeUniform/endFrame behavior.
Shader reload cache cleanup now hooks ShaderManager.apply without the removed
Vulkan-only CommandEncoder.submit method; outline RenderType selection now hooks
OutlineBufferSource.getBuffer instead of removed RenderTypeFeatureRenderer.
The absent PreparedRenderType GPU-surface hook now captures 1.21.11's
immediate RenderType.draw buffers and per-draw state through a versioned
adapter. WorldGeometryBuffer queues BufferBuilder meshes in draw order instead
of relying on the removed StagedVertexBuffer. These hooks need mixin and game
verification; the missing HDR format uses the documented LDR fallback. The late-debug pass
now backs up and restores main depth around the whole pass using a stable
frame-graph callback (an extra depth copy each frame). World effects similarly
run after the main pass rather than before translucent water. Both fallbacks
need build, performance and in-game visual validation. HUD hooks now
target Gui's direct render methods, including hotbar/crosshair events, overlay
suppression, scoreboard text protection and selected-slot override. The GUI
calls and mixin targets require compilation and in-game verification. HUD-before-screen
flush uses GameRenderer's screen call and explicit no-fog buffer; oversized GUI
item renderers are retained through the early pass and released at the final
GUI render. Title routing targets Minecraft.setScreen. Hat, wing, and
backpack PiP renderers now build into 1.21.11's BufferSource instead of the
removed SubmitNodeCollector callback, and the renderer map is registered with
the versioned GuiRenderer constructor. The entity preview hook now targets
the three-argument PiP prepare and post-BufferSource geometry flush, using an
inverted-Y orthographic projection with near/far -1000/1000 and restoring the
original texture view after blitting. Invalid and GPU-oversized preview
rectangles are discarded before texture allocation. PiP projection, mixin injection points,
and visual bounds still require game validation.
The full Loom build, including the corrected access widener and remapped JAR,
passes CI. The graphical smoke test at commit `6b2645b` reached Rose's main
menu, created an integrated flat world, ticked the loaded client 100 times,
and kept it alive for 30 further seconds under Xvfb/llvmpipe. A native
Minecraft framebuffer screenshot with 8,187 distinct colors is retained as a
CI artifact for manual review. This validates the executed startup/world paths
and a nonblank render, not visual fidelity or module behavior. The
remaining `Cannot remap modifiers` warning has no matching project mixin
accessor and needs investigation. The 1.21.11 camera fallback preserves
scripted offsets but does not restore 26.2 shoulder and perspective-transition
animations. LDR fallback and other ported renderer paths require screenshot,
module-level, performance, and hands-on in-game testing before release.

From `rose-client`, use `gradle build` for the existing 26.2 jar. The planned
three-version task is `gradle buildVersions`; it runs both older builds too and
**will fail** until the 1.21.4 port compiles and both older targets build.
Do not distribute an output from this subproject before client startup and
rendering are tested in-game. Porting required versioned implementations for
`GuiGraphicsExtractor`, PiP states and GPU passes; changing only the Gradle
Minecraft version could not produce a working jar.

The Fabric API coordinate in this project is from FabricMC/fabric's `1.21.11`
branch (`0.141.7+1.21.11`). The 1.21.4 target is also scaffolded but still
needs its own Minecraft API port.
