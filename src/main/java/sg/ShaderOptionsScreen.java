package sg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.Util;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ShaderOptionsScreen extends sg.ScrollableOptionsScreen {
   private static final String UNUSED_CUSTOM_PROFILE_TOKEN = "<custom>";
   private final sg.ShaderPackOptionsModel optionsModel;
   private final String pageName;
   private final boolean rootPage;
   private final sg.ShaderPreviewCache previewImages = new sg.ShaderPreviewCache();
   private final Map<AbstractWidget, String> widgetOptionNames = new HashMap<>();
   private static final String SCREEN_TITLE = "Shader Options";
   private static final float PREFERRED_LIST_WIDTH = 620.0F;
   private static final String SECTION_LABEL = "ШЕЙДЕРПАК";
   private static final String DIRTY_DESCRIPTION = "Изменения применятся при выходе из настроек";
   private static final String DEFAULT_DESCRIPTION = "Настройки шейдера";
   private static final String EMPTY_PAGE_TOKEN = "<empty>";
   private static final String DEFAULT_PARAMETERS_LABEL = "Параметры";
   private static final String PROFILE_PAGE_TOKEN = "<profile>";
   private static final String NESTED_PAGE_PREFIX = "[";
   private static final String NESTED_PAGE_SUFFIX = "]";
   private static final String WILDCARD_OPTIONS_TOKEN = "*";
   private static final String RESET_SECTION_LABEL = "Сброс";
   private static final String RESET_ALL_LABEL = "Сбросить все настройки";
   private static final String CUSTOM_PROFILE_LIST_TOKEN = "<custom>";
   private static final String PROFILE_LABEL = "Профиль";
   private static final String FORMAT_CODE_PATTERN = "§.";
   private static final float PREVIEW_MARGIN = 18.0F;
   private static final float PREVIEW_MAX_RIGHT_WIDTH = 380.0F;
   private static final float PREVIEW_LEFT_SWITCH_WIDTH = 200.0F;
   private static final float PREVIEW_MAX_LEFT_WIDTH = 380.0F;
   private static final float PREVIEW_MIN_WIDTH = 150.0F;
   private static final float PREVIEW_DESCRIPTION_FONT_SIZE = 11.0F;
   private static final float PREVIEW_DESCRIPTION_TOP_PADDING = 20.0F;
   private static final float PREVIEW_DESCRIPTION_LINE_HEIGHT_FACTOR = 1.35F;
   private static final float PREVIEW_IMAGE_RADIUS = 10.0F;
   private static final float PREVIEW_PANEL_PADDING = 7.0F;
   private static final float PREVIEW_PANEL_RADIUS = 14.0F;
   private static final float PREVIEW_PANEL_ALPHA = 0.92F;
   private static final int PREVIEW_PANEL_OUTLINE_COLOR = 738197503;
   private static final float PREVIEW_CROSSFADE_DRAW_THRESHOLD = 0.001F;
   private static final int PREVIEW_IMAGE_OUTLINE_COLOR = 738197503;
   private static final float PREVIEW_COMPARISON_FONT_SIZE = 11.0F;
   private static final float PREVIEW_COMPARISON_Y_GAP = 5.0F;
   private static final String BOOLEAN_BEFORE_LABEL = "выключено";
   private static final String VALUE_BEFORE_LABEL = "меньше";
   private static final float BEFORE_LABEL_X_FACTOR = 0.25F;
   private static final int BEFORE_LABEL_COLOR = -788742;
   private static final float BEFORE_LABEL_ALPHA_BASE = 0.3F;
   private static final float BEFORE_LABEL_ALPHA_FACTOR = 0.7F;
   private static final String BOOLEAN_AFTER_LABEL = "включено";
   private static final String VALUE_AFTER_LABEL = "больше";
   private static final float AFTER_LABEL_X_FACTOR = 0.75F;
   private static final int AFTER_LABEL_COLOR = -788742;
   private static final float AFTER_LABEL_ALPHA_BASE = 0.3F;
   private static final float AFTER_LABEL_ALPHA_FACTOR = 0.7F;
   private static final float PREVIEW_TEXT_Y_PADDING = 20.0F;
   private static final int PREVIEW_TEXT_COLOR = -3551014;
   private static final float PREVIEW_TEXT_LINE_HEIGHT_FACTOR = 1.35F;
   private static final String WORD_SPLIT_PATTERN = " +";
   private static final long PREVIEW_CROSSFADE_PERIOD_MILLIS = 2700L;
   private static final float PREVIEW_CROSSFADE_PERIOD_SCALE = 2700.0F;
   private static final float PREVIEW_BEFORE_HOLD_END = 0.37F;
   private static final float PREVIEW_FADE_IN_END = 0.5F;
   private static final float PREVIEW_FADE_IN_START = 0.37F;
   private static final float PREVIEW_FADE_IN_DURATION = 0.13F;
   private static final float PREVIEW_AFTER_HOLD_END = 0.87F;
   private static final float PREVIEW_FADE_OUT_START = 0.87F;
   private static final float PREVIEW_FADE_OUT_DURATION = 0.13F;
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;
   private static final String CUSTOM_PROFILE_SELECTION_TOKEN = "<custom>";
   private static final String CUSTOM_PROFILE_LABEL_TOKEN = "<custom>";
   private static final String CUSTOM_PROFILE_LABEL = "Свой";

   @Override
   protected String section() {
      return SECTION_LABEL;
   }

   public ShaderOptionsScreen(Screen parent, sg.ShaderPackOptionsModel optionsModel, String pageName) {
      super(parent, SCREEN_TITLE);
      this.optionsModel = optionsModel;
      this.pageName = pageName;
      this.rootPage = !(parent instanceof sg.ShaderOptionsScreen);
   }

   private static float previewCrossfade() {
      float cycleProgress = (float)(Util.getMillis() % PREVIEW_CROSSFADE_PERIOD_MILLIS) / PREVIEW_CROSSFADE_PERIOD_SCALE;
      if (cycleProgress < PREVIEW_BEFORE_HOLD_END) {
         return 0.0F;
      } else if (cycleProgress < PREVIEW_FADE_IN_END) {
         return smoothstep((cycleProgress - PREVIEW_FADE_IN_START) / PREVIEW_FADE_IN_DURATION);
      } else {
         return cycleProgress < PREVIEW_AFTER_HOLD_END ? 1.0F : smoothstep(1.0F - (cycleProgress - PREVIEW_FADE_OUT_START) / PREVIEW_FADE_OUT_DURATION);
      }
   }

   @Override
   protected String description() {
      return this.optionsModel.hasUnsavedChanges() ? DIRTY_DESCRIPTION : DEFAULT_DESCRIPTION;
   }

   private static List<String> wrapDescription(String text, float maxWidth, float fontSize) {
      List<String> wrappedLines = new ArrayList<>();
      if (text != null && !text.isEmpty()) {
         StringBuilder currentLine = new StringBuilder();

         for (String word : text.split(WORD_SPLIT_PATTERN)) {
            String candidateLine = currentLine.length() == 0
               ? word
               : currentLine + " " + word;
            if (sg.UiRenderer.textWidth(candidateLine, fontSize) > maxWidth && currentLine.length() > 0) {
               wrappedLines.add(currentLine.toString());
               currentLine = new StringBuilder(word);
               if (wrappedLines.size() == 4) {
                  return wrappedLines;
               }
            } else {
               currentLine.setLength(0);
               currentLine.append(candidateLine);
            }
         }

         if (currentLine.length() > 0) {
            wrappedLines.add(currentLine.toString());
         }

         return wrappedLines;
      } else {
         return wrappedLines;
      }
   }

   @Override
   public void removed() {
      this.previewImages.clear();
      super.removed();
   }

   @Override
   protected void drawOverlay(int mouseX, int mouseY) {
      if (this.hasModal()) {
         super.drawOverlay(mouseX, mouseY);
      } else {
         for (Entry<AbstractWidget, String> widgetEntry : this.widgetOptionNames.entrySet()) {
            AbstractWidget widget = widgetEntry.getKey();
            if (widget.visible && widget.isMouseOver(mouseX, mouseY)) {
               sg.ShaderPreviewCache.Image previewImage = this.previewImages.getImage(this.optionsModel.packId(), widgetEntry.getValue());
               if (previewImage != null) {
                  this.drawOptionPreview(
                     widget,
                     previewImage,
                     this.optionsModel.option(widgetEntry.getValue()),
                     this.optionsModel.optionComment(widgetEntry.getValue())
                  );
               }

               return;
            }
         }
      }
   }

   private void addShaderOption(sg.ShaderPackOptionsModel.Option option, Set<String> sliderOptionNames) {
      String optionLabel = this.optionsModel.optionLabel(option.name).replaceAll(FORMAT_CODE_PATTERN, "");
      AbstractWidget widget;
      if (option.kind == sg.ShaderPackOptionsModel.Kind.BOOLEAN) {
         widget = CycleButton.onOffBuilder(Boolean.parseBoolean(this.optionsModel.value(option.name)))
            .create(
               0,
               0,
               150,
               20,
               Component.literal(optionLabel),
               (cycleButton, enabled) -> this.optionsModel.setValue(option.name, enabled.toString())
            );
      } else if (sliderOptionNames.contains(option.name) && option.allowedValues.size() > 1) {
         widget = new sg.StringChoiceSlider(
            optionLabel,
            option.allowedValues,
            this.optionsModel.value(option.name),
            value -> this.optionsModel.valueLabel(option.name, value),
            selectedValue -> this.optionsModel.setValue(option.name, selectedValue)
         );
      } else {
         String currentValue = this.optionsModel.value(option.name);
         List<String> choices = option.allowedValues.contains(currentValue)
            ? option.allowedValues
            : new ArrayList<>(option.allowedValues);
         if (!choices.contains(currentValue)) {
            choices.add(currentValue);
         }

         widget = CycleButton.<String>builder(
               value -> Component.literal(this.optionsModel.valueLabel(option.name, value))
            )
            .withValues(choices)
            .withInitialValue(currentValue)
            .create(
               0,
               0,
               150,
               20,
               Component.literal(optionLabel),
               (cycleButton, selectedValue) -> this.optionsModel.setValue(option.name, selectedValue)
            );
      }

      String optionComment = this.optionsModel.optionComment(option.name);
      boolean hasPreview = this.previewImages.hasPreview(this.optionsModel.packId(), option.name);
      if (!optionComment.isEmpty() && !hasPreview) {
         widget.setTooltip(Tooltip.create(Component.literal(optionComment)));
      }

      this.widgetOptionNames.put(widget, option.name);
      this.addDefaultHeightWidgetRow(widget, false);
   }

   @Override
   protected String heading() {
      return this.pageName == null ? sg.ShaderPackManager.displayPackName(this.optionsModel.packId()) : this.optionsModel.screenLabel(this.pageName);
   }

   private static float smoothstep(float progress) {
      float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
      return clampedProgress * clampedProgress * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * clampedProgress);
   }

   @Override
   protected void buildOptionRows() {
      this.widgetOptionNames.clear();
      List<String> optionNames = new ArrayList<>();

      for (sg.ShaderPackOptionsModel.Option indexedOption : this.optionsModel.options()) {
         optionNames.add(indexedOption.name);
      }

      this.previewImages.indexPreviews(this.optionsModel.packId(), optionNames);
      List<String> screenEntries = this.optionsModel.screenEntries(this.pageName);
      if (screenEntries == null) {
         screenEntries = new ArrayList<>();
         if (this.pageName == null) {
            for (sg.ShaderPackOptionsModel.Option pageOption : this.optionsModel.options()) {
               screenEntries.add(pageOption.name);
            }
         }
      }

      Set<String> sliderNames = this.optionsModel.sliderNames();
      boolean sectionStarted = false;

      for (String entry : screenEntries) {
         if (entry.equals(EMPTY_PAGE_TOKEN)) {
            sectionStarted = false;
         } else {
            if (!sectionStarted) {
               this.addSectionHeader(this.pageName == null ? DEFAULT_PARAMETERS_LABEL : this.optionsModel.screenLabel(this.pageName));
               sectionStarted = true;
            }

            if (entry.equals(PROFILE_PAGE_TOKEN)) {
               this.addProfileOption();
            } else if (entry.startsWith(NESTED_PAGE_PREFIX) && entry.endsWith(NESTED_PAGE_SUFFIX)) {
               String nestedPageName = entry.substring(1, entry.length() - 1);
               this.addButton(
                  this.optionsModel.screenLabel(nestedPageName), () -> this.minecraft.setScreen(new sg.ShaderOptionsScreen(this, this.optionsModel, nestedPageName))
               );
            } else if (entry.equals(WILDCARD_OPTIONS_TOKEN)) {
               Set<String> explicitReferences = this.optionsModel.explicitScreenReferences();

               for (sg.ShaderPackOptionsModel.Option unlistedOption : this.optionsModel.options()) {
                  if (!explicitReferences.contains(unlistedOption.name)) {
                     this.addShaderOption(unlistedOption, sliderNames);
                  }
               }
            } else {
               sg.ShaderPackOptionsModel.Option option = this.optionsModel.option(entry);
               if (option != null) {
                  this.addShaderOption(option, sliderNames);
               }
            }
         }
      }

      if (this.rootPage) {
         this.addSectionHeader(RESET_SECTION_LABEL);
         this.addButton(RESET_ALL_LABEL, () -> {
            this.optionsModel.resetToDefaults();
            this.rebuildPending = true;
         });
      }
   }

   @Override
   protected float preferredListWidth() {
      return PREFERRED_LIST_WIDTH;
   }

   @Override
   public void onClose() {
      if (this.rootPage && this.optionsModel.hasUnsavedChanges()) {
         this.optionsModel.saveOverrides();
         sg.ShaderPackManager.reloadPack(this.optionsModel.packId());
      }

      super.onClose();
   }

   private void drawOptionPreview(
      AbstractWidget widget,
      sg.ShaderPreviewCache.Image image,
      sg.ShaderPackOptionsModel.Option option,
      String description
   ) {
      float margin = this.scaledPixels(PREVIEW_MARGIN);
      float listRight = this.listX + this.listWidth;
      float previewWidth = Math.min(this.scaledPixels(PREVIEW_MAX_RIGHT_WIDTH), this.width - listRight - margin * 2.0F);
      boolean leftSide = previewWidth < this.scaledPixels(PREVIEW_LEFT_SWITCH_WIDTH);
      if (leftSide) {
         previewWidth = Math.min(this.scaledPixels(PREVIEW_MAX_LEFT_WIDTH), this.listX - margin * 2.0F);
      }

      if (!(previewWidth < this.scaledPixels(PREVIEW_MIN_WIDTH))) {
         float previewColumns = image.width >= image.height * 2 ? 2.0F : 1.0F;
         float previewHeight = previewWidth
            * image.height
            / (image.width / previewColumns);
         float descriptionFontSize = this.scaledPixels(PREVIEW_DESCRIPTION_FONT_SIZE);
         List<String> descriptionLines = wrapDescription(description, previewWidth, descriptionFontSize);
         float descriptionHeight = this.scaledPixels(PREVIEW_DESCRIPTION_TOP_PADDING) + descriptionLines.size() * descriptionFontSize * PREVIEW_DESCRIPTION_LINE_HEIGHT_FACTOR;
         float previewX = leftSide
            ? this.listX - margin - previewWidth
            : listRight + margin;
         float previewY = Mth.clamp(
            widget.getY() + widget.getHeight() / 2.0F - (previewHeight + descriptionHeight) / 2.0F,
            this.listY + margin,
            Math.max(
               this.listY + margin,
               this.listY + this.viewportHeight - previewHeight - descriptionHeight - margin
            )
         );
         sg.CornerRadii imageRadii = sg.CornerRadii.all(this.scaledPixels(PREVIEW_IMAGE_RADIUS));
         float panelPadding = this.scaledPixels(PREVIEW_PANEL_PADDING);
         sg.UiRenderer.drawFixedShadePanel(
            previewX - panelPadding,
            previewY - panelPadding,
            previewWidth + panelPadding * 2.0F,
            previewHeight + descriptionHeight + panelPadding,
            sg.CornerRadii.all(this.scaledPixels(PREVIEW_PANEL_RADIUS)),
            PREVIEW_PANEL_ALPHA,
            0.0F,
            PREVIEW_PANEL_OUTLINE_COLOR
         );
         float afterAlpha = previewColumns > 1.0F ? previewCrossfade() : 0.0F;
         float frameUWidth = 1.0F / previewColumns;
         sg.UiRenderer.drawImageRegion(
            image.textureId,
            previewX,
            previewY,
            previewWidth,
            previewHeight,
            imageRadii,
            1.0F,
            0.0F,
            0.0F,
            frameUWidth,
            1.0F,
            false
         );
         if (afterAlpha > PREVIEW_CROSSFADE_DRAW_THRESHOLD) {
            sg.UiRenderer.drawImageRegion(
               image.textureId,
               previewX,
               previewY,
               previewWidth,
               previewHeight,
               imageRadii,
               afterAlpha,
               1.0F - frameUWidth,
               0.0F,
               1.0F,
               1.0F,
               false
            );
         }

         sg.UiRenderer.drawInsetStroke(
            previewX,
            previewY,
            previewWidth,
            previewHeight,
            imageRadii,
            Math.max(1.0F, this.scale),
            PREVIEW_IMAGE_OUTLINE_COLOR
         );
         if (previewColumns > 1.0F) {
            boolean booleanOption = option != null && option.kind == sg.ShaderPackOptionsModel.Kind.BOOLEAN;
            float comparisonFontSize = this.scaledPixels(PREVIEW_COMPARISON_FONT_SIZE);
            float comparisonLabelY = previewY + previewHeight + this.scaledPixels(PREVIEW_COMPARISON_Y_GAP);
            sg.UiRenderer.drawCenteredText(
               booleanOption ? BOOLEAN_BEFORE_LABEL : VALUE_BEFORE_LABEL,
               previewX + previewWidth * BEFORE_LABEL_X_FACTOR,
               comparisonLabelY,
               comparisonFontSize,
               sg.UiStyleMath.scaleAlpha(BEFORE_LABEL_COLOR, BEFORE_LABEL_ALPHA_BASE + BEFORE_LABEL_ALPHA_FACTOR * (1.0F - afterAlpha))
            );
            sg.UiRenderer.drawCenteredText(
               booleanOption ? BOOLEAN_AFTER_LABEL : VALUE_AFTER_LABEL,
               previewX + previewWidth * AFTER_LABEL_X_FACTOR,
               comparisonLabelY,
               comparisonFontSize,
               sg.UiStyleMath.scaleAlpha(AFTER_LABEL_COLOR, AFTER_LABEL_ALPHA_BASE + AFTER_LABEL_ALPHA_FACTOR * afterAlpha)
            );
         }

         float descriptionY = previewY + previewHeight + this.scaledPixels(PREVIEW_TEXT_Y_PADDING);

         for (String descriptionLine : descriptionLines) {
            sg.UiRenderer.drawText(descriptionLine, previewX, descriptionY, descriptionFontSize, PREVIEW_TEXT_COLOR);
            descriptionY += descriptionFontSize * PREVIEW_TEXT_LINE_HEIGHT_FACTOR;
         }
      }
   }

   private void addProfileOption() {
      List<String> profileNames = new ArrayList<>(this.optionsModel.profileNames());
      if (!profileNames.isEmpty()) {
         String defaultProfile = profileNames.get(0);
         profileNames.add(CUSTOM_PROFILE_LIST_TOKEN);
         CycleButton<String> profileButton = CycleButton.<String>builder(
               profileName -> Component.literal(profileName.equals(CUSTOM_PROFILE_LABEL_TOKEN) ? CUSTOM_PROFILE_LABEL : this.optionsModel.profileLabel(profileName))
            )
            .withValues(profileNames)
            .withInitialValue(this.optionsModel.selectedProfile())
            .create(0, 0, 150, 20, Component.literal(PROFILE_LABEL), (cycleButton, selectedProfile) -> {
               this.optionsModel.selectProfile(selectedProfile.equals(CUSTOM_PROFILE_SELECTION_TOKEN) ? defaultProfile : selectedProfile);
               this.rebuildPending = true;
            });
         this.addDefaultHeightWidgetRow(profileButton, false);
      }
   }
}
