package sg;

public final class ThirdPersonCameraDistance {
   private static float distance = sg.ThirdPersonCameraDistance.DEFAULT_DISTANCE;
   private static final float DEFAULT_DISTANCE = 4.0F;

   public static void setDistance(float newDistance) {
      distance = newDistance;
   }

   public static float distance() {
      return distance;
   }

   private ThirdPersonCameraDistance() {
   }
}
