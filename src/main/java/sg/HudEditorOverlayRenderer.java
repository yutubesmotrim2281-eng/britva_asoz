package sg;

public final class HudEditorOverlayRenderer {
   private static final String[][] HELP_ROWS = new String[][]{
      {sg.HudEditorOverlayRenderer.HELP_CONTEXT_MOUSE_KEY, "", "", sg.HudEditorOverlayRenderer.HELP_CONTEXT_DESCRIPTION},
      {sg.HudEditorOverlayRenderer.HELP_SCALE_MODIFIER_KEY, sg.HudEditorOverlayRenderer.HELP_SCALE_MOUSE_KEY, "", sg.HudEditorOverlayRenderer.HELP_SCALE_DESCRIPTION},
      {sg.HudEditorOverlayRenderer.HELP_SELECT_MODIFIER_KEY, sg.HudEditorOverlayRenderer.HELP_SELECT_MOUSE_KEY, "", sg.HudEditorOverlayRenderer.HELP_SELECT_DESCRIPTION},
      {sg.HudEditorOverlayRenderer.HELP_GROUP_MODIFIER_KEY, sg.HudEditorOverlayRenderer.HELP_GROUP_SHIFT_KEY, sg.HudEditorOverlayRenderer.HELP_GROUP_MOUSE_KEY, sg.HudEditorOverlayRenderer.HELP_GROUP_DESCRIPTION},
      {sg.HudEditorOverlayRenderer.HELP_SNAP_MODIFIER_KEY, sg.HudEditorOverlayRenderer.HELP_SNAP_MOUSE_KEY, "", sg.HudEditorOverlayRenderer.HELP_SNAP_DESCRIPTION},
      {sg.HudEditorOverlayRenderer.HELP_UNGROUP_MODIFIER_KEY, sg.HudEditorOverlayRenderer.HELP_UNGROUP_MOUSE_KEY, sg.HudEditorOverlayRenderer.HELP_UNGROUP_DELETE_KEY, sg.HudEditorOverlayRenderer.HELP_UNGROUP_DESCRIPTION}
   };
   public static final String RESTORE_LABEL = "Вернуть элементы на экран";
   public static final String HELP_TITLE = "Правка худа";
   public static final String RESET_LABEL = "Сбросить худ";
   public static final String RESET_CONFIRM_LABEL = "Нажми ещё раз — сбросить всё";
   public static final String RESET_SUCCESS_LABEL = "Худ сброшен";
   public static sg.PathStrokeParameters SELECTION_PATH_PARAMETERS = new sg.PathStrokeParameters(
      sg.HudEditorOverlayRenderer.SELECTION_PATH_WIDTH,
      sg.HudEditorOverlayRenderer.SELECTION_PATH_DASH,
      sg.HudEditorOverlayRenderer.SELECTION_PATH_GAP,
      sg.HudEditorOverlayRenderer.SELECTION_PATH_COLOR,
      3,
      0.0F,
      0.0F,
      0.0F,
      sg.HudEditorOverlayRenderer.SELECTION_PATH_BAND,
      0.0F,
      sg.HudEditorOverlayRenderer.SELECTION_PATH_SHEEN,
      0.0F
   );
   public static final sg.ContourAnimationParameters SELECTION_CONTOUR_PARAMETERS = new sg.ContourAnimationParameters(
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_OFFSET,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_WIDTH,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_PERIOD,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_FILL,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_GLOW,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_GLOW_RADIUS,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_UNDER,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_BAND,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_BEND,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_CHROMA,
      sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_MARCH_MILLIS
   );
   public static final float CONTROL_HEIGHT = 22.0F;
   private static final float MIN_SHADOW_ALPHA = 0.01F;
   private static final float SHADOW_Y_GAIN = 4.0F;
   private static final float SHADOW_BLUR_GAIN = 12.0F;
   private static final int SHADOW_COLOR = 1929379840;
   private static final float MIN_CONTOUR_ALPHA = 0.01F;
   private static final float MIN_PATH_ALPHA = 0.01F;
   private static final long PATH_TIME_WRAP_MILLIS = 600000L;
   private static final float PATH_MILLIS_PER_SECOND = 1000.0F;
   private static final float PATH_MARCH_SPEED = 11.0F;
   private static final float MIN_SELECTION_ALPHA = 0.01F;
   private static final float SELECTION_EXPANSION = 2.5F;
   private static final float SELECTION_ACCENT_ALPHA = 0.9F;
   private static final float MIN_SAFE_AREA_ALPHA = 0.01F;
   private static final float SAFE_AREA_MARGIN = 6.0F;
   private static final float SAFE_AREA_RADIUS = 8.0F;
   private static final int SAFE_AREA_FILL_COLOR = 184549375;
   private static final float SAFE_AREA_STROKE_RADIUS = 8.0F;
   private static final int SAFE_AREA_STROKE_COLOR = 872415231;
   private static final float CENTER_GRID_ACCENT_ALPHA = 0.3F;
   private static final int GRID_COLOR = 452984831;
   private static final float GRID_X_DIVISOR = 4.0F;
   private static final float GRID_Y_DIVISOR = 4.0F;
   private static final float GRID_X_OFFSET = 0.25F;
   private static final float GRID_VERTICAL_WIDTH = 0.5F;
   private static final float GRID_Y_OFFSET = 0.25F;
   private static final float GRID_HORIZONTAL_HEIGHT = 0.5F;
   private static final float MIN_GUIDE_ALPHA = 0.01F;
   private static final float GUIDE_MARGIN = 6.0F;
   private static final float MIN_HELP_ALPHA = 0.01F;
   private static final float HELP_ROW_HEIGHT = 13.0F;
   private static final float HELP_HEADER_HEIGHT = 14.0F;
   private static final float HELP_MEASURE_FONT_SIZE = 6.2F;
   private static final float HELP_SHORTCUT_COLUMN_GAP = 8.0F;
   private static final float HELP_CONTENT_LEFT_PADDING = 12.0F;
   private static final float HELP_PANEL_RIGHT_PADDING = 8.0F;
   private static final float HELP_ROWS_PADDING = 8.0F;
   private static final float HELP_PANEL_TOP_PADDING = 12.0F;
   private static final float HELP_ENTRANCE_Y_GAIN = 8.0F;
   private static final float HELP_BASE_SCALE = 0.96F;
   private static final float HELP_SCALE_GAIN = 0.04F;
   private static final float HELP_HEADER_TOP = 4.0F;
   private static final float HELP_TITLE_SLANT = 0.012F;
   private static final String HELP_PANEL_TITLE = "Правка худа";
   private static final float HELP_TITLE_LEFT_PADDING = 4.0F;
   private static final float HELP_TITLE_LEFT_OFFSET = 6.0F;
   private static final float HELP_TITLE_FONT_SIZE = 6.4F;
   private static final float HELP_ICON_RIGHT_PADDING = 4.0F;
   private static final float HELP_ICON_RIGHT_OFFSET = 6.0F;
   private static final float HELP_ICON_RIGHT_ADVANCE = 7.2F;
   private static final float HELP_ICON_SIZE = 7.2F;
   private static final float HELP_ROWS_TOP_PADDING = 8.0F;
   private static final float HELP_ROWS_LEFT = 4.0F;
   private static final float HELP_ROWS_WIDTH_PADDING = 8.0F;
   private static final float HELP_FIRST_ROW_TOP = 4.0F;
   private static final float HELP_KEY_LEFT_PADDING = 4.0F;
   private static final float HELP_KEY_LEFT_OFFSET = 6.0F;
   private static final float HELP_DESCRIPTION_LEFT_PADDING = 4.0F;
   private static final float HELP_DESCRIPTION_LEFT_OFFSET = 6.0F;
   private static final String SHORTCUT_WIDTH_SEPARATOR = "+";
   private static final float SHORTCUT_WIDTH_FONT_SIZE = 5.3F;
   private static final float SHORTCUT_SEPARATOR_WIDTH_GAP = 4.0F;
   private static final String SHORTCUT_DRAW_SEPARATOR = "+";
   private static final float SHORTCUT_DRAW_FONT_SIZE = 5.3F;
   private static final int SHORTCUT_SEPARATOR_COLOR = -7566191;
   private static final String SHORTCUT_SEPARATOR_MEASURE = "+";
   private static final float SHORTCUT_SEPARATOR_MEASURE_FONT_SIZE = 5.3F;
   private static final float HELP_DESCRIPTION_FONT_SIZE = 6.2F;
   private static final int HELP_DESCRIPTION_COLOR = -4210752;
   private static final String CONFIRM_RESET_TEXT = "Нажми ещё раз — сбросить всё";
   private static final String RESET_COMPLETE_TEXT = "Худ сброшен";
   private static final String RESET_BUTTON_TEXT = "Сбросить худ";
   private static final float RESET_BUTTON_WIDTH_PADDING = 32.0F;
   private static final float RESET_BUTTON_MEASURE_FONT_SIZE = 6.2F;
   private static final float MIN_HIDDEN_WIDGET_ALPHA = 0.01F;
   private static final float HIDDEN_WIDGET_ALPHA_BASE = 0.42F;
   private static final float HIDDEN_WIDGET_HOVER_GAIN = 0.28F;
   private static final float HIDDEN_WIDGET_ICON_SIZE = 7.0F;
   private static final float HIDDEN_WIDGET_FONT_SIZE = 6.2F;
   private static final float HIDDEN_WIDGET_MIN_TEXT_WIDTH = 8.0F;
   private static final float HIDDEN_WIDGET_TEXT_GAP = 3.0F;
   private static final float HIDDEN_WIDGET_TEXT_RIGHT_PADDING = 12.0F;
   private static final float HIDDEN_WIDGET_CONTENT_GAP = 3.0F;
   private static final int HIDDEN_WIDGET_ICON_COLOR = -4210752;
   private static final float HIDDEN_WIDGET_DRAW_TEXT_GAP = 3.0F;
   private static final int HIDDEN_WIDGET_TEXT_COLOR = -4210752;
   private static final float RESTORE_BUTTON_WIDTH_PADDING = 32.0F;
   private static final String RESTORE_WIDTH_LABEL = "Вернуть элементы на экран";
   private static final float RESTORE_BUTTON_MEASURE_FONT_SIZE = 6.2F;
   private static final float MIN_RESTORE_BUTTON_ALPHA = 0.01F;
   private static final float RESTORE_BUTTON_PIVOT_Y = 11.0F;
   private static final float RESTORE_BUTTON_BASE_SCALE = 0.94F;
   private static final float RESTORE_BUTTON_SCALE_GAIN = 0.06F;
   private static final float RESTORE_BUTTON_HEIGHT = 22.0F;
   private static final float RESTORE_BUTTON_LEFT_PADDING = 4.0F;
   private static final float RESTORE_BUTTON_TOP_PADDING = 4.0F;
   private static final float RESTORE_BUTTON_WIDTH_PADDING_INNER = 8.0F;
   private static final float RESTORE_BUTTON_INNER_HEIGHT = 14.0F;
   private static final float MIN_RESTORE_HOVER = 0.01F;
   private static final float RESTORE_BUTTON_HOVER_RADIUS = 4.5F;
   private static final int RESTORE_BUTTON_HOVER_COLOR = 268435455;
   private static final float RESTORE_BUTTON_CENTER_Y = 11.0F;
   private static final float RESTORE_ICON_GLOW_GAIN = 0.8F;
   private static final float RESTORE_ICON_LEFT = 6.0F;
   private static final float RESTORE_ICON_SIZE = 8.0F;
   private static final String RESTORE_BUTTON_TEXT = "Вернуть элементы на экран";
   private static final float RESTORE_TEXT_LEFT_OFFSET = 6.0F;
   private static final float RESTORE_TEXT_ICON_ADVANCE = 8.0F;
   private static final float RESTORE_TEXT_GAP = 4.0F;
   private static final float RESTORE_BUTTON_FONT_SIZE = 6.2F;
   private static final String HELP_CONTEXT_MOUSE_KEY = "ПКМ";
   private static final String HELP_CONTEXT_DESCRIPTION = "настройки окна";
   private static final String HELP_SCALE_MODIFIER_KEY = "Ctrl";
   private static final String HELP_SCALE_MOUSE_KEY = "Колесо";
   private static final String HELP_SCALE_DESCRIPTION = "размер всего худа  ·  Ctrl + СКМ — сброс";
   private static final String HELP_SELECT_MODIFIER_KEY = "Ctrl";
   private static final String HELP_SELECT_MOUSE_KEY = "ЛКМ";
   private static final String HELP_SELECT_DESCRIPTION = "выделить";
   private static final String HELP_GROUP_MODIFIER_KEY = "Ctrl";
   private static final String HELP_GROUP_SHIFT_KEY = "Shift";
   private static final String HELP_GROUP_MOUSE_KEY = "ЛКМ";
   private static final String HELP_GROUP_DESCRIPTION = "связать в группу";
   private static final String HELP_SNAP_MODIFIER_KEY = "Shift";
   private static final String HELP_SNAP_MOUSE_KEY = "ЛКМ";
   private static final String HELP_SNAP_DESCRIPTION = "сетка привязки";
   private static final String HELP_UNGROUP_MODIFIER_KEY = "Ctrl";
   private static final String HELP_UNGROUP_MOUSE_KEY = "ЛКМ";
   private static final String HELP_UNGROUP_DELETE_KEY = "Del";
   private static final String HELP_UNGROUP_DESCRIPTION = "разгруппировать";
   private static final float SELECTION_PATH_WIDTH = 1.6F;
   private static final float SELECTION_PATH_DASH = 7.0F;
   private static final float SELECTION_PATH_GAP = 4.5F;
   private static final int SELECTION_PATH_COLOR = -218103809;
   private static final float SELECTION_PATH_BAND = 2.6F;
   private static final float SELECTION_PATH_SHEEN = 0.32F;
   private static final float SELECTION_CONTOUR_OFFSET = 1.3F;
   private static final float SELECTION_CONTOUR_WIDTH = 1.6F;
   private static final float SELECTION_CONTOUR_PERIOD = 11.0F;
   private static final float SELECTION_CONTOUR_FILL = 0.6F;
   private static final float SELECTION_CONTOUR_GLOW = 0.22F;
   private static final float SELECTION_CONTOUR_GLOW_RADIUS = 2.2F;
   private static final float SELECTION_CONTOUR_UNDER = 0.35F;
   private static final float SELECTION_CONTOUR_BAND = 7.0F;
   private static final float SELECTION_CONTOUR_BEND = 3.4F;
   private static final float SELECTION_CONTOUR_CHROMA = 0.3F;
   private static final long SELECTION_CONTOUR_MARCH_MILLIS = 1000L;

   public static float resetButtonWidth(sg.UiRenderBackend renderer, String label) {
      return RESET_BUTTON_WIDTH_PADDING + renderer.textWidth(label, RESET_BUTTON_MEASURE_FONT_SIZE);
   }

   private HudEditorOverlayRenderer() {
   }

   public static void drawSelectionContour(
      sg.UiRenderBackend renderer,
      sg.UiContourGeometry contour,
      float scale,
      float alpha,
      float bendFraction
   ) {
      if (!(alpha <= MIN_CONTOUR_ALPHA) && contour.contourCount() != 0) {
         float phase = (float)(sg.UiAnimationClock.millis() % SELECTION_CONTOUR_PARAMETERS.marchMs()) / (float)SELECTION_CONTOUR_PARAMETERS.marchMs();
         renderer.drawAnimatedContour(contour, SELECTION_CONTOUR_PARAMETERS, scale, alpha, bendFraction, phase);
      }
   }

   public static float drawHelpPanel(sg.UiRenderBackend renderer, float screenWidth, float top, float alpha) {
      if (alpha <= MIN_HELP_ALPHA) {
         return top;
      }

      float rowHeight = HELP_ROW_HEIGHT;
      float headerHeight = HELP_HEADER_HEIGHT;
      float maxShortcutWidth = 0.0F;
      float maxDescriptionWidth = 0.0F;

      for (String[] measuredRow : HELP_ROWS) {
         maxShortcutWidth = Math.max(maxShortcutWidth, shortcutWidth(renderer, measuredRow));
         maxDescriptionWidth = Math.max(maxDescriptionWidth, renderer.textWidth(measuredRow[3], HELP_MEASURE_FONT_SIZE));
      }

      float shortcutsColumnWidth = maxShortcutWidth + HELP_SHORTCUT_COLUMN_GAP;
      float contentWidth = HELP_CONTENT_LEFT_PADDING + shortcutsColumnWidth + maxDescriptionWidth;
      float panelWidth = HELP_PANEL_RIGHT_PADDING + contentWidth;
      float rowsHeight = HELP_ROWS_PADDING + HELP_ROWS.length * rowHeight;
      float panelHeight = HELP_PANEL_TOP_PADDING + headerHeight + rowsHeight;
      float x = screenWidth / 2.0F - panelWidth / 2.0F;
      float y = top - (1.0F - alpha) * HELP_ENTRANCE_Y_GAIN;
      renderer.pushScale(screenWidth / 2.0F, y, HELP_BASE_SCALE + HELP_SCALE_GAIN * alpha);
      float initialAlpha = renderer.alpha();
      renderer.setAlpha(initialAlpha * alpha);
      sg.HudWidgetPrimitives.renderBackground(
         renderer, x, y, panelWidth, panelHeight
      );
      float headerY = y + HELP_HEADER_TOP + headerHeight / 2.0F;
      float initialSlant = renderer.textSlant();
      renderer.setTextSlant(HELP_TITLE_SLANT);
      sg.HudWidgetPrimitives.renderText(renderer, HELP_PANEL_TITLE, x + HELP_TITLE_LEFT_PADDING + HELP_TITLE_LEFT_OFFSET, headerY, HELP_TITLE_FONT_SIZE, -1);
      renderer.setTextSlant(initialSlant);
      sg.HudWidgetPrimitives.renderIcon(
         renderer,
         114,
         x + panelWidth - HELP_ICON_RIGHT_PADDING - HELP_ICON_RIGHT_OFFSET - HELP_ICON_RIGHT_ADVANCE,
         headerY,
         HELP_ICON_SIZE,
         sg.UiTheme.accentColor
      );
      float rowsY = y + HELP_ROWS_TOP_PADDING + headerHeight;
      sg.HudWidgetPrimitives.renderContent(
         renderer,
         x + HELP_ROWS_LEFT,
         rowsY,
         panelWidth - HELP_ROWS_WIDTH_PADDING,
         rowsHeight,
         1.0F
      );
      float rowY = rowsY + HELP_FIRST_ROW_TOP;

      for (String[] drawnRow : HELP_ROWS) {
         drawHelpRow(
            renderer,
            drawnRow,
            x + HELP_KEY_LEFT_PADDING + HELP_KEY_LEFT_OFFSET,
            x + HELP_DESCRIPTION_LEFT_PADDING + HELP_DESCRIPTION_LEFT_OFFSET + shortcutsColumnWidth,
            rowY + rowHeight / 2.0F
         );
         rowY += rowHeight;
      }

      renderer.setAlpha(initialAlpha);
      renderer.popTransform();
      return y + panelHeight;
   }

   public static void drawSelectionStroke(
      sg.UiRenderBackend renderer,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      if (!(alpha <= MIN_SELECTION_ALPHA)) {
         float expansion = SELECTION_EXPANSION * alpha;
         renderer.drawRoundedStroke(
            x - expansion,
            y - expansion,
            width + expansion * 2.0F,
            height + expansion * 2.0F,
            radius + expansion,
            2.0F,
            sg.UiTheme.multiplyAlpha(sg.UiTheme.accentColor, SELECTION_ACCENT_ALPHA * alpha)
         );
      }
   }

   public static float restoreButtonWidth(sg.UiRenderBackend renderer) {
      return RESTORE_BUTTON_WIDTH_PADDING + renderer.textWidth(RESTORE_WIDTH_LABEL, RESTORE_BUTTON_MEASURE_FONT_SIZE);
   }

   public static void drawGuides(
      sg.UiRenderBackend renderer,
      float screenWidth,
      float screenHeight,
      float alpha,
      sg.HudEditorOverlayRenderer.Guides guides,
      boolean showVertical,
      float verticalX,
      boolean showHorizontal,
      float horizontalY,
      float[] widgetBounds
   ) {
      if (alpha <= MIN_GUIDE_ALPHA) {
         guides.reset();
      } else {
         float margin = GUIDE_MARGIN;
         guides.draw(
            renderer,
            true,
            showVertical,
            verticalX,
            margin,
            screenHeight - margin * 2.0F,
            widgetBounds,
            alpha
         );
         guides.draw(
            renderer,
            false,
            showHorizontal,
            horizontalY,
            margin,
            screenWidth - margin * 2.0F,
            widgetBounds,
            alpha
         );
      }
   }

   private static void drawHelpRow(
      sg.UiRenderBackend renderer,
      String[] row,
      float shortcutX,
      float descriptionX,
      float centerY
   ) {
      float x = shortcutX;

      for (int keyIndex = 0; keyIndex < 3; keyIndex++) {
         if (!row[keyIndex].isEmpty()) {
            if (keyIndex > 0) {
               x += 2.0F;
               sg.HudWidgetPrimitives.renderText(renderer, SHORTCUT_DRAW_SEPARATOR, x, centerY, SHORTCUT_DRAW_FONT_SIZE, SHORTCUT_SEPARATOR_COLOR);
               x += renderer.textWidth(SHORTCUT_SEPARATOR_MEASURE, SHORTCUT_SEPARATOR_MEASURE_FONT_SIZE) + 2.0F;
            }

            float keyWidth = sg.HudWidgetPrimitives.measureLabelWidth(renderer, row[keyIndex]);
            sg.HudWidgetPrimitives.renderLabel(
               renderer,
               row[keyIndex],
               x + keyWidth,
               centerY,
               1.0F
            );
            x += keyWidth;
         }
      }

      sg.HudWidgetPrimitives.renderText(renderer, row[3], descriptionX, centerY, HELP_DESCRIPTION_FONT_SIZE, HELP_DESCRIPTION_COLOR);
   }

   public static void drawWidgetShadow(
      sg.UiRenderBackend renderer,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float alpha
   ) {
      if (!(alpha <= MIN_SHADOW_ALPHA)) {
         renderer.drawBlurredRoundedRect(
            x,
            y + SHADOW_Y_GAIN * alpha,
            width,
            height,
            radius,
            SHADOW_BLUR_GAIN * alpha,
            sg.UiTheme.multiplyAlpha(SHADOW_COLOR, alpha)
         );
      }
   }

   public static void drawHiddenWidget(
      sg.UiRenderBackend renderer,
      float x,
      float y,
      float width,
      float height,
      String title,
      float hover,
      float alpha
   ) {
      if (!(alpha <= MIN_HIDDEN_WIDGET_ALPHA) && !(width <= 1.0F) && !(height <= 1.0F)) {
         float initialAlpha = renderer.alpha();
         renderer.setAlpha(initialAlpha * alpha * (HIDDEN_WIDGET_ALPHA_BASE + HIDDEN_WIDGET_HOVER_GAIN * hover));
         sg.HudWidgetPrimitives.renderBackground(renderer, x, y, width, height);
         float iconSize = HIDDEN_WIDGET_ICON_SIZE;
         float fontSize = HIDDEN_WIDGET_FONT_SIZE;
         String clippedTitle = sg.UiTextHelpers.ellipsize(
            renderer,
            title,
            fontSize,
            Math.max(HIDDEN_WIDGET_MIN_TEXT_WIDTH, width - iconSize - HIDDEN_WIDGET_TEXT_GAP - HIDDEN_WIDGET_TEXT_RIGHT_PADDING)
         );
         float contentWidth = iconSize
            + HIDDEN_WIDGET_CONTENT_GAP
            + renderer.textWidth(clippedTitle, fontSize);
         float contentX = x + (width - contentWidth) / 2.0F;
         float centerY = y + height / 2.0F;
         sg.HudWidgetPrimitives.renderIcon(renderer, 115, contentX, centerY, iconSize, HIDDEN_WIDGET_ICON_COLOR);
         sg.HudWidgetPrimitives.renderText(
            renderer,
            clippedTitle,
            contentX + iconSize + HIDDEN_WIDGET_DRAW_TEXT_GAP,
            centerY,
            fontSize,
            HIDDEN_WIDGET_TEXT_COLOR
         );
         renderer.setAlpha(initialAlpha);
      }
   }

   public static void drawRestoreButton(
      sg.UiRenderBackend renderer,
      float x,
      float y,
      float width,
      float alpha,
      float hover
   ) {
      if (!(alpha <= MIN_RESTORE_BUTTON_ALPHA)) {
         renderer.pushScale(x + width / 2.0F, y + RESTORE_BUTTON_PIVOT_Y, RESTORE_BUTTON_BASE_SCALE + RESTORE_BUTTON_SCALE_GAIN * alpha);
         float initialAlpha = renderer.alpha();
         renderer.setAlpha(initialAlpha * alpha);
         sg.HudWidgetPrimitives.renderBackground(renderer, x, y, width, RESTORE_BUTTON_HEIGHT);
         float innerX = x + RESTORE_BUTTON_LEFT_PADDING;
         float innerY = y + RESTORE_BUTTON_TOP_PADDING;
         float innerWidth = width - RESTORE_BUTTON_WIDTH_PADDING_INNER;
         float innerHeight = RESTORE_BUTTON_INNER_HEIGHT;
         sg.HudWidgetPrimitives.renderContent(
            renderer, innerX, innerY, innerWidth, innerHeight, 1.0F
         );
         if (hover > MIN_RESTORE_HOVER) {
            renderer.drawRoundedRect(
               innerX,
               innerY,
               innerWidth,
               innerHeight,
               RESTORE_BUTTON_HOVER_RADIUS,
               sg.UiTheme.multiplyAlpha(RESTORE_BUTTON_HOVER_COLOR, hover)
            );
         }

         float centerY = y + RESTORE_BUTTON_CENTER_Y;
         float initialGlow = renderer.glowStrength();
         renderer.setGlowStrength(1.0F + RESTORE_ICON_GLOW_GAIN * hover);
         sg.HudWidgetPrimitives.renderIcon(
            renderer, 104, innerX + RESTORE_ICON_LEFT, centerY, RESTORE_ICON_SIZE, sg.UiTheme.ensureMinimumLuminance(sg.UiTheme.accentColor)
         );
         renderer.setGlowStrength(initialGlow);
         sg.HudWidgetPrimitives.renderText(renderer, RESTORE_BUTTON_TEXT, innerX + RESTORE_TEXT_LEFT_OFFSET + RESTORE_TEXT_ICON_ADVANCE + RESTORE_TEXT_GAP, centerY, RESTORE_BUTTON_FONT_SIZE, -1);
         renderer.setAlpha(initialAlpha);
         renderer.popTransform();
      }
   }

   public static void drawSafeArea(sg.UiRenderBackend renderer, float screenWidth, float screenHeight, float alpha) {
      if (!(alpha <= MIN_SAFE_AREA_ALPHA)) {
         float margin = SAFE_AREA_MARGIN;
         float width = screenWidth - margin * 2.0F;
         float height = screenHeight - margin * 2.0F;
         renderer.drawRoundedRect(
            margin,
            margin,
            width,
            height,
            SAFE_AREA_RADIUS,
            sg.UiTheme.multiplyAlpha(SAFE_AREA_FILL_COLOR, alpha)
         );
         renderer.drawRoundedStroke(
            margin,
            margin,
            width,
            height,
            SAFE_AREA_STROKE_RADIUS,
            1.0F,
            sg.UiTheme.multiplyAlpha(SAFE_AREA_STROKE_COLOR, alpha)
         );

         for (int gridIndex = 1; gridIndex < 4; gridIndex++) {
            int gridColor = sg.UiTheme.multiplyAlpha(
               gridIndex == 2 ? sg.UiTheme.multiplyAlpha(sg.UiTheme.accentColor, CENTER_GRID_ACCENT_ALPHA) : GRID_COLOR, alpha
            );
            float gridX = margin + width * gridIndex / GRID_X_DIVISOR;
            float gridY = margin + height * gridIndex / GRID_Y_DIVISOR;
            renderer.drawRoundedRect(
               gridX - GRID_X_OFFSET, margin, GRID_VERTICAL_WIDTH, height, 0.0F, gridColor
            );
            renderer.drawRoundedRect(
               margin, gridY - GRID_Y_OFFSET, width, GRID_HORIZONTAL_HEIGHT, 0.0F, gridColor
            );
         }
      }
   }

   private static float shortcutWidth(sg.UiRenderBackend renderer, String[] row) {
      float width = 0.0F;

      for (int keyIndex = 0; keyIndex < 3; keyIndex++) {
         if (!row[keyIndex].isEmpty()) {
            if (keyIndex > 0) {
               width += renderer.textWidth(SHORTCUT_WIDTH_SEPARATOR, SHORTCUT_WIDTH_FONT_SIZE) + SHORTCUT_SEPARATOR_WIDTH_GAP;
            }

            width += sg.HudWidgetPrimitives.measureLabelWidth(renderer, row[keyIndex]);
         }
      }

      return width;
   }

   public static void drawSelectionPath(
      sg.UiRenderBackend renderer, sg.UiStrokePath path, float alpha, float scale
   ) {
      if (!(alpha <= MIN_PATH_ALPHA) && path.segmentCount() != 0) {
         float phase = (float)(sg.UiAnimationClock.millis() % PATH_TIME_WRAP_MILLIS) / PATH_MILLIS_PER_SECOND * PATH_MARCH_SPEED * scale;
         renderer.drawPathStroke(path, SELECTION_PATH_PARAMETERS, scale, phase, alpha);
      }
   }

   public static String resetLabel(int state) {
      return state == 1 ? CONFIRM_RESET_TEXT : (state == 2 ? RESET_COMPLETE_TEXT : RESET_BUTTON_TEXT);
   }

   public static final class Guides {
      private static final long Йк = 320L;
      private static final long Йр = 140L;
      private static final float йш = 12.0F;
      private final sg.HudEditorOverlayRenderer.Guides.Line verticalLine = new sg.HudEditorOverlayRenderer.Guides.Line();
      private final sg.HudEditorOverlayRenderer.Guides.Line horizontalLine = new sg.HudEditorOverlayRenderer.Guides.Line();

      void reset() {
         this.verticalLine.reset();
         this.horizontalLine.reset();
      }

      void draw(
         sg.UiRenderBackend renderer,
         boolean vertical,
         boolean active,
         float position,
         float start,
         float length,
         float[] widgetBounds,
         float alpha
      ) {
         (vertical ? this.verticalLine : this.horizontalLine)
            .draw(
               renderer,
               vertical,
               active,
               position,
               start,
               length,
               widgetBounds,
               alpha
            );
      }

      private static final class Line {
         private final sg.SpringFloatAnimation visibilityAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, 0.0F);
         private final sg.SpringFloatAnimation positionAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
         private boolean active;
         private float targetPosition = Float.NaN;
         private long activatedAt;
         private float outgoingPosition;
         private float outgoingAlpha;
         private long jumpedAt;
         private static final long NO_ACTIVATION_TIME = -4611686018427387904L;
         private static final long NO_JUMP_TIME = -4611686018427387904L;
         private static final float MIN_JUMP_VISIBILITY = 0.05F;
         private static final float JUMP_DISTANCE = 12.0F;
         private static final float MIN_POSITION_VISIBILITY = 0.05F;
         private static final float ACTIVATION_POSITION_EPSILON = 0.5F;
         private static final float OUTGOING_FADE_MILLIS = 140.0F;
         private static final float MIN_OUTGOING_ALPHA = 0.004F;
         private static final float OUTGOING_GLOW = 0.25F;
         private static final float MIN_VISIBLE_ALPHA = 0.004F;
         private static final float ACTIVATION_HIGHLIGHT_MILLIS = 320.0F;
         private static final float ACTIVATION_WHITE_GAIN = 0.55F;
         private static final float BASE_GLOW = 0.25F;
         private static final float ACTIVATION_GLOW_GAIN = 0.75F;
         private static final float ENDPOINT_RADIUS = 2.6F;
         private static final float ACTIVATION_RADIUS_GAIN = 1.4F;
         private static final float VERTICAL_LINE_X_OFFSET = 0.5F;
         private static final float VERTICAL_LINE_RADIUS = 0.5F;
         private static final float VERTICAL_GLOW_X_OFFSET = 0.5F;
         private static final float VERTICAL_GLOW_RADIUS = 0.5F;
         private static final float HORIZONTAL_LINE_Y_OFFSET = 0.5F;
         private static final float HORIZONTAL_LINE_RADIUS = 0.5F;
         private static final float HORIZONTAL_GLOW_Y_OFFSET = 0.5F;
         private static final float HORIZONTAL_GLOW_RADIUS = 0.5F;

         void reset() {
            this.active = false;
            this.visibilityAnimation.snapTo(0.0F);
            this.outgoingAlpha = 0.0F;
         }

         private static void drawAxisLine(
            sg.UiRenderBackend renderer,
            boolean vertical,
            float position,
            float start,
            float length,
            int color,
            float glow
         ) {
            if (vertical) {
               renderer.drawRoundedRect(position - VERTICAL_LINE_X_OFFSET, start, 1.0F, length, VERTICAL_LINE_RADIUS, color);
               renderer.drawRoundedGlow(
                  position - VERTICAL_GLOW_X_OFFSET, start, 1.0F, length, VERTICAL_GLOW_RADIUS, sg.UiTheme.accentColor, glow
               );
            } else {
               renderer.drawRoundedRect(start, position - HORIZONTAL_LINE_Y_OFFSET, length, 1.0F, HORIZONTAL_LINE_RADIUS, color);
               renderer.drawRoundedGlow(
                  start, position - HORIZONTAL_GLOW_Y_OFFSET, length, 1.0F, HORIZONTAL_GLOW_RADIUS, sg.UiTheme.accentColor, glow
               );
            }
         }

         void draw(
            sg.UiRenderBackend renderer,
            boolean vertical,
            boolean active,
            float position,
            float start,
            float length,
            float[] widgetBounds,
            float alpha
         ) {
            long now = sg.UiAnimationClock.millis();
            if (active) {
               float previousPosition = this.positionAnimation.value();
               if (this.visibilityAnimation.value() >= MIN_JUMP_VISIBILITY && Math.abs(position - previousPosition) > JUMP_DISTANCE) {
                  this.outgoingPosition = previousPosition;
                  this.outgoingAlpha = this.visibilityAnimation.value();
                  this.jumpedAt = now;
                  this.visibilityAnimation.snapTo(0.0F);
                  this.positionAnimation.snapTo(position);
               } else if (this.visibilityAnimation.value() < MIN_POSITION_VISIBILITY) {
                  this.positionAnimation.snapTo(position);
               }

               if (!this.active || !(Math.abs(position - this.targetPosition) <= ACTIVATION_POSITION_EPSILON)) {
                  this.activatedAt = now;
               }

               this.targetPosition = position;
            }

            this.active = active;
            float outgoingAlpha = this.outgoingAlpha * (1.0F - (float)(now - this.jumpedAt) / OUTGOING_FADE_MILLIS);
            if (outgoingAlpha > MIN_OUTGOING_ALPHA) {
               drawAxisLine(
                  renderer,
                  vertical,
                  this.outgoingPosition,
                  start,
                  length,
                  sg.UiTheme.multiplyAlpha(sg.UiTheme.accentColor, outgoingAlpha * alpha),
                  OUTGOING_GLOW * outgoingAlpha * alpha
               );
            }

            float visibleAlpha = Math.max(0.0F, Math.min(1.0F, this.visibilityAnimation.update(active ? 1.0F : 0.0F))) * alpha;
            float animatedPosition = active ? this.positionAnimation.update(position) : this.positionAnimation.value();
            if (!(visibleAlpha <= MIN_VISIBLE_ALPHA)) {
               float activationFraction = Math.max(0.0F, 1.0F - (float)(now - this.activatedAt) / ACTIVATION_HIGHLIGHT_MILLIS);
               activationFraction *= activationFraction;
               int color = sg.UiTheme.multiplyAlpha(
                  sg.UiTheme.blendArgb(sg.UiTheme.accentColor, -1, ACTIVATION_WHITE_GAIN * activationFraction), visibleAlpha
               );
               drawAxisLine(
                  renderer,
                  vertical,
                  animatedPosition,
                  start,
                  length,
                  color,
                  (BASE_GLOW + ACTIVATION_GLOW_GAIN * activationFraction) * visibleAlpha
               );
               if (widgetBounds != null) {
                  float endpointRadius = ENDPOINT_RADIUS + ACTIVATION_RADIUS_GAIN * activationFraction;
                  if (vertical) {
                     renderer.drawCenteredCircle(
                        animatedPosition, widgetBounds[1], endpointRadius, color
                     );
                     renderer.drawCenteredCircle(
                        animatedPosition,
                        widgetBounds[1] + widgetBounds[3],
                        endpointRadius,
                        color
                     );
                  } else {
                     renderer.drawCenteredCircle(
                        widgetBounds[0], animatedPosition, endpointRadius, color
                     );
                     renderer.drawCenteredCircle(
                        widgetBounds[0] + widgetBounds[2],
                        animatedPosition,
                        endpointRadius,
                        color
                     );
                  }
               }
            }
         }

         private Line() {
            this.activatedAt = NO_ACTIVATION_TIME;
            this.jumpedAt = NO_JUMP_TIME;
         }
      }
   }

   public static final class Reset {
      public static final long CONFIRM_WINDOW_MILLIS = 3000L;
      public static final long SUCCESS_DURATION_MILLIS = 1400L;
      private static final long ч弟 = 250L;
      private final sg.SpringFloatAnimation widthAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
      private final sg.SpringFloatAnimation hoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
      private final sg.SpringFloatAnimation confirmationAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      private final sg.SpringFloatAnimation successAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      private final sg.UiTextTransition labelTransition = new sg.UiTextTransition(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
      private long firstClickedAt;
      private long resetAt;
      private long lastRenderedAt;
      private float width;
      private boolean interactionLocked;
      private int state;
      private static final long NO_INITIAL_CLICK_TIME = -4611686018427387904L;
      private static final long NO_INITIAL_RESET_TIME = -4611686018427387904L;
      private static final long NO_INITIAL_RENDER_TIME = -4611686018427387904L;
      private static final long STATE_SUCCESS_MILLIS = 1400L;
      private static final long STATE_CONFIRM_MILLIS = 3000L;
      private static final long CLICK_CONFIRM_MILLIS = 3000L;
      private static final long CLEARED_CLICK_TIME = -4611686018427387904L;
      private static final long CANCELLED_CLICK_TIME = -4611686018427387904L;
      private static final long MEASURE_IDLE_MILLIS = 250L;
      private static final long RENDER_IDLE_MILLIS = 250L;
      private static final float MIN_RENDER_TIME_ALPHA = 0.01F;
      private static final float MIN_RENDER_ALPHA = 0.01F;
      private static final float BUTTON_HEIGHT = 22.0F;
      private static final float BUTTON_LEFT_PADDING = 4.0F;
      private static final float BUTTON_TOP_PADDING = 4.0F;
      private static final float BUTTON_WIDTH_PADDING = 8.0F;
      private static final float BUTTON_HEIGHT_PADDING = 8.0F;
      private static final float MIN_HOVER_ALPHA = 0.01F;
      private static final float MAX_HOVER_STATE_FRACTION = 0.99F;
      private static final float HOVER_RADIUS = 4.5F;
      private static final int HOVER_COLOR = 268435455;
      private static final float MIN_STATE_FRACTION = 0.01F;
      private static final int CONFIRM_COLOR = -42414;
      private static final int SUCCESS_COLOR = -11740828;
      private static final float MIN_COLOR_BLEND_DIVISOR = 0.001F;
      private static final float STATE_FILL_RADIUS = 4.5F;
      private static final float STATE_WHITE_TINT = 0.15F;
      private static final float STATE_HOVER_WHITE_GAIN = 0.1F;
      private static final float STATE_STROKE_RADIUS = 4.5F;
      private static final int STATE_STROKE_COLOR = 872415231;
      private static final int LABEL_BASE_COLOR = -4210752;
      private static final float MAX_RESET_ICON_SUCCESS = 0.99F;
      private static final float RESET_ICON_LEFT = 6.0F;
      private static final float RESET_ICON_SIZE = 8.0F;
      private static final float MIN_SUCCESS_ICON_ALPHA = 0.01F;
      private static final float SUCCESS_ICON_LEFT = 6.0F;
      private static final float SUCCESS_ICON_SIZE = 8.0F;
      private static final float LABEL_STATE_SLANT = 0.012F;
      private static final float LABEL_LEFT_PADDING = 6.0F;
      private static final float LABEL_ICON_ADVANCE = 8.0F;
      private static final float LABEL_ICON_GAP = 4.0F;
      private static final float LABEL_BASELINE_SIZE = 6.2F;
      private static final float LABEL_FONT_SIZE = 6.2F;
      private static final float LABEL_CLIP_MARGIN = 6.0F;

      public int state() {
         long now = sg.UiAnimationClock.millis();
         return now - this.resetAt < STATE_SUCCESS_MILLIS ? 2 : (now - this.firstClickedAt < STATE_CONFIRM_MILLIS ? 1 : 0);
      }

      public float width() {
         return this.width;
      }

      public Reset() {
         this.firstClickedAt = NO_INITIAL_CLICK_TIME;
         this.resetAt = NO_INITIAL_RESET_TIME;
         this.lastRenderedAt = NO_INITIAL_RENDER_TIME;
      }

      public float measureWidth(sg.UiRenderBackend renderer) {
         return sg.UiAnimationClock.millis() - this.lastRenderedAt > MEASURE_IDLE_MILLIS
            ? sg.HudEditorOverlayRenderer.resetButtonWidth(renderer, sg.HudEditorOverlayRenderer.resetLabel(this.interactionLocked ? this.state : this.state()))
            : this.width;
      }

      public void setInteractionEnabled(boolean enabled) {
         if (!enabled) {
            this.clearConfirmation();
         }

         this.interactionLocked = !enabled;
      }

      public float draw(
         sg.UiRenderBackend renderer,
         float centerX,
         float top,
         float alpha,
         boolean hovered
      ) {
         long now = sg.UiAnimationClock.millis();
         if (!this.interactionLocked) {
            this.state = this.state();
         }

         int state = this.state;
         String label = sg.HudEditorOverlayRenderer.resetLabel(state);
         if (now - this.lastRenderedAt > RENDER_IDLE_MILLIS) {
            this.labelTransition.setText(label);
            this.widthAnimation.snapTo(sg.HudEditorOverlayRenderer.resetButtonWidth(renderer, label));
            this.confirmationAnimation.snapTo(state == 1 ? 1.0F : 0.0F);
            this.successAnimation.snapTo(state == 2 ? 1.0F : 0.0F);
            this.hoverAnimation.snapTo(0.0F);
         }

         if (alpha > MIN_RENDER_TIME_ALPHA) {
            this.lastRenderedAt = now;
         }

         float confirmationFraction = Math.max(0.0F, Math.min(1.0F, this.confirmationAnimation.update(state == 1 ? 1.0F : 0.0F)));
         float successFraction = Math.max(0.0F, Math.min(1.0F, this.successAnimation.update(state == 2 ? 1.0F : 0.0F)));
         float hoverFraction = Math.max(0.0F, Math.min(1.0F, this.hoverAnimation.update(hovered && !this.interactionLocked ? 1.0F : 0.0F)));
         float width = this.widthAnimation.update(sg.HudEditorOverlayRenderer.resetButtonWidth(renderer, label));
         this.width = width;
         if (alpha <= MIN_RENDER_ALPHA) {
            return width;
         }

         float height = BUTTON_HEIGHT;
         float x = centerX - width / 2.0F;
         float initialAlpha = renderer.alpha();
         renderer.setAlpha(initialAlpha * alpha);
         sg.HudWidgetPrimitives.renderBackground(
            renderer, x, top, width, height
         );
         float innerX = x + BUTTON_LEFT_PADDING;
         float innerY = top + BUTTON_TOP_PADDING;
         float innerWidth = width - BUTTON_WIDTH_PADDING;
         float innerHeight = height - BUTTON_HEIGHT_PADDING;
         float stateFraction = Math.max(confirmationFraction, successFraction);
         sg.HudWidgetPrimitives.renderContent(
            renderer,
            innerX,
            innerY,
            innerWidth,
            innerHeight,
            1.0F
         );
         if (hoverFraction > MIN_HOVER_ALPHA && stateFraction < MAX_HOVER_STATE_FRACTION) {
            renderer.drawRoundedRect(
               innerX,
               innerY,
               innerWidth,
               innerHeight,
               HOVER_RADIUS,
               sg.UiTheme.multiplyAlpha(HOVER_COLOR, hoverFraction * (1.0F - stateFraction))
            );
         }

         if (stateFraction > MIN_STATE_FRACTION) {
            int stateColor = sg.UiTheme.blendArgb(CONFIRM_COLOR, SUCCESS_COLOR, successFraction / Math.max(MIN_COLOR_BLEND_DIVISOR, stateFraction));
            renderer.drawTwoColorRoundedRect(
               innerX,
               innerY,
               innerWidth,
               innerHeight,
               STATE_FILL_RADIUS,
               sg.UiTheme.multiplyAlpha(sg.UiTheme.tintTowardWhite(stateColor, STATE_WHITE_TINT + STATE_HOVER_WHITE_GAIN * hoverFraction), stateFraction),
               sg.UiTheme.multiplyAlpha(stateColor, stateFraction)
            );
            renderer.drawRoundedStroke(
               innerX,
               innerY,
               innerWidth,
               innerHeight,
               STATE_STROKE_RADIUS,
               1.0F,
               sg.UiTheme.multiplyAlpha(STATE_STROKE_COLOR, stateFraction)
            );
         }

         float centerY = top + height / 2.0F;
         int textColor = sg.UiTheme.blendArgb(sg.UiTheme.blendArgb(LABEL_BASE_COLOR, -1, hoverFraction), -1, stateFraction);
         int iconColor = sg.UiTheme.blendArgb(sg.UiTheme.ensureMinimumLuminance(sg.UiTheme.accentColor), -1, stateFraction);
         boolean needsClip = this.widthAnimation.isAnimating() || this.labelTransition.isTransitioning();
         if (needsClip) {
            renderer.setClip(
               innerX, innerY, innerWidth, innerHeight, 0.0F
            );
         }

         if (successFraction < MAX_RESET_ICON_SUCCESS) {
            sg.HudWidgetPrimitives.renderIcon(
               renderer,
               113,
               innerX + RESET_ICON_LEFT,
               centerY,
               RESET_ICON_SIZE,
               sg.UiTheme.multiplyAlpha(iconColor, 1.0F - successFraction)
            );
         }

         if (successFraction > MIN_SUCCESS_ICON_ALPHA) {
            sg.HudWidgetPrimitives.renderIcon(
               renderer,
               88,
               innerX + SUCCESS_ICON_LEFT,
               centerY,
               SUCCESS_ICON_SIZE,
               sg.UiTheme.multiplyAlpha(iconColor, successFraction)
            );
         }

         float initialSlant = renderer.textSlant();
         renderer.setTextSlant(LABEL_STATE_SLANT * stateFraction);
         this.labelTransition
            .drawClipped(
               renderer,
               label,
               innerX + LABEL_LEFT_PADDING + LABEL_ICON_ADVANCE + LABEL_ICON_GAP,
               sg.UiTextHelpers.centerToBaselineY(centerY, LABEL_BASELINE_SIZE),
               LABEL_FONT_SIZE,
               textColor,
               0,
               innerX + innerWidth,
               LABEL_CLIP_MARGIN
            );
         renderer.setTextSlant(initialSlant);
         if (needsClip) {
            renderer.clearClip();
         }

         renderer.setAlpha(initialAlpha);
         return width;
      }

      public boolean click() {
         long now = sg.UiAnimationClock.millis();
         if (now - this.firstClickedAt < CLICK_CONFIRM_MILLIS) {
            this.firstClickedAt = CLEARED_CLICK_TIME;
            this.resetAt = now;
            return true;
         } else {
            this.firstClickedAt = now;
            return false;
         }
      }

      public void clearConfirmation() {
         this.firstClickedAt = CANCELLED_CLICK_TIME;
      }
   }
}
