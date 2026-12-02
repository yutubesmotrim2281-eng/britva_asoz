package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ClampedNormalFloat;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.feature.configurations.DripstoneClusterConfiguration;

public class DripstoneClusterFeature extends Feature<DripstoneClusterConfiguration> {
   public DripstoneClusterFeature(Codec<DripstoneClusterConfiguration> arg0_mcab7f4b9acd94356) {
      super(arg0_mcab7f4b9acd94356);
   }

   @Override
   public boolean place(FeaturePlaceContext<DripstoneClusterConfiguration> arg0_m2ded5521222d872f) {
      WorldGenLevel local2_1_m2ded5521222d872f = arg0_m2ded5521222d872f.level();
      BlockPos local3_2_m2ded5521222d872f = arg0_m2ded5521222d872f.origin();
      DripstoneClusterConfiguration local4_3_m2ded5521222d872f = arg0_m2ded5521222d872f.config();
      RandomSource local5_4_m2ded5521222d872f = arg0_m2ded5521222d872f.random();
      if (!DripstoneUtils.isEmptyOrWater(local2_1_m2ded5521222d872f, local3_2_m2ded5521222d872f)) {
         return false;
      }

      int local6_6_m2ded5521222d872f = local4_3_m2ded5521222d872f.height.sample(local5_4_m2ded5521222d872f);
      float local7_7_m2ded5521222d872f = local4_3_m2ded5521222d872f.wetness.sample(local5_4_m2ded5521222d872f);
      float local8_8_m2ded5521222d872f = local4_3_m2ded5521222d872f.density.sample(local5_4_m2ded5521222d872f);
      int local9_9_m2ded5521222d872f = local4_3_m2ded5521222d872f.radius.sample(local5_4_m2ded5521222d872f);
      int local10_10_m2ded5521222d872f = local4_3_m2ded5521222d872f.radius.sample(local5_4_m2ded5521222d872f);

      for (int local11_11_m2ded5521222d872f = -local9_9_m2ded5521222d872f;
         local11_11_m2ded5521222d872f <= local9_9_m2ded5521222d872f;
         local11_11_m2ded5521222d872f++
      ) {
         for (int local12_12_m2ded5521222d872f = -local10_10_m2ded5521222d872f;
            local12_12_m2ded5521222d872f <= local10_10_m2ded5521222d872f;
            local12_12_m2ded5521222d872f++
         ) {
            double local13_13_m2ded5521222d872f = this.getChanceOfStalagmiteOrStalactite(
               local9_9_m2ded5521222d872f, local10_10_m2ded5521222d872f, local11_11_m2ded5521222d872f, local12_12_m2ded5521222d872f, local4_3_m2ded5521222d872f
            );
            BlockPos local15_14_m2ded5521222d872f = local3_2_m2ded5521222d872f.offset(local11_11_m2ded5521222d872f, 0, local12_12_m2ded5521222d872f);
            this.placeColumn(
               local2_1_m2ded5521222d872f,
               local5_4_m2ded5521222d872f,
               local15_14_m2ded5521222d872f,
               local11_11_m2ded5521222d872f,
               local12_12_m2ded5521222d872f,
               local7_7_m2ded5521222d872f,
               local13_13_m2ded5521222d872f,
               local6_6_m2ded5521222d872f,
               local8_8_m2ded5521222d872f,
               local4_3_m2ded5521222d872f
            );
         }
      }

      return true;
   }

   private boolean canBeAdjacentToWater(LevelAccessor arg0_m31ec28f8ada673d4, BlockPos arg1_m31ec28f8ada673d4) {
      BlockState local3_1_m31ec28f8ada673d4 = arg0_m31ec28f8ada673d4.getBlockState(arg1_m31ec28f8ada673d4);
      return local3_1_m31ec28f8ada673d4.is(BlockTags.BASE_STONE_OVERWORLD) || local3_1_m31ec28f8ada673d4.getFluidState().is(FluidTags.WATER);
   }

   private double getChanceOfStalagmiteOrStalactite(
      int arg0_ma302383a402ae9d3,
      int arg1_ma302383a402ae9d3,
      int arg2_ma302383a402ae9d3,
      int arg3_ma302383a402ae9d3,
      DripstoneClusterConfiguration arg4_ma302383a402ae9d3
   ) {
      int local6_1_ma302383a402ae9d3 = arg0_ma302383a402ae9d3 - Math.abs(arg2_ma302383a402ae9d3);
      int local7_2_ma302383a402ae9d3 = arg1_ma302383a402ae9d3 - Math.abs(arg3_ma302383a402ae9d3);
      int local8_3_ma302383a402ae9d3 = Math.min(local6_1_ma302383a402ae9d3, local7_2_ma302383a402ae9d3);
      return Mth.clampedMap(
         local8_3_ma302383a402ae9d3,
         0.0F,
         arg4_ma302383a402ae9d3.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn,
         arg4_ma302383a402ae9d3.chanceOfDripstoneColumnAtMaxDistanceFromCenter,
         1.0F
      );
   }

   private boolean isLava(LevelReader arg0_mb441b6c7b736fd36, BlockPos arg1_mb441b6c7b736fd36) {
      return arg0_mb441b6c7b736fd36.getBlockState(arg1_mb441b6c7b736fd36).is(Blocks.LAVA);
   }

   private void placeColumn(
      WorldGenLevel arg0_m7da2c003495c6964,
      RandomSource arg1_m7da2c003495c6964,
      BlockPos arg2_m7da2c003495c6964,
      int arg3_m7da2c003495c6964,
      int arg4_m7da2c003495c6964,
      float arg5_m7da2c003495c6964,
      double arg6_m7da2c003495c6964,
      int arg7_m7da2c003495c6964,
      float arg8_m7da2c003495c6964,
      DripstoneClusterConfiguration arg9_m7da2c003495c6964
   ) {
      Optional<Column> local12_1_m7da2c003495c6964 = Column.scan(
         arg0_m7da2c003495c6964,
         arg2_m7da2c003495c6964,
         arg9_m7da2c003495c6964.floorToCeilingSearchRange,
         DripstoneUtils::isEmptyOrWater,
         DripstoneUtils::isNeitherEmptyNorWater
      );
      if (!local12_1_m7da2c003495c6964.isEmpty()) {
         OptionalInt local13_2_m7da2c003495c6964 = local12_1_m7da2c003495c6964.get().getCeiling();
         OptionalInt local14_3_m7da2c003495c6964 = local12_1_m7da2c003495c6964.get().getFloor();
         if (!local13_2_m7da2c003495c6964.isEmpty() || !local14_3_m7da2c003495c6964.isEmpty()) {
            boolean local15_7_m7da2c003495c6964 = arg1_m7da2c003495c6964.nextFloat() < arg5_m7da2c003495c6964;
            Column local16_9_m7da2c003495c6964;
            if (local15_7_m7da2c003495c6964
               && local14_3_m7da2c003495c6964.isPresent()
               && this.canPlacePool(arg0_m7da2c003495c6964, arg2_m7da2c003495c6964.atY(local14_3_m7da2c003495c6964.getAsInt()))) {
               int local17_8_m7da2c003495c6964 = local14_3_m7da2c003495c6964.getAsInt();
               local16_9_m7da2c003495c6964 = local12_1_m7da2c003495c6964.get().withFloor(OptionalInt.of(local17_8_m7da2c003495c6964 - 1));
               arg0_m7da2c003495c6964.setBlock(arg2_m7da2c003495c6964.atY(local17_8_m7da2c003495c6964), Blocks.WATER.defaultBlockState(), 2);
            } else {
               local16_9_m7da2c003495c6964 = local12_1_m7da2c003495c6964.get();
            }

            OptionalInt local17_13_m7da2c003495c6964 = local16_9_m7da2c003495c6964.getFloor();
            boolean local18_16_m7da2c003495c6964 = arg1_m7da2c003495c6964.nextDouble() < arg6_m7da2c003495c6964;
            int local19_21_m7da2c003495c6964;
            if (local13_2_m7da2c003495c6964.isPresent()
               && local18_16_m7da2c003495c6964
               && !this.isLava(arg0_m7da2c003495c6964, arg2_m7da2c003495c6964.atY(local13_2_m7da2c003495c6964.getAsInt()))) {
               int local20_17_m7da2c003495c6964 = arg9_m7da2c003495c6964.dripstoneBlockLayerThickness.sample(arg1_m7da2c003495c6964);
               this.replaceBlocksWithDripstoneBlocks(
                  arg0_m7da2c003495c6964, arg2_m7da2c003495c6964.atY(local13_2_m7da2c003495c6964.getAsInt()), local20_17_m7da2c003495c6964, Direction.UP
               );
               int local21_18_m7da2c003495c6964;
               if (local17_13_m7da2c003495c6964.isPresent()) {
                  local21_18_m7da2c003495c6964 = Math.min(
                     arg7_m7da2c003495c6964, local13_2_m7da2c003495c6964.getAsInt() - local17_13_m7da2c003495c6964.getAsInt()
                  );
               } else {
                  local21_18_m7da2c003495c6964 = arg7_m7da2c003495c6964;
               }

               local19_21_m7da2c003495c6964 = this.getDripstoneHeight(
                  arg1_m7da2c003495c6964,
                  arg3_m7da2c003495c6964,
                  arg4_m7da2c003495c6964,
                  arg8_m7da2c003495c6964,
                  local21_18_m7da2c003495c6964,
                  arg9_m7da2c003495c6964
               );
            } else {
               local19_21_m7da2c003495c6964 = 0;
            }

            boolean local20_26_m7da2c003495c6964 = arg1_m7da2c003495c6964.nextDouble() < arg6_m7da2c003495c6964;
            int local21_28_m7da2c003495c6964;
            if (local17_13_m7da2c003495c6964.isPresent()
               && local20_26_m7da2c003495c6964
               && !this.isLava(arg0_m7da2c003495c6964, arg2_m7da2c003495c6964.atY(local17_13_m7da2c003495c6964.getAsInt()))) {
               int local22_27_m7da2c003495c6964 = arg9_m7da2c003495c6964.dripstoneBlockLayerThickness.sample(arg1_m7da2c003495c6964);
               this.replaceBlocksWithDripstoneBlocks(
                  arg0_m7da2c003495c6964, arg2_m7da2c003495c6964.atY(local17_13_m7da2c003495c6964.getAsInt()), local22_27_m7da2c003495c6964, Direction.DOWN
               );
               if (local13_2_m7da2c003495c6964.isPresent()) {
                  local21_28_m7da2c003495c6964 = Math.max(
                     0,
                     local19_21_m7da2c003495c6964
                        + Mth.randomBetweenInclusive(
                           arg1_m7da2c003495c6964,
                           -arg9_m7da2c003495c6964.maxStalagmiteStalactiteHeightDiff,
                           arg9_m7da2c003495c6964.maxStalagmiteStalactiteHeightDiff
                        )
                  );
               } else {
                  local21_28_m7da2c003495c6964 = this.getDripstoneHeight(
                     arg1_m7da2c003495c6964,
                     arg3_m7da2c003495c6964,
                     arg4_m7da2c003495c6964,
                     arg8_m7da2c003495c6964,
                     arg7_m7da2c003495c6964,
                     arg9_m7da2c003495c6964
                  );
               }
            } else {
               local21_28_m7da2c003495c6964 = 0;
            }

            int local23_39_m7da2c003495c6964;
            int local22_40_m7da2c003495c6964;
            if (local13_2_m7da2c003495c6964.isPresent()
               && local17_13_m7da2c003495c6964.isPresent()
               && local13_2_m7da2c003495c6964.getAsInt() - local19_21_m7da2c003495c6964
                  <= local17_13_m7da2c003495c6964.getAsInt() + local21_28_m7da2c003495c6964) {
               int local24_33_m7da2c003495c6964 = local17_13_m7da2c003495c6964.getAsInt();
               int local25_34_m7da2c003495c6964 = local13_2_m7da2c003495c6964.getAsInt();
               int local26_35_m7da2c003495c6964 = Math.max(local25_34_m7da2c003495c6964 - local19_21_m7da2c003495c6964, local24_33_m7da2c003495c6964 + 1);
               int local27_36_m7da2c003495c6964 = Math.min(local24_33_m7da2c003495c6964 + local21_28_m7da2c003495c6964, local25_34_m7da2c003495c6964 - 1);
               int local28_37_m7da2c003495c6964 = Mth.randomBetweenInclusive(
                  arg1_m7da2c003495c6964, local26_35_m7da2c003495c6964, local27_36_m7da2c003495c6964 + 1
               );
               int local29_38_m7da2c003495c6964 = local28_37_m7da2c003495c6964 - 1;
               local23_39_m7da2c003495c6964 = local25_34_m7da2c003495c6964 - local28_37_m7da2c003495c6964;
               local22_40_m7da2c003495c6964 = local29_38_m7da2c003495c6964 - local24_33_m7da2c003495c6964;
            } else {
               local23_39_m7da2c003495c6964 = local19_21_m7da2c003495c6964;
               local22_40_m7da2c003495c6964 = local21_28_m7da2c003495c6964;
            }

            boolean local24_46_m7da2c003495c6964 = arg1_m7da2c003495c6964.nextBoolean()
               && local23_39_m7da2c003495c6964 > 0
               && local22_40_m7da2c003495c6964 > 0
               && local16_9_m7da2c003495c6964.getHeight().isPresent()
               && local23_39_m7da2c003495c6964 + local22_40_m7da2c003495c6964 == local16_9_m7da2c003495c6964.getHeight().getAsInt();
            if (local13_2_m7da2c003495c6964.isPresent()) {
               DripstoneUtils.growPointedDripstone(
                  arg0_m7da2c003495c6964,
                  arg2_m7da2c003495c6964.atY(local13_2_m7da2c003495c6964.getAsInt() - 1),
                  Direction.DOWN,
                  local23_39_m7da2c003495c6964,
                  local24_46_m7da2c003495c6964
               );
            }

            if (local17_13_m7da2c003495c6964.isPresent()) {
               DripstoneUtils.growPointedDripstone(
                  arg0_m7da2c003495c6964,
                  arg2_m7da2c003495c6964.atY(local17_13_m7da2c003495c6964.getAsInt() + 1),
                  Direction.UP,
                  local22_40_m7da2c003495c6964,
                  local24_46_m7da2c003495c6964
               );
            }
         }
      }
   }

   private boolean canPlacePool(WorldGenLevel arg0_m3b08845defe1eb9d, BlockPos arg1_m3b08845defe1eb9d) {
      BlockState local3_1_m3b08845defe1eb9d = arg0_m3b08845defe1eb9d.getBlockState(arg1_m3b08845defe1eb9d);
      if (!local3_1_m3b08845defe1eb9d.is(Blocks.WATER)
         && !local3_1_m3b08845defe1eb9d.is(Blocks.DRIPSTONE_BLOCK)
         && !local3_1_m3b08845defe1eb9d.is(Blocks.POINTED_DRIPSTONE)) {
         if (arg0_m3b08845defe1eb9d.getBlockState(arg1_m3b08845defe1eb9d.above()).getFluidState().is(FluidTags.WATER)) {
            return false;
         }

         for (Direction local5_4_m3b08845defe1eb9d : Direction.Plane.HORIZONTAL) {
            if (!this.canBeAdjacentToWater(arg0_m3b08845defe1eb9d, arg1_m3b08845defe1eb9d.relative(local5_4_m3b08845defe1eb9d))) {
               return false;
            }
         }

         return this.canBeAdjacentToWater(arg0_m3b08845defe1eb9d, arg1_m3b08845defe1eb9d.below());
      } else {
         return false;
      }
   }

   private static float randomBetweenBiased(
      RandomSource arg0_mc3fe2ae4276ce554,
      float arg1_mc3fe2ae4276ce554,
      float arg2_mc3fe2ae4276ce554,
      float arg3_mc3fe2ae4276ce554,
      float arg4_mc3fe2ae4276ce554
   ) {
      return ClampedNormalFloat.sample(arg0_mc3fe2ae4276ce554, arg3_mc3fe2ae4276ce554, arg4_mc3fe2ae4276ce554, arg1_mc3fe2ae4276ce554, arg2_mc3fe2ae4276ce554);
   }

   private int getDripstoneHeight(
      RandomSource arg0_ma8115c3e7bebfe49,
      int arg1_ma8115c3e7bebfe49,
      int arg2_ma8115c3e7bebfe49,
      float arg3_ma8115c3e7bebfe49,
      int arg4_ma8115c3e7bebfe49,
      DripstoneClusterConfiguration arg5_ma8115c3e7bebfe49
   ) {
      if (arg0_ma8115c3e7bebfe49.nextFloat() > arg3_ma8115c3e7bebfe49) {
         return 0;
      }

      int local7_2_ma8115c3e7bebfe49 = Math.abs(arg1_ma8115c3e7bebfe49) + Math.abs(arg2_ma8115c3e7bebfe49);
      float local8_3_ma8115c3e7bebfe49 = (float)Mth.clampedMap(
         local7_2_ma8115c3e7bebfe49, 0.0, arg5_ma8115c3e7bebfe49.maxDistanceFromCenterAffectingHeightBias, arg4_ma8115c3e7bebfe49 / 2.0, 0.0
      );
      return (int)randomBetweenBiased(arg0_ma8115c3e7bebfe49, 0.0F, arg4_ma8115c3e7bebfe49, local8_3_ma8115c3e7bebfe49, arg5_ma8115c3e7bebfe49.heightDeviation);
   }

   private void replaceBlocksWithDripstoneBlocks(
      WorldGenLevel arg0_ma3c200453346a5e6, BlockPos arg1_ma3c200453346a5e6, int arg2_ma3c200453346a5e6, Direction arg3_ma3c200453346a5e6
   ) {
      BlockPos.MutableBlockPos local5_1_ma3c200453346a5e6 = arg1_ma3c200453346a5e6.mutable();

      for (int local6_2_ma3c200453346a5e6 = 0; local6_2_ma3c200453346a5e6 < arg2_ma3c200453346a5e6; local6_2_ma3c200453346a5e6++) {
         if (!DripstoneUtils.placeDripstoneBlockIfPossible(arg0_ma3c200453346a5e6, local5_1_ma3c200453346a5e6)) {
            return;
         }

         local5_1_ma3c200453346a5e6.move(arg3_ma3c200453346a5e6);
      }
   }
}
