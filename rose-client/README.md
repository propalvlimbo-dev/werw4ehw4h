# Rose Minecraft builds

One checkout, one Gradle composite build, three version-specific targets:

```
common/src/main/java/            shared config, animation and cosmetics model logic
src/main/java/                   existing 26.2 implementation (being separated)
versions/26.2/src/main/java/     26.2 Minecraft-specific adapters
versions/1.21.11/src/main/java/  1.21.11 Minecraft-specific adapters
versions/1.21.4/src/main/java/   1.21.4 Minecraft-specific adapters
```

The common classes are compiled into **each** target, not shipped as an extra
JAR. `RoseResourceKey` is version-independent; each target supplies its own
`RoseResourceIds` implementation with the correct Minecraft resource type.
Cosmetic catalog loading uses this adapter rather than constructing 26.2-only
identifiers directly. The 26.2 access widener lives in its own resource layer;
the older targets use their own named access wideners. More renderer, GUI,
input and mixin code still needs to
move behind target-specific implementations before the older builds can ship.

| Target | Build | Output (when successful) |
| --- | --- | --- |
| 26.2 | `gradle :build` | `build/libs/rose-0.1.0+26.2.jar` |
| 1.21.11 | `gradle :rose-1.21.11:build` | `versions/1.21.11/build/libs/rose-0.1.0+1.21.11.jar` |
| 1.21.4 | `gradle :rose-1.21.4:build` | `versions/1.21.4/build/libs/rose-0.1.0+1.21.4.jar` |

Run from `rose-client/` with Gradle 9.2 and JDK 25. `gradle buildVersions`
requests all three builds in **one Gradle invocation**. Only if all three builds
succeed, it publishes exactly three distribution jars together in `build/versions/`
(`rose-0.1.0+26.2.jar`, `rose-0.1.0+1.21.11.jar`, and
`rose-0.1.0+1.21.4.jar`), replacing older files in that release folder.
It checks that the Minecraft version recorded inside each jar matches its
filename. `gradle :build` only builds 26.2 and does not
invoke either older target. Generated old-version Java sources live under the
respective build directories; the shared 26.2 source tree remains unchanged.

**Release status:** 26.2 and 1.21.11 build and pass the graphical startup
smoke test in CI. At commit `6b2645b`, both reached Rose's actual main menu
(after dismissing accessibility onboarding) and ran an integrated world for
100 client ticks: a fresh vanilla world on 26.2 and a flat world on 1.21.11.
Both stayed alive for another 30 seconds. Minecraft's own framebuffer capture
produced nonblank in-world PNGs (14,658 and 8,187 distinct colors,
respectively), retained in the CI startup-log artifacts for visual review.
This exercises mixin application and basic in-world rendering, but does **not**
verify visual fidelity, controls,
all Rose modules, other render paths, or production performance. 1.21.11 uses
LDR rendering fallbacks, so it is **not** feature/visual parity with 26.2.
The 1.21.4 target still fails Java compilation on older Minecraft rendering APIs.
`buildVersions` does **not** currently produce three working release jars.
Do not distribute partial or unvalidated outputs; finish module-level and
visual in-game validation before a release.
