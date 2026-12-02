package sg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class UiEditBox extends EditBox {
   private final sg.UiIcon icon;
   private String placeholder = "";
   private float textSize;
   private final sg.UiMotion.Spring focusSpring;
   private float blinkTicks;
   private boolean backgroundless;
   private static final float DEFAULT_TEXT_SIZE = 11.0F;
   private static final float CLICK_TEXT_INSET = 14.0F;
   private static final float CLICK_ICON_GAP = 8.0F;
   private static final float BACKGROUND_RADIUS = 9.0F;
   private static final float UNFOCUSED_SOFTNESS = 0.12F;
   private static final float FOCUSED_SOFTNESS = 0.072000004F;
   private static final int BACKGROUND_COLOR = 318767103;
   private static final int FOCUS_BACKGROUND_COLOR = -8210689;
   private static final float FOCUS_BACKGROUND_OPACITY = 0.7F;
   private static final float RENDER_TEXT_INSET = 14.0F;
   private static final int ICON_COLOR = -6116424;
   private static final int FOCUSED_ICON_COLOR = -3551014;
   private static final float RENDER_ICON_GAP = 8.0F;
   private static final float BACKGROUNDLESS_PLACEHOLDER_INSET = 4.0F;
   private static final int BACKGROUNDLESS_PLACEHOLDER_COLOR = -3551014;
   private static final int PLACEHOLDER_COLOR = -6116424;
   private static final float SELECTION_TOP_INSET = 1.5F;
   private static final float SELECTION_HEIGHT_PADDING = 4.0F;
   private static final int SELECTION_COLOR = -8210689;
   private static final float SELECTION_OPACITY = 0.35F;
   private static final int TEXT_COLOR = -788742;
   private static final float CARET_BLINK_TICKS = 12.0F;
   private static final float CARET_HEIGHT_PADDING = 3.0F;
   private static final int CARET_COLOR = -788742;

   public sg.UiEditBox placeholder(String placeholder) {
      this.placeholder = placeholder;
      return this;
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      float frameDelta = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks();
      this.blinkTicks += frameDelta;
      float focusProgress = Mth.clamp(this.focusSpring.update(this.isFocused() ? 1.0F : 0.0F), 0.0F, 1.0F);
      float scale = sg.UiRenderer.resolutionScale();
      sg.CornerRadii radii = sg.CornerRadii.all(Math.min(BACKGROUND_RADIUS * scale, this.height / 2.0F));
      if (!this.backgroundless) {
         sg.UiRenderer.drawPanel(
            this.getX(),
            this.getY(),
            this.width,
            this.height,
            radii,
            1.0F,
            Mth.lerp(focusProgress, UNFOCUSED_SOFTNESS, FOCUSED_SOFTNESS),
            sg.UiStyleMath.lerpColor(BACKGROUND_COLOR, sg.UiStyleMath.scaleAlpha(FOCUS_BACKGROUND_COLOR, FOCUS_BACKGROUND_OPACITY), focusProgress)
         );
      }

      float textX = this.getX() + (this.backgroundless ? 0.0F : RENDER_TEXT_INSET * scale);
      float textY = this.getY() + (this.height - this.textSize) / 2.0F;
      if (this.icon != null) {
         this.icon
            .drawGlyph(
               textX,
               textY - 1.0F * scale,
               this.textSize,
               sg.UiStyleMath.lerpColor(ICON_COLOR, FOCUSED_ICON_COLOR, focusProgress)
            );
         textX += this.textSize + RENDER_ICON_GAP * scale;
      }

      String text = this.getValue();
      if (text.isEmpty() && (!this.isFocused() || this.backgroundless)) {
         sg.UiRenderer.drawText(
            this.placeholder,
            textX + (this.backgroundless ? BACKGROUNDLESS_PLACEHOLDER_INSET * scale : 0.0F),
            textY,
            this.textSize,
            this.backgroundless ? BACKGROUNDLESS_PLACEHOLDER_COLOR : PLACEHOLDER_COLOR
         );
         if (!this.isFocused()) {
            return;
         }
      }

      int cursorPosition = Math.min(this.getCursorPosition(), text.length());
      int highlightPosition = Math.min(this.getHighlightPos(), text.length());
      if (this.isFocused() && cursorPosition != highlightPosition) {
         int selectionStart = Math.min(cursorPosition, highlightPosition);
         int selectionEnd = Math.max(cursorPosition, highlightPosition);
         float selectionLeft = textX
            + sg.UiRenderer.textWidth(text.substring(0, selectionStart), this.textSize);
         float selectionRight = textX
            + sg.UiRenderer.textWidth(text.substring(0, selectionEnd), this.textSize);
         sg.UiRenderer.drawRoundedRect(
            selectionLeft,
            textY - SELECTION_TOP_INSET * scale,
            selectionRight - selectionLeft,
            this.textSize + SELECTION_HEIGHT_PADDING * scale,
            sg.CornerRadii.all(2.0F * scale),
            sg.UiStyleMath.scaleAlpha(SELECTION_COLOR, SELECTION_OPACITY)
         );
      }

      sg.UiRenderer.drawText(text, textX, textY, this.textSize, TEXT_COLOR);
      if (this.isFocused() && (int)(this.blinkTicks / CARET_BLINK_TICKS) % 2 == 0) {
         float caretX = textX
            + sg.UiRenderer.textWidth(text.substring(0, Math.min(this.getCursorPosition(), text.length())), this.textSize);
         sg.UiRenderer.drawRoundedRect(
            caretX,
            textY - 1.0F * scale,
            Math.max(1.0F, scale),
            this.textSize + CARET_HEIGHT_PADDING * scale,
            sg.CornerRadii.zero(),
            CARET_COLOR
         );
      }
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      float scale = sg.UiRenderer.resolutionScale();
      float textX = this.getX()
         + (this.backgroundless ? 0.0F : CLICK_TEXT_INSET * scale)
         + (this.icon != null ? this.textSize + CLICK_ICON_GAP * scale : 0.0F);
      String text = this.getValue();
      float accumulatedWidth = 0.0F;

      int charIndex;
      for (charIndex = 0; charIndex < text.length(); charIndex++) {
         float charWidth = sg.UiRenderer.textWidth(
            text.substring(charIndex, charIndex + 1), this.textSize
         );
         if (accumulatedWidth + charWidth / 2.0F > (float)mouseX - textX) {
            break;
         }

         accumulatedWidth += charWidth;
      }

      this.moveCursorTo(charIndex, Screen.hasShiftDown());
   }

   public sg.UiEditBox textSize(float textSize) {
      this.textSize = textSize;
      return this;
   }

   public UiEditBox(
      int x,
      int y,
      int width,
      int height,
      Component message,
      sg.UiIcon icon
   ) {
      super(
         Minecraft.getInstance().font, x, y, width, height, message
      );
      this.textSize = DEFAULT_TEXT_SIZE;
      this.focusSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
      this.icon = icon;
      this.setBordered(false);
      this.setMaxLength(16);
   }

   public sg.UiEditBox backgroundless() {
      this.backgroundless = true;
      return this;
   }
}
