package sg;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RayIntersections {
   public static final double NO_HIT = -1.0;
   private static final double SPHERE_BEHIND_NO_HIT = -1.0;
   private static final double SPHERE_DISCRIMINANT_NO_HIT = -1.0;
   private static final double UNBOUNDED_RAY_DISTANCE = Double.MAX_VALUE;
   private static final double PARALLEL_AXIS_EPSILON = 1.0E-9;
   private static final double PARALLEL_SLAB_NO_HIT = -1.0;
   private static final double SEPARATED_SLAB_NO_HIT = -1.0;

   public static double intersectAabb(Vec3 origin, Vec3 direction, AABB bounds) {
      double nearDistance = 0.0;
      double farDistance = UNBOUNDED_RAY_DISTANCE;

      for (int axis = 0; axis < 3; axis++) {
         double originCoordinate = axis == 0
            ? origin.x
            : (axis == 1 ? origin.y : origin.z);
         double directionCoordinate = axis == 0
            ? direction.x
            : (axis == 1 ? direction.y : direction.z);
         double slabMin = axis == 0
            ? bounds.minX
            : (axis == 1 ? bounds.minY : bounds.minZ);
         double slabMax = axis == 0
            ? bounds.maxX
            : (axis == 1 ? bounds.maxY : bounds.maxZ);
         if (Math.abs(directionCoordinate) < PARALLEL_AXIS_EPSILON) {
            if (originCoordinate < slabMin || originCoordinate > slabMax) {
               return PARALLEL_SLAB_NO_HIT;
            }
         } else {
            double entryDistance = (slabMin - originCoordinate) / directionCoordinate;
            double exitDistance = (slabMax - originCoordinate) / directionCoordinate;
            if (entryDistance > exitDistance) {
               double swappedDistance = entryDistance;
               entryDistance = exitDistance;
               exitDistance = swappedDistance;
            }

            nearDistance = Math.max(nearDistance, entryDistance);
            farDistance = Math.min(farDistance, exitDistance);
            if (nearDistance > farDistance) {
               return SEPARATED_SLAB_NO_HIT;
            }
         }
      }

      return nearDistance;
   }

   public static double intersectSphere(Vec3 origin, Vec3 direction, Vec3 center, double radius) {
      double centerDeltaX = center.x - origin.x;
      double centerDeltaY = center.y - origin.y;
      double centerDeltaZ = center.z - origin.z;
      double projection = centerDeltaX * direction.x
         + centerDeltaY * direction.y
         + centerDeltaZ * direction.z;
      double surfaceDistanceSquared = centerDeltaX * centerDeltaX
         + centerDeltaY * centerDeltaY
         + centerDeltaZ * centerDeltaZ
         - radius * radius;
      if (projection < 0.0 && surfaceDistanceSquared > 0.0) {
         return SPHERE_BEHIND_NO_HIT;
      }

      double discriminant = projection * projection - surfaceDistanceSquared;
      if (discriminant < 0.0) {
         return SPHERE_DISCRIMINANT_NO_HIT;
      }

      double hitDistance = projection - Math.sqrt(discriminant);
      return hitDistance < 0.0 ? 0.0 : hitDistance;
   }

   private RayIntersections() {
   }
}
