package sg.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.client.RoseClient;
import sg.ec.UnhookState;
import sg.events.impl.HudRenderEvent;
import sg.events.impl.RenderSuppressionQuery;
import sg.gui.click.ClickGuiScreen;
import sg.hud.Scoreboard;
import sg.mixinbridge.HeldItemRenderOverrideEvent;
import sg.mixinbridge.RenderSuppressionQueries;
import sg.modules.impl.init.AutoInventoryScreen;
import sg.modules.impl.init.PotionSwapScreen;
import sg.modules.impl.render.SwingAnimations;
import sg.network.NameProtectionTextRewriter;
import sg.network.ScoreboardValueEditor;

/** 1.21.11's Gui renders the HUD directly. Preserve Rose's pre-render events
 * and scoreboard/name protection at the corresponding Gui methods. */
@Mixin(Gui.class)
public class HudCustomizationMixin {
   @Shadow @Final private static Identifier POWDER_SNOW_OUTLINE_LOCATION;

   @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
   private void rose$hotbar(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (UnhookState.ые()) return;
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getEventBus() == null) return;
      HudRenderEvent.HotbarRender event = new HudRenderEvent.HotbarRender(
         (float)Minecraft.getInstance().mouseHandler.xpos(),
         (float)Minecraft.getInstance().mouseHandler.ypos(), graphics);
      rose.getEventBus().post(event);
      if (event.isCancelled()) ci.cancel();
   }

   @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
   private void rose$powderSnow(GuiGraphics graphics, Identifier texture, float alpha, CallbackInfo ci) {
      if (texture == POWDER_SNOW_OUTLINE_LOCATION
         && RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.POWDER_SNOW)) ci.cancel();
   }

   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void rose$crosshair(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (UnhookState.ые()) return;
      Minecraft client = Minecraft.getInstance();
      if (SwingAnimations.Ъ(client.screen)) {
         ci.cancel();
         return;
      }
      RoseClient rose = RoseClient.getInstance();
      if (rose != null && rose.getEventBus() != null) {
         HudRenderEvent.CrosshairRender event = new HudRenderEvent.CrosshairRender(
            (float)client.mouseHandler.xpos(), (float)client.mouseHandler.ypos(), graphics);
         rose.getEventBus().post(event);
         if (event.isCancelled()) ci.cancel();
      }
      if (client.screen instanceof ClickGuiScreen || client.screen instanceof com.deluxe.gui.DeluxeClickGUI
         || client.screen instanceof PotionSwapScreen || client.screen instanceof AutoInventoryScreen) ci.cancel();
   }

   @Inject(method = "renderCameraOverlays", at = @At("HEAD"))
   private void rose$beforeOverlays(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (UnhookState.ые()) return;
      RoseClient rose = RoseClient.getInstance();
      if (rose != null && rose.getEventBus() != null) {
         rose.getEventBus().post(new HudRenderEvent((float)Minecraft.getInstance().mouseHandler.xpos(),
            (float)Minecraft.getInstance().mouseHandler.ypos(), graphics));
      }
   }

   @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
   private void rose$vignette(GuiGraphics graphics, Entity camera, CallbackInfo ci) {
      if (RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.VIGNETTE)) ci.cancel();
   }

   @Inject(method = "renderTitle", at = @At("HEAD"), cancellable = true)
   private void rose$title(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.TITLE)) ci.cancel();
   }

   @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void rose$scoreboardStart(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
      NameProtectionTextRewriter.жЭ();
      ScoreboardValueEditor.зу();
      Scoreboard scoreboard = Scoreboard.必_791f1767();
      if (RenderSuppressionQueries.С(RenderSuppressionQuery.Effect.SCOREBOARD)) {
         if (scoreboard != null) scoreboard.ШР();
         ScoreboardValueEditor.з1();
         NameProtectionTextRewriter.жО();
         ci.cancel();
      } else if (scoreboard != null) {
         scoreboard.у(graphics);
      }
   }

   @Inject(method = "displayScoreboardSidebar", at = @At("RETURN"))
   private void rose$scoreboardEnd(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
      Scoreboard scoreboard = Scoreboard.必_791f1767();
      if (scoreboard != null) scoreboard.必(graphics);
      ScoreboardValueEditor.з1();
      NameProtectionTextRewriter.жО();
   }

   @WrapOperation(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
   private void rose$scoreboardFill(GuiGraphics graphics, int x0, int y0, int x1, int y1,
      int color, Operation<Void> original) {
      Scoreboard scoreboard = Scoreboard.必_791f1767();
      if (scoreboard != null) scoreboard.у(x0, y0, x1, y1);
      original.call(graphics, x0, y0, x1, y1, sg.hud.HudBackground.COLOR);
   }

   @WrapOperation(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
   private void rose$scoreboardText(GuiGraphics graphics, Font font, Component text, int x, int y,
      int color, boolean shadow, Operation<Void> original) {
      Component protectedText = NameProtectionTextRewriter.И(text);
      ScoreboardValueEditor.method_9(graphics, font, protectedText, x, y);
      Component edited = ScoreboardValueEditor.method_9_f022d65c(protectedText);
      NameProtectionTextRewriter.жц();
      try {
         original.call(graphics, font, edited, x, y, color, shadow);
      } finally {
         NameProtectionTextRewriter.жР();
      }
   }

   @ModifyExpressionValue(method = "renderItemHotbar", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/world/entity/player/Inventory;getSelectedSlot()I"))
   private int rose$selectedHotbarSlot(int selected) {
      if (UnhookState.ые()) return selected;
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getEventBus() == null) return selected;
      HeldItemRenderOverrideEvent event = HeldItemRenderOverrideEvent.INSTANCE.resetForSelectedSlot(selected);
      rose.getEventBus().post(event);
      return event.getSelectedSlot();
   }
}
