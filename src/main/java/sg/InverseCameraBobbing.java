package sg;

import net.minecraft.client.Camera;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class InverseCameraBobbing {
   private static final Matrix4f inverseBobbing = new Matrix4f();

   public static void update(Matrix4f bobbingMatrix) {
      try {
         bobbingMatrix.invert(inverseBobbing);
      } catch (Throwable var2) {
      }
   }

   public static Vector3f removeBobbing(Vector3f position) {
      return inverseBobbing.transformPosition(position);
   }

   private InverseCameraBobbing() {
   }

   public static Vector3f getForwardVector(Camera camera, float depth) {
      return getCameraVector(camera, 0.0F, 0.0F, depth);
   }

   public static Vector3f getCameraVector(Camera camera, float x, float y, float depth) {
      Vector3f viewPosition = inverseBobbing.transformPosition(new Vector3f(x, y, -depth));
      return camera.rotation().transform(viewPosition);
   }
}
