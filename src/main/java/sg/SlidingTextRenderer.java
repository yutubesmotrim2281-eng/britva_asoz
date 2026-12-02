package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.Objects;

public class SlidingTextRenderer {
   private final Animation transition;
   private final float slideDistance;
   private String previousText = "";
   private String currentText = "";
   private long lastUpdateMillis;
   private static final float LEFT_COMPLETION_THRESHOLD = 0.999F;
   private static final float CENTER_COMPLETION_THRESHOLD = 0.999F;
   private static final float RIGHT_COMPLETION_THRESHOLD = 0.999F;
   private static final float PARTIAL_COMPLETION_THRESHOLD = 0.999F;

   private int multiplyAlpha(int color, float alpha) {
      return ColorUtils.withAlpha(
         color, Math.round(ColorUtils.alpha(color) * Math.max(0.0F, Math.min(1.0F, alpha)))
      );
   }

   public void renderLeft(
      Fonts fonts,
      float textSize,
      String text,
      float x,
      float y,
      int color
   ) {
      this.updateText(fonts, text);
      float progress = this.transition.getValue();
      if (!this.previousText.equals(this.currentText) && progress < LEFT_COMPLETION_THRESHOLD) {
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.previousText,
               x,
               y + this.slideDistance * progress,
               this.multiplyAlpha(color, 1.0F - progress)
            );
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.currentText,
               x,
               y - this.slideDistance * (1.0F - progress),
               this.multiplyAlpha(color, progress)
            );
      } else {
         fonts.get(textSize).drawStringVerticallyCentered(this.currentText, x, y, color);
      }
   }

   private void advanceTransition(Fonts unusedFonts) {
      long nowMillis = System.currentTimeMillis();
      if (this.lastUpdateMillis != nowMillis) {
         this.lastUpdateMillis = nowMillis;
         this.transition.animateTo(1.0F);
      }
   }

   public SlidingTextRenderer(Easing easing, long durationMillis, float slideDistance) {
      this.transition = new Animation(easing, durationMillis);
      this.slideDistance = slideDistance;
      this.transition.snapTo(1.0F);
   }

   public void renderCenteredChangedPart(
      Fonts fonts,
      float textSize,
      String text,
      float centerX,
      float y,
      int color
   ) {
      this.updateText(fonts, text);
      float progress = this.transition.getValue();
      FontRenderer font = fonts.get(textSize);
      if (!this.previousText.equals(this.currentText) && !(progress >= PARTIAL_COMPLETION_THRESHOLD)) {
         int prefixLength = 0;
         int sharedLength = Math.min(this.previousText.length(), this.currentText.length());

         while (
            prefixLength < sharedLength
               && this.previousText.charAt(prefixLength) == this.currentText.charAt(prefixLength)
         ) {
            prefixLength++;
         }

         int suffixLength = 0;
         int maximumSuffixLength = Math.min(this.previousText.length(), this.currentText.length()) - prefixLength;

         while (
            suffixLength < maximumSuffixLength
               && this.previousText.charAt(this.previousText.length() - 1 - suffixLength) == this.currentText.charAt(this.currentText.length() - 1 - suffixLength)
         ) {
            suffixLength++;
         }

         if (prefixLength == 0 && suffixLength == 0) {
            font.drawStringVerticallyCentered(
               this.previousText,
               centerX - font.stringWidth(this.previousText) / 2.0F,
               y + this.slideDistance * progress,
               this.multiplyAlpha(color, 1.0F - progress)
            );
            font.drawStringVerticallyCentered(
               this.currentText,
               centerX - font.stringWidth(this.currentText) / 2.0F,
               y - this.slideDistance * (1.0F - progress),
               this.multiplyAlpha(color, progress)
            );
         } else {
            String prefix = this.currentText.substring(0, prefixLength);
            String suffix = this.currentText.substring(this.currentText.length() - suffixLength);
            String previousMiddle = this.previousText.substring(prefixLength, this.previousText.length() - suffixLength);
            String currentMiddle = this.currentText.substring(prefixLength, this.currentText.length() - suffixLength);
            float prefixWidth = font.stringWidth(prefix);
            float currentMiddleWidth = font.stringWidth(currentMiddle);
            float suffixWidth = font.stringWidth(suffix);
            float textX = centerX
               - (prefixWidth + currentMiddleWidth + suffixWidth) / 2.0F;
            if (!prefix.isEmpty()) {
               font.drawStringVerticallyCentered(prefix, textX, y, color);
            }

            if (!previousMiddle.isEmpty()) {
               font.drawStringVerticallyCentered(
                  previousMiddle,
                  textX + prefixWidth,
                  y + this.slideDistance * progress,
                  this.multiplyAlpha(color, 1.0F - progress)
               );
            }

            if (!currentMiddle.isEmpty()) {
               font.drawStringVerticallyCentered(
                  currentMiddle,
                  textX + prefixWidth,
                  y - this.slideDistance * (1.0F - progress),
                  this.multiplyAlpha(color, progress)
               );
            }

            if (!suffix.isEmpty()) {
               font.drawStringVerticallyCentered(
                  suffix,
                  textX + prefixWidth + currentMiddleWidth,
                  y,
                  color
               );
            }
         }
      } else {
         font.drawStringVerticallyCentered(
            this.currentText, centerX - font.stringWidth(this.currentText) / 2.0F, y, color
         );
      }
   }

   private void updateText(Fonts fonts, String text) {
      String normalizedText = Objects.toString(text, "");
      if (normalizedText.equals(this.currentText)) {
         this.advanceTransition(fonts);
      } else {
         this.previousText = this.currentText;
         this.currentText = normalizedText;
         this.transition.snapTo(0.0F);
         this.advanceTransition(fonts);
      }
   }

   public void renderCentered(
      Fonts fonts,
      float textSize,
      String text,
      float centerX,
      float y,
      int color
   ) {
      this.updateText(fonts, text);
      float progress = this.transition.getValue();
      if (!this.previousText.equals(this.currentText) && progress < CENTER_COMPLETION_THRESHOLD) {
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.previousText,
               centerX - fonts.get(textSize).stringWidth(this.previousText) / 2.0F,
               y + this.slideDistance * progress,
               this.multiplyAlpha(color, 1.0F - progress)
            );
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.currentText,
               centerX - fonts.get(textSize).stringWidth(this.currentText) / 2.0F,
               y - this.slideDistance * (1.0F - progress),
               this.multiplyAlpha(color, progress)
            );
      } else {
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.currentText,
               centerX - fonts.get(textSize).stringWidth(this.currentText) / 2.0F,
               y,
               color
            );
      }
   }

   public void renderRight(
      Fonts fonts,
      float textSize,
      String text,
      float rightX,
      float y,
      int color
   ) {
      this.updateText(fonts, text);
      float progress = this.transition.getValue();
      if (!this.previousText.equals(this.currentText) && progress < RIGHT_COMPLETION_THRESHOLD) {
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.previousText,
               rightX - fonts.get(textSize).stringWidth(this.previousText),
               y + this.slideDistance * progress,
               this.multiplyAlpha(color, 1.0F - progress)
            );
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.currentText,
               rightX - fonts.get(textSize).stringWidth(this.currentText),
               y - this.slideDistance * (1.0F - progress),
               this.multiplyAlpha(color, progress)
            );
      } else {
         fonts.get(textSize)
            .drawStringVerticallyCentered(
               this.currentText,
               rightX - fonts.get(textSize).stringWidth(this.currentText),
               y,
               color
            );
      }
   }
}
