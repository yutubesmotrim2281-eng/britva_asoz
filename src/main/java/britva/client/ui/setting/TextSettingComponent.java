package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.setting.TextSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.lang.Character.UnicodeBlock;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import sg.ShaderGuiDrawing;

public final class TextSettingComponent extends SettingComponent<TextSetting> {
   private final List<TextSettingComponent.CharAnim> characterAnimations = new ArrayList<>();
   private final List<TextSettingComponent.Ghost> deletedCharacterGhosts = new ArrayList<>();
   private final Animation focusAnimation;
   private final Animation caretAnimation;
   private final Animation selectionAnimation;
   private boolean caretXInitialized;
   private boolean focused;
   private static int focusedInputCount = 0;
   private int cursorPosition;
   private int selectionAnchor;
   private float maxTextWidth;
   private static final float INITIAL_FONT_SIZE = 6.0F;
   private static final float INITIAL_LABEL_GAP = 4.0F;
   private static final float INITIAL_INPUT_HEIGHT = 18.0F;
   private static final long FOCUS_DURATION_MILLIS = 120L;
   private static final long CARET_DURATION_MILLIS = 75L;
   private static final long SELECTION_DURATION_MILLIS = 90L;
   private static final float LAYOUT_FONT_SIZE = 6.0F;
   private static final float LAYOUT_LABEL_GAP = 4.0F;
   private static final float LAYOUT_INPUT_HEIGHT = 18.0F;
   private static final float RENDER_FONT_SIZE = 6.0F;
   private static final float TEXT_HORIZONTAL_PADDING = 6.0F;
   private static final float INPUT_HEIGHT = 18.0F;
   private static final float LABEL_INPUT_GAP = 4.0F;
   private static final float RENDER_ALPHA_SCALE = 255.0F;
   private static final float INPUT_CORNER_RADIUS = 3.0F;
   private static final float INPUT_OUTLINE_RADIUS = 3.0F;
   private static final float INPUT_OUTLINE_THICKNESS = 0.5F;
   private static final float CLICK_HORIZONTAL_PADDING = 6.0F;
   private static final float CLICK_INPUT_HEIGHT = 18.0F;
   private static final float CLICK_LABEL_GAP = 4.0F;
   private static final float CLICK_FONT_SIZE = 6.0F;
   private static final float SELECTION_FILL_ALPHA = 90.0F;
   private static final float SELECTION_FILL_ALPHA_SCALE = 255.0F;
   private static final float SELECTION_OUTLINE_ALPHA = 160.0F;
   private static final float SELECTION_OUTLINE_ALPHA_SCALE = 255.0F;
   private static final float SELECTION_OUTLINE_THICKNESS = 0.5F;
   private static final float CHARACTER_BASE_SCALE = 0.84F;
   private static final float CHARACTER_REVEAL_SCALE = 0.16F;
   private static final long CARET_BLINK_INTERVAL_MILLIS = 520L;
   private static final long CARET_BLINK_PHASES = 2L;
   private static final float DIMMED_CARET_ALPHA = 0.5F;
   private static final float CARET_WIDTH = 0.7F;
   private static final float DELETION_FONT_SIZE = 6.0F;
   private static final float CURSOR_FONT_SIZE = 6.0F;
   private static final float FIT_FONT_SIZE = 6.0F;
   private static final String NUMERIC_DISPLAY_PATTERN = "#,###";
   private static final float GHOST_BASE_SCALE = 0.82F;
   private static final float GHOST_REVEAL_SCALE = 0.18F;
   private static final float GHOST_REMOVE_THRESHOLD = 0.03F;

   private boolean acceptsCharacter(char character) {
      if (this.setting.isNumericOnly()) {
         return Character.isDigit(character);
      }

      if (this.setting.isAllowAllPrintable()) {
         return character >= ' ' && character != 127;
      }

      boolean latinLetter = character >= 'a' && character <= 'z'
         || character >= 'A' && character <= 'Z';
      boolean cyrillicLetter = UnicodeBlock.of(character) == UnicodeBlock.CYRILLIC;
      return latinLetter || cyrillicLetter || Character.isDigit(character) || character == ' ';
   }

   private boolean deleteForward() {
      if (this.hasSelection()) {
         this.deleteSelection();
         return true;
      }

      if (this.cursorPosition >= this.setting.getValue().length()) {
         return true;
      }

      this.deleteRange(this.cursorPosition, this.cursorPosition + 1);
      this.clearSelection();
      return true;
   }

   private void renderText(
      float x, float y, float fontSize, int color, int alphaByte
   ) {
      if (this.setting.isNumericOnly()) {
         Fonts.SIM.get(fontSize).drawString(this.formatDisplayText(this.setting.getValue()), x, y, color);
      } else {
         float characterX = x;
         String text = this.setting.getValue();

         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            TextSettingComponent.CharAnim animation = this.characterAnimations.get(characterIndex);
            animation.revealAnimation.animateTo(1.0F);
            animation.updateX(characterX);
            float revealProgress = animation.revealAnimation.getValue();
            float revealScale = CHARACTER_BASE_SCALE + revealProgress * CHARACTER_REVEAL_SCALE;
            String characterText = String.valueOf(text.charAt(characterIndex));
            this.renderScaledCharacter(
               characterText,
               animation.xAnimation.getValue(),
               y,
               fontSize,
               revealScale,
               ColorUtils.withAlpha(color, Math.round(alphaByte * revealProgress))
            );
            characterX += this.textWidth(characterText, fontSize);
         }

         this.deletedCharacterGhosts.removeIf(ghost -> ghost.fadeAnimation.getValue() <= GHOST_REMOVE_THRESHOLD && ghost.fadeAnimation.isFinished());
         this.deletedCharacterGhosts
            .forEach(
               ghost -> {
                  ghost.fadeAnimation.animateTo(0.0F);
                  float fadeProgress = ghost.fadeAnimation.getValue();
                  float revealScale = GHOST_BASE_SCALE + fadeProgress * GHOST_REVEAL_SCALE;
                  this.renderScaledCharacter(
                     String.valueOf(ghost.character),
                     x + ghost.xOffset,
                     y,
                     fontSize,
                     revealScale,
                     ColorUtils.argb(255, 255, 255, Math.round(alphaByte * fadeProgress))
                  );
               }
            );
      }
   }

   private boolean hasSelection() {
      return this.cursorPosition != this.selectionAnchor;
   }

   private void deleteRange(int start, int end) {
      String text = this.setting.getValue();
      float fontSize = this.scaleValue(DELETION_FONT_SIZE);

      for (int deletedIndex = start; deletedIndex < end; deletedIndex++) {
         this.deletedCharacterGhosts
            .add(
               new TextSettingComponent.Ghost(
                  text.charAt(deletedIndex),
                  this.textWidth(text.substring(0, deletedIndex), fontSize)
               )
            );
      }

      this.setting.setValue(text.substring(0, start) + text.substring(end));

      for (int animationIndex = end - 1; animationIndex >= start; animationIndex--) {
         if (animationIndex < this.characterAnimations.size()) {
            this.characterAnimations.remove(animationIndex);
         }
      }
   }

   private void deleteSelection() {
      int start = this.selectionStart();
      int end = this.selectionEnd();
      this.deleteRange(start, end);
      this.cursorPosition = start;
      this.clearSelection();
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
      float fontSize = this.scaleValue(RENDER_FONT_SIZE);
      float horizontalPadding = this.scaleValue(TEXT_HORIZONTAL_PADDING);
      float labelXOffset = this.scaleValue(2.0F);
      float inputHeight = this.scaleValue(INPUT_HEIGHT);
      float labelGap = this.scaleValue(LABEL_INPUT_GAP);
      float labelHeight = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName());
      float labelY = y;
      float inputX = x;
      float inputY = labelY + labelHeight + labelGap;
      float inputWidth = width;
      float textX = inputX + horizontalPadding;
      float textY = inputY
         + inputHeight / 2.0F
         - Fonts.SIM.get(fontSize).fontSize() / 2.0F;
      this.maxTextWidth = inputWidth - horizontalPadding * 2.0F;
      this.trimToWidth();
      this.syncCharacterAnimations();
      this.focusAnimation.animateTo(this.focused ? 1.0F : 0.0F);
      this.selectionAnimation.animateTo(this.hasSelection() ? 1.0F : 0.0F);
      int alphaByte = Math.round(RENDER_ALPHA_SCALE * alpha);
      int fillColor = this.theme.controlSurface(alphaByte);
      int outlineColor = ColorUtils.lerp(
         this.theme.controlSurface(alphaByte), this.theme.hoverSurface(alphaByte), this.focusAnimation.getValue()
      );
      int labelColor = ColorUtils.argb(255, 255, 255, alphaByte);
      int textColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, alphaByte),
         ColorUtils.argb(
            this.setting.getValue().isEmpty() ? 163 : 255,
            this.setting.getValue().isEmpty() ? 163 : 255,
            this.setting.getValue().isEmpty() ? 163 : 255,
            alphaByte
         ),
         this.focusAnimation.getValue()
      );
      Fonts.SIM
         .get(fontSize)
         .drawString(
            this.setting.getName(),
            inputX + labelXOffset - Fonts.SIM.get(fontSize).firstGlyphOffsetX(this.setting.getName()),
            y,
            labelColor
         );
      sg.ShaderGuiDrawing.Rounded.draw(
         inputX,
         inputY,
         inputWidth,
         inputHeight,
         this.scaleValue(INPUT_CORNER_RADIUS),
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         inputX,
         inputY,
         inputWidth,
         inputHeight,
         this.scaleValue(INPUT_OUTLINE_RADIUS),
         outlineColor,
         this.scaleValue(INPUT_OUTLINE_THICKNESS)
      );
      this.renderSelection(textX, textY, fontSize, alphaByte);
      this.renderText(textX, textY, fontSize, textColor, alphaByte);
      this.renderCaret(textX, textY, fontSize, alphaByte);
   }

   private void trimToWidth() {
      while (!this.fitsText(this.setting.getValue()) && !this.setting.getValue().isEmpty()) {
         int lastIndex = this.setting.getValue().length() - 1;
         this.deleteRange(lastIndex, lastIndex + 1);
         this.cursorPosition = Math.min(this.cursorPosition, this.setting.getValue().length());
         this.selectionAnchor = Math.min(this.selectionAnchor, this.setting.getValue().length());
      }
   }

   private void renderSelection(float x, float y, float fontSize, int alphaByte) {
      if (this.hasSelection()) {
         float scale = this.scale;
         int selectionStart = this.selectionStart();
         int selectionEnd = this.selectionEnd();
         float selectionX = x
            + this.textWidth(this.formatDisplayText(this.setting.getValue().substring(0, selectionStart)), fontSize);
         float selectionWidth = this.textWidth(
            this.formatDisplayText(this.setting.getValue().substring(selectionStart, selectionEnd)), fontSize
         );
         float selectionHeight = Fonts.SIM.get(fontSize).fontSize() + this.scaleValue(2.0F);
         int fillColor = ColorUtils.argb(65, 135, 245, Math.round(SELECTION_FILL_ALPHA * this.selectionAnimation.getValue() * alphaByte / SELECTION_FILL_ALPHA_SCALE));
         int outlineColor = ColorUtils.argb(65, 135, 245, Math.round(SELECTION_OUTLINE_ALPHA * this.selectionAnimation.getValue() * alphaByte / SELECTION_OUTLINE_ALPHA_SCALE));
         sg.ShaderGuiDrawing.Rounded.draw(
            selectionX - scale,
            y - scale,
            selectionWidth + this.scaleValue(2.0F),
            selectionHeight,
            this.scaleValue(1.0F),
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            selectionX - scale,
            y - scale,
            selectionWidth + this.scaleValue(2.0F),
            selectionHeight,
            this.scaleValue(1.0F),
            outlineColor,
            this.scaleValue(SELECTION_OUTLINE_THICKNESS)
         );
      }
   }

   private String formatDisplayText(String text) {
      if (this.setting.isNumericOnly() && !text.isEmpty()) {
         DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
         DecimalFormat format = new DecimalFormat(NUMERIC_DISPLAY_PATTERN, symbols);

         try {
            return format.format(Long.parseLong(text));
         } catch (Throwable formatFailure) {
            return text;
         }
      } else {
         return text;
      }
   }

   private void pasteClipboard() {
      String clipboardText = Minecraft.getInstance().keyboardHandler.getClipboard();
      if (clipboardText != null && !clipboardText.isEmpty()) {
         this.insertText(clipboardText);
      }
   }

   private int selectionStart() {
      return Math.min(this.cursorPosition, this.selectionAnchor);
   }

   public TextSettingComponent(TextSetting setting) {
      super(setting, 0.0F);
      float fontSize = INITIAL_FONT_SIZE;
      float labelGap = INITIAL_LABEL_GAP;
      float inputHeight = INITIAL_INPUT_HEIGHT;
      this.height = Fonts.SIM.get(fontSize).visualHeight(setting.getName()) + labelGap + inputHeight;
      this.focusAnimation = new Animation(Easing.SINE_IN_OUT, FOCUS_DURATION_MILLIS);
      this.caretAnimation = new Animation(Easing.SINE_IN_OUT, CARET_DURATION_MILLIS);
      this.selectionAnimation = new Animation(Easing.SINE_IN_OUT, SELECTION_DURATION_MILLIS);
      this.syncCharacterAnimations();
   }

   private int cursorAtOffset(float offsetX) {
      float fontSize = this.scaleValue(CURSOR_FONT_SIZE);
      float previousWidth = 0.0F;
      String text = this.setting.getValue();
      if (this.setting.isNumericOnly()) {
         for (int prefixLength = 0; prefixLength <= text.length(); prefixLength++) {
            float prefixWidth = this.textWidth(this.formatDisplayText(text.substring(0, prefixLength)), fontSize);
            if (offsetX < (previousWidth + prefixWidth) / 2.0F) {
               return prefixLength;
            }

            previousWidth = prefixWidth;
         }

         return text.length();
      } else {
         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            float characterWidth = this.textWidth(
               String.valueOf(text.charAt(characterIndex)), fontSize
            );
            if (offsetX < previousWidth + characterWidth / 2.0F) {
               return characterIndex;
            }

            previousWidth += characterWidth;
         }

         return text.length();
      }
   }

   private float textWidth(String text, float fontSize) {
      return Fonts.SIM.get(fontSize).stringWidth(text);
   }

   private void setFocused(boolean focused) {
      if (focused != this.focused) {
         this.focused = focused;
         focusedInputCount += focused ? 1 : -1;
         if (focusedInputCount < 0) {
            focusedInputCount = 0;
         }
      }
   }

   @Override
   public boolean charTyped(char character, int modifiers) {
      if (this.focused && this.acceptsCharacter(character)) {
         this.insertText(String.valueOf(character));
         return true;
      } else {
         return false;
      }
   }

   private void clearSelection() {
      this.selectionAnchor = this.cursorPosition;
   }

   private void insertText(String text) {
      if (this.hasSelection()) {
         this.deleteSelection();
      }

      for (char character : text.toCharArray()) {
         if (this.acceptsCharacter(character)) {
            String candidateText = this.setting.getValue().substring(0, this.cursorPosition)
               + character
               + this.setting.getValue().substring(this.cursorPosition);
            if (!this.fitsText(candidateText)) {
               break;
            }

            this.setting.setValue(candidateText);
            this.characterAnimations.add(this.cursorPosition, new TextSettingComponent.CharAnim());
            this.cursorPosition++;
         }
      }

      this.clearSelection();
   }

   public static boolean isAnyInputFocused() {
      return focusedInputCount > 0;
   }

   private boolean moveCursor(boolean right, boolean extendSelection) {
      int previousCursor = this.cursorPosition;
      this.cursorPosition = Math.clamp(this.cursorPosition + (right ? 1 : -1), 0, this.setting.getValue().length());
      if (extendSelection && !this.hasSelection()) {
         this.selectionAnchor = previousCursor;
      }

      if (!extendSelection) {
         this.clearSelection();
      }

      return true;
   }

   private boolean backspace() {
      if (this.hasSelection()) {
         this.deleteSelection();
         return true;
      }

      if (this.cursorPosition <= 0) {
         return true;
      }

      this.deleteRange(this.cursorPosition - 1, this.cursorPosition);
      this.cursorPosition--;
      this.clearSelection();
      return true;
   }

   @Override
   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      if (button != 0) {
         return false;
      } else {
         float horizontalPadding = this.scaleValue(CLICK_HORIZONTAL_PADDING);
         float inputHeight = this.scaleValue(CLICK_INPUT_HEIGHT);
         float labelGap = this.scaleValue(CLICK_LABEL_GAP);
         float fontSize = this.scaleValue(CLICK_FONT_SIZE);
         float labelHeight = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName());
         float labelY = y - Fonts.SIM.get(fontSize).visualTop(this.setting.getName());
         float inputX = x;
         float inputY = labelY + labelHeight + labelGap;
         float inputWidth = width;
         this.maxTextWidth = inputWidth - horizontalPadding * 2.0F;
         if (!this.contains(
            mouseX,
            mouseY,
            inputX,
            inputY,
            inputWidth,
            inputHeight
         )) {
            this.setFocused(false);
            this.clearSelection();
            return false;
         } else {
            this.setFocused(true);
            this.cursorPosition = this.cursorAtOffset(mouseX - inputX - horizontalPadding);
            this.clearSelection();
            return true;
         }
      }
   }

   private void syncCharacterAnimations() {
      String text = this.setting.getValue();

      while (this.characterAnimations.size() < text.length()) {
         this.characterAnimations.add(new TextSettingComponent.CharAnim(true));
      }

      while (this.characterAnimations.size() > text.length()) {
         this.characterAnimations.remove(this.characterAnimations.size() - 1);
      }

      this.cursorPosition = Math.min(this.cursorPosition, text.length());
      this.selectionAnchor = Math.min(this.selectionAnchor, text.length());
   }

   private void copySelection() {
      Minecraft.getInstance().keyboardHandler.setClipboard(this.setting.getValue().substring(this.selectionStart(), this.selectionEnd()));
   }

   @Override
   public void clearInteraction() {
      this.setFocused(false);
      this.clearSelection();
   }

   @Override
   public void updateLayout(float width) {
      float fontSize = this.scaleValue(LAYOUT_FONT_SIZE);
      float labelGap = this.scaleValue(LAYOUT_LABEL_GAP);
      float inputHeight = this.scaleValue(LAYOUT_INPUT_HEIGHT);
      this.height = Fonts.SIM.get(fontSize).visualHeight(this.setting.getName()) + labelGap + inputHeight;
   }

   private void renderCaret(float x, float y, float fontSize, int alphaByte) {
      if (this.focused && !this.hasSelection()) {
         float caretX = x + this.textWidth(this.formatDisplayText(this.setting.getValue().substring(0, this.cursorPosition)), fontSize);
         if (!this.caretXInitialized) {
            this.caretAnimation.snapTo(caretX);
            this.caretXInitialized = true;
         }

         this.caretAnimation.animateTo(caretX);
         long blinkIntervalMillis = CARET_BLINK_INTERVAL_MILLIS;
         float blinkAlpha = System.currentTimeMillis() / blinkIntervalMillis % CARET_BLINK_PHASES == 0L ? 1.0F : DIMMED_CARET_ALPHA;
         int caretColor = ColorUtils.argb(255, 255, 255, Math.round(alphaByte * blinkAlpha * this.focusAnimation.getValue()));
         sg.ShaderGuiDrawing.Rounded.draw(
            this.caretAnimation.getValue() + this.scaleValue(1.0F),
            y - this.scaleValue(1.0F),
            this.scaleValue(CARET_WIDTH),
            Fonts.SIM.get(fontSize).fontSize() + this.scaleValue(2.0F),
            0.0F,
            caretColor
         );
      }
   }

   private int selectionEnd() {
      return Math.max(this.cursorPosition, this.selectionAnchor);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.focused) {
         return false;
      }

      boolean controlDown = (modifiers & 2) != 0;
      boolean shiftDown = (modifiers & 1) != 0;
      if (controlDown && keyCode == 65) {
         this.selectionAnchor = 0;
         this.cursorPosition = this.setting.getValue().length();
         return true;
      }

      if (controlDown && keyCode == 67) {
         if (this.hasSelection()) {
            this.copySelection();
         }

         return true;
      } else if (controlDown && keyCode == 88) {
         if (this.hasSelection()) {
            this.copySelection();
            this.deleteSelection();
         }

         return true;
      } else {
         if (controlDown && keyCode == 86) {
            this.pasteClipboard();
            return true;
         }

         if (keyCode == 259) {
            return this.backspace();
         }

         if (keyCode == 261) {
            return this.deleteForward();
         }

         if (keyCode == 263 || keyCode == 262) {
            return this.moveCursor(keyCode == 262, shiftDown);
         }

         if (keyCode == 268 || keyCode == 269) {
            return this.moveToBoundary(keyCode == 269, shiftDown);
         }

         if (keyCode != 257 && keyCode != 256) {
            return false;
         }

         this.setFocused(false);
         this.clearSelection();
         return true;
      }
   }

   private boolean moveToBoundary(boolean toEnd, boolean extendSelection) {
      int previousCursor = this.cursorPosition;
      this.cursorPosition = toEnd ? this.setting.getValue().length() : 0;
      if (extendSelection && !this.hasSelection()) {
         this.selectionAnchor = previousCursor;
      }

      if (!extendSelection) {
         this.clearSelection();
      }

      return true;
   }

   private void renderScaledCharacter(
      String text,
      float x,
      float y,
      float fontSize,
      float revealScale,
      int color
   ) {
      float centerX = x + this.textWidth(text, fontSize) / 2.0F;
      float centerY = y + Fonts.SIM.get(fontSize).fontSize() / 2.0F;
      GuiTransform.pushScale(centerX, centerY, revealScale);

      try {
         Fonts.SIM.get(fontSize).drawString(text, x, y, color);
      } finally {
         GuiTransform.pop();
      }
   }

   private boolean fitsText(String text) {
      float fontSize = this.scaleValue(FIT_FONT_SIZE);
      return this.textWidth(this.formatDisplayText(text), fontSize) <= this.maxTextWidth;
   }

   private static final class CharAnim {
      private final Animation revealAnimation;
      private final Animation xAnimation;
      private boolean xInitialized;

      private CharAnim(boolean initiallyVisible) {
         int revealDurationMillis = 130;
         int xDurationMillis = 120;
         this.revealAnimation = new Animation(Easing.SINE_OUT, revealDurationMillis);
         this.xAnimation = new Animation(Easing.SINE_OUT, xDurationMillis);
         this.revealAnimation.snapTo(initiallyVisible ? 1.0F : 0.0F);
      }

      private void updateX(float x) {
         if (!this.xInitialized) {
            this.xAnimation.snapTo(x);
            this.xInitialized = true;
         }

         this.xAnimation.animateTo(x);
      }

      private CharAnim() {
         this(false);
      }
   }

   private static final class Ghost {
      private final char character;
      private final float xOffset;
      private final Animation fadeAnimation;

      private Ghost(char character, float xOffset) {
         int fadeDurationMillis = 110;
         this.character = character;
         this.xOffset = xOffset;
         this.fadeAnimation = new Animation(Easing.SINE_IN_OUT, fadeDurationMillis);
         this.fadeAnimation.snapTo(1.0F);
      }
   }
}
