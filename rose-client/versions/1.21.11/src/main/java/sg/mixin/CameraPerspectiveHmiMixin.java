package sg.mixin;

import com.mojang.math.Axis;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.mixinbridge.HmiCameraAccess;
import settings.render.HmiIntegration;

/**
 * 1.21.11 removed Camera.alignWithEntity and its matrix-dirty flag. Keep
 * script-controlled offsets without applying the obsolete perspective hooks.
 * The 26.2 shoulder and perspective-transition animations are not ported here.
 */
@Mixin(Camera.class)
public abstract class CameraPerspectiveHmiMixin implements HmiCameraAccess {
   @Shadow @Final private static Vector3f FORWARDS;
   @Shadow @Final private static Vector3f UP;
   @Shadow @Final private static Vector3f LEFT;
   @Shadow @Final private Quaternionf rotation;
   @Shadow @Final private Vector3f forwards;
   @Shadow @Final private Vector3f up;
   @Shadow @Final private Vector3f left;
   @Shadow private float xRot;
   @Shadow private float yRot;
   @Shadow protected abstract void setPosition(Vec3 position);

   @Unique private float rose$hmiPitch;
   @Unique private float rose$hmiYaw;
   @Unique private float rose$hmiRoll;
   @Unique private float rose$hmiX;
   @Unique private float rose$hmiY;
   @Unique private float rose$hmiZ;

   @Override
   public void hMI5_0$setRotationValues(float pitch, float yaw, float roll) {
      this.rose$hmiPitch = pitch;
      this.rose$hmiYaw = yaw;
      this.rose$hmiRoll = roll;
   }

   @Override
   public void hMI5_0$setPosValues(float x, float y, float z) {
      this.rose$hmiX = x;
      this.rose$hmiY = y;
      this.rose$hmiZ = z;
   }

   @Override
   public void hMI5_0$applyRotation() {
      this.rotation.mul(Axis.XP.rotationDegrees(this.rose$hmiPitch));
      this.rotation.mul(Axis.YP.rotationDegrees(this.rose$hmiYaw));
      this.rotation.mul(Axis.ZP.rotationDegrees(this.rose$hmiRoll));
      rose$updateAxes();
   }

   @Inject(method = "setRotation(FF)V", at = @At("HEAD"), cancellable = true)
   private void rose$applyHmiRotation(float yaw, float pitch, CallbackInfo ci) {
      if (HmiIntegration.п弟() && !FabricLoader.getInstance().isModLoaded("do_a_barrel_roll")) {
         this.xRot = pitch;
         this.yRot = yaw;
         this.rotation.rotationYXZ((float)Math.PI - (yaw + this.rose$hmiYaw) * ((float)Math.PI / 180F),
            (-pitch + this.rose$hmiPitch) * ((float)Math.PI / 180F), this.rose$hmiRoll * ((float)Math.PI / 180F));
         rose$updateAxes();
         ci.cancel();
      }
   }

   @Inject(method = "setPosition(DDD)V", at = @At("HEAD"), cancellable = true)
   private void rose$applyHmiPosition(double x, double y, double z, CallbackInfo ci) {
      if (HmiIntegration.п弟() && !FabricLoader.getInstance().isModLoaded("do_a_barrel_roll")) {
         this.setPosition(new Vec3(x + this.rose$hmiX, y + this.rose$hmiY, z + this.rose$hmiZ));
         ci.cancel();
      }
   }

   @Unique
   private void rose$updateAxes() {
      FORWARDS.rotate(this.rotation, this.forwards);
      UP.rotate(this.rotation, this.up);
      LEFT.rotate(this.rotation, this.left);
   }
}
