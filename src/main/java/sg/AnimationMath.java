package sg;

public final class AnimationMath {
   private static final float SMOOTHSTEP_FACTOR = 3.0F;
   private static final float EASE_IN_OUT_MIDPOINT = 0.5F;
   private static final float EASE_IN_FACTOR = 4.0F;
   private static final float EASE_OUT_INPUT_FACTOR = -2.0F;
   private static final double EASE_IN_OUT_EXPONENT = 3.0;
   private static final float DEGREES_FULL_TURN = 360.0F;
   private static final float DEGREES_HALF_TURN = 180.0F;
   private static final float POSITIVE_WRAP_TURN = 360.0F;
   private static final float NEGATIVE_HALF_TURN = -180.0F;
   private static final float NEGATIVE_WRAP_TURN = 360.0F;
   private static final double RADIANS_HALF_TURN = Math.PI;
   private static final double DEGREES_TO_RADIANS_DIVISOR = 180.0;
   private static final int HASH_COORDINATE_MULTIPLIER = 374761393;
   private static final int HASH_SEED_MULTIPLIER = 668265263;
   private static final int HASH_MIX_MULTIPLIER = 1274126177;
   private static final int HASH_POSITIVE_MASK = Integer.MAX_VALUE;
   private static final float HASH_NORMALIZATION = 2.1474836E9F;
   private static final float NOISE_SMOOTHSTEP_FACTOR = 3.0F;
   private static final float PRIMARY_NOISE_WEIGHT = 0.7F;
   private static final float SECONDARY_NOISE_FREQUENCY = 2.7F;
   private static final float SECONDARY_NOISE_WEIGHT = 0.3F;

   public static float clamp(float value, float min, float max) {
      return value < min
         ? min
         : (value > max ? max : value);
   }

   public static float smoothstep(float edge0, float edge1, float value) {
      float progress = clampUnit((value - edge0) / (edge1 - edge0));
      return progress * progress * (SMOOTHSTEP_FACTOR - 2.0F * progress);
   }

   public static float valueNoise(float position, int seed) {
      int gridPoint = (int)Math.floor(position);
      float fraction = position - gridPoint;
      float easedFraction = fraction * fraction * (NOISE_SMOOTHSTEP_FACTOR - 2.0F * fraction);
      return lerp(hashNoise(gridPoint, seed), hashNoise(gridPoint + 1, seed), easedFraction);
   }

   public static float lerp(float from, float to, float progress) {
      return from + (to - from) * progress;
   }

   public static float exponentialResponse(float elapsed, float rate) {
      return 1.0F - (float)Math.exp(-rate * Math.max(0.0F, elapsed));
   }

   private AnimationMath() {
   }

   public static float easeInOutCubic(float progress) {
      progress = clampUnit(progress);
      return progress < EASE_IN_OUT_MIDPOINT
         ? EASE_IN_FACTOR * progress * progress * progress
         : 1.0F - (float)Math.pow(EASE_OUT_INPUT_FACTOR * progress + 2.0F, EASE_IN_OUT_EXPONENT) / 2.0F;
   }

   public static float wrapDegrees(float degrees) {
      degrees %= DEGREES_FULL_TURN;
      if (degrees >= DEGREES_HALF_TURN) {
         degrees -= POSITIVE_WRAP_TURN;
      }

      if (degrees < NEGATIVE_HALF_TURN) {
         degrees += NEGATIVE_WRAP_TURN;
      }

      return degrees;
   }

   public static float clampUnit(float value) {
      return clamp(value, 0.0F, 1.0F);
   }

   public static float clampedLerp(float from, float to, float progress) {
      return from + (to - from) * clampUnit(progress);
   }

   public static double lerp(double from, double to, double progress) {
      return from + (to - from) * progress;
   }

   public static float fractalNoise(float position, int seed) {
      return valueNoise(position, seed) * PRIMARY_NOISE_WEIGHT
         + valueNoise(position * SECONDARY_NOISE_FREQUENCY, seed + 91) * SECONDARY_NOISE_WEIGHT;
   }

   public static double clamp(double value, double min, double max) {
      return value < min
         ? min
         : (value > max ? max : value);
   }

   public static float toRadians(float degrees) {
      return (float)(degrees * RADIANS_HALF_TURN / DEGREES_TO_RADIANS_DIVISOR);
   }

   public static float clampedAngleLerp(float from, float to, float progress) {
      return from + wrapDegrees(to - from) * clampUnit(progress);
   }

   public static float easeOutCubic(float progress) {
      progress = clampUnit(progress);
      float remaining = 1.0F - progress;
      return 1.0F - remaining * remaining * remaining;
   }

   public static float angleLerp(float from, float to, float progress) {
      return from + wrapDegrees(to - from) * progress;
   }

   private static float hashNoise(int coordinate, int seed) {
      coordinate = coordinate * HASH_COORDINATE_MULTIPLIER + seed * HASH_SEED_MULTIPLIER;
      coordinate = (coordinate ^ coordinate >> 13) * HASH_MIX_MULTIPLIER;
      coordinate ^= coordinate >> 16;
      return (coordinate & HASH_POSITIVE_MASK) / HASH_NORMALIZATION * 2.0F - 1.0F;
   }
}
