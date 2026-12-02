package sg;

public final class UiStyleMath {
   public static final int я1 = 1930104339;
   public static final int яО = -1945498350;
   public static final int яз = -12619816;
   public static final int яС = -1508895719;
   public static final int яЗ = 1930433561;
   public static final int яЮ = 738197503;
   public static final int яЛ = 318767103;
   public static final int я_ = 620756991;
   public static final int ям = -1290660062;
   public static final int яШ = 788529151;
   public static final int яд = 1509949439;
   public static final int Эч = 620756991;
   public static final int ЭЬ = 352321535;
   public static final int ЭБ = -788742;
   public static final int Э2 = -1;
   public static final int Э西 = -16052717;
   public static final int ЭЙ = -788742;
   public static final int Эн = -3551014;
   public static final int Эк = -6116424;
   public static final int Эр = -1673105;
   public static final int Эй = -8210689;
   public static final int Эв = 1031976703;
   public static final int ЭФ = 318767103;
   public static final int Эш = 9;
   public static final int Эж = 18;
   public static final float иа = 2.8F;
   public static final float ио = 2.2F;
   public static final float ие = 0.12F;
   public static final float ии = 0.2F;
   public static final long STAGGER_DURATION_MS = 440L;
   public static final long STAGGER_DELAY_MS = 55L;
   private static final int RGB_MASK = 16777215;
   private static final float SMOOTHSTEP_CUBIC_FACTOR = 3.0F;
   private static final long DEFAULT_STAGGER_DURATION_MS = 440L;
   private static final long DEFAULT_STAGGER_DELAY_MS = 55L;

   public static int lerpColor(int startColor, int endColor, float progress) {
      float clampedProgress = Math.max(0.0F, Math.min(1.0F, progress));
      int result = 0;

      for (int channelShift = 0; channelShift < 32; channelShift += 8) {
         int startChannel = startColor >>> channelShift & 0xFF;
         int endChannel = endColor >>> channelShift & 0xFF;
         result |= (int)(
               startChannel + (endChannel - startChannel) * clampedProgress
            )
            << channelShift;
      }

      return result;
   }

   public static int scaleAlpha(int color, float opacity) {
      int alpha = (int)((color >>> 24) * Math.max(0.0F, Math.min(1.0F, opacity)));
      return alpha << 24 | color & RGB_MASK;
   }

   public static float staggeredProgress(long elapsedMs, int index) {
      return staggeredProgress(elapsedMs, index, DEFAULT_STAGGER_DURATION_MS, DEFAULT_STAGGER_DELAY_MS);
   }

   private UiStyleMath() {
   }

   public static float smoothstep(float progress) {
      return progress * progress * (SMOOTHSTEP_CUBIC_FACTOR - 2.0F * progress);
   }

   public static float staggeredProgress(long elapsedMs, int index, long durationMs, long delayMs) {
      long startDelayMillis = index * delayMs;
      long localElapsedMillis = elapsedMs - startDelayMillis;
      return localElapsedMillis <= 0L ? 0.0F : sg.UiMotion.criticallyDampedEase((float)localElapsedMillis / (float)durationMs);
   }

   public static float easeProgress(float progress) {
      return sg.UiMotion.criticallyDampedEase(progress);
   }

   public static float easeTransition(float progress) {
      return sg.UiMotion.criticallyDampedEase(progress);
   }
}
