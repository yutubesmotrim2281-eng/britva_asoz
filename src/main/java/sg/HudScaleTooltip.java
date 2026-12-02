package sg;

public final class HudScaleTooltip {
   private static final long UNUSED_ELEVEN_HUNDRED_MILLIS = 1100L;
   private static final float UNUSED_TWENTY_TWO = 22.0F;
   private static final float UNUSED_SEVEN_POINT_FOUR = 7.4F;
   private static final String UNUSED_LABEL = "Размер худа";
   private final sg.SpringFloatAnimation visibilitySpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
   private final sg.AnimatedTabularText percentageText = new sg.AnimatedTabularText();
   private long lastShownMillis;
   private static final long INITIAL_HIDDEN_TIMESTAMP = -4611686018427387904L;
   private static final long VISIBLE_CHECK_DURATION_MILLIS = 1100L;
   private static final float VISIBILITY_THRESHOLD = 0.004F;
   private static final long FADE_TARGET_DURATION_MILLIS = 1100L;
   private static final float DRAW_ALPHA_CUTOFF = 0.004F;
   private static final float TEXT_SIZE = 6.2F;
   private static final String WIDTH_LABEL = "Размер худа";
   private static final float FIXED_CONTENT_WIDTH = 31.4F;
   private static final float LABEL_VALUE_GAP = 10.0F;
   private static final float MIN_X_MARGIN = 4.0F;
   private static final float RIGHT_MARGIN = 4.0F;
   private static final float CURSOR_X_OFFSET = 10.0F;
   private static final float MIN_Y_MARGIN = 4.0F;
   private static final float PLACEMENT_HEIGHT = 22.0F;
   private static final float BOTTOM_MARGIN = 4.0F;
   private static final float CURSOR_Y_OFFSET = 12.0F;
   private static final float REVEAL_SCALE_BASE = 0.96F;
   private static final float REVEAL_SCALE_FACTOR = 0.04F;
   private static final float BACKGROUND_HEIGHT = 22.0F;
   private static final float INNER_X_INSET = 4.0F;
   private static final float INNER_Y_INSET = 4.0F;
   private static final float INNER_WIDTH_INSET = 8.0F;
   private static final float INNER_HEIGHT = 14.0F;
   private static final float TEXT_CENTER_Y_OFFSET = 11.0F;
   private static final float TEXT_LEFT_INSET = 4.0F;
   private static final float ICON_X_OFFSET = 6.0F;
   private static final float ICON_SIZE = 7.4F;
   private static final float ICON_LABEL_GAP = 11.4F;
   private static final String DRAW_LABEL = "Размер худа";
   private static final float PERCENTAGE_WEIGHT = 0.018F;
   private static final float VALUE_RIGHT_INSET = 4.0F;
   private static final float VALUE_RIGHT_PADDING = 6.0F;
   private static final int DEFAULT_SCALE_VALUE_COLOR = -4210752;

   public void show() {
      this.lastShownMillis = sg.UiAnimationClock.millis();
   }

   public boolean isVisible() {
      return sg.UiAnimationClock.millis() - this.lastShownMillis < VISIBLE_CHECK_DURATION_MILLIS || this.visibilitySpring.value() > VISIBILITY_THRESHOLD;
   }

   public void draw(
      sg.UiRenderBackend backend,
      float mouseX,
      float mouseY,
      float scale,
      int percentage,
      float screenWidth,
      float screenHeight
   ) {
      float visibility = this.visibilitySpring.update(sg.UiAnimationClock.millis() - this.lastShownMillis < FADE_TARGET_DURATION_MILLIS ? 1.0F : 0.0F);
      if (!(visibility <= DRAW_ALPHA_CUTOFF)) {
         String percentageLabel = percentage + "%";
         float fontSize = TEXT_SIZE;
         float labelWidth = backend.textWidth(WIDTH_LABEL, fontSize);
         float valueWidth = this.percentageText.measureAnimatedWidth(backend, percentageLabel, fontSize);
         float tooltipWidth = FIXED_CONTENT_WIDTH + labelWidth + LABEL_VALUE_GAP + valueWidth;
         float tooltipX = Math.max(
            MIN_X_MARGIN, Math.min(screenWidth - tooltipWidth * scale - RIGHT_MARGIN, mouseX + CURSOR_X_OFFSET)
         );
         float tooltipY = Math.max(MIN_Y_MARGIN, Math.min(screenHeight - PLACEMENT_HEIGHT * scale - BOTTOM_MARGIN, mouseY + CURSOR_Y_OFFSET));
         backend.pushScale(tooltipX, tooltipY, scale * (REVEAL_SCALE_BASE + REVEAL_SCALE_FACTOR * visibility));
         float savedAlpha = backend.alpha();
         backend.setAlpha(savedAlpha * visibility);
         sg.HudWidgetPrimitives.renderBackground(backend, tooltipX, tooltipY, tooltipWidth, BACKGROUND_HEIGHT);
         sg.HudWidgetPrimitives.renderContent(
            backend, tooltipX + INNER_X_INSET, tooltipY + INNER_Y_INSET, tooltipWidth - INNER_WIDTH_INSET, INNER_HEIGHT, 1.0F
         );
         float centerY = tooltipY + TEXT_CENTER_Y_OFFSET;
         float textX = tooltipX + TEXT_LEFT_INSET + ICON_X_OFFSET;
         sg.HudWidgetPrimitives.renderIcon(backend, 114, textX, centerY, ICON_SIZE, sg.UiTheme.accentColor);
         textX += ICON_LABEL_GAP;
         sg.HudWidgetPrimitives.renderText(backend, DRAW_LABEL, textX, centerY, fontSize, -1);
         float savedTextSlant = backend.textSlant();
         backend.setTextSlant(PERCENTAGE_WEIGHT);
         this.percentageText
            .render(
               backend,
               percentageLabel,
               tooltipX + tooltipWidth - VALUE_RIGHT_INSET - VALUE_RIGHT_PADDING,
               sg.UiTextHelpers.centerToBaselineY(centerY, fontSize),
               fontSize,
               percentage == 100 ? DEFAULT_SCALE_VALUE_COLOR : sg.UiTheme.accentColor,
               2
            );
         backend.setTextSlant(savedTextSlant);
         backend.setAlpha(savedAlpha);
         backend.popTransform();
      }
   }

   public HudScaleTooltip() {
      this.lastShownMillis = INITIAL_HIDDEN_TIMESTAMP;
   }
}
