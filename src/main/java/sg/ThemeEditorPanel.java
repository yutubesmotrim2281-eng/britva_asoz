package sg;

import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeManager;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class ThemeEditorPanel extends sg.ClickGuiPanel {
   private final ThemeManager themeManager = ThemeManager.getInstance();
   private final sg.AnimatedScrollbar presetScroll = new sg.AnimatedScrollbar();
   private final Animation popupAnimation;
   private final Map<String, Animation> selectionAnimations;
   private final Map<String, Animation> hoverAnimations;
   private sg.ClickGuiLayout.Box currentBox;
   private int editingColorIndex;
   private int renderedColorIndex;
   private float popupX;
   private float popupY;
   private final float[] cachedHue;
   private final float[] cachedSaturation;
   private final float[] cachedBrightness;
   private final sg.ThemeColorPicker colorPicker;
   private sg.ThemeEditorPanel.Drag dragMode;
   private static final long POPUP_DURATION_MILLIS = 180L;
   private static final float FIRST_HUE_UNINITIALIZED = -1.0F;
   private static final float SECOND_HUE_UNINITIALIZED = -1.0F;
   private static final float FIRST_SATURATION_UNINITIALIZED = -1.0F;
   private static final float SECOND_SATURATION_UNINITIALIZED = -1.0F;
   private static final float FIRST_BRIGHTNESS_UNINITIALIZED = -1.0F;
   private static final float SECOND_BRIGHTNESS_UNINITIALIZED = -1.0F;
   private static final float DRAG_SCROLLBAR_WIDTH = 3.0F;
   private static final float CUSTOM_SECTION_PADDING = 4.0F;
   private static final float RESET_BUTTON_HEIGHT = 22.0F;
   private static final float CUSTOM_PALETTE_HEIGHT = 20.0F;
   private static final String CUSTOM_HOVER_KEY = "custom";
   private static final float RESET_FILL_RADIUS = 5.0F;
   private static final float RESET_OUTLINE_RADIUS = 5.0F;
   private static final float RESET_OUTLINE_WIDTH = 0.5F;
   private static final float RESET_FONT_SIZE = 5.0F;
   private static final String RESET_WIDTH_LABEL = "Reset";
   private static final String RESET_WIDTH_ICON = "l";
   private static final float RESET_WIDTH_ICON_GAP = 4.0F;
   private static final String RESET_ICON_GLYPH = "l";
   private static final float RESET_ICON_Y_SHIFT = 0.5F;
   private static final String RESET_LABEL = "Reset";
   private static final float RESET_DRAW_ICON_GAP = 4.0F;
   private static final float PALETTE_FONT_SIZE = 6.0F;
   private static final String CUSTOM_WIDTH_ICON = "l";
   private static final String PRESET_WIDTH_ICON = "f";
   private static final float PALETTE_FILL_RADIUS = 5.0F;
   private static final float PALETTE_HOVER_THRESHOLD = 0.01F;
   private static final float PALETTE_HOVER_RADIUS = 5.0F;
   private static final float PALETTE_HOVER_ALPHA = 7.0F;
   private static final float PALETTE_OUTLINE_RADIUS = 5.0F;
   private static final float PALETTE_OUTLINE_WIDTH = 0.5F;
   private static final float SELECTION_ICON_THRESHOLD = 0.001F;
   private static final String CUSTOM_ICON_GLYPH = "l";
   private static final String PRESET_ICON_GLYPH = "f";
   private static final float PALETTE_ICON_X_PADDING = 6.0F;
   private static final float PALETTE_ICON_Y_SHIFT = 0.5F;
   private static final float PALETTE_LABEL_X_PADDING = 7.0F;
   private static final float CUSTOM_LABEL_ICON_GAP = 3.0F;
   private static final float PREVIEW_RIGHT_INSET = 9.0F;
   private static final float PREVIEW_WIDTH = 9.0F;
   private static final float PREVIEW_TOP_RADIUS = 5.0F;
   private static final float PREVIEW_BOTTOM_RADIUS = 5.0F;
   private static final float CUSTOM_SWATCH_SIZE = 5.0F;
   private static final float CUSTOM_SWATCH_RIGHT_PADDING = 4.0F;
   private static final float CUSTOM_SWATCH_GAP = 5.0F;
   private static final float FIRST_SWATCH_Y_PADDING = 5.0F;
   private static final float SECOND_SWATCH_X_GAP = 5.0F;
   private static final float SECOND_SWATCH_Y_PADDING = 5.0F;
   private static final float SWATCH_ALPHA_SCALE = 255.0F;
   private static final float SWATCH_OUTLINE_X_PADDING = 1.5F;
   private static final float SWATCH_OUTLINE_Y_PADDING = 1.5F;
   private static final float SWATCH_OUTLINE_WIDTH_PADDING = 3.0F;
   private static final float SWATCH_OUTLINE_HEIGHT_PADDING = 3.0F;
   private static final float SWATCH_OUTLINE_RADIUS_PADDING = 1.5F;
   private static final float SWATCH_OUTLINE_WIDTH = 0.5F;
   private static final float POPUP_VISIBILITY_THRESHOLD = 0.01F;
   private static final float POPUP_SCALE_FACTOR = 0.11F;
   private static final float PICKER_ALPHA_SCALE = 255.0F;
   private static final float DRAW_SCROLLBAR_WIDTH = 3.0F;
   private static final float CLICK_SCROLLBAR_WIDTH = 3.0F;
   private static final float PRESET_AREA_PADDING = 4.0F;
   private static final float PRESET_AREA_GAP = 4.0F;
   private static final float PRESET_ITEM_HEIGHT = 20.0F;
   private static final float PRESET_RESET_HEIGHT = 22.0F;
   private static final float PRESET_SCROLLBAR_INSET = 3.0F;
   private static final float PRESET_SCROLLBAR_WIDTH = 3.0F;
   private static final double PRESET_COLUMNS = 2.0;
   private static final float RESET_HIT_PADDING = 4.0F;
   private static final float RESET_HIT_HEIGHT = 22.0F;
   private static final float CUSTOM_HIT_PADDING = 4.0F;
   private static final float CUSTOM_HIT_HEIGHT = 20.0F;
   private static final float CUSTOM_HIT_RESET_HEIGHT = 22.0F;
   private static final float SWATCH_BOUNDS_PADDING = 4.0F;
   private static final float SWATCH_BOUNDS_SIZE = 5.0F;
   private static final float SWATCH_BOUNDS_RESET_HEIGHT = 22.0F;
   private static final float SWATCH_BOUNDS_CUSTOM_HEIGHT = 20.0F;
   private static final float SWATCH_BOUNDS_Y_PADDING = 5.0F;
   private static final float SWATCH_BOUNDS_RIGHT_GAP = 5.0F;
   private static final float SWATCH_BOUNDS_INDEX_GAP = 5.0F;
   private static final float FIRST_POPUP_X_PADDING = 6.0F;
   private static final float SECOND_POPUP_X_PADDING = 10.0F;
   private static final float POPUP_Y_PADDING = 8.0F;
   private static final float HEADER_BUTTON_FONT_SIZE = 6.0F;
   private static final float HEADER_BUTTON_SIZE = 10.0F;
   private static final float HEADER_BUTTON_RIGHT_PADDING = 8.0F;
   private static final String HEADER_BUTTON_GLYPH = "L";
   private static final String HEADER_BUTTON_WIDTH_GLYPH = "L";
   private static final float HEADER_BUTTON_Y_SHIFT = 0.5F;
   private static final float TITLE_FONT_SIZE = 6.5F;
   private static final String TITLE_ICON_GLYPH = "c";
   private static final float TITLE_X_PADDING = 8.0F;
   private static final String TITLE_LABEL = "Theme editor";
   private static final float TITLE_ICON_GAP = 5.0F;
   private static final float RGB_RED_SCALE = 255.0F;
   private static final float RGB_GREEN_SCALE = 255.0F;
   private static final float RGB_BLUE_SCALE = 255.0F;
   private static final float HSV_RED_SECTOR_MODULUS = 6.0F;
   private static final float HSV_RED_HUE_DIVISOR = 6.0F;
   private static final float HSV_GREEN_HUE_DIVISOR = 6.0F;
   private static final float HSV_BLUE_SECTOR_OFFSET = 4.0F;
   private static final float HSV_BLUE_HUE_DIVISOR = 6.0F;
   private static final float HSV_SECTOR_COUNT = 6.0F;
   private static final float HSV_ZERO_RED_SCALE = 255.0F;
   private static final float HSV_ZERO_GREEN_SCALE = 255.0F;
   private static final float HSV_ZERO_BLUE_SCALE = 255.0F;
   private static final float HSV_ONE_RED_SCALE = 255.0F;
   private static final float HSV_ONE_GREEN_SCALE = 255.0F;
   private static final float HSV_ONE_BLUE_SCALE = 255.0F;
   private static final float HSV_TWO_RED_SCALE = 255.0F;
   private static final float HSV_TWO_GREEN_SCALE = 255.0F;
   private static final float HSV_TWO_BLUE_SCALE = 255.0F;
   private static final float HSV_THREE_RED_SCALE = 255.0F;
   private static final float HSV_THREE_GREEN_SCALE = 255.0F;
   private static final float HSV_THREE_BLUE_SCALE = 255.0F;
   private static final float HSV_FOUR_RED_SCALE = 255.0F;
   private static final float HSV_FOUR_GREEN_SCALE = 255.0F;
   private static final float HSV_FOUR_BLUE_SCALE = 255.0F;
   private static final float HSV_FIVE_RED_SCALE = 255.0F;
   private static final float HSV_FIVE_GREEN_SCALE = 255.0F;
   private static final float HSV_FIVE_BLUE_SCALE = 255.0F;
   private static final long PALETTE_ANIMATION_DURATION_MILLIS = 220L;

   private boolean beginScrollbarDrag(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      sg.ThemeEditorPanel.Area area = this.presetArea(box);
      if (!this.presetScroll
         .mouseClicked(
            this.layout,
            mouseX,
            mouseY,
            area.y(),
            area.h(),
            area.barX(),
            CLICK_SCROLLBAR_WIDTH,
            area.gap(),
            this.maxScroll(area)
         )) {
         return false;
      }

      this.dragMode = sg.ThemeEditorPanel.Drag.SCROLL;
      this.closeColorPopup();
      return true;
   }

   private float maxScroll(sg.ThemeEditorPanel.Area area) {
      int presetRows = (int)Math.ceil(this.themeManager.getPresets().size() / PRESET_COLUMNS);
      return Math.max(
         0.0F,
         presetRows * area.item()
            + Math.max(0, presetRows - 1) * area.gap()
            - area.h()
      );
   }

   private void drawColorPopup(float mouseX, float mouseY, int alpha) {
      this.popupAnimation.animateTo(this.editingColorIndex == -1 ? 0.0F : 1.0F);
      if (this.renderedColorIndex != -1 && !(this.popupAnimation.getValue() <= POPUP_VISIBILITY_THRESHOLD)) {
         int popupAlpha = Math.round(alpha * this.popupAnimation.getValue());
         float popupScale = 1.0F + (1.0F - this.popupAnimation.getValue()) * POPUP_SCALE_FACTOR;
         GuiTransform.pushScale(this.popupX + this.colorPicker.width() / 2.0F, this.popupY + this.colorPicker.height() / 2.0F, popupScale);

         try {
            this.drawPicker(popupAlpha);
         } finally {
            GuiTransform.pop();
         }
      } else {
         if (this.editingColorIndex == -1) {
            this.renderedColorIndex = -1;
         }
      }
   }

   private void drawPresetGrid(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      int alpha
   ) {
      this.currentBox = box;
      sg.ThemeEditorPanel.Area area = this.presetArea(box);
      this.presetScroll.update(this.maxScroll(area));
      this.layout
         .enableScissor(
            graphics,
            area.x(),
            area.y(),
            area.w(),
            area.h()
         );

      for (int presetIndex = 0; presetIndex < this.themeManager.getPresets().size(); presetIndex++) {
         sg.ThemeEditorPanel.Pos position = this.presetPosition(area, presetIndex);
         if (!(position.y() + area.item() < area.y())
            && !(position.y() > area.y() + area.h())) {
            ThemeManager.Palette palette = this.themeManager.getPresets().get(presetIndex);
            boolean hovered = this.layout
               .contains(
                  mouseX,
                  mouseY,
                  position.x(),
                  position.y(),
                  area.itemW(),
                  area.item()
               );
            this.drawPalette(
               palette,
               position.x(),
               position.y(),
               area.itemW(),
               area.item(),
               alpha,
               false,
               this.animatedValue(this.hoverAnimations, palette.name(), hovered ? 1.0F : 0.0F)
            );
         }
      }

      this.layout.disableScissor(graphics);
      this.drawScrollbar(area, alpha);
   }

   private sg.ThemeEditorPanel.Pos presetPosition(sg.ThemeEditorPanel.Area area, int index) {
      int columnIndex = index % 2;
      int rowIndex = index / 2;
      return new sg.ThemeEditorPanel.Pos(
         area.x() + columnIndex * (area.itemW() + area.gap()),
         area.y()
            + rowIndex * (area.item() + area.gap())
            - this.presetScroll.getScroll()
      );
   }

   private void drawCustomPaletteAndReset(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int alpha) {
      float scale = this.layout.getScale();
      float padding = CUSTOM_SECTION_PADDING * scale;
      float resetHeight = RESET_BUTTON_HEIGHT * scale;
      float paletteHeight = CUSTOM_PALETTE_HEIGHT * scale;
      float paletteY = box.y()
         + box.h()
         - padding
         - resetHeight
         - padding
         - paletteHeight;
      boolean paletteHovered = this.layout
         .contains(
            mouseX,
            mouseY,
            box.x() + padding,
            paletteY,
            box.w() - padding * 2.0F,
            paletteHeight
         );
      this.drawPalette(
         this.themeManager.getCustomPalette(),
         box.x() + padding,
         paletteY,
         box.w() - padding * 2.0F,
         paletteHeight,
         alpha,
         true,
         this.animatedValue(this.hoverAnimations, CUSTOM_HOVER_KEY, paletteHovered ? 1.0F : 0.0F)
      );
      this.drawCustomSwatches(box, paletteY, alpha);
      float resetY = box.y() + box.h() - padding - resetHeight;
      sg.ShaderGuiDrawing.Rounded.draw(
         box.x() + padding,
         resetY,
         box.w() - padding * 2.0F,
         resetHeight,
         RESET_FILL_RADIUS * scale,
         ColorUtils.argb(255, 255, 255, alpha)
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         box.x() + padding,
         resetY,
         box.w() - padding * 2.0F,
         resetHeight,
         RESET_OUTLINE_RADIUS * scale,
         this.layout.panelOutline(alpha),
         RESET_OUTLINE_WIDTH
      );
      float fontSize = this.layout.scaled(RESET_FONT_SIZE);
      float resetTextWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(RESET_WIDTH_LABEL);
      float resetIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(RESET_WIDTH_ICON);
      float resetTextX = box.x()
         + box.w() / 2.0F
         - (resetIconWidth + RESET_WIDTH_ICON_GAP * scale + resetTextWidth) / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(
            RESET_ICON_GLYPH,
            resetTextX,
            resetY + resetHeight / 2.0F - RESET_ICON_Y_SHIFT * scale,
            this.layout.panelFill(alpha)
         );
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            RESET_LABEL,
            resetTextX + resetIconWidth + RESET_DRAW_ICON_GAP * scale,
            resetY + resetHeight / 2.0F,
            this.layout.panelFill(alpha)
         );
   }

   private void drawColorSwatch(
      float x, float y, float size, int color, int alpha
   ) {
      int swatchAlpha = Math.round(ColorUtils.alpha(color) * (alpha / SWATCH_ALPHA_SCALE));
      sg.ShaderGuiDrawing.Rounded.draw(
         x + size / 2.0F,
         y + size / 2.0F,
         size,
         size,
         size / 2.0F,
         ColorUtils.withAlpha(color, swatchAlpha)
      );
      float scale = this.layout.getScale();
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x + size / 2.0F - SWATCH_OUTLINE_X_PADDING * scale,
         y + size / 2.0F - SWATCH_OUTLINE_Y_PADDING * scale,
         size + SWATCH_OUTLINE_WIDTH_PADDING * scale,
         size + SWATCH_OUTLINE_HEIGHT_PADDING * scale,
         size / 2.0F + SWATCH_OUTLINE_RADIUS_PADDING * scale,
         ColorUtils.withAlpha(-1, alpha),
         SWATCH_OUTLINE_WIDTH
      );
   }

   private float[] swatchBounds(sg.ClickGuiLayout.Box box, int colorIndex) {
      float scale = this.layout.getScale();
      float padding = SWATCH_BOUNDS_PADDING * scale;
      float swatchSize = SWATCH_BOUNDS_SIZE * scale;
      float swatchY = box.y()
         + box.h()
         - padding
         - SWATCH_BOUNDS_RESET_HEIGHT * scale
         - padding
         - SWATCH_BOUNDS_CUSTOM_HEIGHT * scale
         + SWATCH_BOUNDS_Y_PADDING * scale;
      float swatchX = box.x()
         + box.w()
         - padding
         - swatchSize * 2.0F
         - SWATCH_BOUNDS_RIGHT_GAP * scale
         - swatchSize * 2.0F
         + colorIndex * (swatchSize + SWATCH_BOUNDS_INDEX_GAP * scale);
      return new float[]{swatchX, swatchY, swatchSize};
   }

   @Override
   public boolean mouseReleased() {
      if (this.dragMode == sg.ThemeEditorPanel.Drag.NONE) {
         return false;
      }

      boolean colorDrag = this.dragMode != sg.ThemeEditorPanel.Drag.SCROLL;
      this.dragMode = sg.ThemeEditorPanel.Drag.NONE;
      if (!colorDrag) {
         this.presetScroll.mouseReleased();
      }

      if (colorDrag) {
         this.themeManager.save();
      }

      return true;
   }

   private float animatedValue(Map<String, Animation> animations, String key, float target) {
      Animation animation = animations.computeIfAbsent(
         key, animationKey -> new Animation(Easing.SINE_IN_OUT, PALETTE_ANIMATION_DURATION_MILLIS)
      );
      animation.animateTo(target);
      return animation.getValue();
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float tickDelta
   ) {
      int fullAlpha = 255;
      this.colorPicker.setScale(this.layout.getScale());
      this.layout.getTheme().drawPanel(box.x(), box.y(), box.w(), box.h(), 1.0F);
      this.layout.getTheme().drawSecondaryPanel(box.x(), box.y(), box.w(), this.layout.getHeaderHeight(), 1.0F);
      this.drawTitle(box.x(), box.y(), this.layout.getHeaderHeight(), fullAlpha);
      this.drawHeaderButton(box, fullAlpha);
      this.drawPresetGrid(graphics, box, mouseX, mouseY, fullAlpha);
      this.drawCustomPaletteAndReset(box, mouseX, mouseY, fullAlpha);
      this.drawColorPopup(mouseX, mouseY, fullAlpha);
   }

   private void drawScrollbar(sg.ThemeEditorPanel.Area area, int alpha) {
      this.presetScroll
         .render(
            area.y(),
            area.h(),
            area.barX(),
            DRAW_SCROLLBAR_WIDTH,
            this.maxScroll(area),
            this.layout.secondarySurface(alpha),
            this.layout.panelOutline(alpha)
         );
   }

   private void initializeHsvCache(int colorIndex, float[] hsv) {
      if (this.cachedHue[colorIndex] < 0.0F) {
         this.cachedHue[colorIndex] = hsv[0];
      }

      if (this.cachedSaturation[colorIndex] < 0.0F) {
         this.cachedSaturation[colorIndex] = hsv[1];
      }

      if (this.cachedBrightness[colorIndex] < 0.0F) {
         this.cachedBrightness[colorIndex] = hsv[2];
      }
   }

   private void openColorPopup(sg.ClickGuiLayout.Box box, int colorIndex) {
      this.renderedColorIndex = this.editingColorIndex = colorIndex;
      this.popupAnimation.animateTo(1.0F);
      float[] bounds = this.swatchBounds(box, colorIndex);
      this.popupX = colorIndex == 0 ? bounds[0] - this.colorPicker.width() - FIRST_POPUP_X_PADDING : bounds[0] + SECOND_POPUP_X_PADDING;
      this.popupY = bounds[1] + POPUP_Y_PADDING;
   }

   private boolean isResetHovered(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      float scale = this.layout.getScale();
      float padding = RESET_HIT_PADDING * scale;
      float resetHeight = RESET_HIT_HEIGHT * scale;
      return this.layout
         .contains(
            mouseX,
            mouseY,
            box.x() + padding,
            box.y() + box.h() - padding - resetHeight,
            box.w() - padding * 2.0F,
            resetHeight
         );
   }

   private void drawHeaderButton(sg.ClickGuiLayout.Box box, int alpha) {
      float scale = this.layout.getScale();
      float fontSize = this.layout.scaled(HEADER_BUTTON_FONT_SIZE);
      float buttonSize = HEADER_BUTTON_SIZE * scale;
      float buttonX = box.x() + box.w() - HEADER_BUTTON_RIGHT_PADDING * scale - buttonSize;
      float buttonY = box.y() + this.layout.getHeaderHeight() / 2.0F - buttonSize / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawStringVerticallyCentered(
            HEADER_BUTTON_GLYPH,
            buttonX + buttonSize / 2.0F - Fonts.ICONS_NEW.get(fontSize).stringWidth(HEADER_BUTTON_WIDTH_GLYPH) / 2.0F,
            buttonY + buttonSize / 2.0F - HEADER_BUTTON_Y_SHIFT * scale,
            this.layout.subduedTextColor(alpha)
         );
   }

   private void drawCustomSwatches(sg.ClickGuiLayout.Box box, float paletteY, int alpha) {
      float scale = this.layout.getScale();
      float swatchSize = CUSTOM_SWATCH_SIZE * scale;
      float firstSwatchX = box.x()
         + box.w()
         - CUSTOM_SWATCH_RIGHT_PADDING * scale
         - swatchSize * 2.0F
         - CUSTOM_SWATCH_GAP * scale
         - swatchSize * 2.0F;
      this.drawColorSwatch(
         firstSwatchX,
         paletteY + FIRST_SWATCH_Y_PADDING * scale,
         swatchSize,
         this.themeManager.getCustomColor(0),
         alpha
      );
      this.drawColorSwatch(
         firstSwatchX + swatchSize + SECOND_SWATCH_X_GAP * scale,
         paletteY + SECOND_SWATCH_Y_PADDING * scale,
         swatchSize,
         this.themeManager.getCustomColor(1),
         alpha
      );
   }

   private boolean isCustomPaletteHovered(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      float scale = this.layout.getScale();
      float padding = CUSTOM_HIT_PADDING * scale;
      float paletteHeight = CUSTOM_HIT_HEIGHT * scale;
      float paletteY = box.y()
         + box.h()
         - padding
         - CUSTOM_HIT_RESET_HEIGHT * scale
         - padding
         - paletteHeight;
      return this.layout
         .contains(
            mouseX,
            mouseY,
            box.x() + padding,
            paletteY,
            box.w() - padding * 2.0F,
            paletteHeight
         );
   }

   private float[] rgbToHsv(int color) {
      float red = ColorUtils.red(color) / RGB_RED_SCALE;
      float green = ColorUtils.green(color) / RGB_GREEN_SCALE;
      float blue = ColorUtils.blue(color) / RGB_BLUE_SCALE;
      float maxChannel = Math.max(red, Math.max(green, blue));
      float minChannel = Math.min(red, Math.min(green, blue));
      float chroma = maxChannel - minChannel;
      float hue = 0.0F;
      if (chroma != 0.0F && maxChannel == red) {
         hue = (green - blue) / chroma % HSV_RED_SECTOR_MODULUS / HSV_RED_HUE_DIVISOR;
      }

      if (chroma != 0.0F && maxChannel == green) {
         hue = ((blue - red) / chroma + 2.0F) / HSV_GREEN_HUE_DIVISOR;
      }

      if (chroma != 0.0F && maxChannel == blue) {
         hue = ((red - green) / chroma + HSV_BLUE_SECTOR_OFFSET) / HSV_BLUE_HUE_DIVISOR;
      }

      if (hue < 0.0F) {
         hue++;
      }

      return new float[]{
         hue,
         maxChannel == 0.0F ? 0.0F : chroma / maxChannel,
         maxChannel
      };
   }

   private ThemeManager.Palette paletteAt(sg.ClickGuiLayout.Box box, float mouseX, float mouseY) {
      sg.ThemeEditorPanel.Area area = this.presetArea(box);
      if (!this.layout
         .contains(
            mouseX,
            mouseY,
            area.x(),
            area.y(),
            area.w(),
            area.h()
         )) {
         return null;
      }

      for (int presetIndex = 0; presetIndex < this.themeManager.getPresets().size(); presetIndex++) {
         sg.ThemeEditorPanel.Pos position = this.presetPosition(area, presetIndex);
         if (!(position.y() + area.item() < area.y())
            && !(position.y() > area.y() + area.h())
            && this.layout
               .contains(
                  mouseX,
                  mouseY,
                  position.x(),
                  position.y(),
                  area.itemW(),
                  area.item()
               )) {
            return this.themeManager.getPresets().get(presetIndex);
         }
      }

      return null;
   }

   private void drawTitle(float x, float y, float height, int alpha) {
      float scale = this.layout.getScale();
      float fontSize = this.layout.scaled(TITLE_FONT_SIZE);
      String titleIcon = TITLE_ICON_GLYPH;
      float textX = x + TITLE_X_PADDING * scale;
      float textY = y + height / 2.0F - Fonts.SUS_MEDIUM.get(fontSize).fontSize() / 2.0F;
      Fonts.ICONS_NEW
         .get(fontSize)
         .drawString(titleIcon, textX, textY, this.layout.white(alpha));
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(
            TITLE_LABEL,
            textX
               + Fonts.ICONS_NEW.get(fontSize).stringWidth(titleIcon)
               + TITLE_ICON_GAP * scale,
            textY,
            this.layout.white(alpha)
         );
   }

   private void closeColorPopup() {
      this.editingColorIndex = -1;
      if (this.dragMode != sg.ThemeEditorPanel.Drag.SCROLL) {
         this.dragMode = sg.ThemeEditorPanel.Drag.NONE;
      }
   }

   private boolean isSwatchHovered(
      sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int colorIndex
   ) {
      float[] bounds = this.swatchBounds(box, colorIndex);
      return this.layout
         .contains(
            mouseX,
            mouseY,
            bounds[0],
            bounds[1],
            bounds[2] * 2.0F,
            bounds[2] * 2.0F
         );
   }

   public ThemeEditorPanel(sg.ClickGuiLayout layout) {
      super(layout);
      this.popupAnimation = new Animation(Easing.SINE_IN_OUT, POPUP_DURATION_MILLIS);
      this.selectionAnimations = new HashMap<>();
      this.hoverAnimations = new HashMap<>();
      this.editingColorIndex = -1;
      this.renderedColorIndex = -1;
      this.cachedHue = new float[]{FIRST_HUE_UNINITIALIZED, SECOND_HUE_UNINITIALIZED};
      this.cachedSaturation = new float[]{FIRST_SATURATION_UNINITIALIZED, SECOND_SATURATION_UNINITIALIZED};
      this.cachedBrightness = new float[]{FIRST_BRIGHTNESS_UNINITIALIZED, SECOND_BRIGHTNESS_UNINITIALIZED};
      this.colorPicker = new sg.ThemeColorPicker();
      this.dragMode = sg.ThemeEditorPanel.Drag.NONE;
   }

   @Override
   public boolean mouseScrolled(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, double verticalScroll) {
      sg.ThemeEditorPanel.Area area = this.presetArea(box);
      return this.presetScroll
         .mouseScrolled(
            this.layout,
            mouseX,
            mouseY,
            verticalScroll,
            area.x(),
            area.y(),
            area.w(),
            area.h(),
            this.maxScroll(area)
         );
   }

   private void drawPicker(int alpha) {
      int colorIndex = this.editingColorIndex == -1 ? this.renderedColorIndex : this.editingColorIndex;
      int color = this.themeManager.getCustomColor(colorIndex);
      float[] hsv = this.rgbToHsv(color);
      this.initializeHsvCache(colorIndex, hsv);
      hsv[0] = this.cachedHue[colorIndex];
      hsv[1] = this.cachedSaturation[colorIndex];
      hsv[2] = this.cachedBrightness[colorIndex];
      this.colorPicker.render(this.popupX, this.popupY, color, hsv, alpha, this.layout);
   }

   private void updateDraggedColor(float mouseX, float mouseY) {
      int color = this.themeManager.getCustomColor(this.editingColorIndex);
      float[] hsv = this.rgbToHsv(color);
      this.initializeHsvCache(this.editingColorIndex, hsv);
      hsv[0] = this.cachedHue[this.editingColorIndex];
      hsv[1] = this.cachedSaturation[this.editingColorIndex];
      hsv[2] = this.cachedBrightness[this.editingColorIndex];
      if (this.dragMode == sg.ThemeEditorPanel.Drag.PALITRA) {
         hsv[1] = Mth.clamp((mouseX - this.colorPicker.paletteX(this.popupX)) / this.colorPicker.paletteWidth(), 0.0F, 1.0F);
         hsv[2] = 1.0F
            - Mth.clamp((mouseY - this.colorPicker.paletteY(this.popupY)) / this.colorPicker.paletteHeight(), 0.0F, 1.0F);
         this.cachedSaturation[this.editingColorIndex] = hsv[1];
         this.cachedBrightness[this.editingColorIndex] = hsv[2];
      }

      if (this.dragMode == sg.ThemeEditorPanel.Drag.HUE) {
         hsv[0] = Mth.clamp((mouseX - this.colorPicker.barX(this.popupX)) / this.colorPicker.barWidth(), 0.0F, 1.0F);
         this.cachedHue[this.editingColorIndex] = hsv[0];
      }

      int alpha = ColorUtils.alpha(color);
      if (this.dragMode == sg.ThemeEditorPanel.Drag.ALPHA) {
         alpha = Math.round(
            Mth.clamp((mouseX - this.colorPicker.barX(this.popupX)) / this.colorPicker.barWidth(), 0.0F, 1.0F) * PICKER_ALPHA_SCALE
         );
      }

      this.themeManager
         .setCustomColor(
            this.editingColorIndex, this.hsvToArgb(hsv[0], hsv[1], hsv[2], alpha)
         );
   }

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (button != 0) {
         return false;
      }

      this.colorPicker.setScale(this.layout.getScale());
      if (this.editingColorIndex != -1 && this.beginColorDrag(mouseX, mouseY)) {
         return true;
      }

      if (this.renderedColorIndex != -1 && !this.colorPicker.contains(this.popupX, this.popupY, mouseX, mouseY)) {
         this.closeColorPopup();
         return true;
      }

      if (this.beginScrollbarDrag(box, mouseX, mouseY)) {
         return true;
      }

      if (this.isResetHovered(box, mouseX, mouseY)) {
         this.themeManager.reset();
         this.closeColorPopup();
         return true;
      }

      if (this.isCustomPaletteHovered(box, mouseX, mouseY)) {
         if (this.isSwatchHovered(box, mouseX, mouseY, 0)) {
            this.openColorPopup(box, 0);
         } else if (this.isSwatchHovered(box, mouseX, mouseY, 1)) {
            this.openColorPopup(box, 1);
         } else {
            this.themeManager.select(this.themeManager.getCustomPalette());
            this.closeColorPopup();
         }

         return true;
      } else {
         ThemeManager.Palette palette = this.paletteAt(box, mouseX, mouseY);
         if (palette == null) {
            return false;
         }

         this.themeManager.select(palette);
         this.closeColorPopup();
         return true;
      }
   }

   private boolean beginColorDrag(float mouseX, float mouseY) {
      this.dragMode = switch (this.colorPicker.partAt(this.popupX, this.popupY, mouseX, mouseY)) {
         case PALETTE -> sg.ThemeEditorPanel.Drag.PALITRA;
         case HUE -> sg.ThemeEditorPanel.Drag.HUE;
         case ALPHA -> sg.ThemeEditorPanel.Drag.ALPHA;
         default -> sg.ThemeEditorPanel.Drag.NONE;
      };
      if (this.dragMode == sg.ThemeEditorPanel.Drag.NONE) {
         return false;
      }

      this.updateDraggedColor(mouseX, mouseY);
      return true;
   }

   private void drawPalette(
      ThemeManager.Palette palette,
      float x,
      float y,
      float width,
      float height,
      int alpha,
      boolean custom,
      float hoverProgress
   ) {
      float selectionProgress = this.animatedValue(this.selectionAnimations, palette.name(), this.themeManager.isSelected(palette) ? 1.0F : 0.0F);
      int fillColor = ColorUtils.lerp(this.layout.baseSurface(alpha), this.layout.secondarySurface(alpha), selectionProgress);
      int textColor = ColorUtils.lerp(this.layout.subduedTextColor(alpha), this.layout.white(alpha), selectionProgress);
      int outlineColor = ColorUtils.lerp(this.layout.secondarySurface(alpha), this.layout.panelOutline(alpha), selectionProgress);
      float scale = this.layout.getScale();
      float fontSize = this.layout.scaled(PALETTE_FONT_SIZE);
      float selectionIconWidth = Fonts.ICONS_NEW.get(fontSize).stringWidth(custom ? CUSTOM_WIDTH_ICON : PRESET_WIDTH_ICON);
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         width,
         height,
         PALETTE_FILL_RADIUS * scale,
         fillColor
      );
      if (hoverProgress > PALETTE_HOVER_THRESHOLD) {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            PALETTE_HOVER_RADIUS * scale,
            ColorUtils.argb(255, 255, 255, Math.round(PALETTE_HOVER_ALPHA * hoverProgress))
         );
      }

      sg.ShaderGuiDrawing.RoundedOutline.draw(
         x,
         y,
         width,
         height,
         PALETTE_OUTLINE_RADIUS * scale,
         outlineColor,
         PALETTE_OUTLINE_WIDTH
      );
      if (selectionProgress > SELECTION_ICON_THRESHOLD || custom) {
         Fonts.ICONS_NEW
            .get(fontSize)
            .drawStringVerticallyCentered(
               custom ? CUSTOM_ICON_GLYPH : PRESET_ICON_GLYPH,
               x + PALETTE_ICON_X_PADDING * scale,
               y + height / 2.0F - PALETTE_ICON_Y_SHIFT * scale,
               ColorUtils.withAlpha(
                  textColor,
                  custom ? alpha : Math.round(alpha * selectionProgress)
               )
            );
      }

      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawStringVerticallyCentered(
            palette.name(),
            x
               + PALETTE_LABEL_X_PADDING * scale
               + (
                  custom
                     ? selectionIconWidth + CUSTOM_LABEL_ICON_GAP * scale
                     : (selectionIconWidth + 2.0F * scale) * selectionProgress
               ),
            y + height / 2.0F,
            textColor
         );
      if (!custom) {
         sg.ShaderGuiDrawing.Theme.draw(
            x + width - PREVIEW_RIGHT_INSET * scale,
            y,
            PREVIEW_WIDTH * scale,
            height,
            0.0F,
            0.0F,
            PREVIEW_TOP_RADIUS * scale,
            PREVIEW_BOTTOM_RADIUS * scale,
            palette.colors()
         );
      }
   }

   @Override
   public boolean mouseDragged(float mouseX, float mouseY, int button) {
      if (button != 0 || this.dragMode == sg.ThemeEditorPanel.Drag.NONE || this.currentBox == null) {
         return false;
      }

      if (this.dragMode == sg.ThemeEditorPanel.Drag.SCROLL) {
         sg.ThemeEditorPanel.Area area = this.presetArea(this.currentBox);
         return this.presetScroll
            .mouseDragged(area.y(), area.h(), DRAG_SCROLLBAR_WIDTH, mouseY, this.maxScroll(area));
      }

      if (this.editingColorIndex == -1) {
         return false;
      }

      this.updateDraggedColor(mouseX, mouseY);
      return true;
   }

   private int hsvToArgb(float hue, float saturation, float value, int alpha) {
      float scaledHue = hue * HSV_SECTOR_COUNT;
      int sectorIndex = (int)Math.floor(scaledHue);
      float desaturatedValue = value * (1.0F - saturation);
      float descendingValue = value * (1.0F - (scaledHue - sectorIndex) * saturation);
      float ascendingValue = value
         * (1.0F - (1.0F - scaledHue + sectorIndex) * saturation);

      return switch (sectorIndex % 6) {
         case 0 -> ColorUtils.argb(
            Math.round(value * HSV_ZERO_RED_SCALE),
            Math.round(ascendingValue * HSV_ZERO_GREEN_SCALE),
            Math.round(desaturatedValue * HSV_ZERO_BLUE_SCALE),
            alpha
         );
         case 1 -> ColorUtils.argb(
            Math.round(descendingValue * HSV_ONE_RED_SCALE),
            Math.round(value * HSV_ONE_GREEN_SCALE),
            Math.round(desaturatedValue * HSV_ONE_BLUE_SCALE),
            alpha
         );
         case 2 -> ColorUtils.argb(
            Math.round(desaturatedValue * HSV_TWO_RED_SCALE),
            Math.round(value * HSV_TWO_GREEN_SCALE),
            Math.round(ascendingValue * HSV_TWO_BLUE_SCALE),
            alpha
         );
         case 3 -> ColorUtils.argb(
            Math.round(desaturatedValue * HSV_THREE_RED_SCALE),
            Math.round(descendingValue * HSV_THREE_GREEN_SCALE),
            Math.round(value * HSV_THREE_BLUE_SCALE),
            alpha
         );
         case 4 -> ColorUtils.argb(
            Math.round(ascendingValue * HSV_FOUR_RED_SCALE),
            Math.round(desaturatedValue * HSV_FOUR_GREEN_SCALE),
            Math.round(value * HSV_FOUR_BLUE_SCALE),
            alpha
         );
         default -> ColorUtils.argb(
            Math.round(value * HSV_FIVE_RED_SCALE),
            Math.round(desaturatedValue * HSV_FIVE_GREEN_SCALE),
            Math.round(descendingValue * HSV_FIVE_BLUE_SCALE),
            alpha
         );
      };
   }

   private sg.ThemeEditorPanel.Area presetArea(sg.ClickGuiLayout.Box box) {
      float scale = this.layout.getScale();
      float padding = PRESET_AREA_PADDING * scale;
      float gap = PRESET_AREA_GAP * scale;
      float itemHeight = PRESET_ITEM_HEIGHT * scale;
      float areaY = box.y() + this.layout.getHeaderHeight() + padding;
      float areaBottom = box.y()
         + box.h()
         - padding
         - PRESET_RESET_HEIGHT * scale
         - gap
         - itemHeight
         - gap;
      float scrollbarX = box.x() + box.w() - padding - PRESET_SCROLLBAR_INSET * scale;
      float areaWidth = box.w()
         - padding * 2.0F
         - PRESET_SCROLLBAR_WIDTH * scale
         - gap;
      float itemWidth = (areaWidth - gap) / 2.0F;
      return new sg.ThemeEditorPanel.Area(
         box.x() + padding,
         areaY,
         areaWidth,
         areaBottom - areaY,
         gap,
         itemHeight,
         itemWidth,
         scrollbarX
      );
   }

   private record Area(float x, float y, float w, float h, float gap, float item, float itemW, float barX) {
   }

   private enum Drag {
      NONE,
      PALITRA,
      HUE,
      ALPHA,
      SCROLL;
   }

   private record Pos(float x, float y) {
   }
}
