package net.minecraft.data.worldgen;

import net.minecraft.util.CubicSpline;
import net.minecraft.util.Mth;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.level.levelgen.NoiseRouterData;

public class TerrainProvider {
   private static final float DEEP_OCEAN_CONTINENTALNESS = -0.51F;
   private static final float OCEAN_CONTINENTALNESS = -0.4F;
   private static final float PLAINS_CONTINENTALNESS = 0.1F;
   private static final float BEACH_CONTINENTALNESS = -0.15F;
   private static final ToFloatFunction<Float> NO_TRANSFORM = ToFloatFunction.IDENTITY;
   private static final ToFloatFunction<Float> AMPLIFIED_OFFSET = ToFloatFunction.createUnlimited(
      arg0_mdf41821bcd8ff19f -> arg0_mdf41821bcd8ff19f < 0.0F ? arg0_mdf41821bcd8ff19f : arg0_mdf41821bcd8ff19f * 2.0F
   );
   private static final ToFloatFunction<Float> AMPLIFIED_FACTOR = ToFloatFunction.createUnlimited(
      arg0_mc4ee544c93808a9b -> 1.25F - 6.25F / (arg0_mc4ee544c93808a9b + 5.0F)
   );
   private static final ToFloatFunction<Float> AMPLIFIED_JAGGEDNESS = ToFloatFunction.createUnlimited(arg0_m332e838f6b49c903 -> arg0_m332e838f6b49c903 * 2.0F);

   private static float calculateSlope(float arg0_mc23f52c180304518, float arg1_mc23f52c180304518, float arg2_mc23f52c180304518, float arg3_mc23f52c180304518) {
      return (arg1_mc23f52c180304518 - arg0_mc23f52c180304518) / (arg3_mc23f52c180304518 - arg2_mc23f52c180304518);
   }

   public static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> overworldOffset(
      I arg0_m90f99c7f38cd97b4, I arg1_m90f99c7f38cd97b4, I arg2_m90f99c7f38cd97b4, boolean arg3_m90f99c7f38cd97b4
   ) {
      ToFloatFunction<Float> local4_3_m90f99c7f38cd97b4 = arg3_m90f99c7f38cd97b4 ? AMPLIFIED_OFFSET : NO_TRANSFORM;
      CubicSpline<C, I> local5_4_m90f99c7f38cd97b4 = buildErosionOffsetSpline(
         arg1_m90f99c7f38cd97b4, arg2_m90f99c7f38cd97b4, -0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, local4_3_m90f99c7f38cd97b4
      );
      CubicSpline<C, I> local6_5_m90f99c7f38cd97b4 = buildErosionOffsetSpline(
         arg1_m90f99c7f38cd97b4, arg2_m90f99c7f38cd97b4, -0.1F, 0.03F, 0.1F, 0.1F, 0.01F, -0.03F, false, false, local4_3_m90f99c7f38cd97b4
      );
      CubicSpline<C, I> local7_6_m90f99c7f38cd97b4 = buildErosionOffsetSpline(
         arg1_m90f99c7f38cd97b4, arg2_m90f99c7f38cd97b4, -0.1F, 0.03F, 0.1F, 0.7F, 0.01F, -0.03F, true, true, local4_3_m90f99c7f38cd97b4
      );
      CubicSpline<C, I> local8_7_m90f99c7f38cd97b4 = buildErosionOffsetSpline(
         arg1_m90f99c7f38cd97b4, arg2_m90f99c7f38cd97b4, -0.05F, 0.03F, 0.1F, 1.0F, 0.01F, 0.01F, true, true, local4_3_m90f99c7f38cd97b4
      );
      return CubicSpline.<C, I>builder(arg0_m90f99c7f38cd97b4, local4_3_m90f99c7f38cd97b4)
         .addPoint(-1.1F, 0.044F)
         .addPoint(-1.02F, -0.2222F)
         .addPoint(-0.51F, -0.2222F)
         .addPoint(-0.44F, -0.12F)
         .addPoint(-0.18F, -0.12F)
         .addPoint(-0.16F, local5_4_m90f99c7f38cd97b4)
         .addPoint(-0.15F, local5_4_m90f99c7f38cd97b4)
         .addPoint(-0.1F, local6_5_m90f99c7f38cd97b4)
         .addPoint(0.25F, local7_6_m90f99c7f38cd97b4)
         .addPoint(1.0F, local8_7_m90f99c7f38cd97b4)
         .build();
   }

   private static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> ridgeSpline(
      I arg0_m9f639f0c57fa5a2b,
      float arg1_m9f639f0c57fa5a2b,
      float arg2_m9f639f0c57fa5a2b,
      float arg3_m9f639f0c57fa5a2b,
      float arg4_m9f639f0c57fa5a2b,
      float arg5_m9f639f0c57fa5a2b,
      float arg6_m9f639f0c57fa5a2b,
      ToFloatFunction<Float> arg7_m9f639f0c57fa5a2b
   ) {
      float local8_1_m9f639f0c57fa5a2b = Math.max(0.5F * (arg2_m9f639f0c57fa5a2b - arg1_m9f639f0c57fa5a2b), arg6_m9f639f0c57fa5a2b);
      float local9_2_m9f639f0c57fa5a2b = 5.0F * (arg3_m9f639f0c57fa5a2b - arg2_m9f639f0c57fa5a2b);
      return CubicSpline.<C, I>builder(arg0_m9f639f0c57fa5a2b, arg7_m9f639f0c57fa5a2b)
         .addPoint(-1.0F, arg1_m9f639f0c57fa5a2b, local8_1_m9f639f0c57fa5a2b)
         .addPoint(-0.4F, arg2_m9f639f0c57fa5a2b, Math.min(local8_1_m9f639f0c57fa5a2b, local9_2_m9f639f0c57fa5a2b))
         .addPoint(0.0F, arg3_m9f639f0c57fa5a2b, local9_2_m9f639f0c57fa5a2b)
         .addPoint(0.4F, arg4_m9f639f0c57fa5a2b, 2.0F * (arg4_m9f639f0c57fa5a2b - arg3_m9f639f0c57fa5a2b))
         .addPoint(1.0F, arg5_m9f639f0c57fa5a2b, 0.7F * (arg5_m9f639f0c57fa5a2b - arg4_m9f639f0c57fa5a2b))
         .build();
   }

   private static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> buildWeirdnessJaggednessSpline(
      I arg0_m58dd963164dc4c02, float arg1_m58dd963164dc4c02, ToFloatFunction<Float> arg2_m58dd963164dc4c02
   ) {
      float local3_1_m58dd963164dc4c02 = 0.63F * arg1_m58dd963164dc4c02;
      float local4_2_m58dd963164dc4c02 = 0.3F * arg1_m58dd963164dc4c02;
      return CubicSpline.<C, I>builder(arg0_m58dd963164dc4c02, arg2_m58dd963164dc4c02)
         .addPoint(-0.01F, local3_1_m58dd963164dc4c02)
         .addPoint(0.01F, local4_2_m58dd963164dc4c02)
         .build();
   }

   private static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> buildMountainRidgeSplineWithPoints(
      I arg0_m4d80f08d025204c0, float arg1_m4d80f08d025204c0, boolean arg2_m4d80f08d025204c0, ToFloatFunction<Float> arg3_m4d80f08d025204c0
   ) {
      CubicSpline.Builder<C, I> local4_1_m4d80f08d025204c0 = CubicSpline.builder(arg0_m4d80f08d025204c0, arg3_m4d80f08d025204c0);
      float local5_2_m4d80f08d025204c0 = -0.7F;
      float local6_3_m4d80f08d025204c0 = -1.0F;
      float local7_4_m4d80f08d025204c0 = mountainContinentalness(-1.0F, arg1_m4d80f08d025204c0, -0.7F);
      float local8_5_m4d80f08d025204c0 = 1.0F;
      float local9_6_m4d80f08d025204c0 = mountainContinentalness(1.0F, arg1_m4d80f08d025204c0, -0.7F);
      float local10_7_m4d80f08d025204c0 = calculateMountainRidgeZeroContinentalnessPoint(arg1_m4d80f08d025204c0);
      float local11_8_m4d80f08d025204c0 = -0.65F;
      if (-0.65F < local10_7_m4d80f08d025204c0 && local10_7_m4d80f08d025204c0 < 1.0F) {
         float local12_9_m4d80f08d025204c0 = mountainContinentalness(-0.65F, arg1_m4d80f08d025204c0, -0.7F);
         float local13_10_m4d80f08d025204c0 = -0.75F;
         float local14_11_m4d80f08d025204c0 = mountainContinentalness(-0.75F, arg1_m4d80f08d025204c0, -0.7F);
         float local15_12_m4d80f08d025204c0 = calculateSlope(local7_4_m4d80f08d025204c0, local14_11_m4d80f08d025204c0, -1.0F, -0.75F);
         local4_1_m4d80f08d025204c0.addPoint(-1.0F, local7_4_m4d80f08d025204c0, local15_12_m4d80f08d025204c0);
         local4_1_m4d80f08d025204c0.addPoint(-0.75F, local14_11_m4d80f08d025204c0);
         local4_1_m4d80f08d025204c0.addPoint(-0.65F, local12_9_m4d80f08d025204c0);
         float local16_13_m4d80f08d025204c0 = mountainContinentalness(local10_7_m4d80f08d025204c0, arg1_m4d80f08d025204c0, -0.7F);
         float local17_14_m4d80f08d025204c0 = calculateSlope(local16_13_m4d80f08d025204c0, local9_6_m4d80f08d025204c0, local10_7_m4d80f08d025204c0, 1.0F);
         float local18_15_m4d80f08d025204c0 = 0.01F;
         local4_1_m4d80f08d025204c0.addPoint(local10_7_m4d80f08d025204c0 - 0.01F, local16_13_m4d80f08d025204c0);
         local4_1_m4d80f08d025204c0.addPoint(local10_7_m4d80f08d025204c0, local16_13_m4d80f08d025204c0, local17_14_m4d80f08d025204c0);
         local4_1_m4d80f08d025204c0.addPoint(1.0F, local9_6_m4d80f08d025204c0, local17_14_m4d80f08d025204c0);
      } else {
         float local12_18_m4d80f08d025204c0 = calculateSlope(local7_4_m4d80f08d025204c0, local9_6_m4d80f08d025204c0, -1.0F, 1.0F);
         if (arg2_m4d80f08d025204c0) {
            local4_1_m4d80f08d025204c0.addPoint(-1.0F, Math.max(0.2F, local7_4_m4d80f08d025204c0));
            local4_1_m4d80f08d025204c0.addPoint(0.0F, Mth.lerp(0.5F, local7_4_m4d80f08d025204c0, local9_6_m4d80f08d025204c0), local12_18_m4d80f08d025204c0);
         } else {
            local4_1_m4d80f08d025204c0.addPoint(-1.0F, local7_4_m4d80f08d025204c0, local12_18_m4d80f08d025204c0);
         }

         local4_1_m4d80f08d025204c0.addPoint(1.0F, local9_6_m4d80f08d025204c0, local12_18_m4d80f08d025204c0);
      }

      return local4_1_m4d80f08d025204c0.build();
   }

   private static float calculateMountainRidgeZeroContinentalnessPoint(float arg0_m05c492b9fcdc7f4c) {
      float local1_1_m05c492b9fcdc7f4c = 1.17F;
      float local2_2_m05c492b9fcdc7f4c = 0.46082947F;
      float local3_3_m05c492b9fcdc7f4c = 1.0F - (1.0F - arg0_m05c492b9fcdc7f4c) * 0.5F;
      float local4_4_m05c492b9fcdc7f4c = 0.5F * (1.0F - arg0_m05c492b9fcdc7f4c);
      return local4_4_m05c492b9fcdc7f4c / (0.46082947F * local3_3_m05c492b9fcdc7f4c) - 1.17F;
   }

   private static float mountainContinentalness(float arg0_m8d954e24b8753062, float arg1_m8d954e24b8753062, float arg2_m8d954e24b8753062) {
      float local3_1_m8d954e24b8753062 = 1.17F;
      float local4_2_m8d954e24b8753062 = 0.46082947F;
      float local5_3_m8d954e24b8753062 = 1.0F - (1.0F - arg1_m8d954e24b8753062) * 0.5F;
      float local6_4_m8d954e24b8753062 = 0.5F * (1.0F - arg1_m8d954e24b8753062);
      float local7_5_m8d954e24b8753062 = (arg0_m8d954e24b8753062 + 1.17F) * 0.46082947F;
      float local8_6_m8d954e24b8753062 = local7_5_m8d954e24b8753062 * local5_3_m8d954e24b8753062 - local6_4_m8d954e24b8753062;
      return arg0_m8d954e24b8753062 < arg2_m8d954e24b8753062 ? Math.max(local8_6_m8d954e24b8753062, -0.2222F) : Math.max(local8_6_m8d954e24b8753062, 0.0F);
   }

   private static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> buildErosionJaggednessSpline(
      I arg0_m9b281a7915f1adcf,
      I arg1_m9b281a7915f1adcf,
      I arg2_m9b281a7915f1adcf,
      float arg3_m9b281a7915f1adcf,
      float arg4_m9b281a7915f1adcf,
      float arg5_m9b281a7915f1adcf,
      float arg6_m9b281a7915f1adcf,
      ToFloatFunction<Float> arg7_m9b281a7915f1adcf
   ) {
      float local8_1_m9b281a7915f1adcf = -0.5775F;
      CubicSpline<C, I> local9_2_m9b281a7915f1adcf = buildRidgeJaggednessSpline(
         arg1_m9b281a7915f1adcf, arg2_m9b281a7915f1adcf, arg3_m9b281a7915f1adcf, arg5_m9b281a7915f1adcf, arg7_m9b281a7915f1adcf
      );
      CubicSpline<C, I> local10_3_m9b281a7915f1adcf = buildRidgeJaggednessSpline(
         arg1_m9b281a7915f1adcf, arg2_m9b281a7915f1adcf, arg4_m9b281a7915f1adcf, arg6_m9b281a7915f1adcf, arg7_m9b281a7915f1adcf
      );
      return CubicSpline.<C, I>builder(arg0_m9b281a7915f1adcf, arg7_m9b281a7915f1adcf)
         .addPoint(-1.0F, local9_2_m9b281a7915f1adcf)
         .addPoint(-0.78F, local10_3_m9b281a7915f1adcf)
         .addPoint(-0.5775F, local10_3_m9b281a7915f1adcf)
         .addPoint(-0.375F, 0.0F)
         .build();
   }

   public static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> buildErosionOffsetSpline(
      I arg0_mb10e989b1075afb0,
      I arg1_mb10e989b1075afb0,
      float arg2_mb10e989b1075afb0,
      float arg3_mb10e989b1075afb0,
      float arg4_mb10e989b1075afb0,
      float arg5_mb10e989b1075afb0,
      float arg6_mb10e989b1075afb0,
      float arg7_mb10e989b1075afb0,
      boolean arg8_mb10e989b1075afb0,
      boolean arg9_mb10e989b1075afb0,
      ToFloatFunction<Float> arg10_mb10e989b1075afb0
   ) {
      float local11_1_mb10e989b1075afb0 = 0.6F;
      float local12_2_mb10e989b1075afb0 = 0.5F;
      float local13_3_mb10e989b1075afb0 = 0.5F;
      CubicSpline<C, I> local14_4_mb10e989b1075afb0 = buildMountainRidgeSplineWithPoints(
         arg1_mb10e989b1075afb0, Mth.lerp(arg5_mb10e989b1075afb0, 0.6F, 1.5F), arg9_mb10e989b1075afb0, arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local15_5_mb10e989b1075afb0 = buildMountainRidgeSplineWithPoints(
         arg1_mb10e989b1075afb0, Mth.lerp(arg5_mb10e989b1075afb0, 0.6F, 1.0F), arg9_mb10e989b1075afb0, arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local16_6_mb10e989b1075afb0 = buildMountainRidgeSplineWithPoints(
         arg1_mb10e989b1075afb0, arg5_mb10e989b1075afb0, arg9_mb10e989b1075afb0, arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local17_7_mb10e989b1075afb0 = ridgeSpline(
         arg1_mb10e989b1075afb0,
         arg2_mb10e989b1075afb0 - 0.15F,
         0.5F * arg5_mb10e989b1075afb0,
         Mth.lerp(0.5F, 0.5F, 0.5F) * arg5_mb10e989b1075afb0,
         0.5F * arg5_mb10e989b1075afb0,
         0.6F * arg5_mb10e989b1075afb0,
         0.5F,
         arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local18_8_mb10e989b1075afb0 = ridgeSpline(
         arg1_mb10e989b1075afb0,
         arg2_mb10e989b1075afb0,
         arg6_mb10e989b1075afb0 * arg5_mb10e989b1075afb0,
         arg3_mb10e989b1075afb0 * arg5_mb10e989b1075afb0,
         0.5F * arg5_mb10e989b1075afb0,
         0.6F * arg5_mb10e989b1075afb0,
         0.5F,
         arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local19_9_mb10e989b1075afb0 = ridgeSpline(
         arg1_mb10e989b1075afb0,
         arg2_mb10e989b1075afb0,
         arg6_mb10e989b1075afb0,
         arg6_mb10e989b1075afb0,
         arg3_mb10e989b1075afb0,
         arg4_mb10e989b1075afb0,
         0.5F,
         arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local20_10_mb10e989b1075afb0 = ridgeSpline(
         arg1_mb10e989b1075afb0,
         arg2_mb10e989b1075afb0,
         arg6_mb10e989b1075afb0,
         arg6_mb10e989b1075afb0,
         arg3_mb10e989b1075afb0,
         arg4_mb10e989b1075afb0,
         0.5F,
         arg10_mb10e989b1075afb0
      );
      CubicSpline<C, I> local21_11_mb10e989b1075afb0 = CubicSpline.<C, I>builder(arg1_mb10e989b1075afb0, arg10_mb10e989b1075afb0)
         .addPoint(-1.0F, arg2_mb10e989b1075afb0)
         .addPoint(-0.4F, local19_9_mb10e989b1075afb0)
         .addPoint(0.0F, arg4_mb10e989b1075afb0 + 0.07F)
         .build();
      CubicSpline<C, I> local22_12_mb10e989b1075afb0 = ridgeSpline(
         arg1_mb10e989b1075afb0,
         -0.02F,
         arg7_mb10e989b1075afb0,
         arg7_mb10e989b1075afb0,
         arg3_mb10e989b1075afb0,
         arg4_mb10e989b1075afb0,
         0.0F,
         arg10_mb10e989b1075afb0
      );
      CubicSpline.Builder<C, I> local23_13_mb10e989b1075afb0 = CubicSpline.<C, I>builder(arg0_mb10e989b1075afb0, arg10_mb10e989b1075afb0)
         .addPoint(-0.85F, local14_4_mb10e989b1075afb0)
         .addPoint(-0.7F, local15_5_mb10e989b1075afb0)
         .addPoint(-0.4F, local16_6_mb10e989b1075afb0)
         .addPoint(-0.35F, local17_7_mb10e989b1075afb0)
         .addPoint(-0.1F, local18_8_mb10e989b1075afb0)
         .addPoint(0.2F, local19_9_mb10e989b1075afb0);
      if (arg8_mb10e989b1075afb0) {
         local23_13_mb10e989b1075afb0.addPoint(0.4F, local20_10_mb10e989b1075afb0)
            .addPoint(0.45F, local21_11_mb10e989b1075afb0)
            .addPoint(0.55F, local21_11_mb10e989b1075afb0)
            .addPoint(0.58F, local20_10_mb10e989b1075afb0);
      }

      local23_13_mb10e989b1075afb0.addPoint(0.7F, local22_12_mb10e989b1075afb0);
      return local23_13_mb10e989b1075afb0.build();
   }

   private static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> buildRidgeJaggednessSpline(
      I arg0_m6d0456d8aeddb57d,
      I arg1_m6d0456d8aeddb57d,
      float arg2_m6d0456d8aeddb57d,
      float arg3_m6d0456d8aeddb57d,
      ToFloatFunction<Float> arg4_m6d0456d8aeddb57d
   ) {
      float local5_1_m6d0456d8aeddb57d = NoiseRouterData.peaksAndValleys(0.4F);
      float local6_2_m6d0456d8aeddb57d = NoiseRouterData.peaksAndValleys(0.56666666F);
      float local7_3_m6d0456d8aeddb57d = (local5_1_m6d0456d8aeddb57d + local6_2_m6d0456d8aeddb57d) / 2.0F;
      CubicSpline.Builder<C, I> local8_4_m6d0456d8aeddb57d = CubicSpline.builder(arg1_m6d0456d8aeddb57d, arg4_m6d0456d8aeddb57d);
      local8_4_m6d0456d8aeddb57d.addPoint(local5_1_m6d0456d8aeddb57d, 0.0F);
      if (arg3_m6d0456d8aeddb57d > 0.0F) {
         local8_4_m6d0456d8aeddb57d.addPoint(
            local7_3_m6d0456d8aeddb57d, buildWeirdnessJaggednessSpline(arg0_m6d0456d8aeddb57d, arg3_m6d0456d8aeddb57d, arg4_m6d0456d8aeddb57d)
         );
      } else {
         local8_4_m6d0456d8aeddb57d.addPoint(local7_3_m6d0456d8aeddb57d, 0.0F);
      }

      if (arg2_m6d0456d8aeddb57d > 0.0F) {
         local8_4_m6d0456d8aeddb57d.addPoint(1.0F, buildWeirdnessJaggednessSpline(arg0_m6d0456d8aeddb57d, arg2_m6d0456d8aeddb57d, arg4_m6d0456d8aeddb57d));
      } else {
         local8_4_m6d0456d8aeddb57d.addPoint(1.0F, 0.0F);
      }

      return local8_4_m6d0456d8aeddb57d.build();
   }

   private static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> getErosionFactor(
      I arg0_md4328a3875175cfc,
      I arg1_md4328a3875175cfc,
      I arg2_md4328a3875175cfc,
      float arg3_md4328a3875175cfc,
      boolean arg4_md4328a3875175cfc,
      ToFloatFunction<Float> arg5_md4328a3875175cfc
   ) {
      CubicSpline<C, I> local6_1_md4328a3875175cfc = CubicSpline.<C, I>builder(arg1_md4328a3875175cfc, arg5_md4328a3875175cfc)
         .addPoint(-0.2F, 6.3F)
         .addPoint(0.2F, arg3_md4328a3875175cfc)
         .build();
      CubicSpline.Builder<C, I> local7_2_md4328a3875175cfc = CubicSpline.<C, I>builder(arg0_md4328a3875175cfc, arg5_md4328a3875175cfc)
         .addPoint(-0.6F, local6_1_md4328a3875175cfc)
         .addPoint(-0.5F, CubicSpline.<C, I>builder(arg1_md4328a3875175cfc, arg5_md4328a3875175cfc).addPoint(-0.05F, 6.3F).addPoint(0.05F, 2.67F).build())
         .addPoint(-0.35F, local6_1_md4328a3875175cfc)
         .addPoint(-0.25F, local6_1_md4328a3875175cfc)
         .addPoint(-0.1F, CubicSpline.<C, I>builder(arg1_md4328a3875175cfc, arg5_md4328a3875175cfc).addPoint(-0.05F, 2.67F).addPoint(0.05F, 6.3F).build())
         .addPoint(0.03F, local6_1_md4328a3875175cfc);
      if (arg4_md4328a3875175cfc) {
         CubicSpline<C, I> local8_3_md4328a3875175cfc = CubicSpline.<C, I>builder(arg1_md4328a3875175cfc, arg5_md4328a3875175cfc)
            .addPoint(0.0F, arg3_md4328a3875175cfc)
            .addPoint(0.1F, 0.625F)
            .build();
         CubicSpline<C, I> local9_4_md4328a3875175cfc = CubicSpline.<C, I>builder(arg2_md4328a3875175cfc, arg5_md4328a3875175cfc)
            .addPoint(-0.9F, arg3_md4328a3875175cfc)
            .addPoint(-0.69F, local8_3_md4328a3875175cfc)
            .build();
         local7_2_md4328a3875175cfc.addPoint(0.35F, arg3_md4328a3875175cfc)
            .addPoint(0.45F, local9_4_md4328a3875175cfc)
            .addPoint(0.55F, local9_4_md4328a3875175cfc)
            .addPoint(0.62F, arg3_md4328a3875175cfc);
      } else {
         CubicSpline<C, I> local8_7_md4328a3875175cfc = CubicSpline.<C, I>builder(arg2_md4328a3875175cfc, arg5_md4328a3875175cfc)
            .addPoint(-0.7F, local6_1_md4328a3875175cfc)
            .addPoint(-0.15F, 1.37F)
            .build();
         CubicSpline<C, I> local9_8_md4328a3875175cfc = CubicSpline.<C, I>builder(arg2_md4328a3875175cfc, arg5_md4328a3875175cfc)
            .addPoint(0.45F, local6_1_md4328a3875175cfc)
            .addPoint(0.7F, 1.56F)
            .build();
         local7_2_md4328a3875175cfc.addPoint(0.05F, local9_8_md4328a3875175cfc)
            .addPoint(0.4F, local9_8_md4328a3875175cfc)
            .addPoint(0.45F, local8_7_md4328a3875175cfc)
            .addPoint(0.55F, local8_7_md4328a3875175cfc)
            .addPoint(0.58F, arg3_md4328a3875175cfc);
      }

      return local7_2_md4328a3875175cfc.build();
   }

   public static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> overworldJaggedness(
      I arg0_m3e4b85e9d58101cf, I arg1_m3e4b85e9d58101cf, I arg2_m3e4b85e9d58101cf, I arg3_m3e4b85e9d58101cf, boolean arg4_m3e4b85e9d58101cf
   ) {
      ToFloatFunction<Float> local5_3_m3e4b85e9d58101cf = arg4_m3e4b85e9d58101cf ? AMPLIFIED_JAGGEDNESS : NO_TRANSFORM;
      float local6_4_m3e4b85e9d58101cf = 0.65F;
      return CubicSpline.<C, I>builder(arg0_m3e4b85e9d58101cf, local5_3_m3e4b85e9d58101cf)
         .addPoint(-0.11F, 0.0F)
         .addPoint(
            0.03F,
            buildErosionJaggednessSpline(
               arg1_m3e4b85e9d58101cf, arg2_m3e4b85e9d58101cf, arg3_m3e4b85e9d58101cf, 1.0F, 0.5F, 0.0F, 0.0F, local5_3_m3e4b85e9d58101cf
            )
         )
         .addPoint(
            0.65F,
            buildErosionJaggednessSpline(
               arg1_m3e4b85e9d58101cf, arg2_m3e4b85e9d58101cf, arg3_m3e4b85e9d58101cf, 1.0F, 1.0F, 1.0F, 0.0F, local5_3_m3e4b85e9d58101cf
            )
         )
         .build();
   }

   public static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> overworldFactor(
      I arg0_m8e9cf2acdcb920be, I arg1_m8e9cf2acdcb920be, I arg2_m8e9cf2acdcb920be, I arg3_m8e9cf2acdcb920be, boolean arg4_m8e9cf2acdcb920be
   ) {
      ToFloatFunction<Float> local5_3_m8e9cf2acdcb920be = arg4_m8e9cf2acdcb920be ? AMPLIFIED_FACTOR : NO_TRANSFORM;
      return CubicSpline.<C, I>builder(arg0_m8e9cf2acdcb920be, NO_TRANSFORM)
         .addPoint(-0.19F, 3.95F)
         .addPoint(-0.15F, getErosionFactor(arg1_m8e9cf2acdcb920be, arg2_m8e9cf2acdcb920be, arg3_m8e9cf2acdcb920be, 6.25F, true, NO_TRANSFORM))
         .addPoint(-0.1F, getErosionFactor(arg1_m8e9cf2acdcb920be, arg2_m8e9cf2acdcb920be, arg3_m8e9cf2acdcb920be, 5.47F, true, local5_3_m8e9cf2acdcb920be))
         .addPoint(0.03F, getErosionFactor(arg1_m8e9cf2acdcb920be, arg2_m8e9cf2acdcb920be, arg3_m8e9cf2acdcb920be, 5.08F, true, local5_3_m8e9cf2acdcb920be))
         .addPoint(0.06F, getErosionFactor(arg1_m8e9cf2acdcb920be, arg2_m8e9cf2acdcb920be, arg3_m8e9cf2acdcb920be, 4.69F, false, local5_3_m8e9cf2acdcb920be))
         .build();
   }
}
