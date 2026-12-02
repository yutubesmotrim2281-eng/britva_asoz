package sg;

public final class CameraShake {
   private static float trauma;
   private static long lastUpdateNanos = sg.CameraShake.INITIAL_TIME;
   private static final long RESET_TIME = -1L;
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float TRAUMA_DECAY_PER_SECOND = 0.55F;
   private static final float NOISE_NANOS_PER_SECOND = 1.0E9F;
   private static final float NOISE_FREQUENCY = 21.0F;
   private static final float YAW_AMPLITUDE = 4.2F;
   private static final float PITCH_AMPLITUDE = 3.4F;
   private static final float ROLL_AMPLITUDE = 5.0F;
   private static final long INITIAL_TIME = -1L;

   public static float[] sampleRotation(float strength) {
      long nowNanos = System.nanoTime();
      if (lastUpdateNanos < 0L) {
         lastUpdateNanos = nowNanos;
      }

      float deltaSeconds = (float)(nowNanos - lastUpdateNanos) / NANOS_PER_SECOND;
      lastUpdateNanos = nowNanos;
      trauma = Math.max(0.0F, trauma - deltaSeconds * TRAUMA_DECAY_PER_SECOND);
      float amplitude = trauma * trauma * strength;
      float noiseTime = (float)nowNanos / NOISE_NANOS_PER_SECOND * NOISE_FREQUENCY;
      return new float[]{
         sg.AnimationMath.fractalNoise(noiseTime, 101) * YAW_AMPLITUDE * amplitude,
         sg.AnimationMath.fractalNoise(noiseTime, 202) * PITCH_AMPLITUDE * amplitude,
         sg.AnimationMath.fractalNoise(noiseTime, 303) * ROLL_AMPLITUDE * amplitude
      };
   }

   public static void reset() {
      trauma = 0.0F;
      lastUpdateNanos = RESET_TIME;
   }

   private CameraShake() {
   }

   public static void addTrauma(float amount) {
      trauma = sg.AnimationMath.clampUnit(trauma + amount);
   }

   public static float getTrauma() {
      return trauma;
   }
}
