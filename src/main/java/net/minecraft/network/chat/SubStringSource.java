package net.minecraft.network.chat;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;

public class SubStringSource {
   private final String plainText;
   private final List<Style> charStyles;
   private final Int2IntFunction reverseCharModifier;

   public String getPlainText() {
      return this.plainText;
   }

   public List<FormattedCharSequence> substring(int arg0_m6b0ab1ff2dcdd0c1, int arg1_m6b0ab1ff2dcdd0c1, boolean arg2_m6b0ab1ff2dcdd0c1) {
      if (arg1_m6b0ab1ff2dcdd0c1 == 0) {
         return ImmutableList.of();
      }

      List<FormattedCharSequence> local4_2_m6b0ab1ff2dcdd0c1 = Lists.newArrayList();
      Style local5_3_m6b0ab1ff2dcdd0c1 = this.charStyles.get(arg0_m6b0ab1ff2dcdd0c1);
      int local6_4_m6b0ab1ff2dcdd0c1 = arg0_m6b0ab1ff2dcdd0c1;

      for (int local7_5_m6b0ab1ff2dcdd0c1 = 1; local7_5_m6b0ab1ff2dcdd0c1 < arg1_m6b0ab1ff2dcdd0c1; local7_5_m6b0ab1ff2dcdd0c1++) {
         int local8_6_m6b0ab1ff2dcdd0c1 = arg0_m6b0ab1ff2dcdd0c1 + local7_5_m6b0ab1ff2dcdd0c1;
         Style local9_7_m6b0ab1ff2dcdd0c1 = this.charStyles.get(local8_6_m6b0ab1ff2dcdd0c1);
         if (!local9_7_m6b0ab1ff2dcdd0c1.equals(local5_3_m6b0ab1ff2dcdd0c1)) {
            String local10_8_m6b0ab1ff2dcdd0c1 = this.plainText.substring(local6_4_m6b0ab1ff2dcdd0c1, local8_6_m6b0ab1ff2dcdd0c1);
            local4_2_m6b0ab1ff2dcdd0c1.add(
               arg2_m6b0ab1ff2dcdd0c1
                  ? FormattedCharSequence.backward(local10_8_m6b0ab1ff2dcdd0c1, local5_3_m6b0ab1ff2dcdd0c1, this.reverseCharModifier)
                  : FormattedCharSequence.forward(local10_8_m6b0ab1ff2dcdd0c1, local5_3_m6b0ab1ff2dcdd0c1)
            );
            local5_3_m6b0ab1ff2dcdd0c1 = local9_7_m6b0ab1ff2dcdd0c1;
            local6_4_m6b0ab1ff2dcdd0c1 = local8_6_m6b0ab1ff2dcdd0c1;
         }
      }

      if (local6_4_m6b0ab1ff2dcdd0c1 < arg0_m6b0ab1ff2dcdd0c1 + arg1_m6b0ab1ff2dcdd0c1) {
         String local7_13_m6b0ab1ff2dcdd0c1 = this.plainText.substring(local6_4_m6b0ab1ff2dcdd0c1, arg0_m6b0ab1ff2dcdd0c1 + arg1_m6b0ab1ff2dcdd0c1);
         local4_2_m6b0ab1ff2dcdd0c1.add(
            arg2_m6b0ab1ff2dcdd0c1
               ? FormattedCharSequence.backward(local7_13_m6b0ab1ff2dcdd0c1, local5_3_m6b0ab1ff2dcdd0c1, this.reverseCharModifier)
               : FormattedCharSequence.forward(local7_13_m6b0ab1ff2dcdd0c1, local5_3_m6b0ab1ff2dcdd0c1)
         );
      }

      return arg2_m6b0ab1ff2dcdd0c1 ? Lists.reverse(local4_2_m6b0ab1ff2dcdd0c1) : local4_2_m6b0ab1ff2dcdd0c1;
   }

   public static SubStringSource create(FormattedText arg0_md765763ca646ec68) {
      return create(arg0_md765763ca646ec68, arg0_mb0fb9a2a645b436c -> arg0_mb0fb9a2a645b436c, arg0_m385afd3208342569 -> arg0_m385afd3208342569);
   }

   public static SubStringSource create(
      FormattedText arg0_mc7c69372e4ccb5ab, Int2IntFunction arg1_mc7c69372e4ccb5ab, UnaryOperator<String> arg2_mc7c69372e4ccb5ab
   ) {
      StringBuilder local3_1_mc7c69372e4ccb5ab = new StringBuilder();
      List<Style> local4_2_mc7c69372e4ccb5ab = Lists.newArrayList();
      arg0_mc7c69372e4ccb5ab.visit(
         (arg2_m7087e8a6faba21c5, arg3_m7087e8a6faba21c5) -> {
            StringDecomposer.iterateFormatted(
               arg3_m7087e8a6faba21c5, arg2_m7087e8a6faba21c5, (arg2_m358846e0b2b978cb, arg3_m358846e0b2b978cb, arg4_m358846e0b2b978cb) -> {
                  local3_1_mc7c69372e4ccb5ab.appendCodePoint(arg4_m358846e0b2b978cb);
                  int local5_1_m358846e0b2b978cb = Character.charCount(arg4_m358846e0b2b978cb);

                  for (int local6_2_m358846e0b2b978cb = 0; local6_2_m358846e0b2b978cb < local5_1_m358846e0b2b978cb; local6_2_m358846e0b2b978cb++) {
                     local4_2_mc7c69372e4ccb5ab.add(arg3_m358846e0b2b978cb);
                  }

                  return true;
               }
            );
            return Optional.empty();
         },
         Style.EMPTY
      );
      return new SubStringSource(arg2_mc7c69372e4ccb5ab.apply(local3_1_mc7c69372e4ccb5ab.toString()), local4_2_mc7c69372e4ccb5ab, arg1_mc7c69372e4ccb5ab);
   }

   private SubStringSource(String arg0_md5d2637ed541be3a, List<Style> arg1_md5d2637ed541be3a, Int2IntFunction arg2_md5d2637ed541be3a) {
      this.plainText = arg0_md5d2637ed541be3a;
      this.charStyles = ImmutableList.copyOf(arg1_md5d2637ed541be3a);
      this.reverseCharModifier = arg2_md5d2637ed541be3a;
   }
}
