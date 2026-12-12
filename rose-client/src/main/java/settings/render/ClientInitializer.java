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
         AtomicInteger guiTicks = new AtomicInteger();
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
            // Onboarding and Rose's WelcomeScreen are not the playable menu.
            // Wait for Rose's actual MainMenuScreen to render and tick.
            if (client.level == null && screenName.equals("sg.gui.manager.now.MainMenuScreen")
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
            if (client.level != null && client.player != null && client.gui.screen() == null) {
               int ticks = worldTicks.incrementAndGet();
               if (ticks == 100) {
                  System.out.println("ROSE_SMOKE_CLIENT_WORLD_READY");
                  captureSmokeScreenshot(client);
               }
               if (ticks == 140 && "1".equals(System.getenv("ROSE_SMOKE_GUI"))) {
                  RoseClient.getInstance().getServices().getModules().getClickGui().toggle();
               }
            }
            if (worldTicks.get() >= 140 && screenName.startsWith("sg.gui.")
               && guiTicks.incrementAndGet() == 20) {
               System.out.println("ROSE_SMOKE_CLIENT_GUI_READY: " + screenName);
               captureSmokeScreenshot(client);
            }
         });
      }
   }

   private static void captureSmokeScreenshot(net.minecraft.client.Minecraft client) {
      try {
         Class.forName("sg.platform.RoseWorldSmoke")
            .getMethod("capture", net.minecraft.client.Minecraft.class).invoke(null, client);
      } catch (ReflectiveOperationException exception) {
         Throwable cause = exception instanceof java.lang.reflect.InvocationTargetException invocation
            ? invocation.getCause() : exception;
         System.out.println("ROSE_SMOKE_SCREENSHOT_FAILURE: " + cause);
      }
   }
}
