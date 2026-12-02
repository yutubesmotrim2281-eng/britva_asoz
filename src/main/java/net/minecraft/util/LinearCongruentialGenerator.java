package net.minecraft.util;

public class LinearCongruentialGenerator {
   private static final long MULTIPLIER = 6364136223846793005L;
   private static final long INCREMENT = 1442695040888963407L;

   public static long next(long arg0_m5dddd3ff1b88653b, long arg1_m5dddd3ff1b88653b) {
      arg0_m5dddd3ff1b88653b *= arg0_m5dddd3ff1b88653b * 6364136223846793005L + 1442695040888963407L;
      return arg0_m5dddd3ff1b88653b + arg1_m5dddd3ff1b88653b;
   }
}
