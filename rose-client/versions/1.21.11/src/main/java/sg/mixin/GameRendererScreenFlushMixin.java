package sg.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.GuiRenderFlush;

/** The old Gui.extractRenderState HUD-before-screen hook moved to GameRenderer. */
@Mixin(GameRenderer.class)
public class GameRendererScreenFlushMixin {
   @Shadow @Final private GuiRenderer guiRenderer;
   @Shadow @Final private FogRenderer fogRenderer;

   @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
   private void rose$flushHudBeforeScreen(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
      GuiRenderFlush.flushEarly(guiRenderer, fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
   }
}
