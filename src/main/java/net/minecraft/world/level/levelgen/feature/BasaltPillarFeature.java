package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BasaltPillarFeature extends Feature<NoneFeatureConfiguration> {
   private void placeBaseHangOff(LevelAccessor arg0_m2570804c0d75d821, RandomSource arg1_m2570804c0d75d821, BlockPos arg2_m2570804c0d75d821) {
      if (arg1_m2570804c0d75d821.nextBoolean()) {
         arg0_m2570804c0d75d821.setBlock(arg2_m2570804c0d75d821, Blocks.BASALT.defaultBlockState(), 2);
      }
   }

   private boolean placeHangOff(LevelAccessor arg0_m758e8ae753aa77b5, RandomSource arg1_m758e8ae753aa77b5, BlockPos arg2_m758e8ae753aa77b5) {
      if (arg1_m758e8ae753aa77b5.nextInt(10) != 0) {
         arg0_m758e8ae753aa77b5.setBlock(arg2_m758e8ae753aa77b5, Blocks.BASALT.defaultBlockState(), 2);
         return true;
      } else {
         return false;
      }
   }

   public BasaltPillarFeature(Codec<NoneFeatureConfiguration> arg0_m7ad0c17af97fd12a) {
      super(arg0_m7ad0c17af97fd12a);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mef203f9a89c58844) {
      BlockPos local2_1_mef203f9a89c58844 = arg0_mef203f9a89c58844.origin();
      WorldGenLevel local3_2_mef203f9a89c58844 = arg0_mef203f9a89c58844.level();
      RandomSource local4_3_mef203f9a89c58844 = arg0_mef203f9a89c58844.random();
      if (local3_2_mef203f9a89c58844.isEmptyBlock(local2_1_mef203f9a89c58844) && !local3_2_mef203f9a89c58844.isEmptyBlock(local2_1_mef203f9a89c58844.above())) {
         BlockPos.MutableBlockPos local5_4_mef203f9a89c58844 = local2_1_mef203f9a89c58844.mutable();
         BlockPos.MutableBlockPos local6_5_mef203f9a89c58844 = local2_1_mef203f9a89c58844.mutable();
         boolean local7_6_mef203f9a89c58844 = true;
         boolean local8_7_mef203f9a89c58844 = true;
         boolean local9_8_mef203f9a89c58844 = true;
         boolean local10_9_mef203f9a89c58844 = true;

         while (local3_2_mef203f9a89c58844.isEmptyBlock(local5_4_mef203f9a89c58844)) {
            if (local3_2_mef203f9a89c58844.isOutsideBuildHeight(local5_4_mef203f9a89c58844)) {
               return true;
            }

            local3_2_mef203f9a89c58844.setBlock(local5_4_mef203f9a89c58844, Blocks.BASALT.defaultBlockState(), 2);
            local7_6_mef203f9a89c58844 = local7_6_mef203f9a89c58844
               && this.placeHangOff(
                  local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.NORTH)
               );
            local8_7_mef203f9a89c58844 = local8_7_mef203f9a89c58844
               && this.placeHangOff(
                  local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.SOUTH)
               );
            local9_8_mef203f9a89c58844 = local9_8_mef203f9a89c58844
               && this.placeHangOff(
                  local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.WEST)
               );
            local10_9_mef203f9a89c58844 = local10_9_mef203f9a89c58844
               && this.placeHangOff(
                  local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.EAST)
               );
            local5_4_mef203f9a89c58844.move(Direction.DOWN);
         }

         local5_4_mef203f9a89c58844.move(Direction.UP);
         this.placeBaseHangOff(
            local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.NORTH)
         );
         this.placeBaseHangOff(
            local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.SOUTH)
         );
         this.placeBaseHangOff(
            local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.WEST)
         );
         this.placeBaseHangOff(
            local3_2_mef203f9a89c58844, local4_3_mef203f9a89c58844, local6_5_mef203f9a89c58844.setWithOffset(local5_4_mef203f9a89c58844, Direction.EAST)
         );
         local5_4_mef203f9a89c58844.move(Direction.DOWN);
         BlockPos.MutableBlockPos local11_20_mef203f9a89c58844 = new BlockPos.MutableBlockPos();

         for (int local12_21_mef203f9a89c58844 = -3; local12_21_mef203f9a89c58844 < 4; local12_21_mef203f9a89c58844++) {
            for (int local13_22_mef203f9a89c58844 = -3; local13_22_mef203f9a89c58844 < 4; local13_22_mef203f9a89c58844++) {
               int local14_23_mef203f9a89c58844 = Mth.abs(local12_21_mef203f9a89c58844) * Mth.abs(local13_22_mef203f9a89c58844);
               if (local4_3_mef203f9a89c58844.nextInt(10) < 10 - local14_23_mef203f9a89c58844) {
                  local11_20_mef203f9a89c58844.set(local5_4_mef203f9a89c58844.offset(local12_21_mef203f9a89c58844, 0, local13_22_mef203f9a89c58844));
                  int local15_24_mef203f9a89c58844 = 3;

                  while (local3_2_mef203f9a89c58844.isEmptyBlock(local6_5_mef203f9a89c58844.setWithOffset(local11_20_mef203f9a89c58844, Direction.DOWN))) {
                     local11_20_mef203f9a89c58844.move(Direction.DOWN);
                     if (--local15_24_mef203f9a89c58844 <= 0) {
                        break;
                     }
                  }

                  if (!local3_2_mef203f9a89c58844.isEmptyBlock(local6_5_mef203f9a89c58844.setWithOffset(local11_20_mef203f9a89c58844, Direction.DOWN))) {
                     local3_2_mef203f9a89c58844.setBlock(local11_20_mef203f9a89c58844, Blocks.BASALT.defaultBlockState(), 2);
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
