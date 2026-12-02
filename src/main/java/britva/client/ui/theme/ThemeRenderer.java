package britva.client.ui.theme;

import britva.client.api.MinecraftAccess;
import britva.client.module.impl.render.ClientStyle;
import britva.client.render.ColorUtils;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.function.Consumer;
import lombok.Generated;
import sg.UiBlurRenderer;
import sg.TranslucentPanelColorPalette;
import sg.RoundedRectBatch;
import sg.DarkPanelColorPalette;
import sg.ThemePanelRenderer;
import sg.PanelColorPalette;
import sg.ShaderGuiDrawing;

public final class ThemeRenderer implements sg.ThemePanelRenderer, MinecraftAccess {
   private final sg.PanelColorPalette darkPalette = new sg.DarkPanelColorPalette();
   private final sg.PanelColorPalette translucentPalette = new sg.TranslucentPanelColorPalette();
   private final sg.UiBlurRenderer materialRenderer = new sg.UiBlurRenderer();
   private final Animation materialStyleTransition;
   private final ThemeManager themeManager;
   private static final long MATERIAL_STYLE_DURATION_MILLIS = 360L;
   private static final float MIN_BLUR_STYLE_PROGRESS = 0.01F;
   private static final float MIN_BLUR_VISIBILITY = 0.01F;
   private static final float PERCENTAGE_ALPHA_SCALE = 255.0F;
   private static final float PERCENT_SCALE = 100.0F;
   private static final float BASE_ALPHA_SCALE = 255.0F;
   private static final long PALETTE_CYCLE_MILLIS = 2000L;
   private static final float DEFAULT_PANEL_RADIUS = 8.0F;
   private static final float SECONDARY_ALPHA_SCALE = 255.0F;
   private static final float SECONDARY_PANEL_RADIUS = 8.0F;
   private static final float INTERACTIVE_ALPHA_SCALE = 255.0F;
   private static final float INTERACTIVE_FILL_RADIUS = 5.0F;
   private static final float INTERACTIVE_OUTLINE_RADIUS = 5.0F;
   private static final float INTERACTIVE_OUTLINE_THICKNESS = 0.5F;
   private static final float PANEL_ALPHA_SCALE = 255.0F;
   private static final float PANEL_OUTLINE_THICKNESS = 0.5F;
   private static final float MIN_MATERIAL_TINT_PROGRESS = 0.01F;
   private static final float MATERIAL_TINT_ALPHA_SCALE = 255.0F;
   private static final float MIN_BATCH_MATERIAL_PROGRESS = 0.01F;
   private static final float MATERIAL_PANEL_ALPHA_SCALE = 255.0F;
   private static final float MIN_PANEL_MATERIAL_PROGRESS = 0.01F;
   private static final float FIRST_ALPHA_NORMALIZER = 255.0F;
   private static final float SECOND_ALPHA_NORMALIZER = 255.0F;
   private static final float MIN_BLEND_ALPHA = 0.001F;
   private static final float BLEND_ALPHA_SCALE = 255.0F;

   public int panelOutline(int alphaByte) {
      return this.blendStyle(this.darkPalette.panelOutline(alphaByte), this.translucentPalette.panelOutline(alphaByte));
   }

   public int white(int alphaByte) {
      return ColorUtils.argb(255, 255, 255, alphaByte);
   }

   public int accentRed() {
      return ColorUtils.red(this.accentColor());
   }

   public int hoverSurface(int alphaByte) {
      return this.blendStyle(this.darkPalette.hoverSurface(alphaByte), this.translucentPalette.hoverSurface(alphaByte));
   }

   @Generated
   public ThemeManager themeManager() {
      return this.themeManager;
   }

   public int accentColor(int alphaByte) {
      return ColorUtils.withAlpha(ColorUtils.getThemeColor(), alphaByte);
   }

   public int blendStyle(int darkColor, int translucentColor) {
      return this.blendPremultiplied(darkColor, translucentColor, this.materialStyleTransition.getValue());
   }

   public float materialStyleProgress() {
      return this.materialStyleTransition.getValue();
   }

   public ThemeRenderer() {
      this.materialStyleTransition = new Animation(Easing.CUBIC_OUT, MATERIAL_STYLE_DURATION_MILLIS);
      this.themeManager = ThemeManager.getInstance();
   }

   @Override
   public void drawInteractivePanel(
      float x,
      float y,
      float width,
      float height,
      float hoverProgress,
      float alpha
   ) {
      int alphaByte = Math.round(INTERACTIVE_ALPHA_SCALE * alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         INTERACTIVE_FILL_RADIUS,
         this.blendStyle(this.darkPalette.interactiveFill(hoverProgress, alphaByte), this.translucentPalette.interactiveFill(hoverProgress, alphaByte))
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         INTERACTIVE_OUTLINE_RADIUS,
         this.blendStyle(this.darkPalette.interactiveOutline(hoverProgress, alphaByte), this.translucentPalette.interactiveOutline(hoverProgress, alphaByte)),
         INTERACTIVE_OUTLINE_THICKNESS
      );
   }

   public int paletteColor(int index, int alphaByte) {
      return ColorUtils.withAlpha(this.themeManager.getColor(index), alphaByte);
   }

   private int blendPremultiplied(int firstColor, int secondColor, float progress) {
      float firstAlpha = ColorUtils.alpha(firstColor) / FIRST_ALPHA_NORMALIZER;
      float secondAlpha = ColorUtils.alpha(secondColor) / SECOND_ALPHA_NORMALIZER;
      float alpha = firstAlpha + (secondAlpha - firstAlpha) * progress;
      if (alpha <= MIN_BLEND_ALPHA) {
         return 0;
      }

      int red = Math.round(
         (
               ColorUtils.red(firstColor) * firstAlpha
                  + (ColorUtils.red(secondColor) * secondAlpha - ColorUtils.red(firstColor) * firstAlpha)
                     * progress
            )
            / alpha
      );
      int green = Math.round(
         (
               ColorUtils.green(firstColor) * firstAlpha
                  + (
                        ColorUtils.green(secondColor) * secondAlpha
                           - ColorUtils.green(firstColor) * firstAlpha
                     )
                     * progress
            )
            / alpha
      );
      int blue = Math.round(
         (
               ColorUtils.blue(firstColor) * firstAlpha
                  + (
                        ColorUtils.blue(secondColor) * secondAlpha
                           - ColorUtils.blue(firstColor) * firstAlpha
                     )
                     * progress
            )
            / alpha
      );
      return ColorUtils.argb(red, green, blue, Math.round(alpha * BLEND_ALPHA_SCALE));
   }

   public void renderMaterialRectangles(float radius, Consumer<sg.RoundedRectBatch.Rects> rectangles) {
      if (!(this.materialStyleTransition.getValue() <= MIN_BATCH_MATERIAL_PROGRESS)) {
         this.materialRenderer.drawRoundedRectangles(radius, rectangles);
      }
   }

   @Override
   public void drawSecondaryPanel(
      float x, float y, float width, float height, float alpha
   ) {
      int alphaByte = Math.round(SECONDARY_ALPHA_SCALE * alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         SECONDARY_PANEL_RADIUS,
         this.secondarySurface(alphaByte)
      );
   }

   @Generated
   public sg.UiBlurRenderer materialRenderer() {
      return this.materialRenderer;
   }

   public int secondarySurface(int alphaByte) {
      return this.blendStyle(this.darkPalette.secondarySurface(alphaByte), this.translucentPalette.secondarySurface(alphaByte));
   }

   public int materialTint(float alpha) {
      float styleProgress = this.materialStyleTransition.getValue();
      return styleProgress <= MIN_MATERIAL_TINT_PROGRESS ? 0 : ColorUtils.argb(25, 25, 25, Math.round(MATERIAL_TINT_ALPHA_SCALE * alpha * styleProgress));
   }

   public void updateMaterialStyle(float visibility) {
      boolean materialStyle = ClientStyle.isGuiBlurEnabled();
      this.materialStyleTransition.animateTo(materialStyle ? 1.0F : 0.0F);
      float styleProgress = this.materialStyleTransition.getValue();
      if (!(styleProgress <= MIN_BLUR_STYLE_PROGRESS) && !(visibility <= MIN_BLUR_VISIBILITY)) {
         this.materialRenderer.requestBlurIfVisible(visibility * styleProgress);
      }
   }

   public int panelFill(int alphaByte) {
      return this.blendStyle(this.darkPalette.panelFill(alphaByte), this.translucentPalette.panelFill(alphaByte));
   }

   @Generated
   public sg.PanelColorPalette darkPalette() {
      return this.darkPalette;
   }

   @Generated
   public Animation materialStyleTransition() {
      return this.materialStyleTransition;
   }

   @Override
   public void drawPanel(
      float x, float y, float width, float height, float alpha
   ) {
      this.drawPanel(x, y, width, height, DEFAULT_PANEL_RADIUS, alpha);
   }

   public int controlSurface(int alphaByte) {
      return this.blendStyle(this.darkPalette.controlSurface(alphaByte), this.translucentPalette.controlSurface(alphaByte));
   }

   @Generated
   public sg.PanelColorPalette translucentPalette() {
      return this.translucentPalette;
   }

   public int accentGreen() {
      return ColorUtils.green(this.accentColor());
   }

   public int animatedPaletteColor(int alphaByte) {
      return ColorUtils.withAlpha(this.cyclePaletteColor(), alphaByte);
   }

   public int accentColor() {
      return ColorUtils.withAlpha(ColorUtils.getThemeColor(), 255);
   }

   public int baseSurface(int alphaByte) {
      return this.blendStyle(this.darkPalette.baseSurface(alphaByte), this.translucentPalette.baseSurface(alphaByte));
   }

   public ThemeManager.Palette selectedPalette() {
      return this.themeManager.getSelected();
   }

   public ThemeManager getThemeManager() {
      return this.themeManager;
   }

   public int animatedPaletteColor() {
      return this.cyclePaletteColor();
   }

   public int accentBlue() {
      return ColorUtils.blue(this.accentColor());
   }

   public int blendPercentageAlpha(int firstColor, int secondColor, float percentage, int alphaByte) {
      int secondAlpha = Math.round(PERCENTAGE_ALPHA_SCALE * percentage / PERCENT_SCALE * alphaByte / BASE_ALPHA_SCALE);
      return this.blendStyle(
         ColorUtils.withAlpha(firstColor, alphaByte), ColorUtils.withAlpha(secondColor, secondAlpha)
      );
   }

   public int animatedPaletteAlpha() {
      return ColorUtils.alpha(this.cyclePaletteColor());
   }

   public int subduedTextColor(int alphaByte) {
      return ColorUtils.argb(163, 163, 163, alphaByte);
   }

   public int highlightSurface(int alphaByte) {
      return this.blendStyle(this.darkPalette.highlightSurface(alphaByte), this.translucentPalette.highlightSurface(alphaByte));
   }

   private int cyclePaletteColor() {
      int[] colors = this.themeManager.getColors();
      if (colors.length == 0) {
         return ColorUtils.argb(255, 255, 255, 255);
      }

      if (colors.length == 1) {
         return ColorUtils.withAlpha(colors[0], 255);
      }

      long cycleMillis = PALETTE_CYCLE_MILLIS;
      float phase = (float)(System.currentTimeMillis() % (cycleMillis * colors.length))
         / (float)cycleMillis;
      int index = (int)phase;
      int nextIndex = (index + 1) % colors.length;
      return ColorUtils.withAlpha(
         ColorUtils.lerp(
            colors[index],
            colors[nextIndex],
            phase - index
         ),
         255
      );
   }

   public void drawPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      int alphaByte = Math.round(PANEL_ALPHA_SCALE * alpha);
      this.drawMaterialPanel(x, y, width, height, radius, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         radius,
         this.panelFill(alphaByte)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         radius,
         this.panelOutline(alphaByte),
         PANEL_OUTLINE_THICKNESS
      );
   }

   public int blendColorsPremultiplied(int firstColor, int secondColor, float progress) {
      return this.blendPremultiplied(firstColor, secondColor, progress);
   }

   public void drawMaterialPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      int alphaByte = Math.round(MATERIAL_PANEL_ALPHA_SCALE * alpha);
      if (this.materialStyleTransition.getValue() > MIN_PANEL_MATERIAL_PROGRESS) {
         this.materialRenderer
            .drawRoundedBlur(
               x,
               y,
               width,
               height,
               radius,
               radius,
               radius,
               radius,
               ColorUtils.argb(25, 25, 25, Math.round(alphaByte * this.materialStyleTransition.getValue())),
               1.0F
            );
      }
   }
}
