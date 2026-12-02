package sg;

public final class UiTextTransition {
   public static final int ALIGN_LEFT = 0;
   public static final int ALIGN_CENTER = 1;
   public static final int ALIGN_RIGHT = 2;
   private final sg.SpringFloatAnimation progressSpring;
   private String currentText;
   private String previousText = "";
   private static final float TRANSITION_COMPLETE_THRESHOLD = 0.999F;
   private static final float CLIP_RIGHT_TOLERANCE = 0.01F;
   private static final float MIN_WIPE_WIDTH_FONT_FACTOR = 1.6F;
   private static final float WIPE_WIDTH_SPAN_FACTOR = 0.18F;
   private static final float GLYPH_VERTICAL_OFFSET_FACTOR = 0.3F;
   private static final float WIPE_REVEAL_BIAS = 0.2F;
   private static final float REVEAL_SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final float CLIP_SMOOTHSTEP_COEFFICIENT = 3.0F;
   private static final float MIN_GLYPH_ALPHA = 0.01F;
   private static final float EXIT_GLYPH_OFFSET_DIRECTION = -1.0F;
   private static final float GLYPH_BLUR_FONT_FACTOR = 0.18F;

   public String text() {
      return this.currentText == null ? "" : this.currentText;
   }

   public void draw(
      sg.UiRenderBackend backend,
      String text,
      float anchorX,
      float y,
      float fontSize,
      int color,
      int alignment
   ) {
      this.drawClipped(
         backend,
         text,
         anchorX,
         y,
         fontSize,
         color,
         alignment,
         Float.POSITIVE_INFINITY,
         0.0F
      );
   }

   private static void drawGlyphWipe(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float y,
      float fontSize,
      int color,
      float wipePosition,
      float wipeWidth,
      float verticalOffset,
      boolean entering,
      float baseBlur,
      float clipRight,
      float clipFeather
   ) {
      float penX = x;
      int charIndex = 0;

      while (charIndex < text.length()) {
         int codePoint = text.codePointAt(charIndex);
         int codePointChars = Character.charCount(codePoint);
         String glyph = text.substring(
            charIndex, charIndex + codePointChars
         );
         float glyphWidth = backend.textWidth(glyph, fontSize);
         float glyphCenter = penX + glyphWidth / 2.0F;
         float normalizedWipe = entering
            ? (wipePosition - glyphCenter) / wipeWidth
            : (glyphCenter - wipePosition) / wipeWidth;
         float revealAlpha = Math.max(0.0F, Math.min(1.0F, normalizedWipe * 2.0F - WIPE_REVEAL_BIAS));
         revealAlpha = revealAlpha * revealAlpha * (REVEAL_SMOOTHSTEP_COEFFICIENT - 2.0F * revealAlpha);
         float clipAlpha = clipFeather <= 0.0F
            ? (penX + glyphWidth <= clipRight ? 1.0F : 0.0F)
            : Math.max(0.0F, Math.min(1.0F, (clipRight - penX - glyphWidth) / clipFeather));
         clipAlpha = clipAlpha * clipAlpha * (CLIP_SMOOTHSTEP_COEFFICIENT - 2.0F * clipAlpha);
         float glyphAlpha = revealAlpha * clipAlpha;
         if (glyphAlpha > MIN_GLYPH_ALPHA && !glyph.isBlank()) {
            float glyphOffsetY = (1.0F - revealAlpha) * verticalOffset * (entering ? 1.0F : EXIT_GLYPH_OFFSET_DIRECTION);
            backend.setBlur(baseBlur + (1.0F - glyphAlpha) * fontSize * GLYPH_BLUR_FONT_FACTOR);
            backend.drawText(
               glyph,
               penX,
               y + glyphOffsetY,
               fontSize,
               sg.UiTheme.multiplyAlpha(color, glyphAlpha)
            );
         }

         penX += glyphWidth;
         charIndex += codePointChars;
      }
   }

   private static void drawAlignedText(
      sg.UiRenderBackend backend,
      String text,
      float anchorX,
      float y,
      float fontSize,
      int color,
      int alignment
   ) {
      if (!text.isEmpty() && color >>> 24 != 0) {
         backend.drawText(
            text,
            alignedX(anchorX, backend.textWidth(text, fontSize), alignment),
            y,
            fontSize,
            color
         );
      }
   }

   public UiTextTransition(sg.SpringFloatAnimation.Curve curve) {
      this.progressSpring = new sg.SpringFloatAnimation(curve, 1.0F);
   }

   public boolean isTransitioning() {
      return !this.previousText.isEmpty() && this.progressSpring.value() < TRANSITION_COMPLETE_THRESHOLD;
   }

   public UiTextTransition() {
      this(sg.SpringFloatAnimation.CRITICAL_600MS);
   }

   public float updateText(String text) {
      String normalizedText = text == null ? "" : text;
      if (this.currentText == null) {
         this.currentText = normalizedText;
      } else if (!normalizedText.equals(this.currentText)) {
         this.previousText = this.currentText;
         this.currentText = normalizedText;
         this.progressSpring.snapTo(0.0F);
      }

      return Math.max(0.0F, Math.min(1.0F, this.progressSpring.update(1.0F)));
   }

   private static float alignedX(float anchorX, float textWidth, int alignment) {
      return alignment == 1
         ? anchorX - textWidth / 2.0F
         : (alignment == 2 ? anchorX - textWidth : anchorX);
   }

   public void setText(String text) {
      this.currentText = text == null ? "" : text;
      this.previousText = "";
      this.progressSpring.snapTo(1.0F);
   }

   public void drawClipped(
      sg.UiRenderBackend backend,
      String text,
      float anchorX,
      float y,
      float fontSize,
      int color,
      int alignment,
      float clipRight,
      float clipFeather
   ) {
      float transitionProgress = this.updateText(text);
      if (!this.isTransitioning()) {
         float textWidth = backend.textWidth(this.currentText, fontSize);
         float textLeft = alignedX(anchorX, textWidth, alignment);
         if (textLeft + textWidth <= clipRight - clipFeather + CLIP_RIGHT_TOLERANCE) {
            drawAlignedText(
               backend,
               this.currentText,
               anchorX,
               y,
               fontSize,
               color,
               alignment
            );
         } else {
            float savedBlur = backend.blur();
            drawGlyphWipe(
               backend,
               this.currentText,
               textLeft,
               y,
               fontSize,
               color,
               Float.POSITIVE_INFINITY,
               1.0F,
               0.0F,
               true,
               savedBlur,
               clipRight,
               clipFeather
            );
            backend.setBlur(savedBlur);
         }
      } else {
         float previousWidth = backend.textWidth(this.previousText, fontSize);
         float currentWidth = backend.textWidth(this.currentText, fontSize);
         float previousLeft = alignedX(anchorX, previousWidth, alignment);
         float currentLeft = alignedX(anchorX, currentWidth, alignment);
         float wipeLeft = Math.min(previousLeft, currentLeft);
         float wipeRight = Math.max(
            previousLeft + previousWidth, currentLeft + currentWidth
         );
         float wipeWidth = Math.max(fontSize * MIN_WIPE_WIDTH_FONT_FACTOR, (wipeRight - wipeLeft) * WIPE_WIDTH_SPAN_FACTOR);
         float wipePosition = wipeLeft
            - wipeWidth
            + transitionProgress * (wipeRight - wipeLeft + wipeWidth * 2.0F);
         float verticalOffset = fontSize * GLYPH_VERTICAL_OFFSET_FACTOR;
         float baseBlur = backend.blur();
         drawGlyphWipe(
            backend,
            this.previousText,
            previousLeft,
            y,
            fontSize,
            color,
            wipePosition,
            wipeWidth,
            verticalOffset,
            false,
            baseBlur,
            clipRight,
            clipFeather
         );
         drawGlyphWipe(
            backend,
            this.currentText,
            currentLeft,
            y,
            fontSize,
            color,
            wipePosition,
            wipeWidth,
            verticalOffset,
            true,
            baseBlur,
            clipRight,
            clipFeather
         );
         backend.setBlur(baseBlur);
      }
   }

   public float progress() {
      return this.isTransitioning() ? Math.max(0.0F, Math.min(1.0F, this.progressSpring.value())) : 1.0F;
   }
}
