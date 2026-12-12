package settings.render;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import java.util.concurrent.atomic.AtomicInteger;
import sg.client.RoseClient;

public class ClientInitializer implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      HmiIntegration.Тх();
      new RoseClient();
      // CI-only readiness signal: a loaded menu and multiple client ticks
      // prove that the launcher progressed past mixin application and init.
      // Never report readiness merely because the mod constructor returned.
      if ("1".equals(System.getenv("ROSE_SMOKE_TEST"))) {
         AtomicInteger menuTicks = new AtomicInteger();
         AtomicInteger worldTicks = new AtomicInteger();
         ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null && client.gui.screen() != null && menuTicks.incrementAndGet() == 20) {
               System.out.println("ROSE_SMOKE_CLIENT_MENU_READY");
               if ("1".equals(System.getenv("ROSE_SMOKE_WORLD"))) {
                  try {
                     // The world creator is version-specific; keep this probe out of the 26.2 binary.
                     Class.forName("sg.platform.RoseWorldSmoke")
                        .getMethod("open", net.minecraft.client.Minecraft.class).invoke(null, client);
                  } catch (ReflectiveOperationException exception) {
                     Throwable cause = exception instanceof java.lang.reflect.InvocationTargetException invocation
                        ? invocation.getCause() : exception;
                     System.out.println("ROSE_SMOKE_WORLD_OPEN_FAILURE: " + cause);
                     cause.printStackTrace(System.out);
                     throw new IllegalStateException("Rose smoke world could not be opened", exception);
                  }
               }
            }
            if (client.level != null && worldTicks.incrementAndGet() == 100) {
               System.out.println("ROSE_SMOKE_CLIENT_WORLD_READY");
            }
         });
      }
   }
}
