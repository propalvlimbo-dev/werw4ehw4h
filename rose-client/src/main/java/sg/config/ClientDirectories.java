package sg.config;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

/** Resolves the Rose data directory without mixing it with the Minecraft game directory. */
public final class ClientDirectories {
   private static final Set<Path> migratedRoots = ConcurrentHashMap.newKeySet();

   private ClientDirectories() {
   }

   public static String forDevelopment(String productionRoot) {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         String developmentRoot = System.getProperty("rose.configRoot");
         if (developmentRoot != null && !developmentRoot.isBlank()) {
            Path path = Path.of(developmentRoot);
            if (!path.isAbsolute()) {
               throw new IllegalArgumentException("rose.configRoot must be an absolute directory");
            }
            return path.normalize().toString();
         }
      }
      return productionRoot;
   }

   /** Windows: C:\Rose\configs, C:\Rose\client (or the explicitly configured development drive). */
   public static File dataRoot(String productionRoot) {
      String base = forDevelopment(productionRoot == null || productionRoot.isBlank()
         ? FabricLoader.getInstance().getGameDir().toString() : productionRoot);
      // SystemDrive is normally "C:"; appending a slash avoids a drive-relative path.
      Path root = Path.of(base + "/Rose").normalize();
      migrateLegacy(Path.of(base + "/Dimas/rose").normalize(), root);
      return root.toFile();
   }

   private static synchronized void migrateLegacy(Path legacy, Path root) {
      if (!migratedRoots.add(root) || Files.isSymbolicLink(legacy) || !Files.isDirectory(legacy)) {
         return;
      }
      // Never delete the original or overwrite a user's newer Rose settings.
      // Copy regular files only; never follow symlinks or overwrite existing data.
      for (String folder : new String[]{"configs", "client", "voicechat", "pictures", "particles", "resourcepacks"}) {
         Path source = legacy.resolve(folder);
         if (!Files.isDirectory(source) || Files.isSymbolicLink(source)) {
            continue;
         }
         try (Stream<Path> entries = Files.walk(source)) {
            for (Path from : entries.toList()) {
               if (Files.isSymbolicLink(from)) {
                  continue;
               }
               Path to = root.resolve(legacy.relativize(from));
               if (Files.isDirectory(from)) {
                  Files.createDirectories(to);
               } else if (Files.isRegularFile(from) && !Files.exists(to)) {
                  Files.createDirectories(to.getParent());
                  Files.copy(from, to);
               }
            }
         } catch (IOException | UncheckedIOException migrationFailure) {
            System.err.println("Rose: could not copy legacy settings from " + source + ": " + migrationFailure.getMessage());
         }
      }
   }
}
