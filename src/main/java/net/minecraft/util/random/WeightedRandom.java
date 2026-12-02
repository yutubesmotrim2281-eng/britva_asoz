package net.minecraft.util.random;

import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.util.RandomSource;

public class WeightedRandom {
   public static <T extends WeightedEntry> Optional<T> getRandomItem(RandomSource arg0_m818dabfbce59b5fa, List<T> arg1_m818dabfbce59b5fa) {
      return getRandomItem(arg0_m818dabfbce59b5fa, arg1_m818dabfbce59b5fa, getTotalWeight(arg1_m818dabfbce59b5fa));
   }

   private WeightedRandom() {
   }

   public static <T extends WeightedEntry> Optional<T> getWeightedItem(List<T> arg0_m91c6e16e29857805, int arg1_m91c6e16e29857805) {
      for (T local3_2_m91c6e16e29857805 : arg0_m91c6e16e29857805) {
         arg1_m91c6e16e29857805 -= local3_2_m91c6e16e29857805.getWeight().asInt();
         if (arg1_m91c6e16e29857805 < 0) {
            return Optional.of(local3_2_m91c6e16e29857805);
         }
      }

      return Optional.empty();
   }

   public static <T extends WeightedEntry> Optional<T> getRandomItem(
      RandomSource arg0_m60ff1067baaa9268, List<T> arg1_m60ff1067baaa9268, int arg2_m60ff1067baaa9268
   ) {
      if (arg2_m60ff1067baaa9268 < 0) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("Negative total weight in getRandomItem"));
      }

      if (arg2_m60ff1067baaa9268 == 0) {
         return Optional.empty();
      }

      int local3_3_m60ff1067baaa9268 = arg0_m60ff1067baaa9268.nextInt(arg2_m60ff1067baaa9268);
      return getWeightedItem(arg1_m60ff1067baaa9268, local3_3_m60ff1067baaa9268);
   }

   public static int getTotalWeight(List<? extends WeightedEntry> arg0_mde0932aa62101af7) {
      long local1_1_mde0932aa62101af7 = 0L;

      for (WeightedEntry local4_3_mde0932aa62101af7 : arg0_mde0932aa62101af7) {
         local1_1_mde0932aa62101af7 += local4_3_mde0932aa62101af7.getWeight().asInt();
      }

      if (local1_1_mde0932aa62101af7 > 2147483647L) {
         throw new IllegalArgumentException("Sum of weights must be <= 2147483647");
      } else {
         return (int)local1_1_mde0932aa62101af7;
      }
   }
}
