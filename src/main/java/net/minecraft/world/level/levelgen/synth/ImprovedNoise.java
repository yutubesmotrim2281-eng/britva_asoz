package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class ImprovedNoise {
   private static final float SHIFT_UP_EPSILON = 1.0E-7F;
   private final byte[] p;
   public final double xo;
   public final double yo;
   public final double zo;

   private double sampleWithDerivative(
      int arg0_mc5a66530b84b79f8,
      int arg1_mc5a66530b84b79f8,
      int arg2_mc5a66530b84b79f8,
      double arg3_mc5a66530b84b79f8,
      double arg4_mc5a66530b84b79f8,
      double arg5_mc5a66530b84b79f8,
      double[] arg6_mc5a66530b84b79f8
   ) {
      int local11_1_mc5a66530b84b79f8 = this.p(arg0_mc5a66530b84b79f8);
      int local12_2_mc5a66530b84b79f8 = this.p(arg0_mc5a66530b84b79f8 + 1);
      int local13_3_mc5a66530b84b79f8 = this.p(local11_1_mc5a66530b84b79f8 + arg1_mc5a66530b84b79f8);
      int local14_4_mc5a66530b84b79f8 = this.p(local11_1_mc5a66530b84b79f8 + arg1_mc5a66530b84b79f8 + 1);
      int local15_5_mc5a66530b84b79f8 = this.p(local12_2_mc5a66530b84b79f8 + arg1_mc5a66530b84b79f8);
      int local16_6_mc5a66530b84b79f8 = this.p(local12_2_mc5a66530b84b79f8 + arg1_mc5a66530b84b79f8 + 1);
      int local17_7_mc5a66530b84b79f8 = this.p(local13_3_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8);
      int local18_8_mc5a66530b84b79f8 = this.p(local15_5_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8);
      int local19_9_mc5a66530b84b79f8 = this.p(local14_4_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8);
      int local20_10_mc5a66530b84b79f8 = this.p(local16_6_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8);
      int local21_11_mc5a66530b84b79f8 = this.p(local13_3_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8 + 1);
      int local22_12_mc5a66530b84b79f8 = this.p(local15_5_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8 + 1);
      int local23_13_mc5a66530b84b79f8 = this.p(local14_4_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8 + 1);
      int local24_14_mc5a66530b84b79f8 = this.p(local16_6_mc5a66530b84b79f8 + arg2_mc5a66530b84b79f8 + 1);
      int[] local25_15_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local17_7_mc5a66530b84b79f8 & 15];
      int[] local26_16_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local18_8_mc5a66530b84b79f8 & 15];
      int[] local27_17_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local19_9_mc5a66530b84b79f8 & 15];
      int[] local28_18_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local20_10_mc5a66530b84b79f8 & 15];
      int[] local29_19_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local21_11_mc5a66530b84b79f8 & 15];
      int[] local30_20_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local22_12_mc5a66530b84b79f8 & 15];
      int[] local31_21_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local23_13_mc5a66530b84b79f8 & 15];
      int[] local32_22_mc5a66530b84b79f8 = SimplexNoise.GRADIENT[local24_14_mc5a66530b84b79f8 & 15];
      double local33_23_mc5a66530b84b79f8 = SimplexNoise.dot(
         local25_15_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8, arg4_mc5a66530b84b79f8, arg5_mc5a66530b84b79f8
      );
      double local35_24_mc5a66530b84b79f8 = SimplexNoise.dot(
         local26_16_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8 - 1.0, arg4_mc5a66530b84b79f8, arg5_mc5a66530b84b79f8
      );
      double local37_25_mc5a66530b84b79f8 = SimplexNoise.dot(
         local27_17_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8, arg4_mc5a66530b84b79f8 - 1.0, arg5_mc5a66530b84b79f8
      );
      double local39_26_mc5a66530b84b79f8 = SimplexNoise.dot(
         local28_18_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8 - 1.0, arg4_mc5a66530b84b79f8 - 1.0, arg5_mc5a66530b84b79f8
      );
      double local41_27_mc5a66530b84b79f8 = SimplexNoise.dot(
         local29_19_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8, arg4_mc5a66530b84b79f8, arg5_mc5a66530b84b79f8 - 1.0
      );
      double local43_28_mc5a66530b84b79f8 = SimplexNoise.dot(
         local30_20_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8 - 1.0, arg4_mc5a66530b84b79f8, arg5_mc5a66530b84b79f8 - 1.0
      );
      double local45_29_mc5a66530b84b79f8 = SimplexNoise.dot(
         local31_21_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8, arg4_mc5a66530b84b79f8 - 1.0, arg5_mc5a66530b84b79f8 - 1.0
      );
      double local47_30_mc5a66530b84b79f8 = SimplexNoise.dot(
         local32_22_mc5a66530b84b79f8, arg3_mc5a66530b84b79f8 - 1.0, arg4_mc5a66530b84b79f8 - 1.0, arg5_mc5a66530b84b79f8 - 1.0
      );
      double local49_31_mc5a66530b84b79f8 = Mth.smoothstep(arg3_mc5a66530b84b79f8);
      double local51_32_mc5a66530b84b79f8 = Mth.smoothstep(arg4_mc5a66530b84b79f8);
      double local53_33_mc5a66530b84b79f8 = Mth.smoothstep(arg5_mc5a66530b84b79f8);
      double local55_34_mc5a66530b84b79f8 = Mth.lerp3(
         local49_31_mc5a66530b84b79f8,
         local51_32_mc5a66530b84b79f8,
         local53_33_mc5a66530b84b79f8,
         local25_15_mc5a66530b84b79f8[0],
         local26_16_mc5a66530b84b79f8[0],
         local27_17_mc5a66530b84b79f8[0],
         local28_18_mc5a66530b84b79f8[0],
         local29_19_mc5a66530b84b79f8[0],
         local30_20_mc5a66530b84b79f8[0],
         local31_21_mc5a66530b84b79f8[0],
         local32_22_mc5a66530b84b79f8[0]
      );
      double local57_35_mc5a66530b84b79f8 = Mth.lerp3(
         local49_31_mc5a66530b84b79f8,
         local51_32_mc5a66530b84b79f8,
         local53_33_mc5a66530b84b79f8,
         local25_15_mc5a66530b84b79f8[1],
         local26_16_mc5a66530b84b79f8[1],
         local27_17_mc5a66530b84b79f8[1],
         local28_18_mc5a66530b84b79f8[1],
         local29_19_mc5a66530b84b79f8[1],
         local30_20_mc5a66530b84b79f8[1],
         local31_21_mc5a66530b84b79f8[1],
         local32_22_mc5a66530b84b79f8[1]
      );
      double local59_36_mc5a66530b84b79f8 = Mth.lerp3(
         local49_31_mc5a66530b84b79f8,
         local51_32_mc5a66530b84b79f8,
         local53_33_mc5a66530b84b79f8,
         local25_15_mc5a66530b84b79f8[2],
         local26_16_mc5a66530b84b79f8[2],
         local27_17_mc5a66530b84b79f8[2],
         local28_18_mc5a66530b84b79f8[2],
         local29_19_mc5a66530b84b79f8[2],
         local30_20_mc5a66530b84b79f8[2],
         local31_21_mc5a66530b84b79f8[2],
         local32_22_mc5a66530b84b79f8[2]
      );
      double local61_37_mc5a66530b84b79f8 = Mth.lerp2(
         local51_32_mc5a66530b84b79f8,
         local53_33_mc5a66530b84b79f8,
         local35_24_mc5a66530b84b79f8 - local33_23_mc5a66530b84b79f8,
         local39_26_mc5a66530b84b79f8 - local37_25_mc5a66530b84b79f8,
         local43_28_mc5a66530b84b79f8 - local41_27_mc5a66530b84b79f8,
         local47_30_mc5a66530b84b79f8 - local45_29_mc5a66530b84b79f8
      );
      double local63_38_mc5a66530b84b79f8 = Mth.lerp2(
         local53_33_mc5a66530b84b79f8,
         local49_31_mc5a66530b84b79f8,
         local37_25_mc5a66530b84b79f8 - local33_23_mc5a66530b84b79f8,
         local45_29_mc5a66530b84b79f8 - local41_27_mc5a66530b84b79f8,
         local39_26_mc5a66530b84b79f8 - local35_24_mc5a66530b84b79f8,
         local47_30_mc5a66530b84b79f8 - local43_28_mc5a66530b84b79f8
      );
      double local65_39_mc5a66530b84b79f8 = Mth.lerp2(
         local49_31_mc5a66530b84b79f8,
         local51_32_mc5a66530b84b79f8,
         local41_27_mc5a66530b84b79f8 - local33_23_mc5a66530b84b79f8,
         local43_28_mc5a66530b84b79f8 - local35_24_mc5a66530b84b79f8,
         local45_29_mc5a66530b84b79f8 - local37_25_mc5a66530b84b79f8,
         local47_30_mc5a66530b84b79f8 - local39_26_mc5a66530b84b79f8
      );
      double local67_40_mc5a66530b84b79f8 = Mth.smoothstepDerivative(arg3_mc5a66530b84b79f8);
      double local69_41_mc5a66530b84b79f8 = Mth.smoothstepDerivative(arg4_mc5a66530b84b79f8);
      double local71_42_mc5a66530b84b79f8 = Mth.smoothstepDerivative(arg5_mc5a66530b84b79f8);
      double local73_43_mc5a66530b84b79f8 = local55_34_mc5a66530b84b79f8 + local67_40_mc5a66530b84b79f8 * local61_37_mc5a66530b84b79f8;
      double local75_44_mc5a66530b84b79f8 = local57_35_mc5a66530b84b79f8 + local69_41_mc5a66530b84b79f8 * local63_38_mc5a66530b84b79f8;
      double local77_45_mc5a66530b84b79f8 = local59_36_mc5a66530b84b79f8 + local71_42_mc5a66530b84b79f8 * local65_39_mc5a66530b84b79f8;
      arg6_mc5a66530b84b79f8[0] += local73_43_mc5a66530b84b79f8;
      arg6_mc5a66530b84b79f8[1] += local75_44_mc5a66530b84b79f8;
      arg6_mc5a66530b84b79f8[2] += local77_45_mc5a66530b84b79f8;
      return Mth.lerp3(
         local49_31_mc5a66530b84b79f8,
         local51_32_mc5a66530b84b79f8,
         local53_33_mc5a66530b84b79f8,
         local33_23_mc5a66530b84b79f8,
         local35_24_mc5a66530b84b79f8,
         local37_25_mc5a66530b84b79f8,
         local39_26_mc5a66530b84b79f8,
         local41_27_mc5a66530b84b79f8,
         local43_28_mc5a66530b84b79f8,
         local45_29_mc5a66530b84b79f8,
         local47_30_mc5a66530b84b79f8
      );
   }

   private static double gradDot(int arg0_m7a91166f3c4c2bc8, double arg1_m7a91166f3c4c2bc8, double arg2_m7a91166f3c4c2bc8, double arg3_m7a91166f3c4c2bc8) {
      return SimplexNoise.dot(SimplexNoise.GRADIENT[arg0_m7a91166f3c4c2bc8 & 15], arg1_m7a91166f3c4c2bc8, arg2_m7a91166f3c4c2bc8, arg3_m7a91166f3c4c2bc8);
   }

   @VisibleForTesting
   public void parityConfigString(StringBuilder arg0_md586ef77554e5dc7) {
      NoiseUtils.parityNoiseOctaveConfigString(arg0_md586ef77554e5dc7, this.xo, this.yo, this.zo, this.p);
   }

   public double noise(double arg0_mf5f8d640c279d0af, double arg1_mf5f8d640c279d0af, double arg2_mf5f8d640c279d0af) {
      return this.noise(arg0_mf5f8d640c279d0af, arg1_mf5f8d640c279d0af, arg2_mf5f8d640c279d0af, 0.0, 0.0);
   }

   public double noiseWithDerivative(
      double arg0_m2a7a086b0d0db829, double arg1_m2a7a086b0d0db829, double arg2_m2a7a086b0d0db829, double[] arg3_m2a7a086b0d0db829
   ) {
      double local8_1_m2a7a086b0d0db829 = arg0_m2a7a086b0d0db829 + this.xo;
      double local10_2_m2a7a086b0d0db829 = arg1_m2a7a086b0d0db829 + this.yo;
      double local12_3_m2a7a086b0d0db829 = arg2_m2a7a086b0d0db829 + this.zo;
      int local14_4_m2a7a086b0d0db829 = Mth.floor(local8_1_m2a7a086b0d0db829);
      int local15_5_m2a7a086b0d0db829 = Mth.floor(local10_2_m2a7a086b0d0db829);
      int local16_6_m2a7a086b0d0db829 = Mth.floor(local12_3_m2a7a086b0d0db829);
      double local17_7_m2a7a086b0d0db829 = local8_1_m2a7a086b0d0db829 - local14_4_m2a7a086b0d0db829;
      double local19_8_m2a7a086b0d0db829 = local10_2_m2a7a086b0d0db829 - local15_5_m2a7a086b0d0db829;
      double local21_9_m2a7a086b0d0db829 = local12_3_m2a7a086b0d0db829 - local16_6_m2a7a086b0d0db829;
      return this.sampleWithDerivative(
         local14_4_m2a7a086b0d0db829,
         local15_5_m2a7a086b0d0db829,
         local16_6_m2a7a086b0d0db829,
         local17_7_m2a7a086b0d0db829,
         local19_8_m2a7a086b0d0db829,
         local21_9_m2a7a086b0d0db829,
         arg3_m2a7a086b0d0db829
      );
   }

   @Deprecated
   public double noise(
      double arg0_m1df0ac0ba2279084, double arg1_m1df0ac0ba2279084, double arg2_m1df0ac0ba2279084, double arg3_m1df0ac0ba2279084, double arg4_m1df0ac0ba2279084
   ) {
      double local11_1_m1df0ac0ba2279084 = arg0_m1df0ac0ba2279084 + this.xo;
      double local13_2_m1df0ac0ba2279084 = arg1_m1df0ac0ba2279084 + this.yo;
      double local15_3_m1df0ac0ba2279084 = arg2_m1df0ac0ba2279084 + this.zo;
      int local17_4_m1df0ac0ba2279084 = Mth.floor(local11_1_m1df0ac0ba2279084);
      int local18_5_m1df0ac0ba2279084 = Mth.floor(local13_2_m1df0ac0ba2279084);
      int local19_6_m1df0ac0ba2279084 = Mth.floor(local15_3_m1df0ac0ba2279084);
      double local20_7_m1df0ac0ba2279084 = local11_1_m1df0ac0ba2279084 - local17_4_m1df0ac0ba2279084;
      double local22_8_m1df0ac0ba2279084 = local13_2_m1df0ac0ba2279084 - local18_5_m1df0ac0ba2279084;
      double local24_9_m1df0ac0ba2279084 = local15_3_m1df0ac0ba2279084 - local19_6_m1df0ac0ba2279084;
      double local26_13_m1df0ac0ba2279084;
      if (arg3_m1df0ac0ba2279084 != 0.0) {
         double local28_10_m1df0ac0ba2279084;
         if (arg4_m1df0ac0ba2279084 >= 0.0 && arg4_m1df0ac0ba2279084 < local22_8_m1df0ac0ba2279084) {
            local28_10_m1df0ac0ba2279084 = arg4_m1df0ac0ba2279084;
         } else {
            local28_10_m1df0ac0ba2279084 = local22_8_m1df0ac0ba2279084;
         }

         local26_13_m1df0ac0ba2279084 = Mth.floor(local28_10_m1df0ac0ba2279084 / arg3_m1df0ac0ba2279084 + 1.0E-7F) * arg3_m1df0ac0ba2279084;
      } else {
         local26_13_m1df0ac0ba2279084 = 0.0;
      }

      return this.sampleAndLerp(
         local17_4_m1df0ac0ba2279084,
         local18_5_m1df0ac0ba2279084,
         local19_6_m1df0ac0ba2279084,
         local20_7_m1df0ac0ba2279084,
         local22_8_m1df0ac0ba2279084 - local26_13_m1df0ac0ba2279084,
         local24_9_m1df0ac0ba2279084,
         local22_8_m1df0ac0ba2279084
      );
   }

   private int p(int arg0_m8fae3b7dbad68461) {
      return this.p[arg0_m8fae3b7dbad68461 & 0xFF] & 0xFF;
   }

   public ImprovedNoise(RandomSource arg0_mc9effd45684662f4) {
      this.xo = arg0_mc9effd45684662f4.nextDouble() * 256.0;
      this.yo = arg0_mc9effd45684662f4.nextDouble() * 256.0;
      this.zo = arg0_mc9effd45684662f4.nextDouble() * 256.0;
      this.p = new byte[256];

      for (int local2_1_mc9effd45684662f4 = 0; local2_1_mc9effd45684662f4 < 256; local2_1_mc9effd45684662f4++) {
         this.p[local2_1_mc9effd45684662f4] = (byte)local2_1_mc9effd45684662f4;
      }

      for (int local2_3_mc9effd45684662f4 = 0; local2_3_mc9effd45684662f4 < 256; local2_3_mc9effd45684662f4++) {
         int local3_4_mc9effd45684662f4 = arg0_mc9effd45684662f4.nextInt(256 - local2_3_mc9effd45684662f4);
         byte local4_5_mc9effd45684662f4 = this.p[local2_3_mc9effd45684662f4];
         this.p[local2_3_mc9effd45684662f4] = this.p[local2_3_mc9effd45684662f4 + local3_4_mc9effd45684662f4];
         this.p[local2_3_mc9effd45684662f4 + local3_4_mc9effd45684662f4] = local4_5_mc9effd45684662f4;
      }
   }

   private double sampleAndLerp(
      int arg0_m93c3095b60124a63,
      int arg1_m93c3095b60124a63,
      int arg2_m93c3095b60124a63,
      double arg3_m93c3095b60124a63,
      double arg4_m93c3095b60124a63,
      double arg5_m93c3095b60124a63,
      double arg6_m93c3095b60124a63
   ) {
      int local12_1_m93c3095b60124a63 = this.p(arg0_m93c3095b60124a63);
      int local13_2_m93c3095b60124a63 = this.p(arg0_m93c3095b60124a63 + 1);
      int local14_3_m93c3095b60124a63 = this.p(local12_1_m93c3095b60124a63 + arg1_m93c3095b60124a63);
      int local15_4_m93c3095b60124a63 = this.p(local12_1_m93c3095b60124a63 + arg1_m93c3095b60124a63 + 1);
      int local16_5_m93c3095b60124a63 = this.p(local13_2_m93c3095b60124a63 + arg1_m93c3095b60124a63);
      int local17_6_m93c3095b60124a63 = this.p(local13_2_m93c3095b60124a63 + arg1_m93c3095b60124a63 + 1);
      double local18_7_m93c3095b60124a63 = gradDot(
         this.p(local14_3_m93c3095b60124a63 + arg2_m93c3095b60124a63), arg3_m93c3095b60124a63, arg4_m93c3095b60124a63, arg5_m93c3095b60124a63
      );
      double local20_8_m93c3095b60124a63 = gradDot(
         this.p(local16_5_m93c3095b60124a63 + arg2_m93c3095b60124a63), arg3_m93c3095b60124a63 - 1.0, arg4_m93c3095b60124a63, arg5_m93c3095b60124a63
      );
      double local22_9_m93c3095b60124a63 = gradDot(
         this.p(local15_4_m93c3095b60124a63 + arg2_m93c3095b60124a63), arg3_m93c3095b60124a63, arg4_m93c3095b60124a63 - 1.0, arg5_m93c3095b60124a63
      );
      double local24_10_m93c3095b60124a63 = gradDot(
         this.p(local17_6_m93c3095b60124a63 + arg2_m93c3095b60124a63), arg3_m93c3095b60124a63 - 1.0, arg4_m93c3095b60124a63 - 1.0, arg5_m93c3095b60124a63
      );
      double local26_11_m93c3095b60124a63 = gradDot(
         this.p(local14_3_m93c3095b60124a63 + arg2_m93c3095b60124a63 + 1), arg3_m93c3095b60124a63, arg4_m93c3095b60124a63, arg5_m93c3095b60124a63 - 1.0
      );
      double local28_12_m93c3095b60124a63 = gradDot(
         this.p(local16_5_m93c3095b60124a63 + arg2_m93c3095b60124a63 + 1), arg3_m93c3095b60124a63 - 1.0, arg4_m93c3095b60124a63, arg5_m93c3095b60124a63 - 1.0
      );
      double local30_13_m93c3095b60124a63 = gradDot(
         this.p(local15_4_m93c3095b60124a63 + arg2_m93c3095b60124a63 + 1), arg3_m93c3095b60124a63, arg4_m93c3095b60124a63 - 1.0, arg5_m93c3095b60124a63 - 1.0
      );
      double local32_14_m93c3095b60124a63 = gradDot(
         this.p(local17_6_m93c3095b60124a63 + arg2_m93c3095b60124a63 + 1),
         arg3_m93c3095b60124a63 - 1.0,
         arg4_m93c3095b60124a63 - 1.0,
         arg5_m93c3095b60124a63 - 1.0
      );
      double local34_15_m93c3095b60124a63 = Mth.smoothstep(arg3_m93c3095b60124a63);
      double local36_16_m93c3095b60124a63 = Mth.smoothstep(arg6_m93c3095b60124a63);
      double local38_17_m93c3095b60124a63 = Mth.smoothstep(arg5_m93c3095b60124a63);
      return Mth.lerp3(
         local34_15_m93c3095b60124a63,
         local36_16_m93c3095b60124a63,
         local38_17_m93c3095b60124a63,
         local18_7_m93c3095b60124a63,
         local20_8_m93c3095b60124a63,
         local22_9_m93c3095b60124a63,
         local24_10_m93c3095b60124a63,
         local26_11_m93c3095b60124a63,
         local28_12_m93c3095b60124a63,
         local30_13_m93c3095b60124a63,
         local32_14_m93c3095b60124a63
      );
   }
}
