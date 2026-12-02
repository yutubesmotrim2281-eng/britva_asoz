package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;

public class HugeRedMushroomFeature extends AbstractHugeMushroomFeature {
   @Override
   protected int getTreeRadiusForHeight(int arg0_mdb9929383ff31311, int arg1_mdb9929383ff31311, int arg2_mdb9929383ff31311, int arg3_mdb9929383ff31311) {
      int local5_1_mdb9929383ff31311 = 0;
      if (arg3_mdb9929383ff31311 < arg1_mdb9929383ff31311 && arg3_mdb9929383ff31311 >= arg1_mdb9929383ff31311 - 3) {
         local5_1_mdb9929383ff31311 = arg2_mdb9929383ff31311;
      } else if (arg3_mdb9929383ff31311 == arg1_mdb9929383ff31311) {
         local5_1_mdb9929383ff31311 = arg2_mdb9929383ff31311;
      }

      return local5_1_mdb9929383ff31311;
   }

   @Override
   protected void makeCap(
      LevelAccessor arg0_m28fd42e51e86a7b1,
      RandomSource arg1_m28fd42e51e86a7b1,
      BlockPos arg2_m28fd42e51e86a7b1,
      int arg3_m28fd42e51e86a7b1,
      BlockPos.MutableBlockPos arg4_m28fd42e51e86a7b1,
      HugeMushroomFeatureConfiguration arg5_m28fd42e51e86a7b1
   ) {
      for (int local7_1_m28fd42e51e86a7b1 = arg3_m28fd42e51e86a7b1 - 3; local7_1_m28fd42e51e86a7b1 <= arg3_m28fd42e51e86a7b1; local7_1_m28fd42e51e86a7b1++) {
         int local8_4_m28fd42e51e86a7b1 = local7_1_m28fd42e51e86a7b1 < arg3_m28fd42e51e86a7b1
            ? arg5_m28fd42e51e86a7b1.foliageRadius
            : arg5_m28fd42e51e86a7b1.foliageRadius - 1;
         int local9_5_m28fd42e51e86a7b1 = arg5_m28fd42e51e86a7b1.foliageRadius - 2;

         for (int local10_6_m28fd42e51e86a7b1 = -local8_4_m28fd42e51e86a7b1;
            local10_6_m28fd42e51e86a7b1 <= local8_4_m28fd42e51e86a7b1;
            local10_6_m28fd42e51e86a7b1++
         ) {
            for (int local11_7_m28fd42e51e86a7b1 = -local8_4_m28fd42e51e86a7b1;
               local11_7_m28fd42e51e86a7b1 <= local8_4_m28fd42e51e86a7b1;
               local11_7_m28fd42e51e86a7b1++
            ) {
               boolean local12_10_m28fd42e51e86a7b1 = local10_6_m28fd42e51e86a7b1 == -local8_4_m28fd42e51e86a7b1;
               boolean local13_13_m28fd42e51e86a7b1 = local10_6_m28fd42e51e86a7b1 == local8_4_m28fd42e51e86a7b1;
               boolean local14_16_m28fd42e51e86a7b1 = local11_7_m28fd42e51e86a7b1 == -local8_4_m28fd42e51e86a7b1;
               boolean local15_19_m28fd42e51e86a7b1 = local11_7_m28fd42e51e86a7b1 == local8_4_m28fd42e51e86a7b1;
               boolean local16_23_m28fd42e51e86a7b1 = local12_10_m28fd42e51e86a7b1 || local13_13_m28fd42e51e86a7b1;
               boolean local17_27_m28fd42e51e86a7b1 = local14_16_m28fd42e51e86a7b1 || local15_19_m28fd42e51e86a7b1;
               if (local7_1_m28fd42e51e86a7b1 >= arg3_m28fd42e51e86a7b1 || local16_23_m28fd42e51e86a7b1 != local17_27_m28fd42e51e86a7b1) {
                  arg4_m28fd42e51e86a7b1.setWithOffset(
                     arg2_m28fd42e51e86a7b1, local10_6_m28fd42e51e86a7b1, local7_1_m28fd42e51e86a7b1, local11_7_m28fd42e51e86a7b1
                  );
                  if (!arg0_m28fd42e51e86a7b1.getBlockState(arg4_m28fd42e51e86a7b1).isSolidRender()) {
                     BlockState local18_29_m28fd42e51e86a7b1 = arg5_m28fd42e51e86a7b1.capProvider.getState(arg1_m28fd42e51e86a7b1, arg2_m28fd42e51e86a7b1);
                     if (local18_29_m28fd42e51e86a7b1.hasProperty(HugeMushroomBlock.WEST)
                        && local18_29_m28fd42e51e86a7b1.hasProperty(HugeMushroomBlock.EAST)
                        && local18_29_m28fd42e51e86a7b1.hasProperty(HugeMushroomBlock.NORTH)
                        && local18_29_m28fd42e51e86a7b1.hasProperty(HugeMushroomBlock.SOUTH)
                        && local18_29_m28fd42e51e86a7b1.hasProperty(HugeMushroomBlock.UP)) {
                        local18_29_m28fd42e51e86a7b1 = local18_29_m28fd42e51e86a7b1.setValue(
                              HugeMushroomBlock.UP, local7_1_m28fd42e51e86a7b1 >= arg3_m28fd42e51e86a7b1 - 1
                           )
                           .setValue(HugeMushroomBlock.WEST, local10_6_m28fd42e51e86a7b1 < -local9_5_m28fd42e51e86a7b1)
                           .setValue(HugeMushroomBlock.EAST, local10_6_m28fd42e51e86a7b1 > local9_5_m28fd42e51e86a7b1)
                           .setValue(HugeMushroomBlock.NORTH, local11_7_m28fd42e51e86a7b1 < -local9_5_m28fd42e51e86a7b1)
                           .setValue(HugeMushroomBlock.SOUTH, local11_7_m28fd42e51e86a7b1 > local9_5_m28fd42e51e86a7b1);
                     }

                     this.setBlock(arg0_m28fd42e51e86a7b1, arg4_m28fd42e51e86a7b1, local18_29_m28fd42e51e86a7b1);
                  }
               }
            }
         }
      }
   }

   public HugeRedMushroomFeature(Codec<HugeMushroomFeatureConfiguration> arg0_m30e98b585f7cc91b) {
      super(arg0_m30e98b585f7cc91b);
   }
}
