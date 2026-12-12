package sg.platform;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/** CI-only world probe: drive vanilla's world-creation UI after it loads. */
public final class RoseWorldSmoke {
   private RoseWorldSmoke() {
   }

   public static void open(Minecraft client) throws ReflectiveOperationException {
      Class<?> createScreen = Class.forName("net.minecraft.client.gui.screens.worldselection.CreateWorldScreen");
      createScreen.getMethod("openFresh", Minecraft.class, Runnable.class).invoke(null, client, (Runnable)() -> {});
      AtomicBoolean started = new AtomicBoolean();
      ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
         if (started.get()) return;
         Object screen = minecraft.gui.screen();
         if (screen == null || !createScreen.isInstance(screen)) return;
         started.set(true);
         try {
            Method create = createScreen.getDeclaredMethod("onCreate");
            create.setAccessible(true);
            create.invoke(screen);
            System.out.println("ROSE_SMOKE_WORLD_CREATION_REQUESTED");
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Rose smoke world creation failed", exception);
         }
      });
   }
}
