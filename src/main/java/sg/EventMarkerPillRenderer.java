package sg;

public final class EventMarkerPillRenderer {
   public static final float й0 = 28.0F;
   private static final float йс = 20.0F;
   private static final float йу = 6.0F;
   private static final float й3 = 6.0F;
   private static final String string4 = "Отменить метку";
   private final sg.SpringFloatAnimation widthSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
   private final sg.SpringFloatAnimation cancelPromptSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
   private final sg.AnimatedTabularText timeDigits = new sg.AnimatedTabularText();
   private final sg.SpringFloatAnimation countdownPulseSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
   private final sg.SpringFloatAnimation urgencyColorSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
   private String previousTime;
   private long lastTimeUpdateMillis;
   private final sg.AnimatedTabularText distanceDigits;
   private float renderedWidth;
   private static final long INITIAL_TIME_UPDATE_MILLIS = -4611686018427387904L;
   private static final float MEASURE_TEXT_SIZE = 6.2F;
   private static final float MEASURE_TIME_GAP = 6.0F;
   private static final float MEASURE_DISTANCE_GAP = 6.0F;
   private static final String MEASURE_CANCEL_LABEL = "Отменить метку";
   private static final float MEASURE_CANCEL_ICON_GAP = 5.0F;
   private static final float MEASURE_CANCEL_ICON_WIDTH = 6.0F;
   private static final float CONTENT_WIDTH_PADDING = 12.0F;
   private static final float PILL_FIXED_WIDTH = 32.0F;
   private static final float PILL_HALF_HEIGHT = 14.0F;
   private static final float PILL_HEIGHT = 28.0F;
   private static final float ICON_BOX_X_INSET = 4.0F;
   private static final float ICON_BOX_Y_INSET = 4.0F;
   private static final float ICON_BOX_WIDTH = 20.0F;
   private static final float ICON_BOX_HEIGHT = 20.0F;
   private static final float ICON_BOX_RADIUS = 4.5F;
   private static final float GLYPH_BOX_X_INSET = 4.0F;
   private static final float GLYPH_X_OFFSET = 4.0F;
   private static final float GLYPH_BOX_Y_INSET = 4.0F;
   private static final float GLYPH_Y_OFFSET = 4.0F;
   private static final float GLYPH_SIZE = 12.0F;
   private static final int GLYPH_COLOR = -15987698;
   private static final float CONTENT_ICON_WIDTH = 8.0F;
   private static final float CONTENT_X_PADDING = 20.0F;
   private static final float CONTENT_Y_INSET = 4.0F;
   private static final float CONTENT_RIGHT_INSET = 12.0F;
   private static final float CONTENT_FIXED_WIDTH = 20.0F;
   private static final float CONTENT_HEIGHT = 20.0F;
   private static final float CONTENT_CLIP_HEIGHT = 20.0F;
   private static final float CONTENT_CENTER_Y_OFFSET = 10.0F;
   private static final float CANCEL_SLIDE_DISTANCE = 7.0F;
   private static final float INFO_TEXT_X_INSET = 6.0F;
   private static final float INFO_ALPHA_THRESHOLD = 0.01F;
   private static final float INFO_TEXT_SIZE = 6.2F;
   private static final float NAME_TEXT_SLANT = 0.012F;
   private static final float NAME_TO_TIME_GAP = 6.0F;
   private static final long TIME_HISTORY_RESET_MILLIS = 1000L;
   private static final float PULSE_TRANSFORM_THRESHOLD = 0.004F;
   private static final float COUNTDOWN_PULSE_SCALE = 0.18F;
   private static final int NORMAL_TIME_COLOR = -4210752;
   private static final float TIME_TO_DISTANCE_GAP = 6.0F;
   private static final int DISTANCE_COLOR = -4210752;
   private static final float CANCEL_ALPHA_THRESHOLD = 0.01F;
   private static final float CANCEL_TEXT_SIZE = 6.2F;
   private static final String MEASURE_RENDER_CANCEL_LABEL = "Отменить метку";
   private static final float CANCEL_GLYPH_SIZE = 5.5F;
   private static final float CANCEL_GLYPH_MEASURE_GAP = 5.0F;
   private static final String RENDER_CANCEL_LABEL = "Отменить метку";
   private static final float CANCEL_GLYPH_RENDER_GAP = 5.0F;
   private static final int CANCEL_GLYPH_COLOR = -42414;

   private void renderInfo(
      sg.UiRenderBackend backend,
      sg.EventMarkerPillRenderer.Data data,
      float x,
      float centerY,
      float alpha
   ) {
      if (!(alpha <= INFO_ALPHA_THRESHOLD)) {
         float textSize = INFO_TEXT_SIZE;
         float previousTextSlant = backend.textSlant();
         backend.setTextSlant(NAME_TEXT_SLANT);
         sg.HudWidgetPrimitives.renderText(
            backend,
            data.name(),
            x,
            centerY,
            textSize,
            sg.UiTheme.multiplyAlpha(-1, alpha)
         );
         backend.setTextSlant(previousTextSlant);
         float nextTextX = x
            + backend.textWidth(data.name(), textSize)
            + NAME_TO_TIME_GAP;
         if (!data.time().isEmpty()) {
            long nowMillis = sg.UiAnimationClock.millis();
            if (nowMillis - this.lastTimeUpdateMillis > TIME_HISTORY_RESET_MILLIS) {
               this.previousTime = null;
            }

            this.lastTimeUpdateMillis = nowMillis;
            if (data.urgent() && this.previousTime != null && !this.previousTime.equals(data.time())) {
               this.countdownPulseSpring.setValue(1.0F);
            }

            this.previousTime = data.time();
            float pulse = Math.max(0.0F, this.countdownPulseSpring.update(0.0F));
            float urgency = Math.max(0.0F, Math.min(1.0F, this.urgencyColorSpring.update(data.urgent() ? 1.0F : 0.0F)));
            float timeWidth = this.timeDigits.measureAnimatedWidth(backend, data.time(), textSize);
            boolean applyPulseTransform = pulse > PULSE_TRANSFORM_THRESHOLD;
            if (applyPulseTransform) {
               backend.pushScale(
                  nextTextX + timeWidth / 2.0F, centerY, 1.0F + COUNTDOWN_PULSE_SCALE * pulse
               );
            }

            this.timeDigits
               .render(
                  backend,
                  data.time(),
                  nextTextX,
                  sg.UiTextHelpers.centerToBaselineY(centerY, textSize),
                  textSize,
                  sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(NORMAL_TIME_COLOR, -13312, urgency), alpha),
                  0
               );
            if (applyPulseTransform) {
               backend.popTransform();
            }

            nextTextX += timeWidth + TIME_TO_DISTANCE_GAP;
         }

         this.distanceDigits
            .render(
               backend,
               data.dist(),
               nextTextX,
               sg.UiTextHelpers.centerToBaselineY(centerY, textSize),
               textSize,
               sg.UiTheme.multiplyAlpha(DISTANCE_COLOR, alpha),
               0
            );
      }
   }

   public void render(
      sg.UiRenderBackend backend,
      float centerX,
      float centerY,
      sg.EventMarkerPillRenderer.Data data,
      boolean showCancelPrompt
   ) {
      float textSize = MEASURE_TEXT_SIZE;
      float cancelTransition = this.cancelPromptSpring.update(showCancelPrompt ? 1.0F : 0.0F);
      float infoWidth = backend.textWidth(data.name(), textSize)
         + (
            data.time().isEmpty()
               ? 0.0F
               : MEASURE_TIME_GAP + sg.AnimatedTabularText.measureText(backend, data.time(), textSize)
         )
         + MEASURE_DISTANCE_GAP
         + sg.AnimatedTabularText.measureText(backend, data.dist(), textSize);
      float cancelWidth = backend.textWidth(MEASURE_CANCEL_LABEL, textSize) + MEASURE_CANCEL_ICON_GAP + MEASURE_CANCEL_ICON_WIDTH;
      float contentWidth = CONTENT_WIDTH_PADDING
         + infoWidth
         + (Math.max(infoWidth, cancelWidth) - infoWidth)
            * Math.max(0.0F, Math.min(1.0F, cancelTransition));
      float pillWidth = this.widthSpring.update(PILL_FIXED_WIDTH + contentWidth);
      this.renderedWidth = pillWidth;
      float pillX = centerX - pillWidth / 2.0F;
      float pillY = centerY - PILL_HALF_HEIGHT;
      sg.HudWidgetPrimitives.renderBackground(backend, pillX, pillY, pillWidth, PILL_HEIGHT);
      backend.drawRoundedRect(
         pillX + ICON_BOX_X_INSET, pillY + ICON_BOX_Y_INSET, ICON_BOX_WIDTH, ICON_BOX_HEIGHT, ICON_BOX_RADIUS, -1
      );
      backend.drawIcon(
         data.glyph(),
         pillX + GLYPH_BOX_X_INSET + GLYPH_X_OFFSET,
         pillY + GLYPH_BOX_Y_INSET + GLYPH_Y_OFFSET,
         GLYPH_SIZE,
         GLYPH_COLOR
      );
      float contentX = pillX + CONTENT_ICON_WIDTH + CONTENT_X_PADDING;
      float contentY = pillY + CONTENT_Y_INSET;
      float clippedContentWidth = pillWidth - CONTENT_RIGHT_INSET - CONTENT_FIXED_WIDTH;
      sg.HudWidgetPrimitives.renderContent(backend, contentX, contentY, clippedContentWidth, CONTENT_HEIGHT, 1.0F);
      backend.setClip(contentX, contentY, clippedContentWidth, CONTENT_CLIP_HEIGHT, 0.0F);
      float contentCenterY = contentY + CONTENT_CENTER_Y_OFFSET;
      float cancelProgress = Math.max(0.0F, Math.min(1.0F, cancelTransition));
      float slideDistance = CANCEL_SLIDE_DISTANCE;
      this.renderInfo(
         backend,
         data,
         contentX + INFO_TEXT_X_INSET,
         contentCenterY - slideDistance * cancelProgress,
         1.0F - cancelProgress
      );
      renderCancelPrompt(
         backend,
         contentX + clippedContentWidth / 2.0F,
         contentCenterY + slideDistance * (1.0F - cancelProgress),
         cancelProgress
      );
      backend.clearClip();
   }

   private static void renderCancelPrompt(
      sg.UiRenderBackend backend, float centerX, float centerY, float alpha
   ) {
      if (!(alpha <= CANCEL_ALPHA_THRESHOLD)) {
         float textSize = CANCEL_TEXT_SIZE;
         float labelWidth = backend.textWidth(MEASURE_RENDER_CANCEL_LABEL, textSize);
         float glyphSize = CANCEL_GLYPH_SIZE;
         float promptX = centerX - (labelWidth + CANCEL_GLYPH_MEASURE_GAP + glyphSize) / 2.0F;
         sg.HudWidgetPrimitives.renderText(
            backend,
            RENDER_CANCEL_LABEL,
            promptX,
            centerY,
            textSize,
            sg.UiTheme.multiplyAlpha(-1, alpha)
         );
         sg.HudWidgetPrimitives.renderIcon(
            backend,
            90,
            promptX + labelWidth + CANCEL_GLYPH_RENDER_GAP,
            centerY,
            glyphSize,
            sg.UiTheme.multiplyAlpha(CANCEL_GLYPH_COLOR, alpha)
         );
      }
   }

   public float width() {
      return this.renderedWidth;
   }

   public EventMarkerPillRenderer() {
      this.lastTimeUpdateMillis = INITIAL_TIME_UPDATE_MILLIS;
      this.distanceDigits = sg.AnimatedTabularText.withoutGlyphTransitions();
   }

   public record Data(String name, String time, String dist, int glyph, boolean urgent) {
      public Data(String name, String time, String distance, int glyph) {
         this(name, time, distance, glyph, false);
      }
   }
}
