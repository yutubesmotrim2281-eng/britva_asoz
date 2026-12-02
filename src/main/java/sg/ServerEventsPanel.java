package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class ServerEventsPanel extends sg.ClickGuiPanel {
   private final sg.ServerEventBrowserModel model = new sg.ServerEventBrowserModel();
   private final sg.SearchTextPanel searchPanel;
   private final Animation filtersAnimation;
   private boolean filtersExpanded;
   private static final int чЪ = 0;
   private static final int чЧ = 1;
   private static final int чп = 2;
   private boolean filterClickConsumed;
   private final sg.AnimatedScrollbar scrollbar;
   private final Map<String, Animation> animations;
   private static final int чР = 3;
   private static final float чЖ = 26.0F;
   private static final long чл = 35L;
   private static final long чХ = 220L;
   private sg.ClickGuiLayout.Box box;
   private boolean scrollbarDragging;
   private String lastJoinedGroup;
   private long lastJoinTime;
   private static final String UNUSED_FILTER_TITLE = "Фильтры";
   private static final String UNUSED_RESET_TITLE = "Сбросить";
   private static final String SEARCH_PLACEHOLDER = "Поиск ивента или сервера";
   private static final long FILTERS_DURATION = 220L;
   private static final float FILTER_PANEL_VISIBLE_HEIGHT = 0.5F;
   private static final float HEADER_FONT_SIZE = 6.5F;
   private static final float HEADER_PADDING = 8.0F;
   private static final String HEADER_ICON = "9";
   private static final String HEADER_ICON_MEASURE = "9";
   private static final String TITLE = "События";
   private static final float HEADER_ICON_GAP = 5.0F;
   private static final float CLOSE_BUTTON_SIZE = 10.0F;
   private static final float CLOSE_RIGHT_PADDING = 8.0F;
   private static final float CLOSE_ICON_SIZE = 6.0F;
   private static final String CLOSE_ICON = "L";
   private static final float CLOSE_ICON_MEASURE_SIZE = 6.0F;
   private static final String CLOSE_ICON_MEASURE = "L";
   private static final float CLOSE_ICON_OFFSET_Y = 0.5F;
   private static final float SEARCH_FILTER_GAP = 4.0F;
   private static final float SEARCH_ALPHA_DIVISOR = 255.0F;
   private static final float SCOPE_CHIP_GAP = 4.0F;
   private static final String FILTERS_MEASURE_LABEL = "Фильтры";
   private static final String FILTERS_MEASURE_ICON = "m";
   private static final String FILTERS_LABEL = "Фильтры";
   private static final String FILTERS_ICON = "m";
   private static final String FILTERS_ANIMATION_KEY = "filters";
   private static final float RESULT_COUNT_FONT_SIZE = 5.5F;
   private static final float RESULT_COUNT_PADDING = 12.0F;
   private static final float RESULT_COUNT_RADIUS = 5.0F;
   private static final float RESULT_COUNT_OUTLINE_RADIUS = 5.0F;
   private static final float RESULT_COUNT_OUTLINE_THICKNESS = 0.5F;
   private static final long FILTER_SELECTION_DURATION = 200L;
   private static final long FILTER_HOVER_DURATION = 160L;
   private static final float FILTER_CHIP_RADIUS = 5.0F;
   private static final float FILTER_HOVER_THRESHOLD = 0.01F;
   private static final float FILTER_CHIP_HOVER_RADIUS = 5.0F;
   private static final float FILTER_CHIP_HOVER_ALPHA = 7.0F;
   private static final float FILTER_CHIP_ALPHA_DIVISOR = 255.0F;
   private static final float FILTER_CHIP_OUTLINE_RADIUS = 5.0F;
   private static final float FILTER_CHIP_OUTLINE_THICKNESS = 0.5F;
   private static final float FILTER_CHIP_FONT_SIZE = 5.5F;
   private static final float FILTER_CHIP_PADDING = 6.0F;
   private static final float FILTER_COLOR_DOT_SIZE = 3.0F;
   private static final float FILTER_COLOR_DOT_GAP = 4.0F;
   private static final float FILTER_ICON_OFFSET_Y = 0.5F;
   private static final float FILTER_ICON_GAP = 3.0F;
   private static final float FILTER_MEASURE_FONT_SIZE = 5.5F;
   private static final float FILTER_MEASURE_PADDING = 12.0F;
   private static final float FILTER_MEASURE_ICON_GAP = 3.0F;
   private static final float FILTER_MEASURE_DOT_RESERVED_WIDTH = 7.0F;
   private static final float FILTER_ROW_HEIGHT = 15.0F;
   private static final float FILTER_ROW_GAP = 4.0F;
   private static final String TYPE_HEADER = "ТИП СОБЫТИЯ";
   private static final float PHASE_SECTION_GAP = 7.0F;
   private static final String PHASE_HEADER = "СТАТУС";
   private static final float EVENT_SECTION_GAP = 7.0F;
   private static final String EVENT_HEADER = "ИВЕНТ";
   private static final float LOOT_SECTION_GAP = 7.0F;
   private static final String LOOT_HEADER = "ЛУТ";
   private static final String RESET_MEASURE_LABEL = "Сбросить";
   private static final String RESET_LABEL = "Сбросить";
   private static final String RESET_ANIMATION_KEY = "freset";
   private static final float FILTER_PANEL_BOTTOM_PADDING = 4.0F;
   private static final float SECTION_HEADER_FONT_SIZE = 4.5F;
   private static final float SECTION_HEADER_OFFSET_Y = 4.0F;
   private static final float SECTION_HEADER_HEIGHT = 9.0F;
   private static final String NO_TOKEN_ICON = "g";
   private static final String NO_TOKEN_LABEL = "Токен не задан";
   private static final String TOKEN_COMMAND_HINT = ".ft token <токен>";
   private static final String ERROR_ICON = "g";
   private static final String ERROR_LABEL = "Не вышло получить события";
   private static final String EMPTY_ICON = "a";
   private static final String EMPTY_LABEL = "Событий нет";
   private static final String REFRESH_HINT = "обновится само через 30 секунд";
   private static final float CARD_REVEAL_THRESHOLD = 0.001F;
   private static final float SCROLLBAR_ALPHA_FACTOR = 0.55F;
   private static final long CARD_ROW_REVEAL_DELAY = 35L;
   private static final float CARD_REVEAL_DURATION = 220.0F;
   private static final long CARD_HOVER_DURATION = 180L;
   private static final long JOINING_LABEL_DURATION = 900L;
   private static final float CARD_RADIUS = 5.0F;
   private static final float CARD_DETAILS_HEIGHT = 26.0F;
   private static final float CARD_IMAGE_HOVER_ZOOM = 0.025F;
   private static final float CARD_KIND_BACKGROUND_BLEND = 0.5F;
   private static final float KIND_ICON_HEIGHT_RATIO = 0.4F;
   private static final float KIND_ICON_ALPHA_FACTOR = 0.85F;
   private static final float DEFAULT_ICON_HEIGHT_RATIO = 0.42F;
   private static final float DEFAULT_ICON_ALPHA_FACTOR = 0.14F;
   private static final float CARD_DIVIDER_OFFSET_Y = 1.1F;
   private static final float CARD_DIVIDER_EXTRA_HEIGHT = 1.1F;
   private static final float CARD_HOVER_THRESHOLD = 0.01F;
   private static final float CARD_HOVER_ALPHA = 10.0F;
   private static final float CARD_ALPHA_DIVISOR = 255.0F;
   private static final float CARD_HOVER_OUTLINE_BLEND = 0.9F;
   private static final float CARD_OUTLINE_THICKNESS = 0.5F;
   private static final float CARD_TEXT_PADDING = 6.0F;
   private static final float CARD_TITLE_OFFSET_Y = 10.0F;
   private static final float CARD_DETAILS_OFFSET_Y = 19.0F;
   private static final float CARD_TITLE_FONT_SIZE = 5.5F;
   private static final float JOINING_FONT_SIZE = 4.5F;
   private static final String JOINING_LABEL = "переход...";
   private static final float GROUP_BADGE_FONT_SIZE = 4.5F;
   private static final float GROUP_BADGE_PADDING = 8.0F;
   private static final float GROUP_BADGE_HEIGHT = 10.0F;
   private static final float GROUP_BADGE_RIGHT_PADDING = 5.0F;
   private static final float GROUP_BADGE_OFFSET_Y = 5.0F;
   private static final float GROUP_BADGE_RADIUS = 3.0F;
   private static final float GROUP_BADGE_ALPHA_FACTOR = 0.62F;
   private static final float DETAILS_FONT_SIZE = 4.5F;
   private static final float SERVER_NAME_GAP = 4.0F;
   private static final float TIMER_FADE_THRESHOLD = 0.01F;
   private static final float COORDINATES_FADE_THRESHOLD = 0.01F;
   private static final float TIMER_TEXT_GAP = 5.0F;
   private static final float COORDINATES_TEXT_GAP = 5.0F;
   private static final String UNKNOWN_RARITY_LABEL = "редкость неизвестна";
   private static final float RARITY_BAR_WIDTH = 3.0F;
   private static final float RARITY_BAR_GAP = 1.2F;
   private static final float RARITY_BAR_OFFSET_Y = 1.25F;
   private static final float RARITY_BAR_HEIGHT = 2.5F;
   private static final float RARITY_BAR_RADIUS = 1.25F;
   private static final float INACTIVE_RARITY_ALPHA_FACTOR = 0.22F;
   private static final float RARITY_BAR_COUNT = 5.0F;
   private static final float RARITY_MEASURE_BAR_GAP = 1.2F;
   private static final float RARITY_TEXT_GAP = 2.5F;
   private static final float CLOCK_FONT_SIZE = 7.5F;
   private static final float CLOCK_RESERVED_GAP = 6.0F;
   private static final float PHASE_FONT_SIZE = 4.5F;
   private static final float PHASE_RESERVED_GAP = 6.0F;
   private static final String UNKNOWN_EVENT_ICON = "5";
   private static final String SYSTEM_TYPE = "system";
   private static final String USER_TYPE = "user";
   private static final String SYSTEM_EVENT_ICON = "w";
   private static final String USER_EVENT_ICON = "i";
   private static final String DEFAULT_EVENT_ICON = "4";
   private static final float SKELETON_BASE_ALPHA = 0.45F;
   private static final float SKELETON_ALPHA_AMPLITUDE = 0.25F;
   private static final double SKELETON_PULSE_TIME_SCALE = 380.0;
   private static final float SKELETON_MIN_ROW_ALPHA = 0.25F;
   private static final float SKELETON_ROW_ALPHA_DECAY = 0.2F;
   private static final float SKELETON_CARD_RADIUS = 5.0F;
   private static final float SKELETON_TITLE_PADDING = 7.0F;
   private static final float SKELETON_TITLE_OFFSET_Y = 19.0F;
   private static final float SKELETON_TITLE_WIDTH_RATIO = 0.45F;
   private static final float SKELETON_TITLE_HEIGHT = 5.0F;
   private static final float SKELETON_DETAILS_PADDING = 7.0F;
   private static final float SKELETON_DETAILS_OFFSET_Y = 9.0F;
   private static final float SKELETON_DETAILS_WIDTH_RATIO = 0.68F;
   private static final float SKELETON_DETAILS_HEIGHT = 3.5F;
   private static final float SKELETON_DETAILS_ALPHA_FACTOR = 0.7F;
   private static final float STATE_ICON_SIZE = 9.0F;
   private static final float STATE_ICON_OFFSET_Y = 10.0F;
   private static final float STATE_TITLE_FONT_SIZE = 6.0F;
   private static final float STATE_TITLE_OFFSET_Y = 5.0F;
   private static final float STATE_DETAIL_FONT_SIZE = 5.0F;
   private static final float STATE_DETAIL_PADDING = 10.0F;
   private static final float STATE_DETAIL_OFFSET_Y = 15.0F;
   private static final float CLICK_SEARCH_FILTER_GAP = 4.0F;
   private static final float CLICK_SCOPE_GAP = 4.0F;
   private static final float FILTER_CLICK_OPEN_THRESHOLD = 0.95F;
   private static final float CARD_CLICK_REVEAL_THRESHOLD = 0.5F;
   private static final float CLICK_CLOSE_BUTTON_SIZE = 10.0F;
   private static final float CLICK_CLOSE_RIGHT_PADDING = 8.0F;
   private static final float PANEL_PADDING = 6.0F;
   private static final float PANEL_GAP = 4.0F;
   private static final float TOOLBAR_HEIGHT = 17.0F;
   private static final float SCROLLBAR_WIDTH = 5.0F;
   private static final float CARD_COLUMNS = 3.0F;
   private static final float CARD_IMAGE_ASPECT_RATIO = 3.0F;
   private static final float CARD_EXTRA_HEIGHT = 26.0F;

   private void renderContent(
      GuiGraphics graphics,
      sg.ServerEventsPanel.Layout layout,
      float mouseX,
      float mouseY,
      int alpha
   ) {
      switch (this.model.getState()) {
         case NO_TOKEN:
            this.renderStateMessage(layout, NO_TOKEN_ICON, NO_TOKEN_LABEL, TOKEN_COMMAND_HINT, alpha);
            break;
         case ERROR:
            this.renderStateMessage(layout, ERROR_ICON, ERROR_LABEL, this.model.getError(), alpha);
            break;
         case LOADING:
            this.renderLoadingSkeleton(graphics, layout, alpha);
            break;
         case OK:
            if (this.model.getEvents().isEmpty()) {
               this.renderStateMessage(layout, EMPTY_ICON, EMPTY_LABEL, REFRESH_HINT, alpha);
            } else {
               this.renderCards(graphics, layout, mouseX, mouseY, alpha);
            }
      }
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      this.model.tick();
      this.model.setSearch(this.searchPanel.getSearchQuery());
      sg.ServerEventIconCache.beginFrame();
      this.filtersAnimation.animateTo(this.filtersExpanded ? 1.0F : 0.0F);
      this.box = box;
      int panelAlpha = 255;
      sg.ServerEventsPanel.Layout panelLayout = this.computeLayout(box);
      this.layout.getTheme().drawPanel(box.x(), box.y(), box.w(), box.h(), 1.0F);
      this.layout.getTheme().drawSecondaryPanel(box.x(), box.y(), box.w(), this.layout.getHeaderHeight(), 1.0F);
      this.renderHeader(box, panelAlpha);
      this.renderToolbar(
         graphics, box, panelLayout, mouseX, mouseY, panelAlpha
      );
      if (panelLayout.shown() > FILTER_PANEL_VISIBLE_HEIGHT) {
         this.layout
            .enableScissor(
               graphics,
               panelLayout.x(),
               panelLayout.panelY(),
               panelLayout.w(),
               panelLayout.shown()
            );
         this.layoutFilters(
            panelLayout.x(),
            panelLayout.w(),
            panelLayout.panelY(),
            mouseX,
            mouseY,
            Math.round(panelAlpha * this.filtersAnimation.getValue()),
            1
         );
         this.layout.disableScissor(graphics);
      }

      this.renderContent(graphics, panelLayout, mouseX, mouseY, panelAlpha);
   }

   @Override
   public boolean mouseReleased() {
      if (!this.scrollbarDragging) {
         return false;
      }

      this.scrollbarDragging = false;
      this.scrollbar.mouseReleased();
      return true;
   }

   private void renderCards(
      GuiGraphics graphics,
      sg.ServerEventsPanel.Layout layout,
      float mouseX,
      float mouseY,
      int alpha
   ) {
      List<sg.ServerEventGroup> groups = this.model.getGroups();
      this.scrollbar.update(this.getMaxScroll(layout, groups.size()));
      this.layout.enableScissor(graphics, layout.x(), layout.listY(), layout.w(), layout.listH());
      long nowMillis = System.currentTimeMillis();

      for (int groupIndex = 0; groupIndex < groups.size(); groupIndex++) {
         float cardX = layout.cardX(groupIndex);
         float cardY = layout.cardY(groupIndex) - this.scrollbar.getScroll();
         if (!(cardY + layout.cardH() < layout.listY())
            && !(cardY > layout.listY() + layout.listH())) {
            float revealProgress = this.getCardReveal(groupIndex, nowMillis);
            if (!(revealProgress <= CARD_REVEAL_THRESHOLD)) {
               boolean hovered = this.layout
                     .contains(
                        mouseX,
                        mouseY,
                        cardX,
                        cardY,
                        layout.cardW(),
                        layout.cardH()
                     )
                  && this.layout
                     .contains(
                        mouseX,
                        mouseY,
                        layout.x(),
                        layout.listY(),
                        layout.w(),
                        layout.listH()
                     );
               this.renderEventCard(
                  groups.get(groupIndex),
                  groupIndex,
                  cardX,
                  cardY,
                  layout.cardW(),
                  layout.cardH(),
                  Math.round(alpha * revealProgress),
                  hovered,
                  nowMillis
               );
            }
         }
      }

      this.layout.disableScissor(graphics);
      this.scrollbar
         .render(
            layout.listY(),
            layout.listH(),
            layout.barX(),
            layout.barW(),
            this.getMaxScroll(layout, groups.size()),
            this.layout.secondarySurface(alpha),
            this.layout.subduedTextColor(Math.round(alpha * SCROLLBAR_ALPHA_FACTOR))
         );
   }

   private float measureFilterChip(String label, String icon, boolean hasColorDot, float scale) {
      float fontSize = FILTER_MEASURE_FONT_SIZE * scale;
      float chipWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(label)
         + FILTER_MEASURE_PADDING * scale;
      if (!icon.isEmpty()) {
         chipWidth += Fonts.ICONS_NEW.get(fontSize).stringWidth(icon)
            + FILTER_MEASURE_ICON_GAP * scale;
      }

      if (hasColorDot) {
         chipWidth += FILTER_MEASURE_DOT_RESERVED_WIDTH * scale;
      }

      return chipWidth;
   }

   private String getEventIcon(sg.ServerEvent event) {
      if (event.unknown()) {
         return UNKNOWN_EVENT_ICON;
      }

      return switch (event.type()) {
         case SYSTEM_TYPE -> SYSTEM_EVENT_ICON;
         case USER_TYPE -> USER_EVENT_ICON;
         default -> DEFAULT_EVENT_ICON;
      };
   }

   private void renderEventDetails(
      sg.ServerEvent event,
      float left,
      float y,
      float right,
      int alpha,
      float hover
   ) {
      float scale = this.layout.getScale();
      float fontSize = DETAILS_FONT_SIZE * scale;
      float timerAlpha = 1.0F - Math.min(1.0F, hover * 2.0F);
      float coordinatesAlpha = Math.max(0.0F, hover * 2.0F - 1.0F);
      float contentLeft = left;
      String serverName = event.serverName();
      if (!serverName.isEmpty()) {
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(serverName, contentLeft, y, this.layout.subduedTextColor(alpha));
         contentLeft += Fonts.SUS_MEDIUM.get(fontSize).stringWidth(serverName)
            + SERVER_NAME_GAP * scale;
      }

      if (timerAlpha > TIMER_FADE_THRESHOLD) {
         this.renderTimerAndLoot(
            event,
            contentLeft,
            y,
            right,
            Math.round(alpha * timerAlpha),
            fontSize
         );
      }

      if (coordinatesAlpha > COORDINATES_FADE_THRESHOLD) {
         this.renderCoordinatesAndRarity(
            event,
            contentLeft,
            y,
            right,
            Math.round(alpha * coordinatesAlpha),
            fontSize
         );
      }
   }

   private String ellipsize(Fonts font, float fontSize, String text, float width) {
      if (width <= 0.0F) {
         return "";
      }

      if (font.get(fontSize).stringWidth(text) <= width) {
         return text;
      }

      StringBuilder prefix = new StringBuilder();

      for (char character : text.toCharArray()) {
         if (font.get(fontSize).stringWidth(prefix.toString() + character + "...")
            > width) {
            break;
         }

         prefix.append(character);
      }

      return prefix + "...";
   }

   public boolean keyPressed(int key, int modifiers) {
      if (!this.searchPanel.keyPressed(key, modifiers)) {
         return false;
      }

      this.model.markActive();
      return true;
   }

   private float layoutSectionHeader(
      String label, float x, float y, int alpha, int pass
   ) {
      float scale = this.layout.getScale();
      float fontSize = SECTION_HEADER_FONT_SIZE * scale;
      if (pass == 1) {
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               label,
               x,
               y + SECTION_HEADER_OFFSET_Y * scale,
               this.layout.subduedTextColor(alpha)
            );
      }

      return y + SECTION_HEADER_HEIGHT * scale;
   }

   private float measureFiltersButton(float scale) {
      return this.measureFilterChip(FILTERS_MEASURE_LABEL, FILTERS_MEASURE_ICON, scale);
   }

   private void renderCoordinatesAndRarity(
      sg.ServerEvent event,
      float left,
      float y,
      float right,
      int alpha,
      float fontSize
   ) {
      float scale = this.layout.getScale();
      String coordinates = event.coordsText();
      float remainingRight = right;
      if (!coordinates.isEmpty()) {
         float coordinatesWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(coordinates);
         if (coordinatesWidth <= right - left) {
            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawStringVerticallyCentered(
                  coordinates,
                  right - coordinatesWidth,
                  y,
                  ColorUtils.argb(255, 255, 255, alpha)
               );
            remainingRight = right - coordinatesWidth - COORDINATES_TEXT_GAP * scale;
         }
      }

      sg.ServerEventLootTier lootTier = event.lootLevel();
      if (lootTier == null) {
         if (event.unknown()) {
            String unknownRarityLabel = UNKNOWN_RARITY_LABEL;
            if (Fonts.SUS_MEDIUM.get(fontSize).stringWidth(unknownRarityLabel)
               <= remainingRight - left) {
               Fonts.SUS_MEDIUM
                  .get(fontSize)
                  .drawStringVerticallyCentered(unknownRarityLabel, left, y, this.layout.subduedTextColor(alpha));
            }
         }
      } else {
         String rarityLabel = lootTier.getDisplayName().toUpperCase(Locale.ROOT);
         if (!(
            Fonts.SUS_MEDIUM.get(fontSize).stringWidth(rarityLabel) > remainingRight - left
         )) {
            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawStringVerticallyCentered(
                  rarityLabel,
                  left,
                  y,
                  ColorUtils.withAlpha(lootTier.getColor(), alpha)
               );
         }
      }
   }

   @Override
   public boolean mouseScrolled(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, double scrollAmount) {
      this.model.markActive();
      sg.ServerEventsPanel.Layout panelLayout = this.computeLayout(box);
      return this.scrollbar
         .mouseScrolled(
            this.layout,
            mouseX,
            mouseY,
            scrollAmount,
            panelLayout.x(),
            panelLayout.listY(),
            panelLayout.w(),
            panelLayout.listH(),
            this.getMaxScroll(panelLayout, this.model.getGroups().size())
         );
   }

   private static int countCardRows(int count) {
      return (count + 3 - 1) / 3;
   }

   private float measureFilterChip(String label, String icon, float scale) {
      return this.measureFilterChip(label, icon, false, scale);
   }

   private void renderFilterChip(
      String label,
      String icon,
      float x,
      float y,
      float width,
      float height,
      boolean selected,
      boolean hovered,
      int alpha,
      int dotColor,
      String animationKey
   ) {
      float scale = this.layout.getScale();
      float selectionProgress = this.animate(animationKey, selected ? 1.0F : 0.0F, FILTER_SELECTION_DURATION);
      float hoverProgress = this.animate(animationKey + "-hover", hovered && !selected ? 1.0F : 0.0F, FILTER_HOVER_DURATION);
      int backgroundColor = ColorUtils.lerp(
         this.layout.baseSurface(alpha), this.layout.getTheme().animatedPaletteColor(alpha), selectionProgress
      );
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         FILTER_CHIP_RADIUS * scale,
         backgroundColor
      );
      if (hoverProgress > FILTER_HOVER_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            FILTER_CHIP_HOVER_RADIUS * scale,
            ColorUtils.argb(255, 255, 255, Math.round(FILTER_CHIP_HOVER_ALPHA * hoverProgress * (alpha / FILTER_CHIP_ALPHA_DIVISOR)))
         );
      }

      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         FILTER_CHIP_OUTLINE_RADIUS * scale,
         ColorUtils.lerp(this.layout.panelOutline(alpha), this.layout.getTheme().animatedPaletteColor(alpha), selectionProgress),
         FILTER_CHIP_OUTLINE_THICKNESS * scale
      );
      int textColor = ColorUtils.lerp(this.layout.subduedTextColor(alpha), this.layout.white(alpha), selectionProgress);
      float fontSize = FILTER_CHIP_FONT_SIZE * scale;
      float textX = x + FILTER_CHIP_PADDING * scale;
      if (dotColor != 0) {
         float dotSize = FILTER_COLOR_DOT_SIZE * scale;
         sg.ShaderGuiDrawing.Rounded.draw(
            textX,
            y + height / 2.0F - dotSize / 2.0F,
            dotSize,
            dotSize,
            dotSize / 2.0F,
            ColorUtils.withAlpha(dotColor, alpha)
         );
         textX += dotSize + FILTER_COLOR_DOT_GAP * scale;
      }

      if (!icon.isEmpty()) {
         Fonts.ICONS_NEW
            .get(fontSize)
            .drawStringVerticallyCentered(
               icon,
               textX,
               y + height / 2.0F - FILTER_ICON_OFFSET_Y * scale,
               textColor
            );
         textX += Fonts.ICONS_NEW.get(fontSize).stringWidth(icon)
            + FILTER_ICON_GAP * scale;
      }

      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(label, textX, y + height / 2.0F, textColor);
   }

   @Override
   public boolean containsCloseButton(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      float scale = this.layout.getScale();
      float buttonSize = CLICK_CLOSE_BUTTON_SIZE * scale;
      return this.layout
         .contains(
            mouseX,
            mouseY,
            box.x() + box.w() - CLICK_CLOSE_RIGHT_PADDING * scale - buttonSize,
            box.y() + this.layout.getHeaderHeight() / 2.0F - buttonSize / 2.0F,
            buttonSize,
            buttonSize
         );
   }

   private void renderLoadingSkeleton(GuiGraphics graphics, sg.ServerEventsPanel.Layout layout, int alpha) {
      float scale = this.layout.getScale();
      this.layout.enableScissor(graphics, layout.x(), layout.listY(), layout.w(), layout.listH());
      float pulseAlpha = SKELETON_BASE_ALPHA + SKELETON_ALPHA_AMPLITUDE * (float)Math.sin(System.currentTimeMillis() / SKELETON_PULSE_TIME_SCALE);
      int rowCount = Math.max(
         1, (int)Math.ceil(layout.listH() / (layout.cardH() + layout.gap()))
      );

      for (int cardIndex = 0; cardIndex < rowCount * 3; cardIndex++) {
         float cardX = layout.cardX(cardIndex);
         float cardY = layout.cardY(cardIndex);
         if (cardY > layout.listY() + layout.listH()) {
            break;
         }

         int cardAlpha = Math.round(
            alpha * pulseAlpha * Math.max(SKELETON_MIN_ROW_ALPHA, 1.0F - cardIndex / 3 * SKELETON_ROW_ALPHA_DECAY)
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            cardX,
            cardY,
            layout.cardW(),
            layout.cardH(),
            SKELETON_CARD_RADIUS * scale,
            this.layout.baseSurface(cardAlpha)
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            cardX + SKELETON_TITLE_PADDING * scale,
            cardY + layout.cardH() - SKELETON_TITLE_OFFSET_Y * scale,
            layout.cardW() * SKELETON_TITLE_WIDTH_RATIO,
            SKELETON_TITLE_HEIGHT * scale,
            2.0F * scale,
            this.layout.secondarySurface(cardAlpha)
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            cardX + SKELETON_DETAILS_PADDING * scale,
            cardY + layout.cardH() - SKELETON_DETAILS_OFFSET_Y * scale,
            layout.cardW() * SKELETON_DETAILS_WIDTH_RATIO,
            SKELETON_DETAILS_HEIGHT * scale,
            2.0F * scale,
            this.layout.secondarySurface(Math.round(cardAlpha * SKELETON_DETAILS_ALPHA_FACTOR))
         );
      }

      this.layout.disableScissor(graphics);
   }

   private float getMaxScroll(sg.ServerEventsPanel.Layout layout, int groupCount) {
      return Math.max(
         0.0F,
         countCardRows(groupCount) * (layout.cardH() + layout.gap())
            - layout.gap()
            - layout.listH()
      );
   }

   private float getCardReveal(int index, long now) {
      float revealProgress = Mth.clamp(
         (float)(now - this.model.getGroupsChangedAt() - index / 3 * CARD_ROW_REVEAL_DELAY) / CARD_REVEAL_DURATION, 0.0F, 1.0F
      );
      return Easing.CUBIC_OUT.ease(revealProgress, 0.0F, 1.0F, 1.0F);
   }

   public ServerEventsPanel(sg.ClickGuiLayout layout) {
      super(layout);
      this.searchPanel = new sg.SearchTextPanel(this.layout).withPlaceholder(SEARCH_PLACEHOLDER);
      this.filtersAnimation = new Animation(Easing.CUBIC_OUT, FILTERS_DURATION);
      this.scrollbar = new sg.AnimatedScrollbar();
      this.animations = new HashMap<>();
      this.lastJoinedGroup = "";
   }

   private void renderGroupCount(sg.ServerEventGroup group, float right, float y, int alpha) {
      if (group.many()) {
         float scale = this.layout.getScale();
         float fontSize = GROUP_BADGE_FONT_SIZE * scale;
         String countLabel = "x" + group.count();
         float badgeWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(countLabel)
            + GROUP_BADGE_PADDING * scale;
         float badgeHeight = GROUP_BADGE_HEIGHT * scale;
         float badgeX = right - GROUP_BADGE_RIGHT_PADDING * scale - badgeWidth;
         float badgeY = y + GROUP_BADGE_OFFSET_Y * scale;
         sg.ShaderGuiDrawing.Rounded.draw(
            badgeX,
            badgeY,
            badgeWidth,
            badgeHeight,
            GROUP_BADGE_RADIUS * scale,
            ColorUtils.argb(0, 0, 0, Math.round(alpha * GROUP_BADGE_ALPHA_FACTOR))
         );
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               countLabel,
               badgeX
                  + badgeWidth / 2.0F
                  - Fonts.SUS_MEDIUM.get(fontSize).stringWidth(countLabel) / 2.0F,
               badgeY + badgeHeight / 2.0F,
               ColorUtils.argb(255, 255, 255, alpha)
            );
      }
   }

   private void renderEventCard(
      sg.ServerEventGroup group,
      int index,
      float x,
      float y,
      float width,
      float height,
      int alpha,
      boolean hovered,
      long now
   ) {
      sg.ServerEvent event = group.lead();
      float scale = this.layout.getScale();
      float hoverProgress = this.animate("card" + group.key(), hovered ? 1.0F : 0.0F, CARD_HOVER_DURATION);
      boolean joining = group.key().equals(this.lastJoinedGroup) && now - this.lastJoinTime < JOINING_LABEL_DURATION;
      float cardRadius = CARD_RADIUS * scale;
      float imageHeight = height - CARD_DETAILS_HEIGHT * scale;
      sg.ServerEventKind eventKind = event.kind();
      int kindRgb = eventKind == null ? this.layout.getTheme().animatedPaletteColor(255) : eventKind.getColor();
      int kindColor = ColorUtils.withAlpha(kindRgb, alpha);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         cardRadius,
         this.layout.baseSurface(alpha)
      );
      int textureId = sg.ServerEventIconCache.getTextureId(eventKind);
      if (textureId != 0) {
         float imageZoom = CARD_IMAGE_HOVER_ZOOM * hoverProgress;
         sg.ShaderGuiDrawing.RoundedTexture.draw(
            textureId,
            x,
            y,
            width,
            imageHeight,
            cardRadius,
            0.0F,
            cardRadius,
            0.0F,
            ColorUtils.argb(255, 255, 255, alpha),
            imageZoom,
            imageZoom,
            1.0F - imageZoom,
            1.0F - imageZoom
         );
      } else if (eventKind != null && !eventKind.getVoteGlyph().isEmpty()) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            imageHeight,
            cardRadius,
            0.0F,
            cardRadius,
            0.0F,
            ColorUtils.lerp(this.layout.baseSurface(alpha), kindColor, CARD_KIND_BACKGROUND_BLEND)
         );
         float kindIconSize = imageHeight * KIND_ICON_HEIGHT_RATIO;
         String kindGlyph = eventKind.getVoteGlyph();
         Fonts.ICONS_NEW
            .get(kindIconSize)
            .drawStringVerticallyCentered(
               kindGlyph,
               x
                  + width / 2.0F
                  - Fonts.ICONS_NEW.get(kindIconSize).stringWidth(kindGlyph) / 2.0F,
               y + imageHeight / 2.0F,
               ColorUtils.argb(255, 255, 255, Math.round(alpha * KIND_ICON_ALPHA_FACTOR))
            );
      } else {
         float fallbackIconSize = imageHeight * DEFAULT_ICON_HEIGHT_RATIO;
         String fallbackGlyph = this.getEventIcon(event);
         Fonts.ICONS_NEW
            .get(fallbackIconSize)
            .drawStringVerticallyCentered(
               fallbackGlyph,
               x
                  + width / 2.0F
                  - Fonts.ICONS_NEW.get(fallbackIconSize).stringWidth(fallbackGlyph) / 2.0F,
               y + imageHeight / 2.0F,
               this.layout.subduedTextColor(Math.round(alpha * DEFAULT_ICON_ALPHA_FACTOR))
            );
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y + imageHeight - CARD_DIVIDER_OFFSET_Y,
         width,
         2.0F * scale + CARD_DIVIDER_EXTRA_HEIGHT,
         0.0F,
         kindColor
      );
      if (hoverProgress > CARD_HOVER_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            cardRadius,
            ColorUtils.argb(255, 255, 255, Math.round(CARD_HOVER_ALPHA * hoverProgress * (alpha / CARD_ALPHA_DIVISOR)))
         );
      }

      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         cardRadius,
         ColorUtils.lerp(this.layout.panelOutline(alpha), kindColor, hoverProgress * CARD_HOVER_OUTLINE_BLEND),
         CARD_OUTLINE_THICKNESS * scale
      );
      this.renderGroupCount(group, x + width, y, alpha);
      float textPadding = CARD_TEXT_PADDING * scale;
      float titleY = y + imageHeight + CARD_TITLE_OFFSET_Y * scale;
      float detailsY = y + imageHeight + CARD_DETAILS_OFFSET_Y * scale;
      float reservedStatusWidth = this.renderClockOrPhase(
         event,
         x + width - textPadding,
         titleY,
         alpha,
         kindColor
      );
      float titleFontSize = CARD_TITLE_FONT_SIZE * scale;
      String title = event.title();
      Fonts.SUS_MEDIUM
         .get(titleFontSize)
         .drawStringVerticallyCentered(
            this.ellipsize(
               Fonts.SUS_MEDIUM,
               titleFontSize,
               title,
               width - textPadding * 2.0F - reservedStatusWidth
            ),
            x + textPadding,
            titleY,
            ColorUtils.argb(255, 255, 255, alpha)
         );
      if (joining) {
         Fonts.SUS_MEDIUM
            .get(JOINING_FONT_SIZE * scale)
            .drawStringVerticallyCentered(JOINING_LABEL, x + textPadding, detailsY, kindColor);
      } else {
         this.renderEventDetails(
            event,
            x + textPadding,
            detailsY,
            x + width - textPadding,
            alpha,
            hoverProgress
         );
      }
   }

   private void renderTimerAndLoot(
      sg.ServerEvent event,
      float left,
      float y,
      float right,
      int alpha,
      float fontSize
   ) {
      float scale = this.layout.getScale();
      String timerLabel = event.timerLabel();
      float remainingRight = right;
      if (!timerLabel.isEmpty()) {
         float timerWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(timerLabel);
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               timerLabel,
               right - timerWidth,
               y,
               ColorUtils.withAlpha(event.phaseColor(this.layout.subduedTextColor(alpha)), alpha)
            );
         remainingRight = right - timerWidth - TIMER_TEXT_GAP * scale;
      }

      sg.ServerEventLootTier lootTier = event.lootLevel();
      if (lootTier == null) {
         if (event.unknown()) {
            this.renderRarityBars(0, left, y, alpha, 0);
         } else {
            String lootLabel = event.lootName().isEmpty()
               ? event.location()
               : event.lootName();
            if (!lootLabel.isEmpty() && remainingRight - left > 0.0F) {
               Fonts.SUS_MEDIUM
                  .get(fontSize)
                  .drawStringVerticallyCentered(
                     this.ellipsize(Fonts.SUS_MEDIUM, fontSize, lootLabel, remainingRight - left),
                     left,
                     y,
                     this.layout.subduedTextColor(alpha)
                  );
            }
         }
      } else {
         int rarityColor = ColorUtils.withAlpha(lootTier.getColor(), alpha);
         left = this.renderRarityBars(
            lootTier.getLevel(), left, y, alpha, rarityColor
         );
         String rarityLabel = lootTier.getDisplayName().toUpperCase(Locale.ROOT);
         if (!(
            Fonts.SUS_MEDIUM.get(fontSize).stringWidth(rarityLabel) > remainingRight - left
         )) {
            Fonts.SUS_MEDIUM
               .get(fontSize)
               .drawStringVerticallyCentered(rarityLabel, left, y, rarityColor);
         }
      }
   }

   private boolean clickEventCard(sg.ServerEventsPanel.Layout layout, float mouseX, float mouseY) {
      if (!this.layout
         .contains(
            mouseX,
            mouseY,
            layout.x(),
            layout.listY(),
            layout.w(),
            layout.listH()
         )) {
         return false;
      }

      List<sg.ServerEventGroup> groups = this.model.getGroups();

      for (int groupIndex = 0; groupIndex < groups.size(); groupIndex++) {
         float cardX = layout.cardX(groupIndex);
         float cardY = layout.cardY(groupIndex) - this.scrollbar.getScroll();
         if (this.layout
               .contains(
                  mouseX,
                  mouseY,
                  cardX,
                  cardY,
                  layout.cardW(),
                  layout.cardH()
               )
            && !(this.getCardReveal(groupIndex, System.currentTimeMillis()) <= CARD_CLICK_REVEAL_THRESHOLD)) {
            sg.ServerEvent event = groups.get(groupIndex).lead();
            String serverCommand = sg.AnarchyServerNames.apiShortName(event.server());
            Minecraft minecraft = Minecraft.getInstance();
            if (!serverCommand.isEmpty() && minecraft.player != null) {
               minecraft.player.connection.sendCommand(serverCommand);
               this.lastJoinedGroup = groups.get(groupIndex).key();
               this.lastJoinTime = System.currentTimeMillis();
               return true;
            }

            return true;
         }
      }

      return false;
   }

   private float animate(String key, float target, long duration) {
      Animation animation = this.animations
         .computeIfAbsent(key, animationKey -> new Animation(Easing.SINE_IN_OUT, duration));
      animation.animateTo(target);
      return animation.getValue();
   }

   private void renderHeader(sg.ClickGuiLayout.Box box, int alpha) {
      float scale = this.layout.getScale();
      float fontSize = HEADER_FONT_SIZE * scale;
      float titleX = box.x() + HEADER_PADDING * scale;
      float titleY = box.y() + this.layout.getHeaderHeight() / 2.0F - Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F;
      Fonts.ICONS_NEW.get(fontSize).drawString(HEADER_ICON, titleX, titleY, this.layout.white(alpha));
      float iconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(HEADER_ICON_MEASURE);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            TITLE,
            titleX + iconWidth + HEADER_ICON_GAP * scale,
            titleY,
            this.layout.white(alpha)
         );
      float closeSize = CLOSE_BUTTON_SIZE * scale;
      float closeX = box.x()
         + box.w()
         - CLOSE_RIGHT_PADDING * scale
         - closeSize;
      float closeY = box.y() + this.layout.getHeaderHeight() / 2.0F - closeSize / 2.0F;
      Fonts.ICONS_NEW
         .get(CLOSE_ICON_SIZE * scale)
         .drawStringVerticallyCentered(
            CLOSE_ICON,
            closeX
               + closeSize / 2.0F
               - Fonts.ICONS_NEW.get(CLOSE_ICON_MEASURE_SIZE * scale).stringWidth(CLOSE_ICON_MEASURE) / 2.0F,
            closeY + closeSize / 2.0F - CLOSE_ICON_OFFSET_Y * scale,
            this.layout.subduedTextColor(alpha)
         );
   }

   public boolean isSearchFocused() {
      return this.searchPanel.isFocused();
   }

   private float renderRarityBars(
      int rarity, float x, float y, int alpha, int color
   ) {
      float scale = this.layout.getScale();
      float barWidth = RARITY_BAR_WIDTH * scale;

      for (int barIndex = 0; barIndex < 5; barIndex++) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x + barIndex * (barWidth + RARITY_BAR_GAP * scale),
            y - RARITY_BAR_OFFSET_Y * scale,
            barWidth,
            RARITY_BAR_HEIGHT * scale,
            RARITY_BAR_RADIUS * scale,
            barIndex < rarity ? color : this.layout.subduedTextColor(Math.round(alpha * INACTIVE_RARITY_ALPHA_FACTOR))
         );
      }

      return x
         + RARITY_BAR_COUNT * (barWidth + RARITY_MEASURE_BAR_GAP * scale)
         + RARITY_TEXT_GAP * scale;
   }

   private void renderToolbar(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      sg.ServerEventsPanel.Layout layout,
      float mouseX,
      float mouseY,
      int alpha
   ) {
      float scale = this.layout.getScale();
      float filtersButtonWidth = this.measureFiltersButton(scale);
      this.searchPanel
         .render(
            graphics,
            new sg.ClickGuiLayout.Box(
               layout.x(),
               layout.row1(),
               layout.w() - filtersButtonWidth - SEARCH_FILTER_GAP * scale,
               layout.bar()
            ),
            mouseX,
            mouseY,
            alpha / SEARCH_ALPHA_DIVISOR
         );
      this.renderFiltersButton(layout, filtersButtonWidth, mouseX, mouseY, alpha);
      sg.ServerEventBrowserModel.Scope selectedScope = this.model.isCurrentServerUnknown() ? sg.ServerEventBrowserModel.Scope.ALL : this.model.getScope();
      float scopeX = layout.x();

      for (sg.ServerEventBrowserModel.Scope scope : sg.ServerEventBrowserModel.Scope.values()) {
         float chipWidth = this.measureFilterChip(scope.getLabel(), "", scale);
         this.renderFilterChip(
            scope.getLabel(),
            "",
            scopeX,
            layout.row2(),
            chipWidth,
            layout.bar(),
            selectedScope == scope,
            this.layout
               .contains(
                  mouseX,
                  mouseY,
                  scopeX,
                  layout.row2(),
                  chipWidth,
                  layout.bar()
               ),
            alpha,
            0,
            "scope" + scope
         );
         scopeX += chipWidth + SCOPE_CHIP_GAP * scale;
      }

      this.renderResultCount(layout, alpha);
   }

   private float renderClockOrPhase(
      sg.ServerEvent event,
      float right,
      float y,
      int alpha,
      int color
   ) {
      float scale = this.layout.getScale();
      String clockLabel = event.clock();
      if (!clockLabel.isEmpty()) {
         float clockFontSize = CLOCK_FONT_SIZE * scale;
         float clockWidth = Fonts.SUS_MEDIUM.get(clockFontSize).stringWidth(clockLabel);
         Fonts.SUS_MEDIUM
            .get(clockFontSize)
            .drawStringVerticallyCentered(clockLabel, right - clockWidth, y, color);
         return clockWidth + CLOCK_RESERVED_GAP * scale;
      }

      sg.ServerEventPhase phase = event.phase();
      if (phase == null) {
         return 0.0F;
      }

      float phaseFontSize = PHASE_FONT_SIZE * scale;
      String phaseLabel = phase.getDisplayName().toUpperCase(Locale.ROOT);
      float phaseWidth = Fonts.SUS_MEDIUM.get(phaseFontSize).stringWidth(phaseLabel);
      Fonts.SUS_MEDIUM
         .get(phaseFontSize)
         .drawStringVerticallyCentered(
            phaseLabel,
            right - phaseWidth,
            y,
            ColorUtils.withAlpha(phase.getColor(), alpha)
         );
      return phaseWidth + PHASE_RESERVED_GAP * scale;
   }

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (button != 0) {
         return false;
      }

      this.model.markActive();
      sg.ServerEventsPanel.Layout panelLayout = this.computeLayout(box);
      float scale = this.layout.getScale();
      float filtersButtonWidth = this.measureFiltersButton(scale);
      float searchWidth = panelLayout.w() - filtersButtonWidth - CLICK_SEARCH_FILTER_GAP * scale;
      this.searchPanel
         .mouseClicked(
            new sg.ClickGuiLayout.Box(
               panelLayout.x(), panelLayout.row1(), searchWidth, panelLayout.bar()
            ),
            mouseX,
            mouseY,
            button
         );
      if (this.layout
         .contains(
            mouseX,
            mouseY,
            panelLayout.x(),
            panelLayout.row1(),
            searchWidth,
            panelLayout.bar()
         )) {
         return true;
      }

      if (this.layout
         .contains(
            mouseX,
            mouseY,
            panelLayout.right() - filtersButtonWidth,
            panelLayout.row1(),
            filtersButtonWidth,
            panelLayout.bar()
         )) {
         this.filtersExpanded = !this.filtersExpanded;
         return true;
      }

      float scopeX = panelLayout.x();

      for (sg.ServerEventBrowserModel.Scope scope : sg.ServerEventBrowserModel.Scope.values()) {
         float chipWidth = this.measureFilterChip(scope.getLabel(), "", scale);
         if (this.layout
            .contains(
               mouseX,
               mouseY,
               scopeX,
               panelLayout.row2(),
               chipWidth,
               panelLayout.bar()
            )) {
            this.model.setScope(scope);
            this.scrollbar.reset();
            return true;
         }

         scopeX += chipWidth + CLICK_SCOPE_GAP * scale;
      }

      if (this.filtersExpanded && this.filtersAnimation.getValue() > FILTER_CLICK_OPEN_THRESHOLD) {
         this.filterClickConsumed = false;
         this.layoutFilters(
            panelLayout.x(),
            panelLayout.w(),
            panelLayout.panelY(),
            mouseX,
            mouseY,
            255,
            2
         );
         if (this.filterClickConsumed) {
            return true;
         }

         if (this.layout
            .contains(
               mouseX,
               mouseY,
               panelLayout.x(),
               panelLayout.panelY(),
               panelLayout.w(),
               panelLayout.shown()
            )) {
            return true;
         }
      }

      if (this.scrollbar
         .mouseClicked(
            this.layout,
            mouseX,
            mouseY,
            panelLayout.listY(),
            panelLayout.listH(),
            panelLayout.barX(),
            panelLayout.barW(),
            panelLayout.gap(),
            this.getMaxScroll(panelLayout, this.model.getGroups().size())
         )) {
         this.scrollbarDragging = true;
         return true;
      } else {
         return this.clickEventCard(panelLayout, mouseX, mouseY);
      }
   }

   private float layoutFilters(
      float x,
      float width,
      float y,
      float mouseX,
      float mouseY,
      int alpha,
      int pass
   ) {
      float scale = this.layout.getScale();
      float rowHeight = FILTER_ROW_HEIGHT * scale;
      float rowGap = FILTER_ROW_GAP * scale;
      float sectionX = x;
      float nextY = y + 2.0F * scale;
      nextY = this.layoutSectionHeader(TYPE_HEADER, sectionX, nextY, alpha, pass);
      sg.ServerEventsPanel.FilterRowLayout filterRow = new sg.ServerEventsPanel.FilterRowLayout(
         sectionX, nextY, width, rowHeight, rowGap
      );

      for (sg.ServerEventBrowserModel.Type eventType : sg.ServerEventBrowserModel.Type.values()) {
         float typeChipWidth = this.measureFilterChip(
            eventType.getLabel(), eventType.getIcon(), scale
         );
         filterRow.wrapIfNeeded(typeChipWidth);
         if (pass == 1) {
            this.renderFilterChip(
               eventType.getLabel(),
               eventType.getIcon(),
               filterRow.x,
               filterRow.y,
               typeChipWidth,
               rowHeight,
               this.model.getType() == eventType,
               this.layout
                  .contains(
                     mouseX,
                     mouseY,
                     filterRow.x,
                     filterRow.y,
                     typeChipWidth,
                     rowHeight
                  ),
               alpha,
               0,
               "ft" + eventType
            );
         }

         if (pass == 2
            && this.layout
               .contains(
                  mouseX,
                  mouseY,
                  filterRow.x,
                  filterRow.y,
                  typeChipWidth,
                  rowHeight
               )) {
            this.model.setType(eventType);
            this.scrollbar.reset();
            this.filterClickConsumed = true;
         }

         filterRow.advance(typeChipWidth);
      }

      nextY = filterRow.bottom() + PHASE_SECTION_GAP * scale;
      nextY = this.layoutSectionHeader(PHASE_HEADER, sectionX, nextY, alpha, pass);
      filterRow = new sg.ServerEventsPanel.FilterRowLayout(
         sectionX, nextY, width, rowHeight, rowGap
      );

      for (sg.ServerEventPhase phase : sg.ServerEventPhase.values()) {
         float phaseChipWidth = this.measureFilterChip(phase.getDisplayName(), "", true, scale);
         filterRow.wrapIfNeeded(phaseChipWidth);
         if (pass == 1) {
            this.renderFilterChip(
               phase.getDisplayName(),
               "",
               filterRow.x,
               filterRow.y,
               phaseChipWidth,
               rowHeight,
               this.model.isPhaseSelected(phase),
               this.layout
                  .contains(
                     mouseX,
                     mouseY,
                     filterRow.x,
                     filterRow.y,
                     phaseChipWidth,
                     rowHeight
                  ),
               alpha,
               phase.getColor(),
               "fp" + phase
            );
         }

         if (pass == 2
            && this.layout
               .contains(
                  mouseX,
                  mouseY,
                  filterRow.x,
                  filterRow.y,
                  phaseChipWidth,
                  rowHeight
               )) {
            this.model.togglePhase(phase);
            this.scrollbar.reset();
            this.filterClickConsumed = true;
         }

         filterRow.advance(phaseChipWidth);
      }

      nextY = filterRow.bottom() + EVENT_SECTION_GAP * scale;
      nextY = this.layoutSectionHeader(EVENT_HEADER, sectionX, nextY, alpha, pass);
      filterRow = new sg.ServerEventsPanel.FilterRowLayout(
         sectionX, nextY, width, rowHeight, rowGap
      );

      for (sg.ServerEventKind eventKind : sg.ServerEventKind.values()) {
         float kindChipWidth = this.measureFilterChip(eventKind.getDisplayName(), "", true, scale);
         filterRow.wrapIfNeeded(kindChipWidth);
         if (pass == 1) {
            this.renderFilterChip(
               eventKind.getDisplayName(),
               "",
               filterRow.x,
               filterRow.y,
               kindChipWidth,
               rowHeight,
               this.model.isKindSelected(eventKind),
               this.layout
                  .contains(
                     mouseX,
                     mouseY,
                     filterRow.x,
                     filterRow.y,
                     kindChipWidth,
                     rowHeight
                  ),
               alpha,
               eventKind.getColor(),
               "fk" + eventKind
            );
         }

         if (pass == 2
            && this.layout
               .contains(
                  mouseX,
                  mouseY,
                  filterRow.x,
                  filterRow.y,
                  kindChipWidth,
                  rowHeight
               )) {
            this.model.toggleKind(eventKind);
            this.scrollbar.reset();
            this.filterClickConsumed = true;
         }

         filterRow.advance(kindChipWidth);
      }

      nextY = filterRow.bottom() + LOOT_SECTION_GAP * scale;
      nextY = this.layoutSectionHeader(LOOT_HEADER, sectionX, nextY, alpha, pass);
      filterRow = new sg.ServerEventsPanel.FilterRowLayout(
         sectionX, nextY, width, rowHeight, rowGap
      );

      for (sg.ServerEventLootTier lootTier : sg.ServerEventLootTier.values()) {
         float lootChipWidth = this.measureFilterChip(lootTier.getDisplayName(), "", true, scale);
         filterRow.wrapIfNeeded(lootChipWidth);
         if (pass == 1) {
            this.renderFilterChip(
               lootTier.getDisplayName(),
               "",
               filterRow.x,
               filterRow.y,
               lootChipWidth,
               rowHeight,
               this.model.isLootTierSelected(lootTier),
               this.layout
                  .contains(
                     mouseX,
                     mouseY,
                     filterRow.x,
                     filterRow.y,
                     lootChipWidth,
                     rowHeight
                  ),
               alpha,
               lootTier.getColor(),
               "fl" + lootTier
            );
         }

         if (pass == 2
            && this.layout
               .contains(
                  mouseX,
                  mouseY,
                  filterRow.x,
                  filterRow.y,
                  lootChipWidth,
                  rowHeight
               )) {
            this.model.toggleLootTier(lootTier);
            this.scrollbar.reset();
            this.filterClickConsumed = true;
         }

         filterRow.advance(lootChipWidth);
      }

      nextY = filterRow.bottom();
      if (this.model.hasActiveFilters()) {
         nextY += rowGap;
         float resetChipWidth = this.measureFilterChip(RESET_MEASURE_LABEL, "", scale);
         if (pass == 1) {
            this.renderFilterChip(
               RESET_LABEL,
               "",
               sectionX,
               nextY,
               resetChipWidth,
               rowHeight,
               false,
               this.layout
                  .contains(
                     mouseX,
                     mouseY,
                     sectionX,
                     nextY,
                     resetChipWidth,
                     rowHeight
                  ),
               alpha,
               0,
               RESET_ANIMATION_KEY
            );
         }

         if (pass == 2
            && this.layout
               .contains(
                  mouseX,
                  mouseY,
                  sectionX,
                  nextY,
                  resetChipWidth,
                  rowHeight
               )) {
            this.model.clearFacetFilters();
            this.searchPanel.reset();
            this.scrollbar.reset();
            this.filterClickConsumed = true;
         }

         nextY += rowHeight;
      }

      return nextY - y + FILTER_PANEL_BOTTOM_PADDING * scale;
   }

   public void clearSearch() {
      this.searchPanel.reset();
      this.model.setSearch("");
   }

   private sg.ServerEventsPanel.Layout computeLayout(sg.ClickGuiLayout.Box box) {
      float scale = this.layout.getScale();
      float padding = PANEL_PADDING * scale;
      float gap = PANEL_GAP * scale;
      float toolbarHeight = TOOLBAR_HEIGHT * scale;
      float firstRowY = box.y() + this.layout.getHeaderHeight() + padding;
      float secondRowY = firstRowY + toolbarHeight + gap;
      float filtersY = secondRowY + toolbarHeight + padding;
      float contentLeft = box.x() + padding;
      float contentRight = box.x() + box.w() - padding;
      float contentWidth = contentRight - contentLeft;
      float filtersHeight = this.layoutFilters(contentLeft, contentWidth, filtersY, 0.0F, 0.0F, 255, 0);
      float shownFiltersHeight = filtersHeight * this.filtersAnimation.getValue();
      float listY = filtersY + shownFiltersHeight;
      float listHeight = Math.max(
         0.0F, box.y() + box.h() - padding - listY
      );
      float scrollbarWidth = SCROLLBAR_WIDTH * scale;
      float scrollbarX = contentRight - scrollbarWidth;
      float itemAreaWidth = scrollbarX - gap - contentLeft;
      float cardWidth = (itemAreaWidth - gap * 2.0F) / CARD_COLUMNS;
      float cardHeight = cardWidth / CARD_IMAGE_ASPECT_RATIO + CARD_EXTRA_HEIGHT * scale;
      return new sg.ServerEventsPanel.Layout(
         contentLeft,
         contentRight,
         contentWidth,
         firstRowY,
         secondRowY,
         toolbarHeight,
         filtersY,
         filtersHeight,
         shownFiltersHeight,
         listY,
         listHeight,
         cardWidth,
         cardHeight,
         gap,
         itemAreaWidth,
         scrollbarX,
         scrollbarWidth
      );
   }

   public boolean charTyped(char character) {
      if (!this.searchPanel.charTyped(character)) {
         return false;
      }

      this.model.markActive();
      return true;
   }

   private void renderResultCount(sg.ServerEventsPanel.Layout layout, int alpha) {
      float scale = this.layout.getScale();
      if (this.model.getState() == sg.ServerEventBrowserModel.State.OK) {
         String resultLabel = this.model.hasActiveFilters() ? this.model.getGroups().size() + "/" + this.model.getEvents().size() : String.valueOf(this.model.getGroups().size());
         float fontSize = RESULT_COUNT_FONT_SIZE * scale;
         float badgeWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(resultLabel)
            + RESULT_COUNT_PADDING * scale;
         float badgeX = layout.right() - badgeWidth;
         sg.ShaderGuiDrawing.Rounded.draw(
            badgeX,
            layout.row2(),
            badgeWidth,
            layout.bar(),
            RESULT_COUNT_RADIUS * scale,
            this.layout.baseSurface(alpha)
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            badgeX,
            layout.row2(),
            badgeWidth,
            layout.bar(),
            RESULT_COUNT_OUTLINE_RADIUS * scale,
            this.layout.panelOutline(alpha),
            RESULT_COUNT_OUTLINE_THICKNESS * scale
         );
         Fonts.SUS_MEDIUM
            .get(fontSize)
            .drawStringVerticallyCentered(
               resultLabel,
               badgeX
                  + badgeWidth / 2.0F
                  - Fonts.SUS_MEDIUM.get(fontSize).stringWidth(resultLabel) / 2.0F,
               layout.row2() + layout.bar() / 2.0F,
               this.layout.getTheme().animatedPaletteColor(alpha)
            );
      }
   }

   private void renderFiltersButton(
      sg.ServerEventsPanel.Layout layout,
      float buttonWidth,
      float mouseX,
      float mouseY,
      int alpha
   ) {
      float scale = this.layout.getScale();
      float buttonX = layout.right() - buttonWidth;
      boolean hovered = this.layout
         .contains(
            mouseX,
            mouseY,
            buttonX,
            layout.row1(),
            buttonWidth,
            layout.bar()
         );
      boolean selected = this.filtersExpanded || this.model.hasActiveFilters();
      this.renderFilterChip(
         FILTERS_LABEL,
         FILTERS_ICON,
         buttonX,
         layout.row1(),
         buttonWidth,
         layout.bar(),
         selected,
         hovered,
         alpha,
         0,
         FILTERS_ANIMATION_KEY
      );
   }

   private void renderStateMessage(
      sg.ServerEventsPanel.Layout layout,
      String icon,
      String title,
      String detail,
      int alpha
   ) {
      float scale = this.layout.getScale();
      float centerX = layout.x() + layout.w() / 2.0F;
      float centerY = layout.listY() + layout.listH() / 2.0F;
      float iconSize = STATE_ICON_SIZE * scale;
      Fonts.ICONS_NEW
         .get(iconSize)
         .drawStringVerticallyCentered(
            icon,
            centerX - Fonts.ICONS_NEW.get(iconSize).stringWidth(icon) / 2.0F,
            centerY - STATE_ICON_OFFSET_Y * scale,
            this.layout.subduedTextColor(alpha)
         );
      float titleFontSize = STATE_TITLE_FONT_SIZE * scale;
      Fonts.SUS_MEDIUM
         .get(titleFontSize)
         .drawStringVerticallyCentered(
            title,
            centerX - Fonts.SUS_MEDIUM.get(titleFontSize).stringWidth(title) / 2.0F,
            centerY + STATE_TITLE_OFFSET_Y * scale,
            this.layout.white(alpha)
         );
      if (detail != null && !detail.isEmpty()) {
         float detailFontSize = STATE_DETAIL_FONT_SIZE * scale;
         String detailLabel = this.ellipsize(
            Fonts.SUS_MEDIUM, detailFontSize, detail, layout.w() - STATE_DETAIL_PADDING * scale
         );
         Fonts.SUS_MEDIUM
            .get(detailFontSize)
            .drawStringVerticallyCentered(
               detailLabel,
               centerX - Fonts.SUS_MEDIUM.get(detailFontSize).stringWidth(detailLabel) / 2.0F,
               centerY + STATE_DETAIL_OFFSET_Y * scale,
               this.layout.subduedTextColor(alpha)
            );
      }
   }

   @Override
   public boolean mouseDragged(float mouseX, float mouseY, int button) {
      if (button == 0 && this.scrollbarDragging && this.box != null) {
         sg.ServerEventsPanel.Layout panelLayout = this.computeLayout(this.box);
         return this.scrollbar
            .mouseDragged(
               panelLayout.listY(),
               panelLayout.listH(),
               this.computeLayout(this.box).barW(),
               mouseY,
               this.getMaxScroll(panelLayout, this.model.getGroups().size())
            );
      } else {
         return false;
      }
   }

   private record Layout(
      float x,
      float right,
      float w,
      float row1,
      float row2,
      float bar,
      float panelY,
      float panelH,
      float shown,
      float listY,
      float listH,
      float cardW,
      float cardH,
      float gap,
      float itemW,
      float barX,
      float barW
   ) {
      float cardY(int index) {
         return this.listY + index / 3 * (this.cardH + this.gap);
      }

      float cardX(int index) {
         return this.x + index % 3 * (this.cardW + this.gap);
      }
   }

   private static final class FilterRowLayout {
      private final float left;
      private final float width;
      private final float rowHeight;
      private final float gap;
      private float x;
      private float y;

      private void advance(float chipWidth) {
         this.x = this.x + (chipWidth + this.gap);
      }

      private void wrapIfNeeded(float chipWidth) {
         if (this.x > this.left && this.x + chipWidth > this.left + this.width) {
            this.x = this.left;
            this.y = this.y + (this.rowHeight + this.gap);
         }
      }

      private float bottom() {
         return this.y + this.rowHeight;
      }

      private FilterRowLayout(
         float left, float y, float width, float rowHeight, float gap
      ) {
         this.left = left;
         this.width = width;
         this.rowHeight = rowHeight;
         this.gap = gap;
         this.x = left;
         this.y = y;
      }
   }
}
