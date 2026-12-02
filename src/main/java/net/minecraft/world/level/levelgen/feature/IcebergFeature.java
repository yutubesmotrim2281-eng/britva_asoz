package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

public class IcebergFeature extends Feature<BlockStateConfiguration> {
   private boolean belowIsAir(BlockGetter arg0_m8687968252dc974e, BlockPos arg1_m8687968252dc974e) {
      return arg0_m8687968252dc974e.getBlockState(arg1_m8687968252dc974e.below()).isAir();
   }

   private void carve(
      int arg0_ma3756506532f32c7,
      int arg1_ma3756506532f32c7,
      BlockPos arg2_ma3756506532f32c7,
      LevelAccessor arg3_ma3756506532f32c7,
      boolean arg4_ma3756506532f32c7,
      double arg5_ma3756506532f32c7,
      BlockPos arg6_ma3756506532f32c7,
      int arg7_ma3756506532f32c7,
      int arg8_ma3756506532f32c7
   ) {
      int local11_1_ma3756506532f32c7 = arg0_ma3756506532f32c7 + 1 + arg7_ma3756506532f32c7 / 3;
      int local12_2_ma3756506532f32c7 = Math.min(arg0_ma3756506532f32c7 - 3, 3) + arg8_ma3756506532f32c7 / 2 - 1;

      for (int local13_3_ma3756506532f32c7 = -local11_1_ma3756506532f32c7;
         local13_3_ma3756506532f32c7 < local11_1_ma3756506532f32c7;
         local13_3_ma3756506532f32c7++
      ) {
         for (int local14_4_ma3756506532f32c7 = -local11_1_ma3756506532f32c7;
            local14_4_ma3756506532f32c7 < local11_1_ma3756506532f32c7;
            local14_4_ma3756506532f32c7++
         ) {
            double local15_5_ma3756506532f32c7 = this.signedDistanceEllipse(
               local13_3_ma3756506532f32c7,
               local14_4_ma3756506532f32c7,
               arg6_ma3756506532f32c7,
               local11_1_ma3756506532f32c7,
               local12_2_ma3756506532f32c7,
               arg5_ma3756506532f32c7
            );
            if (local15_5_ma3756506532f32c7 < 0.0) {
               BlockPos local17_6_ma3756506532f32c7 = arg2_ma3756506532f32c7.offset(
                  local13_3_ma3756506532f32c7, arg1_ma3756506532f32c7, local14_4_ma3756506532f32c7
               );
               BlockState local18_7_ma3756506532f32c7 = arg3_ma3756506532f32c7.getBlockState(local17_6_ma3756506532f32c7);
               if (isIcebergState(local18_7_ma3756506532f32c7) || local18_7_ma3756506532f32c7.is(Blocks.SNOW_BLOCK)) {
                  if (arg4_ma3756506532f32c7) {
                     this.setBlock(arg3_ma3756506532f32c7, local17_6_ma3756506532f32c7, Blocks.WATER.defaultBlockState());
                  } else {
                     this.setBlock(arg3_ma3756506532f32c7, local17_6_ma3756506532f32c7, Blocks.AIR.defaultBlockState());
                     this.removeFloatingSnowLayer(arg3_ma3756506532f32c7, local17_6_ma3756506532f32c7);
                  }
               }
            }
         }
      }
   }

   private void generateIcebergBlock(
      LevelAccessor arg0_m4b1d9154fb7384c0,
      RandomSource arg1_m4b1d9154fb7384c0,
      BlockPos arg2_m4b1d9154fb7384c0,
      int arg3_m4b1d9154fb7384c0,
      int arg4_m4b1d9154fb7384c0,
      int arg5_m4b1d9154fb7384c0,
      int arg6_m4b1d9154fb7384c0,
      int arg7_m4b1d9154fb7384c0,
      int arg8_m4b1d9154fb7384c0,
      boolean arg9_m4b1d9154fb7384c0,
      int arg10_m4b1d9154fb7384c0,
      double arg11_m4b1d9154fb7384c0,
      boolean arg12_m4b1d9154fb7384c0,
      BlockState arg13_m4b1d9154fb7384c0
   ) {
      double local16_3_m4b1d9154fb7384c0 = arg9_m4b1d9154fb7384c0
         ? this.signedDistanceEllipse(
            arg4_m4b1d9154fb7384c0,
            arg6_m4b1d9154fb7384c0,
            BlockPos.ZERO,
            arg8_m4b1d9154fb7384c0,
            this.getEllipseC(arg5_m4b1d9154fb7384c0, arg3_m4b1d9154fb7384c0, arg10_m4b1d9154fb7384c0),
            arg11_m4b1d9154fb7384c0
         )
         : this.signedDistanceCircle(arg4_m4b1d9154fb7384c0, arg6_m4b1d9154fb7384c0, BlockPos.ZERO, arg7_m4b1d9154fb7384c0, arg1_m4b1d9154fb7384c0);
      if (local16_3_m4b1d9154fb7384c0 < 0.0) {
         BlockPos local18_4_m4b1d9154fb7384c0 = arg2_m4b1d9154fb7384c0.offset(arg4_m4b1d9154fb7384c0, arg5_m4b1d9154fb7384c0, arg6_m4b1d9154fb7384c0);
         double local19_7_m4b1d9154fb7384c0 = arg9_m4b1d9154fb7384c0 ? -0.5 : -6 - arg1_m4b1d9154fb7384c0.nextInt(3);
         if (local16_3_m4b1d9154fb7384c0 > local19_7_m4b1d9154fb7384c0 && arg1_m4b1d9154fb7384c0.nextDouble() > 0.9) {
            return;
         }

         this.setIcebergBlock(
            local18_4_m4b1d9154fb7384c0,
            arg0_m4b1d9154fb7384c0,
            arg1_m4b1d9154fb7384c0,
            arg3_m4b1d9154fb7384c0 - arg5_m4b1d9154fb7384c0,
            arg3_m4b1d9154fb7384c0,
            arg9_m4b1d9154fb7384c0,
            arg12_m4b1d9154fb7384c0,
            arg13_m4b1d9154fb7384c0
         );
      }
   }

   private double signedDistanceEllipse(
      int arg0_md5a46bb770108779,
      int arg1_md5a46bb770108779,
      BlockPos arg2_md5a46bb770108779,
      int arg3_md5a46bb770108779,
      int arg4_md5a46bb770108779,
      double arg5_md5a46bb770108779
   ) {
      return Math.pow(
            (
                  (arg0_md5a46bb770108779 - arg2_md5a46bb770108779.getX()) * Math.cos(arg5_md5a46bb770108779)
                     - (arg1_md5a46bb770108779 - arg2_md5a46bb770108779.getZ()) * Math.sin(arg5_md5a46bb770108779)
               )
               / arg3_md5a46bb770108779,
            2.0
         )
         + Math.pow(
            (
                  (arg0_md5a46bb770108779 - arg2_md5a46bb770108779.getX()) * Math.sin(arg5_md5a46bb770108779)
                     + (arg1_md5a46bb770108779 - arg2_md5a46bb770108779.getZ()) * Math.cos(arg5_md5a46bb770108779)
               )
               / arg4_md5a46bb770108779,
            2.0
         )
         - 1.0;
   }

   private int heightDependentRadiusEllipse(int arg0_m8725e04df9c6a9d9, int arg1_m8725e04df9c6a9d9, int arg2_m8725e04df9c6a9d9) {
      float local4_1_m8725e04df9c6a9d9 = 1.0F;
      float local5_2_m8725e04df9c6a9d9 = (1.0F - (float)Math.pow(arg0_m8725e04df9c6a9d9, 2.0) / (arg1_m8725e04df9c6a9d9 * 1.0F)) * arg2_m8725e04df9c6a9d9;
      return Mth.ceil(local5_2_m8725e04df9c6a9d9 / 2.0F);
   }

   private int getEllipseC(int arg0_mb7802da70f4efc92, int arg1_mb7802da70f4efc92, int arg2_mb7802da70f4efc92) {
      int local4_1_mb7802da70f4efc92 = arg2_mb7802da70f4efc92;
      if (arg0_mb7802da70f4efc92 > 0 && arg1_mb7802da70f4efc92 - arg0_mb7802da70f4efc92 <= 3) {
         local4_1_mb7802da70f4efc92 = arg2_mb7802da70f4efc92 - (4 - (arg1_mb7802da70f4efc92 - arg0_mb7802da70f4efc92));
      }

      return local4_1_mb7802da70f4efc92;
   }

   private int heightDependentRadiusSteep(
      RandomSource arg0_mafc4ab9c04c20121, int arg1_mafc4ab9c04c20121, int arg2_mafc4ab9c04c20121, int arg3_mafc4ab9c04c20121
   ) {
      float local5_1_mafc4ab9c04c20121 = 1.0F + arg0_mafc4ab9c04c20121.nextFloat() / 2.0F;
      float local6_2_mafc4ab9c04c20121 = (1.0F - arg1_mafc4ab9c04c20121 / (arg2_mafc4ab9c04c20121 * local5_1_mafc4ab9c04c20121)) * arg3_mafc4ab9c04c20121;
      return Mth.ceil(local6_2_mafc4ab9c04c20121 / 2.0F);
   }

   @Override
   public boolean place(FeaturePlaceContext<BlockStateConfiguration> arg0_m5fde2e66792c81a0) {
      BlockPos local2_1_m5fde2e66792c81a0 = arg0_m5fde2e66792c81a0.origin();
      WorldGenLevel local3_2_m5fde2e66792c81a0 = arg0_m5fde2e66792c81a0.level();
      local2_1_m5fde2e66792c81a0 = new BlockPos(
         local2_1_m5fde2e66792c81a0.getX(), arg0_m5fde2e66792c81a0.chunkGenerator().getSeaLevel(), local2_1_m5fde2e66792c81a0.getZ()
      );
      RandomSource local4_3_m5fde2e66792c81a0 = arg0_m5fde2e66792c81a0.random();
      boolean local5_6_m5fde2e66792c81a0 = local4_3_m5fde2e66792c81a0.nextDouble() > 0.7;
      BlockState local6_7_m5fde2e66792c81a0 = arg0_m5fde2e66792c81a0.config().state;
      double local7_8_m5fde2e66792c81a0 = local4_3_m5fde2e66792c81a0.nextDouble() * 2.0 * Math.PI;
      int local9_9_m5fde2e66792c81a0 = 11 - local4_3_m5fde2e66792c81a0.nextInt(5);
      int local10_10_m5fde2e66792c81a0 = 3 + local4_3_m5fde2e66792c81a0.nextInt(3);
      boolean local11_13_m5fde2e66792c81a0 = local4_3_m5fde2e66792c81a0.nextDouble() > 0.7;
      int local12_14_m5fde2e66792c81a0 = 11;
      int local13_17_m5fde2e66792c81a0 = local11_13_m5fde2e66792c81a0 ? local4_3_m5fde2e66792c81a0.nextInt(6) + 6 : local4_3_m5fde2e66792c81a0.nextInt(15) + 3;
      if (!local11_13_m5fde2e66792c81a0 && local4_3_m5fde2e66792c81a0.nextDouble() > 0.9) {
         local13_17_m5fde2e66792c81a0 += local4_3_m5fde2e66792c81a0.nextInt(19) + 7;
      }

      int local14_19_m5fde2e66792c81a0 = Math.min(local13_17_m5fde2e66792c81a0 + local4_3_m5fde2e66792c81a0.nextInt(11), 18);
      int local15_20_m5fde2e66792c81a0 = Math.min(
         local13_17_m5fde2e66792c81a0 + local4_3_m5fde2e66792c81a0.nextInt(7) - local4_3_m5fde2e66792c81a0.nextInt(5), 11
      );
      int local16_23_m5fde2e66792c81a0 = local11_13_m5fde2e66792c81a0 ? local9_9_m5fde2e66792c81a0 : 11;

      for (int local17_24_m5fde2e66792c81a0 = -local16_23_m5fde2e66792c81a0;
         local17_24_m5fde2e66792c81a0 < local16_23_m5fde2e66792c81a0;
         local17_24_m5fde2e66792c81a0++
      ) {
         for (int local18_25_m5fde2e66792c81a0 = -local16_23_m5fde2e66792c81a0;
            local18_25_m5fde2e66792c81a0 < local16_23_m5fde2e66792c81a0;
            local18_25_m5fde2e66792c81a0++
         ) {
            for (int local19_26_m5fde2e66792c81a0 = 0; local19_26_m5fde2e66792c81a0 < local13_17_m5fde2e66792c81a0; local19_26_m5fde2e66792c81a0++) {
               int local20_29_m5fde2e66792c81a0 = local11_13_m5fde2e66792c81a0
                  ? this.heightDependentRadiusEllipse(local19_26_m5fde2e66792c81a0, local13_17_m5fde2e66792c81a0, local15_20_m5fde2e66792c81a0)
                  : this.heightDependentRadiusRound(
                     local4_3_m5fde2e66792c81a0, local19_26_m5fde2e66792c81a0, local13_17_m5fde2e66792c81a0, local15_20_m5fde2e66792c81a0
                  );
               if (local11_13_m5fde2e66792c81a0 || local17_24_m5fde2e66792c81a0 < local20_29_m5fde2e66792c81a0) {
                  this.generateIcebergBlock(
                     local3_2_m5fde2e66792c81a0,
                     local4_3_m5fde2e66792c81a0,
                     local2_1_m5fde2e66792c81a0,
                     local13_17_m5fde2e66792c81a0,
                     local17_24_m5fde2e66792c81a0,
                     local19_26_m5fde2e66792c81a0,
                     local18_25_m5fde2e66792c81a0,
                     local20_29_m5fde2e66792c81a0,
                     local16_23_m5fde2e66792c81a0,
                     local11_13_m5fde2e66792c81a0,
                     local10_10_m5fde2e66792c81a0,
                     local7_8_m5fde2e66792c81a0,
                     local5_6_m5fde2e66792c81a0,
                     local6_7_m5fde2e66792c81a0
                  );
               }
            }
         }
      }

      this.smooth(
         local3_2_m5fde2e66792c81a0,
         local2_1_m5fde2e66792c81a0,
         local15_20_m5fde2e66792c81a0,
         local13_17_m5fde2e66792c81a0,
         local11_13_m5fde2e66792c81a0,
         local9_9_m5fde2e66792c81a0
      );

      for (int local17_35_m5fde2e66792c81a0 = -local16_23_m5fde2e66792c81a0;
         local17_35_m5fde2e66792c81a0 < local16_23_m5fde2e66792c81a0;
         local17_35_m5fde2e66792c81a0++
      ) {
         for (int local18_36_m5fde2e66792c81a0 = -local16_23_m5fde2e66792c81a0;
            local18_36_m5fde2e66792c81a0 < local16_23_m5fde2e66792c81a0;
            local18_36_m5fde2e66792c81a0++
         ) {
            for (int local19_37_m5fde2e66792c81a0 = -1; local19_37_m5fde2e66792c81a0 > -local14_19_m5fde2e66792c81a0; local19_37_m5fde2e66792c81a0--) {
               int local20_40_m5fde2e66792c81a0 = local11_13_m5fde2e66792c81a0
                  ? Mth.ceil(local16_23_m5fde2e66792c81a0 * (1.0F - (float)Math.pow(local19_37_m5fde2e66792c81a0, 2.0) / (local14_19_m5fde2e66792c81a0 * 8.0F)))
                  : local16_23_m5fde2e66792c81a0;
               int local21_41_m5fde2e66792c81a0 = this.heightDependentRadiusSteep(
                  local4_3_m5fde2e66792c81a0, -local19_37_m5fde2e66792c81a0, local14_19_m5fde2e66792c81a0, local15_20_m5fde2e66792c81a0
               );
               if (local17_35_m5fde2e66792c81a0 < local21_41_m5fde2e66792c81a0) {
                  this.generateIcebergBlock(
                     local3_2_m5fde2e66792c81a0,
                     local4_3_m5fde2e66792c81a0,
                     local2_1_m5fde2e66792c81a0,
                     local14_19_m5fde2e66792c81a0,
                     local17_35_m5fde2e66792c81a0,
                     local19_37_m5fde2e66792c81a0,
                     local18_36_m5fde2e66792c81a0,
                     local21_41_m5fde2e66792c81a0,
                     local20_40_m5fde2e66792c81a0,
                     local11_13_m5fde2e66792c81a0,
                     local10_10_m5fde2e66792c81a0,
                     local7_8_m5fde2e66792c81a0,
                     local5_6_m5fde2e66792c81a0,
                     local6_7_m5fde2e66792c81a0
                  );
               }
            }
         }
      }

      boolean local17_50_m5fde2e66792c81a0 = local11_13_m5fde2e66792c81a0
         ? local4_3_m5fde2e66792c81a0.nextDouble() > 0.1
         : local4_3_m5fde2e66792c81a0.nextDouble() > 0.7;
      if (local17_50_m5fde2e66792c81a0) {
         this.generateCutOut(
            local4_3_m5fde2e66792c81a0,
            local3_2_m5fde2e66792c81a0,
            local15_20_m5fde2e66792c81a0,
            local13_17_m5fde2e66792c81a0,
            local2_1_m5fde2e66792c81a0,
            local11_13_m5fde2e66792c81a0,
            local9_9_m5fde2e66792c81a0,
            local7_8_m5fde2e66792c81a0,
            local10_10_m5fde2e66792c81a0
         );
      }

      return true;
   }

   private static boolean isIcebergState(BlockState arg0_ma49ab048501b3cde) {
      return arg0_ma49ab048501b3cde.is(Blocks.PACKED_ICE) || arg0_ma49ab048501b3cde.is(Blocks.SNOW_BLOCK) || arg0_ma49ab048501b3cde.is(Blocks.BLUE_ICE);
   }

   private void generateCutOut(
      RandomSource arg0_m9fff087c2e763500,
      LevelAccessor arg1_m9fff087c2e763500,
      int arg2_m9fff087c2e763500,
      int arg3_m9fff087c2e763500,
      BlockPos arg4_m9fff087c2e763500,
      boolean arg5_m9fff087c2e763500,
      int arg6_m9fff087c2e763500,
      double arg7_m9fff087c2e763500,
      int arg8_m9fff087c2e763500
   ) {
      int local11_3_m9fff087c2e763500 = arg0_m9fff087c2e763500.nextBoolean() ? -1 : 1;
      int local12_6_m9fff087c2e763500 = arg0_m9fff087c2e763500.nextBoolean() ? -1 : 1;
      int local13_7_m9fff087c2e763500 = arg0_m9fff087c2e763500.nextInt(Math.max(arg2_m9fff087c2e763500 / 2 - 2, 1));
      if (arg0_m9fff087c2e763500.nextBoolean()) {
         local13_7_m9fff087c2e763500 = arg2_m9fff087c2e763500 / 2
            + 1
            - arg0_m9fff087c2e763500.nextInt(Math.max(arg2_m9fff087c2e763500 - arg2_m9fff087c2e763500 / 2 - 1, 1));
      }

      int local14_9_m9fff087c2e763500 = arg0_m9fff087c2e763500.nextInt(Math.max(arg2_m9fff087c2e763500 / 2 - 2, 1));
      if (arg0_m9fff087c2e763500.nextBoolean()) {
         local14_9_m9fff087c2e763500 = arg2_m9fff087c2e763500 / 2
            + 1
            - arg0_m9fff087c2e763500.nextInt(Math.max(arg2_m9fff087c2e763500 - arg2_m9fff087c2e763500 / 2 - 1, 1));
      }

      if (arg5_m9fff087c2e763500) {
         local13_7_m9fff087c2e763500 = local14_9_m9fff087c2e763500 = arg0_m9fff087c2e763500.nextInt(Math.max(arg6_m9fff087c2e763500 - 5, 1));
      }

      BlockPos local15_12_m9fff087c2e763500 = new BlockPos(
         local11_3_m9fff087c2e763500 * local13_7_m9fff087c2e763500, 0, local12_6_m9fff087c2e763500 * local14_9_m9fff087c2e763500
      );
      double local16_15_m9fff087c2e763500 = arg5_m9fff087c2e763500
         ? arg7_m9fff087c2e763500 + (Math.PI / 2)
         : arg0_m9fff087c2e763500.nextDouble() * 2.0 * Math.PI;

      for (int local18_16_m9fff087c2e763500 = 0; local18_16_m9fff087c2e763500 < arg3_m9fff087c2e763500 - 3; local18_16_m9fff087c2e763500++) {
         int local19_17_m9fff087c2e763500 = this.heightDependentRadiusRound(
            arg0_m9fff087c2e763500, local18_16_m9fff087c2e763500, arg3_m9fff087c2e763500, arg2_m9fff087c2e763500
         );
         this.carve(
            local19_17_m9fff087c2e763500,
            local18_16_m9fff087c2e763500,
            arg4_m9fff087c2e763500,
            arg1_m9fff087c2e763500,
            false,
            local16_15_m9fff087c2e763500,
            local15_12_m9fff087c2e763500,
            arg6_m9fff087c2e763500,
            arg8_m9fff087c2e763500
         );
      }

      for (int local18_20_m9fff087c2e763500 = -1;
         local18_20_m9fff087c2e763500 > -arg3_m9fff087c2e763500 + arg0_m9fff087c2e763500.nextInt(5);
         local18_20_m9fff087c2e763500--
      ) {
         int local19_21_m9fff087c2e763500 = this.heightDependentRadiusSteep(
            arg0_m9fff087c2e763500, -local18_20_m9fff087c2e763500, arg3_m9fff087c2e763500, arg2_m9fff087c2e763500
         );
         this.carve(
            local19_21_m9fff087c2e763500,
            local18_20_m9fff087c2e763500,
            arg4_m9fff087c2e763500,
            arg1_m9fff087c2e763500,
            true,
            local16_15_m9fff087c2e763500,
            local15_12_m9fff087c2e763500,
            arg6_m9fff087c2e763500,
            arg8_m9fff087c2e763500
         );
      }
   }

   private int heightDependentRadiusRound(
      RandomSource arg0_m6bc7345c81043a07, int arg1_m6bc7345c81043a07, int arg2_m6bc7345c81043a07, int arg3_m6bc7345c81043a07
   ) {
      float local5_1_m6bc7345c81043a07 = 3.5F - arg0_m6bc7345c81043a07.nextFloat();
      float local6_2_m6bc7345c81043a07 = (1.0F - (float)Math.pow(arg1_m6bc7345c81043a07, 2.0) / (arg2_m6bc7345c81043a07 * local5_1_m6bc7345c81043a07))
         * arg3_m6bc7345c81043a07;
      if (arg2_m6bc7345c81043a07 > 15 + arg0_m6bc7345c81043a07.nextInt(5)) {
         int local7_5_m6bc7345c81043a07 = arg1_m6bc7345c81043a07 < 3 + arg0_m6bc7345c81043a07.nextInt(6) ? arg1_m6bc7345c81043a07 / 2 : arg1_m6bc7345c81043a07;
         local6_2_m6bc7345c81043a07 = (1.0F - local7_5_m6bc7345c81043a07 / (arg2_m6bc7345c81043a07 * local5_1_m6bc7345c81043a07 * 0.4F))
            * arg3_m6bc7345c81043a07;
      }

      return Mth.ceil(local6_2_m6bc7345c81043a07 / 2.0F);
   }

   private void smooth(
      LevelAccessor arg0_m2af67ce6eb610d21,
      BlockPos arg1_m2af67ce6eb610d21,
      int arg2_m2af67ce6eb610d21,
      int arg3_m2af67ce6eb610d21,
      boolean arg4_m2af67ce6eb610d21,
      int arg5_m2af67ce6eb610d21
   ) {
      int local7_3_m2af67ce6eb610d21 = arg4_m2af67ce6eb610d21 ? arg5_m2af67ce6eb610d21 : arg2_m2af67ce6eb610d21 / 2;

      for (int local8_4_m2af67ce6eb610d21 = -local7_3_m2af67ce6eb610d21; local8_4_m2af67ce6eb610d21 <= local7_3_m2af67ce6eb610d21; local8_4_m2af67ce6eb610d21++) {
         for (int local9_5_m2af67ce6eb610d21 = -local7_3_m2af67ce6eb610d21;
            local9_5_m2af67ce6eb610d21 <= local7_3_m2af67ce6eb610d21;
            local9_5_m2af67ce6eb610d21++
         ) {
            for (int local10_6_m2af67ce6eb610d21 = 0; local10_6_m2af67ce6eb610d21 <= arg3_m2af67ce6eb610d21; local10_6_m2af67ce6eb610d21++) {
               BlockPos local11_7_m2af67ce6eb610d21 = arg1_m2af67ce6eb610d21.offset(
                  local8_4_m2af67ce6eb610d21, local10_6_m2af67ce6eb610d21, local9_5_m2af67ce6eb610d21
               );
               BlockState local12_8_m2af67ce6eb610d21 = arg0_m2af67ce6eb610d21.getBlockState(local11_7_m2af67ce6eb610d21);
               if (isIcebergState(local12_8_m2af67ce6eb610d21) || local12_8_m2af67ce6eb610d21.is(Blocks.SNOW)) {
                  if (this.belowIsAir(arg0_m2af67ce6eb610d21, local11_7_m2af67ce6eb610d21)) {
                     this.setBlock(arg0_m2af67ce6eb610d21, local11_7_m2af67ce6eb610d21, Blocks.AIR.defaultBlockState());
                     this.setBlock(arg0_m2af67ce6eb610d21, local11_7_m2af67ce6eb610d21.above(), Blocks.AIR.defaultBlockState());
                  } else if (isIcebergState(local12_8_m2af67ce6eb610d21)) {
                     BlockState[] local13_11_m2af67ce6eb610d21 = new BlockState[]{
                        arg0_m2af67ce6eb610d21.getBlockState(local11_7_m2af67ce6eb610d21.west()),
                        arg0_m2af67ce6eb610d21.getBlockState(local11_7_m2af67ce6eb610d21.east()),
                        arg0_m2af67ce6eb610d21.getBlockState(local11_7_m2af67ce6eb610d21.north()),
                        arg0_m2af67ce6eb610d21.getBlockState(local11_7_m2af67ce6eb610d21.south())
                     };
                     int local14_12_m2af67ce6eb610d21 = 0;

                     for (BlockState local18_14_m2af67ce6eb610d21 : local13_11_m2af67ce6eb610d21) {
                        if (!isIcebergState(local18_14_m2af67ce6eb610d21)) {
                           local14_12_m2af67ce6eb610d21++;
                        }
                     }

                     if (local14_12_m2af67ce6eb610d21 >= 3) {
                        this.setBlock(arg0_m2af67ce6eb610d21, local11_7_m2af67ce6eb610d21, Blocks.AIR.defaultBlockState());
                     }
                  }
               }
            }
         }
      }
   }

   private double signedDistanceCircle(
      int arg0_m8dbf78d69fab0c44, int arg1_m8dbf78d69fab0c44, BlockPos arg2_m8dbf78d69fab0c44, int arg3_m8dbf78d69fab0c44, RandomSource arg4_m8dbf78d69fab0c44
   ) {
      float local6_1_m8dbf78d69fab0c44 = 10.0F * Mth.clamp(arg4_m8dbf78d69fab0c44.nextFloat(), 0.2F, 0.8F) / arg3_m8dbf78d69fab0c44;
      return local6_1_m8dbf78d69fab0c44
         + Math.pow(arg0_m8dbf78d69fab0c44 - arg2_m8dbf78d69fab0c44.getX(), 2.0)
         + Math.pow(arg1_m8dbf78d69fab0c44 - arg2_m8dbf78d69fab0c44.getZ(), 2.0)
         - Math.pow(arg3_m8dbf78d69fab0c44, 2.0);
   }

   private void setIcebergBlock(
      BlockPos arg0_mc68aec1ae3e81728,
      LevelAccessor arg1_mc68aec1ae3e81728,
      RandomSource arg2_mc68aec1ae3e81728,
      int arg3_mc68aec1ae3e81728,
      int arg4_mc68aec1ae3e81728,
      boolean arg5_mc68aec1ae3e81728,
      boolean arg6_mc68aec1ae3e81728,
      BlockState arg7_mc68aec1ae3e81728
   ) {
      BlockState local9_1_mc68aec1ae3e81728 = arg1_mc68aec1ae3e81728.getBlockState(arg0_mc68aec1ae3e81728);
      if (local9_1_mc68aec1ae3e81728.isAir()
         || local9_1_mc68aec1ae3e81728.is(Blocks.SNOW_BLOCK)
         || local9_1_mc68aec1ae3e81728.is(Blocks.ICE)
         || local9_1_mc68aec1ae3e81728.is(Blocks.WATER)) {
         boolean local10_6_mc68aec1ae3e81728 = !arg5_mc68aec1ae3e81728 || arg2_mc68aec1ae3e81728.nextDouble() > 0.05;
         int local11_9_mc68aec1ae3e81728 = arg5_mc68aec1ae3e81728 ? 3 : 2;
         if (arg6_mc68aec1ae3e81728
            && !local9_1_mc68aec1ae3e81728.is(Blocks.WATER)
            && arg3_mc68aec1ae3e81728
               <= arg2_mc68aec1ae3e81728.nextInt(Math.max(1, arg4_mc68aec1ae3e81728 / local11_9_mc68aec1ae3e81728)) + arg4_mc68aec1ae3e81728 * 0.6
            && local10_6_mc68aec1ae3e81728) {
            this.setBlock(arg1_mc68aec1ae3e81728, arg0_mc68aec1ae3e81728, Blocks.SNOW_BLOCK.defaultBlockState());
         } else {
            this.setBlock(arg1_mc68aec1ae3e81728, arg0_mc68aec1ae3e81728, arg7_mc68aec1ae3e81728);
         }
      }
   }

   private void removeFloatingSnowLayer(LevelAccessor arg0_mdf1dbe9edd0368b8, BlockPos arg1_mdf1dbe9edd0368b8) {
      if (arg0_mdf1dbe9edd0368b8.getBlockState(arg1_mdf1dbe9edd0368b8.above()).is(Blocks.SNOW)) {
         this.setBlock(arg0_mdf1dbe9edd0368b8, arg1_mdf1dbe9edd0368b8.above(), Blocks.AIR.defaultBlockState());
      }
   }

   public IcebergFeature(Codec<BlockStateConfiguration> arg0_m7b95e45af14f6718) {
      super(arg0_m7b95e45af14f6718);
   }
}
