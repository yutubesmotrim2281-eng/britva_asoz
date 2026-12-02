package net.minecraft.util.random;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import org.slf4j.Logger;

public class Weight {
   public static final Codec<Weight> CODEC = Codec.INT.xmap(Weight::of, Weight::asInt);
   private static final Weight ONE = new Weight(1);
   private static final Logger LOGGER = LogUtils.getLogger();
   private final int value;

   @Override
   public boolean equals(Object arg0_mb90289785e8de4e8) {
      return this == arg0_mb90289785e8de4e8 ? true : arg0_mb90289785e8de4e8 instanceof Weight && this.value == ((Weight)arg0_mb90289785e8de4e8).value;
   }

   @Override
   public int hashCode() {
      return Integer.hashCode(this.value);
   }

   @Override
   public String toString() {
      return Integer.toString(this.value);
   }

   private Weight(int arg0_meb2af76551c83516) {
      this.value = arg0_meb2af76551c83516;
   }

   public int asInt() {
      return this.value;
   }

   private static void validateWeight(int arg0_m59f45be19e0cccca) {
      if (arg0_m59f45be19e0cccca < 0) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("Weight should be >= 0"));
      }

      if (arg0_m59f45be19e0cccca == 0 && SharedConstants.IS_RUNNING_IN_IDE) {
         LOGGER.warn("Found 0 weight, make sure this is intentional!");
      }
   }

   public static Weight of(int arg0_mc61734c86f8fb68c) {
      if (arg0_mc61734c86f8fb68c == 1) {
         return ONE;
      }

      validateWeight(arg0_mc61734c86f8fb68c);
      return new Weight(arg0_mc61734c86f8fb68c);
   }
}
