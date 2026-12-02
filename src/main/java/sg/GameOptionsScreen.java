package sg;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
import net.minecraft.client.gui.screens.options.FontOptionsScreen;
import net.minecraft.client.gui.screens.options.MouseSettingsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.gui.screens.options.UnsupportedGraphicsWarningScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.apache.commons.lang3.ArrayUtils;

public class GameOptionsScreen extends sg.ScrollableOptionsScreen {
   private static final String[] CATEGORY_LABELS = new String[]{
      sg.GameOptionsScreen.GRAPHICS_CATEGORY_LABEL,
      sg.GameOptionsScreen.SOUND_CATEGORY_LABEL,
      sg.GameOptionsScreen.CONTROL_CATEGORY_LABEL,
      sg.GameOptionsScreen.KEYBINDS_CATEGORY_LABEL,
      sg.GameOptionsScreen.CHAT_CATEGORY_LABEL,
      sg.GameOptionsScreen.SKIN_CATEGORY_LABEL,
      sg.GameOptionsScreen.LANGUAGE_CATEGORY_LABEL,
      sg.GameOptionsScreen.PACKS_CATEGORY_LABEL,
      sg.GameOptionsScreen.SHADERS_CATEGORY_LABEL,
      sg.GameOptionsScreen.ACCESSIBILITY_CATEGORY_LABEL,
      sg.GameOptionsScreen.NETWORK_CATEGORY_LABEL,
      sg.GameOptionsScreen.MISC_CATEGORY_LABEL
   };
   private static final String[] CATEGORY_DESCRIPTIONS = new String[]{
      sg.GameOptionsScreen.GRAPHICS_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.SOUND_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.CONTROL_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.KEYBINDS_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.CHAT_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.SKIN_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.LANGUAGE_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.PACKS_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.SHADERS_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.ACCESSIBILITY_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.NETWORK_CATEGORY_DESCRIPTION,
      sg.GameOptionsScreen.MISC_CATEGORY_DESCRIPTION
   };
   private static final sg.UiIcon[] CATEGORY_ICONS = new sg.UiIcon[]{
      sg.UiIcon.MONITOR,
      sg.UiIcon.SOUND,
      sg.UiIcon.GAMEPAD,
      sg.UiIcon.KEYBOARD,
      sg.UiIcon.DOCUMENT,
      sg.UiIcon.PALETTE,
      sg.UiIcon.GLOBE,
      sg.UiIcon.FOLDER,
      sg.UiIcon.SPARKLES,
      sg.UiIcon.EYE,
      sg.UiIcon.WIFI,
      sg.UiIcon.PUZZLE
   };
   private static final int[] CATEGORY_COLORS = new int[]{
      sg.GameOptionsScreen.GRAPHICS_CATEGORY_COLOR,
      sg.GameOptionsScreen.SOUND_CATEGORY_COLOR,
      sg.GameOptionsScreen.CONTROL_CATEGORY_COLOR,
      sg.GameOptionsScreen.KEYBINDS_CATEGORY_COLOR,
      sg.GameOptionsScreen.CHAT_CATEGORY_COLOR,
      -24822,
      sg.GameOptionsScreen.LANGUAGE_CATEGORY_COLOR,
      sg.GameOptionsScreen.PACKS_CATEGORY_COLOR,
      sg.GameOptionsScreen.SHADERS_CATEGORY_COLOR,
      sg.GameOptionsScreen.ACCESSIBILITY_CATEGORY_COLOR,
      sg.GameOptionsScreen.NETWORK_CATEGORY_COLOR,
      sg.GameOptionsScreen.MISC_CATEGORY_COLOR
   };
   private static final float Ю = 188.0F;
   private static final float Л = 40.0F;
   private static final float floatValue = 12.0F;
   private static final int[][] CATEGORY_GROUPS = new int[][]{{0, 1}, {2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11}};
   private static final float м = 28.0F;
   private static int selectedCategory;
   private final GpuWarnlistManager gpuWarnlist;
   private int mipmapLevels;
   private int categoriesY;
   private final sg.UiMotion.Spring categorySelectionSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring categoryHoverPositionSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring categorySelectionVisibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 1.0F);
   private float selectedCategoryY;
   private boolean categoryHovered;
   private int hoveredCategory = -1;
   private final sg.UiMotion.Spring categoryHoverVisibilitySpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private KeyMapping capturedKeyMapping;
   private PackSelectionModel packSelection;
   private final sg.PackIconCache packIconCache = new sg.PackIconCache();
   private boolean packsChanged;
   private final sg.UiEditBox searchInput;
   private String searchQuery = "";
   private boolean buildingSearchResults;
   private int searchResultCount;
   private float categorySelectionVisibility = 1.0F;
   private static final String SCREEN_TITLE = "Settings";
   private static final String SEARCH_INPUT_LABEL = "Search";
   private static final String SEARCH_INPUT_HINT = "Поиск по настройкам";
   private static final String SECTION_LABEL = "НАСТРОЙКИ";
   private static final String SEARCH_HEADING_LABEL = "Поиск";
   private static final String EMPTY_SEARCH_RESULTS_LABEL = "Ничего не найдено";
   private static final float CONTENT_CATEGORY_WIDTH = 188.0F;
   private static final float CONTENT_CATEGORY_GAP = 28.0F;
   private static final float CATEGORY_LIST_START_Y = 206.0F;
   private static final float SEARCH_INPUT_HEIGHT = 36.0F;
   private static final float SEARCH_INPUT_Y = 206.0F;
   private static final float SEARCH_INPUT_FONT_SIZE = 12.0F;
   private static final float LIST_START_Y = 254.0F;
   private static final String KEYBINDS_RESET_SECTION_LABEL = "Сброс";
   private static final String RESET_ALL_KEYBINDS_LABEL = "Сбросить все клавиши";
   private static final String SELECTED_PACKS_SECTION_LABEL = "Включены  ·  верхние важнее";
   private static final String AVAILABLE_PACKS_SECTION_LABEL = "Доступны";
   private static final String PACK_FOLDER_SECTION_LABEL = "Папка";
   private static final String OPEN_PACK_FOLDER_LABEL = "Открыть папку с пакетами";
   private static final String RELOAD_PACK_LIST_LABEL = "Обновить список";
   private static final String SHADER_FAILED_SECTION_LABEL = "Шейдерпак  ·  не загрузился, смотри лог";
   private static final String SHADER_WORLD_SECTION_LABEL = "Шейдерпак  ·  применяется в мире";
   private static final String BUILTIN_SHADERPACK_ID = "builtin:bsl";
   private static final String SHADER_SETTINGS_LABEL = "Настройки";
   private static final String SHADER_RENDER_QUALITY_LABEL = "Качество отрисовки";
   private static final String SHADER_SHADOW_QUALITY_LABEL = "Качество теней";
   private static final String SHADER_FOLDER_SECTION_LABEL = "Папка";
   private static final String OPEN_SHADER_FOLDER_LABEL = "Открыть папку шейдеров";
   private static final String RELOAD_SHADER_LIST_LABEL = "Обновить список";
   private static final String FULLSCREEN_RESOLUTION_TRANSLATION_KEY = "options.fullscreen.resolution";
   private static final String DISPLAY_SECTION_LABEL = "Экран";
   private static final String PARAMETERS_SECTION_LABEL = "Параметры";
   private static final String MASTER_SOUND_SECTION_LABEL = "Общая";
   private static final String SOUND_CATEGORIES_SECTION_LABEL = "Категории";
   private static final String SOUND_DEVICE_SECTION_LABEL = "Устройство";
   private static final String CONTROL_MODES_SECTION_LABEL = "Режимы";
   private static final String MOUSE_SECTION_LABEL = "Мышь";
   private static final String CHAT_SECTION_LABEL = "Чат";
   private static final String NARRATOR_TRANSLATION_KEY = "options.narrator";
   private static final String SKIN_PARTS_SECTION_LABEL = "Части скина";
   private static final String MAIN_HAND_SECTION_LABEL = "Рука";
   private static final String FONT_SECTION_LABEL = "Шрифт";
   private static final String LANGUAGE_SECTION_LABEL = "Язык  ·  перевод может быть неточным";
   private static final String ACCESSIBILITY_SECTION_LABEL = "Доступность";
   private static final String ACCESSIBILITY_HELP_SECTION_LABEL = "Справка";
   private static final String ACCESSIBILITY_GUIDE_LABEL = "Руководство по доступности";
   private static final String NETWORK_SECTION_LABEL = "Сеть";
   private static final String WORLD_SECTION_LABEL = "Мир";
   private static final String DIFFICULTY_TRANSLATION_KEY = "options.difficulty";
   private static final String LOCKED_DIFFICULTY_LABEL = "Сложность заблокирована";
   private static final String LOCK_DIFFICULTY_LABEL = "Заблокировать сложность";
   private static final String TELEMETRY_SECTION_LABEL = "Телеметрия";
   private static final String PRIVACY_STATEMENT_LABEL = "Заявление о конфиденциальности";
   private static final String FEEDBACK_LABEL = "Оставить отзыв";
   private static final String TELEMETRY_DATA_LABEL = "Показать собранные данные";
   private static final String TELEMETRY_DISABLED_TRANSLATION_KEY = "options.telemetry.disabled";
   private static final String CREDITS_SECTION_LABEL = "Авторы";
   private static final String CREDITS_LABEL = "Титры";
   private static final String ATTRIBUTION_LABEL = "Атрибуция";
   private static final String LICENSES_LABEL = "Лицензии";
   private static final float CATEGORY_Y_ROW_HEIGHT = 40.0F;
   private static final float CATEGORY_GROUP_GAP = 12.0F;
   private static final float CATEGORY_DRAW_WIDTH = 188.0F;
   private static final float CATEGORY_DRAW_ROW_HEIGHT = 40.0F;
   private static final float CATEGORY_RADIUS = 14.0F;
   private static final float CATEGORY_SEPARATOR_MIN_HEIGHT = 0.5F;
   private static final float CATEGORY_SEPARATOR_SCALE_FACTOR = 0.5F;
   private static final float HOVER_POSITION_SNAP_THRESHOLD = 0.05F;
   private static final float HOVER_CARD_DRAW_THRESHOLD = 0.01F;
   private static final int HOVER_CARD_COLOR = 352321535;
   private static final float SELECTED_CARD_DRAW_THRESHOLD = 0.01F;
   private static final int SELECTED_CARD_COLOR = -12947488;
   private static final float CATEGORY_TITLE_FONT_SIZE = 12.5F;
   private static final float CATEGORY_ARROW_FONT_SIZE = 15.0F;
   private static final String CATEGORY_ARROW_MEASURE_GLYPH = "›";
   private static final int CATEGORY_TEXT_COLOR = -788742;
   private static final int CATEGORY_ARROW_COLOR = -6116424;
   private static final int SELECTED_CATEGORY_ARROW_COLOR = -419430401;
   private static final float CATEGORY_ICON_SIZE = 24.0F;
   private static final float CATEGORY_ICON_X_PADDING = 10.0F;
   private static final int SELECTED_CATEGORY_ICON_COLOR = 872415231;
   private static final float SELECTED_CATEGORY_ICON_BLEND_FACTOR = 0.35F;
   private static final float CATEGORY_TITLE_ICON_GAP = 10.0F;
   private static final String CATEGORY_ARROW_GLYPH = "›";
   private static final int CATEGORY_SEPARATOR_COLOR = 536870911;
   private static final float CATEGORY_HIT_WIDTH = 188.0F;
   private static final float CATEGORY_HIT_ROW_HEIGHT = 40.0F;
   private static final String GPU_WARNING_MESSAGE_TRANSLATION_KEY = "options.graphics.warning.message";
   private static final String GPU_WARNING_RENDERER_TRANSLATION_KEY = "options.graphics.warning.renderer";
   private static final String GPU_WARNING_VENDOR_TRANSLATION_KEY = "options.graphics.warning.vendor";
   private static final String GPU_WARNING_VERSION_TRANSLATION_KEY = "options.graphics.warning.version";
   private static final String GPU_WARNING_TITLE_TRANSLATION_KEY = "options.graphics.warning.title";
   private static final String GPU_WARNING_ACCEPT_TRANSLATION_KEY = "options.graphics.warning.accept";
   private static final String GPU_WARNING_CANCEL_TRANSLATION_KEY = "options.graphics.warning.cancel";
   private static final String HAND_DEPTH_LABEL = "Глубина руки";
   private static final String LOCK_DIFFICULTY_TITLE_TRANSLATION_KEY = "difficulty.lock.title";
   private static final String LOCK_DIFFICULTY_QUESTION_TRANSLATION_KEY = "difficulty.lock.question";
   private static final String FULLSCREEN_UNAVAILABLE_TRANSLATION_KEY = "options.fullscreen.unavailable";
   private static final String FULLSCREEN_CURRENT_TRANSLATION_KEY = "options.fullscreen.current";
   private static final String FULLSCREEN_MODE_TRANSLATION_KEY = "options.fullscreen.entry";
   private static final String GRAPHICS_CATEGORY_LABEL = "Графика";
   private static final String SOUND_CATEGORY_LABEL = "Звук";
   private static final String CONTROL_CATEGORY_LABEL = "Управление";
   private static final String KEYBINDS_CATEGORY_LABEL = "Клавиши";
   private static final String CHAT_CATEGORY_LABEL = "Чат";
   private static final String SKIN_CATEGORY_LABEL = "Скин";
   private static final String LANGUAGE_CATEGORY_LABEL = "Язык";
   private static final String PACKS_CATEGORY_LABEL = "Ресурсы";
   private static final String SHADERS_CATEGORY_LABEL = "Шейдеры";
   private static final String ACCESSIBILITY_CATEGORY_LABEL = "Доступность";
   private static final String NETWORK_CATEGORY_LABEL = "Сеть";
   private static final String MISC_CATEGORY_LABEL = "Ещё";
   private static final String GRAPHICS_CATEGORY_DESCRIPTION = "Экран, дальность, эффекты";
   private static final String SOUND_CATEGORY_DESCRIPTION = "Громкость и устройство";
   private static final String CONTROL_CATEGORY_DESCRIPTION = "Мышь и режимы";
   private static final String KEYBINDS_CATEGORY_DESCRIPTION = "Нажми на клавишу, чтобы переназначить";
   private static final String CHAT_CATEGORY_DESCRIPTION = "Видимость и оформление";
   private static final String SKIN_CATEGORY_DESCRIPTION = "Части скина и рука";
   private static final String LANGUAGE_CATEGORY_DESCRIPTION = "Перевод и шрифт";
   private static final String PACKS_CATEGORY_DESCRIPTION = "Пакеты ресурсов и их порядок";
   private static final String SHADERS_CATEGORY_DESCRIPTION = "Шейдерпаки для обычного мира";
   private static final String ACCESSIBILITY_CATEGORY_DESCRIPTION = "Субтитры, контраст, анимации";
   private static final String NETWORK_CATEGORY_DESCRIPTION = "Realms и список игроков";
   private static final String MISC_CATEGORY_DESCRIPTION = "Мир, телеметрия, авторы";
   private static final int GRAPHICS_CATEGORY_COLOR = -16087809;
   private static final int SOUND_CATEGORY_COLOR = -51361;
   private static final int CONTROL_CATEGORY_COLOR = -10593050;
   private static final int KEYBINDS_CATEGORY_COLOR = -10263706;
   private static final int CHAT_CATEGORY_COLOR = -13577896;
   private static final int LANGUAGE_CATEGORY_COLOR = -13455898;
   private static final int PACKS_CATEGORY_COLOR = -16087809;
   private static final int SHADERS_CATEGORY_COLOR = -4236558;
   private static final int ACCESSIBILITY_CATEGORY_COLOR = -16087809;
   private static final int NETWORK_CATEGORY_COLOR = -13318311;
   private static final int MISC_CATEGORY_COLOR = -7434605;

   @Override
   public void onClose() {
      this.applyPendingSliderValues();
      this.commitResourcePacks();
      this.minecraft.getWindow().changeFullscreenVideoMode();
      super.onClose();
   }

   private void lockDifficultyIfConfirmed(boolean confirmed) {
      if (confirmed && this.minecraft.level != null && this.minecraft.getConnection() != null) {
         this.minecraft.getConnection().send(new ServerboundLockDifficultyPacket(true));
      }

      this.minecraft.setScreen(this);
   }

   private void addHandDepthOption() {
      List<Float> handDepthValues = new ArrayList<>();

      for (float handDepthMultiplier : sg.ShaderVideoSettings.HAND_DEPTH_MULTIPLIERS) {
         handDepthValues.add(handDepthMultiplier);
      }

      this.addDefaultHeightWidgetRow(
         CycleButton.<Float>builder(labelMultiplier -> Component.literal(sg.ShaderVideoSettings.handDepthLabel(labelMultiplier)))
            .withValues(handDepthValues)
            .withInitialValue(closestValue(handDepthValues, sg.ShaderVideoSettings.handDepthMultiplier()))
            .create(0, 0, 150, 20, Component.literal(HAND_DEPTH_LABEL), (cycleButton, selectedMultiplier) -> {
               sg.ShaderVideoSettings.setHandDepthMultiplier(selectedMultiplier);
               this.rebuildPending = true;
            }),
         false
      );
   }

   private void buildSearchResults(Options options) {
      this.searchResultCount = 0;
      this.buildingSearchResults = true;

      for (int categoryIndex = 0; categoryIndex < CATEGORY_LABELS.length; categoryIndex++) {
         if (categoryIndex != 7) {
            int initialRowCount = this.lines.size();
            this.buildCategoryOptions(categoryIndex, options);
            List<sg.ScrollableOptionsScreen.Line> categoryRows = new ArrayList<>(this.lines.subList(initialRowCount, this.lines.size()));
            this.lines.subList(initialRowCount, this.lines.size()).clear();
            List<sg.ScrollableOptionsScreen.Line> matchingRows = new ArrayList<>();

            for (sg.ScrollableOptionsScreen.Line row : categoryRows) {
               if (row.widget != null) {
                  if (!CATEGORY_LABELS[categoryIndex].toLowerCase(Locale.ROOT).contains(this.searchQuery)
                     && !row.widget.getMessage().getString().toLowerCase(Locale.ROOT).contains(this.searchQuery)) {
                     this.removeWidget(row.widget);
                  } else {
                     matchingRows.add(row);
                  }
               }
            }

            if (!matchingRows.isEmpty()) {
               this.addSectionHeader(CATEGORY_LABELS[categoryIndex]);
               this.lines.addAll(matchingRows);
               this.searchResultCount = this.searchResultCount + matchingRows.size();
            }
         }
      }

      this.buildingSearchResults = false;
   }

   private void buildLanguageOptions(Options options) {
      this.addSectionHeader(FONT_SECTION_LABEL);
      this.addOptions(FontOptionsScreen.options(options));
      this.addSectionHeader(LANGUAGE_SECTION_LABEL);
      if (!this.buildingSearchResults) {
         String selectedLanguageCode = this.minecraft.getLanguageManager().getSelected();

         for (Entry<String, LanguageInfo> languageEntry : this.minecraft.getLanguageManager().getLanguages().entrySet()) {
            String languageCode = languageEntry.getKey();
            Button languageButton = Button.builder(
                  languageEntry.getValue().toComponent(), pressedButton -> this.selectLanguage(languageCode)
               )
               .build();
            this.addDefaultHeightWidgetRow(languageButton, languageCode.equals(selectedLanguageCode));
         }
      }
   }

   public GameOptionsScreen(Screen parent) {
      super(parent, SCREEN_TITLE);
      Minecraft client = Minecraft.getInstance();
      this.gpuWarnlist = client.getGpuWarnlistManager();
      this.gpuWarnlist.resetWarnings();
      if (client.options.graphicsMode().get() == GraphicsStatus.FABULOUS) {
         this.gpuWarnlist.dismissWarning();
      }

      this.mipmapLevels = client.options.mipmapLevels().get();
      this.searchInput = new sg.UiEditBox(0, 0, 10, 10, Component.literal(SEARCH_INPUT_LABEL), sg.UiIcon.SEARCH).placeholder(SEARCH_INPUT_HINT);
      this.searchInput.setMaxLength(40);
      this.searchInput.setResponder(searchText -> {
         String normalizedQuery = searchText.trim().toLowerCase(Locale.ROOT);
         if (!normalizedQuery.equals(this.searchQuery)) {
            this.searchQuery = normalizedQuery;
            this.resetRememberedScroll();
            this.rebuildPending = true;
         }
      });
   }

   private void buildCategoryOptions(int category, Options options) {
      switch (category) {
         case 0:
            this.buildGraphicsOptions(options);
            break;
         case 1:
            this.buildSoundOptions(options);
            break;
         case 2:
            this.buildControlOptions(options);
            break;
         case 3:
            this.buildKeybindOptions(options);
            break;
         case 4:
            this.buildChatOptions(options);
            break;
         case 5:
            this.buildSkinOptions(options);
            break;
         case 6:
            this.buildLanguageOptions(options);
            break;
         case 7:
            this.buildResourcePackOptions();
            break;
         case 8:
            this.buildShaderOptions();
            break;
         case 9:
            this.buildAccessibilityOptions(options);
            break;
         case 10:
            this.buildNetworkOptions(options);
            break;
         default:
            this.buildMiscOptions(options);
      }
   }

   private void drawCategories(int mouseX, int mouseY) {
      float revealProgress = this.revealProgress(2);
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(revealProgress));
      float categoryX = this.contentX + this.contentXOffset(revealProgress);
      float categoryWidth = this.scaledPixels(CATEGORY_DRAW_WIDTH);
      float rowHeight = this.scaledPixels(CATEGORY_DRAW_ROW_HEIGHT);
      float cornerRadius = CATEGORY_RADIUS * this.scale;
      float rowPadding = sg.VanillaUiSkinRenderer.rowPadding();
      float separatorHeight = Math.max(CATEGORY_SEPARATOR_MIN_HEIGHT, this.scale * CATEGORY_SEPARATOR_SCALE_FACTOR);
      float selectedRowY = this.categoryY(selectedCategory);
      this.selectedCategoryY = this.categorySelectionSpring.update(selectedRowY);
      this.categorySelectionVisibility = Mth.clamp(this.categorySelectionVisibilitySpring.update(this.searchQuery.isEmpty() ? 1.0F : 0.0F), 0.0F, 1.0F);
      int hoveredCategoryIndex = this.hoveredCategoryIndex((double)mouseX, (double)mouseY);

      for (int[] cardGroup : CATEGORY_GROUPS) {
         float groupY = this.categoryY(cardGroup[0]);
         sg.VanillaUiSkinRenderer.drawCard(
            categoryX,
            groupY,
            categoryWidth,
            rowHeight * cardGroup.length,
            revealProgress
         );
      }

      boolean showHover = hoveredCategoryIndex >= 0 && hoveredCategoryIndex != selectedCategory;
      float hoverVisibility = Mth.clamp(this.categoryHoverVisibilitySpring.update(showHover ? 1.0F : 0.0F), 0.0F, 1.0F);
      if (showHover) {
         if (!this.categoryHovered && hoverVisibility < HOVER_POSITION_SNAP_THRESHOLD) {
            this.categoryHoverPositionSpring.reset(this.categoryY(hoveredCategoryIndex));
         }

         this.categoryHovered = true;
         this.hoveredCategory = hoveredCategoryIndex;
      } else {
         this.categoryHovered = false;
      }

      if (hoverVisibility > HOVER_CARD_DRAW_THRESHOLD && this.hoveredCategory >= 0) {
         sg.UiRenderer.drawRoundedRect(
            categoryX,
            this.categoryHoverPositionSpring.update(this.categoryY(this.hoveredCategory)),
            categoryWidth,
            rowHeight,
            this.categoryRadii(this.hoveredCategory, cornerRadius),
            sg.UiStyleMath.scaleAlpha(HOVER_CARD_COLOR, revealProgress * hoverVisibility)
         );
      }

      float selectionAlpha = revealProgress * this.categorySelectionVisibility;
      if (selectionAlpha > SELECTED_CARD_DRAW_THRESHOLD) {
         sg.UiRenderer.drawRoundedRect(
            categoryX,
            this.selectedCategoryY,
            categoryWidth,
            rowHeight,
            this.categoryRadii(selectedCategory, cornerRadius),
            sg.UiStyleMath.scaleAlpha(SELECTED_CARD_COLOR, selectionAlpha)
         );
      }

      float titleFontSize = CATEGORY_TITLE_FONT_SIZE * this.scale;
      float arrowFontSize = CATEGORY_ARROW_FONT_SIZE * this.scale;
      float arrowWidth = sg.UiRenderer.textWidth(CATEGORY_ARROW_MEASURE_GLYPH, arrowFontSize);

      for (int[] textGroup : CATEGORY_GROUPS) {
         for (int groupRowIndex = 0; groupRowIndex < textGroup.length; groupRowIndex++) {
            int categoryIndex = textGroup[groupRowIndex];
            float rowY = this.categoryY(categoryIndex);
            float selectionWeight = Mth.clamp(1.0F - Math.abs(this.selectedCategoryY - rowY) / rowHeight, 0.0F, 1.0F)
               * this.categorySelectionVisibility;
            int textColor = sg.UiStyleMath.lerpColor(CATEGORY_TEXT_COLOR, -1, selectionWeight);
            int arrowColor = sg.UiStyleMath.lerpColor(CATEGORY_ARROW_COLOR, SELECTED_CATEGORY_ARROW_COLOR, selectionWeight);
            float iconSize = CATEGORY_ICON_SIZE * this.scale;
            float iconX = categoryX + CATEGORY_ICON_X_PADDING * this.scale;
            CATEGORY_ICONS[categoryIndex]
               .drawBadge(
                  iconX,
                  rowY + (rowHeight - iconSize) / 2.0F,
                  iconSize,
                  sg.UiStyleMath.scaleAlpha(
                     sg.UiStyleMath.lerpColor(CATEGORY_COLORS[categoryIndex], SELECTED_CATEGORY_ICON_COLOR, selectionWeight * SELECTED_CATEGORY_ICON_BLEND_FACTOR), revealProgress
                  ),
                  sg.UiStyleMath.scaleAlpha(-1, revealProgress)
               );
            float titleX = iconX + iconSize + CATEGORY_TITLE_ICON_GAP * this.scale;
            sg.UiRenderer.drawText(
               CATEGORY_LABELS[categoryIndex],
               titleX,
               rowY + (rowHeight - titleFontSize) / 2.0F,
               titleFontSize,
               sg.UiStyleMath.scaleAlpha(textColor, revealProgress)
            );
            sg.UiRenderer.drawText(
               CATEGORY_ARROW_GLYPH,
               categoryX + categoryWidth - rowPadding - arrowWidth,
               rowY + (rowHeight - arrowFontSize) / 2.0F - 1.0F * this.scale,
               arrowFontSize,
               sg.UiStyleMath.scaleAlpha(arrowColor, revealProgress)
            );
            if (groupRowIndex < textGroup.length - 1) {
               float separatorOpacity = 1.0F
                  - Math.max(
                     selectionWeight,
                     Mth.clamp(1.0F - Math.abs(this.selectedCategoryY - rowY - rowHeight) / rowHeight, 0.0F, 1.0F)
                        * this.categorySelectionVisibility
                  );
               sg.UiRenderer.drawRoundedRect(
                  titleX,
                  rowY + rowHeight - separatorHeight,
                  categoryX + categoryWidth - titleX,
                  separatorHeight,
                  sg.CornerRadii.zero(),
                  sg.UiStyleMath.scaleAlpha(CATEGORY_SEPARATOR_COLOR, revealProgress * separatorOpacity)
               );
            }
         }
      }
   }

   private int hoveredCategoryIndex(double mouseX, double mouseY) {
      if (!(mouseX < this.contentX) && !(mouseX >= this.contentX + this.scaledPixels(CATEGORY_HIT_WIDTH))) {
         float hitRowHeight = this.scaledPixels(CATEGORY_HIT_ROW_HEIGHT);

         for (int categoryIndex = 0; categoryIndex < CATEGORY_LABELS.length; categoryIndex++) {
            float rowY = this.categoryY(categoryIndex);
            if (mouseY >= rowY && mouseY < rowY + hitRowHeight) {
               return categoryIndex;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private void buildKeybindOptions(Options options) {
      KeyMapping[] sortedKeyMappings = ArrayUtils.clone(options.keyMappings);
      Arrays.sort(sortedKeyMappings);
      String currentCategory = null;

      for (KeyMapping keyMapping : sortedKeyMappings) {
         if (!keyMapping.getCategory().equals(currentCategory)) {
            currentCategory = keyMapping.getCategory();
            this.addSectionHeader(Component.translatable(currentCategory).getString());
         }

         this.addDefaultHeightWidgetRow(
            new sg.KeyMappingWidget(keyMapping, () -> this.capturedKeyMapping, selectedKeyMapping -> this.capturedKeyMapping = selectedKeyMapping), false
         );
      }

      this.addSectionHeader(KEYBINDS_RESET_SECTION_LABEL);
      this.addButton(RESET_ALL_KEYBINDS_LABEL, () -> {
         for (KeyMapping keyMappingToReset : options.keyMappings) {
            keyMappingToReset.setKey(keyMappingToReset.getDefaultKey());
         }

         KeyMapping.resetMapping();
      });
   }

   @Override
   public boolean isPauseScreen() {
      return this.minecraft != null && this.minecraft.level != null;
   }

   private void buildShaderOptions() {
      String selectedPackId = sg.ShaderPackManager.getSelectedPack();
      this.addSectionHeader(sg.ShaderPackManager.hasFailedSelectedPack() ? SHADER_FAILED_SECTION_LABEL : SHADER_WORLD_SECTION_LABEL);
      List<String> availablePackIds = new ArrayList<>();
      availablePackIds.add("");
      availablePackIds.add(BUILTIN_SHADERPACK_ID);
      availablePackIds.addAll(sg.ShaderPackManager.listExternalPacks());

      for (String packId : availablePackIds) {
         this.addDefaultHeightWidgetRow(Button.builder(Component.literal(sg.ShaderPackManager.displayPackName(packId)), pressedButton -> {
            sg.ShaderPackManager.selectPack(packId);
            this.rebuildPending = true;
         }).build(), packId.equals(selectedPackId));
      }

      if (!selectedPackId.isEmpty() && !this.buildingSearchResults) {
         this.addSectionHeader(SHADER_SETTINGS_LABEL);
         this.addButton(
            "Настройки шейдера: " + sg.ShaderPackManager.displayPackName(selectedPackId),
            () -> this.minecraft.setScreen(new sg.ShaderOptionsScreen(this, sg.ShaderPackOptionsModel.load(selectedPackId), null))
         );
         this.addShaderQualityOption(SHADER_RENDER_QUALITY_LABEL, sg.ShaderVideoSettings.renderResolutionMultiplier(), sg.ShaderVideoSettings::setRenderResolutionMultiplier);
         this.addShaderQualityOption(SHADER_SHADOW_QUALITY_LABEL, sg.ShaderVideoSettings.shadowResolutionMultiplier(), sg.ShaderVideoSettings::setShadowResolutionMultiplier);
         this.addHandDepthOption();
      }

      this.addSectionHeader(SHADER_FOLDER_SECTION_LABEL);
      this.addButton(OPEN_SHADER_FOLDER_LABEL, () -> {
         try {
            Files.createDirectories(sg.ShaderPackManager.shaderpacksDirectory());
         } catch (IOException var1x) {
         }

         Util.getPlatform().openPath(sg.ShaderPackManager.shaderpacksDirectory());
      });
      this.addButton(RELOAD_SHADER_LIST_LABEL, () -> this.rebuildPending = true);
   }

   private void addShaderQualityOption(String label, float value, Consumer<Float> onChanged) {
      List<Float> resolutionMultipliers = new ArrayList<>();

      for (float resolutionMultiplier : sg.ShaderVideoSettings.RESOLUTION_MULTIPLIERS) {
         resolutionMultipliers.add(resolutionMultiplier);
      }

      this.addDefaultHeightWidgetRow(
         CycleButton.<Float>builder(labelMultiplier -> Component.literal(sg.ShaderVideoSettings.resolutionLabel(labelMultiplier)))
            .withValues(resolutionMultipliers)
            .withInitialValue(closestValue(resolutionMultipliers, value))
            .create(0, 0, 150, 20, Component.literal(label), (cycleButton, selectedMultiplier) -> {
               onChanged.accept(selectedMultiplier);
               this.rebuildPending = true;
            }),
         false
      );
   }

   private void buildControlOptions(Options options) {
      this.addSectionHeader(CONTROL_MODES_SECTION_LABEL);
      this.addOptions(ControlsScreen.options(options));
      this.addSectionHeader(MOUSE_SECTION_LABEL);
      if (InputConstants.isRawMouseInputSupported()) {
         List<OptionInstance<?>> mouseOptions = new ArrayList<>(Arrays.asList(MouseSettingsScreen.options(options)));
         mouseOptions.add(options.rawMouseInput());
         this.addOptions(mouseOptions.toArray(new OptionInstance[0]));
      } else {
         this.addOptions(MouseSettingsScreen.options(options));
      }
   }

   @Override
   protected int listStartX() {
      return this.contentX + this.scaledPixels(CONTENT_CATEGORY_WIDTH) + this.scaledPixels(CONTENT_CATEGORY_GAP);
   }

   private float categoryY(int category) {
      float rowHeight = this.scaledPixels(CATEGORY_Y_ROW_HEIGHT);
      float groupGap = this.scaledPixels(CATEGORY_GROUP_GAP);
      float rowY = this.categoriesY;

      for (int[] categoryGroup : CATEGORY_GROUPS) {
         for (int groupCategory : categoryGroup) {
            if (groupCategory == category) {
               return rowY;
            }

            rowY += rowHeight;
         }

         rowY += groupGap;
      }

      return rowY;
   }

   private void buildSoundOptions(Options options) {
      this.addSectionHeader(MASTER_SOUND_SECTION_LABEL);
      this.addOptions(options.getSoundSourceOptionInstance(SoundSource.MASTER));
      this.addSectionHeader(SOUND_CATEGORIES_SECTION_LABEL);
      this.addOptions(
         Arrays.stream(SoundSource.values())
            .filter(soundSource -> soundSource != SoundSource.MASTER)
            .map(options::getSoundSourceOptionInstance)
            .toArray(OptionInstance[]::new)
      );
      this.addSectionHeader(SOUND_DEVICE_SECTION_LABEL);
      this.addOptions(options.soundDevice());
      this.addOptions(SoundOptionsScreen.buttonOptions(options));
   }

   @Override
   protected void drawBeforeList(int mouseX, int mouseY) {
      this.drawCategories(mouseX, mouseY);
   }

   private static Float closestValue(List<Float> values, float value) {
      Float closestValue = values.get(0);

      for (Float candidateValue : values) {
         if (Math.abs(candidateValue - value) < Math.abs(closestValue - value)) {
            closestValue = candidateValue;
         }
      }

      return closestValue;
   }

   @Override
   protected void buildOptionRows() {
      Options options = this.minecraft.options;
      this.categoriesY = this.scaledPixels(CATEGORY_LIST_START_Y);
      this.searchInput.setRectangle(this.listWidth, this.scaledPixels(SEARCH_INPUT_HEIGHT), this.listX, this.scaledPixels(SEARCH_INPUT_Y));
      this.searchInput.textSize(SEARCH_INPUT_FONT_SIZE * this.scale);
      this.addRenderableWidget(this.searchInput);
      if (!this.searchQuery.isEmpty()) {
         this.buildSearchResults(options);
      } else {
         this.buildCategoryOptions(selectedCategory, options);
      }

      if (!this.searchQuery.isEmpty() || this.searchInput.isFocused()) {
         this.setFocused(this.searchInput);
      }
   }

   private sg.CornerRadii categoryRadii(int category, float radius) {
      for (int[] categoryGroup : CATEGORY_GROUPS) {
         for (int groupRowIndex = 0; groupRowIndex < categoryGroup.length; groupRowIndex++) {
            if (categoryGroup[groupRowIndex] == category) {
               float topRadius = groupRowIndex == 0 ? radius : 0.0F;
               float bottomRadius = groupRowIndex == categoryGroup.length - 1 ? radius : 0.0F;
               return sg.CornerRadii.of(
                  bottomRadius, topRadius, bottomRadius, topRadius
               );
            }
         }
      }

      return sg.CornerRadii.zero();
   }

   @Override
   protected String description() {
      return this.searchQuery.isEmpty() ? CATEGORY_DESCRIPTIONS[selectedCategory] : (this.searchResultCount == 0 ? EMPTY_SEARCH_RESULTS_LABEL : "Найдено: " + this.searchResultCount);
   }

   @Override
   protected float headingRevealMultiplier() {
      return this.listRevealProgress(0);
   }

   @Override
   public void removed() {
      if (this.minecraft.options.mipmapLevels().get() != this.mipmapLevels) {
         this.mipmapLevels = this.minecraft.options.mipmapLevels().get();
         this.minecraft.updateMaxMipLevel(this.mipmapLevels);
         this.minecraft.delayTextureReload();
      }

      this.minecraft.options.save();
   }

   private void buildMiscOptions(Options options) {
      if (this.minecraft.level != null && this.minecraft.hasSingleplayerServer()) {
         this.addSectionHeader(WORLD_SECTION_LABEL);
         CycleButton<Difficulty> difficultyButton = OptionsScreen.createDifficultyButton(0, 0, DIFFICULTY_TRANSLATION_KEY, this.minecraft);
         boolean hardcore = this.minecraft.level.getLevelData().isHardcore();
         boolean difficultyLocked = this.minecraft.level.getLevelData().isDifficultyLocked();
         difficultyButton.active = !hardcore && !difficultyLocked;
         this.addDefaultHeightWidgetRow(difficultyButton, false);
         if (!hardcore) {
            Button lockDifficultyButton = this.addButton(
               difficultyLocked ? LOCKED_DIFFICULTY_LABEL : LOCK_DIFFICULTY_LABEL,
               () -> this.minecraft
                  .setScreen(
                     new ConfirmScreen(
                        this::lockDifficultyIfConfirmed, Component.translatable(LOCK_DIFFICULTY_TITLE_TRANSLATION_KEY), Component.translatable(LOCK_DIFFICULTY_QUESTION_TRANSLATION_KEY, this.minecraft.level.getLevelData().getDifficulty().getDisplayName())
                     )
                  )
            );
            lockDifficultyButton.active = !difficultyLocked;
         }
      }

      this.addSectionHeader(TELEMETRY_SECTION_LABEL);
      if (this.minecraft.allowsTelemetry()) {
         this.addOptions(options.telemetryOptInExtra());
         this.lines.get(this.lines.size() - 1).widget.active = this.minecraft.extraTelemetryAvailable();
      }

      this.addButton(PRIVACY_STATEMENT_LABEL, () -> ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.PRIVACY_STATEMENT));
      this.addButton(FEEDBACK_LABEL, () -> ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.RELEASE_FEEDBACK));
      Button telemetryDataButton = this.addButton(
         TELEMETRY_DATA_LABEL, () -> Util.getPlatform().openPath(this.minecraft.getTelemetryManager().getLogDirectory())
      );
      if (!this.minecraft.allowsTelemetry()) {
         telemetryDataButton.active = false;
         telemetryDataButton.setTooltip(Tooltip.create(Component.translatable(TELEMETRY_DISABLED_TRANSLATION_KEY)));
      }

      this.addSectionHeader(CREDITS_SECTION_LABEL);
      this.addButton(CREDITS_LABEL, () -> this.minecraft.setScreen(new WinScreen(false, () -> this.minecraft.setScreen(this))));
      this.addButton(ATTRIBUTION_LABEL, () -> ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.ATTRIBUTION));
      this.addButton(LICENSES_LABEL, () -> ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.LICENSES));
   }

   private void buildSkinOptions(Options options) {
      this.addSectionHeader(SKIN_PARTS_SECTION_LABEL);

      for (PlayerModelPart modelPart : PlayerModelPart.values()) {
         this.addDefaultHeightWidgetRow(
            CycleButton.onOffBuilder(options.isModelPartEnabled(modelPart))
               .create(
                  0,
                  0,
                  150,
                  20,
                  modelPart.getName(),
                  (cycleButton, modelPartEnabled) -> options.setModelPart(modelPart, modelPartEnabled)
               ),
            false
         );
      }

      this.addSectionHeader(MAIN_HAND_SECTION_LABEL);
      this.addOptions(options.mainHand());
   }

   private void buildGraphicsOptions(Options options) {
      Window window = this.minecraft.getWindow();
      com.mojang.blaze3d.platform.Monitor monitor = window.findBestMonitor();
      int preferredModeIndex;
      if (monitor == null) {
         preferredModeIndex = -1;
      } else {
         Optional<VideoMode> preferredMode = window.getPreferredFullscreenVideoMode();
         preferredModeIndex = preferredMode.<Integer>map(monitor::getVideoModeIndex).orElse(-1);
      }

      OptionInstance<Integer> fullscreenResolutionOption = new OptionInstance<>(
         FULLSCREEN_RESOLUTION_TRANSLATION_KEY,
         OptionInstance.noTooltip(),
         (optionCaption, modeIndex) -> {
            if (monitor == null) {
               return Component.translatable(FULLSCREEN_UNAVAILABLE_TRANSLATION_KEY);
            }

            if (modeIndex == -1) {
               return Options.genericValueLabel(optionCaption, Component.translatable(FULLSCREEN_CURRENT_TRANSLATION_KEY));
            }

            VideoMode videoMode = monitor.getMode(modeIndex);
            return Options.genericValueLabel(
               optionCaption,
               Component.translatable(
                  FULLSCREEN_MODE_TRANSLATION_KEY,
                  videoMode.getWidth(),
                  videoMode.getHeight(),
                  videoMode.getRefreshRate(),
                  videoMode.getRedBits() + videoMode.getGreenBits() + videoMode.getBlueBits()
               )
            );
         },
         new OptionInstance.IntRange(-1, monitor != null ? monitor.getModeCount() - 1 : -1),
         preferredModeIndex,
         selectedModeIndex -> {
            if (monitor != null) {
               window.setPreferredFullscreenVideoMode(
                  selectedModeIndex == -1 ? Optional.empty() : Optional.of(monitor.getMode(selectedModeIndex))
               );
            }
         }
      );
      this.addSectionHeader(DISPLAY_SECTION_LABEL);
      this.addOptions(fullscreenResolutionOption, options.fov(), options.biomeBlendRadius());
      this.addSectionHeader(PARAMETERS_SECTION_LABEL);
      this.addOptions(VideoSettingsScreen.options(options));
   }

   @Override
   protected String heading() {
      return this.searchQuery.isEmpty() ? CATEGORY_LABELS[selectedCategory] : SEARCH_HEADING_LABEL;
   }

   private void buildNetworkOptions(Options options) {
      this.addSectionHeader(NETWORK_SECTION_LABEL);
      this.addOptions(options.realmsNotifications(), options.allowServerListing());
   }

   @Override
   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (key == 256 && this.capturedKeyMapping == null && !this.searchInput.getValue().isEmpty()) {
         this.searchInput.setValue("");
         return true;
      } else if (key == 70 && hasControlDown()) {
         this.setFocused(this.searchInput);
         return true;
      } else if (this.capturedKeyMapping != null) {
         this.capturedKeyMapping.setKey(key == 256 ? InputConstants.UNKNOWN : InputConstants.getKey(key, scanCode));
         this.capturedKeyMapping = null;
         KeyMapping.resetMapping();
         return true;
      } else if (key == 265 && hasControlDown()) {
         this.selectCategory(Math.floorMod(selectedCategory - 1, CATEGORY_LABELS.length));
         return true;
      } else if (key == 264 && hasControlDown()) {
         this.selectCategory(Math.floorMod(selectedCategory + 1, CATEGORY_LABELS.length));
         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   @Override
   protected String section() {
      return SECTION_LABEL;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.capturedKeyMapping != null) {
         this.capturedKeyMapping.setKey(InputConstants.Type.MOUSE.getOrCreate(button));
         this.capturedKeyMapping = null;
         KeyMapping.resetMapping();
         return true;
      }

      int clickedCategory = this.hoveredCategoryIndex(mouseX, mouseY);
      if (clickedCategory >= 0 && button == 0) {
         this.selectCategory(clickedCategory);
         return true;
      }

      if (!super.mouseClicked(mouseX, mouseY, button)) {
         return false;
      }

      if (selectedCategory == 0 && this.gpuWarnlist.isShowingWarning()) {
         List<Component> warningMessageLines = new ArrayList<>(List.of(Component.translatable(GPU_WARNING_MESSAGE_TRANSLATION_KEY), CommonComponents.NEW_LINE));
         String rendererWarnings = this.gpuWarnlist.getRendererWarnings();
         if (rendererWarnings != null) {
            warningMessageLines.add(CommonComponents.NEW_LINE);
            warningMessageLines.add(Component.translatable(GPU_WARNING_RENDERER_TRANSLATION_KEY, rendererWarnings).withStyle(ChatFormatting.GRAY));
         }

         String vendorWarnings = this.gpuWarnlist.getVendorWarnings();
         if (vendorWarnings != null) {
            warningMessageLines.add(CommonComponents.NEW_LINE);
            warningMessageLines.add(Component.translatable(GPU_WARNING_VENDOR_TRANSLATION_KEY, vendorWarnings).withStyle(ChatFormatting.GRAY));
         }

         String versionWarnings = this.gpuWarnlist.getVersionWarnings();
         if (versionWarnings != null) {
            warningMessageLines.add(CommonComponents.NEW_LINE);
            warningMessageLines.add(Component.translatable(GPU_WARNING_VERSION_TRANSLATION_KEY, versionWarnings).withStyle(ChatFormatting.GRAY));
         }

         this.rememberScrollPosition();
         this.minecraft
            .setScreen(
               new UnsupportedGraphicsWarningScreen(
                  Component.translatable(GPU_WARNING_TITLE_TRANSLATION_KEY).withStyle(ChatFormatting.RED),
                  warningMessageLines,
                  ImmutableList.of(new UnsupportedGraphicsWarningScreen.ButtonOption(Component.translatable(GPU_WARNING_ACCEPT_TRANSLATION_KEY), acceptButton -> {
                     this.minecraft.options.graphicsMode().set(GraphicsStatus.FABULOUS);
                     Minecraft.getInstance().levelRenderer.allChanged();
                     this.gpuWarnlist.dismissWarning();
                     this.minecraft.setScreen(this);
                  }), new UnsupportedGraphicsWarningScreen.ButtonOption(Component.translatable(GPU_WARNING_CANCEL_TRANSLATION_KEY), cancelButton -> {
                     this.gpuWarnlist.dismissWarningAndSkipFabulous();
                     this.minecraft.setScreen(this);
                  }))
               )
            );
      }

      return true;
   }

   private void commitResourcePacks() {
      if (this.packSelection != null && this.packsChanged) {
         this.packsChanged = false;
         this.packSelection.commit();
      }
   }

   private void selectLanguage(String languageCode) {
      if (!languageCode.equals(this.minecraft.getLanguageManager().getSelected())) {
         this.minecraft.getLanguageManager().setSelected(languageCode);
         this.minecraft.options.languageCode = languageCode;
         this.minecraft.reloadResourcePacks();
         this.minecraft.options.save();
         this.rebuildPreservingRowsAndScroll();
      }
   }

   private void buildAccessibilityOptions(Options options) {
      this.addSectionHeader(ACCESSIBILITY_SECTION_LABEL);
      this.addOptions(AccessibilityOptionsScreen.options(options));
      this.addSectionHeader(ACCESSIBILITY_HELP_SECTION_LABEL);
      this.addButton(ACCESSIBILITY_GUIDE_LABEL, () -> ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.ACCESSIBILITY_HELP));
   }

   private void buildResourcePackOptions() {
      if (this.packSelection == null) {
         this.packSelection = new PackSelectionModel(() -> {
            this.packsChanged = true;
            this.rebuildPending = true;
         }, this.packIconCache::get, this.minecraft.getResourcePackRepository(), this.minecraft.options::updateResourcePacks);
      }

      this.addSectionHeader(SELECTED_PACKS_SECTION_LABEL);
      this.packSelection
         .getSelected()
         .forEach(selectedPackEntry -> this.addDefaultHeightWidgetRow(new sg.ResourcePackEntryWidget(selectedPackEntry, this), false));
      this.addSectionHeader(AVAILABLE_PACKS_SECTION_LABEL);
      this.packSelection
         .getUnselected()
         .forEach(availablePackEntry -> this.addDefaultHeightWidgetRow(new sg.ResourcePackEntryWidget(availablePackEntry, this), false));
      this.addSectionHeader(PACK_FOLDER_SECTION_LABEL);
      this.addButton(OPEN_PACK_FOLDER_LABEL, () -> Util.getPlatform().openPath(this.minecraft.getResourcePackDirectory()));
      this.addButton(RELOAD_PACK_LIST_LABEL, () -> {
         this.packSelection.findNewPacks();
         this.packIconCache.clear();
         this.rebuildPending = true;
      });
   }

   private void buildChatOptions(Options options) {
      this.addSectionHeader(CHAT_SECTION_LABEL);
      this.addOptions(ChatOptionsScreen.options(options));
      String narratorLabel = Component.translatable(NARRATOR_TRANSLATION_KEY).getString();

      for (sg.ScrollableOptionsScreen.Line row : this.lines) {
         if (row.widget instanceof CycleButton
            && row.widget.getMessage().getString().startsWith(narratorLabel)) {
            row.widget.active = this.minecraft.getNarrator().isActive();
         }
      }
   }

   @Override
   protected int listStartY() {
      return this.scaledPixels(LIST_START_Y);
   }

   private void selectCategory(int category) {
      if (category != selectedCategory) {
         this.applyPendingSliderValues();
         this.capturedKeyMapping = null;
         this.commitResourcePacks();
         this.searchQuery = "";
         this.searchInput.setValue("");
         this.resetRememberedScroll();
         selectedCategory = category;
         this.rebuildWidgets();
      }
   }
}
