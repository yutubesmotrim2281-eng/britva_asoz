package sg;

public final class CoordinatesHudRenderer {
   public static final float HEIGHT = 28.0F;
   private static final float 西у = 7.4F;
   private static final float 西3 = 6.0F;
   private static final float 西П = 5.0F;
   private final sg.SpringFloatAnimation coordinatesWidth = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private final sg.AnimatedTabularText animatedX = sg.AnimatedTabularText.withoutGlyphTransitions();
   private final sg.AnimatedTabularText animatedY = sg.AnimatedTabularText.withoutGlyphTransitions();
   private final sg.AnimatedTabularText animatedZ = sg.AnimatedTabularText.withoutGlyphTransitions();
   private final sg.AnimatedTabularText animatedSpeed = sg.AnimatedTabularText.withoutGlyphTransitions();
   private final sg.SpringFloatAnimation speedVisibility = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
   private final sg.SpringFloatAnimation speedWidth = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private String cachedSpeed = "";
   private String cachedSpeedUnit = "";
   private static final float SPEED_FONT_SIZE = 6.2F;
   private static final float COORDINATES_BASE_WIDTH = 31.4F;
   private static final String MEASURE_X_LABEL = "x";
   private static final float MEASURE_X_GAP = 5.0F;
   private static final String MEASURE_Y_LABEL = "y";
   private static final float MEASURE_Y_GAP = 5.0F;
   private static final String MEASURE_Z_LABEL = "z";
   private static final float SPEED_ICON_RESERVED_WIDTH = 7.4F;
   private static final float SPEED_ICON_GAP = 3.0F;
   private static final float SPEED_UNIT_GAP = 1.5F;
   private static final float RENDER_HEIGHT = 28.0F;
   private static final float CONTENT_INSET_X = 4.0F;
   private static final float CONTENT_INSET_Y = 4.0F;
   private static final float CONTENT_HORIZONTAL_INSET = 8.0F;
   private static final float CONTENT_HEIGHT = 20.0F;
   private static final float TEXT_CENTER_Y_OFFSET = 14.0F;
   private static final float ICON_INSET_X = 4.0F;
   private static final float ICON_EXTRA_OFFSET_X = 6.0F;
   private static final float COORDINATES_ICON_SIZE = 7.4F;
   private static final float COORDINATES_ICON_RESERVED_WIDTH = 11.4F;
   private static final String RENDER_X_LABEL = "x";
   private static final float RENDER_X_GAP = 5.0F;
   private static final String RENDER_Y_LABEL = "y";
   private static final float RENDER_Y_GAP = 5.0F;
   private static final String RENDER_Z_LABEL = "z";
   private static final float SPEED_FADE_START = 0.3F;
   private static final float SPEED_FADE_RANGE = 0.7F;
   private static final float SPEED_FADE_VISIBLE_THRESHOLD = 0.004F;
   private static final float SPEED_CLIP_THRESHOLD = 0.999F;
   private static final float SPEED_CLIP_INSET_Y = 4.0F;
   private static final float SPEED_CLIP_HEIGHT = 20.0F;
   private static final float SPEED_ICON_SIZE = 7.4F;
   private static final float SPEED_ICON_ADVANCE = 10.4F;
   private static final float SPEED_TEXT_UNIT_GAP = 1.5F;
   private static final int SPEED_UNIT_COLOR = -4210752;
   private static final float SMOOTHSTEP_CUBIC_FACTOR = 3.0F;
   private static final float SEPARATOR_RESERVED_WIDTH = 9.5F;
   private static final float SEPARATOR_X_OFFSET = 4.0F;
   private static final float SEPARATOR_HEIGHT = 6.0F;
   private static final float MEASURE_LABEL_FONT_SIZE = 6.2F;
   private static final float MEASURE_LABEL_VALUE_GAP = 1.5F;
   private static final float MEASURE_VALUE_FONT_SIZE = 6.2F;
   private static final float RENDER_LABEL_FONT_SIZE = 6.2F;
   private static final int COORDINATE_LABEL_COLOR = -7566191;
   private static final float RENDER_LABEL_MEASURE_FONT_SIZE = 6.2F;
   private static final float RENDER_LABEL_VALUE_GAP = 1.5F;
   private static final float VALUE_CENTER_FONT_SIZE = 6.2F;
   private static final float RENDER_VALUE_FONT_SIZE = 6.2F;
   private static final float ANIMATED_VALUE_MEASURE_FONT_SIZE = 6.2F;

   private static float smoothstep(float progress) {
      float clampedProgress = clampUnit(progress);
      return clampedProgress * clampedProgress * (SMOOTHSTEP_CUBIC_FACTOR - 2.0F * clampedProgress);
   }

   private static float clampUnit(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static float renderSeparator(sg.UiRenderBackend backend, float x, float centerY) {
      sg.HudWidgetPrimitives.renderSeparator(backend, x + SEPARATOR_X_OFFSET, centerY, SEPARATOR_HEIGHT, 1.0F);
      return x + separatorReservedWidth();
   }

   private static float measureCoordinate(sg.UiRenderBackend backend, String label, String value) {
      return backend.textWidth(label, MEASURE_LABEL_FONT_SIZE) + MEASURE_LABEL_VALUE_GAP + sg.AnimatedTabularText.measureText(backend, value, MEASURE_VALUE_FONT_SIZE);
   }

   private static float renderCoordinate(
      sg.UiRenderBackend backend,
      sg.AnimatedTabularText animatedValue,
      String label,
      String value,
      float x,
      float centerY
   ) {
      sg.HudWidgetPrimitives.renderText(backend, label, x, centerY, RENDER_LABEL_FONT_SIZE, COORDINATE_LABEL_COLOR);
      float valueX = x + backend.textWidth(label, RENDER_LABEL_MEASURE_FONT_SIZE) + RENDER_LABEL_VALUE_GAP;
      animatedValue.render(
         backend, value, valueX, sg.UiTextHelpers.centerToBaselineY(centerY, VALUE_CENTER_FONT_SIZE), RENDER_VALUE_FONT_SIZE, -1, 0
      );
      return valueX + animatedValue.measureAnimatedWidth(backend, value, ANIMATED_VALUE_MEASURE_FONT_SIZE);
   }

   private static float separatorReservedWidth() {
      return SEPARATOR_RESERVED_WIDTH;
   }

   public float render(
      sg.UiRenderBackend backend, float x, float y, sg.CoordinatesHudRenderer.Data data
   ) {
      float speedFontSize = SPEED_FONT_SIZE;
      if (!data.speed().isEmpty()) {
         this.cachedSpeed = data.speed();
         this.cachedSpeedUnit = data.unit();
      }

      float speedVisibility = clampUnit(this.speedVisibility.update(data.speed().isEmpty() ? 0.0F : 1.0F));
      float coordinatesWidth = this.coordinatesWidth
         .update(
            COORDINATES_BASE_WIDTH
               + measureCoordinate(backend, MEASURE_X_LABEL, data.x())
               + MEASURE_X_GAP
               + measureCoordinate(backend, MEASURE_Y_LABEL, data.y())
               + MEASURE_Y_GAP
               + measureCoordinate(backend, MEASURE_Z_LABEL, data.z())
         );
      float speedWidth = this.speedWidth
         .update(
            separatorReservedWidth()
               + SPEED_ICON_RESERVED_WIDTH
               + SPEED_ICON_GAP
               + sg.AnimatedTabularText.measureText(backend, this.cachedSpeed, speedFontSize)
               + SPEED_UNIT_GAP
               + backend.textWidth(this.cachedSpeedUnit, speedFontSize)
         );
      float totalWidth = coordinatesWidth + speedWidth * speedVisibility;
      sg.HudWidgetPrimitives.renderBackground(backend, x, y, totalWidth, RENDER_HEIGHT);
      sg.HudWidgetPrimitives.renderContent(backend, x + CONTENT_INSET_X, y + CONTENT_INSET_Y, totalWidth - CONTENT_HORIZONTAL_INSET, CONTENT_HEIGHT, 1.0F);
      float textCenterY = y + TEXT_CENTER_Y_OFFSET;
      float cursorX = x + ICON_INSET_X + ICON_EXTRA_OFFSET_X;
      sg.HudWidgetPrimitives.renderIcon(backend, 104, cursorX, textCenterY, COORDINATES_ICON_SIZE, sg.UiTheme.accentColor);
      cursorX += COORDINATES_ICON_RESERVED_WIDTH;
      cursorX = renderCoordinate(
            backend, this.animatedX, RENDER_X_LABEL, data.x(), cursorX, textCenterY
         )
         + RENDER_X_GAP;
      cursorX = renderCoordinate(
            backend, this.animatedY, RENDER_Y_LABEL, data.y(), cursorX, textCenterY
         )
         + RENDER_Y_GAP;
      cursorX = renderCoordinate(
         backend, this.animatedZ, RENDER_Z_LABEL, data.z(), cursorX, textCenterY
      );
      float speedAlpha = smoothstep((speedVisibility - SPEED_FADE_START) / SPEED_FADE_RANGE);
      if (speedAlpha > SPEED_FADE_VISIBLE_THRESHOLD) {
         boolean clipSpeed = speedVisibility < SPEED_CLIP_THRESHOLD;
         if (clipSpeed) {
            backend.setClip(
               cursorX, y + SPEED_CLIP_INSET_Y, speedWidth * speedVisibility, SPEED_CLIP_HEIGHT, 0.0F
            );
         }

         float previousAlpha = backend.alpha();
         backend.setAlpha(previousAlpha * speedAlpha);
         float speedX = renderSeparator(backend, cursorX, textCenterY);
         sg.HudWidgetPrimitives.renderIcon(backend, 108, speedX, textCenterY, SPEED_ICON_SIZE, sg.UiTheme.accentColor);
         speedX += SPEED_ICON_ADVANCE;
         this.animatedSpeed
            .render(
               backend,
               this.cachedSpeed,
               speedX,
               sg.UiTextHelpers.centerToBaselineY(textCenterY, speedFontSize),
               speedFontSize,
               -1,
               0
            );
         speedX += this.animatedSpeed.measureAnimatedWidth(backend, this.cachedSpeed, speedFontSize) + SPEED_TEXT_UNIT_GAP;
         sg.HudWidgetPrimitives.renderText(backend, this.cachedSpeedUnit, speedX, textCenterY, speedFontSize, SPEED_UNIT_COLOR);
         backend.setAlpha(previousAlpha);
         if (clipSpeed) {
            backend.clearClip();
         }
      }

      return totalWidth;
   }

   public record Data(String x, String y, String z, String speed, String unit) {
   }
}
