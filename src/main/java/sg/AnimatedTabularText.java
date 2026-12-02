package sg;

import java.util.ArrayList;
import java.util.List;

public final class AnimatedTabularText {
   public static final int ALIGN_LEFT = 0;
   public static final int ALIGN_CENTER = 1;
   public static final int ALIGN_RIGHT = 2;
   private static final long longValue3 = 450L;
   private static final long longValue4 = 180L;
   private static final long longValue = 320L;
   private static final long longValue2 = 50L;
   private static final float Йч = 0.6F;
   private static final float ЙЬ = 0.4F;
   private static final float ЙБ = 0.5F;
   private static final float Й2 = 0.14F;
   private static final int нЫ = 3;
   private final boolean animateGlyphTransitions;
   private final sg.SpringFloatAnimation widthAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
   private final List<sg.AnimatedTabularText.Cell> cells = new ArrayList<>();
   private String text;
   private static final String[] characterStrings = new String[12288];
   private static final long MAX_STAGGER_DELAY_MS = 50L;
   private static final long FAST_CHANGE_INTERVAL_MS = 320L;
   private static final long FAST_GLYPH_DURATION_MS = 180L;
   private static final long GLYPH_DURATION_MS = 450L;
   private static final float MIN_GLOW_STRENGTH = 0.8F;
   private static final float REMOVED_GLYPH_ALPHA_THRESHOLD = 0.004F;
   private static final float SCALE_Y_OFFSET_FACTOR = 0.6F;
   private static final float DIGIT_SLIDE_FACTOR = 0.4F;
   private static final float BLUR_FONT_SIZE_FACTOR = 0.14F;

   public AnimatedTabularText(boolean animateGlyphTransitions) {
      this.animateGlyphTransitions = animateGlyphTransitions;
   }

   private static float measureCharacter(sg.UiRenderBackend backend, char character, float fontSize) {
      return sg.UiTextHelpers.isDigit(character)
         ? sg.UiTextHelpers.digitAdvance(fontSize)
         : backend.textWidth(characterString(character), fontSize);
   }

   private void renderInternal(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float baselineY,
      float fontSize,
      int color,
      int alignment
   ) {
      this.updateText(text);
      long nowMillis = sg.UiAnimationClock.millis();
      float textWidth = measureText(backend, this.text, fontSize);

      float alignmentOffset = switch (alignment) {
         case 0 -> textWidth;
         case 1 -> textWidth / 2.0F;
         default -> 0.0F;
      };
      float previousBlur = backend.blur();
      float offsetFromRight = 0.0F;

      for (int cellIndex = 0; cellIndex < this.cells.size(); cellIndex++) {
         sg.AnimatedTabularText.Cell cell = this.cells.get(cellIndex);
         if (cellIndex < this.text.length()) {
            offsetFromRight -= measureCharacter(
               backend, this.text.charAt(this.text.length() - 1 - cellIndex), fontSize
            );
         }

         float targetX = alignmentOffset + offsetFromRight;
         float animatedX;
         if (!cell.positionInitialized) {
            cell.xAnimation.snapTo(targetX);
            cell.positionInitialized = true;
            animatedX = targetX;
         } else {
            animatedX = cellIndex < this.text.length()
               ? cell.xAnimation.update(targetX)
               : cell.xAnimation.value();
         }

         for (int removedGlyphIndex = cell.removedGlyphs.size() - 1; removedGlyphIndex >= 0; removedGlyphIndex--) {
            sg.AnimatedTabularText.Glyph removedGlyph = cell.removedGlyphs.get(removedGlyphIndex);
            removedGlyph.update(nowMillis);
            if (!removedGlyph.finished && !(removedGlyph.alpha < REMOVED_GLYPH_ALPHA_THRESHOLD)) {
               renderGlyph(
                  backend,
                  removedGlyph,
                  x + removedGlyph.exitX,
                  baselineY,
                  fontSize,
                  color,
                  previousBlur
               );
            } else {
               cell.removedGlyphs.remove(removedGlyphIndex);
            }
         }

         sg.AnimatedTabularText.Glyph currentGlyph = cell.currentGlyph;
         if (currentGlyph != null) {
            currentGlyph.update(nowMillis);
            renderGlyph(
               backend,
               currentGlyph,
               x + animatedX,
               baselineY,
               fontSize,
               color,
               previousBlur
            );
         }
      }

      backend.setBlur(previousBlur);
   }

   public static sg.AnimatedTabularText withoutGlyphTransitions() {
      return new sg.AnimatedTabularText(false);
   }

   private static float easeOutCubic(float progress) {
      float inverseProgress = 1.0F - Math.max(0.0F, Math.min(1.0F, progress));
      return 1.0F - inverseProgress * inverseProgress * inverseProgress;
   }

   public AnimatedTabularText() {
      this(true);
   }

   private void updateText(String newText) {
      String normalizedText = newText == null ? "" : newText;
      if (!normalizedText.equals(this.text)) {
         boolean firstText = this.text == null;
         int changeDirection = firstText ? 1 : getChangeDirection(this.text, normalizedText);
         long nowMillis = sg.UiAnimationClock.millis();
         this.text = normalizedText;

         while (this.cells.size() < normalizedText.length()) {
            this.cells.add(new sg.AnimatedTabularText.Cell());
         }

         int changedCellCount = 0;

         for (int cellIndex = 0; cellIndex < this.cells.size(); cellIndex++) {
            if (getCharacterFromRight(normalizedText, cellIndex) != getCurrentCharacter(this.cells.get(cellIndex))) {
               changedCellCount++;
            }
         }

         int changedCellIndex = 0;

         for (int cellIndex = this.cells.size() - 1; cellIndex >= 0; cellIndex--) {
            sg.AnimatedTabularText.Cell cell = this.cells.get(cellIndex);
            char character = getCharacterFromRight(normalizedText, cellIndex);
            if (character != getCurrentCharacter(cell)) {
               long staggerDelayMillis = changedCellCount > 1
                  ? MAX_STAGGER_DELAY_MS * changedCellIndex / (changedCellCount - 1)
                  : 0L;
               changedCellIndex++;
               boolean animateTransition = this.animateGlyphTransitions && !firstText;
               long startMillis = nowMillis + (animateTransition ? staggerDelayMillis : 0L);
               if (cell.currentGlyph != null) {
                  if (animateTransition && cell.positionInitialized) {
                     cell.removeCurrentGlyph(-changeDirection, nowMillis, startMillis);
                  } else {
                     cell.currentGlyph = null;
                  }
               }

               if (!this.animateGlyphTransitions) {
                  cell.removedGlyphs.clear();
               }

               boolean recentChange = nowMillis - cell.lastChangeMillis < FAST_CHANGE_INTERVAL_MS;
               cell.lastChangeMillis = nowMillis;
               if (character != 0) {
                  cell.currentGlyph = new sg.AnimatedTabularText.Glyph(
                     character,
                     animateTransition ? changeDirection : 0,
                     startMillis,
                     recentChange ? FAST_GLYPH_DURATION_MS : GLYPH_DURATION_MS
                  );
               }
            }
         }
      }
   }

   public void render(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float baselineY,
      float fontSize,
      int color,
      int alignment
   ) {
      float previousGlow = backend.glowStrength();
      backend.setGlowStrength(Math.max(previousGlow, MIN_GLOW_STRENGTH));

      try {
         this.renderInternal(
            backend,
            text,
            x,
            baselineY,
            fontSize,
            color,
            alignment
         );
      } finally {
         backend.setGlowStrength(previousGlow);
      }
   }

   public float measureAnimatedWidth(sg.UiRenderBackend backend, String text, float fontSize) {
      this.updateText(text);
      return this.widthAnimation.update(measureText(backend, this.text, fontSize));
   }

   public static float measureText(sg.UiRenderBackend backend, String text, float fontSize) {
      float width = 0.0F;

      for (int charIndex = 0; charIndex < text.length(); charIndex++) {
         width += measureCharacter(backend, text.charAt(charIndex), fontSize);
      }

      return width;
   }

   private static void renderGlyph(
      sg.UiRenderBackend backend,
      sg.AnimatedTabularText.Glyph glyph,
      float x,
      float baselineY,
      float fontSize,
      int color,
      float baseBlur
   ) {
      if (glyph.character != ' ' && !(glyph.alpha <= 0.0F) && color >>> 24 != 0) {
         String characterText = characterString(glyph.character);
         boolean digit = sg.UiTextHelpers.isDigit(glyph.character);
         float advance = measureCharacter(backend, glyph.character, fontSize);
         if (glyph.isSettled()) {
            backend.setBlur(baseBlur);
            backend.drawText(
               characterText,
               digit
                  ? x + (advance - backend.textWidth(characterText, fontSize)) / 2.0F
                  : x,
               baselineY,
               fontSize,
               color
            );
         } else {
            float scaledFontSize = fontSize * glyph.scale;
            float scaledWidth = backend.textWidth(characterText, scaledFontSize);
            float baseWidth = digit
               ? advance
               : backend.textWidth(characterText, fontSize);
            float glyphX = x + (baseWidth - scaledWidth) / 2.0F;
            float glyphY = baselineY
               + fontSize * (1.0F - glyph.scale) * SCALE_Y_OFFSET_FACTOR
               + (digit ? glyph.slide * DIGIT_SLIDE_FACTOR * fontSize : 0.0F);
            backend.setBlur(baseBlur + glyph.blur * BLUR_FONT_SIZE_FACTOR * fontSize);
            backend.drawText(
               characterText,
               glyphX,
               glyphY,
               scaledFontSize,
               sg.UiTheme.multiplyAlpha(color, glyph.alpha)
            );
         }
      }
   }

   private static double extractNumber(String text) {
      StringBuilder numericText = new StringBuilder();

      for (int charIndex = 0; charIndex < text.length(); charIndex++) {
         char character = text.charAt(charIndex);
         if (sg.UiTextHelpers.isDigit(character)
            || character == '.'
            || character == '-' && numericText.length() == 0) {
            numericText.append(character);
         }
      }

      try {
         return numericText.length() == 0 ? Double.NaN : Double.parseDouble(numericText.toString());
      } catch (NumberFormatException numberFormatFailure) {
         return Double.NaN;
      }
   }

   private static int getChangeDirection(String previousText, String newText) {
      double previousNumber = extractNumber(previousText);
      double newNumber = extractNumber(newText);
      if (!Double.isNaN(previousNumber) && !Double.isNaN(newNumber)) {
         return newNumber >= previousNumber ? 1 : -1;
      } else {
         return 1;
      }
   }

   private static char getCurrentCharacter(sg.AnimatedTabularText.Cell cell) {
      return cell.currentGlyph == null ? '\u0000' : cell.currentGlyph.character;
   }

   private static char getCharacterFromRight(String text, int indexFromRight) {
      return indexFromRight < text.length()
         ? text.charAt(text.length() - 1 - indexFromRight)
         : '\u0000';
   }

   private static String characterString(char character) {
      if (character >= characterStrings.length) {
         return String.valueOf(character);
      }

      String cachedString = characterStrings[character];
      if (cachedString == null) {
         characterStrings[character] = cachedString = String.valueOf(character);
      }

      return cachedString;
   }

   private static final class Cell {
      final sg.SpringFloatAnimation xAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
      final List<sg.AnimatedTabularText.Glyph> removedGlyphs = new ArrayList<>(3);
      sg.AnimatedTabularText.Glyph currentGlyph;
      boolean positionInitialized;
      long lastChangeMillis;
      private static final long INITIAL_CHANGE_TIME = -4611686018427387904L;
      private static final float REMOVAL_DURATION_FACTOR = 0.6F;

      private Cell() {
         this.lastChangeMillis = INITIAL_CHANGE_TIME;
      }

      void removeCurrentGlyph(float exitDirection, long nowMillis, long startMillis) {
         sg.AnimatedTabularText.Glyph glyph = this.currentGlyph;
         this.currentGlyph = null;
         glyph.update(nowMillis);
         glyph.removing = true;
         glyph.exitStartSlide = glyph.slide;
         glyph.exitStartScale = glyph.scale;
         glyph.exitStartAlpha = glyph.alpha;
         glyph.exitStartBlur = glyph.blur;
         glyph.exitDirection = exitDirection;
         glyph.startMillis = startMillis;
         glyph.durationMillis = Math.max(1L, (long)((float)glyph.durationMillis * REMOVAL_DURATION_FACTOR));
         glyph.exitX = this.xAnimation.value();
         if (this.removedGlyphs.size() >= 3) {
            this.removedGlyphs.remove(0);
         }

         this.removedGlyphs.add(glyph);
      }
   }

   private static final class Glyph {
      final char character;
      final int enterDirection;
      long startMillis;
      long durationMillis;
      boolean removing;
      float exitDirection;
      float exitStartSlide;
      float exitStartScale;
      float exitStartAlpha;
      float exitStartBlur;
      float exitX;
      float slide;
      float scale = 1.0F;
      float alpha = 1.0F;
      float blur;
      boolean finished;
      private static final float INITIAL_SCALE = 0.5F;
      private static final float EXIT_SCALE_REDUCTION = 0.5F;
      private static final float ENTER_SLIDE_SPEED = 3.0F;
      private static final float ENTER_BASE_SCALE = 0.5F;
      private static final float ENTER_SCALE_RANGE = 0.5F;

      Glyph(char character, int enterDirection, long startMillis, long durationMillis) {
         this.character = character;
         this.enterDirection = enterDirection;
         this.startMillis = startMillis;
         this.durationMillis = durationMillis;
         if (enterDirection != 0) {
            this.slide = enterDirection;
            this.scale = INITIAL_SCALE;
            this.alpha = 0.0F;
            this.blur = 1.0F;
         }
      }

      boolean isSettled() {
         return this.slide == 0.0F && this.scale == 1.0F && this.alpha == 1.0F && this.blur == 0.0F;
      }

      void update(long nowMillis) {
         float elapsedProgress = (float)(nowMillis - this.startMillis) / (float)this.durationMillis;
         if (this.removing) {
            float clampedProgress = Math.max(0.0F, Math.min(1.0F, elapsedProgress));
            float easedProgress = sg.AnimatedTabularText.easeOutCubic(clampedProgress);
            this.slide = this.exitStartSlide + (this.exitDirection - this.exitStartSlide) * easedProgress;
            this.scale = this.exitStartScale * (1.0F - EXIT_SCALE_REDUCTION * easedProgress);
            this.alpha = this.exitStartAlpha * (1.0F - clampedProgress) * (1.0F - clampedProgress);
            this.blur = this.exitStartBlur + (1.0F - this.exitStartBlur) * easedProgress;
            this.finished = clampedProgress >= 1.0F;
         } else if (this.enterDirection == 0 || elapsedProgress >= 1.0F) {
            this.slide = 0.0F;
            this.scale = 1.0F;
            this.alpha = 1.0F;
            this.blur = 0.0F;
         } else if (!(elapsedProgress <= 0.0F)) {
            this.slide = this.enterDirection * (1.0F - sg.AnimatedTabularText.easeOutCubic(elapsedProgress * ENTER_SLIDE_SPEED));
            float enterProgress = sg.AnimatedTabularText.easeOutCubic(elapsedProgress);
            this.scale = ENTER_BASE_SCALE + ENTER_SCALE_RANGE * enterProgress;
            this.alpha = enterProgress;
            this.blur = 1.0F - enterProgress;
         }
      }
   }
}
