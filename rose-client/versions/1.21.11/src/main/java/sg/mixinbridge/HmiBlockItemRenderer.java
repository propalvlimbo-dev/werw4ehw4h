package sg.mixinbridge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;

/** Pre-26.2 block-item geometry is submitted directly by the collector. */
public final class HmiBlockItemRenderer implements BlockItemRenderBridge {
   public static final HmiBlockItemRenderer В_ccb1b0c5 = new HmiBlockItemRenderer();

   private HmiBlockItemRenderer() {
   }

   @Override
   public void Й(BlockState state, PoseStack pose, SubmitNodeCollector collector, int light,
                 ClientLevel level, AbstractClientPlayer player) {
      collector.submitBlock(pose, state, light, OverlayTexture.NO_OVERLAY, 0);
   }

   public void З(SubmitNodeCollector collector, PoseStack pose, BlockState state,
                 int light, int overlay, int outline) {
      collector.submitBlock(pose, state, light, overlay, outline);
   }
}
