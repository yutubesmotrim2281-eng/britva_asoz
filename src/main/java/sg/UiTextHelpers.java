package sg;

public final class UiTextHelpers {
   public static final float floatValue13 = 6.4F;
   public static final float floatValue14 = 6.2F;
   public static final float floatValue9 = 5.3F;
   public static final float floatValue11 = 9.6F;
   private static final float floatValue12 = 0.6F;
   private static final float floatValue10 = 0.63F;
   private static final float CENTER_BASELINE_FACTOR = 0.6F;
   private static final float DIGIT_ADVANCE_FACTOR = 0.63F;
   private static final float TEXT_SHADOW_BLUR = 1.6F;
   private static final float TEXT_SHADOW_ALPHA_FACTOR = 0.75F;
   private static final float TEXT_SHADOW_Y_OFFSET = 0.45F;
   private static final float ICON_SHADOW_BLUR = 1.6F;
   private static final float ICON_SHADOW_Y_OFFSET = 0.45F;
   private static final float ICON_SHADOW_ALPHA_FACTOR = 0.7F;

   private UiTextHelpers() {
   }

   public static boolean isDigit(char character) {
      return character >= '0' && character <= '9';
   }

   public static void renderShadowedText(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float baselineY,
      float fontSize,
      int color,
      float spacing
   ) {
      if (text != null && !text.isEmpty() && color >>> 24 != 0) {
         float previousBlur = backend.blur();
         backend.setBlur(previousBlur + TEXT_SHADOW_BLUR);
         int shadowAlpha = Math.round((color >>> 24) * TEXT_SHADOW_ALPHA_FACTOR);
         backend.drawText(
            text,
            x,
            baselineY + TEXT_SHADOW_Y_OFFSET,
            fontSize,
            shadowAlpha << 24,
            spacing
         );
         backend.setBlur(previousBlur);
         backend.drawText(
            text, x, baselineY, fontSize, color, spacing
         );
      }
   }

   public static float centerToBaselineY(float centerY, float fontSize) {
      return centerY - CENTER_BASELINE_FACTOR * fontSize;
   }

   public static void renderShadowedIcon(
      sg.UiRenderBackend backend,
      int iconCode,
      float x,
      float y,
      float size,
      int color
   ) {
      if (color >>> 24 != 0) {
         float previousBlur = backend.blur();
         backend.setBlur(previousBlur + ICON_SHADOW_BLUR);
         backend.drawIcon(
            iconCode,
            x,
            y + ICON_SHADOW_Y_OFFSET,
            size,
            Math.round((color >>> 24) * ICON_SHADOW_ALPHA_FACTOR) << 24
         );
         backend.setBlur(previousBlur);
         backend.drawIcon(iconCode, x, y, size, color);
      }
   }

   public static float measureTabularText(sg.UiRenderBackend backend, String text, float fontSize) {
      if (text != null && !text.isEmpty()) {
         float width = 0.0F;
         int runStart = 0;

         for (int charIndex = 0; charIndex < text.length(); charIndex++) {
            if (isDigit(text.charAt(charIndex))) {
               if (charIndex > runStart) {
                  width += backend.textWidth(
                     text.substring(runStart, charIndex), fontSize
                  );
               }

               width += digitAdvance(fontSize);
               runStart = charIndex + 1;
            }
         }

         if (runStart < text.length()) {
            width += backend.textWidth(text.substring(runStart), fontSize);
         }

         return width;
      } else {
         return 0.0F;
      }
   }

   public static String ellipsize(sg.UiRenderBackend backend, String text, float fontSize, float maxWidth) {
      if (text == null) {
         return "";
      }

      if (backend.textWidth(text, fontSize) <= maxWidth) {
         return text;
      }

      String trimmedText = text;

      while (
         trimmedText.length() > 1 && backend.textWidth(trimmedText + "…", fontSize) > maxWidth
      ) {
         trimmedText = trimmedText.substring(0, trimmedText.length() - 1);
      }

      return trimmedText.stripTrailing() + "…";
   }

   public static float digitAdvance(float fontSize) {
      return DIGIT_ADVANCE_FACTOR * fontSize;
   }

   public static void renderTabularText(
      sg.UiRenderBackend backend,
      String text,
      float x,
      float baselineY,
      float fontSize,
      int color
   ) {
      if (text != null && !text.isEmpty() && color >>> 24 != 0) {
         float cursorX = x;
         int runStart = 0;

         for (int charIndex = 0; charIndex < text.length(); charIndex++) {
            char character = text.charAt(charIndex);
            if (isDigit(character)) {
               if (charIndex > runStart) {
                  String nonDigitRun = text.substring(runStart, charIndex);
                  backend.drawText(
                     nonDigitRun, cursorX, baselineY, fontSize, color
                  );
                  cursorX += backend.textWidth(nonDigitRun, fontSize);
               }

               String digitText = String.valueOf(character);
               backend.drawText(
                  digitText,
                  cursorX
                     + (digitAdvance(fontSize) - backend.textWidth(digitText, fontSize)) / 2.0F,
                  baselineY,
                  fontSize,
                  color
               );
               cursorX += digitAdvance(fontSize);
               runStart = charIndex + 1;
            }
         }

         if (runStart < text.length()) {
            backend.drawText(
               text.substring(runStart),
               cursorX,
               baselineY,
               fontSize,
               color
            );
         }
      }
   }
}
