# Rose Minecraft builds

One checkout, one Gradle composite build, three version-specific targets:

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

**Release status:** 26.2 builds. The 1.21.11 and 1.21.4 targets are not yet
compatible with the Minecraft rendering, input, and mixin APIs of those
versions. `buildVersions` therefore fails intentionally; it does **not**
produce three working release jars. Do not distribute partially generated
outputs. Both older versions still require compilation, mixin validation,
and in-game client startup/rendering tests before release.
