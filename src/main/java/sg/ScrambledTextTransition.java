package sg;

import java.util.Random;
import net.minecraft.Util;

public final class ScrambledTextTransition {
   private static final char[] SCRAMBLE_ALPHABET = sg.ScrambledTextTransition.SCRAMBLE_CHARACTERS.toCharArray();
   private static final Random random = new Random();
   private static final long вО = 35L;
   private static String previousText = "";
   private static String targetText = "";
   private static long startedAtMillis;
   private static long durationMillis;
   private static final long MILLIS_PER_CHARACTER = 35L;
   private static final String SCRAMBLE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789#$%&@!";

   public static void reset() {
      previousText = "";
      targetText = "";
      durationMillis = 0L;
   }

   public static String update(String text) {
      String nextText = text == null ? "" : text;
      if (!nextText.equals(targetText)) {
         previousText = targetText;
         targetText = nextText;
         durationMillis = !previousText.isEmpty() && !targetText.isEmpty() ? MILLIS_PER_CHARACTER * Math.max(1, Math.max(previousText.length(), targetText.length())) : 0L;
         startedAtMillis = Util.getMillis();
      }

      if (durationMillis <= 0L) {
         return targetText;
      }

      float progress = (float)(Util.getMillis() - startedAtMillis) / (float)durationMillis;
      if (progress >= 1.0F) {
         durationMillis = 0L;
         return targetText;
      }

      if (progress <= 0.0F) {
         return previousText;
      }

      int displayLength = Math.round(previousText.length() + (targetText.length() - previousText.length()) * progress);
      int revealedCharacters = (int)Math.floor(progress * targetText.length());
      StringBuilder result = new StringBuilder(displayLength);

      for (int charIndex = 0; charIndex < displayLength; charIndex++) {
         if (charIndex < revealedCharacters && charIndex < targetText.length()) {
            result.append(targetText.charAt(charIndex));
         } else {
            result.append(SCRAMBLE_ALPHABET[random.nextInt(SCRAMBLE_ALPHABET.length)]);
         }
      }

      return result.toString();
   }

   private ScrambledTextTransition() {
   }
}
