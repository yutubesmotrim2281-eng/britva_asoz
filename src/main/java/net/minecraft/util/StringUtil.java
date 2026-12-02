package net.minecraft.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

public class StringUtil {
   private static final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");
   private static final Pattern LINE_PATTERN = Pattern.compile("\\r\\n|\\v");
   private static final Pattern LINE_END_PATTERN = Pattern.compile("(?:\\r\\n|\\v)$");

   public static boolean isAllowedChatCharacter(char arg0_m70459fc89732d665) {
      return arg0_m70459fc89732d665 != 167 && arg0_m70459fc89732d665 >= ' ' && arg0_m70459fc89732d665 != 127;
   }

   public static String filterText(String arg0_mf6f9810c01f712d0, boolean arg1_mf6f9810c01f712d0) {
      StringBuilder local2_1_mf6f9810c01f712d0 = new StringBuilder();

      for (char local6_3_mf6f9810c01f712d0 : arg0_mf6f9810c01f712d0.toCharArray()) {
         if (isAllowedChatCharacter(local6_3_mf6f9810c01f712d0)) {
            local2_1_mf6f9810c01f712d0.append(local6_3_mf6f9810c01f712d0);
         } else if (arg1_mf6f9810c01f712d0 && local6_3_mf6f9810c01f712d0 == '\n') {
            local2_1_mf6f9810c01f712d0.append(local6_3_mf6f9810c01f712d0);
         }
      }

      return local2_1_mf6f9810c01f712d0.toString();
   }

   public static String filterText(String arg0_mc316e78f0a273a66) {
      return filterText(arg0_mc316e78f0a273a66, false);
   }

   public static int lineCount(String arg0_mde600da09878c733) {
      if (arg0_mde600da09878c733.isEmpty()) {
         return 0;
      }

      Matcher local1_2_mde600da09878c733 = LINE_PATTERN.matcher(arg0_mde600da09878c733);
      int local2_3_mde600da09878c733 = 1;

      while (local1_2_mde600da09878c733.find()) {
         local2_3_mde600da09878c733++;
      }

      return local2_3_mde600da09878c733;
   }

   public static String trimChatMessage(String arg0_ma7474a7591fb8e2b) {
      return truncateStringIfNecessary(arg0_ma7474a7591fb8e2b, 256, false);
   }

   public static boolean isNullOrEmpty(@Nullable String arg0_m54aa1fe5eb1195ba) {
      return StringUtils.isEmpty(arg0_m54aa1fe5eb1195ba);
   }

   public static String stripColor(String arg0_me570902040b6b397) {
      return STRIP_COLOR_PATTERN.matcher(arg0_me570902040b6b397).replaceAll("");
   }

   public static String truncateStringIfNecessary(String arg0_m900e2d70a1dc9d26, int arg1_m900e2d70a1dc9d26, boolean arg2_m900e2d70a1dc9d26) {
      if (arg0_m900e2d70a1dc9d26.length() <= arg1_m900e2d70a1dc9d26) {
         return arg0_m900e2d70a1dc9d26;
      } else {
         return arg2_m900e2d70a1dc9d26 && arg1_m900e2d70a1dc9d26 > 3
            ? arg0_m900e2d70a1dc9d26.substring(0, arg1_m900e2d70a1dc9d26 - 3) + "..."
            : arg0_m900e2d70a1dc9d26.substring(0, arg1_m900e2d70a1dc9d26);
      }
   }

   public static String formatTickDuration(int arg0_m8a2628641c3dd918, float arg1_m8a2628641c3dd918) {
      int local2_1_m8a2628641c3dd918 = Mth.floor(arg0_m8a2628641c3dd918 / arg1_m8a2628641c3dd918);
      int local3_2_m8a2628641c3dd918 = local2_1_m8a2628641c3dd918 / 60;
      local2_1_m8a2628641c3dd918 %= 60;
      int local4_3_m8a2628641c3dd918 = local3_2_m8a2628641c3dd918 / 60;
      local3_2_m8a2628641c3dd918 %= 60;
      return local4_3_m8a2628641c3dd918 > 0
         ? String.format(Locale.ROOT, "%02d:%02d:%02d", local4_3_m8a2628641c3dd918, local3_2_m8a2628641c3dd918, local2_1_m8a2628641c3dd918)
         : String.format(Locale.ROOT, "%02d:%02d", local3_2_m8a2628641c3dd918, local2_1_m8a2628641c3dd918);
   }

   public static boolean endsWithNewLine(String arg0_m9b0c4d6e4d4e24ee) {
      return LINE_END_PATTERN.matcher(arg0_m9b0c4d6e4d4e24ee).find();
   }

   public static boolean isWhitespace(int arg0_mf5fe1a05fe24d947) {
      return Character.isWhitespace(arg0_mf5fe1a05fe24d947) || Character.isSpaceChar(arg0_mf5fe1a05fe24d947);
   }

   public static boolean isValidPlayerName(String arg0_m2ed61fea3cb506fe) {
      return arg0_m2ed61fea3cb506fe.length() > 16
         ? false
         : arg0_m2ed61fea3cb506fe.chars().filter(arg0_m3722b18511969880 -> arg0_m3722b18511969880 <= 32 || arg0_m3722b18511969880 >= 127).findAny().isEmpty();
   }

   public static boolean isBlank(@Nullable String arg0_m56463b279020d3a3) {
      return arg0_m56463b279020d3a3 != null && !arg0_m56463b279020d3a3.isEmpty() ? arg0_m56463b279020d3a3.chars().allMatch(StringUtil::isWhitespace) : true;
   }
}
