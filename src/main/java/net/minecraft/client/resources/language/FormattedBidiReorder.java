package net.minecraft.client.resources.language;

import com.google.common.collect.Lists;
import com.ibm.icu.lang.UCharacter;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.Bidi;
import com.ibm.icu.text.BidiRun;
import java.util.List;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.SubStringSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FormattedBidiReorder {
   public static FormattedCharSequence reorder(FormattedText arg0_m3ce93ceeaa821365, boolean arg1_m3ce93ceeaa821365) {
      SubStringSource local2_1_m3ce93ceeaa821365 = SubStringSource.create(arg0_m3ce93ceeaa821365, UCharacter::getMirror, FormattedBidiReorder::shape);
      Bidi local3_4_m3ce93ceeaa821365 = new Bidi(local2_1_m3ce93ceeaa821365.getPlainText(), arg1_m3ce93ceeaa821365 ? 127 : 126);
      local3_4_m3ce93ceeaa821365.setReorderingMode(0);
      List<FormattedCharSequence> local4_5_m3ce93ceeaa821365 = Lists.newArrayList();
      int local5_6_m3ce93ceeaa821365 = local3_4_m3ce93ceeaa821365.countRuns();

      for (int local6_7_m3ce93ceeaa821365 = 0; local6_7_m3ce93ceeaa821365 < local5_6_m3ce93ceeaa821365; local6_7_m3ce93ceeaa821365++) {
         BidiRun local7_8_m3ce93ceeaa821365 = local3_4_m3ce93ceeaa821365.getVisualRun(local6_7_m3ce93ceeaa821365);
         local4_5_m3ce93ceeaa821365.addAll(
            local2_1_m3ce93ceeaa821365.substring(
               local7_8_m3ce93ceeaa821365.getStart(), local7_8_m3ce93ceeaa821365.getLength(), local7_8_m3ce93ceeaa821365.isOddRun()
            )
         );
      }

      return FormattedCharSequence.composite(local4_5_m3ce93ceeaa821365);
   }

   private static String shape(String arg0_mbc8b50de11c98fb8) {
      try {
         return new ArabicShaping(8).shape(arg0_mbc8b50de11c98fb8);
      } catch (Exception local1_3_mbc8b50de11c98fb8) {
         return arg0_mbc8b50de11c98fb8;
      }
   }
}
