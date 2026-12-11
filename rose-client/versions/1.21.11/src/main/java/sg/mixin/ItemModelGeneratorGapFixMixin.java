package sg.mixin;

import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import sg.ec.ItemModelGapFix;

/** The 1.21.11 item generator constructs side BlockElements before baking;
 * apply the same one-face gap adjustment to each side-element constructor. */
@Mixin(ItemModelGenerator.class)
public class ItemModelGeneratorGapFixMixin {
   @ModifyArgs(method = "createSideElements", at = @At(value = "INVOKE", target =
      "Lnet/minecraft/client/renderer/block/model/BlockElement;<init>(Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Ljava/util/Map;)V"))
   private static void rose$fixSideElement(Args args) {
      Map<?, ?> faces = args.get(2);
      if (faces.size() != 1) return;
      Object face = faces.keySet().iterator().next();
      if (!(face instanceof Direction direction)) return;
      Vector3f from = new Vector3f((Vector3fc)args.get(0));
      Vector3f to = new Vector3f((Vector3fc)args.get(1));
      ItemModelGapFix.К(from, to, direction);
      args.set(0, from);
      args.set(1, to);
   }
}
