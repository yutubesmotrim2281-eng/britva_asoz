package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;

public final class LoadingScreenRenderer {
   private static final Map<String, String> STATUS_LABELS = Map.ofEntries(
      Map.entry(sg.LoadingScreenRenderer.PREPARING_WORLD_KEY, sg.LoadingScreenRenderer.PREPARING_WORLD_LABEL),
      Map.entry(sg.LoadingScreenRenderer.READING_WORLD_DATA_KEY, sg.LoadingScreenRenderer.READING_WORLD_DATA_LABEL),
      Map.entry(sg.LoadingScreenRenderer.LOADING_RESOURCES_KEY, sg.LoadingScreenRenderer.LOADING_RESOURCES_LABEL),
      Map.entry(sg.LoadingScreenRenderer.LOADING_WORLD_LIST_KEY, sg.LoadingScreenRenderer.LOADING_WORLD_LIST_LABEL),
      Map.entry(sg.LoadingScreenRenderer.SAVING_WORLD_KEY, sg.LoadingScreenRenderer.SAVING_WORLD_LABEL),
      Map.entry(sg.LoadingScreenRenderer.WORKING_KEY, sg.LoadingScreenRenderer.WORKING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.JOINING_WORLD_KEY, sg.LoadingScreenRenderer.JOINING_WORLD_LABEL),
      Map.entry(sg.LoadingScreenRenderer.CONNECTING_KEY, sg.LoadingScreenRenderer.CONNECTING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.AUTHORIZING_KEY, sg.LoadingScreenRenderer.AUTHORIZING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.ENCRYPTING_KEY, sg.LoadingScreenRenderer.ENCRYPTING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.NEGOTIATING_KEY, sg.LoadingScreenRenderer.NEGOTIATING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.TRANSFERRING_KEY, sg.LoadingScreenRenderer.TRANSFERRING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.RECONFIGURING_KEY, sg.LoadingScreenRenderer.RECONFIGURING_LABEL),
      Map.entry(sg.LoadingScreenRenderer.CONNECT_FAILED_KEY, sg.LoadingScreenRenderer.CONNECT_FAILED_LABEL),
      Map.entry(sg.LoadingScreenRenderer.CONNECTION_LOST_KEY, sg.LoadingScreenRenderer.CONNECTION_LOST_LABEL),
      Map.entry(sg.LoadingScreenRenderer.DISCONNECTED_KEY, sg.LoadingScreenRenderer.DISCONNECTED_LABEL),
      Map.entry(sg.LoadingScreenRenderer.GENERIC_DISCONNECT_KEY, sg.LoadingScreenRenderer.GENERIC_DISCONNECT_LABEL),
      Map.entry(sg.LoadingScreenRenderer.DOWNLOADING_TERRAIN_KEY, sg.LoadingScreenRenderer.DOWNLOADING_TERRAIN_LABEL),
      Map.entry(sg.LoadingScreenRenderer.DOWNLOADING_STATS_KEY, sg.LoadingScreenRenderer.DOWNLOADING_STATS_LABEL)
   );
   private static final long рф = 400L;
   private static long animationStartMillis;
   private static long lastRenderMillis;
   private static float smoothedProgress = sg.LoadingScreenRenderer.INITIAL_PROGRESS;
   private static final long MESSAGE_RESET_GAP_MILLIS = 400L;
   private static final float MESSAGE_FADE_DURATION_MILLIS = 520.0F;
   private static final float MESSAGE_BACKGROUND_BLEED = 8.0F;
   private static final float MESSAGE_SCENE_STRENGTH = 0.6F;
   private static final int MESSAGE_SCENE_TINT = -1643705841;
   private static final float MESSAGE_SCENE_BLUR = 2.8F;
   private static final float MESSAGE_SCENE_SCALE = 2.2F;
   private static final int MESSAGE_FALLBACK_BACKGROUND = -16052717;
   private static final float MESSAGE_TITLE_SIZE = 22.0F;
   private static final float MESSAGE_DETAILS_SIZE = 11.5F;
   private static final float MESSAGE_HORIZONTAL_MARGIN = 80.0F;
   private static final float MAX_MESSAGE_DETAILS_WIDTH = 460.0F;
   private static final float MESSAGE_LINE_GAP = 5.0F;
   private static final float MESSAGE_DETAILS_TOP_GAP = 12.0F;
   private static final int MESSAGE_TITLE_COLOR = -788742;
   private static final float MESSAGE_TITLE_TO_DETAILS_GAP = 12.0F;
   private static final int MESSAGE_DETAILS_COLOR = -3551014;
   private static final String NEWLINE_SEPARATOR = "\n";
   private static final String WHITESPACE_PATTERN = "\\s+";
   private static final long PROGRESS_RESET_GAP_MILLIS = 400L;
   private static final float UNSET_SMOOTHED_PROGRESS = -1.0F;
   private static final float PROGRESS_FADE_DURATION_MILLIS = 520.0F;
   private static final float PROGRESS_BACKGROUND_BLEED = 8.0F;
   private static final float PROGRESS_SCENE_STRENGTH = 0.6F;
   private static final int PROGRESS_SCENE_TINT = -1643705841;
   private static final float PROGRESS_SCENE_BLUR = 2.8F;
   private static final float PROGRESS_SCENE_SCALE = 2.2F;
   private static final int PROGRESS_FALLBACK_BACKGROUND = -16052717;
   private static final float ENTRANCE_Y_OFFSET = 10.0F;
   private static final float PROGRESS_TITLE_SIZE = 22.0F;
   private static final float PROGRESS_SUBTITLE_SIZE = 11.5F;
   private static final float PROGRESS_BAR_WIDTH = 220.0F;
   private static final float PROGRESS_BAR_HEIGHT = 4.0F;
   private static final float PROGRESS_SUBTITLE_LAYOUT_GAP = 10.0F;
   private static final float PROGRESS_BAR_LAYOUT_GAP = 22.0F;
   private static final int PROGRESS_TITLE_COLOR = -788742;
   private static final float PROGRESS_SUBTITLE_RENDER_GAP = 10.0F;
   private static final int PROGRESS_SUBTITLE_COLOR = -3551014;
   private static final float PROGRESS_BAR_RENDER_GAP = 22.0F;
   private static final int PROGRESS_TRACK_COLOR = 788529151;
   private static final float PROGRESS_SMOOTHING_GAIN = 0.18F;
   private static final int DETERMINATE_PROGRESS_COLOR = -8210689;
   private static final long INDETERMINATE_DURATION_MILLIS = 1400L;
   private static final float INDETERMINATE_DURATION_FLOAT = 1400.0F;
   private static final float INDETERMINATE_EASE_COEFFICIENT = 3.0F;
   private static final float INDETERMINATE_SEGMENT_WIDTH_FRACTION = 0.34F;
   private static final int INDETERMINATE_PROGRESS_COLOR = -8210689;
   private static final String PREPARING_WORLD_KEY = "createWorld.preparing";
   private static final String PREPARING_WORLD_LABEL = "Подготовка мира";
   private static final String READING_WORLD_DATA_KEY = "selectWorld.data_read";
   private static final String READING_WORLD_DATA_LABEL = "Чтение данных мира";
   private static final String LOADING_RESOURCES_KEY = "selectWorld.resource_load";
   private static final String LOADING_RESOURCES_LABEL = "Загрузка ресурсов";
   private static final String LOADING_WORLD_LIST_KEY = "selectWorld.loading_list";
   private static final String LOADING_WORLD_LIST_LABEL = "Загрузка списка миров";
   private static final String SAVING_WORLD_KEY = "menu.savingLevel";
   private static final String SAVING_WORLD_LABEL = "Сохранение мира";
   private static final String WORKING_KEY = "menu.working";
   private static final String WORKING_LABEL = "Обработка";
   private static final String JOINING_WORLD_KEY = "connect.joining";
   private static final String JOINING_WORLD_LABEL = "Вход в мир";
   private static final String CONNECTING_KEY = "connect.connecting";
   private static final String CONNECTING_LABEL = "Подключение к серверу";
   private static final String AUTHORIZING_KEY = "connect.authorizing";
   private static final String AUTHORIZING_LABEL = "Авторизация";
   private static final String ENCRYPTING_KEY = "connect.encrypting";
   private static final String ENCRYPTING_LABEL = "Защищённое соединение";
   private static final String NEGOTIATING_KEY = "connect.negotiating";
   private static final String NEGOTIATING_LABEL = "Согласование";
   private static final String TRANSFERRING_KEY = "connect.transferring";
   private static final String TRANSFERRING_LABEL = "Переход на другой сервер";
   private static final String RECONFIGURING_KEY = "connect.reconfiguring";
   private static final String RECONFIGURING_LABEL = "Настройка соединения";
   private static final String CONNECT_FAILED_KEY = "connect.failed";
   private static final String CONNECT_FAILED_LABEL = "Не удалось подключиться";
   private static final String CONNECTION_LOST_KEY = "disconnect.lost";
   private static final String CONNECTION_LOST_LABEL = "Соединение потеряно";
   private static final String DISCONNECTED_KEY = "disconnect.disconnected";
   private static final String DISCONNECTED_LABEL = "Отключено от сервера";
   private static final String GENERIC_DISCONNECT_KEY = "multiplayer.disconnect.generic";
   private static final String GENERIC_DISCONNECT_LABEL = "Соединение закрыто";
   private static final String DOWNLOADING_TERRAIN_KEY = "multiplayer.downloadingTerrain";
   private static final String DOWNLOADING_TERRAIN_LABEL = "Загрузка местности";
   private static final String DOWNLOADING_STATS_KEY = "multiplayer.downloadingStats";
   private static final String DOWNLOADING_STATS_LABEL = "Загрузка статистики";
   private static final float INITIAL_PROGRESS = -1.0F;

   private LoadingScreenRenderer() {
   }

   public static void renderMessage(
      GuiGraphics graphics,
      int width,
      int height,
      String title,
      String details,
      float centerY
   ) {
      long now = Util.getMillis();
      if (now - lastRenderMillis > MESSAGE_RESET_GAP_MILLIS) {
         animationStartMillis = now;
      }

      lastRenderMillis = now;
      float alpha = sg.UiStyleMath.easeTransition(Mth.clamp((float)(now - animationStartMillis) / MESSAGE_FADE_DURATION_MILLIS, 0.0F, 1.0F));
      sg.UiRenderer.resetGuiBatches(graphics);
      float scale = sg.UiRenderer.resolutionScale();
      float backgroundBleed = MESSAGE_BACKGROUND_BLEED;
      if (sg.UiRenderer.hasScenePanelTexture()) {
         sg.SceneBlurPanelBatch.setNextShade(MESSAGE_SCENE_STRENGTH);
         sg.SceneBlurPanelBatch.setNextOpacity(1.0F);
         sg.UiRenderer.drawScenePanel(
            -backgroundBleed,
            -backgroundBleed,
            width + backgroundBleed * 2.0F,
            height + backgroundBleed * 2.0F,
            sg.CornerRadii.zero(),
            MESSAGE_SCENE_TINT,
            MESSAGE_SCENE_BLUR,
            MESSAGE_SCENE_SCALE
         );
      } else {
         sg.UiRenderer.drawRoundedRect(
            -backgroundBleed,
            -backgroundBleed,
            width + backgroundBleed * 2.0F,
            height + backgroundBleed * 2.0F,
            sg.CornerRadii.zero(),
            MESSAGE_FALLBACK_BACKGROUND
         );
      }

      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(alpha));
      float centerX = width / 2.0F;
      float titleSize = MESSAGE_TITLE_SIZE * scale;
      float detailsSize = MESSAGE_DETAILS_SIZE * scale;
      float detailsWidth = Math.min(
         width - MESSAGE_HORIZONTAL_MARGIN * scale, MAX_MESSAGE_DETAILS_WIDTH * scale
      );
      List<String> lines = wrapDetails(
         details == null ? "" : details, detailsSize, detailsWidth
      );
      float lineGap = MESSAGE_LINE_GAP * scale;
      float contentHeight = titleSize
         + (
            lines.isEmpty()
               ? 0.0F
               : MESSAGE_DETAILS_TOP_GAP * scale
                  + lines.size() * (detailsSize + lineGap)
                  - lineGap
         );
      float y = centerY - contentHeight / 2.0F;
      sg.UiRenderer.drawCenteredText(
         title,
         centerX,
         y,
         titleSize,
         sg.UiStyleMath.scaleAlpha(MESSAGE_TITLE_COLOR, alpha)
      );
      y += titleSize + MESSAGE_TITLE_TO_DETAILS_GAP * scale;

      for (String line : lines) {
         sg.UiRenderer.drawCenteredText(
            line,
            centerX,
            y,
            detailsSize,
            sg.UiStyleMath.scaleAlpha(MESSAGE_DETAILS_COLOR, alpha)
         );
         y += detailsSize + lineGap;
      }

      sg.UiRenderer.setImageBlur(0.0F);
      sg.UiRenderer.renderGuiBatches(graphics);
   }

   private static List<String> wrapDetails(String text, float fontSize, float maxWidth) {
      List<String> lines = new ArrayList<>();

      for (String paragraph : text.split(NEWLINE_SEPARATOR)) {
         StringBuilder line = new StringBuilder();

         for (String word : paragraph.trim().split(WHITESPACE_PATTERN)) {
            if (!word.isEmpty()) {
               String candidate = line.length() == 0
                  ? word
                  : line + " " + word;
               if (line.length() > 0 && sg.UiRenderer.textWidth(candidate, fontSize) > maxWidth
                  )
                {
                  lines.add(line.toString());
                  line = new StringBuilder(word);
               } else {
                  line = new StringBuilder(candidate);
               }
            }
         }

         if (line.length() > 0) {
            lines.add(line.toString());
         }
      }

      return lines.size() > 8 ? lines.subList(0, 8) : lines;
   }

   public static String statusLabel(Component component) {
      if (component == null) {
         return "";
      }

      if (component.getContents() instanceof TranslatableContents translatable) {
         String label = STATUS_LABELS.get(translatable.getKey());
         if (label != null) {
            return label;
         }
      }

      return component.getString();
   }

   public static void renderProgress(
      GuiGraphics graphics,
      int width,
      int height,
      String title,
      String subtitle,
      float progress
   ) {
      long now = Util.getMillis();
      if (now - lastRenderMillis > PROGRESS_RESET_GAP_MILLIS) {
         animationStartMillis = now;
         smoothedProgress = UNSET_SMOOTHED_PROGRESS;
      }

      lastRenderMillis = now;
      float alpha = sg.UiStyleMath.easeTransition(Mth.clamp((float)(now - animationStartMillis) / PROGRESS_FADE_DURATION_MILLIS, 0.0F, 1.0F));
      sg.UiRenderer.resetGuiBatches(graphics);
      float scale = sg.UiRenderer.resolutionScale();
      float backgroundBleed = PROGRESS_BACKGROUND_BLEED;
      if (sg.UiRenderer.hasScenePanelTexture()) {
         sg.SceneBlurPanelBatch.setNextShade(PROGRESS_SCENE_STRENGTH);
         sg.SceneBlurPanelBatch.setNextOpacity(1.0F);
         sg.UiRenderer.drawScenePanel(
            -backgroundBleed,
            -backgroundBleed,
            width + backgroundBleed * 2.0F,
            height + backgroundBleed * 2.0F,
            sg.CornerRadii.zero(),
            PROGRESS_SCENE_TINT,
            PROGRESS_SCENE_BLUR,
            PROGRESS_SCENE_SCALE
         );
      } else {
         sg.UiRenderer.drawRoundedRect(
            -backgroundBleed,
            -backgroundBleed,
            width + backgroundBleed * 2.0F,
            height + backgroundBleed * 2.0F,
            sg.CornerRadii.zero(),
            PROGRESS_FALLBACK_BACKGROUND
         );
      }

      float centerX = width / 2.0F;
      float entranceOffsetY = (1.0F - alpha) * ENTRANCE_Y_OFFSET * scale;
      float titleSize = PROGRESS_TITLE_SIZE * scale;
      float subtitleSize = PROGRESS_SUBTITLE_SIZE * scale;
      boolean hasSubtitle = subtitle != null && !subtitle.isEmpty();
      float barWidth = PROGRESS_BAR_WIDTH * scale;
      float barHeight = PROGRESS_BAR_HEIGHT * scale;
      float contentHeight = titleSize
         + (hasSubtitle ? PROGRESS_SUBTITLE_LAYOUT_GAP * scale + subtitleSize : 0.0F)
         + PROGRESS_BAR_LAYOUT_GAP * scale
         + barHeight;
      float y = (height - contentHeight) / 2.0F + entranceOffsetY;
      sg.UiRenderer.drawCenteredText(
         title,
         centerX,
         y,
         titleSize,
         sg.UiStyleMath.scaleAlpha(PROGRESS_TITLE_COLOR, alpha)
      );
      y += titleSize;
      if (hasSubtitle) {
         y += PROGRESS_SUBTITLE_RENDER_GAP * scale;
         sg.UiRenderer.drawCenteredText(
            subtitle,
            centerX,
            y,
            subtitleSize,
            sg.UiStyleMath.scaleAlpha(PROGRESS_SUBTITLE_COLOR, alpha)
         );
         y += subtitleSize;
      }

      y += PROGRESS_BAR_RENDER_GAP * scale;
      float barX = centerX - barWidth / 2.0F;
      sg.CornerRadii barCorners = sg.CornerRadii.all(barHeight / 2.0F);
      sg.UiRenderer.drawRoundedRect(
         barX,
         y,
         barWidth,
         barHeight,
         barCorners,
         sg.UiStyleMath.scaleAlpha(PROGRESS_TRACK_COLOR, alpha)
      );
      if (progress >= 0.0F) {
         float targetProgress = Mth.clamp(progress, 0.0F, 1.0F);
         smoothedProgress = !(smoothedProgress < 0.0F) && !(targetProgress < smoothedProgress) ? smoothedProgress + (targetProgress - smoothedProgress) * PROGRESS_SMOOTHING_GAIN : targetProgress;
         sg.UiRenderer.drawRoundedRect(
            barX,
            y,
            Math.max(barHeight, barWidth * smoothedProgress),
            barHeight,
            barCorners,
            sg.UiStyleMath.scaleAlpha(DETERMINATE_PROGRESS_COLOR, alpha)
         );
      } else {
         float cycleFraction = (float)((now - animationStartMillis) % INDETERMINATE_DURATION_MILLIS) / INDETERMINATE_DURATION_FLOAT;
         float easedFraction = cycleFraction
            * cycleFraction
            * (INDETERMINATE_EASE_COEFFICIENT - 2.0F * cycleFraction);
         float segmentWidth = barWidth * INDETERMINATE_SEGMENT_WIDTH_FRACTION;
         float segmentX = barX
            - segmentWidth
            + (barWidth + segmentWidth) * easedFraction;
         float clippedStart = Math.max(barX, segmentX);
         float clippedEnd = Math.min(
            barX + barWidth, segmentX + segmentWidth
         );
         if (clippedEnd - clippedStart >= barHeight) {
            sg.UiRenderer.drawRoundedRect(
               clippedStart,
               y,
               clippedEnd - clippedStart,
               barHeight,
               barCorners,
               sg.UiStyleMath.scaleAlpha(INDETERMINATE_PROGRESS_COLOR, alpha)
            );
         }
      }

      sg.UiRenderer.renderGuiBatches(graphics);
   }
}
