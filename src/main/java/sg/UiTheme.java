package sg;

public final class UiTheme {
   public static final float Ьл = 8.0F;
   public static final float ЬХ = 4.5F;
   public static final float ЬЦ = 4.0F;
   public static final float Ьъ = 6.0F;
   public static final float Ья = 11.0F;
   public static final float ЬЭ = 1.5F;
   public static final float ЬД = 4.0F;
   public static final float Ь弟 = 14.0F;
   public static final float Ьт = 18.0F;
   public static final float Ь7 = 8.0F;
   public static final float Ьщ = 4.0F;
   public static final float ЬЖ = 10.0F;
   public static final float ЬЩ = 1.5F;
   public static final float Ьl = 100.0F;
   public static final float ЬВ = 28.0F;
   public static final float Ь9 = 0.8F;
   public static final float Ьх = 6.2F;
   public static final float ЬЫ = 0.012F;
   public static final float ЬУ = 0.018F;
   public static int accentColor = sg.UiTheme.INITIAL_ACCENT_COLOR;
   public static final int Б0 = -1;
   public static final int Бс = -4210752;
   public static final int Бу = -7566191;
   public static final int Б3 = 486539263;
   public static final int БП = 150994943;
   public static final int Бэ = 234881023;
   public static final int Б1 = 536870911;
   public static final int БО = -1;
   public static final int Бз = -15987698;
   public static final int БС = -11740828;
   public static final int БЗ = -13312;
   public static final int БЮ = -42414;
   public static final sg.LiquidGlassRenderer.Material DEFAULT_MATERIAL = new sg.LiquidGlassRenderer.Material(
      sg.UiTheme.DEFAULT_MATERIAL_TINT,
      1.0F,
      sg.UiTheme.DEFAULT_MATERIAL_SATURATION,
      sg.UiTheme.DEFAULT_MATERIAL_CEILING,
      sg.UiTheme.DEFAULT_MATERIAL_BLUR,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      sg.UiTheme.DEFAULT_MATERIAL_EDGE,
      sg.UiTheme.DEFAULT_MATERIAL_SHEEN,
      sg.UiTheme.DEFAULT_MATERIAL_SHADOW,
      sg.UiTheme.DEFAULT_MATERIAL_SHADOW_BLUR,
      sg.UiTheme.DEFAULT_MATERIAL_SHADOW_DROP,
      0.0F,
      0.0F,
      0.0F,
      0.0F
   );
   public static final sg.LiquidGlassRenderer.Material FLAT_MATERIAL = new sg.LiquidGlassRenderer.Material(
      sg.UiTheme.FLAT_MATERIAL_TINT,
      1.0F,
      1.0F,
      1.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      sg.UiTheme.FLAT_MATERIAL_EDGE,
      sg.UiTheme.FLAT_MATERIAL_SHEEN,
      sg.UiTheme.FLAT_MATERIAL_SHADOW,
      sg.UiTheme.FLAT_MATERIAL_SHADOW_BLUR,
      sg.UiTheme.FLAT_MATERIAL_SHADOW_DROP,
      0.0F,
      0.0F,
      0.0F,
      0.0F
   );
   public static final float Ь8 = 0.92F;
   private static sg.LiquidGlassRenderer.Material currentMaterial = DEFAULT_MATERIAL;
   private static float glowMultiplier = sg.UiTheme.INITIAL_GLOW_MULTIPLIER;
   public static final float Ь衣 = 1.0F;
   public static final float ЬЪ = 0.8F;
   private static sg.LiquidGlassRenderer.Material blurredMaterial = DEFAULT_MATERIAL;
   private static float cachedBlur = DEFAULT_MATERIAL.blur();
   private static final float Ьп = 0.4F;
   private static final float MAX_GLOW_MULTIPLIER = 1.5F;
   private static final float BLUR_CACHE_EPSILON = 0.001F;
   private static final int ALPHA_MULTIPLY_RGB_MASK = 16777215;
   private static final float FACTOR_MIDPOINT = 0.5F;
   private static final int FACTOR_UPPER_COLOR = -11740828;
   private static final float FACTOR_UPPER_ORIGIN = 0.5F;
   private static final int FACTOR_LOWER_COLOR = -42414;
   private static final int TINT_RGB_MASK = 16777215;
   private static final int TINT_ALPHA_MASK = -16777216;
   private static final float LUMINANCE_RED_DIVISOR = 255.0F;
   private static final float LUMINANCE_GREEN_DIVISOR = 255.0F;
   private static final float LUMINANCE_BLUE_DIVISOR = 255.0F;
   private static final float LUMINANCE_RED_WEIGHT = 0.2126F;
   private static final float LUMINANCE_GREEN_WEIGHT = 0.7152F;
   private static final float LUMINANCE_BLUE_WEIGHT = 0.0722F;
   private static final float MIN_LUMINANCE_THRESHOLD = 0.4F;
   private static final float MIN_LUMINANCE_TARGET = 0.4F;
   private static final int INITIAL_ACCENT_COLOR = -10777345;
   private static final int DEFAULT_MATERIAL_TINT = -955511794;
   private static final float DEFAULT_MATERIAL_SATURATION = 1.05F;
   private static final float DEFAULT_MATERIAL_CEILING = 0.5F;
   private static final float DEFAULT_MATERIAL_BLUR = 5.0F;
   private static final int DEFAULT_MATERIAL_EDGE = 402653183;
   private static final float DEFAULT_MATERIAL_SHEEN = 0.018F;
   private static final int DEFAULT_MATERIAL_SHADOW = 1291845632;
   private static final float DEFAULT_MATERIAL_SHADOW_BLUR = 10.0F;
   private static final float DEFAULT_MATERIAL_SHADOW_DROP = 3.0F;
   private static final int FLAT_MATERIAL_TINT = -15592939;
   private static final int FLAT_MATERIAL_EDGE = 402653183;
   private static final float FLAT_MATERIAL_SHEEN = 0.018F;
   private static final int FLAT_MATERIAL_SHADOW = 1291845632;
   private static final float FLAT_MATERIAL_SHADOW_BLUR = 10.0F;
   private static final float FLAT_MATERIAL_SHADOW_DROP = 3.0F;
   private static final float INITIAL_GLOW_MULTIPLIER = 0.65F;

   public static sg.LiquidGlassRenderer.Material material() {
      return currentMaterial;
   }

   public static int tintTowardWhite(int color, float amount) {
      return blendArgb(color, -1, amount) & TINT_RGB_MASK | color & TINT_ALPHA_MASK;
   }

   public static int blendArgb(int firstColor, int secondColor, float amount) {
      float blend = Math.max(0.0F, Math.min(1.0F, amount));
      int alpha = Math.round(
         (firstColor >>> 24) + ((secondColor >>> 24) - (firstColor >>> 24)) * blend
      );
      int red = Math.round(
         (firstColor >> 16 & 0xFF) + ((secondColor >> 16 & 0xFF) - (firstColor >> 16 & 0xFF)) * blend
      );
      int green = Math.round(
         (firstColor >> 8 & 0xFF) + ((secondColor >> 8 & 0xFF) - (firstColor >> 8 & 0xFF)) * blend
      );
      int blue = Math.round(
         (firstColor & 0xFF) + ((secondColor & 0xFF) - (firstColor & 0xFF)) * blend
      );
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   public static int factorColor(float factor) {
      float clampedFactor = Math.max(0.0F, Math.min(1.0F, factor));
      return clampedFactor > FACTOR_MIDPOINT ? blendArgb(-13312, FACTOR_UPPER_COLOR, (clampedFactor - FACTOR_UPPER_ORIGIN) * 2.0F) : blendArgb(FACTOR_LOWER_COLOR, -13312, clampedFactor * 2.0F);
   }

   private UiTheme() {
   }

   public static void setMaterial(sg.LiquidGlassRenderer.Material material) {
      currentMaterial = material == null ? DEFAULT_MATERIAL : material;
   }

   public static void setGlowMultiplier(float multiplier) {
      glowMultiplier = Math.max(0.0F, Math.min(MAX_GLOW_MULTIPLIER, multiplier));
   }

   public static float glowMultiplier() {
      return glowMultiplier;
   }

   public static int multiplyAlpha(int color, float multiplier) {
      int alpha = Math.round((color >>> 24) * Math.max(0.0F, Math.min(1.0F, multiplier)));
      return alpha << 24 | color & ALPHA_MULTIPLY_RGB_MASK;
   }

   public static sg.LiquidGlassRenderer.Material materialWithBlur(float blur) {
      if (Math.abs(blur - cachedBlur) > BLUR_CACHE_EPSILON) {
         sg.LiquidGlassRenderer.Material material = DEFAULT_MATERIAL;
         blurredMaterial = new sg.LiquidGlassRenderer.Material(
            material.tint(),
            material.shade(),
            material.saturation(),
            material.ceiling(),
            blur,
            material.specular(),
            material.innerShadow(),
            material.rim(),
            material.refract(),
            material.edge(),
            material.sheen(),
            material.shadow(),
            material.shadowBlur(),
            material.shadowDrop(),
            material.chroma(),
            material.lens(),
            material.merge(),
            material.glare()
         );
         cachedBlur = blur;
      }

      return blurredMaterial;
   }

   public static int ensureMinimumLuminance(int color) {
      float red = (color >> 16 & 0xFF) / LUMINANCE_RED_DIVISOR;
      float green = (color >> 8 & 0xFF) / LUMINANCE_GREEN_DIVISOR;
      float blue = (color & 0xFF) / LUMINANCE_BLUE_DIVISOR;
      float luminance = LUMINANCE_RED_WEIGHT * red + LUMINANCE_GREEN_WEIGHT * green + LUMINANCE_BLUE_WEIGHT * blue;
      return luminance >= MIN_LUMINANCE_THRESHOLD
         ? color
         : tintTowardWhite(color, (MIN_LUMINANCE_TARGET - luminance) / (1.0F - luminance));
   }
}
