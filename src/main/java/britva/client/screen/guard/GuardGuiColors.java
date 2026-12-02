package britva.client.screen.guard;

import britva.client.render.ColorUtils;

final class GuardGuiColors {
   private static final float КЭ = 0.46F;
   private static final float КД = 0.18F;
   private static final float THEME_BRIGHT_LUMINANCE = 0.46F;
   private static final float THEME_DARKEN_START = 0.46F;
   private static final float THEME_DARKEN_RANGE = 0.53999996F;
   private static final float MAX_THEME_DARKEN = 0.75F;
   private static final float THEME_DARK_LUMINANCE = 0.18F;
   private static final float THEME_LIGHTEN_START = 0.18F;
   private static final float THEME_LIGHTEN_RANGE = 0.18F;
   private static final float MAX_THEME_LIGHTEN = 0.4F;
   private static final float TEXT_DARKEN_THRESHOLD = 0.5F;
   private static final float TEXT_ALPHA_SATURATION = 120.0F;
   private static final float TEXT_DARKEN_START = 0.5F;
   private static final float TEXT_DARKEN_RANGE = 0.5F;
   private static final float MAX_TEXT_DARKEN = 0.75F;
   private static final float MIN_TEXT_DARKEN = 0.001F;
   private static final float RED_LUMINANCE_WEIGHT = 0.299F;
   private static final float GREEN_LUMINANCE_WEIGHT = 0.587F;
   private static final float BLUE_LUMINANCE_WEIGHT = 0.114F;
   private static final float COLOR_CHANNEL_SCALE = 255.0F;

   static float luminance(int color) {
      return (
            RED_LUMINANCE_WEIGHT * ColorUtils.red(color)
               + GREEN_LUMINANCE_WEIGHT * ColorUtils.green(color)
               + BLUE_LUMINANCE_WEIGHT * ColorUtils.blue(color)
         )
         / COLOR_CHANNEL_SCALE;
   }

   static int errorColor(int alpha) {
      return ColorUtils.argb(214, 63, 63, alpha);
   }

   static int darkenBrightText(int color) {
      float luminance = luminance(color);
      if (luminance <= TEXT_DARKEN_THRESHOLD) {
         return color;
      }

      float alphaFactor = Math.min(1.0F, ColorUtils.alpha(color) / TEXT_ALPHA_SATURATION);
      float darkenFactor = Math.min(1.0F, (luminance - TEXT_DARKEN_START) / TEXT_DARKEN_RANGE) * MAX_TEXT_DARKEN * alphaFactor;
      return darkenFactor <= MIN_TEXT_DARKEN
         ? color
         : ColorUtils.lerp(color, ColorUtils.argb(0, 0, 0, ColorUtils.alpha(color)), darkenFactor);
   }

   private GuardGuiColors() {
   }

   static int themeAccent(int alpha) {
      int themeColor = ColorUtils.withAlpha(ColorUtils.getThemeColor(), alpha);
      float luminance = luminance(themeColor);
      if (luminance > THEME_BRIGHT_LUMINANCE) {
         float darkenFactor = Math.min(1.0F, (luminance - THEME_DARKEN_START) / THEME_DARKEN_RANGE);
         return ColorUtils.lerp(themeColor, ColorUtils.argb(0, 0, 0, alpha), darkenFactor * MAX_THEME_DARKEN);
      } else if (luminance < THEME_DARK_LUMINANCE) {
         float lightenFactor = Math.min(1.0F, (THEME_LIGHTEN_START - luminance) / THEME_LIGHTEN_RANGE);
         return ColorUtils.lerp(themeColor, ColorUtils.argb(255, 255, 255, alpha), lightenFactor * MAX_THEME_LIGHTEN);
      } else {
         return themeColor;
      }
   }
}
