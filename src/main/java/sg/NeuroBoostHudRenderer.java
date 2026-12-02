package sg;

import britva.client.module.api.HudElementModule;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.rotation.neural.RotationRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class NeuroBoostHudRenderer {
   private static final ThemeRenderer themeRenderer = new ThemeRenderer();
   private static final float floatValue3 = 182.0F;
   private static final float floatValue7 = 13.0F;
   private static final float floatValue6 = 10.0F;
   private static final float floatValue4 = 10.0F;
   private static final float floatValue2 = 6.0F;
   private static final float floatValue = 3.0F;
   private static float animatedX = sg.NeuroBoostHudRenderer.DEFAULT_X;
   private static float animatedY = sg.NeuroBoostHudRenderer.DEFAULT_Y;
   private static boolean positionInitialized;
   private static final float MIN_ALPHA = 0.01F;
   private static final float ALPHA_SCALE = 255.0F;
   private static final float PANEL_HEIGHT = 152.0F;
   private static final float PLACEMENT_PANEL_WIDTH = 182.0F;
   private static final float FILL_PANEL_WIDTH = 182.0F;
   private static final float FILL_PANEL_RADIUS = 8.0F;
   private static final float OUTLINE_PANEL_WIDTH = 182.0F;
   private static final float OUTLINE_PANEL_RADIUS = 8.0F;
   private static final float OUTLINE_ALPHA = 60.0F;
   private static final float TITLE_FONT_SIZE = 9.0F;
   private static final String TITLE = "НейроБуст";
   private static final float TITLE_LEFT_PADDING = 10.0F;
   private static final float TITLE_TOP_PADDING = 12.0F;
   private static final String PAUSED_LABEL = "пауза";
   private static final float STATUS_FONT_SIZE = 7.0F;
   private static final float STATUS_PANEL_WIDTH = 182.0F;
   private static final float STATUS_RIGHT_PADDING = 10.0F;
   private static final float STATUS_MEASURE_FONT_SIZE = 7.0F;
   private static final float STATUS_TOP_PADDING = 12.0F;
   private static final float STATS_TOP_PADDING = 26.0F;
   private static final String SCORE_LABEL = "Счёт";
   private static final String ACCURACY_LABEL = "Точность";
   private static final String STREAK_LABEL = "Серия";
   private static final String HEALTH_LABEL = "Здоровье";
   private static final String OPPONENT_LABEL = "Противник";
   private static final String TACTIC_LABEL = "Тактика";
   private static final String SUPPLY_LABEL = "Запас";
   private static final String ACTION_LABEL = "Приём";
   private static final String WINS_DEATHS_LABEL = "Побед / смертей";
   private static final String FRAMES_LABEL = "Кадров";
   private static final float RECORDER_STATUS_FONT_SIZE = 6.5F;
   private static final float RECORDER_STATUS_LEFT_PADDING = 10.0F;
   private static final float RECORDER_STATUS_ALPHA = 0.8F;
   private static final float PLACEMENT_INITIAL_X = 10.0F;
   private static final float PLACEMENT_INITIAL_Y = 10.0F;
   private static final float PLACEMENT_LEFT_LIMIT = 3.0F;
   private static final float PLACEMENT_LEFT_PROBE = 3.0F;
   private static final float PLACEMENT_LEFT_X = 3.0F;
   private static final float PLACEMENT_VERTICAL_GAP = 6.0F;
   private static final float PLACEMENT_BOTTOM_PADDING = 10.0F;
   private static final float PLACEMENT_NEW_COLUMN_Y = 10.0F;
   private static final float PLACEMENT_HORIZONTAL_GAP = 6.0F;
   private static final float PLACEMENT_RIGHT_PADDING = 10.0F;
   private static final float PLACEMENT_RESET_X = 10.0F;
   private static final float PLACEMENT_RESET_Y = 10.0F;
   private static final float POSITION_X_LERP = 0.25F;
   private static final float POSITION_Y_LERP = 0.25F;
   private static final double HUD_COORDINATE_SCALE = 2.0;
   private static final float OVERLAP_RIGHT_MARGIN = 6.0F;
   private static final float OVERLAP_LEFT_MARGIN = 6.0F;
   private static final float OVERLAP_BOTTOM_MARGIN = 6.0F;
   private static final float OVERLAP_TOP_MARGIN = 6.0F;
   private static final float STAT_LABEL_FONT_SIZE = 7.0F;
   private static final float STAT_LEFT_PADDING = 10.0F;
   private static final float ACCENT_VALUE_FONT_SIZE = 8.0F;
   private static final float VALUE_FONT_SIZE = 7.0F;
   private static final float STAT_PANEL_WIDTH = 182.0F;
   private static final float STAT_RIGHT_PADDING = 10.0F;
   private static final float ACCENT_MEASURE_FONT_SIZE = 8.0F;
   private static final float VALUE_MEASURE_FONT_SIZE = 7.0F;
   private static final float STAT_ROW_HEIGHT = 13.0F;
   private static final float LABEL_FOCUS_THRESHOLD = 0.5F;
   private static final int IDLE_PANEL_LABEL_COLOR = -1512193;
   private static final float PANEL_LABEL_ALPHA_SCALE = 255.0F;
   private static final float PANEL_LABEL_BASE_FONT_SIZE = 9.0F;
   private static final float DEFAULT_X = 10.0F;
   private static final float DEFAULT_Y = 10.0F;

   private static float[] findHudPosition(float width, float height) {
      Minecraft minecraft = Minecraft.getInstance();
      float screenWidth = minecraft.getWindow().getGuiScaledWidth();
      float screenHeight = minecraft.getWindow().getGuiScaledHeight();
      float x = PLACEMENT_INITIAL_X;
      float y = PLACEMENT_INITIAL_Y;

      for (int attempt = 0; attempt < 8; attempt++) {
         float[] overlap = findOverlap(x, y, width, height);
         if (overlap == null) {
            break;
         }

         if (x > PLACEMENT_LEFT_LIMIT && findOverlap(PLACEMENT_LEFT_PROBE, y, width, height) == null) {
            x = PLACEMENT_LEFT_X;
            break;
         }

         y = overlap[3] + PLACEMENT_VERTICAL_GAP;
         if (y + height > screenHeight - PLACEMENT_BOTTOM_PADDING) {
            y = PLACEMENT_NEW_COLUMN_Y;
            x = overlap[2] + PLACEMENT_HORIZONTAL_GAP;
            if (x + width > screenWidth - PLACEMENT_RIGHT_PADDING) {
               x = PLACEMENT_RESET_X;
               y = PLACEMENT_RESET_Y;
               break;
            }
         }
      }

      if (!positionInitialized) {
         animatedX = x;
         animatedY = y;
         positionInitialized = true;
      } else {
         animatedX = Mth.lerp(POSITION_X_LERP, animatedX, x);
         animatedY = Mth.lerp(POSITION_Y_LERP, animatedY, y);
      }

      return new float[]{animatedX, animatedY};
   }

   private static float[] findOverlap(float x, float y, float width, float height) {
      float coordinateScale = (float)(HUD_COORDINATE_SCALE / Minecraft.getInstance().getWindow().getGuiScale());
      float hudScale = sg.HudEditor.getInstance().getLocalHudScale();

      for (sg.HudDraggable draggable : sg.HudEditor.getInstance().getDraggables()) {
         if (draggable instanceof HudElementModule module && module.isVisibleOrFading()) {
            sg.HudDragState dragState = module.getDragState();
            float left = dragState.getRenderX() * coordinateScale;
            float top = dragState.getRenderY() * coordinateScale;
            float right = left
               + dragState.getWidth() * hudScale * coordinateScale;
            float bottom = top
               + dragState.getHeight() * hudScale * coordinateScale;
            if (x < right + OVERLAP_RIGHT_MARGIN
               && x + width > left - OVERLAP_LEFT_MARGIN
               && y < bottom + OVERLAP_BOTTOM_MARGIN
               && y + height > top - OVERLAP_TOP_MARGIN) {
               return new float[]{left, top, right, bottom};
            }
         }
      }

      return null;
   }

   private static void drawPanelLabels(sg.CombatTrainingSession game, float alpha, float partialTick, int accentColor) {
      for (sg.CombatTrainingSession.Panel panel : game.getPanels()) {
         if (!Float.isNaN(panel.screenX)) {
            float focus = Mth.lerp(partialTick, panel.previousHoverProgress, panel.hoverProgress);
            int color = ColorUtils.replaceAlpha(
               focus > LABEL_FOCUS_THRESHOLD ? accentColor : IDLE_PANEL_LABEL_COLOR, (int)(PANEL_LABEL_ALPHA_SCALE * alpha)
            );
            Fonts.SUS_MEDIUM
               .get(PANEL_LABEL_BASE_FONT_SIZE + 2.0F * focus)
               .drawStringCenteredBoth(panel.getLabel(), panel.screenX, panel.screenY, color);
         }
      }
   }

   public static void render(sg.CombatTrainingSession game, float partialTick) {
      float alpha = game.getTransitionProgress(partialTick);
      if (alpha <= MIN_ALPHA) {
         positionInitialized = false;
      } else {
         themeRenderer.updateMaterialStyle(alpha);
         int accentColor = ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);
         int opacity = (int)(ALPHA_SCALE * alpha);
         drawStats(game, alpha, accentColor, opacity);
         drawPanelLabels(game, alpha, partialTick, accentColor);
      }
   }

   private static void drawStats(sg.CombatTrainingSession game, float alpha, int accentColor, int opacity) {
      sg.CombatTrainingSession.Stats stats = game.getStats();
      float height = PANEL_HEIGHT;
      float[] position = findHudPosition(PLACEMENT_PANEL_WIDTH, height);
      float x = position[0];
      float y = position[1];
      sg.ShaderGuiDrawing.Rounded.draw(
         x, y, FILL_PANEL_WIDTH, height, FILL_PANEL_RADIUS, themeRenderer.panelFill(opacity)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         OUTLINE_PANEL_WIDTH,
         height,
         OUTLINE_PANEL_RADIUS,
         ColorUtils.replaceAlpha(accentColor, (int)(OUTLINE_ALPHA * alpha)),
         1.0F
      );
      Fonts.SUS_MEDIUM
         .get(TITLE_FONT_SIZE)
         .drawStringVerticallyCentered(TITLE, x + TITLE_LEFT_PADDING, y + TITLE_TOP_PADDING, ColorUtils.replaceAlpha(accentColor, opacity));
      String status = game.isRunning() ? game.getDifficultyLabel() : PAUSED_LABEL;
      Fonts.SUS_MEDIUM
         .get(STATUS_FONT_SIZE)
         .drawStringVerticallyCentered(
            status,
            x + STATUS_PANEL_WIDTH - STATUS_RIGHT_PADDING - Fonts.SUS_MEDIUM.get(STATUS_MEASURE_FONT_SIZE).stringWidth(status),
            y + STATUS_TOP_PADDING,
            themeRenderer.subduedTextColor(opacity)
         );
      float rowY = y + STATS_TOP_PADDING;
      rowY = drawStatRow(
         x,
         rowY,
         SCORE_LABEL,
         String.valueOf(stats.score),
         opacity,
         accentColor,
         true
      );
      rowY = drawStatRow(
         x,
         rowY,
         ACCURACY_LABEL,
         stats.getHitAccuracyPercent() + "%",
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         STREAK_LABEL,
         stats.hitStreak + " / " + stats.bestHitStreak,
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         HEALTH_LABEL,
         (int)Math.ceil(game.getPlayerHealth()) + " / " + (int)game.getPlayerMaximumHealth(),
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         OPPONENT_LABEL,
         game.getBotVitalsLabel(),
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         TACTIC_LABEL,
         game.getBotTacticLabel(),
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         SUPPLY_LABEL,
         game.getBotSuppliesLabel(),
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         ACTION_LABEL,
         game.getBotAttackStyleLabel(),
         opacity,
         accentColor,
         false
      );
      rowY = drawStatRow(
         x,
         rowY,
         WINS_DEATHS_LABEL,
         stats.botsDefeated + " / " + stats.playerDefeats,
         opacity,
         accentColor,
         false
      );
      RotationRecorder recorder = game.getRotationRecorder();
      rowY = drawStatRow(
         x,
         rowY,
         FRAMES_LABEL,
         String.valueOf(recorder.getRecordedFrameCount()),
         opacity,
         accentColor,
         false
      );
      if (!recorder.getStatus().isEmpty()) {
         Fonts.SUS_MEDIUM
            .get(RECORDER_STATUS_FONT_SIZE)
            .drawStringVerticallyCentered(
               recorder.getStatus(),
               x + RECORDER_STATUS_LEFT_PADDING,
               rowY,
               themeRenderer.subduedTextColor((int)(opacity * RECORDER_STATUS_ALPHA))
            );
      }
   }

   private static float drawStatRow(
      float x,
      float y,
      String label,
      String value,
      int opacity,
      int accentColor,
      boolean accentValue
   ) {
      Fonts.SUS_MEDIUM
         .get(STAT_LABEL_FONT_SIZE)
         .drawStringVerticallyCentered(label, x + STAT_LEFT_PADDING, y, themeRenderer.subduedTextColor(opacity));
      Fonts.SUS_MEDIUM
         .get(accentValue ? ACCENT_VALUE_FONT_SIZE : VALUE_FONT_SIZE)
         .drawStringVerticallyCentered(
            value,
            x + STAT_PANEL_WIDTH - STAT_RIGHT_PADDING - Fonts.SUS_MEDIUM.get(accentValue ? ACCENT_MEASURE_FONT_SIZE : VALUE_MEASURE_FONT_SIZE).stringWidth(value),
            y,
            accentValue
               ? ColorUtils.replaceAlpha(accentColor, opacity)
               : themeRenderer.white(opacity)
         );
      return y + STAT_ROW_HEIGHT;
   }

   private NeuroBoostHudRenderer() {
   }
}
