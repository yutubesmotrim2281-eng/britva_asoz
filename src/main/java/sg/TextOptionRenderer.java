package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class TextOptionRenderer extends sg.OptionRenderer<sg.TextOption> {
   private final Animation focusAnimation;
   private final Animation hoverAnimation;
   private final Animation caretAnimation;
   private final Animation selectAllAnimation;
   private final Animation labelHoverAnimation;
   private boolean focused;
   private boolean allSelected;
   private final StringBuilder editBuffer;
   private long focusedAtMillis;
   private static final long FOCUS_DURATION_MS = 200L;
   private static final long HOVER_DURATION_MS = 160L;
   private static final long CARET_DURATION_MS = 500L;
   private static final long SELECTION_DURATION_MS = 150L;
   private static final long LABEL_HOVER_DURATION_MS = 160L;
   private static final float LABEL_ROW_HEIGHT = 10.0F;
   private static final float TRAILING_PADDING = 4.0F;
   private static final float TEXT_ALPHA_SCALE = 255.0F;
   private static final float BACKGROUND_ALPHA_SCALE = 150.0F;
   private static final float HOVER_TEXT_BLEND = 0.5F;
   private static final float LABEL_FONT_SIZE = 6.0F;
   private static final float LABEL_HOVER_BLEND = 0.6F;
   private static final float BACKGROUND_RADIUS = 4.0F;
   private static final float CLEAR_ICON_THRESHOLD = 0.01F;
   private static final String CLEAR_ICON_MEASURE_TEXT = "5";
   private static final String CLEAR_ICON_DRAW_TEXT = "5";
   private static final float CLEAR_ICON_ALPHA_SCALE = 255.0F;
   private static final float SELECTION_THRESHOLD = 0.01F;
   private static final float SELECTION_ALPHA_FACTOR = 0.35F;
   private static final float SELECTION_ALPHA_SCALE = 255.0F;
   private static final float TEXT_LEFT_PADDING = 6.0F;
   private static final float CARET_FOCUS_THRESHOLD = 0.01F;
   private static final long CARET_BLINK_INTERVAL_MS = 500L;
   private static final long CARET_BLINK_PHASES = 2L;
   private static final float CARET_VISIBLE_THRESHOLD = 0.01F;
   private static final float CARET_LEFT_PADDING = 6.0F;
   private static final String CARET_TEXT = "|";
   private static final float CARET_ALPHA_SCALE = 255.0F;
   private static final float INPUT_LABEL_ROW_HEIGHT = 10.0F;
   private static final float INPUT_TRAILING_PADDING = 4.0F;
   private static final float INPUT_ICON_FONT_SIZE = 6.0F;
   private static final String INPUT_CLEAR_ICON_TEXT = "5";

   public boolean charTyped(sg.TextOption option, char character, int modifiers) {
      if (!this.focused) {
         return false;
      }

      if (option.isNumbersOnly() && !Character.isDigit(character)) {
         return false;
      }

      if (this.allSelected) {
         this.editBuffer.setLength(0);
         this.allSelected = false;
      }

      if (this.editBuffer.length() >= 25) {
         return false;
      }

      this.editBuffer.append(character);
      return true;
   }

   private void setClipboard(String text) {
      GLFW.glfwSetClipboardString(Minecraft.getInstance().getWindow().getWindow(), text);
   }

   public void render(
      GuiGraphics graphics,
      sg.TextOption option,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      float labelRowHeight = this.scaleValue(LABEL_ROW_HEIGHT);
      float trailingPadding = this.scaleValue(TRAILING_PADDING);
      float inputHeight = this.getScaledHeight() - labelRowHeight;
      boolean inputHovered = mouseX >= x
         && mouseX <= x + width
         && mouseY >= y + labelRowHeight
         && mouseY <= y + labelRowHeight + inputHeight;
      this.focusAnimation.animateTo(this.focused ? 1.0F : 0.0F);
      this.hoverAnimation.animateTo(inputHovered && !this.focused ? 1.0F : 0.0F);
      this.selectAllAnimation.animateTo(this.allSelected ? 1.0F : 0.0F);
      float focusProgress = this.focusAnimation.getValue();
      float hoverProgress = this.hoverAnimation.getValue();
      float selectAllProgress = this.selectAllAnimation.getValue();
      float alphaSquared = alpha * alpha;
      float alphaCubed = alphaSquared * alpha;
      float alphaFourth = alphaCubed * alpha;
      int textAlpha = Math.round(alphaCubed * TEXT_ALPHA_SCALE);
      int backgroundAlpha = Math.round(alphaCubed * BACKGROUND_ALPHA_SCALE);
      int baseSurfaceColor = this.getTheme() == null
         ? ColorUtils.argb(15, 15, 15, backgroundAlpha)
         : this.getTheme().baseSurface(backgroundAlpha);
      int hoverSurfaceColor = this.getTheme() == null
         ? ColorUtils.argb(16, 16, 16, backgroundAlpha)
         : this.getTheme().hoverSurface(backgroundAlpha);
      int focusSurfaceColor = this.getTheme() == null
         ? ColorUtils.argb(18, 18, 18, backgroundAlpha)
         : this.getTheme().highlightSurface(backgroundAlpha);
      int subduedTextColor = this.getTheme() == null
         ? ColorUtils.argb(163, 163, 163, textAlpha)
         : this.getTheme().subduedTextColor(textAlpha);
      int whiteColor = this.getTheme() == null
         ? ColorUtils.argb(255, 255, 255, textAlpha)
         : this.getTheme().white(textAlpha);
      int fillColor = ColorUtils.lerp(
         ColorUtils.lerp(baseSurfaceColor, hoverSurfaceColor, hoverProgress),
         focusSurfaceColor,
         focusProgress
      );
      int baseTextColor = ColorUtils.lerp(
         subduedTextColor, whiteColor, Math.max(focusProgress, hoverProgress * HOVER_TEXT_BLEND)
      );
      float fontSize = this.scaleValue(LABEL_FONT_SIZE);
      float labelX = x + 1.0F;
      float labelY = y + 1.0F;
      float labelWidth = Fonts.SUS_MEDIUM.get(fontSize).stringWidth(option.getName());
      float labelHeight = Fonts.SUS_MEDIUM.get(fontSize).fontSize();
      boolean labelHovered = mouseX >= labelX
         && mouseX <= labelX + labelWidth
         && mouseY >= labelY
         && mouseY <= labelY + labelHeight;
      this.labelHoverAnimation.animateTo(labelHovered ? 1.0F : 0.0F);
      if (this.getOverlay() != null) {
         this.getOverlay()
            .trackLabelHover(
               option,
               labelX,
               labelY,
               labelWidth,
               labelHeight,
               mouseX,
               mouseY
            );
      }

      float labelHoverProgress = this.labelHoverAnimation.getValue();
      int labelColor = ColorUtils.lerp(baseTextColor, whiteColor, labelHoverProgress * LABEL_HOVER_BLEND);
      Fonts.SUS_MEDIUM
         .get(fontSize)
         .drawString(option.getName(), labelX, labelY, labelColor);
      if (this.getOverlay() != null) {
         this.getOverlay()
            .renderBindLabel(
               option,
               Fonts.SUS_MEDIUM,
               fontSize,
               option.getName(),
               labelX,
               labelY,
               ColorUtils.alpha(labelColor)
            );
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y + labelRowHeight,
         width,
         inputHeight,
         this.scaleValue(BACKGROUND_RADIUS),
         fillColor
      );
      if (focusProgress > CLEAR_ICON_THRESHOLD) {
         float clearIconWidth = Fonts.ICONS.get(fontSize).stringWidth(CLEAR_ICON_MEASURE_TEXT);
         float clearIconX = x + width - clearIconWidth - trailingPadding;
         float clearIconY = y
            + labelRowHeight
            + inputHeight / 2.0F
            - Fonts.ICONS.get(fontSize).fontSize() / 2.0F;
         Fonts.ICONS
            .get(fontSize)
            .drawString(
               CLEAR_ICON_DRAW_TEXT,
               clearIconX,
               clearIconY,
               ColorUtils.argb(163, 163, 163, Math.round(focusProgress * alphaCubed * CLEAR_ICON_ALPHA_SCALE))
            );
      }

      float textY = y
         + labelRowHeight
         + inputHeight / 2.0F
         - Fonts.SUS_REGULAR.get(fontSize).fontSize() / 2.0F
         - this.scaleValue(1.0F);
      String displayText = this.focused ? this.editBuffer.toString() : option.getValue();
      int valueColor = ColorUtils.lerp(subduedTextColor, whiteColor, focusProgress);
      if (selectAllProgress > SELECTION_THRESHOLD && this.focused && !displayText.isEmpty()) {
         float selectionWidth = Fonts.SUS_REGULAR.get(fontSize).stringWidth(displayText)
            + this.scaleValue(2.0F);
         float selectionHeight = Fonts.SUS_REGULAR.get(fontSize).fontSize() + this.scaleValue(2.0F);
         float selectionX = x + trailingPadding + this.scaleValue(1.0F);
         sg.ShaderGuiDrawing.Rounded.draw(
            selectionX,
            textY,
            selectionWidth,
            selectionHeight,
            this.scaleValue(2.0F),
            ColorUtils.argb(66, 135, 245, Math.round(selectAllProgress * focusProgress * SELECTION_ALPHA_FACTOR * SELECTION_ALPHA_SCALE))
         );
      }

      Fonts.SUS_REGULAR
         .get(fontSize)
         .drawString(displayText, x + this.scaleValue(TEXT_LEFT_PADDING), textY, valueColor);
      if (focusProgress > CARET_FOCUS_THRESHOLD && !this.allSelected) {
         this.caretAnimation.animateTo((System.currentTimeMillis() - this.focusedAtMillis) / CARET_BLINK_INTERVAL_MS % CARET_BLINK_PHASES == 0L ? 1.0F : 0.0F);
         float caretProgress = this.caretAnimation.getValue();
         if (caretProgress > CARET_VISIBLE_THRESHOLD) {
            float caretX = x
               + this.scaleValue(CARET_LEFT_PADDING)
               + Fonts.SUS_REGULAR.get(fontSize).stringWidth(displayText);
            Fonts.SUS_REGULAR
               .get(fontSize)
               .drawString(
                  CARET_TEXT,
                  caretX,
                  textY,
                  ColorUtils.argb(255, 255, 255, Math.round(caretProgress * focusProgress * alphaCubed * CARET_ALPHA_SCALE))
               );
         }
      }
   }

   public boolean keyPressed(sg.TextOption option, int key, int scanCode, int modifiers) {
      if (!this.focused) {
         return false;
      }

      boolean controlDown = (modifiers & 2) != 0;
      if (controlDown) {
         if (key == 65) {
            this.allSelected = !this.editBuffer.isEmpty();
            return true;
         }

         if (key == 67) {
            if (this.allSelected && !this.editBuffer.isEmpty()) {
               this.setClipboard(this.editBuffer.toString());
            }

            return true;
         }

         if (key == 88) {
            if (this.allSelected && !this.editBuffer.isEmpty()) {
               this.setClipboard(this.editBuffer.toString());
               this.editBuffer.setLength(0);
               this.allSelected = false;
            }

            return true;
         }

         if (key == 86) {
            String clipboard = this.getClipboard();
            if (!clipboard.isEmpty()) {
               if (this.allSelected) {
                  this.editBuffer.setLength(0);
                  this.allSelected = false;
               }

               for (char character : clipboard.toCharArray()) {
                  if (!option.isNumbersOnly() || Character.isDigit(character)) {
                     if (this.editBuffer.length() >= 25) {
                        break;
                     }

                     this.editBuffer.append(character);
                  }
               }
            }

            return true;
         }
      }

      if (key == 259) {
         if (this.allSelected) {
            this.editBuffer.setLength(0);
            this.allSelected = false;
         } else if (!this.editBuffer.isEmpty()) {
            this.editBuffer.deleteCharAt(this.editBuffer.length() - 1);
         }

         return true;
      } else {
         if (key != 257 && key != 256) {
            return false;
         }

         this.commit(option);
         return true;
      }
   }

   public TextOptionRenderer() {
      this.focusAnimation = new Animation(Easing.SINE_IN_OUT, FOCUS_DURATION_MS);
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, HOVER_DURATION_MS);
      this.caretAnimation = new Animation(Easing.SINE_IN_OUT, CARET_DURATION_MS);
      this.selectAllAnimation = new Animation(Easing.SINE_IN_OUT, SELECTION_DURATION_MS);
      this.labelHoverAnimation = new Animation(Easing.SINE_IN_OUT, LABEL_HOVER_DURATION_MS);
      this.focused = false;
      this.allSelected = false;
      this.editBuffer = new StringBuilder();
      this.focusedAtMillis = 0L;
      this.withHeight(28);
   }

   private void commit(sg.TextOption option) {
      option.setValue(this.editBuffer.toString());
      this.focused = false;
      this.allSelected = false;
      this.editBuffer.setLength(0);
   }

   public boolean mouseClicked(
      sg.TextOption option,
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      float labelRowHeight = this.scaleValue(INPUT_LABEL_ROW_HEIGHT);
      float trailingPadding = this.scaleValue(INPUT_TRAILING_PADDING);
      float inputHeight = this.getScaledHeight() - labelRowHeight;
      float inputY = y + labelRowHeight;
      if (button != 0) {
         return false;
      }

      if (this.focused) {
         float clearIconWidth = Fonts.ICONS.get(this.scaleValue(INPUT_ICON_FONT_SIZE)).stringWidth(INPUT_CLEAR_ICON_TEXT);
         float clearIconX = x + width - clearIconWidth - trailingPadding;
         if (mouseX >= clearIconX
            && mouseX <= clearIconX + clearIconWidth
            && mouseY >= inputY
            && mouseY <= inputY + inputHeight) {
            option.setValue("");
            this.editBuffer.setLength(0);
            this.allSelected = false;
            return true;
         }
      }

      boolean inputClicked = mouseX >= x
         && mouseX <= x + width
         && mouseY >= inputY
         && mouseY <= inputY + inputHeight;
      if (inputClicked && !this.focused) {
         this.focused = true;
         this.focusedAtMillis = System.currentTimeMillis();
         this.allSelected = false;
         this.editBuffer.setLength(0);
         this.editBuffer.append(option.getValue());
         return true;
      } else if (!inputClicked && this.focused) {
         this.commit(option);
         return true;
      } else if (inputClicked) {
         this.allSelected = false;
         return true;
      } else {
         return false;
      }
   }

   @Generated
   public boolean isFocused() {
      return this.focused;
   }

   private String getClipboard() {
      String clipboard = GLFW.glfwGetClipboardString(Minecraft.getInstance().getWindow().getWindow());
      return clipboard != null ? clipboard : "";
   }
}
