package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class IceSpikeFeature extends Feature<NoneFeatureConfiguration> {
   public IceSpikeFeature(Codec<NoneFeatureConfiguration> arg0_m5c03aa85ee3f27ea) {
      super(arg0_m5c03aa85ee3f27ea);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mb4f595cf7002b7be) {
      BlockPos local2_1_mb4f595cf7002b7be = arg0_mb4f595cf7002b7be.origin();
      RandomSource local3_2_mb4f595cf7002b7be = arg0_mb4f595cf7002b7be.random();
      WorldGenLevel local4_3_mb4f595cf7002b7be = arg0_mb4f595cf7002b7be.level();

      while (
         local4_3_mb4f595cf7002b7be.isEmptyBlock(local2_1_mb4f595cf7002b7be) && local2_1_mb4f595cf7002b7be.getY() > local4_3_mb4f595cf7002b7be.getMinY() + 2
      ) {
         local2_1_mb4f595cf7002b7be = local2_1_mb4f595cf7002b7be.below();
      }

      if (!local4_3_mb4f595cf7002b7be.getBlockState(local2_1_mb4f595cf7002b7be).is(Blocks.SNOW_BLOCK)) {
         return false;
      }

      local2_1_mb4f595cf7002b7be = local2_1_mb4f595cf7002b7be.above(local3_2_mb4f595cf7002b7be.nextInt(4));
      int local5_6_mb4f595cf7002b7be = local3_2_mb4f595cf7002b7be.nextInt(4) + 7;
      int local6_7_mb4f595cf7002b7be = local5_6_mb4f595cf7002b7be / 4 + local3_2_mb4f595cf7002b7be.nextInt(2);
      if (local6_7_mb4f595cf7002b7be > 1 && local3_2_mb4f595cf7002b7be.nextInt(60) == 0) {
         local2_1_mb4f595cf7002b7be = local2_1_mb4f595cf7002b7be.above(10 + local3_2_mb4f595cf7002b7be.nextInt(30));
      }

      for (int local7_9_mb4f595cf7002b7be = 0; local7_9_mb4f595cf7002b7be < local5_6_mb4f595cf7002b7be; local7_9_mb4f595cf7002b7be++) {
         float local8_10_mb4f595cf7002b7be = (1.0F - (float)local7_9_mb4f595cf7002b7be / local5_6_mb4f595cf7002b7be) * local6_7_mb4f595cf7002b7be;
         int local9_11_mb4f595cf7002b7be = Mth.ceil(local8_10_mb4f595cf7002b7be);

         for (int local10_12_mb4f595cf7002b7be = -local9_11_mb4f595cf7002b7be;
            local10_12_mb4f595cf7002b7be <= local9_11_mb4f595cf7002b7be;
            local10_12_mb4f595cf7002b7be++
         ) {
            float local11_13_mb4f595cf7002b7be = Mth.abs(local10_12_mb4f595cf7002b7be) - 0.25F;

            for (int local12_14_mb4f595cf7002b7be = -local9_11_mb4f595cf7002b7be;
               local12_14_mb4f595cf7002b7be <= local9_11_mb4f595cf7002b7be;
               local12_14_mb4f595cf7002b7be++
            ) {
               float local13_15_mb4f595cf7002b7be = Mth.abs(local12_14_mb4f595cf7002b7be) - 0.25F;
               if ((
                     local10_12_mb4f595cf7002b7be == 0 && local12_14_mb4f595cf7002b7be == 0
                        || !(
                           local11_13_mb4f595cf7002b7be * local11_13_mb4f595cf7002b7be + local13_15_mb4f595cf7002b7be * local13_15_mb4f595cf7002b7be
                              > local8_10_mb4f595cf7002b7be * local8_10_mb4f595cf7002b7be
                        )
                  )
                  && (
                     local10_12_mb4f595cf7002b7be != -local9_11_mb4f595cf7002b7be
                           && local10_12_mb4f595cf7002b7be != local9_11_mb4f595cf7002b7be
                           && local12_14_mb4f595cf7002b7be != -local9_11_mb4f595cf7002b7be
                           && local12_14_mb4f595cf7002b7be != local9_11_mb4f595cf7002b7be
                        || !(local3_2_mb4f595cf7002b7be.nextFloat() > 0.75F)
                  )) {
                  BlockState local14_20_mb4f595cf7002b7be = local4_3_mb4f595cf7002b7be.getBlockState(
                     local2_1_mb4f595cf7002b7be.offset(local10_12_mb4f595cf7002b7be, local7_9_mb4f595cf7002b7be, local12_14_mb4f595cf7002b7be)
                  );
                  if (local14_20_mb4f595cf7002b7be.isAir()
                     || isDirt(local14_20_mb4f595cf7002b7be)
                     || local14_20_mb4f595cf7002b7be.is(Blocks.SNOW_BLOCK)
                     || local14_20_mb4f595cf7002b7be.is(Blocks.ICE)) {
                     this.setBlock(
                        local4_3_mb4f595cf7002b7be,
                        local2_1_mb4f595cf7002b7be.offset(local10_12_mb4f595cf7002b7be, local7_9_mb4f595cf7002b7be, local12_14_mb4f595cf7002b7be),
                        Blocks.PACKED_ICE.defaultBlockState()
                     );
                  }

                  if (local7_9_mb4f595cf7002b7be != 0 && local9_11_mb4f595cf7002b7be > 1) {
                     local14_20_mb4f595cf7002b7be = local4_3_mb4f595cf7002b7be.getBlockState(
                        local2_1_mb4f595cf7002b7be.offset(local10_12_mb4f595cf7002b7be, -local7_9_mb4f595cf7002b7be, local12_14_mb4f595cf7002b7be)
                     );
                     if (local14_20_mb4f595cf7002b7be.isAir()
                        || isDirt(local14_20_mb4f595cf7002b7be)
                        || local14_20_mb4f595cf7002b7be.is(Blocks.SNOW_BLOCK)
                        || local14_20_mb4f595cf7002b7be.is(Blocks.ICE)) {
                        this.setBlock(
                           local4_3_mb4f595cf7002b7be,
                           local2_1_mb4f595cf7002b7be.offset(local10_12_mb4f595cf7002b7be, -local7_9_mb4f595cf7002b7be, local12_14_mb4f595cf7002b7be),
                           Blocks.PACKED_ICE.defaultBlockState()
                        );
                     }
                  }
               }
            }
         }
      }

      int local7_28_mb4f595cf7002b7be = local6_7_mb4f595cf7002b7be - 1;
      if (local7_28_mb4f595cf7002b7be < 0) {
         local7_28_mb4f595cf7002b7be = 0;
      } else if (local7_28_mb4f595cf7002b7be > 1) {
         local7_28_mb4f595cf7002b7be = 1;
      }

      for (int local8_31_mb4f595cf7002b7be = -local7_28_mb4f595cf7002b7be;
         local8_31_mb4f595cf7002b7be <= local7_28_mb4f595cf7002b7be;
         local8_31_mb4f595cf7002b7be++
      ) {
         for (int local9_32_mb4f595cf7002b7be = -local7_28_mb4f595cf7002b7be;
            local9_32_mb4f595cf7002b7be <= local7_28_mb4f595cf7002b7be;
            local9_32_mb4f595cf7002b7be++
         ) {
            BlockPos local10_33_mb4f595cf7002b7be = local2_1_mb4f595cf7002b7be.offset(local8_31_mb4f595cf7002b7be, -1, local9_32_mb4f595cf7002b7be);
            int local11_34_mb4f595cf7002b7be = 50;
            if (Math.abs(local8_31_mb4f595cf7002b7be) == 1 && Math.abs(local9_32_mb4f595cf7002b7be) == 1) {
               local11_34_mb4f595cf7002b7be = local3_2_mb4f595cf7002b7be.nextInt(5);
            }

            while (local10_33_mb4f595cf7002b7be.getY() > 50) {
               BlockState local12_36_mb4f595cf7002b7be = local4_3_mb4f595cf7002b7be.getBlockState(local10_33_mb4f595cf7002b7be);
               if (!local12_36_mb4f595cf7002b7be.isAir()
                  && !isDirt(local12_36_mb4f595cf7002b7be)
                  && !local12_36_mb4f595cf7002b7be.is(Blocks.SNOW_BLOCK)
                  && !local12_36_mb4f595cf7002b7be.is(Blocks.ICE)
                  && !local12_36_mb4f595cf7002b7be.is(Blocks.PACKED_ICE)) {
                  break;
               }

               this.setBlock(local4_3_mb4f595cf7002b7be, local10_33_mb4f595cf7002b7be, Blocks.PACKED_ICE.defaultBlockState());
               local10_33_mb4f595cf7002b7be = local10_33_mb4f595cf7002b7be.below();
               if (--local11_34_mb4f595cf7002b7be <= 0) {
                  local10_33_mb4f595cf7002b7be = local10_33_mb4f595cf7002b7be.below(local3_2_mb4f595cf7002b7be.nextInt(5) + 1);
                  local11_34_mb4f595cf7002b7be = local3_2_mb4f595cf7002b7be.nextInt(5);
               }
            }
         }
      }

      return true;
   }
}
