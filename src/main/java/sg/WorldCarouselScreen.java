package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

public class WorldCarouselScreen extends sg.MenuPageScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final SimpleDateFormat LAST_PLAYED_FORMAT = new SimpleDateFormat(sg.WorldCarouselScreen.LAST_PLAYED_DATE_PATTERN, Locale.forLanguageTag(sg.WorldCarouselScreen.LAST_PLAYED_DATE_LOCALE));
   private static final float 诶ч = 210.0F;
   private static final float 诶Ь = 140.0F;
   private static final float 诶Б = 20.0F;
   private static final float 诶2 = 1.14F;
   private static final float 诶西 = 0.9F;
   private final List<LevelSummary> worlds = new ArrayList<>();
   private final Map<String, Integer> iconTextures = new HashMap<>();
   private String searchQuery = "";
   private boolean loading = true;
   private boolean loadFailed;
   private int selectedIndex;
   private float animatedSelectedIndex;
   private final sg.UiMotion.Spring selectionSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring createButtonSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.TextWipeTransition worldTitleTransition = new sg.TextWipeTransition();
   private final sg.TextWipeTransition worldDescriptionTransition = new sg.TextWipeTransition();
   private sg.AnimatedIconButton playButton;
   private sg.AnimatedIconButton deleteButton;
   private static final String SCREEN_TITLE = "Worlds";
   private static final String SECTION_LABEL = "ОДИНОЧНАЯ ИГРА";
   private static final String HEADING_LABEL = "Твои миры";
   private static final String LOADING_DESCRIPTION = "Ищем сохранения…";
   private static final String WORLD_COUNT_SINGULAR_SUFFIX = "мир";
   private static final String WORLD_COUNT_FEW_SUFFIX = "мира";
   private static final String WORLD_COUNT_MANY_SUFFIX = "миров";
   private static final float ACTION_BUTTON_INITIAL_WIDTH = 150.0F;
   private static final float ACTION_BUTTON_HEIGHT = 38.0F;
   private static final float ACTION_BUTTONS_TITLE_Y_OFFSET = 64.0F;
   private static final float PLAY_BUTTON_INITIAL_CENTER_GAP = 5.0F;
   private static final String INITIAL_PLAY_BUTTON_LABEL = "Играть";
   private static final float PLAY_BUTTON_FONT_SIZE = 12.5F;
   private static final float DELETE_BUTTON_CENTER_GAP = 5.0F;
   private static final String DELETE_BUTTON_LABEL = "Удалить";
   private static final float DELETE_BUTTON_FONT_SIZE = 12.5F;
   private static final int DELETE_BUTTON_FOCUS_COLOR = -1673105;
   private static final float CAROUSEL_BOTTOM_OFFSET = 119.799995F;
   private static final float WORLD_TITLE_ABOVE_CAROUSEL_OFFSET = 229.79999F;
   private static final String WORLD_LIST_FAILURE_LOG = "Не удалось найти миры";
   private static final String WORLD_ICON_FAILURE_LOG = "Не удалось загрузить иконку мира {}";
   private static final String HARDCORE_MODE_LABEL = "Хардкор";
   private static final String CREATIVE_MODE_LABEL = "Творческий";
   private static final String ADVENTURE_MODE_LABEL = "Приключение";
   private static final String SPECTATOR_MODE_LABEL = "Наблюдатель";
   private static final String SURVIVAL_MODE_LABEL = "Выживание";
   private static final String NEVER_PLAYED_LABEL = "ещё не открывался";
   private static final float BOTTOM_SHADE_SCREEN_HEIGHT_RATIO = 0.55F;
   private static final float BOTTOM_SHADE_MAX_HEIGHT = 520.0F;
   private static final int BOTTOM_SHADE_SECOND_COLOR = -1727723765;
   private static final int BOTTOM_SHADE_FOURTH_COLOR = -1727723765;
   private static final String CREATE_BUTTON_LABEL = "Создать мир";
   private static final String PLAY_BUTTON_LABEL = "Играть";
   private static final float PLAY_BUTTON_ANIMATED_BASE_WIDTH = 150.0F;
   private static final float COMBINED_ACTION_BUTTON_GAP = 10.0F;
   private static final float PLAY_BUTTON_ANIMATED_CENTER_GAP = 5.0F;
   private static final String LOADING_WORLD_LABEL = "Загрузка…";
   private static final String SAVES_READ_FAILURE_LABEL = "Не получилось прочитать папку saves";
   private static final float WORLD_LOAD_STATUS_Y_OFFSET = 20.0F;
   private static final float WORLD_LOAD_STATUS_FONT_SIZE = 13.0F;
   private static final int WORLD_LOAD_STATUS_COLOR = -3551014;
   private static final String MAIN_NEW_WORLD_TITLE = "Новый мир";
   private static final String NEW_WORLD_DESCRIPTION = "Сид, режим и правила — на следующем шаге";
   private static final float WORLD_HEADING_ELLIPSIS_FONT_SIZE = 30.0F;
   private static final float WORLD_HEADING_MAX_WIDTH_RATIO = 0.6F;
   private static final float WORLD_HEADING_FONT_SIZE = 30.0F;
   private static final int WORLD_HEADING_COLOR = -788742;
   private static final float WORLD_DESCRIPTION_TOP_OFFSET = 40.0F;
   private static final float WORLD_DESCRIPTION_FONT_SIZE = 11.0F;
   private static final int WORLD_DESCRIPTION_COLOR = -3551014;
   private static final float SEARCH_CHIP_WIDTH_FONT_SIZE = 11.0F;
   private static final float SEARCH_CHIP_HORIZONTAL_PADDING = 28.0F;
   private static final float SEARCH_CHIP_TOP_GAP = 44.0F;
   private static final float SEARCH_CHIP_HEIGHT = 28.0F;
   private static final float SEARCH_CHIP_CORNER_RADIUS = 14.0F;
   private static final float SEARCH_CHIP_FILL_OPACITY = 0.16F;
   private static final float SEARCH_CHIP_TEXT_TOP_INSET = 8.5F;
   private static final float SEARCH_CHIP_FONT_SIZE = 11.0F;
   private static final int SEARCH_CHIP_TEXT_COLOR = -788742;
   private static final String INPUT_HINT_LABEL = "←  →  выбрать     Enter  играть     Del  удалить     печатай — поиск";
   private static final float INPUT_HINT_BOTTOM_INSET = 22.0F;
   private static final float INPUT_HINT_FONT_SIZE = 9.5F;
   private static final int INPUT_HINT_COLOR = -3551014;
   private static final float CARD_DRAW_SPACING = 230.0F;
   private static final float MAX_RENDERED_CARD_DISTANCE = 4.5F;
   private static final float UNSELECTED_CARD_SCALE = 0.9F;
   private static final float SELECTED_CARD_SCALE = 1.14F;
   private static final float WORLD_CARD_WIDTH = 210.0F;
   private static final float WORLD_CARD_HEIGHT = 140.0F;
   private static final float CARD_SIDE_EXPANSION_RATIO = 0.13999999F;
   private static final float CARD_SIDE_EXPANSION_BASE_WIDTH = 210.0F;
   private static final float CARD_SIDE_EXPANSION_HALF_FACTOR = 0.5F;
   private static final float UNSELECTED_CARD_Y_OFFSET = 10.0F;
   private static final float CARD_FADE_DISTANCE_START = 2.5F;
   private static final float CARD_VISIBILITY_EPSILON = 0.01F;
   private static final float CARD_CORNER_RADIUS = 20.0F;
   private static final float SELECTED_PANEL_FILL_THRESHOLD = 0.5F;
   private static final float SELECTED_CARD_PANEL_FILL_OPACITY = 0.2F;
   private static final float HOVERED_CARD_PANEL_FILL_OPACITY = 0.14F;
   private static final float IDLE_CARD_PANEL_FILL_OPACITY = 0.08F;
   private static final float CARD_TEXT_PADDING = 16.0F;
   private static final float NEW_WORLD_SELECTION_STROKE_THRESHOLD = 0.5F;
   private static final int NEW_WORLD_SELECTED_STROKE_COLOR = -8210689;
   private static final float NEW_WORLD_SELECTION_STROKE_OPACITY_START = 0.5F;
   private static final float NEW_WORLD_PLUS_FONT_SIZE = 34.0F;
   private static final String NEW_WORLD_PLUS_GLYPH = "+";
   private static final float NEW_WORLD_PLUS_BASELINE_RATIO = 0.72F;
   private static final int NEW_WORLD_PLUS_COLOR = -788742;
   private static final String NEW_WORLD_CARD_LABEL = "Новый мир";
   private static final float NEW_WORLD_LABEL_BOTTOM_INSET = 12.0F;
   private static final float NEW_WORLD_LABEL_FONT_SIZE = 12.0F;
   private static final int NEW_WORLD_LABEL_COLOR = -3551014;
   private static final float WORLD_ICON_BASE_OPACITY = 0.75F;
   private static final float WORLD_ICON_SELECTION_OPACITY_RANGE = 0.25F;
   private static final int FALLBACK_FIRST_OPAQUE_ALPHA_MASK = -16777216;
   private static final int FALLBACK_SECOND_OPAQUE_ALPHA_MASK = -16777216;
   private static final float FALLBACK_FIRST_COLOR_OPACITY = 0.85F;
   private static final float FALLBACK_SECOND_COLOR_OPACITY = 0.85F;
   private static final float FALLBACK_THIRD_COLOR_OPACITY = 0.85F;
   private static final float FALLBACK_FOURTH_COLOR_OPACITY = 0.85F;
   private static final String MISSING_ICON_GLYPH = "?";
   private static final float MISSING_WORLD_ICON_FONT_SIZE = 42.0F;
   private static final float MISSING_WORLD_ICON_CENTER_Y_RATIO = 0.36F;
   private static final int MISSING_WORLD_ICON_TEXT_COLOR = 1509949439;
   private static final float WORLD_CARD_BOTTOM_SHADE_HEIGHT_RATIO = 0.62F;
   private static final int WORLD_CARD_SHADE_SECOND_COLOR = -1073280497;
   private static final int WORLD_CARD_SHADE_FOURTH_COLOR = -1073280497;
   private static final int WORLD_CARD_OUTLINE_COLOR = 738197503;
   private static final float WORLD_SELECTION_STROKE_THRESHOLD = 0.5F;
   private static final int WORLD_SELECTED_STROKE_COLOR = -8210689;
   private static final float WORLD_SELECTION_STROKE_OPACITY_START = 0.5F;
   private static final float WORLD_CARD_TITLE_ELLIPSIS_FONT_SIZE = 13.0F;
   private static final float WORLD_CARD_TITLE_BOTTOM_INSET = 30.0F;
   private static final float WORLD_CARD_TITLE_FONT_SIZE = 13.0F;
   private static final int WORLD_CARD_TITLE_COLOR = -788742;
   private static final float WORLD_CARD_MODE_BOTTOM_INSET = 12.0F;
   private static final float WORLD_CARD_MODE_FONT_SIZE = 10.0F;
   private static final int WORLD_CARD_MODE_COLOR = -3551014;
   private static final String DELETE_IRREVERSIBLE_LABEL = "Это нельзя отменить.";
   private static final float CARD_CLICK_SPACING = 230.0F;
   private static final float CARD_CLICK_BAND_HEIGHT = 159.59999F;
   private static final String WORLD_DELETE_FAILURE_LOG = "Не удалось удалить мир {}";
   private static final String WORLD_READ_FAILURE_LOG = "Не удалось прочитать миры";
   private static final String LAST_PLAYED_DATE_PATTERN = "d MMM, HH:mm";
   private static final String LAST_PLAYED_DATE_LOCALE = "ru";

   @Override
   protected void drawContent(int mouseX, int mouseY) {
      List<LevelSummary> visibleWorlds = this.filteredWorlds();
      int cardCount = visibleWorlds.size() + 1;
      this.selectedIndex = Mth.clamp(this.selectedIndex, 0, cardCount - 1);
      this.animatedSelectedIndex = this.selectionSpring.update(this.selectedIndex);
      float bottomFadeHeight = Math.min(this.height * BOTTOM_SHADE_SCREEN_HEIGHT_RATIO, BOTTOM_SHADE_MAX_HEIGHT * this.scale);
      sg.UiRenderer.drawRoundedRect(
         0.0F, this.height - bottomFadeHeight, this.width, bottomFadeHeight, sg.CornerRadii.zero(), 0, BOTTOM_SHADE_SECOND_COLOR, 0, BOTTOM_SHADE_FOURTH_COLOR
      );
      sg.UiRenderer.flushGui(this.graphics);
      LevelSummary selectedWorld = this.selectedWorld();
      boolean createSelected = selectedWorld == null;
      this.playButton.setMessage(Component.literal(createSelected ? CREATE_BUTTON_LABEL : PLAY_BUTTON_LABEL));
      this.playButton.icon(createSelected ? sg.UiIcon.SPARKLES : sg.UiIcon.GAMEPAD);
      this.playButton.active = createSelected || !selectedWorld.isDisabled();
      this.deleteButton.visible = !createSelected;
      float createProgress = this.createButtonSpring.update(createSelected ? 1.0F : 0.0F);
      int baseButtonWidth = this.scaledPixels(PLAY_BUTTON_ANIMATED_BASE_WIDTH);
      int playButtonWidth = Math.round(
         Mth.lerp(createProgress, baseButtonWidth, baseButtonWidth * 2 + this.scaledPixels(COMBINED_ACTION_BUTTON_GAP))
      );
      this.playButton.setWidth(playButtonWidth);
      this.playButton
         .setX(
            Math.round(
               Mth.lerp(
                  createProgress,
                  this.width / 2 - baseButtonWidth - this.scaledPixels(PLAY_BUTTON_ANIMATED_CENTER_GAP),
                  this.width / 2 - playButtonWidth / 2
               )
            )
         );
      float titleReveal = this.revealProgress(3);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(titleReveal));
      float centerX = this.width / 2.0F;
      float titleY = this.worldTitleY();
      if (!this.loading && !this.loadFailed) {
         String titleText = createSelected ? MAIN_NEW_WORLD_TITLE : selectedWorld.getLevelName();
         String descriptionText = createSelected ? NEW_WORLD_DESCRIPTION : gameModeLabel(selectedWorld) + "  ·  " + lastPlayedLabel(selectedWorld);
         this.worldTitleTransition
            .render(
               this.ellipsize(titleText, WORLD_HEADING_ELLIPSIS_FONT_SIZE, this.width * WORLD_HEADING_MAX_WIDTH_RATIO),
               centerX,
               titleY,
               WORLD_HEADING_FONT_SIZE * this.scale,
               WORLD_HEADING_COLOR,
               1,
               titleReveal
            );
         this.worldDescriptionTransition
            .render(
               descriptionText,
               centerX,
               titleY + WORLD_DESCRIPTION_TOP_OFFSET * this.scale,
               WORLD_DESCRIPTION_FONT_SIZE * this.scale,
               WORLD_DESCRIPTION_COLOR,
               1,
               titleReveal
            );
      } else {
         sg.UiRenderer.drawCenteredText(this.loading ? LOADING_WORLD_LABEL : SAVES_READ_FAILURE_LABEL, centerX, titleY + WORLD_LOAD_STATUS_Y_OFFSET * this.scale, WORLD_LOAD_STATUS_FONT_SIZE * this.scale, WORLD_LOAD_STATUS_COLOR);
      }

      if (!this.searchQuery.isEmpty()) {
         String searchLabel = "Поиск: " + this.searchQuery;
         float searchBadgeWidth = sg.UiRenderer.textWidth(searchLabel, SEARCH_CHIP_WIDTH_FONT_SIZE * this.scale) + SEARCH_CHIP_HORIZONTAL_PADDING * this.scale;
         float searchBadgeY = titleY - SEARCH_CHIP_TOP_GAP * this.scale;
         this.drawPanel(
            centerX - searchBadgeWidth / 2.0F,
            searchBadgeY,
            searchBadgeWidth,
            SEARCH_CHIP_HEIGHT * this.scale,
            SEARCH_CHIP_CORNER_RADIUS * this.scale,
            1.0F,
            SEARCH_CHIP_FILL_OPACITY
         );
         sg.UiRenderer.drawCenteredText(searchLabel, centerX, searchBadgeY + SEARCH_CHIP_TEXT_TOP_INSET * this.scale, SEARCH_CHIP_FONT_SIZE * this.scale, SEARCH_CHIP_TEXT_COLOR);
      }

      this.drawWorldCards(visibleWorlds, mouseX, mouseY);
      sg.UiRenderer.setImageBlur(0.0F);
      String inputHint = INPUT_HINT_LABEL;
      sg.UiRenderer.drawCenteredText(
         inputHint, centerX, this.height - INPUT_HINT_BOTTOM_INSET * this.scale, INPUT_HINT_FONT_SIZE * this.scale, sg.UiStyleMath.scaleAlpha(INPUT_HINT_COLOR, this.revealProgress(6))
      );
   }

   @Override
   protected String description() {
      return this.loading ? LOADING_DESCRIPTION : this.worlds.size() + " " + worldCountSuffix(this.worlds.size());
   }

   @Override
   protected void buildContent() {
      int buttonWidth = this.scaledPixels(ACTION_BUTTON_INITIAL_WIDTH);
      int buttonHeight = this.scaledPixels(ACTION_BUTTON_HEIGHT);
      int buttonY = this.worldTitleY() + this.scaledPixels(ACTION_BUTTONS_TITLE_Y_OFFSET);
      this.playButton = new sg.AnimatedIconButton(
            this.width / 2 - buttonWidth - this.scaledPixels(PLAY_BUTTON_INITIAL_CENTER_GAP),
            buttonY,
            buttonWidth,
            buttonHeight,
            Component.literal(INITIAL_PLAY_BUTTON_LABEL),
            sg.UiIcon.GAMEPAD,
            4,
            this::playSelectedOrCreateWorld
         )
         .fontSize(PLAY_BUTTON_FONT_SIZE * this.scale)
         .centered()
         .entranceIndex(4);
      this.deleteButton = new sg.AnimatedIconButton(
            this.width / 2 + this.scaledPixels(DELETE_BUTTON_CENTER_GAP),
            buttonY,
            buttonWidth,
            buttonHeight,
            Component.literal(DELETE_BUTTON_LABEL),
            sg.UiIcon.TRASH,
            0,
            this::confirmDeleteWorld
         )
         .fontSize(DELETE_BUTTON_FONT_SIZE * this.scale)
         .focusColor(DELETE_BUTTON_FOCUS_COLOR)
         .centered()
         .entranceIndex(5);
      this.addRenderableWidget(this.playButton);
      this.addRenderableWidget(this.deleteButton);
      this.loadWorlds();
   }

   private static String worldCountSuffix(int count) {
      int lastDigit = count % 10;
      int lastTwoDigits = count % 100;
      if (lastDigit == 1 && lastTwoDigits != 11) {
         return WORLD_COUNT_SINGULAR_SUFFIX;
      } else {
         return lastDigit < 2 || lastDigit > 4 || lastTwoDigits >= 12 && lastTwoDigits <= 14
            ? WORLD_COUNT_MANY_SUFFIX
            : WORLD_COUNT_FEW_SUFFIX;
      }
   }

   private LevelSummary selectedWorld() {
      List<LevelSummary> visibleWorlds = this.filteredWorlds();
      return this.selectedIndex >= 0 && this.selectedIndex < visibleWorlds.size() ? visibleWorlds.get(this.selectedIndex) : null;
   }

   private static String lastPlayedLabel(LevelSummary world) {
      long lastPlayedMillis = world.getLastPlayed();
      return lastPlayedMillis <= 0L ? NEVER_PLAYED_LABEL : LAST_PLAYED_FORMAT.format(new Date(lastPlayedMillis));
   }

   private void confirmDeleteWorld() {
      LevelSummary worldToDelete = this.selectedWorld();
      if (worldToDelete != null) {
         this.minecraft
            .setScreen(
               new ConfirmScreen(
                  deleteConfirmed -> {
                     if (deleteConfirmed) {
                        try (LevelStorageSource.LevelStorageAccess worldAccess = this.minecraft
                              .getLevelSource()
                              .createAccess(worldToDelete.getLevelId())) {
                           worldAccess.deleteLevel();
                        } catch (IOException deleteFailure) {
                           LOGGER.warn(WORLD_DELETE_FAILURE_LOG, worldToDelete.getLevelId(), deleteFailure);
                        }
                     }

                     this.minecraft.setScreen(this);
                  },
                  Component.literal("Удалить мир «" + worldToDelete.getLevelName() + "»?"),
                  Component.literal(DELETE_IRREVERSIBLE_LABEL)
               )
            );
      }
   }

   private void drawWorldCards(List<LevelSummary> worlds, int mouseX, int mouseY) {
      int cardCount = worlds.size() + 1;
      float centerX = this.width / 2.0F;
      float centerY = this.carouselCenterY();
      float cardSpacing = CARD_DRAW_SPACING * this.scale;

      for (int cardIndex = 0; cardIndex < cardCount; cardIndex++) {
         float relativeIndex = cardIndex - this.animatedSelectedIndex;
         float distanceFromSelection = Math.abs(relativeIndex);
         if (!(distanceFromSelection > MAX_RENDERED_CARD_DISTANCE)) {
            float selectionWeight = Mth.clamp(1.0F - distanceFromSelection, 0.0F, 1.0F);
            float cardScale = Mth.lerp(selectionWeight, UNSELECTED_CARD_SCALE, SELECTED_CARD_SCALE);
            float cardWidth = WORLD_CARD_WIDTH * this.scale * cardScale;
            float cardHeight = WORLD_CARD_HEIGHT * this.scale * cardScale;
            float cardX = centerX
               + relativeIndex * cardSpacing
               + Math.signum(relativeIndex) * Math.min(distanceFromSelection, 1.0F) * CARD_SIDE_EXPANSION_RATIO * CARD_SIDE_EXPANSION_BASE_WIDTH * this.scale * CARD_SIDE_EXPANSION_HALF_FACTOR
               - cardWidth / 2.0F;
            float cardY = centerY
               - cardHeight / 2.0F
               + (1.0F - selectionWeight) * UNSELECTED_CARD_Y_OFFSET * this.scale;
            float cardAlpha = this.revealProgress(7 + Math.min(cardIndex, 6))
               * Mth.clamp(1.0F - (distanceFromSelection - CARD_FADE_DISTANCE_START) / 2.0F, 0.0F, 1.0F);
            sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(cardAlpha));
            if (!(cardAlpha <= CARD_VISIBILITY_EPSILON)) {
               float cornerRadius = CARD_CORNER_RADIUS * this.scale * cardScale;
               boolean hovered = mouseX >= cardX
                  && mouseX <= cardX + cardWidth
                  && mouseY >= cardY
                  && mouseY <= cardY + cardHeight;
               this.drawPanel(
                  cardX,
                  cardY,
                  cardWidth,
                  cardHeight,
                  cornerRadius,
                  cardAlpha,
                  selectionWeight > SELECTED_PANEL_FILL_THRESHOLD ? SELECTED_CARD_PANEL_FILL_OPACITY : (hovered ? HOVERED_CARD_PANEL_FILL_OPACITY : IDLE_CARD_PANEL_FILL_OPACITY)
               );
               float contentPadding = CARD_TEXT_PADDING * this.scale * cardScale;
               if (cardIndex == worlds.size()) {
                  if (selectionWeight > NEW_WORLD_SELECTION_STROKE_THRESHOLD) {
                     sg.UiRenderer.drawInsetStroke(
                        cardX,
                        cardY,
                        cardWidth,
                        cardHeight,
                        sg.CornerRadii.all(cornerRadius),
                        2.0F * this.scale,
                        sg.UiStyleMath.scaleAlpha(NEW_WORLD_SELECTED_STROKE_COLOR, cardAlpha * (selectionWeight - NEW_WORLD_SELECTION_STROKE_OPACITY_START) * 2.0F)
                     );
                  }

                  float plusFontSize = NEW_WORLD_PLUS_FONT_SIZE * this.scale * cardScale;
                  sg.UiRenderer.drawCenteredText(
                     NEW_WORLD_PLUS_GLYPH,
                     cardX + cardWidth / 2.0F,
                     cardY + cardHeight / 2.0F - plusFontSize * NEW_WORLD_PLUS_BASELINE_RATIO,
                     plusFontSize,
                     sg.UiStyleMath.scaleAlpha(NEW_WORLD_PLUS_COLOR, cardAlpha)
                  );
                  sg.UiRenderer.drawCenteredText(
                     NEW_WORLD_CARD_LABEL,
                     cardX + cardWidth / 2.0F,
                     cardY + cardHeight - contentPadding - NEW_WORLD_LABEL_BOTTOM_INSET * this.scale * cardScale,
                     NEW_WORLD_LABEL_FONT_SIZE * this.scale * cardScale,
                     sg.UiStyleMath.scaleAlpha(NEW_WORLD_LABEL_COLOR, cardAlpha)
                  );
               } else {
                  LevelSummary world = worlds.get(cardIndex);
                  String worldName = world.getLevelName();
                  Integer iconTexture = this.iconTextures.get(world.getLevelId());
                  if (iconTexture != null) {
                     sg.UiRenderer.drawImage(
                        iconTexture,
                        cardX,
                        cardY,
                        cardWidth,
                        cardHeight,
                        sg.CornerRadii.all(cornerRadius),
                        cardAlpha * (WORLD_ICON_BASE_OPACITY + selectionWeight * WORLD_ICON_SELECTION_OPACITY_RANGE),
                        1.0F
                     );
                  } else {
                     int nameHash = worldName.hashCode();
                     int fallbackPrimaryColor = FALLBACK_FIRST_OPAQUE_ALPHA_MASK
                        | 48 + (nameHash & 63) << 16
                        | 64 + (nameHash >> 6 & 63) << 8
                        | 96 + (nameHash >> 12 & 95);
                     int fallbackSecondaryColor = FALLBACK_SECOND_OPAQUE_ALPHA_MASK
                        | 24 + (nameHash >> 18 & 47) << 16
                        | 32 + (nameHash >> 3 & 47) << 8
                        | 56 + (nameHash >> 9 & 63);
                     sg.UiRenderer.drawRoundedRect(
                        cardX,
                        cardY,
                        cardWidth,
                        cardHeight,
                        sg.CornerRadii.all(cornerRadius),
                        sg.UiStyleMath.scaleAlpha(fallbackPrimaryColor, cardAlpha * FALLBACK_FIRST_COLOR_OPACITY),
                        sg.UiStyleMath.scaleAlpha(fallbackSecondaryColor, cardAlpha * FALLBACK_SECOND_COLOR_OPACITY),
                        sg.UiStyleMath.scaleAlpha(fallbackSecondaryColor, cardAlpha * FALLBACK_THIRD_COLOR_OPACITY),
                        sg.UiStyleMath.scaleAlpha(fallbackPrimaryColor, cardAlpha * FALLBACK_FOURTH_COLOR_OPACITY)
                     );
                     String fallbackGlyph = worldName.isEmpty()
                        ? MISSING_ICON_GLYPH
                        : worldName.substring(0, 1).toUpperCase(Locale.ROOT);
                     float fallbackFontSize = MISSING_WORLD_ICON_FONT_SIZE * this.scale * cardScale;
                     sg.UiRenderer.drawCenteredText(
                        fallbackGlyph,
                        cardX + cardWidth / 2.0F,
                        cardY + cardHeight * MISSING_WORLD_ICON_CENTER_Y_RATIO - fallbackFontSize / 2.0F,
                        fallbackFontSize,
                        sg.UiStyleMath.scaleAlpha(MISSING_WORLD_ICON_TEXT_COLOR, cardAlpha)
                     );
                  }

                  float overlayHeight = cardHeight * WORLD_CARD_BOTTOM_SHADE_HEIGHT_RATIO;
                  sg.CornerRadii overlayRadii = sg.CornerRadii.of(
                     cornerRadius, 0.0F, cornerRadius, 0.0F
                  );
                  sg.UiRenderer.drawRoundedRect(
                     cardX,
                     cardY + cardHeight - overlayHeight,
                     cardWidth,
                     overlayHeight,
                     overlayRadii,
                     0,
                     sg.UiStyleMath.scaleAlpha(WORLD_CARD_SHADE_SECOND_COLOR, cardAlpha),
                     0,
                     sg.UiStyleMath.scaleAlpha(WORLD_CARD_SHADE_FOURTH_COLOR, cardAlpha)
                  );
                  sg.UiRenderer.drawInsetStroke(
                     cardX,
                     cardY,
                     cardWidth,
                     cardHeight,
                     sg.CornerRadii.all(cornerRadius),
                     Math.max(1.0F, this.scale),
                     sg.UiStyleMath.scaleAlpha(WORLD_CARD_OUTLINE_COLOR, cardAlpha)
                  );
                  if (selectionWeight > WORLD_SELECTION_STROKE_THRESHOLD) {
                     sg.UiRenderer.drawInsetStroke(
                        cardX,
                        cardY,
                        cardWidth,
                        cardHeight,
                        sg.CornerRadii.all(cornerRadius),
                        2.0F * this.scale,
                        sg.UiStyleMath.scaleAlpha(WORLD_SELECTED_STROKE_COLOR, cardAlpha * (selectionWeight - WORLD_SELECTION_STROKE_OPACITY_START) * 2.0F)
                     );
                  }

                  float textWidth = cardWidth - contentPadding * 2.0F;
                  sg.UiRenderer.drawText(
                     this.ellipsize(worldName, WORLD_CARD_TITLE_ELLIPSIS_FONT_SIZE * cardScale, textWidth),
                     cardX + contentPadding,
                     cardY + cardHeight - contentPadding - WORLD_CARD_TITLE_BOTTOM_INSET * this.scale * cardScale,
                     WORLD_CARD_TITLE_FONT_SIZE * this.scale * cardScale,
                     sg.UiStyleMath.scaleAlpha(WORLD_CARD_TITLE_COLOR, cardAlpha)
                  );
                  sg.UiRenderer.drawText(
                     gameModeLabel(world),
                     cardX + contentPadding,
                     cardY + cardHeight - contentPadding - WORLD_CARD_MODE_BOTTOM_INSET * this.scale * cardScale,
                     WORLD_CARD_MODE_FONT_SIZE * this.scale * cardScale,
                     sg.UiStyleMath.scaleAlpha(WORLD_CARD_MODE_COLOR, cardAlpha)
                  );
               }
            }
         }
      }
   }

   private int worldTitleY() {
      return this.carouselCenterY() - this.scaledPixels(WORLD_TITLE_ABOVE_CAROUSEL_OFFSET);
   }

   @Override
   protected String section() {
      return SECTION_LABEL;
   }

   private void releaseIconTextures() {
      for (int textureId : this.iconTextures.values()) {
         TextureUtil.releaseTextureId(textureId);
      }

      this.iconTextures.clear();
   }

   @Override
   protected String heading() {
      return HEADING_LABEL;
   }

   @Override
   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (key == 263) {
         this.selectedIndex = Math.max(0, this.selectedIndex - 1);
         return true;
      } else if (key == 262) {
         this.selectedIndex = Math.min(this.filteredWorlds().size(), this.selectedIndex + 1);
         return true;
      } else if (key == 257 || key == 335) {
         this.playSelectedOrCreateWorld();
         return true;
      } else if (key == 261) {
         this.confirmDeleteWorld();
         return true;
      } else if (key == 259 && !this.searchQuery.isEmpty()) {
         this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
         this.selectedIndex = 0;
         return true;
      } else if (key == 256 && !this.searchQuery.isEmpty()) {
         this.searchQuery = "";
         this.selectedIndex = 0;
         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (super.mouseClicked(mouseX, mouseY, button)) {
         return true;
      }

      List<LevelSummary> visibleWorlds = this.filteredWorlds();
      int cardCount = visibleWorlds.size() + 1;
      float centerX = this.width / 2.0F;
      float centerY = this.carouselCenterY();
      float cardSpacing = CARD_CLICK_SPACING * this.scale;
      if (Math.abs(mouseY - centerY) > CARD_CLICK_BAND_HEIGHT * this.scale / 2.0F) {
         return false;
      }

      int clickedIndex = Math.round(this.animatedSelectedIndex + (float)((mouseX - centerX) / cardSpacing));
      if (clickedIndex >= 0 && clickedIndex < cardCount) {
         if (clickedIndex == this.selectedIndex) {
            this.playSelectedOrCreateWorld();
         } else {
            this.selectedIndex = clickedIndex;
         }

         return true;
      } else {
         return false;
      }
   }

   private int carouselCenterY() {
      return this.height - this.scaledPixels(CAROUSEL_BOTTOM_OFFSET);
   }

   @Override
   protected boolean drawsMenuBackdrop() {
      return false;
   }

   private void playSelectedOrCreateWorld() {
      LevelSummary world = this.selectedWorld();
      if (world == null) {
         CreateWorldScreen.openFresh(this.minecraft, this);
      } else if (!world.isDisabled()) {
         this.minecraft.createWorldOpenFlows().openWorld(world.getLevelId(), () -> this.minecraft.setScreen(this));
      }
   }

   @Override
   public void removed() {
      this.releaseIconTextures();
   }

   private List<LevelSummary> filteredWorlds() {
      if (this.searchQuery.isEmpty()) {
         return this.worlds;
      }

      String normalizedQuery = this.searchQuery.toLowerCase(Locale.ROOT);
      List<LevelSummary> matchingWorlds = new ArrayList<>();

      for (LevelSummary world : this.worlds) {
         if (world.getLevelName().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
            matchingWorlds.add(world);
         }
      }

      return matchingWorlds;
   }

   private void loadWorldIcons() {
      this.releaseIconTextures();

      for (LevelSummary world : this.worlds) {
         Path iconPath = world.getIcon();
         if (iconPath != null && Files.isRegularFile(iconPath)) {
            try (
               InputStream iconStream = Files.newInputStream(iconPath);
               NativeImage iconImage = NativeImage.read(iconStream);
            ) {
               int textureId = TextureUtil.generateTextureId();
               TextureUtil.prepareImage(textureId, 0, iconImage.getWidth(), iconImage.getHeight());
               GlStateManager._bindTexture(0);
               GlStateManager._bindTexture(textureId);
               GlStateManager._texParameter(3553, 10241, 9729);
               GlStateManager._texParameter(3553, 10240, 9729);
               iconImage.upload(0, 0, 0, false);
               GlStateManager._bindTexture(0);
               this.iconTextures.put(world.getLevelId(), textureId);
            } catch (IOException | RuntimeException iconFailure) {
               LOGGER.warn(WORLD_ICON_FAILURE_LOG, world.getLevelId(), iconFailure);
            }
         }
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      this.selectedIndex = Mth.clamp(this.selectedIndex - (int)Math.signum(verticalScroll), 0, this.filteredWorlds().size());
      return true;
   }

   private void loadWorlds() {
      this.loading = true;
      this.loadFailed = false;
      LevelStorageSource levelSource = this.minecraft.getLevelSource();

      try {
         levelSource.loadLevelSummaries(levelSource.findLevelCandidates())
            .whenComplete(
               (loadedSummaries, loadFailure) -> this.minecraft
                  .execute(
                     () -> {
                        this.loading = false;
                        this.worlds.clear();
                        if (loadFailure != null) {
                           this.loadFailed = true;
                           LOGGER.warn(WORLD_READ_FAILURE_LOG, loadFailure);
                        } else {
                           List<LevelSummary> sortedWorlds = new ArrayList<>(loadedSummaries);
                           sortedWorlds.sort(
                              (firstWorld, secondWorld) -> Long.compare(
                                 secondWorld.getLastPlayed(), firstWorld.getLastPlayed()
                              )
                           );
                           this.worlds.addAll(sortedWorlds);
                           this.loadWorldIcons();
                           this.selectedIndex = Mth.clamp(this.selectedIndex, 0, this.filteredWorlds().size());
                        }
                     }
                  )
            );
      } catch (Exception listFailure) {
         this.loading = false;
         this.loadFailed = true;
         LOGGER.warn(WORLD_LIST_FAILURE_LOG, listFailure);
      }
   }

   public WorldCarouselScreen(Screen parent) {
      super(parent, SCREEN_TITLE);
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      if (!Character.isLetterOrDigit(character) && character != ' ' && character != '_' && character != '-'
         )
       {
         return super.charTyped(character, modifiers);
      }

      if (this.searchQuery.length() < 32) {
         this.searchQuery = this.searchQuery + character;
         this.selectedIndex = 0;
      }

      return true;
   }

   private static String gameModeLabel(LevelSummary world) {
      if (world.isHardcore()) {
         return HARDCORE_MODE_LABEL;
      }

      return switch (world.getGameMode()) {
         case CREATIVE -> CREATIVE_MODE_LABEL;
         case ADVENTURE -> ADVENTURE_MODE_LABEL;
         case SPECTATOR -> SPECTATOR_MODE_LABEL;
         default -> SURVIVAL_MODE_LABEL;
      };
   }
}
