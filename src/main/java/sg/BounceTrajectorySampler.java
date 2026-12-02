package sg;

public final class BounceTrajectorySampler {
   public static final float NORMAL_RESTITUTION = 0.25F;
   public static final float чК = 0.6F;
   public static final float ч4 = 0.6F;
   public static final float TIME_STEP_SECONDS = 0.05F;
   public static final int SEGMENT_STRIDE = 7;
   private static final float MIN_SPEED = 1.0E-4F;
   private static final double MIN_INITIAL_INCIDENCE = 0.25;
   private static final float FLOOR_NORMAL_Y = 0.5F;
   private static final float MIN_BOUNCE_VERTICAL_SPEED = 0.6F;
   private static final float NEXT_SAMPLE_STEP = 0.05F;
   private static final double GRAVITY_HALF_SCALE = 0.5;
   private static final double MIN_HIT_SEGMENT_LENGTH = 1.0E-9;
   private static final double MIN_HIT_INCIDENCE = 0.25;
   private static final double MIN_OFFSET_SEGMENT_LENGTH = 1.0E-9;
   private static final double HIT_TIME_STEP = 0.05F;
   private static final float MISS_TIME_STEP = 0.05F;
   private static final float X_NORMAL_RESTITUTION = 0.25F;
   private static final float X_HIT_Y_DAMPING = 0.6F;
   private static final float X_HIT_Z_DAMPING = 0.6F;
   private static final float Y_NORMAL_RESTITUTION = 0.25F;
   private static final float Y_HIT_X_DAMPING = 0.6F;
   private static final float Y_HIT_Z_DAMPING = 0.6F;
   private static final float Z_NORMAL_RESTITUTION = 0.25F;
   private static final float Z_HIT_X_DAMPING = 0.6F;
   private static final float Z_HIT_Y_DAMPING = 0.6F;
   private static final float EVALUATION_GRAVITY_HALF_SCALE = 0.5F;

   private BounceTrajectorySampler() {
   }

   public static void evaluate(
      float[] segments,
      int segmentCount,
      float time,
      float gravity,
      float[] positionOut,
      int segmentOffset
   ) {
      int segmentIndex = 0;

      while (
         segmentIndex + 1 < segmentCount
            && time >= segments[segmentOffset + (segmentIndex + 1) * 7]
      ) {
         segmentIndex++;
      }

      int offset = segmentOffset + segmentIndex * 7;
      float elapsed = time - segments[offset];
      float velocityX = segments[offset + 4];
      float velocityY = segments[offset + 5];
      float velocityZ = segments[offset + 6];
      if (velocityX == 0.0F && velocityY == 0.0F && velocityZ == 0.0F) {
         positionOut[0] = segments[offset + 1];
         positionOut[1] = segments[offset + 2];
         positionOut[2] = segments[offset + 3];
      } else {
         positionOut[0] = segments[offset + 1] + velocityX * elapsed;
         positionOut[1] = segments[offset + 2]
            + velocityY * elapsed
            - EVALUATION_GRAVITY_HALF_SCALE * gravity * elapsed * elapsed;
         positionOut[2] = segments[offset + 3] + velocityZ * elapsed;
      }
   }

   private static void writeSegment(
      float[] segments,
      int index,
      float time,
      double x,
      double y,
      double z,
      float velocityX,
      float velocityY,
      float velocityZ
   ) {
      int offset = index * 7;
      segments[offset] = time;
      segments[offset + 1] = (float)x;
      segments[offset + 2] = (float)y;
      segments[offset + 3] = (float)z;
      segments[offset + 4] = velocityX;
      segments[offset + 5] = velocityY;
      segments[offset + 6] = velocityZ;
   }

   public static int build(
      float initialTime,
      double initialX,
      double initialY,
      double initialZ,
      float velocityX,
      float velocityY,
      float velocityZ,
      float[] initialNormal,
      float gravity,
      float maxTime,
      float skinDistance,
      sg.BounceTrajectorySampler.CollisionTrace collisionTrace,
      float[] segmentsOut,
      int maxSegments
   ) {
      if (maxSegments <= 0) {
         return 0;
      }

      float[] velocity = new float[]{velocityX, velocityY, velocityZ};
      float[] normal = new float[]{initialNormal[0], initialNormal[1], initialNormal[2]};
      double x = initialX;
      double y = initialY;
      double z = initialZ;
      float time = initialTime;
      float initialSpeed = length(velocity);
      if (initialSpeed > MIN_SPEED) {
         double initialIncidence = Math.abs(
               velocity[0] * normal[0]
                  + velocity[1] * normal[1]
                  + velocity[2] * normal[2]
            )
            / initialSpeed;
         double initialSkinOffset = skinDistance / Math.max(MIN_INITIAL_INCIDENCE, initialIncidence);
         x -= velocity[0] / initialSpeed * initialSkinOffset;
         y -= velocity[1] / initialSpeed * initialSkinOffset;
         z -= velocity[2] / initialSpeed * initialSkinOffset;
         time = Math.max(0.0F, time - (float)(initialSkinOffset / initialSpeed));
      }

      int segmentCount = 0;

      while (true) {
         bounce(velocity, normal);
         boolean floorHit = normal[1] > FLOOR_NORMAL_Y;
         if (segmentCount + 1 >= maxSegments
            || time >= maxTime
            || floorHit && Math.abs(velocity[1]) < MIN_BOUNCE_VERTICAL_SPEED) {
            writeSegment(
               segmentsOut,
               segmentCount++,
               time,
               x,
               y,
               z,
               0.0F,
               0.0F,
               0.0F
            );
            return segmentCount;
         }

         writeSegment(
            segmentsOut,
            segmentCount++,
            time,
            x,
            y,
            z,
            velocity[0],
            velocity[1],
            velocity[2]
         );
         double segmentX = x;
         double segmentY = y;
         double segmentZ = z;
         float segmentTime = time;
         float segmentVelocityX = velocity[0];
         float segmentVelocityY = velocity[1];
         float segmentVelocityZ = velocity[2];
         double previousX = x;
         double previousY = y;
         double previousZ = z;
         float previousTime = time;
         boolean collisionFound = false;

         while (true) {
            if (previousTime < maxTime) {
               float elapsed = previousTime - segmentTime + NEXT_SAMPLE_STEP;
               double nextX = segmentX + segmentVelocityX * elapsed;
               double nextY = segmentY
                  + segmentVelocityY * elapsed
                  - GRAVITY_HALF_SCALE * gravity * elapsed * elapsed;
               double nextZ = segmentZ + segmentVelocityZ * elapsed;
               double hitFraction = collisionTrace.trace(
                  previousX,
                  previousY,
                  previousZ,
                  nextX,
                  nextY,
                  nextZ,
                  normal
               );
               if (!(hitFraction >= 0.0)) {
                  previousX = nextX;
                  previousY = nextY;
                  previousZ = nextZ;
                  previousTime += MISS_TIME_STEP;
                  continue;
               }

               double stepX = nextX - previousX;
               double stepY = nextY - previousY;
               double stepZ = nextZ - previousZ;
               double stepLength = Math.sqrt(
                  stepX * stepX
                     + stepY * stepY
                     + stepZ * stepZ
               );
               double incidence = stepLength < MIN_HIT_SEGMENT_LENGTH
                  ? 1.0
                  : Math.abs(
                        stepX * normal[0]
                           + stepY * normal[1]
                           + stepZ * normal[2]
                     )
                     / stepLength;
               double skinOffset = skinDistance / Math.max(MIN_HIT_INCIDENCE, incidence);
               double hitDistance = Math.max(0.0, stepLength * hitFraction - skinOffset);
               double adjustedHitFraction = stepLength < MIN_OFFSET_SEGMENT_LENGTH ? 0.0 : hitDistance / stepLength;
               x = previousX + stepX * adjustedHitFraction;
               y = previousY + stepY * adjustedHitFraction;
               z = previousZ + stepZ * adjustedHitFraction;
               time = previousTime + (float)(HIT_TIME_STEP * adjustedHitFraction);
               velocity[0] = segmentVelocityX;
               velocity[1] = segmentVelocityY
                  - gravity * (time - segmentTime);
               velocity[2] = segmentVelocityZ;
               collisionFound = true;
            }

            if (!collisionFound) {
               return segmentCount;
            }
            break;
         }
      }
   }

   private static float length(float[] vector) {
      return (float)Math.sqrt(
         vector[0] * vector[0]
            + vector[1] * vector[1]
            + vector[2] * vector[2]
      );
   }

   private static void bounce(float[] velocity, float[] normal) {
      if (normal[0] != 0.0F) {
         velocity[0] = -velocity[0] * X_NORMAL_RESTITUTION;
         velocity[1] *= X_HIT_Y_DAMPING;
         velocity[2] *= X_HIT_Z_DAMPING;
      } else if (normal[1] != 0.0F) {
         velocity[1] = -velocity[1] * Y_NORMAL_RESTITUTION;
         velocity[0] *= Y_HIT_X_DAMPING;
         velocity[2] *= Y_HIT_Z_DAMPING;
      } else {
         velocity[2] = -velocity[2] * Z_NORMAL_RESTITUTION;
         velocity[0] *= Z_HIT_X_DAMPING;
         velocity[1] *= Z_HIT_Y_DAMPING;
      }
   }

   public interface CollisionTrace {
      double trace(double x0, double y0, double z0, double x1, double y1, double z1, float[] normalOut);
   }
}
