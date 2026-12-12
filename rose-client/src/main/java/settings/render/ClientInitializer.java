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
         ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null && client.gui.screen() != null && menuTicks.incrementAndGet() == 20) {
               System.out.println("ROSE_SMOKE_CLIENT_MENU_READY");
            }
         });
      }
   }
}
