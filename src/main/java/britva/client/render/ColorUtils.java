package britva.client.render;

import britva.client.BritvaClient;
import britva.client.ui.theme.ThemeManager;
import britva.client.ui.theme.ThemeRenderer;
import java.awt.Color;
import net.minecraft.util.Mth;

public class ColorUtils {
   private static float smoothedRed = ColorUtils.INITIAL_SMOOTHED_RED;
   private static float smoothedGreen = ColorUtils.INITIAL_SMOOTHED_GREEN;
   private static float smoothedBlue = ColorUtils.INITIAL_SMOOTHED_BLUE;
   private static long lastThemeUpdateNanos = 0L;
   private static int smoothedThemeRgb = ColorUtils.INITIAL_THEME_RGB;
   private static final float оП = 3.0F;
   private static final int OPAQUE_ALPHA_MASK = -16777216;
   private static final float NORMALIZED_RED_SCALE = 255.0F;
   private static final float NORMALIZED_GREEN_SCALE = 255.0F;
   private static final float NORMALIZED_BLUE_SCALE = 255.0F;
   private static final float NORMALIZED_ALPHA_SCALE = 255.0F;
   private static final long OSCILLATION_PERIOD = 360L;
   private static final float HUE_HALF_PERIOD = 180.0F;
   private static final float HSB_RED_SCALE = 255.0F;
   private static final float HSB_GREEN_SCALE = 255.0F;
   private static final float HSB_BLUE_SCALE = 255.0F;
   private static final float SATURATION_MULTIPLIER = 1.5F;
   private static final float FIRST_INTERPOLATED_RED_SCALE = 255.0F;
   private static final float SECOND_INTERPOLATED_RED_SCALE = 255.0F;
   private static final float FIRST_INTERPOLATED_GREEN_SCALE = 255.0F;
   private static final float SECOND_INTERPOLATED_GREEN_SCALE = 255.0F;
   private static final float FIRST_INTERPOLATED_BLUE_SCALE = 255.0F;
   private static final float SECOND_INTERPOLATED_BLUE_SCALE = 255.0F;
   private static final float FIRST_INTERPOLATED_ALPHA_SCALE = 255.0F;
   private static final float SECOND_INTERPOLATED_ALPHA_SCALE = 255.0F;
   private static final int RGB_MASK = 16777215;
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float MAX_DELTA_SECONDS = 0.1F;
   private static final float CLAMPED_DELTA_SECONDS = 0.1F;
   private static final float SMOOTHING_EXPONENT = -3.0F;
   private static final float GET_RED_SCALE = 255.0F;
   private static final float GET_GREEN_SCALE = 255.0F;
   private static final float GET_BLUE_SCALE = 255.0F;
   private static final float GET_ALPHA_SCALE = 255.0F;
   private static final float RGBA_RED_SCALE = 255.0F;
   private static final float RGBA_GREEN_SCALE = 255.0F;
   private static final float RGBA_BLUE_SCALE = 255.0F;
   private static final float RGBA_ALPHA_SCALE = 255.0F;
   private static final float NORMALIZED_REPLACEMENT_ALPHA_SCALE = 255.0F;
   private static final double THEME_SPEED_NUMERATOR = 10000.0;
   private static final double TIME_DIVISOR_SCALE = 10.0;
   private static final double GRADIENT_PERIOD = 360.0;
   private static final float GRADIENT_PROGRESS_SCALE = 360.0F;
   private static final float INITIAL_SMOOTHED_RED = -1.0F;
   private static final float INITIAL_SMOOTHED_GREEN = -1.0F;
   private static final float INITIAL_SMOOTHED_BLUE = -1.0F;
   private static final int INITIAL_THEME_RGB = 16777215;

   public static void updateThemeColor() {
      updateSmoothedThemeColor();
   }

   public static float[] toRgba(int color) {
      return new float[]{
         (color >> 16 & 0xFF) / RGBA_RED_SCALE,
         (color >> 8 & 0xFF) / RGBA_GREEN_SCALE,
         (color & 0xFF) / RGBA_BLUE_SCALE,
         (color >> 24 & 0xFF) / RGBA_ALPHA_SCALE
      };
   }

   public static float[] getRgba(int color) {
      return new float[]{
         getRed(color) / GET_RED_SCALE,
         getGreen(color) / GET_GREEN_SCALE,
         getBlue(color) / GET_BLUE_SCALE,
         getAlpha(color) / GET_ALPHA_SCALE
      };
   }

   public static int green(int color) {
      return color >> 8 & 0xFF;
   }

   public static int getAlpha(int color) {
      return color >> 24 & 0xFF;
   }

   public static Color oscillatingThemeColor(int offset, double speed, double phaseScale) {
      speed = THEME_SPEED_NUMERATOR / speed;
      int[] colors = ThemeManager.getInstance().getSelected().colors();
      int firstColor = colors[0];
      int secondColor = colors.length > 1 ? colors[1] : colors[0];
      int[] firstComponents = components(firstColor);
      int[] secondComponents = components(secondColor);
      return timedGradientColor(
         offset,
         speed,
         phaseScale,
         new Color(firstComponents[0], firstComponents[1], firstComponents[2]),
         new Color(secondComponents[0], secondComponents[1], secondComponents[2])
      );
   }

   private static void updateSmoothedThemeColor() {
      ThemeRenderer theme = BritvaClient.getTheme();
      if (theme != null) {
         int color = theme.animatedPaletteColor();
         int red = color >> 16 & 0xFF;
         int green = color >> 8 & 0xFF;
         int blue = color & 0xFF;
         long nowNanos = System.nanoTime();
         if (smoothedRed < 0.0F) {
            smoothedRed = red;
            smoothedGreen = green;
            smoothedBlue = blue;
            lastThemeUpdateNanos = nowNanos;
            smoothedThemeRgb = color & RGB_MASK;
         } else {
            float deltaSeconds = (float)(nowNanos - lastThemeUpdateNanos) / NANOS_PER_SECOND;
            lastThemeUpdateNanos = nowNanos;
            if (deltaSeconds < 0.0F) {
               deltaSeconds = 0.0F;
            }

            if (deltaSeconds > MAX_DELTA_SECONDS) {
               deltaSeconds = CLAMPED_DELTA_SECONDS;
            }

            float progress = 1.0F - (float)Math.exp(SMOOTHING_EXPONENT * deltaSeconds);
            smoothedRed = smoothedRed + (red - smoothedRed) * progress;
            smoothedGreen = smoothedGreen + (green - smoothedGreen) * progress;
            smoothedBlue = smoothedBlue + (blue - smoothedBlue) * progress;
            smoothedThemeRgb = Math.round(smoothedRed) << 16 | Math.round(smoothedGreen) << 8 | Math.round(smoothedBlue);
         }
      }
   }

   public static int getThemeColor() {
      updateSmoothedThemeColor();
      return smoothedThemeRgb;
   }

   public static Color interpolate(Color firstColor, Color secondColor, float progress) {
      progress = Mth.clamp(progress, 0.0F, 1.0F);
      return new Color(
         (int)lerp((float)firstColor.getRed(), (float)secondColor.getRed(), progress),
         (int)lerp((float)firstColor.getGreen(), (float)secondColor.getGreen(), progress),
         (int)lerp((float)firstColor.getBlue(), (float)secondColor.getBlue(), progress),
         (int)lerp((float)firstColor.getAlpha(), (float)secondColor.getAlpha(), progress)
      );
   }

   public static double lerp(double target, double origin, double progress) {
      return origin + (target - origin) * progress;
   }

   public static int withAlpha(int color, int alphaByte) {
      return color & argb(255, 255, 255, 0) | alphaByte << 24;
   }

   public static int interpolate(int firstColor, int secondColor, float progress) {
      float[] firstComponents = toRgba(firstColor);
      float[] secondComponents = toRgba(secondColor);
      return argb(
         (int)lerp((double)(firstComponents[0] * FIRST_INTERPOLATED_RED_SCALE), (double)(secondComponents[0] * SECOND_INTERPOLATED_RED_SCALE), (double)progress),
         (int)lerp((double)(firstComponents[1] * FIRST_INTERPOLATED_GREEN_SCALE), (double)(secondComponents[1] * SECOND_INTERPOLATED_GREEN_SCALE), (double)progress),
         (int)lerp((double)(firstComponents[2] * FIRST_INTERPOLATED_BLUE_SCALE), (double)(secondComponents[2] * SECOND_INTERPOLATED_BLUE_SCALE), (double)progress),
         (int)lerp((double)(firstComponents[3] * FIRST_INTERPOLATED_ALPHA_SCALE), (double)(secondComponents[3] * SECOND_INTERPOLATED_ALPHA_SCALE), (double)progress)
      );
   }

   public static float lerp(float from, float to, float progress) {
      return from + (to - from) * progress;
   }

   public static float[] normalizedComponents(int color) {
      return new float[]{
         (color >> 16 & 0xFF) / NORMALIZED_RED_SCALE,
         (color >> 8 & 0xFF) / NORMALIZED_GREEN_SCALE,
         (color & 0xFF) / NORMALIZED_BLUE_SCALE,
         (color >> 24 & 0xFF) / NORMALIZED_ALPHA_SCALE
      };
   }

   public static int replaceAlpha(int color, int alphaByte) {
      return packArgb(getRed(color), getGreen(color), getBlue(color), alphaByte);
   }

   public static int argb(int red, int green, int blue, int alpha) {
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   public static int alpha(int color) {
      return color >> 24 & 0xFF;
   }

   public static int rgb(int red, int green, int blue) {
      return OPAQUE_ALPHA_MASK | red << 16 | green << 8 | blue;
   }

   public static int blue(int color) {
      return color & 0xFF;
   }

   public static int lerp(int firstColor, int secondColor, float progress) {
      int firstRed = firstColor >> 16 & 0xFF;
      int firstGreen = firstColor >> 8 & 0xFF;
      int firstBlue = firstColor & 0xFF;
      int firstAlpha = firstColor >> 24 & 0xFF;
      int secondRed = secondColor >> 16 & 0xFF;
      int secondGreen = secondColor >> 8 & 0xFF;
      int secondBlue = secondColor & 0xFF;
      int secondAlpha = secondColor >> 24 & 0xFF;
      int red = Math.round(
         firstRed + (secondRed - firstRed) * progress
      );
      int green = Math.round(
         firstGreen + (secondGreen - firstGreen) * progress
      );
      int blue = Math.round(
         firstBlue + (secondBlue - firstBlue) * progress
      );
      int alpha = Math.round(
         firstAlpha + (secondAlpha - firstAlpha) * progress
      );
      return argb(red, green, blue, alpha);
   }

   public static int getGreen(int color) {
      return color >> 8 & 0xFF;
   }

   public static int[] components(int color) {
      return new int[]{
         color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >> 24 & 0xFF
      };
   }

   public static int saturatedOscillatingColor(int firstColor, int secondColor, int offset, int timeDivisor) {
      int phase = (int)((System.currentTimeMillis() / timeDivisor + offset) % OSCILLATION_PERIOD);
      phase = (phase > 180 ? 360 - phase : phase) + 180;
      int color = interpolate(
         firstColor, secondColor, Mth.clamp(phase / HUE_HALF_PERIOD - 1.0F, 0.0F, 1.0F)
      );
      float[] rgba = toRgba(color);
      float[] hsb = Color.RGBtoHSB(
         (int)(rgba[0] * HSB_RED_SCALE), (int)(rgba[1] * HSB_GREEN_SCALE), (int)(rgba[2] * HSB_BLUE_SCALE), null
      );
      hsb[1] *= SATURATION_MULTIPLIER;
      hsb[1] = Math.min(hsb[1], 1.0F);
      return Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
   }

   public static Color oscillatingColor(double phase, Color firstColor, Color secondColor) {
      int phaseDegrees = (int)(phase % GRADIENT_PERIOD);
      phaseDegrees = (phaseDegrees >= 180 ? 360 - phaseDegrees : phaseDegrees) * 2;
      return interpolate(firstColor, secondColor, phaseDegrees / GRADIENT_PROGRESS_SCALE);
   }

   public static int packArgb(int red, int green, int blue, int alpha) {
      int packed = 0;
      packed |= alpha << 24;
      packed |= red << 16;
      packed |= green << 8;
      return packed | blue;
   }

   public static int withNormalizedAlpha(int color, float alpha) {
      int red = color >> 16 & 0xFF;
      int green = color >> 8 & 0xFF;
      int blue = color & 0xFF;
      int alphaByte = (int)(Mth.clamp(alpha, 0.0F, 1.0F) * NORMALIZED_REPLACEMENT_ALPHA_SCALE);
      return alphaByte << 24 | red << 16 | green << 8 | blue;
   }

   public static int getRed(int color) {
      return color >> 16 & 0xFF;
   }

   public static Color timedGradientColor(
      double offset, double timeDivisor, double phaseScale, Color firstColor, Color secondColor
   ) {
      timeDivisor /= TIME_DIVISOR_SCALE;
      double phase = System.currentTimeMillis() / (long)timeDivisor + offset * phaseScale;
      return oscillatingColor(phase, firstColor, secondColor);
   }

   public static int getBlue(int color) {
      return color & 0xFF;
   }

   public static int multiplyAlpha(int color, float multiplier) {
      return packArgb(
         getRed(color),
         getGreen(color),
         getBlue(color),
         (int)(getAlpha(color) * multiplier)
      );
   }

   public static int red(int color) {
      return color >> 16 & 0xFF;
   }
}
