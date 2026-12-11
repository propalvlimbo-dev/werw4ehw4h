package sg.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.client.RoseClient;
import sg.modules.impl.render.Ambience;

/** The pre-clock-manager day time comes from Level; keep other dimensions and
 * the integrated server's level data unchanged. */
@Mixin(Level.class)
public abstract class ClientClockManagerTimeOverrideMixin {
   @ModifyReturnValue(method = "getDayTime()J", at = @At("RETURN"))
   private long rose$overrideOverworldDayTime(long original) {
      Level level = (Level)(Object)this;
      if (!(level instanceof ClientLevel) || !Level.OVERWORLD.equals(level.dimension())) return original;
      RoseClient rose = RoseClient.getInstance();
      if (rose == null || rose.getServices() == null || rose.getServices().getModules() == null) return original;
      Ambience ambience = rose.getServices().getModules().getAmbience();
      return ambience == null ? original : ambience.resolveWorldTime(original);
   }
}
