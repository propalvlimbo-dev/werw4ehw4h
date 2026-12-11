package sg.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import sg.render.WorldProjection;

/** 1.21.11's Camera no longer stores a view-projection matrix. Prefer the
 * exact world-pass matrices captured by Rose, then the vanilla FOV fallback. */
public final class RoseCameraProjection {
   private RoseCameraProjection() {
   }

   public static Matrix4f getViewRotationProjectionMatrix(Camera camera) {
      if (camera == null || !camera.isInitialized()) return null;
      Matrix4f projection = WorldProjection.getProjectionMatrix();
      Matrix4f view = WorldProjection.getViewMatrix();
      if (projection != null && view != null) return projection.mul(view);

      Minecraft minecraft = Minecraft.getInstance();
      int fov = (Integer) minecraft.options.fov().get();
      return minecraft.gameRenderer.getProjectionMatrix(fov)
         .mul(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())));
   }
}
