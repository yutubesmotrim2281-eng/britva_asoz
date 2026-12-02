package sg;

public final class HudWidgetPrimitives {
   private static final float ЙЮ = 8.6F;
   private static final float ЙЛ = 5.3F;
   private static final float BACKGROUND_BLUR = 8.0F;
   private static final float MIN_CONTENT_WIDTH = 0.5F;
   private static final float MIN_CONTENT_HEIGHT = 0.5F;
   private static final float MIN_CONTENT_ALPHA = 0.004F;
   private static final float CONTENT_FILL_CORNER_RADIUS = 4.5F;
   private static final int CONTENT_FILL_COLOR = 150994943;
   private static final float CONTENT_STROKE_CORNER_RADIUS = 4.5F;
   private static final int CONTENT_STROKE_COLOR = 234881023;
   private static final float SEPARATOR_MIN_ALPHA = 0.004F;
   private static final float SEPARATOR_MIN_HEIGHT = 0.1F;
   private static final float SEPARATOR_WIDTH = 1.5F;
   private static final float SEPARATOR_RADIUS = 0.75F;
   private static final int SEPARATOR_COLOR = 486539263;
   private static final float LABEL_MIN_WIDTH = 8.6F;
   private static final float LABEL_MEASURE_FONT_SIZE = 5.3F;
   private static final float LABEL_HORIZONTAL_PADDING = 6.0F;
   private static final float LABEL_MIN_ALPHA = 0.004F;
   private static final float LABEL_BACKGROUND_HALF_HEIGHT = 4.3F;
   private static final float LABEL_BACKGROUND_HEIGHT = 8.6F;
   private static final float LABEL_BACKGROUND_RADIUS = 2.4F;
   private static final int LABEL_BACKGROUND_COLOR = 352321535;
   private static final float LABEL_OUTLINE_HALF_HEIGHT = 4.3F;
   private static final float LABEL_OUTLINE_HEIGHT = 8.6F;
   private static final float LABEL_OUTLINE_RADIUS = 2.4F;
   private static final int LABEL_OUTLINE_COLOR = 352321535;
   private static final float LABEL_TEXT_MEASURE_SIZE = 5.3F;
   private static final float LABEL_TEXT_SIZE = 5.3F;
   private static final int LABEL_TEXT_COLOR = -4210752;
   private static final float PROGRESS_MIN_WIDTH = 0.5F;
   private static final float PROGRESS_MIN_ALPHA = 0.004F;
   private static final int PROGRESS_TRACK_COLOR = 536870911;
   private static final float PROGRESS_MIN_VALUE = 0.002F;
   private static final float PROGRESS_START_COLOR_BRIGHTNESS = 0.22F;
   private static final float DOT_CORNER_RADIUS_RATIO = 0.3F;

   public static float measureLabelWidth(sg.UiRenderBackend backend, String label) {
      return Math.max(LABEL_MIN_WIDTH, backend.textWidth(label, LABEL_MEASURE_FONT_SIZE) + LABEL_HORIZONTAL_PADDING);
   }

   public static void renderProgressBar(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float progress,
      int color,
      float alpha
   ) {
      renderProgressBar(
         backend,
         x,
         y,
         width,
         height,
         progress,
         color,
         alpha,
         0.0F
      );
   }

   public static void renderSeparator(
      sg.UiRenderBackend backend,
      float x,
      float centerY,
      float height,
      float alpha
   ) {
      if (!(alpha <= SEPARATOR_MIN_ALPHA) && !(height <= SEPARATOR_MIN_HEIGHT)) {
         backend.drawRoundedRect(
            x,
            centerY - height / 2.0F,
            SEPARATOR_WIDTH,
            height,
            SEPARATOR_RADIUS,
            sg.UiTheme.multiplyAlpha(SEPARATOR_COLOR, alpha)
         );
      }
   }

   public static void renderTabularText(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float centerY,
      float fontSize,
      int color
   ) {
      sg.UiTextHelpers.renderTabularText(
         backend,
         text,
         x,
         sg.UiTextHelpers.centerToBaselineY(centerY, fontSize),
         fontSize,
         color
      );
   }

   public static void renderIcon(
      sg.UiRenderBackend backend,
      int iconCode,
      float x,
      float centerY,
      float size,
      int color
   ) {
      backend.drawIcon(
         iconCode, x, centerY - size / 2.0F, size, color
      );
   }

   public static void renderProgressBar(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float progress,
      int color,
      float alpha,
      float glowStrength
   ) {
      if (!(width <= PROGRESS_MIN_WIDTH) && !(alpha <= PROGRESS_MIN_ALPHA)) {
         float clampedProgress = Math.max(0.0F, Math.min(1.0F, progress));
         backend.drawRoundedRect(
            x,
            y,
            width,
            height,
            height / 2.0F,
            sg.UiTheme.multiplyAlpha(PROGRESS_TRACK_COLOR, alpha)
         );
         if (clampedProgress > PROGRESS_MIN_VALUE) {
            float fillWidth = Math.max(height, width * clampedProgress);
            backend.drawTwoColorRoundedRect(
               x,
               y,
               fillWidth,
               height,
               height / 2.0F,
               sg.UiTheme.multiplyAlpha(sg.UiTheme.tintTowardWhite(color, PROGRESS_START_COLOR_BRIGHTNESS), alpha),
               sg.UiTheme.multiplyAlpha(color, alpha)
            );
            if (glowStrength > 0.0F) {
               backend.drawRoundedGlow(
                  x,
                  y,
                  fillWidth,
                  height,
                  height / 2.0F,
                  color,
                  glowStrength * alpha
               );
            }
         }
      }
   }

   public static void renderLabel(
      sg.UiRenderBackend backend,
      String label,
      float rightX,
      float centerY,
      float alpha
   ) {
      if (label != null && !label.isEmpty() && !(alpha <= LABEL_MIN_ALPHA)) {
         float labelWidth = measureLabelWidth(backend, label);
         float labelX = rightX - labelWidth;
         backend.drawRoundedRect(
            labelX, centerY - LABEL_BACKGROUND_HALF_HEIGHT, labelWidth, LABEL_BACKGROUND_HEIGHT, LABEL_BACKGROUND_RADIUS, sg.UiTheme.multiplyAlpha(LABEL_BACKGROUND_COLOR, alpha)
         );
         backend.drawRoundedStroke(
            labelX,
            centerY - LABEL_OUTLINE_HALF_HEIGHT,
            labelWidth,
            LABEL_OUTLINE_HEIGHT,
            LABEL_OUTLINE_RADIUS,
            1.0F,
            sg.UiTheme.multiplyAlpha(LABEL_OUTLINE_COLOR, alpha)
         );
         float textWidth = backend.textWidth(label, LABEL_TEXT_MEASURE_SIZE);
         renderText(
            backend,
            label,
            labelX + (labelWidth - textWidth) / 2.0F,
            centerY,
            LABEL_TEXT_SIZE,
            sg.UiTheme.multiplyAlpha(LABEL_TEXT_COLOR, alpha)
         );
      }
   }

   public static void renderBackground(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height
   ) {
      backend.drawMaterialPanel(x, y, width, height, BACKGROUND_BLUR);
   }

   public static void renderContent(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float height,
      float alpha
   ) {
      if (!(width <= MIN_CONTENT_WIDTH) && !(height <= MIN_CONTENT_HEIGHT) && !(alpha <= MIN_CONTENT_ALPHA)) {
         backend.setUniformReveal(true);
         backend.drawRoundedRect(
            x,
            y,
            width,
            height,
            CONTENT_FILL_CORNER_RADIUS,
            sg.UiTheme.multiplyAlpha(CONTENT_FILL_COLOR, alpha)
         );
         backend.drawRoundedStroke(
            x,
            y,
            width,
            height,
            CONTENT_STROKE_CORNER_RADIUS,
            1.0F,
            sg.UiTheme.multiplyAlpha(CONTENT_STROKE_COLOR, alpha)
         );
         backend.setUniformReveal(false);
      }
   }

   private HudWidgetPrimitives() {
   }

   public static void renderText(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float centerY,
      float fontSize,
      int color
   ) {
      backend.drawText(
         text,
         x,
         sg.UiTextHelpers.centerToBaselineY(centerY, fontSize),
         fontSize,
         color
      );
   }

   public static void renderDot(
      sg.UiRenderBackend backend,
      float centerX,
      float centerY,
      float size,
      int color
   ) {
      backend.drawRoundedRect(
         centerX - size / 2.0F,
         centerY - size / 2.0F,
         size,
         size,
         size * DOT_CORNER_RADIUS_RATIO,
         color
      );
   }
}
