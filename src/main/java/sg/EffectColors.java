package sg;

import britva.client.module.impl.render.ClientStyle;
import britva.client.render.ColorUtils;

public final class EffectColors {
   private static final int RGB_MASK = 16777215;

   public static int themeRgb() {
      return ColorUtils.getThemeColor() & RGB_MASK;
   }

   private EffectColors() {
   }

   public static boolean useUnifiedColor() {
      return ClientStyle.usesUnifiedEffectColor();
   }

   public static int resolveColor(boolean useTheme, float hueDegrees) {
      return useUnifiedColor() ? themeRgb() : sg.RenderEffectSettings.getRgbColor(useTheme, hueDegrees);
   }
}
