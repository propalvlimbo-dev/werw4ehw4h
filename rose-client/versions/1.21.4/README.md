# Minecraft 1.21.4 port (work in progress)

This separate Fabric Loom project generates a version-specific Java source tree
from the shared 26.2 sources, translating Minecraft's `Identifier` type to
`ResourceLocation`, entity registry names and inventory click names without
changing the 26.2 build. This target uses Java 21. The 26.2 GUI, render,
mixins and access wideners still need a real 1.21.4 port before this can ship.
Java compilation still fails on removed APIs including `GuiGraphicsExtractor`
and `net.minecraft.client.input` event classes.
`buildVersions` intentionally fails until all targets compile and launch; do
not distribute a partial jar. The existing 26.2 `gradle build` remains usable.
