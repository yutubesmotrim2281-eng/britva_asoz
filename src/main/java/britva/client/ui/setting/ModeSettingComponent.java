package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.setting.ModeSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.LinkedHashMap;
import java.util.Map;
import sg.ShaderGuiDrawing;

public final class ModeSettingComponent extends SettingComponent<ModeSetting> {
   private final Map<String, Animation> selectionAnimations = new LinkedHashMap<>();
   private final Animation openAnimation;
   private boolean expanded;
   private static final long OPEN_DURATION_MILLIS = 220L;
   private static final float LAYOUT_HEADER_HEIGHT = 18.0F;
   private static final float LAYOUT_DROPDOWN_GAP = 3.0F;
   private static final float HEADER_HEIGHT = 18.0F;
   private static final float HEADER_HORIZONTAL_PADDING = 6.0F;
   private static final float HEADER_ARROW_WIDTH = 7.0F;
   private static final float HEADER_LABEL_FONT_SIZE = 6.0F;
   private static final float HEADER_VALUE_FONT_SIZE = 5.0F;
   private static final float HEADER_ALPHA_SCALE = 255.0F;
   private static final float HEADER_CORNER_RADIUS = 4.0F;
   private static final float HEADER_OUTLINE_RADIUS = 4.0F;
   private static final float HEADER_OUTLINE_THICKNESS = 0.5F;
   private static final float VALUE_ARROW_GAP = 5.0F;
   private static final String EXPANDED_ARROW_GLYPH = "O";
   private static final String COLLAPSED_ARROW_GLYPH = "N";
   private static final float HEADER_ARROW_Y_OFFSET = 2.5F;
   private static final float MIN_OPEN_PROGRESS = 0.01F;
   private static final float DROPDOWN_GAP = 3.0F;
   private static final float CLICK_HEADER_HEIGHT = 18.0F;
   private static final float MIN_CLICK_OPEN_PROGRESS = 0.75F;
   private static final float CLICK_DROPDOWN_GAP = 3.0F;
   private static final float INLINE_LAYOUT_ROW_HEIGHT = 16.0F;
   private static final float INLINE_LAYOUT_FONT_SIZE = 6.0F;
   private static final float INLINE_ROW_HEIGHT = 16.0F;
   private static final float INLINE_LABEL_FONT_SIZE = 6.0F;
   private static final float INLINE_ALPHA_SCALE = 255.0F;
   private static final float INLINE_CLICK_FONT_SIZE = 6.0F;
   private static final float DROPDOWN_ROW_HEIGHT = 16.0F;
   private static final float MIN_PANEL_HEIGHT = 0.5F;
   private static final float PANEL_CORNER_RADIUS = 4.0F;
   private static final float PANEL_OUTLINE_RADIUS = 4.0F;
   private static final float PANEL_OUTLINE_THICKNESS = 0.5F;
   private static final float CLICK_ROW_HEIGHT = 16.0F;
   private static final float MIN_OPTION_HEIGHT = 0.5F;
   private static final float INDICATOR_SIZE = 6.0F;
   private static final float MIN_SELECTION_PROGRESS = 0.01F;
   private static final float SELECTED_ROW_RADIUS = 3.0F;
   private static final float OPTION_FONT_SIZE = 5.0F;
   private static final float OPTION_PADDING_MULTIPLIER = 4.0F;
   private static final float INDICATOR_PADDING_MULTIPLIER = 3.0F;
   private static final float INDICATOR_CORNER_RADIUS = 2.5F;
   private static final float INDICATOR_GLYPH_SIZE = 4.0F;
   private static final String SELECTED_GLYPH = "M";
   private static final float INDICATOR_GLYPH_X_OFFSET = 3.0F;
   private static final float INDICATOR_GLYPH_Y_OFFSET = 0.5F;
   private static final float OPTIONS_HEIGHT_ROW_HEIGHT = 16.0F;

   @Override
   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      if (button != 0
         || !this.contains(mouseX, mouseY, x, y, width, this.height)) {
         return false;
      }

      if (this.setting.isInlineOptions()) {
         return this.clickInlineOptions(x, y, width, mouseX, mouseY);
      }

      float headerHeight = this.scaleValue(CLICK_HEADER_HEIGHT);
      float horizontalPadding = 0.0F;
      float panelX = x + horizontalPadding;
      float panelWidth = width - horizontalPadding * 2.0F;
      if (this.contains(
         mouseX,
         mouseY,
         panelX,
         y,
         panelWidth,
         headerHeight
      )) {
         this.expanded = !this.expanded;
         return true;
      }

      if (this.openAnimation.getValue() <= MIN_CLICK_OPEN_PROGRESS) {
         return true;
      }

      float dropdownGap = this.scaleValue(CLICK_DROPDOWN_GAP);
      return this.clickOption(
         panelX,
         y + headerHeight + dropdownGap * this.openAnimation.getValue(),
         panelWidth,
         mouseX,
         mouseY,
         this.openAnimation.getValue()
      );
   }

   private float optionsHeight() {
      float rowHeight = this.scaleValue(OPTIONS_HEIGHT_ROW_HEIGHT);
      float padding = this.scaleValue(2.0F);
      return this.setting.getOptions().size() * rowHeight + padding * 2.0F;
   }

   @Override
   public void updateLayout(float width) {
      if (this.setting.isInlineOptions()) {
         this.updateInlineLayout();
      } else {
         float headerHeight = this.scaleValue(LAYOUT_HEADER_HEIGHT);
         float dropdownGap = this.scaleValue(LAYOUT_DROPDOWN_GAP);
         this.height = headerHeight + (this.optionsHeight() + dropdownGap) * this.openProgress();
      }
   }

   private void renderInlineOptions(float x, float y, float width, float alpha) {
      float labelGap = this.scaleValue(2.0F);
      float horizontalPadding = 0.0F;
      float labelXOffset = this.scaleValue(2.0F);
      float rowHeight = this.scaleValue(INLINE_ROW_HEIGHT);
      float optionPadding = this.scaleValue(2.0F);
      float fontSize = this.scaleValue(INLINE_LABEL_FONT_SIZE);
      int alphaByte = Math.round(INLINE_ALPHA_SCALE * alpha);
      float labelHeight = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName());
      float optionsHeight = this.optionsHeight();
      float labelY = y
         + (this.height - labelHeight - labelGap - optionsHeight) / 2.0F;
      float panelX = x + horizontalPadding;
      float panelY = labelY + labelHeight + labelGap;
      float panelWidth = width - horizontalPadding * 2.0F;
      Fonts.SIM
         .get(fontSize)
         .drawString(
            this.setting.getName(),
            panelX + labelXOffset - Fonts.SIM.get(fontSize).firstGlyphOffsetX(this.setting.getName()),
            labelY - Fonts.SIM.get(fontSize).visualTop(this.setting.getName()),
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      this.renderOptionsPanel(panelX, panelY, panelWidth, optionsHeight, alphaByte);

      for (int optionIndex = 0; optionIndex < this.setting.getOptions().size(); optionIndex++) {
         this.renderOption(
            this.setting.getOptions().get(optionIndex),
            panelX,
            panelY + optionPadding + optionIndex * rowHeight,
            panelWidth,
            rowHeight,
            optionPadding,
            alphaByte
         );
      }
   }

   private float selectionProgress(String option) {
      int durationMillis = 180;
      Animation animation = this.selectionAnimations.computeIfAbsent(option, initializedOption -> {
         Animation initialSelectionAnimation = new Animation(Easing.SINE_IN_OUT, durationMillis);
         initialSelectionAnimation.snapTo(this.setting.isSelected(initializedOption) ? 1.0F : 0.0F);
         return initialSelectionAnimation;
      });
      animation.animateTo(this.setting.isSelected(option) ? 1.0F : 0.0F);
      return animation.getValue();
   }

   private float openProgress() {
      this.openAnimation.animateTo(this.expanded ? 1.0F : 0.0F);
      return this.openAnimation.getValue();
   }

   private boolean clickOption(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float openProgress
   ) {
      float rowHeight = this.scaleValue(CLICK_ROW_HEIGHT);
      float padding = this.scaleValue(2.0F);
      float optionY = y + padding * openProgress;

      for (String option : this.setting.getOptions()) {
         if (this.contains(
            mouseX,
            mouseY,
            x,
            optionY,
            width,
            rowHeight * openProgress
         )) {
            this.setting.setValue(option);
            return true;
         }

         optionY += rowHeight * openProgress;
      }

      return true;
   }

   public ModeSettingComponent(ModeSetting setting) {
      super(setting, 0.0F);
      this.openAnimation = new Animation(Easing.CUBIC_OUT, OPEN_DURATION_MILLIS);
      this.expanded = setting.isInlineOptions();
      this.openAnimation.snapTo(this.expanded ? 1.0F : 0.0F);
   }

   private void renderOption(
      String option,
      float x,
      float y,
      float width,
      float height,
      float padding,
      int alphaByte
   ) {
      if (!(height <= MIN_OPTION_HEIGHT)) {
         float indicatorSize = this.scaleValue(INDICATOR_SIZE);
         float selectionProgress = this.selectionProgress(option);
         int textColor = ColorUtils.lerp(
            ColorUtils.argb(163, 163, 163, alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), selectionProgress
         );
         int indicatorColor = this.theme
            .blendColorsPremultiplied(this.theme.hoverSurface(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), selectionProgress);
         int highlightColor = this.theme.highlightSurface(alphaByte);
         int checkColor = ColorUtils.argb(12, 12, 12, Math.round(alphaByte * selectionProgress));
         if (selectionProgress > MIN_SELECTION_PROGRESS) {
            sg.ShaderGuiDrawing.Rounded.draw(
               x + padding,
               y,
               width - padding * 2.0F,
               height,
               this.scaleValue(SELECTED_ROW_RADIUS),
               this.theme.hoverSurface(Math.round(alphaByte * selectionProgress))
            );
         }

         Fonts.SIM
            .get(this.scaleValue(OPTION_FONT_SIZE))
            .drawStringVerticallyCentered(
               option,
               x + padding * OPTION_PADDING_MULTIPLIER,
               y + height / 2.0F,
               textColor
            );
         float indicatorX = x + width - indicatorSize - padding * INDICATOR_PADDING_MULTIPLIER;
         float indicatorY = y + height / 2.0F - indicatorSize / 2.0F;
         sg.ShaderGuiDrawing.Rounded.draw(
            indicatorX,
            indicatorY,
            indicatorSize,
            indicatorSize,
            this.scaleValue(INDICATOR_CORNER_RADIUS),
            indicatorColor
         );
         Fonts.ICONS_NEW
            .get(this.scaleValue(INDICATOR_GLYPH_SIZE))
            .drawStringHorizontallyCentered(SELECTED_GLYPH, indicatorX + this.scaleValue(INDICATOR_GLYPH_X_OFFSET), indicatorY + this.scaleValue(INDICATOR_GLYPH_Y_OFFSET), checkColor);
      }
   }

   @Override
   public void render(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      if (this.setting.isInlineOptions()) {
         this.renderInlineOptions(x, y, width, alpha);
      } else {
         float headerHeight = this.scaleValue(HEADER_HEIGHT);
         float horizontalPadding = 0.0F;
         float labelPadding = this.scaleValue(HEADER_HORIZONTAL_PADDING);
         float arrowWidth = this.scaleValue(HEADER_ARROW_WIDTH);
         float labelFontSize = this.scaleValue(HEADER_LABEL_FONT_SIZE);
         float valueFontSize = this.scaleValue(HEADER_VALUE_FONT_SIZE);
         float panelX = x + horizontalPadding;
         float panelWidth = width - horizontalPadding * 2.0F;
         int alphaByte = Math.round(HEADER_ALPHA_SCALE * alpha);
         float openProgress = this.openProgress();
         int fillColor = this.theme.controlSurface(alphaByte);
         int outlineColor = this.theme.hoverSurface(alphaByte);
         sg.ShaderGuiDrawing.Rounded.draw(
            panelX,
            y,
            panelWidth,
            headerHeight,
            this.scaleValue(HEADER_CORNER_RADIUS),
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            panelX,
            y,
            panelWidth,
            headerHeight,
            this.scaleValue(HEADER_OUTLINE_RADIUS),
            outlineColor,
            this.scaleValue(HEADER_OUTLINE_THICKNESS)
         );
         Fonts.SIM
            .get(labelFontSize)
            .drawStringVerticallyCentered(
               this.setting.getName(),
               panelX + labelPadding - Fonts.SIM.get(labelFontSize).firstGlyphOffsetX(this.setting.getName()),
               y + headerHeight / 2.0F,
               ColorUtils.argb(255, 255, 255, alphaByte)
            );
         Fonts.SIM
            .get(valueFontSize)
            .drawStringVerticallyCentered(
               this.setting.getValue(),
               panelX
                  + panelWidth
                  - labelPadding
                  - arrowWidth
                  - Fonts.SIM.get(valueFontSize).visualRightEdge(this.setting.getValue())
                  - this.scaleValue(VALUE_ARROW_GAP),
               y + headerHeight / 2.0F,
               ColorUtils.argb(170, 170, 170, alphaByte)
            );
         Fonts.ICONS_NEW
            .get(valueFontSize)
            .drawStringHorizontallyCentered(
               this.expanded ? EXPANDED_ARROW_GLYPH : COLLAPSED_ARROW_GLYPH,
               panelX + panelWidth - labelPadding - arrowWidth / 2.0F,
               y + headerHeight / 2.0F - this.scaleValue(HEADER_ARROW_Y_OFFSET),
               ColorUtils.argb(255, 255, 255, alphaByte)
            );
         if (!(openProgress <= MIN_OPEN_PROGRESS)) {
            float dropdownGap = this.scaleValue(DROPDOWN_GAP);
            this.renderDropdownOptions(
               panelX,
               y + headerHeight + dropdownGap * openProgress,
               panelWidth,
               openProgress,
               alphaByte
            );
         }
      }
   }

   private void updateInlineLayout() {
      float rowHeight = this.scaleValue(INLINE_LAYOUT_ROW_HEIGHT);
      float labelGap = this.scaleValue(2.0F);
      float verticalPadding = 0.0F;
      this.height = verticalPadding * 2.0F
         + Fonts.SIM.get(this.scaleValue(INLINE_LAYOUT_FONT_SIZE)).visualHeight(this.setting.getName())
         + labelGap
         + this.setting.getOptions().size() * rowHeight
         + labelGap * 2.0F;
   }

   private void renderDropdownOptions(
      float x, float y, float width, float openProgress, int alphaByte
   ) {
      int effectiveAlphaByte = Math.round(alphaByte * openProgress);
      float rowHeight = this.scaleValue(DROPDOWN_ROW_HEIGHT);
      float padding = this.scaleValue(2.0F);
      this.renderOptionsPanel(x, y, width, this.optionsHeight() * openProgress, effectiveAlphaByte);

      for (int optionIndex = 0; optionIndex < this.setting.getOptions().size(); optionIndex++) {
         this.renderOption(
            this.setting.getOptions().get(optionIndex),
            x,
            y + (padding + optionIndex * rowHeight) * openProgress,
            width,
            rowHeight * openProgress,
            padding,
            effectiveAlphaByte
         );
      }
   }

   private void renderOptionsPanel(
      float x, float y, float width, float height, int alphaByte
   ) {
      if (!(height <= MIN_PANEL_HEIGHT)) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            this.scaleValue(PANEL_CORNER_RADIUS),
            this.theme.controlSurface(alphaByte)
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            x,
            y,
            width,
            height,
            this.scaleValue(PANEL_OUTLINE_RADIUS),
            this.theme.hoverSurface(alphaByte),
            this.scaleValue(PANEL_OUTLINE_THICKNESS)
         );
      }
   }

   private boolean clickInlineOptions(
      float x, float y, float width, float mouseX, float mouseY
   ) {
      float labelGap = this.scaleValue(2.0F);
      float horizontalPadding = 0.0F;
      float labelHeight = Fonts.SIM.get(this.scaleValue(INLINE_CLICK_FONT_SIZE)).visualHeight(this.setting.getName());
      float optionsY = y
         + (this.height - labelHeight - labelGap - this.optionsHeight()) / 2.0F
         + labelHeight
         + labelGap;
      return this.clickOption(
         x + horizontalPadding,
         optionsY,
         width - horizontalPadding * 2.0F,
         mouseX,
         mouseY,
         1.0F
      );
   }
}
