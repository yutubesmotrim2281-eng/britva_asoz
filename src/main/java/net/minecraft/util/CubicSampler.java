package net.minecraft.util;

import net.minecraft.world.phys.Vec3;

public class CubicSampler {
   private static final int GAUSSIAN_SAMPLE_RADIUS = 2;
   private static final int GAUSSIAN_SAMPLE_BREADTH = 6;
   private static final double[] GAUSSIAN_SAMPLE_KERNEL = new double[]{0.0, 1.0, 4.0, 6.0, 4.0, 1.0, 0.0};

   private CubicSampler() {
   }

   public static Vec3 gaussianSampleVec3(Vec3 arg0_m1a674fa043b54715, CubicSampler.Vec3Fetcher arg1_m1a674fa043b54715) {
      int local2_1_m1a674fa043b54715 = Mth.floor(arg0_m1a674fa043b54715.x());
      int local3_2_m1a674fa043b54715 = Mth.floor(arg0_m1a674fa043b54715.y());
      int local4_3_m1a674fa043b54715 = Mth.floor(arg0_m1a674fa043b54715.z());
      double local5_4_m1a674fa043b54715 = arg0_m1a674fa043b54715.x() - local2_1_m1a674fa043b54715;
      double local7_5_m1a674fa043b54715 = arg0_m1a674fa043b54715.y() - local3_2_m1a674fa043b54715;
      double local9_6_m1a674fa043b54715 = arg0_m1a674fa043b54715.z() - local4_3_m1a674fa043b54715;
      double local11_7_m1a674fa043b54715 = 0.0;
      Vec3 local13_8_m1a674fa043b54715 = Vec3.ZERO;

      for (int local14_9_m1a674fa043b54715 = 0; local14_9_m1a674fa043b54715 < 6; local14_9_m1a674fa043b54715++) {
         double local15_10_m1a674fa043b54715 = Mth.lerp(
            local5_4_m1a674fa043b54715, GAUSSIAN_SAMPLE_KERNEL[local14_9_m1a674fa043b54715 + 1], GAUSSIAN_SAMPLE_KERNEL[local14_9_m1a674fa043b54715]
         );
         int local17_11_m1a674fa043b54715 = local2_1_m1a674fa043b54715 - 2 + local14_9_m1a674fa043b54715;

         for (int local18_12_m1a674fa043b54715 = 0; local18_12_m1a674fa043b54715 < 6; local18_12_m1a674fa043b54715++) {
            double local19_13_m1a674fa043b54715 = Mth.lerp(
               local7_5_m1a674fa043b54715, GAUSSIAN_SAMPLE_KERNEL[local18_12_m1a674fa043b54715 + 1], GAUSSIAN_SAMPLE_KERNEL[local18_12_m1a674fa043b54715]
            );
            int local21_14_m1a674fa043b54715 = local3_2_m1a674fa043b54715 - 2 + local18_12_m1a674fa043b54715;

            for (int local22_15_m1a674fa043b54715 = 0; local22_15_m1a674fa043b54715 < 6; local22_15_m1a674fa043b54715++) {
               double local23_16_m1a674fa043b54715 = Mth.lerp(
                  local9_6_m1a674fa043b54715, GAUSSIAN_SAMPLE_KERNEL[local22_15_m1a674fa043b54715 + 1], GAUSSIAN_SAMPLE_KERNEL[local22_15_m1a674fa043b54715]
               );
               int local25_17_m1a674fa043b54715 = local4_3_m1a674fa043b54715 - 2 + local22_15_m1a674fa043b54715;
               double local26_18_m1a674fa043b54715 = local15_10_m1a674fa043b54715 * local19_13_m1a674fa043b54715 * local23_16_m1a674fa043b54715;
               local11_7_m1a674fa043b54715 += local26_18_m1a674fa043b54715;
               local13_8_m1a674fa043b54715 = local13_8_m1a674fa043b54715.add(
                  arg1_m1a674fa043b54715.fetch(local17_11_m1a674fa043b54715, local21_14_m1a674fa043b54715, local25_17_m1a674fa043b54715)
                     .scale(local26_18_m1a674fa043b54715)
               );
            }
         }
      }

      return local13_8_m1a674fa043b54715.scale(1.0 / local11_7_m1a674fa043b54715);
   }

   @FunctionalInterface
   public interface Vec3Fetcher {
      Vec3 fetch(int var1, int var2, int var3);
   }
}
