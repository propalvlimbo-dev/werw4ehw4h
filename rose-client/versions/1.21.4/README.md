# Minecraft 1.21.4 port (work in progress)

This separate Fabric Loom project generates a version-specific Java source tree
from the shared 26.2 sources, translating Minecraft's `Identifier` type to
`ResourceLocation`, entity registry names and inventory click names without
changing the 26.2 build. This target uses Java 21. The 26.2 GUI, render,
mixins and access wideners still need a real 1.21.4 port before this can ship.
The remaining packed-light call sites use RoseLightCoords rather than the
removed LightCoordsUtil, and adaptive FullBright hooks the older
LevelRenderer.getLightColor overload. Chat messages use the older client
package, and the world-clock override now targets client overworld day time
instead of the removed ClientClockManager. These mixins still need compile
and game verification. Fluid suppression now targets LiquidBlockRenderer's
VertexConsumer path, and chat protection hooks the old direct chat draw and
message insertion instead of the removed DisplayMode extractor. Vegetation
suppression targets BakedModel tessellation and the older BushBlock class.
Fire, wall, and water overlays target the pre-26.2 immediate render path;
method descriptors still require compilation and game verification.
Fast transparency now hooks Minecraft's graphics gate rather than the absent
GameRenderState class.
The primitive GLFW keyboard, mouse and chat-release mixins have versioned
implementations. Direct Rose screens now use `RoseScreen` to route their newer
extract/render and key/mouse handlers through 1.21.4's immediate GUI callbacks;
ViewModel's chat-based editor uses `RoseChatScreen`. Title routing hooks
Minecraft.setScreen instead of the removed Gui.setScreen. Generated sources
also route screen, HUD, and framebuffer access to Minecraft.screen,
Minecraft.gui, and Minecraft.getMainRenderTarget() instead of their 26.2
owners; the source transform leaves Rose's sg.gui.hud package untouched.
These changes still
require compilation and in-game validation; other 26.2-only GUI and renderer
APIs remain unresolved. No partial JAR is considered working.
`buildVersions` intentionally fails until all targets compile and launch; do
not distribute a partial jar. The existing 26.2 `gradle build` remains usable.
