package net.minecraft.commands.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;

public record StringTemplate(List<String> segments, List<String> variables) {
   public static StringTemplate fromString(String arg0_mc18d846cfe3e8319, int arg1_mc18d846cfe3e8319) {
      Builder<String> local2_1_mc18d846cfe3e8319 = ImmutableList.builder();
      Builder<String> local3_2_mc18d846cfe3e8319 = ImmutableList.builder();
      int local4_3_mc18d846cfe3e8319 = arg0_mc18d846cfe3e8319.length();
      int local5_4_mc18d846cfe3e8319 = 0;
      int local6_5_mc18d846cfe3e8319 = arg0_mc18d846cfe3e8319.indexOf(36);

      while (local6_5_mc18d846cfe3e8319 != -1) {
         if (local6_5_mc18d846cfe3e8319 != local4_3_mc18d846cfe3e8319 - 1 && arg0_mc18d846cfe3e8319.charAt(local6_5_mc18d846cfe3e8319 + 1) == '(') {
            local2_1_mc18d846cfe3e8319.add(arg0_mc18d846cfe3e8319.substring(local5_4_mc18d846cfe3e8319, local6_5_mc18d846cfe3e8319));
            int local7_6_mc18d846cfe3e8319 = arg0_mc18d846cfe3e8319.indexOf(41, local6_5_mc18d846cfe3e8319 + 1);
            if (local7_6_mc18d846cfe3e8319 == -1) {
               throw new IllegalArgumentException("Unterminated macro variable in macro '" + arg0_mc18d846cfe3e8319 + "' on line " + arg1_mc18d846cfe3e8319);
            }

            String local8_8_mc18d846cfe3e8319 = arg0_mc18d846cfe3e8319.substring(local6_5_mc18d846cfe3e8319 + 2, local7_6_mc18d846cfe3e8319);
            if (!isValidVariableName(local8_8_mc18d846cfe3e8319)) {
               throw new IllegalArgumentException("Invalid macro variable name '" + local8_8_mc18d846cfe3e8319 + "' on line " + arg1_mc18d846cfe3e8319);
            }

            local3_2_mc18d846cfe3e8319.add(local8_8_mc18d846cfe3e8319);
            local5_4_mc18d846cfe3e8319 = local7_6_mc18d846cfe3e8319 + 1;
            local6_5_mc18d846cfe3e8319 = arg0_mc18d846cfe3e8319.indexOf(36, local5_4_mc18d846cfe3e8319);
         } else {
            local6_5_mc18d846cfe3e8319 = arg0_mc18d846cfe3e8319.indexOf(36, local6_5_mc18d846cfe3e8319 + 1);
         }
      }

      if (local5_4_mc18d846cfe3e8319 == 0) {
         throw new IllegalArgumentException("Macro without variables on line " + arg1_mc18d846cfe3e8319);
      }

      if (local5_4_mc18d846cfe3e8319 != local4_3_mc18d846cfe3e8319) {
         local2_1_mc18d846cfe3e8319.add(arg0_mc18d846cfe3e8319.substring(local5_4_mc18d846cfe3e8319));
      }

      return new StringTemplate(local2_1_mc18d846cfe3e8319.build(), local3_2_mc18d846cfe3e8319.build());
   }

   private static boolean isValidVariableName(String arg0_m41cbe93e7a28a81a) {
      for (int local1_1_m41cbe93e7a28a81a = 0; local1_1_m41cbe93e7a28a81a < arg0_m41cbe93e7a28a81a.length(); local1_1_m41cbe93e7a28a81a++) {
         char local2_2_m41cbe93e7a28a81a = arg0_m41cbe93e7a28a81a.charAt(local1_1_m41cbe93e7a28a81a);
         if (!Character.isLetterOrDigit(local2_2_m41cbe93e7a28a81a) && local2_2_m41cbe93e7a28a81a != '_') {
            return false;
         }
      }

      return true;
   }

   public String substitute(List<String> arg0_ma7c5c3c82c04a331) {
      StringBuilder local2_1_ma7c5c3c82c04a331 = new StringBuilder();

      for (int local3_2_ma7c5c3c82c04a331 = 0; local3_2_ma7c5c3c82c04a331 < this.variables.size(); local3_2_ma7c5c3c82c04a331++) {
         local2_1_ma7c5c3c82c04a331.append(this.segments.get(local3_2_ma7c5c3c82c04a331)).append(arg0_ma7c5c3c82c04a331.get(local3_2_ma7c5c3c82c04a331));
         CommandFunction.checkCommandLineLength(local2_1_ma7c5c3c82c04a331);
      }

      if (this.segments.size() > this.variables.size()) {
         local2_1_ma7c5c3c82c04a331.append(this.segments.get(this.segments.size() - 1));
      }

      CommandFunction.checkCommandLineLength(local2_1_ma7c5c3c82c04a331);
      return local2_1_ma7c5c3c82c04a331.toString();
   }
}
