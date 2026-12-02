package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;

public class HugeBrownMushroomFeature extends AbstractHugeMushroomFeature {
   @Override
   protected int getTreeRadiusForHeight(int arg0_mf8d7d8c628dcd849, int arg1_mf8d7d8c628dcd849, int arg2_mf8d7d8c628dcd849, int arg3_mf8d7d8c628dcd849) {
      return arg3_mf8d7d8c628dcd849 <= 3 ? 0 : arg2_mf8d7d8c628dcd849;
   }

   @Override
   protected void makeCap(
      LevelAccessor arg0_m47f73ecb0aaad7a3,
      RandomSource arg1_m47f73ecb0aaad7a3,
      BlockPos arg2_m47f73ecb0aaad7a3,
      int arg3_m47f73ecb0aaad7a3,
      BlockPos.MutableBlockPos arg4_m47f73ecb0aaad7a3,
      HugeMushroomFeatureConfiguration arg5_m47f73ecb0aaad7a3
   ) {
      int local7_1_m47f73ecb0aaad7a3 = arg5_m47f73ecb0aaad7a3.foliageRadius;

      for (int local8_2_m47f73ecb0aaad7a3 = -local7_1_m47f73ecb0aaad7a3; local8_2_m47f73ecb0aaad7a3 <= local7_1_m47f73ecb0aaad7a3; local8_2_m47f73ecb0aaad7a3++) {
         for (int local9_3_m47f73ecb0aaad7a3 = -local7_1_m47f73ecb0aaad7a3;
            local9_3_m47f73ecb0aaad7a3 <= local7_1_m47f73ecb0aaad7a3;
            local9_3_m47f73ecb0aaad7a3++
         ) {
            boolean local10_6_m47f73ecb0aaad7a3 = local8_2_m47f73ecb0aaad7a3 == -local7_1_m47f73ecb0aaad7a3;
            boolean local11_9_m47f73ecb0aaad7a3 = local8_2_m47f73ecb0aaad7a3 == local7_1_m47f73ecb0aaad7a3;
            boolean local12_12_m47f73ecb0aaad7a3 = local9_3_m47f73ecb0aaad7a3 == -local7_1_m47f73ecb0aaad7a3;
            boolean local13_15_m47f73ecb0aaad7a3 = local9_3_m47f73ecb0aaad7a3 == local7_1_m47f73ecb0aaad7a3;
            boolean local14_19_m47f73ecb0aaad7a3 = local10_6_m47f73ecb0aaad7a3 || local11_9_m47f73ecb0aaad7a3;
            boolean local15_23_m47f73ecb0aaad7a3 = local12_12_m47f73ecb0aaad7a3 || local13_15_m47f73ecb0aaad7a3;
            if (!local14_19_m47f73ecb0aaad7a3 || !local15_23_m47f73ecb0aaad7a3) {
               arg4_m47f73ecb0aaad7a3.setWithOffset(arg2_m47f73ecb0aaad7a3, local8_2_m47f73ecb0aaad7a3, arg3_m47f73ecb0aaad7a3, local9_3_m47f73ecb0aaad7a3);
               if (!arg0_m47f73ecb0aaad7a3.getBlockState(arg4_m47f73ecb0aaad7a3).isSolidRender()) {
                  boolean local16_28_m47f73ecb0aaad7a3 = local10_6_m47f73ecb0aaad7a3
                     || local15_23_m47f73ecb0aaad7a3 && local8_2_m47f73ecb0aaad7a3 == 1 - local7_1_m47f73ecb0aaad7a3;
                  boolean local17_32_m47f73ecb0aaad7a3 = local11_9_m47f73ecb0aaad7a3
                     || local15_23_m47f73ecb0aaad7a3 && local8_2_m47f73ecb0aaad7a3 == local7_1_m47f73ecb0aaad7a3 - 1;
                  boolean local18_36_m47f73ecb0aaad7a3 = local12_12_m47f73ecb0aaad7a3
                     || local14_19_m47f73ecb0aaad7a3 && local9_3_m47f73ecb0aaad7a3 == 1 - local7_1_m47f73ecb0aaad7a3;
                  boolean local19_40_m47f73ecb0aaad7a3 = local13_15_m47f73ecb0aaad7a3
                     || local14_19_m47f73ecb0aaad7a3 && local9_3_m47f73ecb0aaad7a3 == local7_1_m47f73ecb0aaad7a3 - 1;
                  BlockState local20_41_m47f73ecb0aaad7a3 = arg5_m47f73ecb0aaad7a3.capProvider.getState(arg1_m47f73ecb0aaad7a3, arg2_m47f73ecb0aaad7a3);
                  if (local20_41_m47f73ecb0aaad7a3.hasProperty(HugeMushroomBlock.WEST)
                     && local20_41_m47f73ecb0aaad7a3.hasProperty(HugeMushroomBlock.EAST)
                     && local20_41_m47f73ecb0aaad7a3.hasProperty(HugeMushroomBlock.NORTH)
                     && local20_41_m47f73ecb0aaad7a3.hasProperty(HugeMushroomBlock.SOUTH)) {
                     local20_41_m47f73ecb0aaad7a3 = local20_41_m47f73ecb0aaad7a3.setValue(HugeMushroomBlock.WEST, local16_28_m47f73ecb0aaad7a3)
                        .setValue(HugeMushroomBlock.EAST, local17_32_m47f73ecb0aaad7a3)
                        .setValue(HugeMushroomBlock.NORTH, local18_36_m47f73ecb0aaad7a3)
                        .setValue(HugeMushroomBlock.SOUTH, local19_40_m47f73ecb0aaad7a3);
                  }

                  this.setBlock(arg0_m47f73ecb0aaad7a3, arg4_m47f73ecb0aaad7a3, local20_41_m47f73ecb0aaad7a3);
               }
            }
         }
      }
   }

   public HugeBrownMushroomFeature(Codec<HugeMushroomFeatureConfiguration> arg0_m5b65f2b19b2b2c65) {
      super(arg0_m5b65f2b19b2b2c65);
   }
}
