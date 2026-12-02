package sg;

import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.lang.Character.UnicodeBlock;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class SearchTextPanel extends sg.ClickGuiPanel {
   private final List<sg.SearchTextPanel.CharacterAnimation> characters = new ArrayList<>();
   private final List<sg.SearchTextPanel.RemovedCharacter> removedCharacters = new ArrayList<>();
   private final Animation focusAnimation;
   private final Animation cursorAnimation;
   private final Animation selectionAnimation;
   private String text;
   private String placeholder;
   private boolean focused;
   private boolean cursorInitialized;
   private int cursor;
   private int selectionAnchor;
   private float maxTextWidth;
   private static final long FOCUS_DURATION = 120L;
   private static final long CURSOR_DURATION = 75L;
   private static final long SELECTION_DURATION = 90L;
   private static final String SEARCH_PLACEHOLDER = "CTRL + F for Search";
   private static final float HORIZONTAL_PADDING = 7.0F;
   private static final float SEARCH_ICON_SIZE = 6.0F;
   private static final float FONT_SIZE = 6.0F;
   private static final String SEARCH_ICON_MEASURE = "g";
   private static final float ICON_TEXT_GAP = 7.0F;
   private static final float MAX_ALPHA = 255.0F;
   private static final float UNFOCUSED_SCALE = 0.96F;
   private static final float FOCUS_SCALE_DELTA = 0.04F;
   private static final float BLUR_RADIUS = 8.0F;
   private static final float BACKGROUND_RADIUS = 8.0F;
   private static final float OUTLINE_RADIUS = 8.0F;
   private static final float OUTLINE_THICKNESS = 0.5F;
   private static final String SEARCH_ICON = "g";
   private static final float ICON_OFFSET_Y = 0.5F;
   private static final float CLICK_PADDING = 7.0F;
   private static final float CLICK_ICON_SIZE = 6.0F;
   private static final String CLICK_SEARCH_ICON = "g";
   private static final float CLICK_ICON_GAP = 7.0F;
   private static final float SELECTION_FILL_ALPHA = 90.0F;
   private static final float SELECTION_FILL_ALPHA_DIVISOR = 255.0F;
   private static final float SELECTION_OUTLINE_ALPHA = 160.0F;
   private static final float SELECTION_OUTLINE_ALPHA_DIVISOR = 255.0F;
   private static final float UNUSED_OUTLINE_THICKNESS = 0.5F;
   private static final float CHARACTER_START_SCALE = 0.84F;
   private static final float CHARACTER_SCALE_DELTA = 0.16F;
   private static final long CURSOR_BLINK_PERIOD = 520L;
   private static final long CURSOR_BLINK_STATES = 2L;
   private static final float CURSOR_DIM_ALPHA = 0.5F;
   private static final float CURSOR_WIDTH = 0.7F;
   private static final float REMOVED_CHARACTER_FONT_SIZE = 6.0F;
   private static final float CURSOR_HIT_FONT_SIZE = 6.0F;
   private static final float WIDTH_CHECK_FONT_SIZE = 6.0F;
   private static final float REMOVED_CHARACTER_END_SCALE = 0.82F;
   private static final float REMOVED_CHARACTER_SCALE_DELTA = 0.18F;
   private static final float REMOVED_CHARACTER_THRESHOLD = 0.03F;

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (button != 0) {
         return false;
      } else {
         float scale = this.layout.getScale();
         float padding = CLICK_PADDING * scale;
         float textX = box.x()
            + padding
            + Fonts.ICONS_NEW.get(CLICK_ICON_SIZE * scale).stringWidth(CLICK_SEARCH_ICON)
            + CLICK_ICON_GAP * scale;
         this.maxTextWidth = box.x() + box.w() - padding - textX;
         if (!this.layout
            .contains(
               mouseX,
               mouseY,
               box.x(),
               box.y(),
               box.w(),
               box.h()
            )) {
            this.focused = false;
            this.clearSelection();
            return false;
         } else {
            this.focused = true;
            this.cursor = this.findCursorIndex(mouseX - textX);
            this.clearSelection();
            return true;
         }
      }
   }

   private boolean moveCursorToEnd(boolean end, boolean select) {
      int previousCursor = this.cursor;
      this.cursor = end ? this.text.length() : 0;
      if (select && !this.hasSelection()) {
         this.selectionAnchor = previousCursor;
      }

      if (!select) {
         this.clearSelection();
      }

      return true;
   }

   private boolean fitsWidth(String candidate) {
      return this.measureText(candidate, WIDTH_CHECK_FONT_SIZE * this.layout.getScale()) <= this.maxTextWidth;
   }

   public boolean keyPressed(int key, int modifiers) {
      boolean controlDown = (modifiers & 2) != 0;
      boolean shiftDown = (modifiers & 1) != 0;
      if (controlDown && key == 70) {
         this.focused = true;
         this.cursor = this.text.length();
         this.clearSelection();
         return true;
      }

      if (!this.focused) {
         return false;
      }

      if (controlDown && key == 65) {
         this.selectionAnchor = 0;
         this.cursor = this.text.length();
         return true;
      }

      if (controlDown && key == 67) {
         if (this.hasSelection()) {
            this.copySelection();
         }

         return true;
      } else if (controlDown && key == 88) {
         if (this.hasSelection()) {
            this.copySelection();
            this.deleteSelection();
         }

         return true;
      } else {
         if (controlDown && key == 86) {
            this.paste();
            return true;
         }

         if (key == 259) {
            return this.backspace();
         }

         if (key == 261) {
            return this.deleteForward();
         }

         if (key == 263 || key == 262) {
            return this.moveCursor(key == 262, shiftDown);
         }

         if (key == 268 || key == 269) {
            return this.moveCursorToEnd(key == 269, shiftDown);
         }

         if (key != 257 && key != 256) {
            return false;
         }

         this.focused = false;
         this.clearSelection();
         return true;
      }
   }

   private void renderCursor(float x, float y, float fontSize, int alpha) {
      if (this.focused && !this.hasSelection()) {
         float scale = this.layout.getScale();
         float targetCursorX = x + this.measureText(this.text.substring(0, this.cursor), fontSize);
         if (!this.cursorInitialized) {
            this.cursorAnimation.snapTo(targetCursorX);
            this.cursorInitialized = true;
         }

         this.cursorAnimation.animateTo(targetCursorX);
         long blinkPeriodMillis = CURSOR_BLINK_PERIOD;
         float blinkAlpha = System.currentTimeMillis() / blinkPeriodMillis % CURSOR_BLINK_STATES == 0L ? 1.0F : CURSOR_DIM_ALPHA;
         sg.ShaderGuiDrawing.Rounded.draw(
            this.cursorAnimation.getValue() + scale,
            y - scale,
            CURSOR_WIDTH * scale,
            Fonts.SIM.get(fontSize).fontSize() + 2.0F * scale,
            0.0F,
            ColorUtils.argb(255, 255, 255, Math.round(alpha * blinkAlpha * this.focusAnimation.getValue()))
         );
      }
   }

   private int getSelectionEnd() {
      return Math.max(this.cursor, this.selectionAnchor);
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      float scale = this.layout.getScale();
      float padding = HORIZONTAL_PADDING * scale;
      float iconSize = SEARCH_ICON_SIZE * scale;
      float fontSize = FONT_SIZE * scale;
      float textX = box.x()
         + padding
         + Fonts.ICONS_NEW.get(iconSize).stringWidth(SEARCH_ICON_MEASURE)
         + ICON_TEXT_GAP * scale;
      float textY = box.y()
         + box.h() / 2.0F
         - Fonts.SIM.get(fontSize).fontSize() / 2.0F;
      this.maxTextWidth = box.x() + box.w() - padding - textX;
      this.trimToWidth();
      this.syncCharacterAnimations();
      this.focusAnimation.animateTo(this.focused ? 1.0F : 0.0F);
      this.selectionAnimation.animateTo(this.hasSelection() ? 1.0F : 0.0F);
      int panelAlpha = Math.round(MAX_ALPHA * alpha);
      int fillColor = ColorUtils.lerp(this.layout.panelFill(panelAlpha), this.layout.panelFill(panelAlpha), this.focusAnimation.getValue());
      int outlineColor = ColorUtils.lerp(
         this.layout.panelOutline(panelAlpha), this.layout.getTheme().hoverSurface(panelAlpha), this.focusAnimation.getValue()
      );
      int iconColor = ColorUtils.lerp(
         ColorUtils.argb(120, 120, 120, panelAlpha), this.layout.white(panelAlpha), this.focusAnimation.getValue()
      );
      int textColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, panelAlpha), ColorUtils.argb(255, 255, 255, panelAlpha), this.focusAnimation.getValue()
      );
      GuiTransform.pushScale(box.cx(), box.cy(), UNFOCUSED_SCALE + this.focusAnimation.getValue() * FOCUS_SCALE_DELTA);

      try {
         this.layout
            .getTheme()
            .drawMaterialPanel(
               box.x(),
               box.y(),
               box.w(),
               box.h(),
               BLUR_RADIUS * scale,
               alpha
            );
         sg.ShaderGuiDrawing.Rounded.draw(
            box.x(),
            box.y(),
            box.w(),
            box.h(),
            BACKGROUND_RADIUS * scale,
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            box.x(),
            box.y(),
            box.w(),
            box.h(),
            OUTLINE_RADIUS * scale,
            outlineColor,
            OUTLINE_THICKNESS * scale
         );
         Fonts.ICONS_NEW
            .get(iconSize)
            .drawStringVerticallyCentered(
               SEARCH_ICON,
               box.x() + padding + 2.0F * scale,
               box.cy() - ICON_OFFSET_Y * scale,
               iconColor
            );
         this.renderSelection(textX, textY, fontSize, panelAlpha);
         if (this.isEmpty() && !this.focused) {
            Fonts.SIM
               .get(fontSize)
               .drawStringVerticallyCentered(this.placeholder, textX, box.cy(), ColorUtils.argb(130, 130, 130, panelAlpha));
         } else {
            this.renderCharacters(
               textX, textY, fontSize, textColor, panelAlpha
            );
         }

         this.renderCursor(textX, textY, fontSize, panelAlpha);
      } finally {
         GuiTransform.pop();
      }
   }

   public void reset() {
      this.text = "";
      this.focused = false;
      this.cursor = this.selectionAnchor = 0;
      this.characters.clear();
      this.removedCharacters.clear();
      this.cursorInitialized = false;
      this.selectionAnimation.snapTo(0.0F);
      this.focusAnimation.snapTo(0.0F);
   }

   public String getSearchQuery() {
      return this.text.trim().toLowerCase();
   }

   public boolean isEmpty() {
      return this.text.isEmpty();
   }

   private void paste() {
      String clipboardText = Minecraft.getInstance().keyboardHandler.getClipboard();
      if (!clipboardText.isEmpty()) {
         this.insertText(clipboardText);
      }
   }

   private void copySelection() {
      Minecraft.getInstance().keyboardHandler.setClipboard(this.text.substring(this.getSelectionStart(), this.getSelectionEnd()));
   }

   private void clearSelection() {
      this.selectionAnchor = this.cursor;
   }

   private boolean backspace() {
      if (this.hasSelection()) {
         this.deleteSelection();
         return true;
      }

      if (this.cursor <= 0) {
         return true;
      }

      this.removeRange(this.cursor - 1, this.cursor);
      this.cursor--;
      this.clearSelection();
      return true;
   }

   private boolean hasSelection() {
      return this.cursor != this.selectionAnchor;
   }

   @Generated
   public boolean isFocused() {
      return this.focused;
   }

   private void deleteSelection() {
      int selectionStart = this.getSelectionStart();
      int selectionEnd = this.getSelectionEnd();
      this.removeRange(selectionStart, selectionEnd);
      this.cursor = selectionStart;
      this.clearSelection();
   }

   private void trimToWidth() {
      while (!this.fitsWidth(this.text) && !this.text.isEmpty()) {
         int lastCharacterIndex = this.text.length() - 1;
         this.removeRange(lastCharacterIndex, lastCharacterIndex + 1);
         this.cursor = Math.min(this.cursor, this.text.length());
         this.selectionAnchor = Math.min(this.selectionAnchor, this.text.length());
      }
   }

   private void insertText(String insertedText) {
      if (this.hasSelection()) {
         this.deleteSelection();
      }

      for (char character : insertedText.toCharArray()) {
         if (this.isAllowedCharacter(character)) {
            String candidateText = this.text.substring(0, this.cursor) + character + this.text.substring(this.cursor);
            if (!this.fitsWidth(candidateText)) {
               break;
            }

            this.text = candidateText;
            this.characters.add(this.cursor, new sg.SearchTextPanel.CharacterAnimation());
            this.cursor++;
         }
      }

      this.clearSelection();
   }

   private float measureText(String text, float fontSize) {
      return Fonts.SIM.get(fontSize).stringWidth(text);
   }

   private boolean isAllowedCharacter(char character) {
      boolean latinLetter = character >= 'a' && character <= 'z'
         || character >= 'A' && character <= 'Z';
      boolean cyrillicCharacter = UnicodeBlock.of(character) == UnicodeBlock.CYRILLIC;
      return latinLetter || cyrillicCharacter || Character.isDigit(character) || character == ' ';
   }

   private void renderSelection(float x, float y, float fontSize, int alpha) {
      if (this.hasSelection()) {
         float scale = this.layout.getScale();
         int selectionStart = this.getSelectionStart();
         int selectionEnd = this.getSelectionEnd();
         float selectionX = x + this.measureText(this.text.substring(0, selectionStart), fontSize);
         float selectionWidth = this.measureText(this.text.substring(selectionStart, selectionEnd), fontSize);
         float selectionHeight = Fonts.SIM.get(fontSize).fontSize() + 2.0F * scale;
         int fillColor = ColorUtils.argb(65, 135, 245, Math.round(SELECTION_FILL_ALPHA * this.selectionAnimation.getValue() * alpha / SELECTION_FILL_ALPHA_DIVISOR));
         int outlineColor = ColorUtils.argb(65, 135, 245, Math.round(SELECTION_OUTLINE_ALPHA * this.selectionAnimation.getValue() * alpha / SELECTION_OUTLINE_ALPHA_DIVISOR));
         sg.ShaderGuiDrawing.Rounded.draw(
            selectionX - scale,
            y - scale,
            selectionWidth + 2.0F * scale,
            selectionHeight,
            1.0F * scale,
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            selectionX - scale,
            y - scale,
            selectionWidth + 2.0F * scale,
            selectionHeight,
            1.0F * scale,
            outlineColor,
            UNUSED_OUTLINE_THICKNESS * scale
         );
      }
   }

   public SearchTextPanel(sg.ClickGuiLayout layout) {
      super(layout);
      this.focusAnimation = new Animation(Easing.SINE_IN_OUT, FOCUS_DURATION);
      this.cursorAnimation = new Animation(Easing.SINE_IN_OUT, CURSOR_DURATION);
      this.selectionAnimation = new Animation(Easing.SINE_IN_OUT, SELECTION_DURATION);
      this.text = "";
      this.placeholder = SEARCH_PLACEHOLDER;
   }

   private void renderCharacters(
      float x, float y, float fontSize, int color, int alpha
   ) {
      float characterX = x;

      for (int characterIndex = 0; characterIndex < this.text.length(); characterIndex++) {
         sg.SearchTextPanel.CharacterAnimation characterAnimation = this.characters.get(characterIndex);
         characterAnimation.animation.animateTo(1.0F);
         float visibility = characterAnimation.animation.getValue();
         String characterText = String.valueOf(this.text.charAt(characterIndex));
         this.renderScaledCharacter(
            characterText,
            characterX,
            y,
            fontSize,
            CHARACTER_START_SCALE + visibility * CHARACTER_SCALE_DELTA,
            ColorUtils.withAlpha(color, Math.round(alpha * visibility))
         );
         characterX += this.measureText(characterText, fontSize);
      }

      this.removedCharacters.removeIf(removedCharacterToTest -> removedCharacterToTest.animation.getValue() <= REMOVED_CHARACTER_THRESHOLD && removedCharacterToTest.animation.isFinished());
      this.removedCharacters
         .forEach(
            removedCharacter -> {
               removedCharacter.animation.animateTo(0.0F);
               float fadeVisibility = removedCharacter.animation.getValue();
               this.renderScaledCharacter(
                  String.valueOf(removedCharacter.character),
                  x + removedCharacter.offsetX,
                  y,
                  fontSize,
                  REMOVED_CHARACTER_END_SCALE + fadeVisibility * REMOVED_CHARACTER_SCALE_DELTA,
                  ColorUtils.argb(255, 255, 255, Math.round(alpha * fadeVisibility))
               );
            }
         );
   }

   public sg.SearchTextPanel withPlaceholder(String placeholder) {
      this.placeholder = placeholder == null ? "" : placeholder;
      return this;
   }

   public boolean charTyped(char character) {
      if (this.focused && this.isAllowedCharacter(character)) {
         this.insertText(String.valueOf(character));
         return true;
      } else {
         return false;
      }
   }

   private int findCursorIndex(float offsetX) {
      float fontSize = CURSOR_HIT_FONT_SIZE * this.layout.getScale();
      float cumulativeWidth = 0.0F;

      for (int characterIndex = 0; characterIndex < this.text.length(); characterIndex++) {
         float characterWidth = this.measureText(String.valueOf(this.text.charAt(characterIndex)), fontSize);
         if (offsetX < cumulativeWidth + characterWidth / 2.0F) {
            return characterIndex;
         }

         cumulativeWidth += characterWidth;
      }

      return this.text.length();
   }

   private int getSelectionStart() {
      return Math.min(this.cursor, this.selectionAnchor);
   }

   private void syncCharacterAnimations() {
      while (this.characters.size() < this.text.length()) {
         this.characters.add(new sg.SearchTextPanel.CharacterAnimation(true));
      }

      while (this.characters.size() > this.text.length()) {
         this.characters.removeLast();
      }

      this.cursor = Math.min(this.cursor, this.text.length());
      this.selectionAnchor = Math.min(this.selectionAnchor, this.text.length());
   }

   private boolean deleteForward() {
      if (this.hasSelection()) {
         this.deleteSelection();
         return true;
      }

      if (this.cursor >= this.text.length()) {
         return true;
      }

      this.removeRange(this.cursor, this.cursor + 1);
      this.clearSelection();
      return true;
   }

   private boolean moveCursor(boolean right, boolean select) {
      int previousCursor = this.cursor;
      this.cursor = Mth.clamp(this.cursor + (right ? 1 : -1), 0, this.text.length());
      if (select && !this.hasSelection()) {
         this.selectionAnchor = previousCursor;
      }

      if (!select) {
         this.clearSelection();
      }

      return true;
   }

   private void removeRange(int start, int end) {
      float fontSize = REMOVED_CHARACTER_FONT_SIZE * this.layout.getScale();

      for (int removedIndex = start; removedIndex < end; removedIndex++) {
         this.removedCharacters
            .add(
               new sg.SearchTextPanel.RemovedCharacter(
                  this.text.charAt(removedIndex), this.measureText(this.text.substring(0, removedIndex), fontSize)
               )
            );
      }

      this.text = this.text.substring(0, start) + this.text.substring(end);

      for (int animationIndex = end - 1; animationIndex >= start; animationIndex--) {
         if (animationIndex < this.characters.size()) {
            this.characters.remove(animationIndex);
         }
      }
   }

   private void renderScaledCharacter(
      String character,
      float x,
      float y,
      float fontSize,
      float scale,
      int color
   ) {
      float centerX = x + this.measureText(character, fontSize) / 2.0F;
      float centerY = y + Fonts.SIM.get(fontSize).fontSize() / 2.0F;
      GuiTransform.pushScale(centerX, centerY, scale);

      try {
         Fonts.SIM.get(fontSize).drawString(character, x, y, color);
      } finally {
         GuiTransform.pop();
      }
   }

   private final class CharacterAnimation {
      private final Animation animation;
      private static final long DURATION = 130L;

      private CharacterAnimation(boolean visible) {
         this.animation = new Animation(Easing.SINE_OUT, DURATION);
         this.animation.snapTo(visible ? 1.0F : 0.0F);
      }

      private CharacterAnimation() {
         this(false);
      }
   }

   private final class RemovedCharacter {
      private final char character;
      private final float offsetX;
      private final Animation animation;
      private static final long DURATION = 110L;

      private RemovedCharacter(char character, float offsetX) {
         this.character = character;
         this.offsetX = offsetX;
         this.animation = new Animation(Easing.SINE_IN_OUT, DURATION);
         this.animation.snapTo(1.0F);
      }
   }
}
