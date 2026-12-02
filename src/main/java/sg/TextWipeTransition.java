package sg;

public final class TextWipeTransition {
   public static final int ALIGN_LEFT = 0;
   public static final int ALIGN_CENTER = 1;
   public static final int ALIGN_RIGHT = 2;
   private final sg.UiMotion.Spring transitionSpring = new sg.UiMotion.Spring(sg.UiMotion.SLOW_CURVE, 1.0F);
   private String currentText;
   private String previousText = "";
   private static final float TRANSITION_COMPLETE_THRESHOLD = 0.999F;
   private static final float FULL_REVEAL_THRESHOLD = 0.999F;
   private static final float MIN_REVEAL_BAND_SIZE = 1.6F;
   private static final float REVEAL_BAND_WIDTH_RATIO = 0.22F;
   private static final float REVEAL_ALPHA_MULTIPLIER = 3.0F;
   private static final float REVEAL_VERTICAL_OFFSET_RATIO = 0.3F;
   private static final float MIN_TRANSITION_BAND_SIZE = 1.6F;
   private static final float TRANSITION_BAND_WIDTH_RATIO = 0.18F;
   private static final float TRANSITION_VERTICAL_OFFSET_RATIO = 0.3F;
   private static final float GLYPH_REVEAL_START = 0.2F;
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;
   private static final float MIN_GLYPH_VISIBILITY = 0.01F;
   private static final float DISAPPEAR_OFFSET_SIGN = -1.0F;

   public boolean isTransitioning() {
      return !this.previousText.isEmpty() && this.transitionSpring.value() < TRANSITION_COMPLETE_THRESHOLD;
   }

   private static void renderWipeGlyphs(
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      float wipeX,
      float bandWidth,
      float verticalOffset,
      boolean revealing
   ) {
      float glyphX = x;
      int charIndex = 0;

      while (charIndex < text.length()) {
         int codePoint = text.codePointAt(charIndex);
         int charCount = Character.charCount(codePoint);
         String glyph = text.substring(
            charIndex, charIndex + charCount
         );
         float glyphWidth = sg.UiRenderer.textWidth(glyph, fontSize);
         float glyphCenter = glyphX + glyphWidth / 2.0F;
         float wipeProgress = revealing
            ? (wipeX - glyphCenter) / bandWidth
            : (glyphCenter - wipeX) / bandWidth;
         float visibility = Math.max(0.0F, Math.min(1.0F, wipeProgress * 2.0F - GLYPH_REVEAL_START));
         visibility = visibility * visibility * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * visibility);
         if (visibility > MIN_GLYPH_VISIBILITY && !glyph.isBlank()) {
            float offsetY = (1.0F - visibility) * verticalOffset * (revealing ? 1.0F : DISAPPEAR_OFFSET_SIGN);
            sg.UiRenderer.drawText(
               glyph,
               glyphX,
               y + offsetY,
               fontSize,
               sg.UiStyleMath.scaleAlpha(color, visibility)
            );
         }

         glyphX += glyphWidth;
         charIndex += charCount;
      }
   }

   private static void renderAlignedText(
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      int alignment
   ) {
      if (!text.isEmpty() && color >>> 24 != 0) {
         sg.UiRenderer.drawText(
            text,
            alignedX(x, sg.UiRenderer.textWidth(text, fontSize), alignment),
            y,
            fontSize,
            color
         );
      }
   }

   public String getPreviousText() {
      return this.previousText;
   }

   public void render(
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      int alignment
   ) {
      this.render(
         text, x, y, fontSize, color, alignment, 1.0F
      );
   }

   private static float alignedX(float x, float textWidth, int alignment) {
      return alignment == 1
         ? x - textWidth / 2.0F
         : (alignment == 2 ? x - textWidth : x);
   }

   public void render(
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      int alignment,
      float revealProgress
   ) {
      float transitionProgress = this.updateText(text);
      if (!this.isTransitioning() && revealProgress < FULL_REVEAL_THRESHOLD) {
         float revealTextWidth = sg.UiRenderer.textWidth(this.currentText, fontSize);
         float revealTextX = alignedX(x, revealTextWidth, alignment);
         float revealBandWidth = Math.max(fontSize * MIN_REVEAL_BAND_SIZE, revealTextWidth * REVEAL_BAND_WIDTH_RATIO);
         float revealWipeX = revealTextX
            - revealBandWidth
            + Math.max(0.0F, revealProgress) * (revealTextWidth + revealBandWidth * 2.0F);
         renderWipeGlyphs(
            this.currentText,
            revealTextX,
            y,
            fontSize,
            sg.UiStyleMath.scaleAlpha(color, Math.min(1.0F, revealProgress * REVEAL_ALPHA_MULTIPLIER)),
            revealWipeX,
            revealBandWidth,
            fontSize * REVEAL_VERTICAL_OFFSET_RATIO,
            true
         );
      } else if (!this.isTransitioning()) {
         renderAlignedText(this.currentText, x, y, fontSize, color, alignment);
      } else {
         float previousTextWidth = sg.UiRenderer.textWidth(this.previousText, fontSize);
         float currentTextWidth = sg.UiRenderer.textWidth(this.currentText, fontSize);
         float previousTextX = alignedX(x, previousTextWidth, alignment);
         float currentTextX = alignedX(x, currentTextWidth, alignment);
         float transitionLeft = Math.min(previousTextX, currentTextX);
         float transitionRight = Math.max(
            previousTextX + previousTextWidth, currentTextX + currentTextWidth
         );
         float transitionBandWidth = Math.max(fontSize * MIN_TRANSITION_BAND_SIZE, (transitionRight - transitionLeft) * TRANSITION_BAND_WIDTH_RATIO);
         float transitionWipeX = transitionLeft
            - transitionBandWidth
            + transitionProgress * (transitionRight - transitionLeft + transitionBandWidth * 2.0F);
         float verticalOffset = fontSize * TRANSITION_VERTICAL_OFFSET_RATIO;
         renderWipeGlyphs(
            this.previousText,
            previousTextX,
            y,
            fontSize,
            color,
            transitionWipeX,
            transitionBandWidth,
            verticalOffset,
            false
         );
         renderWipeGlyphs(
            this.currentText,
            currentTextX,
            y,
            fontSize,
            color,
            transitionWipeX,
            transitionBandWidth,
            verticalOffset,
            true
         );
      }
   }

   public float updateText(String text) {
      String normalizedText = text == null ? "" : text;
      if (this.currentText == null) {
         this.currentText = normalizedText;
      } else if (!normalizedText.equals(this.currentText)) {
         this.previousText = this.currentText;
         this.currentText = normalizedText;
         this.transitionSpring.reset(0.0F);
      }

      return Math.max(0.0F, Math.min(1.0F, this.transitionSpring.update(1.0F)));
   }
}
