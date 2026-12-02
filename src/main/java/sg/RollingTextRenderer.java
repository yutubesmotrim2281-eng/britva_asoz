package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

public class RollingTextRenderer {
   private final Map<Integer, sg.RollingTextRenderer.Digit> digits = new HashMap<>();
   private final Animation widthAnimation;
   private final Easing easing;
   private final long durationMillis;
   private final float slideDistance;
   private String text = "";
   private static final float DEFAULT_MEASURE_FONT_SIZE = 6.0F;
   private static final float DEFAULT_RENDER_FONT_SIZE = 6.0F;
   private static final float SETTLED_THRESHOLD = 0.999F;

   public float measureAnimatedWidth(Fonts font, String text) {
      return this.measureAnimatedWidth(font, DEFAULT_MEASURE_FONT_SIZE, text);
   }

   public RollingTextRenderer(Easing easing, long durationMillis, float slideDistance) {
      this.easing = easing;
      this.durationMillis = durationMillis;
      this.slideDistance = slideDistance;
      this.widthAnimation = new Animation(easing, durationMillis);
   }

   public void render(
      Fonts font, String text, float x, float y, int color
   ) {
      this.render(font, DEFAULT_RENDER_FONT_SIZE, text, x, y, color);
   }

   private int indexFromRight(int index) {
      return this.text.length() - index - 1;
   }

   private int scaleAlpha(int color, float alpha) {
      return ColorUtils.withAlpha(
         color, Math.round(ColorUtils.alpha(color) * Math.max(0.0F, Math.min(1.0F, alpha)))
      );
   }

   public void draw(
      Fonts font,
      float fontSize,
      String text,
      float x,
      float y,
      int color
   ) {
      this.render(font, fontSize, text, x, y, color);
   }

   public void render(
      Fonts font,
      float fontSize,
      String text,
      float x,
      float y,
      int color
   ) {
      this.renderInternal(
         null, font, fontSize, text, x, y, color
      );
   }

   private void renderInternal(
      FontRenderer.Sink sink,
      Fonts font,
      float fontSize,
      String text,
      float x,
      float y,
      int color
   ) {
      this.updateText(font, fontSize, text);
      float[] cursorX = new float[]{x};
      IntStream.range(0, this.text.length())
         .forEach(
            index -> cursorX[0] += this.renderDigit(
               sink,
               font,
               fontSize,
               this.indexFromRight(index),
               cursorX[0],
               y,
               this.slideDistance,
               color
            )
         );
      this.digits.keySet().removeIf(indexFromRight -> indexFromRight >= this.text.length());
   }

   private void renderCharacter(
      FontRenderer.Sink sink,
      Fonts font,
      float fontSize,
      char character,
      float x,
      float y,
      int color
   ) {
      String characterText = String.valueOf(character);
      if (sink == null) {
         font.get(fontSize)
            .drawStringVerticallyCentered(characterText, x, y, color);
      } else {
         font.get(fontSize);
         sink.drawStringVerticallyCentered(characterText, x, y, color);
      }
   }

   private void updateText(Fonts font, float fontSize, String text) {
      String normalizedText = Objects.toString(text, "");
      this.widthAnimation.animateTo(font.get(fontSize).stringWidth(normalizedText));
      this.text = normalizedText;
      IntStream.range(0, this.text.length()).forEach(index -> this.updateDigit(this.indexFromRight(index), this.text.charAt(index)));
      this.digits.keySet().removeIf(indexFromRight -> indexFromRight >= this.text.length());
   }

   public void render(
      FontRenderer.Sink sink,
      Fonts font,
      float fontSize,
      String text,
      float x,
      float y,
      int color
   ) {
      this.renderInternal(
         sink,
         font,
         fontSize,
         text,
         x,
         y,
         color
      );
   }

   private void updateDigit(int indexFromRight, char character) {
      sg.RollingTextRenderer.Digit digit = this.digits
         .computeIfAbsent(indexFromRight, missingDigitIndex -> new sg.RollingTextRenderer.Digit(character, this.easing, this.durationMillis));
      digit.updateCharacter(character);
   }

   public float measureAnimatedWidth(Fonts font, float fontSize, String text) {
      this.updateText(font, fontSize, text);
      return this.widthAnimation.getValue();
   }

   private float renderDigit(
      FontRenderer.Sink sink,
      Fonts font,
      float fontSize,
      int indexFromRight,
      float x,
      float y,
      float slideDistance,
      int color
   ) {
      sg.RollingTextRenderer.Digit digit = this.digits
         .computeIfAbsent(
            indexFromRight,
            missingDigitIndex -> new sg.RollingTextRenderer.Digit(this.text.charAt(this.text.length() - indexFromRight - 1), this.easing, this.durationMillis)
         );
      float transitionProgress = digit.transition.getValue();
      float characterWidth = font.get(fontSize).stringWidth(String.valueOf(digit.character));
      if (digit.previousCharacter != digit.character && transitionProgress < SETTLED_THRESHOLD) {
         this.renderCharacter(
            sink,
            font,
            fontSize,
            digit.previousCharacter,
            x,
            y + slideDistance * transitionProgress,
            this.scaleAlpha(color, 1.0F - transitionProgress)
         );
         this.renderCharacter(
            sink,
            font,
            fontSize,
            digit.character,
            x,
            y - slideDistance * (1.0F - transitionProgress),
            this.scaleAlpha(color, transitionProgress)
         );
      } else {
         this.renderCharacter(
            sink,
            font,
            fontSize,
            digit.character,
            x,
            y,
            color
         );
      }

      return characterWidth;
   }

   private static class Digit {
      private final Animation transition;
      private char previousCharacter;
      private char character;

      private void updateCharacter(char character) {
         if (character != this.character) {
            this.previousCharacter = this.character;
            this.character = character;
            this.transition.snapTo(0.0F);
         }

         this.transition.animateTo(1.0F);
      }

      private Digit(char character, Easing easing, long durationMillis) {
         this.transition = new Animation(easing, durationMillis);
         this.previousCharacter = this.character = character;
         this.transition.snapTo(1.0F);
      }
   }
}
