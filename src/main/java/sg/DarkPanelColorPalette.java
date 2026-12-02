package sg;

import britva.client.render.ColorUtils;

public final class DarkPanelColorPalette implements sg.PanelColorPalette {
   @Override
   public int baseSurface(int alpha) {
      return ColorUtils.argb(15, 15, 15, alpha);
   }

   @Override
   public int interactiveOutline(float progress, int alpha) {
      return ColorUtils.lerp(ColorUtils.argb(17, 17, 17, alpha), ColorUtils.argb(23, 23, 23, alpha), progress);
   }

   @Override
   public int highlightSurface(int alpha) {
      return ColorUtils.argb(33, 33, 33, alpha);
   }

   @Override
   public int hoverSurface(int alpha) {
      return ColorUtils.argb(28, 28, 28, alpha);
   }

   @Override
   public int controlSurface(int alpha) {
      return ColorUtils.argb(23, 23, 23, alpha);
   }

   @Override
   public int secondarySurface(int alpha) {
      return ColorUtils.argb(18, 18, 18, alpha);
   }

   @Override
   public int panelFill(int alpha) {
      return ColorUtils.argb(12, 12, 12, alpha);
   }

   @Override
   public int interactiveFill(float progress, int alpha) {
      return ColorUtils.lerp(ColorUtils.argb(15, 15, 15, alpha), ColorUtils.argb(18, 18, 18, alpha), progress);
   }

   @Override
   public int panelOutline(int alpha) {
      return ColorUtils.argb(23, 23, 23, alpha);
   }
}
