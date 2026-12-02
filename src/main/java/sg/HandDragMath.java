package sg;

public final class HandDragMath {
   public static final int INTERACTION_NONE = 0;
   public static final int INTERACTION_BLOCKED = 1;
   public static final int INTERACTION_HAND_HIT = 2;
   private static final float MIN_SMOOTHING_TIME = 1.0E-4F;
   private static final float MATRIX_2_DETERMINANT_EPSILON = 1.0E-6F;
   private static final float MIDPOINT_FACTOR = 0.5F;
   private static final float MATRIX_3_DETERMINANT_EPSILON = 1.0E-4F;

   public static float clampPaddedDisplacement(
      float displacement, float itemMax, float itemMin, float boundsMax, float padding
   ) {
      float minDisplacement = padding - itemMin;
      float maxDisplacement = boundsMax - padding - itemMax;
      return minDisplacement > maxDisplacement
         ? 0.0F
         : Math.max(minDisplacement, Math.min(maxDisplacement, displacement));
   }

   public static void separationVector(float[] rectangle, float[] obstacle, float[] output) {
      output[0] = 0.0F;
      output[1] = 0.0F;
      if (rectangle != null && obstacle != null) {
         float separateLeft = obstacle[0] - rectangle[2];
         float separateRight = obstacle[2] - rectangle[0];
         float separateUp = obstacle[1] - rectangle[3];
         float separateDown = obstacle[3] - rectangle[1];
         if (!(separateLeft >= 0.0F)
            && !(separateRight <= 0.0F)
            && !(separateUp >= 0.0F)
            && !(separateDown <= 0.0F)) {
            float separationX = -separateLeft <= separateRight
               ? separateLeft
               : separateRight;
            float separationY = -separateUp <= separateDown
               ? separateUp
               : separateDown;
            if (Math.abs(separationX) <= Math.abs(separationY)) {
               output[0] = separationX;
            } else {
               output[1] = separationY;
            }
         }
      }
   }

   public static void solveLinear3(
      float[] matrix, float rhsX, float rhsY, float rhsZ, float[] output
   ) {
      float determinant = matrix[0]
            * (matrix[4] * matrix[8] - matrix[5] * matrix[7])
         - matrix[1] * (matrix[3] * matrix[8] - matrix[5] * matrix[6])
         + matrix[2] * (matrix[3] * matrix[7] - matrix[4] * matrix[6]);
      if (Math.abs(determinant) < MATRIX_3_DETERMINANT_EPSILON) {
         output[0] = output[1] = output[2] = 0.0F;
      } else {
         output[0] = (
               rhsX * (matrix[4] * matrix[8] - matrix[5] * matrix[7])
                  - matrix[1] * (rhsY * matrix[8] - matrix[5] * rhsZ)
                  + matrix[2] * (rhsY * matrix[7] - matrix[4] * rhsZ)
            )
            / determinant;
         output[1] = (
               matrix[0] * (rhsY * matrix[8] - matrix[5] * rhsZ)
                  - rhsX * (matrix[3] * matrix[8] - matrix[5] * matrix[6])
                  + matrix[2] * (matrix[3] * rhsZ - rhsY * matrix[6])
            )
            / determinant;
         output[2] = (
               matrix[0] * (matrix[4] * rhsZ - rhsY * matrix[7])
                  - matrix[1] * (matrix[3] * rhsZ - rhsY * matrix[6])
                  + rhsX * (matrix[3] * matrix[7] - matrix[4] * matrix[6])
            )
            / determinant;
      }
   }

   private HandDragMath() {
   }

   public static float intervalCorrection(float value, float min, float max) {
      if (value < min) {
         return min - value;
      } else {
         return value > max ? max - value : 0.0F;
      }
   }

   public static float exponentialDelta(float delta, float elapsedTime, float timeConstant) {
      if (delta != 0.0F && !(elapsedTime <= 0.0F)) {
         float response = 1.0F - (float)Math.exp(-elapsedTime / Math.max(MIN_SMOOTHING_TIME, timeConstant));
         return delta * response;
      } else {
         return 0.0F;
      }
   }

   public static float exponentialInterpolate(float current, float target, float elapsedTime, float timeConstant) {
      return current + exponentialDelta(target - current, elapsedTime, timeConstant);
   }

   public static void solveLinear2(float[] matrix, float rhsX, float rhsY, float[] output) {
      float determinant = matrix[0] * matrix[3] - matrix[1] * matrix[2];
      if (Math.abs(determinant) < MATRIX_2_DETERMINANT_EPSILON) {
         output[0] = 0.0F;
         output[1] = 0.0F;
      } else {
         output[0] = (rhsX * matrix[3] - rhsY * matrix[1])
            / determinant;
         output[1] = (rhsY * matrix[0] - rhsX * matrix[2])
            / determinant;
      }
   }

   public static float clampPointDisplacement(float displacement, float position, float min, float max) {
      if (min > max) {
         return 0.0F;
      }

      float minDisplacement = Math.min(0.0F, min - position);
      float maxDisplacement = Math.max(0.0F, max - position);
      return Math.max(minDisplacement, Math.min(maxDisplacement, displacement));
   }

   public static float clampOffsetDisplacement(float displacement, float offset, float contentExtent, float viewportExtent) {
      float minDisplacement = -offset;
      float maxDisplacement = viewportExtent - contentExtent;
      return minDisplacement > maxDisplacement
         ? 0.0F
         : Math.max(minDisplacement, Math.min(maxDisplacement, displacement));
   }

   public static void preventIncreasingOverlap(
      float[] rectangle,
      float[] obstacle,
      float deltaX,
      float deltaY,
      float[] output
   ) {
      output[0] = deltaX;
      output[1] = deltaY;
      if (rectangle != null && obstacle != null) {
         float currentOverlap = shiftedOverlapArea(rectangle, obstacle, 0.0F, 0.0F);
         float proposedOverlap = shiftedOverlapArea(rectangle, obstacle, deltaX, deltaY);
         if (!(proposedOverlap <= currentOverlap)) {
            float horizontalOverlap = shiftedOverlapArea(rectangle, obstacle, deltaX, 0.0F);
            float verticalOverlap = shiftedOverlapArea(rectangle, obstacle, 0.0F, deltaY);
            if (horizontalOverlap <= currentOverlap && horizontalOverlap <= verticalOverlap) {
               output[1] = 0.0F;
            } else if (verticalOverlap <= currentOverlap) {
               output[0] = 0.0F;
            } else {
               output[0] = 0.0F;
               output[1] = 0.0F;
            }
         }
      }
   }

   public static void rotationCoefficientMatrix(float firstAngleDegrees, float secondAngleDegrees, float mirrorSign, float[] output) {
      double firstAngle = Math.toRadians(firstAngleDegrees);
      double mirroredSecondAngle = Math.toRadians(mirrorSign * secondAngleDegrees);
      float firstCos = (float)Math.cos(firstAngle);
      float firstSin = (float)Math.sin(firstAngle);
      float secondCos = (float)Math.cos(mirroredSecondAngle);
      float secondSin = (float)Math.sin(mirroredSecondAngle);
      output[0] = 1.0F;
      output[1] = mirrorSign * 0.0F;
      output[2] = mirrorSign * secondSin;
      output[3] = 0.0F;
      output[4] = mirrorSign * firstCos;
      output[5] = mirrorSign * (-firstSin * secondCos);
      output[6] = 0.0F;
      output[7] = mirrorSign * firstSin;
      output[8] = mirrorSign * (firstCos * secondCos);
   }

   private static float shiftedOverlapArea(float[] rectangle, float[] obstacle, float deltaX, float deltaY) {
      float overlapWidth = Math.min(rectangle[2] + deltaX, obstacle[2])
         - Math.max(rectangle[0] + deltaX, obstacle[0]);
      float overlapHeight = Math.min(rectangle[3] + deltaY, obstacle[3])
         - Math.max(rectangle[1] + deltaY, obstacle[1]);
      return !(overlapWidth <= 0.0F) && !(overlapHeight <= 0.0F) ? overlapWidth * overlapHeight : 0.0F;
   }

   public static int interactionMode(boolean blockedByHudDrag, boolean blockedByHudHit, boolean handHit) {
      if (blockedByHudDrag) {
         return 1;
      } else if (blockedByHudHit) {
         return 1;
      } else {
         return handHit ? 2 : 0;
      }
   }

   public static float clampIntervalDisplacement(
      float displacement, float itemMin, float itemMax, float boundsMin, float boundsMax
   ) {
      if (boundsMin > boundsMax) {
         return 0.0F;
      }

      if (itemMax - itemMin > boundsMax - boundsMin) {
         return clampPointDisplacement(displacement, (itemMin + itemMax) * MIDPOINT_FACTOR, boundsMin, boundsMax);
      }

      float minDisplacement = Math.min(0.0F, boundsMin - itemMin);
      float maxDisplacement = Math.max(0.0F, boundsMax - itemMax);
      return Math.max(minDisplacement, Math.min(maxDisplacement, displacement));
   }

   public static float intervalBoundsCorrection(float itemMin, float itemMax, float boundsMin, float boundsMax) {
      if (itemMin < boundsMin && itemMax > boundsMax) {
         return 0.0F;
      } else if (itemMin < boundsMin) {
         return boundsMin - itemMin;
      } else {
         return itemMax > boundsMax ? boundsMax - itemMax : 0.0F;
      }
   }
}
