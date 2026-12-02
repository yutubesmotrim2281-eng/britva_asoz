package sg;

public final class UiRevealTransform {
   private static final float UNUSED_SIX = 6.0F;
   private static final float UNUSED_TWO_POINT_TWO = 2.2F;
   private static final float BACK_SCALE_BASE = 0.92F;
   private static final float BACK_SCALE_FACTOR = 0.08F;
   private static final float TRANSLATION_DISTANCE = 6.0F;
   private static final float SMOOTH_SCALE_BASE = 0.96F;
   private static final float SMOOTH_SCALE_FACTOR = 0.04F;
   private static final float TRANSLATION_THRESHOLD = 0.001F;
   private static final float FADE_BLUR_FACTOR = 4.0F;
   private static final float BACK_CUBIC_COEFFICIENT = 3.2F;
   private static final float BACK_QUADRATIC_COEFFICIENT = 2.2F;

   public static void end(sg.UiRenderBackend backend, int stateFlags) {
      if ((stateFlags & 4) != 0) {
         backend.setBlur(0.0F);
         backend.setAlpha(1.0F);
      } else {
         backend.setReveal(1.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      }

      if ((stateFlags & 2) != 0) {
         backend.popTranslation();
      }

      if ((stateFlags & 1) != 0) {
         backend.popTransform();
      }
   }

   private static float easeOutBack(float progress) {
      float shiftedProgress = progress - 1.0F;
      return 1.0F
         + BACK_CUBIC_COEFFICIENT * shiftedProgress * shiftedProgress * shiftedProgress
         + BACK_QUADRATIC_COEFFICIENT * shiftedProgress * shiftedProgress;
   }

   private UiRevealTransform() {
   }

   public static int begin(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float progress,
      float scale
   ) {
      return begin(
         backend,
         x,
         y,
         width,
         height,
         progress,
         scale,
         true
      );
   }

   public static int begin(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float progress,
      float scale,
      boolean useReveal
   ) {
      float revealProgress = Math.max(0.0F, Math.min(1.0F, progress));
      float hiddenProgress = 1.0F - revealProgress;
      float translationY = 0.0F;
      float revealScale;
      if (useReveal && revealProgress < 1.0F) {
         revealScale = BACK_SCALE_BASE + BACK_SCALE_FACTOR * easeOutBack(revealProgress);
         float remainingProgress = 1.0F - revealProgress;
         translationY = TRANSLATION_DISTANCE * remainingProgress * remainingProgress * remainingProgress;
      } else {
         revealScale = SMOOTH_SCALE_BASE + SMOOTH_SCALE_FACTOR * (1.0F - hiddenProgress * hiddenProgress * hiddenProgress);
      }

      backend.pushScale(
         x + width / 2.0F,
         y + height / 2.0F,
         scale * revealScale
      );
      int stateFlags = 1;
      if (translationY > TRANSLATION_THRESHOLD) {
         backend.pushTranslation(0.0F, translationY);
         stateFlags |= 2;
      }

      if (useReveal) {
         backend.setReveal(revealProgress, x, y, width, height);
      } else {
         backend.setAlpha(revealProgress);
         backend.setBlur(hiddenProgress * hiddenProgress * FADE_BLUR_FACTOR);
         stateFlags |= 4;
      }

      return stateFlags;
   }
}
