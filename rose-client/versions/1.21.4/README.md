# Minecraft 1.21.4 port (work in progress)

This separate Fabric Loom project uses the shared source tree. The 26.2 GUI,
render, mixins and access wideners still need a real 1.21.4 port before this
can ship. An actual Java compilation fails on removed APIs including
`GuiGraphicsExtractor` and `net.minecraft.client.input` event classes.
`buildVersions` intentionally fails until all targets compile and launch; do
not distribute a partial jar. The existing 26.2 `gradle build` remains usable.
