package sg.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sg.client.RoseClient;
import sg.ec.TitleScreenRouter;

/** Minecraft owns screen selection on 1.21.11, not Gui. */
@Mixin(Minecraft.class)
public class GuiScreenRoutingMixin {
   @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
   private Screen rose$routeTitle(Screen requested) {
      Screen routed = TitleScreenRouter.В(requested, Minecraft.getInstance().level != null);
      RoseClient rose = RoseClient.getInstance();
      return rose != null && rose.getServices() != null && rose.getServices().getModules() != null
         ? rose.getServices().getModules().getEcExploit().й(routed) : routed;
   }
}
