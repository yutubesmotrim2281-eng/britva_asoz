package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class MarsagliaPolarGaussian {
   public final RandomSource randomSource;
   private double nextNextGaussian;
   private boolean haveNextNextGaussian;

   public double nextGaussian() {
      if (this.haveNextNextGaussian) {
         this.haveNextNextGaussian = false;
         return this.nextNextGaussian;
      }

      double local1_2_m5110d48c00f9c863;
      double local3_3_m5110d48c00f9c863;
      double local5_4_m5110d48c00f9c863;
      do {
         local1_2_m5110d48c00f9c863 = 2.0 * this.randomSource.nextDouble() - 1.0;
         local3_3_m5110d48c00f9c863 = 2.0 * this.randomSource.nextDouble() - 1.0;
         local5_4_m5110d48c00f9c863 = Mth.square(local1_2_m5110d48c00f9c863) + Mth.square(local3_3_m5110d48c00f9c863);
      } while (local5_4_m5110d48c00f9c863 >= 1.0 || local5_4_m5110d48c00f9c863 == 0.0);

      double local7_5_m5110d48c00f9c863 = Math.sqrt(-2.0 * Math.log(local5_4_m5110d48c00f9c863) / local5_4_m5110d48c00f9c863);
      this.nextNextGaussian = local3_3_m5110d48c00f9c863 * local7_5_m5110d48c00f9c863;
      this.haveNextNextGaussian = true;
      return local1_2_m5110d48c00f9c863 * local7_5_m5110d48c00f9c863;
   }

   public MarsagliaPolarGaussian(RandomSource arg0_mef5ea93c19fb3c88) {
      this.randomSource = arg0_mef5ea93c19fb3c88;
   }

   public void reset() {
      this.haveNextNextGaussian = false;
   }
}
