package net.minecraft.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public class ByIdMap {
   public static <T> IntFunction<T> continuous(
      ToIntFunction<T> arg0_mecc991ec7c0bcd52, T[] arg1_mecc991ec7c0bcd52, ByIdMap.OutOfBoundsStrategy arg2_mecc991ec7c0bcd52
   ) {
      T[] local3_1_mecc991ec7c0bcd52 = createSortedArray(arg0_mecc991ec7c0bcd52, arg1_mecc991ec7c0bcd52);
      int local4_2_mecc991ec7c0bcd52 = local3_1_mecc991ec7c0bcd52.length;

      return switch (arg2_mecc991ec7c0bcd52) {
         case ZERO -> {
            T local5_5_mecc991ec7c0bcd52 = local3_1_mecc991ec7c0bcd52[0];
            yield arg3_m4cdb854a9aef9ed8 -> arg3_m4cdb854a9aef9ed8 >= 0 && arg3_m4cdb854a9aef9ed8 < local4_2_mecc991ec7c0bcd52
               ? local3_1_mecc991ec7c0bcd52[arg3_m4cdb854a9aef9ed8]
               : local5_5_mecc991ec7c0bcd52;
         }
         case WRAP -> arg2_mb76f79d973066357 -> local3_1_mecc991ec7c0bcd52[Mth.positiveModulo(arg2_mb76f79d973066357, local4_2_mecc991ec7c0bcd52)];
         case CLAMP -> arg2_m5ca03ccbc3224b6d -> local3_1_mecc991ec7c0bcd52[Mth.clamp(arg2_m5ca03ccbc3224b6d, 0, local4_2_mecc991ec7c0bcd52 - 1)];
      };
   }

   private static <T> T[] createSortedArray(ToIntFunction<T> arg0_me8da793c90f47892, T[] arg1_me8da793c90f47892) {
      int local2_1_me8da793c90f47892 = arg1_me8da793c90f47892.length;
      if (local2_1_me8da793c90f47892 == 0) {
         throw new IllegalArgumentException("Empty value list");
      }

      T[] local3_3_me8da793c90f47892 = (T[])arg1_me8da793c90f47892.clone();
      Arrays.fill(local3_3_me8da793c90f47892, null);

      for (T local7_5_me8da793c90f47892 : arg1_me8da793c90f47892) {
         int local8_6_me8da793c90f47892 = arg0_me8da793c90f47892.applyAsInt(local7_5_me8da793c90f47892);
         if (local8_6_me8da793c90f47892 < 0 || local8_6_me8da793c90f47892 >= local2_1_me8da793c90f47892) {
            throw new IllegalArgumentException(
               "Values are not continous, found index " + local8_6_me8da793c90f47892 + " for value " + local7_5_me8da793c90f47892
            );
         }

         T local9_9_me8da793c90f47892 = local3_3_me8da793c90f47892[local8_6_me8da793c90f47892];
         if (local9_9_me8da793c90f47892 != null) {
            throw new IllegalArgumentException(
               "Duplicate entry on id " + local8_6_me8da793c90f47892 + ": current=" + local7_5_me8da793c90f47892 + ", previous=" + local9_9_me8da793c90f47892
            );
         }

         local3_3_me8da793c90f47892[local8_6_me8da793c90f47892] = local7_5_me8da793c90f47892;
      }

      for (int local4_13_me8da793c90f47892 = 0; local4_13_me8da793c90f47892 < local2_1_me8da793c90f47892; local4_13_me8da793c90f47892++) {
         if (local3_3_me8da793c90f47892[local4_13_me8da793c90f47892] == null) {
            throw new IllegalArgumentException("Missing value at index: " + local4_13_me8da793c90f47892);
         }
      }

      return local3_3_me8da793c90f47892;
   }

   private static <T> IntFunction<T> createMap(ToIntFunction<T> arg0_mf2026b17bca1ff92, T[] arg1_mf2026b17bca1ff92) {
      if (arg1_mf2026b17bca1ff92.length == 0) {
         throw new IllegalArgumentException("Empty value list");
      }

      Int2ObjectMap<T> local2_2_mf2026b17bca1ff92 = new Int2ObjectOpenHashMap<>();

      for (T local6_4_mf2026b17bca1ff92 : arg1_mf2026b17bca1ff92) {
         int local7_5_mf2026b17bca1ff92 = arg0_mf2026b17bca1ff92.applyAsInt(local6_4_mf2026b17bca1ff92);
         T local8_6_mf2026b17bca1ff92 = local2_2_mf2026b17bca1ff92.put(local7_5_mf2026b17bca1ff92, local6_4_mf2026b17bca1ff92);
         if (local8_6_mf2026b17bca1ff92 != null) {
            throw new IllegalArgumentException(
               "Duplicate entry on id " + local7_5_mf2026b17bca1ff92 + ": current=" + local6_4_mf2026b17bca1ff92 + ", previous=" + local8_6_mf2026b17bca1ff92
            );
         }
      }

      return local2_2_mf2026b17bca1ff92;
   }

   public static <T> IntFunction<T> sparse(ToIntFunction<T> arg0_m4ce93a72383e530c, T[] arg1_m4ce93a72383e530c, T arg2_m4ce93a72383e530c) {
      IntFunction<T> local3_1_m4ce93a72383e530c = createMap(arg0_m4ce93a72383e530c, arg1_m4ce93a72383e530c);
      return arg2_m561880b083860b2b -> Objects.requireNonNullElse(local3_1_m4ce93a72383e530c.apply(arg2_m561880b083860b2b), arg2_m4ce93a72383e530c);
   }

   public enum OutOfBoundsStrategy {
      ZERO,
      WRAP,
      CLAMP;
   }
}
