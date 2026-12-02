package sg;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ViewportVisibility {
   private static final float MIN_CLIP_W = 0.05F;
   private static final float NORMALIZED_X_SCALE = 0.5F;
   private static final float NORMALIZED_Y_SCALE = 0.5F;

   private ViewportVisibility() {
   }

   public static boolean isVisible(
      Matrix4f projection,
      Quaternionf cameraInverseRotation,
      Vector3f relativePosition,
      Vector4f clipScratch,
      float margin
   ) {
      cameraInverseRotation.transform(relativePosition);
      Vector4f clipPosition = projection.transform(clipScratch.set(relativePosition, 1.0F));
      if (clipPosition.w <= MIN_CLIP_W) {
         return false;
      }

      float screenX = (clipPosition.x / clipPosition.w + 1.0F) * NORMALIZED_X_SCALE;
      float screenY = (1.0F - clipPosition.y / clipPosition.w) * NORMALIZED_Y_SCALE;
      return screenX > -margin
         && screenX < 1.0F + margin
         && screenY > -margin
         && screenY < 1.0F + margin;
   }
}
