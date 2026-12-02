package sg;

public final class RandomFloatRange {
   private RandomFloatRange() {
   }

   public static float between(float lowerBound, float upperBound) {
      return (float)(Math.random() * (upperBound - lowerBound) + lowerBound);
   }
}
