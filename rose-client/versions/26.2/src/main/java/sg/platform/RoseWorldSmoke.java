package sg.platform;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.io.File;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/** CI-only world probe: drive vanilla's world-creation UI after it loads. */
public final class RoseWorldSmoke {
   private RoseWorldSmoke() {
   }

   public static void capture(Minecraft client) throws ReflectiveOperationException {
      Object target = client.gameRenderer.mainRenderTarget();
      Method grab = Arrays.stream(Class.forName("net.minecraft.client.Screenshot").getMethods())
         .filter(method -> method.getName().equals("grab") && Modifier.isStatic(method.getModifiers())
            && method.getParameterCount() == 3 && method.getParameterTypes()[0] == File.class
            && method.getParameterTypes()[1].isAssignableFrom(target.getClass())
            && Consumer.class.isAssignableFrom(method.getParameterTypes()[2]))
         .findFirst().orElseThrow(() -> new NoSuchMethodException("Screenshot.grab(File, RenderTarget, Consumer)"));
      grab.invoke(null, client.gameDirectory, target,
         (Consumer<Object>)(message -> System.out.println("ROSE_SMOKE_NATIVE_SCREENSHOT: " + message)));
   }

   public static void open(Minecraft client) throws ReflectiveOperationException {
      Class<?> createScreen = Class.forName("net.minecraft.client.gui.screens.worldselection.CreateWorldScreen");
      System.out.println("ROSE_SMOKE_OPEN_FRESH_SCREEN");
      createScreen.getMethod("openFresh", Minecraft.class, Runnable.class).invoke(null, client, (Runnable)() -> {});
      System.out.println("ROSE_SMOKE_FRESH_SCREEN_REQUESTED");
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
