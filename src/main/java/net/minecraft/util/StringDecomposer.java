package net.minecraft.util;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

public class StringDecomposer {
   private static final char REPLACEMENT_CHAR = '�';
   private static final Optional<Object> STOP_ITERATION = Optional.of(Unit.INSTANCE);

   public static boolean iterate(String arg0_mecbacd8b350d928a, Style arg1_mecbacd8b350d928a, FormattedCharSink arg2_mecbacd8b350d928a) {
      int local3_1_mecbacd8b350d928a = arg0_mecbacd8b350d928a.length();

      for (int local4_2_mecbacd8b350d928a = 0; local4_2_mecbacd8b350d928a < local3_1_mecbacd8b350d928a; local4_2_mecbacd8b350d928a++) {
         char local5_3_mecbacd8b350d928a = arg0_mecbacd8b350d928a.charAt(local4_2_mecbacd8b350d928a);
         if (Character.isHighSurrogate(local5_3_mecbacd8b350d928a)) {
            if (local4_2_mecbacd8b350d928a + 1 >= local3_1_mecbacd8b350d928a) {
               if (!arg2_mecbacd8b350d928a.accept(local4_2_mecbacd8b350d928a, arg1_mecbacd8b350d928a, 65533)) {
                  return false;
               }
               break;
            }

            char local6_5_mecbacd8b350d928a = arg0_mecbacd8b350d928a.charAt(local4_2_mecbacd8b350d928a + 1);
            if (Character.isLowSurrogate(local6_5_mecbacd8b350d928a)) {
               if (!arg2_mecbacd8b350d928a.accept(
                  local4_2_mecbacd8b350d928a, arg1_mecbacd8b350d928a, Character.toCodePoint(local5_3_mecbacd8b350d928a, local6_5_mecbacd8b350d928a)
               )) {
                  return false;
               }

               local4_2_mecbacd8b350d928a++;
            } else if (!arg2_mecbacd8b350d928a.accept(local4_2_mecbacd8b350d928a, arg1_mecbacd8b350d928a, 65533)) {
               return false;
            }
         } else if (!feedChar(arg1_mecbacd8b350d928a, arg2_mecbacd8b350d928a, local4_2_mecbacd8b350d928a, local5_3_mecbacd8b350d928a)) {
            return false;
         }
      }

      return true;
   }

   public static String getPlainText(FormattedText arg0_mb69cdf91cf0f72f9) {
      StringBuilder local1_1_mb69cdf91cf0f72f9 = new StringBuilder();
      iterateFormatted(arg0_mb69cdf91cf0f72f9, Style.EMPTY, (arg1_mebfe755de32f5dfc, arg2_mebfe755de32f5dfc, arg3_mebfe755de32f5dfc) -> {
         local1_1_mb69cdf91cf0f72f9.appendCodePoint(arg3_mebfe755de32f5dfc);
         return true;
      });
      return local1_1_mb69cdf91cf0f72f9.toString();
   }

   public static boolean iterateFormatted(
      String arg0_m0d3379c194403082,
      int arg1_m0d3379c194403082,
      Style arg2_m0d3379c194403082,
      Style arg3_m0d3379c194403082,
      FormattedCharSink arg4_m0d3379c194403082
   ) {
      int local5_1_m0d3379c194403082 = arg0_m0d3379c194403082.length();
      Style local6_2_m0d3379c194403082 = arg2_m0d3379c194403082;

      for (int local7_3_m0d3379c194403082 = arg1_m0d3379c194403082; local7_3_m0d3379c194403082 < local5_1_m0d3379c194403082; local7_3_m0d3379c194403082++) {
         char local8_4_m0d3379c194403082 = arg0_m0d3379c194403082.charAt(local7_3_m0d3379c194403082);
         if (local8_4_m0d3379c194403082 == 167) {
            if (local7_3_m0d3379c194403082 + 1 >= local5_1_m0d3379c194403082) {
               break;
            }

            char local9_6_m0d3379c194403082 = arg0_m0d3379c194403082.charAt(local7_3_m0d3379c194403082 + 1);
            ChatFormatting local10_7_m0d3379c194403082 = ChatFormatting.getByCode(local9_6_m0d3379c194403082);
            if (local10_7_m0d3379c194403082 != null) {
               local6_2_m0d3379c194403082 = local10_7_m0d3379c194403082 == ChatFormatting.RESET
                  ? arg3_m0d3379c194403082
                  : local6_2_m0d3379c194403082.applyLegacyFormat(local10_7_m0d3379c194403082);
            }

            local7_3_m0d3379c194403082++;
         } else if (Character.isHighSurrogate(local8_4_m0d3379c194403082)) {
            if (local7_3_m0d3379c194403082 + 1 >= local5_1_m0d3379c194403082) {
               if (!arg4_m0d3379c194403082.accept(local7_3_m0d3379c194403082, local6_2_m0d3379c194403082, 65533)) {
                  return false;
               }
               break;
            }

            char local9_14_m0d3379c194403082 = arg0_m0d3379c194403082.charAt(local7_3_m0d3379c194403082 + 1);
            if (Character.isLowSurrogate(local9_14_m0d3379c194403082)) {
               if (!arg4_m0d3379c194403082.accept(
                  local7_3_m0d3379c194403082, local6_2_m0d3379c194403082, Character.toCodePoint(local8_4_m0d3379c194403082, local9_14_m0d3379c194403082)
               )) {
                  return false;
               }

               local7_3_m0d3379c194403082++;
            } else if (!arg4_m0d3379c194403082.accept(local7_3_m0d3379c194403082, local6_2_m0d3379c194403082, 65533)) {
               return false;
            }
         } else if (!feedChar(local6_2_m0d3379c194403082, arg4_m0d3379c194403082, local7_3_m0d3379c194403082, local8_4_m0d3379c194403082)) {
            return false;
         }
      }

      return true;
   }

   public static boolean iterateBackwards(String arg0_m98b10f107013682c, Style arg1_m98b10f107013682c, FormattedCharSink arg2_m98b10f107013682c) {
      int local3_1_m98b10f107013682c = arg0_m98b10f107013682c.length();

      for (int local4_2_m98b10f107013682c = local3_1_m98b10f107013682c - 1; local4_2_m98b10f107013682c >= 0; local4_2_m98b10f107013682c--) {
         char local5_3_m98b10f107013682c = arg0_m98b10f107013682c.charAt(local4_2_m98b10f107013682c);
         if (Character.isLowSurrogate(local5_3_m98b10f107013682c)) {
            if (local4_2_m98b10f107013682c - 1 < 0) {
               if (!arg2_m98b10f107013682c.accept(0, arg1_m98b10f107013682c, 65533)) {
                  return false;
               }
               break;
            }

            char local6_5_m98b10f107013682c = arg0_m98b10f107013682c.charAt(local4_2_m98b10f107013682c - 1);
            if (Character.isHighSurrogate(local6_5_m98b10f107013682c)) {
               if (!arg2_m98b10f107013682c.accept(
                  --local4_2_m98b10f107013682c, arg1_m98b10f107013682c, Character.toCodePoint(local6_5_m98b10f107013682c, local5_3_m98b10f107013682c)
               )) {
                  return false;
               }
            } else if (!arg2_m98b10f107013682c.accept(local4_2_m98b10f107013682c, arg1_m98b10f107013682c, 65533)) {
               return false;
            }
         } else if (!feedChar(arg1_m98b10f107013682c, arg2_m98b10f107013682c, local4_2_m98b10f107013682c, local5_3_m98b10f107013682c)) {
            return false;
         }
      }

      return true;
   }

   public static boolean iterateFormatted(String arg0_m74d4c44053428366, Style arg1_m74d4c44053428366, FormattedCharSink arg2_m74d4c44053428366) {
      return iterateFormatted(arg0_m74d4c44053428366, 0, arg1_m74d4c44053428366, arg2_m74d4c44053428366);
   }

   private static boolean feedChar(
      Style arg0_m4147f15e92058c1f, FormattedCharSink arg1_m4147f15e92058c1f, int arg2_m4147f15e92058c1f, char arg3_m4147f15e92058c1f
   ) {
      return Character.isSurrogate(arg3_m4147f15e92058c1f)
         ? arg1_m4147f15e92058c1f.accept(arg2_m4147f15e92058c1f, arg0_m4147f15e92058c1f, 65533)
         : arg1_m4147f15e92058c1f.accept(arg2_m4147f15e92058c1f, arg0_m4147f15e92058c1f, arg3_m4147f15e92058c1f);
   }

   public static boolean iterateFormatted(
      String arg0_m6a03cc31361a7c40, int arg1_m6a03cc31361a7c40, Style arg2_m6a03cc31361a7c40, FormattedCharSink arg3_m6a03cc31361a7c40
   ) {
      return iterateFormatted(arg0_m6a03cc31361a7c40, arg1_m6a03cc31361a7c40, arg2_m6a03cc31361a7c40, arg2_m6a03cc31361a7c40, arg3_m6a03cc31361a7c40);
   }

   public static boolean iterateFormatted(FormattedText arg0_m89a874770d7720f7, Style arg1_m89a874770d7720f7, FormattedCharSink arg2_m89a874770d7720f7) {
      return arg0_m89a874770d7720f7.visit(
            (arg1_md3d4842960d2e7ee, arg2_md3d4842960d2e7ee) -> iterateFormatted(arg2_md3d4842960d2e7ee, 0, arg1_md3d4842960d2e7ee, arg2_m89a874770d7720f7)
               ? Optional.empty()
               : STOP_ITERATION,
            arg1_m89a874770d7720f7
         )
         .isEmpty();
   }

   public static String filterBrokenSurrogates(String arg0_m7b9037d12cc18ee1) {
      StringBuilder local1_1_m7b9037d12cc18ee1 = new StringBuilder();
      iterate(arg0_m7b9037d12cc18ee1, Style.EMPTY, (arg1_m29e78ac5f1128d39, arg2_m29e78ac5f1128d39, arg3_m29e78ac5f1128d39) -> {
         local1_1_m7b9037d12cc18ee1.appendCodePoint(arg3_m29e78ac5f1128d39);
         return true;
      });
      return local1_1_m7b9037d12cc18ee1.toString();
   }
}
