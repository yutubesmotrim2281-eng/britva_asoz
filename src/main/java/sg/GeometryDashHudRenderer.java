package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.util.Mth;

public final class GeometryDashHudRenderer {
   private static final ThemeRenderer theme = new ThemeRenderer();
   private static final int DEATH_COLOR = ColorUtils.rgb(255, 90, 80);
   private static final float йг = 19.0F;
   private static final Animation bossBarOffsetAnimation = new Animation(Easing.CUBIC_OUT, sg.GeometryDashHudRenderer.BOSS_OFFSET_DURATION_MILLIS);
   private static final Animation progressAnimation = new Animation(Easing.CUBIC_OUT, sg.GeometryDashHudRenderer.PROGRESS_DURATION_MILLIS);
   private static final Animation attemptPulseAnimation = new Animation(Easing.CUBIC_OUT, sg.GeometryDashHudRenderer.ATTEMPT_PULSE_DURATION_MILLIS);
   private static int lastAttempt = -1;
   private static final float VISIBILITY_THRESHOLD = 0.01F;
   private static final float RENDER_ALPHA_SCALE = 255.0F;
   private static final float BOSS_BAR_TOP_INSET = 12.0F;
   private static final float BOSS_BAR_ROW_HEIGHT = 19.0F;
   private static final float BOSS_OFFSET_ROW_HEIGHT = 19.0F;
   private static final float BOSS_OFFSET_PADDING = 6.0F;
   private static final float PROGRESS_WIDTH = 260.0F;
   private static final float PROGRESS_Y_INSET = 12.0F;
   private static final float PROGRESS_HEIGHT = 9.0F;
   private static final float PROGRESS_PANEL_RADIUS = 4.5F;
   private static final float BEST_MARKER_THRESHOLD = 0.01F;
   private static final float BEST_MARKER_HEIGHT_PADDING = 4.0F;
   private static final float BEST_MARKER_ALPHA = 110.0F;
   private static final float PROGRESS_FILL_THRESHOLD = 0.001F;
   private static final float MIN_PROGRESS_FILL_WIDTH = 4.5F;
   private static final float PROGRESS_FILL_RADIUS = 4.5F;
   private static final float PROGRESS_OUTLINE_RADIUS = 4.5F;
   private static final float PROGRESS_OUTLINE_ALPHA = 70.0F;
   private static final float PERCENT_SCALE = 100.0F;
   private static final float PERCENT_TEXT_SIZE = 7.0F;
   private static final float PERCENT_X_GAP = 8.0F;
   private static final float STATUS_CARD_X = 10.0F;
   private static final float STATUS_CARD_SLIDE_DISTANCE = 14.0F;
   private static final float STATUS_CARD_Y = 10.0F;
   private static final float STATUS_CARD_WIDTH = 132.0F;
   private static final float STATUS_CARD_HEIGHT = 40.0F;
   private static final float STATUS_CARD_RADIUS = 8.0F;
   private static final float STATUS_OUTLINE_WIDTH = 132.0F;
   private static final float STATUS_OUTLINE_HEIGHT = 40.0F;
   private static final float STATUS_OUTLINE_RADIUS = 8.0F;
   private static final float STATUS_OUTLINE_OPACITY = 0.25F;
   private static final float TITLE_TEXT_SIZE = 9.0F;
   private static final String TITLE_TEXT = "Geometry Dash";
   private static final float TITLE_X_INSET = 10.0F;
   private static final float TITLE_Y_INSET = 13.0F;
   private static final String PAUSED_SUFFIX = " · пауза";
   private static final float LEVEL_TEXT_SIZE = 6.0F;
   private static final float LEVEL_X_INSET = 10.0F;
   private static final float LEVEL_Y_INSET = 28.0F;
   private static final float ATTEMPT_TEXT_SIZE = 7.0F;
   private static final float ATTEMPT_CARD_WIDTH = 132.0F;
   private static final float ATTEMPT_RIGHT_INSET = 10.0F;
   private static final float ATTEMPT_MEASURE_SIZE = 7.0F;
   private static final float ATTEMPT_Y_INSET = 28.0F;
   private static final float ACTIVE_PANEL_MIN_HIGHLIGHT = 0.75F;
   private static final float PANEL_TEXT_SIZE = 8.0F;
   private static final float PANEL_ALPHA_SCALE = 255.0F;
   private static final float PANEL_CLICK_LIFT = 3.0F;
   private static final float DEATH_OVERLAY_ALPHA = 60.0F;
   private static final double DEATH_SHAKE_PERIOD_MILLIS = 26.0;
   private static final float DEATH_SHAKE_DISTANCE = 3.0F;
   private static final String DEATH_TEXT = "Задел";
   private static final float DEATH_TEXT_Y_OFFSET = 40.0F;
   private static final float DEATH_TEXT_SIZE = 14.0F;
   private static final float DEATH_TEXT_ALPHA_SCALE = 255.0F;
   private static final float WIN_BASE_OPACITY = 0.75F;
   private static final float WIN_PULSE_OPACITY = 0.25F;
   private static final double WIN_PULSE_PERIOD_MILLIS = 90.0;
   private static final String WIN_TEXT = "Пройдено!";
   private static final float WIN_TEXT_Y_OFFSET = 40.0F;
   private static final float WIN_TEXT_SIZE = 16.0F;
   private static final float WIN_ALPHA_SCALE = 255.0F;
   private static final String START_HINT = "Обернись: выбери уровень и нажми «Старт»";
   private static final float START_HINT_Y_OFFSET = 46.0F;
   private static final float START_HINT_SIZE = 8.0F;
   private static final float START_HINT_ALPHA = 190.0F;
   private static final long BOSS_OFFSET_DURATION_MILLIS = 300L;
   private static final long PROGRESS_DURATION_MILLIS = 160L;
   private static final long ATTEMPT_PULSE_DURATION_MILLIS = 260L;

   private static void drawCenteredText(
      String text, float centerX, float y, float textSize, int color
   ) {
      float textWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(text);
      Fonts.SUS_MEDIUM
         .get(textSize)
         .drawString(text, centerX - textWidth / 2.0F, y, color);
   }

   private static void renderStatusCard(sg.GeometryDashGame game, float visibility, int accent, int alpha) {
      float cardX = STATUS_CARD_X - (1.0F - visibility) * STATUS_CARD_SLIDE_DISTANCE;
      float cardY = STATUS_CARD_Y + bossBarOffsetAnimation.getValue();
      sg.ShaderGuiDrawing.Rounded.draw(cardX, cardY, STATUS_CARD_WIDTH, STATUS_CARD_HEIGHT, STATUS_CARD_RADIUS, theme.panelFill(alpha));
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         cardX,
         cardY,
         STATUS_OUTLINE_WIDTH,
         STATUS_OUTLINE_HEIGHT,
         STATUS_OUTLINE_RADIUS,
         ColorUtils.replaceAlpha(accent, (int)(alpha * STATUS_OUTLINE_OPACITY)),
         1.0F
      );
      Fonts.SUS_MEDIUM
         .get(TITLE_TEXT_SIZE)
         .drawStringVerticallyCentered(TITLE_TEXT, cardX + TITLE_X_INSET, cardY + TITLE_Y_INSET, ColorUtils.replaceAlpha(accent, alpha));
      String levelText = game.getLevel().name() + " · " + game.getPaceName() + (game.isRunning() ? "" : PAUSED_SUFFIX);
      Fonts.SUS_MEDIUM
         .get(LEVEL_TEXT_SIZE)
         .drawStringVerticallyCentered(levelText, cardX + LEVEL_X_INSET, cardY + LEVEL_Y_INSET, theme.subduedTextColor(alpha));
      String attemptText = "попытка " + Math.max(1, game.getAttemptCount());
      float attemptPulse = attemptPulseAnimation.getValue();
      int attemptColor = ColorUtils.lerp(
         theme.subduedTextColor(alpha), ColorUtils.replaceAlpha(accent, alpha), attemptPulse
      );
      Fonts.SUS_MEDIUM
         .get(ATTEMPT_TEXT_SIZE)
         .drawStringVerticallyCentered(
            attemptText,
            cardX + ATTEMPT_CARD_WIDTH - ATTEMPT_RIGHT_INSET - Fonts.SUS_MEDIUM.get(ATTEMPT_MEASURE_SIZE).stringWidth(attemptText),
            cardY + ATTEMPT_Y_INSET - attemptPulse * 2.0F,
            attemptColor
         );
   }

   private GeometryDashHudRenderer() {
   }

   private static void renderFeedback(sg.GeometryDashGame game, float visibility, int accent) {
      Window window = Minecraft.getInstance().getWindow();
      float centerX = window.getGuiScaledWidth() / 2.0F;
      float centerY = window.getGuiScaledHeight() / 2.0F;
      if (game.getHitFlashTicks() > 0) {
         float deathProgress = game.getHitFlashProgress();
         sg.ShaderGuiDrawing.Rounded.draw(
            0.0F,
            0.0F,
            window.getGuiScaledWidth(),
            window.getGuiScaledHeight(),
            0.0F,
            ColorUtils.replaceAlpha(DEATH_COLOR, (int)(DEATH_OVERLAY_ALPHA * deathProgress * visibility))
         );
         float shakeOffset = (float)Math.sin(System.currentTimeMillis() / DEATH_SHAKE_PERIOD_MILLIS) * DEATH_SHAKE_DISTANCE * deathProgress;
         drawCenteredText(
            DEATH_TEXT,
            centerX + shakeOffset,
            centerY - DEATH_TEXT_Y_OFFSET,
            DEATH_TEXT_SIZE,
            ColorUtils.replaceAlpha(DEATH_COLOR, (int)(DEATH_TEXT_ALPHA_SCALE * deathProgress * visibility))
         );
      } else if (game.getSuccessFlashTicks() > 0) {
         float winOpacity = WIN_BASE_OPACITY + WIN_PULSE_OPACITY * (float)Math.sin(System.currentTimeMillis() / WIN_PULSE_PERIOD_MILLIS);
         drawCenteredText(
            WIN_TEXT,
            centerX,
            centerY - WIN_TEXT_Y_OFFSET,
            WIN_TEXT_SIZE,
            ColorUtils.replaceAlpha(accent, (int)(WIN_ALPHA_SCALE * winOpacity * visibility))
         );
      } else {
         if (!game.isRunning()) {
            drawCenteredText(START_HINT, centerX, centerY + START_HINT_Y_OFFSET, START_HINT_SIZE, theme.subduedTextColor((int)(START_HINT_ALPHA * visibility)));
         }
      }
   }

   private static void renderProgress(
      sg.GeometryDashGame game, float visibility, int accent, int alpha
   ) {
      Window window = Minecraft.getInstance().getWindow();
      float barWidth = PROGRESS_WIDTH;
      float barX = window.getGuiScaledWidth() / 2.0F - barWidth / 2.0F;
      float barY = PROGRESS_Y_INSET + bossBarOffsetAnimation.getValue();
      float barHeight = PROGRESS_HEIGHT;
      sg.ShaderGuiDrawing.Rounded.draw(
         barX,
         barY,
         barWidth,
         barHeight,
         PROGRESS_PANEL_RADIUS,
         theme.panelFill(alpha)
      );
      float bestProgress = game.getBestProgress();
      if (bestProgress > BEST_MARKER_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            barX + barWidth * bestProgress - 1.0F,
            barY - 2.0F,
            2.0F,
            barHeight + BEST_MARKER_HEIGHT_PADDING,
            1.0F,
            ColorUtils.replaceAlpha(accent, (int)(BEST_MARKER_ALPHA * visibility))
         );
      }

      float progress = progressAnimation.getValue();
      if (progress > PROGRESS_FILL_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            barX,
            barY,
            Math.max(MIN_PROGRESS_FILL_WIDTH, barWidth * progress),
            barHeight,
            PROGRESS_FILL_RADIUS,
            ColorUtils.replaceAlpha(accent, alpha)
         );
      }

      sg.ShaderGuiDrawing.RoundedOutline.draw(
         barX,
         barY,
         barWidth,
         barHeight,
         PROGRESS_OUTLINE_RADIUS,
         ColorUtils.replaceAlpha(accent, (int)(PROGRESS_OUTLINE_ALPHA * visibility)),
         1.0F
      );
      String percentText = Math.round(progress * PERCENT_SCALE) + "%";
      Fonts.SUS_MEDIUM
         .get(PERCENT_TEXT_SIZE)
         .drawStringVerticallyCentered(
            percentText,
            barX + barWidth + PERCENT_X_GAP,
            barY + barHeight / 2.0F,
            theme.white(alpha)
         );
   }

   public static void render(sg.GeometryDashGame game, float partialTick) {
      float visibility = game.getTransitionProgress(partialTick);
      if (!(visibility <= VISIBILITY_THRESHOLD)) {
         theme.updateMaterialStyle(visibility);
         int accent = ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);
         int alpha = (int)(RENDER_ALPHA_SCALE * visibility);
         if (game.getAttemptCount() != lastAttempt) {
            lastAttempt = game.getAttemptCount();
            attemptPulseAnimation.snapTo(1.0F);
         }

         attemptPulseAnimation.animateTo(0.0F);
         bossBarOffsetAnimation.animateTo(bossBarOffset());
         progressAnimation.animateTo(game.getProgress());
         renderProgress(game, visibility, accent, alpha);
         renderStatusCard(game, visibility, accent, alpha);
         renderPanelLabels(game, visibility, partialTick, accent);
         renderFeedback(game, visibility, accent);
      }
   }

   private static void renderPanelLabels(
      sg.GeometryDashGame game, float visibility, float partialTick, int accent
   ) {
      for (sg.GeometryDashGame.Panel panel : game.getPanels()) {
         if (!Float.isNaN(panel.screenX)) {
            float hoverProgress = Mth.lerp(partialTick, panel.previousHoverProgress, panel.hoverProgress);
            float clickProgress = Mth.lerp(partialTick, panel.previousClickProgress, panel.clickProgress);
            float highlight = Math.max(
               panel.isSelected() ? ACTIVE_PANEL_MIN_HIGHLIGHT : 0.0F, Math.max(hoverProgress, clickProgress)
            );
            String text = panel.getLabel();
            float textSize = PANEL_TEXT_SIZE;
            float textWidth = Fonts.SUS_MEDIUM.get(textSize).stringWidth(text);
            int color = ColorUtils.replaceAlpha(
               ColorUtils.lerp(theme.subduedTextColor(255), accent, highlight), (int)(PANEL_ALPHA_SCALE * visibility)
            );
            Fonts.SUS_MEDIUM
               .get(textSize)
               .drawString(
                  text,
                  panel.screenX - textWidth / 2.0F,
                  panel.screenY - textSize / 2.0F - clickProgress * PANEL_CLICK_LIFT,
                  color
               );
         }
      }
   }

   private static float bossBarOffset() {
      Minecraft minecraft = Minecraft.getInstance();
      int bossCount = 0;

      try {
         int maximumBossBarY = minecraft.getWindow().getGuiScaledHeight() / 3;

         for (LerpingBossEvent bossEvent : minecraft.gui.getBossOverlay().britvaEvents()) {
            if (BOSS_BAR_TOP_INSET + BOSS_BAR_ROW_HEIGHT * ++bossCount >= maximumBossBarY) {
               break;
            }
         }
      } catch (Throwable ignored) {
         return 0.0F;
      }

      return bossCount == 0 ? 0.0F : BOSS_OFFSET_ROW_HEIGHT * bossCount + BOSS_OFFSET_PADDING;
   }
}
