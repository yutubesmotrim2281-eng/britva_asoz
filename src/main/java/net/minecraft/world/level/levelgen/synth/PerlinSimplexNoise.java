package net.minecraft.world.level.levelgen.synth;

import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class PerlinSimplexNoise {
   private final SimplexNoise[] noiseLevels;
   private final double highestFreqValueFactor;
   private final double highestFreqInputFactor;

   public double getValue(double arg0_m5bc0ec7c1ec917ac, double arg1_m5bc0ec7c1ec917ac, boolean arg2_m5bc0ec7c1ec917ac) {
      double local6_1_m5bc0ec7c1ec917ac = 0.0;
      double local8_2_m5bc0ec7c1ec917ac = this.highestFreqInputFactor;
      double local10_3_m5bc0ec7c1ec917ac = this.highestFreqValueFactor;

      for (SimplexNoise local15_5_m5bc0ec7c1ec917ac : this.noiseLevels) {
         if (local15_5_m5bc0ec7c1ec917ac != null) {
            local6_1_m5bc0ec7c1ec917ac += local15_5_m5bc0ec7c1ec917ac.getValue(
                  arg0_m5bc0ec7c1ec917ac * local8_2_m5bc0ec7c1ec917ac + (arg2_m5bc0ec7c1ec917ac ? local15_5_m5bc0ec7c1ec917ac.xo : 0.0),
                  arg1_m5bc0ec7c1ec917ac * local8_2_m5bc0ec7c1ec917ac + (arg2_m5bc0ec7c1ec917ac ? local15_5_m5bc0ec7c1ec917ac.yo : 0.0)
               )
               * local10_3_m5bc0ec7c1ec917ac;
         }

         local8_2_m5bc0ec7c1ec917ac /= 2.0;
         local10_3_m5bc0ec7c1ec917ac *= 2.0;
      }

      return local6_1_m5bc0ec7c1ec917ac;
   }

   private PerlinSimplexNoise(RandomSource arg0_mf6233ba5d7ad6eb8, IntSortedSet arg1_mf6233ba5d7ad6eb8) {
      if (arg1_mf6233ba5d7ad6eb8.isEmpty()) {
         throw new IllegalArgumentException("Need some octaves!");
      }

      int local3_2_mf6233ba5d7ad6eb8 = -arg1_mf6233ba5d7ad6eb8.firstInt();
      int local4_3_mf6233ba5d7ad6eb8 = arg1_mf6233ba5d7ad6eb8.lastInt();
      int local5_4_mf6233ba5d7ad6eb8 = local3_2_mf6233ba5d7ad6eb8 + local4_3_mf6233ba5d7ad6eb8 + 1;
      if (local5_4_mf6233ba5d7ad6eb8 < 1) {
         throw new IllegalArgumentException("Total number of octaves needs to be >= 1");
      }

      SimplexNoise local6_6_mf6233ba5d7ad6eb8 = new SimplexNoise(arg0_mf6233ba5d7ad6eb8);
      int local7_7_mf6233ba5d7ad6eb8 = local4_3_mf6233ba5d7ad6eb8;
      this.noiseLevels = new SimplexNoise[local5_4_mf6233ba5d7ad6eb8];
      if (local4_3_mf6233ba5d7ad6eb8 >= 0 && local4_3_mf6233ba5d7ad6eb8 < local5_4_mf6233ba5d7ad6eb8 && arg1_mf6233ba5d7ad6eb8.contains(0)) {
         this.noiseLevels[local4_3_mf6233ba5d7ad6eb8] = local6_6_mf6233ba5d7ad6eb8;
      }

      for (int local8_9_mf6233ba5d7ad6eb8 = local4_3_mf6233ba5d7ad6eb8 + 1;
         local8_9_mf6233ba5d7ad6eb8 < local5_4_mf6233ba5d7ad6eb8;
         local8_9_mf6233ba5d7ad6eb8++
      ) {
         if (local8_9_mf6233ba5d7ad6eb8 >= 0 && arg1_mf6233ba5d7ad6eb8.contains(local7_7_mf6233ba5d7ad6eb8 - local8_9_mf6233ba5d7ad6eb8)) {
            this.noiseLevels[local8_9_mf6233ba5d7ad6eb8] = new SimplexNoise(arg0_mf6233ba5d7ad6eb8);
         } else {
            arg0_mf6233ba5d7ad6eb8.consumeCount(262);
         }
      }

      if (local4_3_mf6233ba5d7ad6eb8 > 0) {
         long local8_13_mf6233ba5d7ad6eb8 = (long)(
            local6_6_mf6233ba5d7ad6eb8.getValue(local6_6_mf6233ba5d7ad6eb8.xo, local6_6_mf6233ba5d7ad6eb8.yo, local6_6_mf6233ba5d7ad6eb8.zo) * 9.223372E18F
         );
         RandomSource local10_14_mf6233ba5d7ad6eb8 = new WorldgenRandom(new LegacyRandomSource(local8_13_mf6233ba5d7ad6eb8));

         for (int local11_15_mf6233ba5d7ad6eb8 = local7_7_mf6233ba5d7ad6eb8 - 1; local11_15_mf6233ba5d7ad6eb8 >= 0; local11_15_mf6233ba5d7ad6eb8--) {
            if (local11_15_mf6233ba5d7ad6eb8 < local5_4_mf6233ba5d7ad6eb8
               && arg1_mf6233ba5d7ad6eb8.contains(local7_7_mf6233ba5d7ad6eb8 - local11_15_mf6233ba5d7ad6eb8)) {
               this.noiseLevels[local11_15_mf6233ba5d7ad6eb8] = new SimplexNoise(local10_14_mf6233ba5d7ad6eb8);
            } else {
               local10_14_mf6233ba5d7ad6eb8.consumeCount(262);
            }
         }
      }

      this.highestFreqInputFactor = Math.pow(2.0, local4_3_mf6233ba5d7ad6eb8);
      this.highestFreqValueFactor = 1.0 / (Math.pow(2.0, local5_4_mf6233ba5d7ad6eb8) - 1.0);
   }

   public PerlinSimplexNoise(RandomSource arg0_m917a21f0977ba268, List<Integer> arg1_m917a21f0977ba268) {
      this(arg0_m917a21f0977ba268, new IntRBTreeSet(arg1_m917a21f0977ba268));
   }
}
