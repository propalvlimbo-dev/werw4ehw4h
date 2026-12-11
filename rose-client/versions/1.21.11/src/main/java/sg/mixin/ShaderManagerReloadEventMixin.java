package sg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.GpuDevice;
import net.minecraft.client.renderer.ShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.ec.EmojiMaskPreview;
import sg.mixinbridge.EntityEspOutlineRenderTypes;
import sg.network.StyledComponentCache;
import sg.render.RoseBatchedItemAtlas;

/** 1.21.11 has no CommandEncoder.submit(). The old submission was only
 * needed on Vulkan, which is not a backend in this target. */
@Mixin(ShaderManager.class)
public abstract class ShaderManagerReloadEventMixin {
   @WrapOperation(method = "apply(Lnet/minecraft/client/renderer/ShaderManager$Configs;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/GpuDevice;clearPipelineCache()V", ordinal = 0))
   private void rose$clearReloadCaches(GpuDevice device, Operation<Void> original) {
      original.call(device);
      RoseBatchedItemAtlas._г();
      EmojiMaskPreview.ъ西();
      EntityEspOutlineRenderTypes.必З();
      StyledComponentCache.Ъ1();
   }
}
