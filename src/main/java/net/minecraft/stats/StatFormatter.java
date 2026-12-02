package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.Util;

public interface StatFormatter {
   DecimalFormat DECIMAL_FORMAT = Util.make(
      new DecimalFormat("########0.00"),
      arg0_m2ca8c41f8212d864 -> arg0_m2ca8c41f8212d864.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
   );
   StatFormatter DEFAULT = NumberFormat.getIntegerInstance(Locale.US)::format;
   StatFormatter DIVIDE_BY_TEN = arg0_m674e507140aa58fd -> DECIMAL_FORMAT.format(arg0_m674e507140aa58fd * 0.1);
   StatFormatter DISTANCE = arg0_meb6c41efffea0a6f -> {
      double local1_1_meb6c41efffea0a6f = arg0_meb6c41efffea0a6f / 100.0;
      double local3_2_meb6c41efffea0a6f = local1_1_meb6c41efffea0a6f / 1000.0;
      if (local3_2_meb6c41efffea0a6f > 0.5) {
         return DECIMAL_FORMAT.format(local3_2_meb6c41efffea0a6f) + " km";
      } else {
         return local1_1_meb6c41efffea0a6f > 0.5 ? DECIMAL_FORMAT.format(local1_1_meb6c41efffea0a6f) + " m" : arg0_meb6c41efffea0a6f + " cm";
      }
   };
   StatFormatter TIME = arg0_m9a24569c2c7a1105 -> {
      double local1_1_m9a24569c2c7a1105 = arg0_m9a24569c2c7a1105 / 20.0;
      double local3_2_m9a24569c2c7a1105 = local1_1_m9a24569c2c7a1105 / 60.0;
      double local5_3_m9a24569c2c7a1105 = local3_2_m9a24569c2c7a1105 / 60.0;
      double local7_4_m9a24569c2c7a1105 = local5_3_m9a24569c2c7a1105 / 24.0;
      double local9_5_m9a24569c2c7a1105 = local7_4_m9a24569c2c7a1105 / 365.0;
      if (local9_5_m9a24569c2c7a1105 > 0.5) {
         return DECIMAL_FORMAT.format(local9_5_m9a24569c2c7a1105) + " y";
      } else if (local7_4_m9a24569c2c7a1105 > 0.5) {
         return DECIMAL_FORMAT.format(local7_4_m9a24569c2c7a1105) + " d";
      } else if (local5_3_m9a24569c2c7a1105 > 0.5) {
         return DECIMAL_FORMAT.format(local5_3_m9a24569c2c7a1105) + " h";
      } else {
         return local3_2_m9a24569c2c7a1105 > 0.5 ? DECIMAL_FORMAT.format(local3_2_m9a24569c2c7a1105) + " min" : local1_1_m9a24569c2c7a1105 + " s";
      }
   };

   String format(int var1);
}
