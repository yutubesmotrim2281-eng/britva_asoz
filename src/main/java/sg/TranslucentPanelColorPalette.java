package sg;

import britva.client.render.ColorUtils;

public final class TranslucentPanelColorPalette implements sg.PanelColorPalette {
   private static final int PANEL_FILL_RGB = 789516;
   private static final float PANEL_FILL_PERCENTAGE = 72.0F;
   private static final int SECONDARY_SURFACE_RGB = 16777215;
   private static final int BASE_SURFACE_RGB = 16777215;
   private static final int PANEL_OUTLINE_RGB = 16777215;
   private static final int INTERACTIVE_FILL_RGB = 16777215;
   private static final int INTERACTIVE_OUTLINE_RGB = 16777215;
   private static final int CONTROL_SURFACE_RGB = 16777215;
   private static final int HOVER_SURFACE_RGB = 16777215;
   private static final int HIGHLIGHT_SURFACE_RGB = 16777215;
   private static final float HIGHLIGHT_SURFACE_PERCENTAGE = 3.0F;
   private static final float PERCENTAGE_ALPHA_SCALE = 255.0F;
   private static final float PERCENTAGE_DIVISOR = 100.0F;
   private static final float INPUT_ALPHA_DIVISOR = 255.0F;

   @Override
   public int interactiveFill(float progress, int alpha) {
      return this.percentageAlphaColor(INTERACTIVE_FILL_RGB, 1.0F + progress, alpha);
   }

   @Override
   public int secondarySurface(int alpha) {
      return this.percentageAlphaColor(SECONDARY_SURFACE_RGB, 2.0F, alpha);
   }

   @Override
   public int hoverSurface(int alpha) {
      return this.percentageAlphaColor(HOVER_SURFACE_RGB, 2.0F, alpha);
   }

   @Override
   public int controlSurface(int alpha) {
      return this.percentageAlphaColor(CONTROL_SURFACE_RGB, 2.0F, alpha);
   }

   @Override
   public int panelFill(int alpha) {
      return this.percentageAlphaColor(PANEL_FILL_RGB, PANEL_FILL_PERCENTAGE, alpha);
   }

   @Override
   public int baseSurface(int alpha) {
      return this.percentageAlphaColor(BASE_SURFACE_RGB, 1.0F, alpha);
   }

   @Override
   public int interactiveOutline(float unusedProgress, int alpha) {
      return this.percentageAlphaColor(INTERACTIVE_OUTLINE_RGB, 2.0F, alpha);
   }

   @Override
   public int panelOutline(int alpha) {
      return this.percentageAlphaColor(PANEL_OUTLINE_RGB, 2.0F, alpha);
   }

   private int percentageAlphaColor(int color, float percentage, int alpha) {
      int effectiveAlpha = Math.round(PERCENTAGE_ALPHA_SCALE * percentage / PERCENTAGE_DIVISOR * alpha / INPUT_ALPHA_DIVISOR);
      return ColorUtils.argb(
         ColorUtils.red(color), ColorUtils.green(color), ColorUtils.blue(color), effectiveAlpha
      );
   }

   @Override
   public int highlightSurface(int alpha) {
      return this.percentageAlphaColor(HIGHLIGHT_SURFACE_RGB, HIGHLIGHT_SURFACE_PERCENTAGE, alpha);
   }
}
