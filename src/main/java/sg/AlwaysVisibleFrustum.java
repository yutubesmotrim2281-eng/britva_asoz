package sg;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class AlwaysVisibleFrustum extends Frustum {
   @Override
   public boolean isVisible(AABB bounds) {
      return true;
   }

   public AlwaysVisibleFrustum(Matrix4f modelView, Matrix4f projection) {
      super(modelView, projection);
   }
}
