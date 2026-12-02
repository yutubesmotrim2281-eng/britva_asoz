package sg;

import britva.client.render.ColorUtils;
import net.minecraft.util.Mth;

final class ThemeColorPicker {
   private final float ч9 = 8.0F;
   private final float чх = 8.0F;
   private final float чЫ = 8.0F;
   private final float чУ = 8.0F;
   private float scale;
   private static final float Бб必 = 8.0F;
   private static final float Бб0 = 8.0F;
   private static final float Ббс = 8.0F;
   private static final float Ббу = 8.0F;
   private static final float RENDER_BAR_HEIGHT = 4.0F;
   private static final float PANEL_RADIUS = 6.0F;
   private static final float PANEL_ALPHA_SCALE = 255.0F;
   private static final float PALETTE_RADIUS = 4.0F;
   private static final float MARKER_MIN_X_INSET = 3.0F;
   private static final float MARKER_MAX_X_INSET = 3.0F;
   private static final float MARKER_MIN_Y_INSET = 3.0F;
   private static final float MARKER_MAX_Y_INSET = 3.0F;
   private static final float COLOR_ALPHA_SCALE = 255.0F;
   private static final float HIT_BAR_HEIGHT = 4.0F;
   private static final float PANEL_WIDTH = 90.0F;
   private static final float PANEL_HEIGHT = 80.0F;
   private static final float PALETTE_X_INSET = 8.0F;
   private static final float PALETTE_Y_INSET = 8.0F;
   private static final float PALETTE_WIDTH_PADDING = 16.0F;
   private static final float PALETTE_HEIGHT_PADDING = 14.0F;
   private static final float BAR_X_INSET = 8.0F;
   private static final float BAR_WIDTH_PADDING = 16.0F;
   private static final float HUE_BAR_HEIGHT = 4.0F;
   private static final float HUE_BOTTOM_INSET = 8.0F;
   private static final float ALPHA_BAR_HEIGHT = 4.0F;
   private static final float ALPHA_BOTTOM_INSET = 8.0F;
   private static final float OUTER_MARKER_X_OFFSET = 3.0F;
   private static final float OUTER_MARKER_Y_OFFSET = 3.0F;
   private static final float OUTER_MARKER_WIDTH = 6.0F;
   private static final float OUTER_MARKER_HEIGHT = 6.0F;
   private static final float OUTER_MARKER_RADIUS = 3.0F;
   private static final float INNER_MARKER_WIDTH = 4.0F;
   private static final float INNER_MARKER_HEIGHT = 4.0F;

   float paletteWidth() {
      return this.width() - PALETTE_WIDTH_PADDING * this.scale;
   }

   ThemeColorPicker() {
      this.scale = 1.0F;
   }

   float paletteY(float panelY) {
      return panelY + PALETTE_Y_INSET * this.scale;
   }

   float paletteX(float panelX) {
      return panelX + PALETTE_X_INSET * this.scale;
   }

   float width() {
      return PANEL_WIDTH * this.scale;
   }

   boolean contains(
      float panelX, float panelY, float mouseX, float mouseY
   ) {
      return this.pointInRect(mouseX, mouseY, panelX, panelY, this.width(), this.height());
   }

   void setScale(float scale) {
      this.scale = scale;
   }

   private float hueBarY(float panelY) {
      float barHeight = HUE_BAR_HEIGHT * this.scale;
      return panelY + this.height() - HUE_BOTTOM_INSET * this.scale - barHeight * 2.0F - 2.0F * this.scale;
   }

   private void drawIndicator(
      float centerX,
      float centerY,
      int color,
      int alpha,
      sg.ClickGuiLayout layout
   ) {
      sg.ShaderGuiDrawing.Rounded.draw(
         centerX - OUTER_MARKER_X_OFFSET * this.scale,
         centerY - OUTER_MARKER_Y_OFFSET * this.scale,
         OUTER_MARKER_WIDTH * this.scale,
         OUTER_MARKER_HEIGHT * this.scale,
         OUTER_MARKER_RADIUS * this.scale,
         layout.white(alpha)
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         centerX - 2.0F * this.scale,
         centerY - 2.0F * this.scale,
         INNER_MARKER_WIDTH * this.scale,
         INNER_MARKER_HEIGHT * this.scale,
         2.0F * this.scale,
         ColorUtils.withAlpha(color, alpha)
      );
   }

   float barX(float panelX) {
      return panelX + BAR_X_INSET * this.scale;
   }

   void render(
      float panelX,
      float panelY,
      int color,
      float[] hsv,
      int alpha,
      sg.ClickGuiLayout layout
   ) {
      float barHeight = RENDER_BAR_HEIGHT * this.scale;
      layout.getTheme().drawPanel(panelX, panelY, this.width(), this.height(), PANEL_RADIUS * this.scale, alpha / PANEL_ALPHA_SCALE);
      sg.ShaderGuiDrawing.Picker.draw(
         this.paletteX(panelX),
         this.paletteY(panelY),
         this.paletteWidth(),
         this.paletteHeight(),
         PALETTE_RADIUS * this.scale,
         color,
         0,
         hsv[0],
         alpha
      );
      this.drawIndicator(
         Mth.clamp(
            this.paletteX(panelX) + hsv[1] * this.paletteWidth(),
            this.paletteX(panelX) + MARKER_MIN_X_INSET * this.scale,
            this.paletteX(panelX) + this.paletteWidth() - MARKER_MAX_X_INSET * this.scale
         ),
         Mth.clamp(
            this.paletteY(panelY) + (1.0F - hsv[2]) * this.paletteHeight(),
            this.paletteY(panelY) + MARKER_MIN_Y_INSET * this.scale,
            this.paletteY(panelY) + this.paletteHeight() - MARKER_MAX_Y_INSET * this.scale
         ),
         color,
         alpha,
         layout
      );
      sg.ShaderGuiDrawing.Picker.draw(
         this.barX(panelX),
         this.hueBarY(panelY),
         this.barWidth(),
         barHeight,
         2.0F * this.scale,
         color,
         1,
         hsv[0],
         alpha
      );
      this.drawIndicator(
         this.barX(panelX) + hsv[0] * this.barWidth(),
         this.hueBarY(panelY) + barHeight / 2.0F,
         color,
         alpha,
         layout
      );
      sg.ShaderGuiDrawing.Picker.draw(
         this.barX(panelX),
         this.alphaBarY(panelY),
         this.barWidth(),
         barHeight,
         2.0F * this.scale,
         color,
         2,
         hsv[0],
         alpha
      );
      this.drawIndicator(
         this.barX(panelX) + ColorUtils.alpha(color) / COLOR_ALPHA_SCALE * this.barWidth(),
         this.alphaBarY(panelY) + barHeight / 2.0F,
         ColorUtils.withAlpha(color, 255),
         alpha,
         layout
      );
   }

   float height() {
      return PANEL_HEIGHT * this.scale;
   }

   private boolean pointInRect(
      float pointX,
      float pointY,
      float x,
      float y,
      float width,
      float height
   ) {
      return pointX >= x
         && pointX <= x + width
         && pointY >= y
         && pointY <= y + height;
   }

   sg.ThemeColorPicker.Part partAt(float panelX, float panelY, float mouseX, float mouseY) {
      if (this.pointInRect(
         mouseX, mouseY, this.paletteX(panelX), this.paletteY(panelY), this.paletteWidth(), this.paletteHeight()
      )) {
         return sg.ThemeColorPicker.Part.PALETTE;
      } else {
         float barHeight = HIT_BAR_HEIGHT * this.scale;
         if (this.pointInRect(
            mouseX,
            mouseY,
            this.barX(panelX),
            this.hueBarY(panelY),
            this.barWidth(),
            barHeight
         )) {
            return sg.ThemeColorPicker.Part.HUE;
         } else {
            return this.pointInRect(
                  mouseX,
                  mouseY,
                  this.barX(panelX),
                  this.alphaBarY(panelY),
                  this.barWidth(),
                  barHeight
               )
               ? sg.ThemeColorPicker.Part.ALPHA
               : sg.ThemeColorPicker.Part.NONE;
         }
      }
   }

   private float alphaBarY(float panelY) {
      float barHeight = ALPHA_BAR_HEIGHT * this.scale;
      return panelY + this.height() - ALPHA_BOTTOM_INSET * this.scale - barHeight;
   }

   float barWidth() {
      return this.width() - BAR_WIDTH_PADDING * this.scale;
   }

   float paletteHeight() {
      return this.hueBarY(0.0F) - PALETTE_HEIGHT_PADDING * this.scale;
   }

   enum Part {
      NONE,
      PALETTE,
      HUE,
      ALPHA;
   }
}
