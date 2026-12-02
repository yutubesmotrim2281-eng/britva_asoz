package sg;

import net.minecraft.util.Mth;

public final class RgbColorMath {
   private static final int FROM_RGB_MASK = 16777215;
   private static final int TO_RGB_MASK = 16777215;
   private static final float MAX_ALPHA = 255.0F;
   private static final int PACK_RGB_MASK = 16777215;

   public static int withAlpha(int rgb, float alpha) {
      return Mth.clamp((int)(alpha * MAX_ALPHA), 0, 255) << 24 | rgb & PACK_RGB_MASK;
   }

   private RgbColorMath() {
   }

   private static int lerpChannel(float progress, int from, int to) {
      return Mth.clamp(Math.round(Mth.lerp(progress, from, to)), 0, 255);
   }

   public static int lerpRgb(int from, int to, float progress) {
      int fromRgb = from & FROM_RGB_MASK;
      int toRgb = to & TO_RGB_MASK;
      if (fromRgb == toRgb) {
         return fromRgb;
      }

      float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
      int red = lerpChannel(clampedProgress, fromRgb >> 16 & 0xFF, toRgb >> 16 & 0xFF);
      int green = lerpChannel(clampedProgress, fromRgb >> 8 & 0xFF, toRgb >> 8 & 0xFF);
      int blue = lerpChannel(clampedProgress, fromRgb & 0xFF, toRgb & 0xFF);
      return red << 16 | green << 8 | blue;
   }
}
