# Minecraft 1.21.11 port (work in progress)

The build is an independent Fabric Loom project in the same checkout. It currently
generates target-specific Java from the shared 26.2 sources (adapting entity
registries and inventory click names) and uses the shared resources, rather
than shipping a fake 1.21.11 jar without Rose features. It targets Java 21.
Packed lighting in FullBright, scripted particles and pet animation now uses
a target-specific LightTexture adapter rather than 26.2 LightCoordsUtil.
Minecraft GUI/render changes, access wideners and mixins still need to be
ported and tested against the 1.21.11 game libraries; this adapter alone does
not make the 1.21.11 target a playable jar.

From `rose-client`, use `gradle build` for the existing 26.2 jar. The planned
three-version task is `gradle buildVersions`; it runs both older builds too and
**will fail** until the 1.21.11 and 1.21.4 ports compile. Do not distribute an output from this subproject
before its client startup and rendering are tested in-game. A test compilation
against 1.21.11 reached Java compilation and failed on 26.2-only APIs such as
`net.minecraft.client.gui.GuiGraphicsExtractor` and
`PictureInPictureRenderState`. These need version-specific implementations;
changing the Gradle Minecraft version alone cannot produce a working jar.

The Fabric API coordinate in this project is from FabricMC/fabric's `1.21.11`
branch (`0.141.7+1.21.11`). The 1.21.4 target is also scaffolded but still
needs its own Minecraft API port.
