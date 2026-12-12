package settings.render;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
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
         AtomicBoolean dismissedOnboarding = new AtomicBoolean();
         AtomicReference<String> lastScreen = new AtomicReference<>();
         ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Object screen = client.gui.screen();
            String screenName = screen == null ? "null" : screen.getClass().getName();
            if (!screenName.equals(lastScreen.getAndSet(screenName))) {
               System.out.println("ROSE_SMOKE_SCREEN: " + screenName);
            }
            if (screen != null && screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")
               && dismissedOnboarding.compareAndSet(false, true)) {
               try {
                  screen.getClass().getMethod("onClose").invoke(screen);
               } catch (ReflectiveOperationException exception) {
                  throw new IllegalStateException("Could not dismiss smoke-run onboarding screen", exception);
               }
            }
            // An onboarding screen is not the title menu; only signal after
            // the actual title has had twenty client ticks.
            if (client.level == null && screen != null && screen.getClass().getSimpleName().equals("TitleScreen")
               && menuTicks.incrementAndGet() == 20) {
               System.out.println("ROSE_SMOKE_CLIENT_MENU_READY");
               if ("1".equals(System.getenv("ROSE_SMOKE_WORLD"))) {
                  try {
                     // The world creator is version-specific; each target provides its own CI probe.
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
