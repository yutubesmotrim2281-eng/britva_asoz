package sg;

public final class WatermarkHudRenderer {
   private static final float кС = 28.0F;
   private static final float кЗ = 20.0F;
   private static final float кЮ = 6.0F;
   private static final float кЛ = 2.0F;
   private static final float к_ = 7.4F;
   private final sg.AnimatedTabularText fpsText = new sg.AnimatedTabularText();
   private final sg.AnimatedTabularText pingText = new sg.AnimatedTabularText();
   private final sg.SpringFloatAnimation[] pingBarSprings = new sg.SpringFloatAnimation[]{
      new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 1.0F),
      new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 1.0F),
      new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 1.0F),
      new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 1.0F)
   };
   private final sg.SpringFloatAnimation fpsWidthSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private final sg.SpringFloatAnimation pingVisibilitySpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
   private final sg.SpringFloatAnimation pingWidthSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private int lastPing;
   private final sg.SpringFloatAnimation killVisibilitySpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
   private final sg.SpringFloatAnimation streakVisibilitySpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
   private final sg.SpringFloatAnimation killPulseSpring = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
   private final sg.AnimatedTabularText killsText = new sg.AnimatedTabularText();
   private final sg.AnimatedTabularText streakText = new sg.AnimatedTabularText();
   private int lastPositiveKills;
   private int lastVisibleStreak = 2;
   private int lastKills = -1;
   private final float[] contourRectangles = new float[16];
   private int contourCount;
   private static final float км = 4.0F;
   private static final float кШ = 16.0F;
   private static final float кд = 9.0F;
   private static final float HEIGHT = 28.0F;
   private static final float MIN_CONTOUR_WIDTH = 0.5F;
   private static final float CONTOUR_GROUP_PADDING = 4.0F;
   private static final float CONTOUR_CORNER_RADIUS = 8.0F;
   private static final float TEXT_CENTER_Y = 14.0F;
   private static final float NAME_FONT_SIZE = 6.2F;
   private static final float VERSION_GAP = 3.0F;
   private static final float VERSION_FONT_SIZE = 6.2F;
   private static final float NAME_PANEL_HORIZONTAL_PADDING = 12.0F;
   private static final float BRAND_PANEL_EXTRA_WIDTH = 32.0F;
   private static final float BRAND_PANEL_HEIGHT = 28.0F;
   private static final float BRAND_CONTOUR_HEIGHT = 28.0F;
   private static final float BRAND_ICON_BACKGROUND_X = 4.0F;
   private static final float BRAND_ICON_BACKGROUND_Y = 4.0F;
   private static final float BRAND_ICON_BACKGROUND_WIDTH = 20.0F;
   private static final float BRAND_ICON_BACKGROUND_HEIGHT = 20.0F;
   private static final float BRAND_ICON_CORNER_RADIUS = 4.5F;
   private static final float BRAND_ICON_X_OUTER_PADDING = 4.0F;
   private static final float BRAND_ICON_X_INNER_PADDING = 4.0F;
   private static final float BRAND_ICON_Y_OUTER_PADDING = 4.0F;
   private static final float BRAND_ICON_Y_INNER_PADDING = 4.0F;
   private static final float BRAND_ICON_SIZE = 12.0F;
   private static final int BRAND_ICON_COLOR = -15987698;
   private static final float NAME_PANEL_OUTER_X = 4.0F;
   private static final float BRAND_ICON_WIDTH_FOR_NAME = 20.0F;
   private static final float NAME_PANEL_GAP = 4.0F;
   private static final float NAME_PANEL_INSET_Y = 4.0F;
   private static final float NAME_PANEL_HEIGHT = 20.0F;
   private static final float NAME_TEXT_SLANT = 0.012F;
   private static final float NAME_TEXT_PADDING = 6.0F;
   private static final float NAME_DRAW_FONT_SIZE = 6.2F;
   private static final float VERSION_TEXT_PADDING = 6.0F;
   private static final float VERSION_DRAW_GAP = 3.0F;
   private static final float VERSION_DRAW_FONT_SIZE = 6.2F;
   private static final int VERSION_TEXT_COLOR = -4210752;
   private static final float FPS_MEASURE_FONT_SIZE = 6.2F;
   private static final String FPS_MEASURE_SUFFIX = "fps";
   private static final float FPS_SUFFIX_MEASURE_FONT_SIZE = 6.2F;
   private static final float FPS_CONTENT_PADDING = 22.4F;
   private static final float FPS_SUFFIX_GAP = 1.5F;
   private static final float PING_MEASURE_FONT_SIZE = 6.2F;
   private static final String PING_MEASURE_SUFFIX = "ms";
   private static final float PING_SUFFIX_MEASURE_FONT_SIZE = 6.2F;
   private static final float PING_CONTENT_PADDING = 18.4F;
   private static final float PING_SUFFIX_GAP = 1.5F;
   private static final float STATS_PANEL_HORIZONTAL_PADDING = 8.0F;
   private static final float STATS_PANEL_HEIGHT = 28.0F;
   private static final float STATS_CONTOUR_HEIGHT = 28.0F;
   private static final float STATS_INSET_X = 4.0F;
   private static final float STATS_INSET_Y = 4.0F;
   private static final float STATS_TOTAL_INSET_WIDTH = 8.0F;
   private static final float STATS_INNER_HEIGHT = 20.0F;
   private static final float FPS_CONTENT_OUTER_X = 4.0F;
   private static final float FPS_CONTENT_INNER_X = 6.0F;
   private static final float FPS_ICON_SIZE = 7.4F;
   private static final float FPS_ICON_ADVANCE = 10.4F;
   private static final float FPS_TEXT_SLANT = 0.018F;
   private static final float FPS_BASELINE_FONT_SIZE = 6.2F;
   private static final float FPS_DRAW_FONT_SIZE = 6.2F;
   private static final float FPS_DRAW_SUFFIX_GAP = 1.5F;
   private static final String FPS_DRAW_SUFFIX = "fps";
   private static final float FPS_DRAW_SUFFIX_FONT_SIZE = 6.2F;
   private static final int FPS_SUFFIX_COLOR = -4210752;
   private static final float PING_FADE_START = 0.3F;
   private static final float PING_FADE_RANGE = 0.7F;
   private static final float PING_DRAW_ALPHA_THRESHOLD = 0.004F;
   private static final float PING_CLIP_VISIBILITY_THRESHOLD = 0.999F;
   private static final float PING_CLIP_INSET_X = 4.0F;
   private static final float PING_CLIP_INSET_Y = 4.0F;
   private static final float PING_CLIP_TOTAL_INSET_WIDTH = 8.0F;
   private static final float PING_CLIP_HEIGHT = 20.0F;
   private static final float PING_SEPARATOR_ADVANCE = 3.0F;
   private static final float PING_SEPARATOR_HEIGHT = 6.0F;
   private static final float PING_SEPARATOR_GAP = 5.0F;
   private static final float PING_BARS_ADVANCE = 10.4F;
   private static final float PING_TEXT_SLANT = 0.018F;
   private static final float PING_BASELINE_FONT_SIZE = 6.2F;
   private static final float PING_DRAW_FONT_SIZE = 6.2F;
   private static final float PING_DRAW_SUFFIX_GAP = 1.5F;
   private static final String PING_DRAW_SUFFIX = "ms";
   private static final float PING_DRAW_SUFFIX_FONT_SIZE = 6.2F;
   private static final int PING_SUFFIX_COLOR = -4210752;
   private static final float KILLS_VISIBLE_THRESHOLD = 0.004F;
   private static final float KILLS_TEXT_CENTER_Y = 14.0F;
   private static final float KILLS_MEASURE_FONT_SIZE = 6.2F;
   private static final float STREAK_MEASURE_FONT_SIZE = 6.2F;
   private static final float STREAK_ICON_SIZE = 7.03F;
   private static final float KILLS_CONTENT_PADDING = 22.4F;
   private static final float STREAK_CONTENT_GAP = 5.0F;
   private static final float KILLS_PANEL_HORIZONTAL_PADDING = 8.0F;
   private static final float KILL_PULSE_SCALE = 0.05F;
   private static final float KILLS_PANEL_HEIGHT = 28.0F;
   private static final float KILLS_CONTOUR_HEIGHT = 28.0F;
   private static final float KILLS_INSET_X = 4.0F;
   private static final float KILLS_INSET_Y = 4.0F;
   private static final float KILLS_TOTAL_INSET_WIDTH = 8.0F;
   private static final float KILLS_INNER_HEIGHT = 20.0F;
   private static final float KILLS_CLIP_VISIBILITY_THRESHOLD = 0.999F;
   private static final float STREAK_CLIP_MIN_VISIBILITY = 0.001F;
   private static final float STREAK_CLIP_MAX_VISIBILITY = 0.999F;
   private static final float KILLS_CLIP_INSET_X = 4.0F;
   private static final float KILLS_CLIP_INSET_Y = 4.0F;
   private static final float KILLS_CLIP_TOTAL_INSET_WIDTH = 8.0F;
   private static final float KILLS_CLIP_HEIGHT = 20.0F;
   private static final float KILLS_CONTENT_OUTER_X = 4.0F;
   private static final float KILLS_CONTENT_INNER_X = 6.0F;
   private static final float KILLS_ICON_SIZE = 7.4F;
   private static final float KILLS_ICON_ADVANCE = 10.4F;
   private static final float KILLS_TEXT_SLANT = 0.018F;
   private static final float KILLS_BASELINE_FONT_SIZE = 6.2F;
   private static final float KILLS_DRAW_FONT_SIZE = 6.2F;
   private static final float KILLS_STREAK_GAP = 5.0F;
   private static final float STREAK_DRAW_THRESHOLD = 0.004F;
   private static final int STREAK_ICON_COLOR = -34235;
   private static final float STREAK_TEXT_SLANT = 0.018F;
   private static final float STREAK_BASELINE_FONT_SIZE = 6.2F;
   private static final float STREAK_DRAW_FONT_SIZE = 6.2F;
   private static final float PING_BAR_WIDTH = 1.258F;
   private static final float PING_BARS_TOTAL_WIDTH = 7.4F;
   private static final float PING_BAR_COUNT_FOR_GAP = 4.0F;
   private static final float PING_BAR_GAP_COUNT = 3.0F;
   private static final float PING_BAR_BOTTOM_OFFSET = 3.108F;
   private static final float PING_BAR_HEIGHT_SCALE = 7.4F;
   private static final float PING_BAR_BASE_HEIGHT_FACTOR = 0.3F;
   private static final float PING_BAR_HEIGHT_INCREMENT_FACTOR = 0.23F;
   private static final float PING_BAR_CORNER_FACTOR = 0.45F;
   private static final int PING_BAR_INACTIVE_COLOR = 536870911;
   private static final float PING_BAR_GLOW_THRESHOLD = 0.01F;
   private static final float PING_BAR_GLOW_CORNER_FACTOR = 0.45F;
   private static final float SWITCH_HALF_HEIGHT = 4.5F;
   private static final float SWITCH_TRACK_WIDTH = 16.0F;
   private static final float SWITCH_TRACK_HEIGHT = 9.0F;
   private static final float SWITCH_TRACK_CORNER_RADIUS = 3.0F;
   private static final int SWITCH_INACTIVE_COLOR = 536870911;
   private static final int SWITCH_ACTIVE_COLOR = -11740828;
   private static final float SWITCH_GLOW_THRESHOLD = 0.01F;
   private static final float SWITCH_GLOW_WIDTH = 16.0F;
   private static final float SWITCH_GLOW_HEIGHT = 9.0F;
   private static final float SWITCH_GLOW_CORNER_RADIUS = 3.0F;
   private static final int SWITCH_GLOW_COLOR = -11740828;
   private static final float SWITCH_THUMB_SIZE = 6.6F;
   private static final float SWITCH_THUMB_TRACK_WIDTH = 16.0F;
   private static final float SWITCH_THUMB_TOTAL_PADDING = 2.4F;
   private static final float SWITCH_THUMB_LEFT_PADDING = 1.2F;
   private static final float SWITCH_MIN_THUMB_PROGRESS = -0.08F;
   private static final float SWITCH_MAX_THUMB_PROGRESS = 1.08F;
   private static final float SWITCH_THUMB_CORNER_RADIUS = 2.2F;
   private static final float SMOOTHSTEP_BASE_FACTOR = 3.0F;

   private void drawPingBars(sg.UiRenderBackend backend, float x, float centerY, int ping) {
      int activeBars = ping <= 60 ? 4 : (ping <= 120 ? 3 : (ping <= 200 ? 2 : 1));
      float barWidth = PING_BAR_WIDTH;
      float barGap = (PING_BARS_TOTAL_WIDTH - barWidth * PING_BAR_COUNT_FOR_GAP) / PING_BAR_GAP_COUNT;
      float bottomY = centerY + PING_BAR_BOTTOM_OFFSET;

      for (int barIndex = 0; barIndex < 4; barIndex++) {
         float barAlpha = Math.max(
            0.0F, Math.min(1.0F, this.pingBarSprings[barIndex].update(barIndex < activeBars ? 1.0F : 0.0F))
         );
         float barHeight = PING_BAR_HEIGHT_SCALE * (PING_BAR_BASE_HEIGHT_FACTOR + PING_BAR_HEIGHT_INCREMENT_FACTOR * barIndex);
         float barX = x + barIndex * (barWidth + barGap);
         backend.drawRoundedRect(
            barX,
            bottomY - barHeight,
            barWidth,
            barHeight,
            barWidth * PING_BAR_CORNER_FACTOR,
            sg.UiTheme.blendArgb(PING_BAR_INACTIVE_COLOR, sg.UiTheme.accentColor, barAlpha)
         );
         if (barAlpha > PING_BAR_GLOW_THRESHOLD) {
            backend.drawRoundedGlow(
               barX - barGap / 2.0F,
               bottomY - barHeight,
               barWidth + barGap,
               barHeight,
               barWidth * PING_BAR_GLOW_CORNER_FACTOR,
               sg.UiTheme.accentColor,
               1.0F * barAlpha
            );
         }
      }
   }

   public float render(
      sg.UiRenderBackend backend, float x, float y, sg.WatermarkHudRenderer.Data data
   ) {
      float centerY = y + TEXT_CENTER_Y;
      this.contourCount = 0;
      float nameWidth = backend.textWidth(data.name(), NAME_FONT_SIZE);
      float versionWidth = data.version().isEmpty()
         ? 0.0F
         : VERSION_GAP + backend.textWidth(data.version(), VERSION_FONT_SIZE);
      float namePanelWidth = NAME_PANEL_HORIZONTAL_PADDING + nameWidth + versionWidth;
      float brandPanelWidth = BRAND_PANEL_EXTRA_WIDTH + namePanelWidth;
      sg.HudWidgetPrimitives.renderBackground(backend, x, y, brandPanelWidth, BRAND_PANEL_HEIGHT);
      this.storeContourRectangle(x, y, x, y, brandPanelWidth, BRAND_CONTOUR_HEIGHT);
      backend.drawRoundedRect(x + BRAND_ICON_BACKGROUND_X, y + BRAND_ICON_BACKGROUND_Y, BRAND_ICON_BACKGROUND_WIDTH, BRAND_ICON_BACKGROUND_HEIGHT, BRAND_ICON_CORNER_RADIUS, -1);
      backend.drawIcon(103, x + BRAND_ICON_X_OUTER_PADDING + BRAND_ICON_X_INNER_PADDING, y + BRAND_ICON_Y_OUTER_PADDING + BRAND_ICON_Y_INNER_PADDING, BRAND_ICON_SIZE, BRAND_ICON_COLOR);
      float namePanelX = x + NAME_PANEL_OUTER_X + BRAND_ICON_WIDTH_FOR_NAME + NAME_PANEL_GAP;
      sg.HudWidgetPrimitives.renderContent(backend, namePanelX, y + NAME_PANEL_INSET_Y, namePanelWidth, NAME_PANEL_HEIGHT, 1.0F);
      float savedTextSlant = backend.textSlant();
      backend.setTextSlant(NAME_TEXT_SLANT);
      sg.HudWidgetPrimitives.renderText(backend, data.name(), namePanelX + NAME_TEXT_PADDING, centerY, NAME_DRAW_FONT_SIZE, -1);
      backend.setTextSlant(savedTextSlant);
      if (!data.version().isEmpty()) {
         sg.HudWidgetPrimitives.renderText(
            backend,
            data.version(),
            namePanelX + VERSION_TEXT_PADDING + nameWidth + VERSION_DRAW_GAP,
            centerY,
            VERSION_DRAW_FONT_SIZE,
            VERSION_TEXT_COLOR
         );
      }

      float statsPanelX = x + brandPanelWidth + 2.0F;
      float fpsWidth = this.fpsText.measureAnimatedWidth(backend, data.fps(), FPS_MEASURE_FONT_SIZE);
      float fpsSuffixWidth = backend.textWidth(FPS_MEASURE_SUFFIX, FPS_SUFFIX_MEASURE_FONT_SIZE);
      float fpsContentWidth = FPS_CONTENT_PADDING + fpsWidth + FPS_SUFFIX_GAP + fpsSuffixWidth;
      if (data.ping() >= 0) {
         this.lastPing = data.ping();
      }

      float pingVisibility = Math.max(0.0F, Math.min(1.0F, this.pingVisibilitySpring.update(data.ping() >= 0 ? 1.0F : 0.0F)));
      String ping = String.valueOf(Math.max(0, this.lastPing));
      float pingWidth = this.pingText.measureAnimatedWidth(backend, ping, PING_MEASURE_FONT_SIZE);
      float pingSuffixWidth = backend.textWidth(PING_MEASURE_SUFFIX, PING_SUFFIX_MEASURE_FONT_SIZE);
      float pingContentWidth = this.pingWidthSpring.update(PING_CONTENT_PADDING + pingWidth + PING_SUFFIX_GAP + pingSuffixWidth);
      float statsPanelWidth = this.fpsWidthSpring.update(STATS_PANEL_HORIZONTAL_PADDING + fpsContentWidth) + pingContentWidth * pingVisibility;
      sg.HudWidgetPrimitives.renderBackground(backend, statsPanelX, y, statsPanelWidth, STATS_PANEL_HEIGHT);
      this.storeContourRectangle(x, y, statsPanelX, y, statsPanelWidth, STATS_CONTOUR_HEIGHT);
      sg.HudWidgetPrimitives.renderContent(
         backend, statsPanelX + STATS_INSET_X, y + STATS_INSET_Y, statsPanelWidth - STATS_TOTAL_INSET_WIDTH, STATS_INNER_HEIGHT, 1.0F
      );
      float contentX = statsPanelX + FPS_CONTENT_OUTER_X + FPS_CONTENT_INNER_X;
      sg.HudWidgetPrimitives.renderIcon(backend, 93, contentX, centerY, FPS_ICON_SIZE, sg.UiTheme.accentColor);
      contentX += FPS_ICON_ADVANCE;
      backend.setTextSlant(FPS_TEXT_SLANT);
      this.fpsText
         .render(backend, data.fps(), contentX, sg.UiTextHelpers.centerToBaselineY(centerY, FPS_BASELINE_FONT_SIZE), FPS_DRAW_FONT_SIZE, -1, 0);
      backend.setTextSlant(savedTextSlant);
      contentX += fpsWidth + FPS_DRAW_SUFFIX_GAP;
      sg.HudWidgetPrimitives.renderText(backend, FPS_DRAW_SUFFIX, contentX, centerY, FPS_DRAW_SUFFIX_FONT_SIZE, FPS_SUFFIX_COLOR);
      contentX += fpsSuffixWidth;
      float pingAlpha = smoothstep01((pingVisibility - PING_FADE_START) / PING_FADE_RANGE);
      if (pingAlpha > PING_DRAW_ALPHA_THRESHOLD) {
         boolean clipPing = pingVisibility < PING_CLIP_VISIBILITY_THRESHOLD;
         if (clipPing) {
            backend.setClip(
               statsPanelX + PING_CLIP_INSET_X, y + PING_CLIP_INSET_Y, Math.max(0.0F, statsPanelWidth - PING_CLIP_TOTAL_INSET_WIDTH), PING_CLIP_HEIGHT, 0.0F
            );
         }

         float savedAlpha = backend.alpha();
         backend.setAlpha(savedAlpha * pingAlpha);
         contentX += PING_SEPARATOR_ADVANCE;
         sg.HudWidgetPrimitives.renderSeparator(backend, contentX, centerY, PING_SEPARATOR_HEIGHT, 1.0F);
         contentX += PING_SEPARATOR_GAP;
         this.drawPingBars(backend, contentX, centerY, this.lastPing);
         contentX += PING_BARS_ADVANCE;
         backend.setTextSlant(PING_TEXT_SLANT);
         this.pingText
            .render(
               backend,
               ping,
               contentX,
               sg.UiTextHelpers.centerToBaselineY(centerY, PING_BASELINE_FONT_SIZE),
               PING_DRAW_FONT_SIZE,
               -1,
               0
            );
         backend.setTextSlant(savedTextSlant);
         contentX += pingWidth + PING_DRAW_SUFFIX_GAP;
         sg.HudWidgetPrimitives.renderText(backend, PING_DRAW_SUFFIX, contentX, centerY, PING_DRAW_SUFFIX_FONT_SIZE, PING_SUFFIX_COLOR);
         backend.setAlpha(savedAlpha);
         if (clipPing) {
            backend.clearClip();
         }
      }

      float rightEdge = statsPanelX + statsPanelWidth;
      rightEdge = this.renderKills(
         backend, rightEdge, y, data, x
      );
      return rightEdge - x;
   }

   public static void drawSwitch(
      sg.UiRenderBackend backend,
      float x,
      float centerY,
      float progress,
      float alpha,
      float glow
   ) {
      float clampedProgress = Math.max(0.0F, Math.min(1.0F, progress));
      float trackY = centerY - SWITCH_HALF_HEIGHT;
      backend.drawRoundedRect(
         x,
         trackY,
         SWITCH_TRACK_WIDTH,
         SWITCH_TRACK_HEIGHT,
         SWITCH_TRACK_CORNER_RADIUS,
         sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(SWITCH_INACTIVE_COLOR, SWITCH_ACTIVE_COLOR, clampedProgress), alpha)
      );
      if (glow > 0.0F && clampedProgress > SWITCH_GLOW_THRESHOLD) {
         backend.drawRoundedGlow(
            x,
            trackY,
            SWITCH_GLOW_WIDTH,
            SWITCH_GLOW_HEIGHT,
            SWITCH_GLOW_CORNER_RADIUS,
            SWITCH_GLOW_COLOR,
            glow * clampedProgress * alpha
         );
      }

      float thumbSize = SWITCH_THUMB_SIZE;
      float thumbTravel = SWITCH_THUMB_TRACK_WIDTH - thumbSize - SWITCH_THUMB_TOTAL_PADDING;
      float thumbX = x + SWITCH_THUMB_LEFT_PADDING + thumbTravel * Math.max(SWITCH_MIN_THUMB_PROGRESS, Math.min(SWITCH_MAX_THUMB_PROGRESS, progress));
      backend.drawRoundedRect(
         thumbX,
         centerY - thumbSize / 2.0F,
         thumbSize,
         thumbSize,
         SWITCH_THUMB_CORNER_RADIUS,
         sg.UiTheme.multiplyAlpha(-1, alpha)
      );
   }

   private void storeContourRectangle(
      float originX,
      float originY,
      float x,
      float y,
      float width,
      float height
   ) {
      if (this.contourCount < 4 && !(width <= MIN_CONTOUR_WIDTH)) {
         int offset = this.contourCount * 4;
         this.contourRectangles[offset] = x - originX;
         this.contourRectangles[offset + 1] = y - originY;
         this.contourRectangles[offset + 2] = x - originX + width;
         this.contourRectangles[offset + 3] = y - originY + height;
         this.contourCount++;
      }
   }

   public void appendContour(sg.UiContourGeometry contour, float x, float y, float scale) {
      contour.beginGroup(CONTOUR_GROUP_PADDING * scale);

      for (int rectangleIndex = 0; rectangleIndex < this.contourCount; rectangleIndex++) {
         int offset = rectangleIndex * 4;
         contour.addRoundedRectangle(
            x + this.contourRectangles[offset] * scale,
            y + this.contourRectangles[offset + 1] * scale,
            x + this.contourRectangles[offset + 2] * scale,
            y + this.contourRectangles[offset + 3] * scale,
            CONTOUR_CORNER_RADIUS * scale
         );
      }
   }

   private float renderKills(
      sg.UiRenderBackend backend,
      float x,
      float y,
      sg.WatermarkHudRenderer.Data data,
      float originX
   ) {
      if (this.lastKills >= 0 && data.kills() > this.lastKills) {
         this.killPulseSpring.setValue(1.0F);
      }

      this.lastKills = data.kills();
      if (data.kills() > 0) {
         this.lastPositiveKills = data.kills();
      }

      if (data.streak() >= 2) {
         this.lastVisibleStreak = data.streak();
      }

      float killVisibility = this.killVisibilitySpring.update(data.kills() > 0 ? 1.0F : 0.0F);
      float streakVisibility = Math.max(0.0F, Math.min(1.0F, this.streakVisibilitySpring.update(data.streak() >= 2 ? 1.0F : 0.0F)));
      if (!(killVisibility <= KILLS_VISIBLE_THRESHOLD) && this.lastPositiveKills > 0) {
         float centerY = y + KILLS_TEXT_CENTER_Y;
         String kills = String.valueOf(this.lastPositiveKills);
         String streak = String.valueOf(this.lastVisibleStreak);
         float killsWidth = this.killsText.measureAnimatedWidth(backend, kills, KILLS_MEASURE_FONT_SIZE);
         float streakWidth = this.streakText.measureAnimatedWidth(backend, streak, STREAK_MEASURE_FONT_SIZE);
         float streakIconSize = STREAK_ICON_SIZE;
         float contentWidth = KILLS_CONTENT_PADDING
            + killsWidth
            + (STREAK_CONTENT_GAP + streakIconSize + 2.0F + streakWidth) * streakVisibility;
         float panelWidth = (KILLS_PANEL_HORIZONTAL_PADDING + contentWidth) * killVisibility;
         float panelX = x + 2.0F * killVisibility;
         float pulseScale = 1.0F + KILL_PULSE_SCALE * Math.max(0.0F, this.killPulseSpring.update(0.0F));
         backend.pushScale(panelX + panelWidth / 2.0F, centerY, pulseScale);
         float savedAlpha = backend.alpha();
         backend.setAlpha(savedAlpha * killVisibility * killVisibility);
         sg.HudWidgetPrimitives.renderBackground(backend, panelX, y, panelWidth, KILLS_PANEL_HEIGHT);
         this.storeContourRectangle(originX, y, panelX, y, panelWidth, KILLS_CONTOUR_HEIGHT);
         sg.HudWidgetPrimitives.renderContent(
            backend,
            panelX + KILLS_INSET_X,
            y + KILLS_INSET_Y,
            Math.max(0.0F, panelWidth - KILLS_TOTAL_INSET_WIDTH),
            KILLS_INNER_HEIGHT,
            1.0F
         );
         boolean clipContent = killVisibility < KILLS_CLIP_VISIBILITY_THRESHOLD || streakVisibility > STREAK_CLIP_MIN_VISIBILITY && streakVisibility < STREAK_CLIP_MAX_VISIBILITY;
         if (clipContent) {
            backend.setClip(
               panelX + KILLS_CLIP_INSET_X, y + KILLS_CLIP_INSET_Y, Math.max(0.0F, panelWidth - KILLS_CLIP_TOTAL_INSET_WIDTH), KILLS_CLIP_HEIGHT, 0.0F
            );
         }

         float contentX = panelX + KILLS_CONTENT_OUTER_X + KILLS_CONTENT_INNER_X;
         sg.HudWidgetPrimitives.renderIcon(backend, 116, contentX, centerY, KILLS_ICON_SIZE, sg.UiTheme.accentColor);
         contentX += KILLS_ICON_ADVANCE;
         float savedTextSlant = backend.textSlant();
         backend.setTextSlant(KILLS_TEXT_SLANT);
         this.killsText
            .render(
               backend,
               kills,
               contentX,
               sg.UiTextHelpers.centerToBaselineY(centerY, KILLS_BASELINE_FONT_SIZE),
               KILLS_DRAW_FONT_SIZE,
               -1,
               0
            );
         backend.setTextSlant(savedTextSlant);
         contentX += killsWidth + KILLS_STREAK_GAP;
         if (streakVisibility > STREAK_DRAW_THRESHOLD) {
            sg.HudWidgetPrimitives.renderIcon(
               backend,
               98,
               contentX,
               centerY,
               streakIconSize,
               sg.UiTheme.multiplyAlpha(STREAK_ICON_COLOR, streakVisibility)
            );
            backend.setTextSlant(STREAK_TEXT_SLANT);
            this.streakText
               .render(
                  backend,
                  streak,
                  contentX + streakIconSize + 2.0F,
                  sg.UiTextHelpers.centerToBaselineY(centerY, STREAK_BASELINE_FONT_SIZE),
                  STREAK_DRAW_FONT_SIZE,
                  sg.UiTheme.multiplyAlpha(-1, streakVisibility),
                  0
               );
            backend.setTextSlant(savedTextSlant);
         }

         if (clipContent) {
            backend.clearClip();
         }

         backend.setAlpha(savedAlpha);
         backend.popTransform();
         return panelX + panelWidth;
      } else {
         return x;
      }
   }

   public static void drawSwitch(
      sg.UiRenderBackend backend,
      float x,
      float centerY,
      float progress,
      float alpha
   ) {
      drawSwitch(backend, x, centerY, progress, alpha, 0.0F);
   }

   public float height() {
      return HEIGHT;
   }

   private static float smoothstep01(float value) {
      float progress = Math.max(0.0F, Math.min(1.0F, value));
      return progress * progress * (SMOOTHSTEP_BASE_FACTOR - 2.0F * progress);
   }

   public record Data(String name, String version, String fps, int ping, int kills, int streak) {
      public Data(String name, String version, String fps, int ping) {
         this(name, version, fps, ping, 0, 0);
      }
   }
}
