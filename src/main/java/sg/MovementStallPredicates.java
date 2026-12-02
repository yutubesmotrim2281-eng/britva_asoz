package sg;

public final class MovementStallPredicates {
   public static final double Т = 0.004292870400000001;
   public static final double Н = 0.0144;
   public static final double И = 0.4;
   private static final double RELAXED_SPEED_SQUARED_THRESHOLD = 0.0144;
   private static final double BLOCKED_SPEED_SQUARED_THRESHOLD = 0.004292870400000001;
   private static final double FORWARD_X_OFFSET = 0.4;
   private static final double FORWARD_Z_OFFSET = 0.4;
   private static final double NEARBY_X_RADIUS = 0.6;
   private static final double NEARBY_Z_RADIUS = 0.6;
   private static final double PLAYER_HEIGHT_ABOVE = 1.8;
   private static final double PLAYER_HEIGHT_BELOW = 1.8;

   private MovementStallPredicates() {
   }

   public static boolean isPlayerAhead(
      double x,
      double y,
      double z,
      float yaw,
      double otherX,
      double otherY,
      double otherZ
   ) {
      double yawRadians = Math.toRadians(yaw);
      double forwardX = x - Math.sin(yawRadians) * FORWARD_X_OFFSET;
      double forwardZ = z + Math.cos(yawRadians) * FORWARD_Z_OFFSET;
      return Math.abs(otherX - forwardX) < NEARBY_X_RADIUS
         && Math.abs(otherZ - forwardZ) < NEARBY_Z_RADIUS
         && otherY < y + PLAYER_HEIGHT_ABOVE
         && otherY + PLAYER_HEIGHT_BELOW > y;
   }

   public static boolean isMovingSlowly(
      boolean movingForward,
      boolean onGround,
      boolean horizontalCollision,
      boolean inWater,
      double speedSquared,
      boolean playerAhead,
      boolean relaxedThreshold
   ) {
      if (movingForward && onGround && !horizontalCollision && !inWater) {
         return relaxedThreshold ? speedSquared < RELAXED_SPEED_SQUARED_THRESHOLD : speedSquared < BLOCKED_SPEED_SQUARED_THRESHOLD && playerAhead;
      } else {
         return false;
      }
   }
}
