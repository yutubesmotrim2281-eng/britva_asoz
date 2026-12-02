package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SimplexNoise {
   protected static final int[][] GRADIENT = new int[][]{
      {1, 1, 0},
      {-1, 1, 0},
      {1, -1, 0},
      {-1, -1, 0},
      {1, 0, 1},
      {-1, 0, 1},
      {1, 0, -1},
      {-1, 0, -1},
      {0, 1, 1},
      {0, -1, 1},
      {0, 1, -1},
      {0, -1, -1},
      {1, 1, 0},
      {0, -1, 1},
      {-1, 1, 0},
      {0, -1, -1}
   };
   private static final double SQRT_3 = Math.sqrt(3.0);
   private static final double F2 = 0.5 * (SQRT_3 - 1.0);
   private static final double G2 = (3.0 - SQRT_3) / 6.0;
   private final int[] p = new int[512];
   public final double xo;
   public final double yo;
   public final double zo;

   private int p(int arg0_mba2aa12166e62284) {
      return this.p[arg0_mba2aa12166e62284 & 0xFF];
   }

   private double getCornerNoise3D(
      int arg0_mb93cce9ea7f962a1, double arg1_mb93cce9ea7f962a1, double arg2_mb93cce9ea7f962a1, double arg3_mb93cce9ea7f962a1, double arg4_mb93cce9ea7f962a1
   ) {
      double local10_1_mb93cce9ea7f962a1 = arg4_mb93cce9ea7f962a1
         - arg1_mb93cce9ea7f962a1 * arg1_mb93cce9ea7f962a1
         - arg2_mb93cce9ea7f962a1 * arg2_mb93cce9ea7f962a1
         - arg3_mb93cce9ea7f962a1 * arg3_mb93cce9ea7f962a1;
      double local12_2_mb93cce9ea7f962a1;
      if (local10_1_mb93cce9ea7f962a1 < 0.0) {
         local12_2_mb93cce9ea7f962a1 = 0.0;
      } else {
         local10_1_mb93cce9ea7f962a1 *= local10_1_mb93cce9ea7f962a1;
         local12_2_mb93cce9ea7f962a1 = local10_1_mb93cce9ea7f962a1
            * local10_1_mb93cce9ea7f962a1
            * dot(GRADIENT[arg0_mb93cce9ea7f962a1], arg1_mb93cce9ea7f962a1, arg2_mb93cce9ea7f962a1, arg3_mb93cce9ea7f962a1);
      }

      return local12_2_mb93cce9ea7f962a1;
   }

   public SimplexNoise(RandomSource arg0_mb43335dc44aef95f) {
      this.xo = arg0_mb43335dc44aef95f.nextDouble() * 256.0;
      this.yo = arg0_mb43335dc44aef95f.nextDouble() * 256.0;
      this.zo = arg0_mb43335dc44aef95f.nextDouble() * 256.0;
      int local2_1_mb43335dc44aef95f = 0;

      while (local2_1_mb43335dc44aef95f < 256) {
         this.p[local2_1_mb43335dc44aef95f] = local2_1_mb43335dc44aef95f++;
      }

      for (int local3_3_mb43335dc44aef95f = 0; local3_3_mb43335dc44aef95f < 256; local3_3_mb43335dc44aef95f++) {
         int local4_4_mb43335dc44aef95f = arg0_mb43335dc44aef95f.nextInt(256 - local3_3_mb43335dc44aef95f);
         int local5_5_mb43335dc44aef95f = this.p[local3_3_mb43335dc44aef95f];
         this.p[local3_3_mb43335dc44aef95f] = this.p[local4_4_mb43335dc44aef95f + local3_3_mb43335dc44aef95f];
         this.p[local4_4_mb43335dc44aef95f + local3_3_mb43335dc44aef95f] = local5_5_mb43335dc44aef95f;
      }
   }

   public double getValue(double arg0_m3ba48751e6034286, double arg1_m3ba48751e6034286) {
      double local5_1_m3ba48751e6034286 = (arg0_m3ba48751e6034286 + arg1_m3ba48751e6034286) * F2;
      int local7_2_m3ba48751e6034286 = Mth.floor(arg0_m3ba48751e6034286 + local5_1_m3ba48751e6034286);
      int local8_3_m3ba48751e6034286 = Mth.floor(arg1_m3ba48751e6034286 + local5_1_m3ba48751e6034286);
      double local9_4_m3ba48751e6034286 = (local7_2_m3ba48751e6034286 + local8_3_m3ba48751e6034286) * G2;
      double local11_5_m3ba48751e6034286 = local7_2_m3ba48751e6034286 - local9_4_m3ba48751e6034286;
      double local13_6_m3ba48751e6034286 = local8_3_m3ba48751e6034286 - local9_4_m3ba48751e6034286;
      double local15_7_m3ba48751e6034286 = arg0_m3ba48751e6034286 - local11_5_m3ba48751e6034286;
      double local17_8_m3ba48751e6034286 = arg1_m3ba48751e6034286 - local13_6_m3ba48751e6034286;
      int local19_9_m3ba48751e6034286;
      int local20_10_m3ba48751e6034286;
      if (local15_7_m3ba48751e6034286 > local17_8_m3ba48751e6034286) {
         local19_9_m3ba48751e6034286 = 1;
         local20_10_m3ba48751e6034286 = 0;
      } else {
         local19_9_m3ba48751e6034286 = 0;
         local20_10_m3ba48751e6034286 = 1;
      }

      double local21_14_m3ba48751e6034286 = local15_7_m3ba48751e6034286 - local19_9_m3ba48751e6034286 + G2;
      double local23_15_m3ba48751e6034286 = local17_8_m3ba48751e6034286 - local20_10_m3ba48751e6034286 + G2;
      double local25_16_m3ba48751e6034286 = local15_7_m3ba48751e6034286 - 1.0 + 2.0 * G2;
      double local27_17_m3ba48751e6034286 = local17_8_m3ba48751e6034286 - 1.0 + 2.0 * G2;
      int local29_18_m3ba48751e6034286 = local7_2_m3ba48751e6034286 & 0xFF;
      int local30_19_m3ba48751e6034286 = local8_3_m3ba48751e6034286 & 0xFF;
      int local31_20_m3ba48751e6034286 = this.p(local29_18_m3ba48751e6034286 + this.p(local30_19_m3ba48751e6034286)) % 12;
      int local32_21_m3ba48751e6034286 = this.p(
            local29_18_m3ba48751e6034286 + local19_9_m3ba48751e6034286 + this.p(local30_19_m3ba48751e6034286 + local20_10_m3ba48751e6034286)
         )
         % 12;
      int local33_22_m3ba48751e6034286 = this.p(local29_18_m3ba48751e6034286 + 1 + this.p(local30_19_m3ba48751e6034286 + 1)) % 12;
      double local34_23_m3ba48751e6034286 = this.getCornerNoise3D(
         local31_20_m3ba48751e6034286, local15_7_m3ba48751e6034286, local17_8_m3ba48751e6034286, 0.0, 0.5
      );
      double local36_24_m3ba48751e6034286 = this.getCornerNoise3D(
         local32_21_m3ba48751e6034286, local21_14_m3ba48751e6034286, local23_15_m3ba48751e6034286, 0.0, 0.5
      );
      double local38_25_m3ba48751e6034286 = this.getCornerNoise3D(
         local33_22_m3ba48751e6034286, local25_16_m3ba48751e6034286, local27_17_m3ba48751e6034286, 0.0, 0.5
      );
      return 70.0 * (local34_23_m3ba48751e6034286 + local36_24_m3ba48751e6034286 + local38_25_m3ba48751e6034286);
   }

   protected static double dot(int[] arg0_m5cee7bcc2f3d3688, double arg1_m5cee7bcc2f3d3688, double arg2_m5cee7bcc2f3d3688, double arg3_m5cee7bcc2f3d3688) {
      return arg0_m5cee7bcc2f3d3688[0] * arg1_m5cee7bcc2f3d3688
         + arg0_m5cee7bcc2f3d3688[1] * arg2_m5cee7bcc2f3d3688
         + arg0_m5cee7bcc2f3d3688[2] * arg3_m5cee7bcc2f3d3688;
   }

   public double getValue(double arg0_meab3b2650e79cba4, double arg1_meab3b2650e79cba4, double arg2_meab3b2650e79cba4) {
      double local7_1_meab3b2650e79cba4 = 0.3333333333333333;
      double local9_2_meab3b2650e79cba4 = (arg0_meab3b2650e79cba4 + arg1_meab3b2650e79cba4 + arg2_meab3b2650e79cba4) * 0.3333333333333333;
      int local11_3_meab3b2650e79cba4 = Mth.floor(arg0_meab3b2650e79cba4 + local9_2_meab3b2650e79cba4);
      int local12_4_meab3b2650e79cba4 = Mth.floor(arg1_meab3b2650e79cba4 + local9_2_meab3b2650e79cba4);
      int local13_5_meab3b2650e79cba4 = Mth.floor(arg2_meab3b2650e79cba4 + local9_2_meab3b2650e79cba4);
      double local14_6_meab3b2650e79cba4 = 0.16666666666666666;
      double local16_7_meab3b2650e79cba4 = (local11_3_meab3b2650e79cba4 + local12_4_meab3b2650e79cba4 + local13_5_meab3b2650e79cba4) * 0.16666666666666666;
      double local18_8_meab3b2650e79cba4 = local11_3_meab3b2650e79cba4 - local16_7_meab3b2650e79cba4;
      double local20_9_meab3b2650e79cba4 = local12_4_meab3b2650e79cba4 - local16_7_meab3b2650e79cba4;
      double local22_10_meab3b2650e79cba4 = local13_5_meab3b2650e79cba4 - local16_7_meab3b2650e79cba4;
      double local24_11_meab3b2650e79cba4 = arg0_meab3b2650e79cba4 - local18_8_meab3b2650e79cba4;
      double local26_12_meab3b2650e79cba4 = arg1_meab3b2650e79cba4 - local20_9_meab3b2650e79cba4;
      double local28_13_meab3b2650e79cba4 = arg2_meab3b2650e79cba4 - local22_10_meab3b2650e79cba4;
      int local30_14_meab3b2650e79cba4;
      int local31_15_meab3b2650e79cba4;
      int local32_16_meab3b2650e79cba4;
      int local33_17_meab3b2650e79cba4;
      int local34_18_meab3b2650e79cba4;
      int local35_19_meab3b2650e79cba4;
      if (local24_11_meab3b2650e79cba4 >= local26_12_meab3b2650e79cba4) {
         if (local26_12_meab3b2650e79cba4 >= local28_13_meab3b2650e79cba4) {
            local30_14_meab3b2650e79cba4 = 1;
            local31_15_meab3b2650e79cba4 = 0;
            local32_16_meab3b2650e79cba4 = 0;
            local33_17_meab3b2650e79cba4 = 1;
            local34_18_meab3b2650e79cba4 = 1;
            local35_19_meab3b2650e79cba4 = 0;
         } else if (local24_11_meab3b2650e79cba4 >= local28_13_meab3b2650e79cba4) {
            local30_14_meab3b2650e79cba4 = 1;
            local31_15_meab3b2650e79cba4 = 0;
            local32_16_meab3b2650e79cba4 = 0;
            local33_17_meab3b2650e79cba4 = 1;
            local34_18_meab3b2650e79cba4 = 0;
            local35_19_meab3b2650e79cba4 = 1;
         } else {
            local30_14_meab3b2650e79cba4 = 0;
            local31_15_meab3b2650e79cba4 = 0;
            local32_16_meab3b2650e79cba4 = 1;
            local33_17_meab3b2650e79cba4 = 1;
            local34_18_meab3b2650e79cba4 = 0;
            local35_19_meab3b2650e79cba4 = 1;
         }
      } else if (local26_12_meab3b2650e79cba4 < local28_13_meab3b2650e79cba4) {
         local30_14_meab3b2650e79cba4 = 0;
         local31_15_meab3b2650e79cba4 = 0;
         local32_16_meab3b2650e79cba4 = 1;
         local33_17_meab3b2650e79cba4 = 0;
         local34_18_meab3b2650e79cba4 = 1;
         local35_19_meab3b2650e79cba4 = 1;
      } else if (local24_11_meab3b2650e79cba4 < local28_13_meab3b2650e79cba4) {
         local30_14_meab3b2650e79cba4 = 0;
         local31_15_meab3b2650e79cba4 = 1;
         local32_16_meab3b2650e79cba4 = 0;
         local33_17_meab3b2650e79cba4 = 0;
         local34_18_meab3b2650e79cba4 = 1;
         local35_19_meab3b2650e79cba4 = 1;
      } else {
         local30_14_meab3b2650e79cba4 = 0;
         local31_15_meab3b2650e79cba4 = 1;
         local32_16_meab3b2650e79cba4 = 0;
         local33_17_meab3b2650e79cba4 = 1;
         local34_18_meab3b2650e79cba4 = 1;
         local35_19_meab3b2650e79cba4 = 0;
      }

      double local36_55_meab3b2650e79cba4 = local24_11_meab3b2650e79cba4 - local30_14_meab3b2650e79cba4 + 0.16666666666666666;
      double local38_56_meab3b2650e79cba4 = local26_12_meab3b2650e79cba4 - local31_15_meab3b2650e79cba4 + 0.16666666666666666;
      double local40_57_meab3b2650e79cba4 = local28_13_meab3b2650e79cba4 - local32_16_meab3b2650e79cba4 + 0.16666666666666666;
      double local42_58_meab3b2650e79cba4 = local24_11_meab3b2650e79cba4 - local33_17_meab3b2650e79cba4 + 0.3333333333333333;
      double local44_59_meab3b2650e79cba4 = local26_12_meab3b2650e79cba4 - local34_18_meab3b2650e79cba4 + 0.3333333333333333;
      double local46_60_meab3b2650e79cba4 = local28_13_meab3b2650e79cba4 - local35_19_meab3b2650e79cba4 + 0.3333333333333333;
      double local48_61_meab3b2650e79cba4 = local24_11_meab3b2650e79cba4 - 1.0 + 0.5;
      double local50_62_meab3b2650e79cba4 = local26_12_meab3b2650e79cba4 - 1.0 + 0.5;
      double local52_63_meab3b2650e79cba4 = local28_13_meab3b2650e79cba4 - 1.0 + 0.5;
      int local54_64_meab3b2650e79cba4 = local11_3_meab3b2650e79cba4 & 0xFF;
      int local55_65_meab3b2650e79cba4 = local12_4_meab3b2650e79cba4 & 0xFF;
      int local56_66_meab3b2650e79cba4 = local13_5_meab3b2650e79cba4 & 0xFF;
      int local57_67_meab3b2650e79cba4 = this.p(local54_64_meab3b2650e79cba4 + this.p(local55_65_meab3b2650e79cba4 + this.p(local56_66_meab3b2650e79cba4)))
         % 12;
      int local58_68_meab3b2650e79cba4 = this.p(
            local54_64_meab3b2650e79cba4
               + local30_14_meab3b2650e79cba4
               + this.p(local55_65_meab3b2650e79cba4 + local31_15_meab3b2650e79cba4 + this.p(local56_66_meab3b2650e79cba4 + local32_16_meab3b2650e79cba4))
         )
         % 12;
      int local59_69_meab3b2650e79cba4 = this.p(
            local54_64_meab3b2650e79cba4
               + local33_17_meab3b2650e79cba4
               + this.p(local55_65_meab3b2650e79cba4 + local34_18_meab3b2650e79cba4 + this.p(local56_66_meab3b2650e79cba4 + local35_19_meab3b2650e79cba4))
         )
         % 12;
      int local60_70_meab3b2650e79cba4 = this.p(
            local54_64_meab3b2650e79cba4 + 1 + this.p(local55_65_meab3b2650e79cba4 + 1 + this.p(local56_66_meab3b2650e79cba4 + 1))
         )
         % 12;
      double local61_71_meab3b2650e79cba4 = this.getCornerNoise3D(
         local57_67_meab3b2650e79cba4, local24_11_meab3b2650e79cba4, local26_12_meab3b2650e79cba4, local28_13_meab3b2650e79cba4, 0.6
      );
      double local63_72_meab3b2650e79cba4 = this.getCornerNoise3D(
         local58_68_meab3b2650e79cba4, local36_55_meab3b2650e79cba4, local38_56_meab3b2650e79cba4, local40_57_meab3b2650e79cba4, 0.6
      );
      double local65_73_meab3b2650e79cba4 = this.getCornerNoise3D(
         local59_69_meab3b2650e79cba4, local42_58_meab3b2650e79cba4, local44_59_meab3b2650e79cba4, local46_60_meab3b2650e79cba4, 0.6
      );
      double local67_74_meab3b2650e79cba4 = this.getCornerNoise3D(
         local60_70_meab3b2650e79cba4, local48_61_meab3b2650e79cba4, local50_62_meab3b2650e79cba4, local52_63_meab3b2650e79cba4, 0.6
      );
      return 32.0 * (local61_71_meab3b2650e79cba4 + local63_72_meab3b2650e79cba4 + local65_73_meab3b2650e79cba4 + local67_74_meab3b2650e79cba4);
   }
}
