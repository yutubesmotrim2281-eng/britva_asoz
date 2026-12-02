package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;

public class CanyonWorldCarver extends WorldCarver<CanyonCarverConfiguration> {
   private boolean shouldSkip(
      CarvingContext arg0_mf4adb3fe0ae45290,
      float[] arg1_mf4adb3fe0ae45290,
      double arg2_mf4adb3fe0ae45290,
      double arg3_mf4adb3fe0ae45290,
      double arg4_mf4adb3fe0ae45290,
      int arg5_mf4adb3fe0ae45290
   ) {
      int local10_1_mf4adb3fe0ae45290 = arg5_mf4adb3fe0ae45290 - arg0_mf4adb3fe0ae45290.getMinGenY();
      return (arg2_mf4adb3fe0ae45290 * arg2_mf4adb3fe0ae45290 + arg4_mf4adb3fe0ae45290 * arg4_mf4adb3fe0ae45290)
               * arg1_mf4adb3fe0ae45290[local10_1_mf4adb3fe0ae45290 - 1]
            + arg3_mf4adb3fe0ae45290 * arg3_mf4adb3fe0ae45290 / 6.0
         >= 1.0;
   }

   public boolean isStartChunk(CanyonCarverConfiguration arg0_m6ff08edd32fe8c80, RandomSource arg1_m6ff08edd32fe8c80) {
      return arg1_m6ff08edd32fe8c80.nextFloat() <= arg0_m6ff08edd32fe8c80.probability;
   }

   private void doCarve(
      CarvingContext arg0_me2718336fabd44b5,
      CanyonCarverConfiguration arg1_me2718336fabd44b5,
      ChunkAccess arg2_me2718336fabd44b5,
      Function<BlockPos, Holder<Biome>> arg3_me2718336fabd44b5,
      long arg4_me2718336fabd44b5,
      Aquifer arg5_me2718336fabd44b5,
      double arg6_me2718336fabd44b5,
      double arg7_me2718336fabd44b5,
      double arg8_me2718336fabd44b5,
      float arg9_me2718336fabd44b5,
      float arg10_me2718336fabd44b5,
      float arg11_me2718336fabd44b5,
      int arg12_me2718336fabd44b5,
      int arg13_me2718336fabd44b5,
      double arg14_me2718336fabd44b5,
      CarvingMask arg15_me2718336fabd44b5
   ) {
      RandomSource local22_1_me2718336fabd44b5 = RandomSource.create(arg4_me2718336fabd44b5);
      float[] local23_2_me2718336fabd44b5 = this.initWidthFactors(arg0_me2718336fabd44b5, arg1_me2718336fabd44b5, local22_1_me2718336fabd44b5);
      float local24_3_me2718336fabd44b5 = 0.0F;
      float local25_4_me2718336fabd44b5 = 0.0F;

      for (int local26_5_me2718336fabd44b5 = arg12_me2718336fabd44b5; local26_5_me2718336fabd44b5 < arg13_me2718336fabd44b5; local26_5_me2718336fabd44b5++) {
         double local27_6_me2718336fabd44b5 = 1.5 + Mth.sin(local26_5_me2718336fabd44b5 * (float) Math.PI / arg13_me2718336fabd44b5) * arg9_me2718336fabd44b5;
         double local29_7_me2718336fabd44b5 = local27_6_me2718336fabd44b5 * arg14_me2718336fabd44b5;
         local27_6_me2718336fabd44b5 *= arg1_me2718336fabd44b5.shape.horizontalRadiusFactor.sample(local22_1_me2718336fabd44b5);
         local29_7_me2718336fabd44b5 = this.updateVerticalRadius(
            arg1_me2718336fabd44b5, local22_1_me2718336fabd44b5, local29_7_me2718336fabd44b5, arg13_me2718336fabd44b5, local26_5_me2718336fabd44b5
         );
         float local31_8_me2718336fabd44b5 = Mth.cos(arg11_me2718336fabd44b5);
         float local32_9_me2718336fabd44b5 = Mth.sin(arg11_me2718336fabd44b5);
         arg6_me2718336fabd44b5 += Mth.cos(arg10_me2718336fabd44b5) * local31_8_me2718336fabd44b5;
         arg7_me2718336fabd44b5 += local32_9_me2718336fabd44b5;
         arg8_me2718336fabd44b5 += Mth.sin(arg10_me2718336fabd44b5) * local31_8_me2718336fabd44b5;
         arg11_me2718336fabd44b5 *= 0.7F;
         arg11_me2718336fabd44b5 += local25_4_me2718336fabd44b5 * 0.05F;
         arg10_me2718336fabd44b5 += local24_3_me2718336fabd44b5 * 0.05F;
         local25_4_me2718336fabd44b5 *= 0.8F;
         local24_3_me2718336fabd44b5 *= 0.5F;
         local25_4_me2718336fabd44b5 += (local22_1_me2718336fabd44b5.nextFloat() - local22_1_me2718336fabd44b5.nextFloat())
            * local22_1_me2718336fabd44b5.nextFloat()
            * 2.0F;
         local24_3_me2718336fabd44b5 += (local22_1_me2718336fabd44b5.nextFloat() - local22_1_me2718336fabd44b5.nextFloat())
            * local22_1_me2718336fabd44b5.nextFloat()
            * 4.0F;
         if (local22_1_me2718336fabd44b5.nextInt(4) != 0) {
            if (!canReach(
               arg2_me2718336fabd44b5.getPos(),
               arg6_me2718336fabd44b5,
               arg8_me2718336fabd44b5,
               local26_5_me2718336fabd44b5,
               arg13_me2718336fabd44b5,
               arg9_me2718336fabd44b5
            )) {
               return;
            }

            this.carveEllipsoid(
               arg0_me2718336fabd44b5,
               arg1_me2718336fabd44b5,
               arg2_me2718336fabd44b5,
               arg3_me2718336fabd44b5,
               arg5_me2718336fabd44b5,
               arg6_me2718336fabd44b5,
               arg7_me2718336fabd44b5,
               arg8_me2718336fabd44b5,
               local27_6_me2718336fabd44b5,
               local29_7_me2718336fabd44b5,
               arg15_me2718336fabd44b5,
               (arg1_m9812984692ef559a, arg2_m9812984692ef559a, arg3_m9812984692ef559a, arg4_m9812984692ef559a, arg5_m9812984692ef559a) -> this.shouldSkip(
                  arg1_m9812984692ef559a,
                  local23_2_me2718336fabd44b5,
                  arg2_m9812984692ef559a,
                  arg3_m9812984692ef559a,
                  arg4_m9812984692ef559a,
                  arg5_m9812984692ef559a
               )
            );
         }
      }
   }

   private float[] initWidthFactors(
      CarvingContext arg0_m8bc025db5eab3757, CanyonCarverConfiguration arg1_m8bc025db5eab3757, RandomSource arg2_m8bc025db5eab3757
   ) {
      int local4_1_m8bc025db5eab3757 = arg0_m8bc025db5eab3757.getGenDepth();
      float[] local5_2_m8bc025db5eab3757 = new float[local4_1_m8bc025db5eab3757];
      float local6_3_m8bc025db5eab3757 = 1.0F;

      for (int local7_4_m8bc025db5eab3757 = 0; local7_4_m8bc025db5eab3757 < local4_1_m8bc025db5eab3757; local7_4_m8bc025db5eab3757++) {
         if (local7_4_m8bc025db5eab3757 == 0 || arg2_m8bc025db5eab3757.nextInt(arg1_m8bc025db5eab3757.shape.widthSmoothness) == 0) {
            local6_3_m8bc025db5eab3757 = 1.0F + arg2_m8bc025db5eab3757.nextFloat() * arg2_m8bc025db5eab3757.nextFloat();
         }

         local5_2_m8bc025db5eab3757[local7_4_m8bc025db5eab3757] = local6_3_m8bc025db5eab3757 * local6_3_m8bc025db5eab3757;
      }

      return local5_2_m8bc025db5eab3757;
   }

   public CanyonWorldCarver(Codec<CanyonCarverConfiguration> arg0_m1e9a7fe6a8fd4572) {
      super(arg0_m1e9a7fe6a8fd4572);
   }

   public boolean carve(
      CarvingContext arg0_m43a4f444328f9124,
      CanyonCarverConfiguration arg1_m43a4f444328f9124,
      ChunkAccess arg2_m43a4f444328f9124,
      Function<BlockPos, Holder<Biome>> arg3_m43a4f444328f9124,
      RandomSource arg4_m43a4f444328f9124,
      Aquifer arg5_m43a4f444328f9124,
      ChunkPos arg6_m43a4f444328f9124,
      CarvingMask arg7_m43a4f444328f9124
   ) {
      int local9_1_m43a4f444328f9124 = (this.getRange() * 2 - 1) * 16;
      double local10_2_m43a4f444328f9124 = arg6_m43a4f444328f9124.getBlockX(arg4_m43a4f444328f9124.nextInt(16));
      int local12_3_m43a4f444328f9124 = arg1_m43a4f444328f9124.y.sample(arg4_m43a4f444328f9124, arg0_m43a4f444328f9124);
      double local13_4_m43a4f444328f9124 = arg6_m43a4f444328f9124.getBlockZ(arg4_m43a4f444328f9124.nextInt(16));
      float local15_5_m43a4f444328f9124 = arg4_m43a4f444328f9124.nextFloat() * (float) (Math.PI * 2);
      float local16_6_m43a4f444328f9124 = arg1_m43a4f444328f9124.verticalRotation.sample(arg4_m43a4f444328f9124);
      double local17_7_m43a4f444328f9124 = arg1_m43a4f444328f9124.yScale.sample(arg4_m43a4f444328f9124);
      float local19_8_m43a4f444328f9124 = arg1_m43a4f444328f9124.shape.thickness.sample(arg4_m43a4f444328f9124);
      int local20_9_m43a4f444328f9124 = (int)(local9_1_m43a4f444328f9124 * arg1_m43a4f444328f9124.shape.distanceFactor.sample(arg4_m43a4f444328f9124));
      int local21_10_m43a4f444328f9124 = 0;
      this.doCarve(
         arg0_m43a4f444328f9124,
         arg1_m43a4f444328f9124,
         arg2_m43a4f444328f9124,
         arg3_m43a4f444328f9124,
         arg4_m43a4f444328f9124.nextLong(),
         arg5_m43a4f444328f9124,
         local10_2_m43a4f444328f9124,
         local12_3_m43a4f444328f9124,
         local13_4_m43a4f444328f9124,
         local19_8_m43a4f444328f9124,
         local15_5_m43a4f444328f9124,
         local16_6_m43a4f444328f9124,
         0,
         local20_9_m43a4f444328f9124,
         local17_7_m43a4f444328f9124,
         arg7_m43a4f444328f9124
      );
      return true;
   }

   private double updateVerticalRadius(
      CanyonCarverConfiguration arg0_m0fa82909f55b05da,
      RandomSource arg1_m0fa82909f55b05da,
      double arg2_m0fa82909f55b05da,
      float arg3_m0fa82909f55b05da,
      float arg4_m0fa82909f55b05da
   ) {
      float local7_1_m0fa82909f55b05da = 1.0F - Mth.abs(0.5F - arg4_m0fa82909f55b05da / arg3_m0fa82909f55b05da) * 2.0F;
      float local8_2_m0fa82909f55b05da = arg0_m0fa82909f55b05da.shape.verticalRadiusDefaultFactor
         + arg0_m0fa82909f55b05da.shape.verticalRadiusCenterFactor * local7_1_m0fa82909f55b05da;
      return local8_2_m0fa82909f55b05da * arg2_m0fa82909f55b05da * Mth.randomBetween(arg1_m0fa82909f55b05da, 0.75F, 1.0F);
   }
}
