package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;

public class NetherForestVegetationFeature extends Feature<NetherForestVegetationConfig> {
   public NetherForestVegetationFeature(Codec<NetherForestVegetationConfig> arg0_mccee190305c877fb) {
      super(arg0_mccee190305c877fb);
   }

   @Override
   public boolean place(FeaturePlaceContext<NetherForestVegetationConfig> arg0_m3a62b30cce1ecfa7) {
      WorldGenLevel local2_1_m3a62b30cce1ecfa7 = arg0_m3a62b30cce1ecfa7.level();
      BlockPos local3_2_m3a62b30cce1ecfa7 = arg0_m3a62b30cce1ecfa7.origin();
      BlockState local4_3_m3a62b30cce1ecfa7 = local2_1_m3a62b30cce1ecfa7.getBlockState(local3_2_m3a62b30cce1ecfa7.below());
      NetherForestVegetationConfig local5_4_m3a62b30cce1ecfa7 = arg0_m3a62b30cce1ecfa7.config();
      RandomSource local6_5_m3a62b30cce1ecfa7 = arg0_m3a62b30cce1ecfa7.random();
      if (!local4_3_m3a62b30cce1ecfa7.is(BlockTags.NYLIUM)) {
         return false;
      }

      int local7_7_m3a62b30cce1ecfa7 = local3_2_m3a62b30cce1ecfa7.getY();
      if (local7_7_m3a62b30cce1ecfa7 >= local2_1_m3a62b30cce1ecfa7.getMinY() + 1 && local7_7_m3a62b30cce1ecfa7 + 1 <= local2_1_m3a62b30cce1ecfa7.getMaxY()) {
         int local8_8_m3a62b30cce1ecfa7 = 0;

         for (int local9_9_m3a62b30cce1ecfa7 = 0;
            local9_9_m3a62b30cce1ecfa7 < local5_4_m3a62b30cce1ecfa7.spreadWidth * local5_4_m3a62b30cce1ecfa7.spreadWidth;
            local9_9_m3a62b30cce1ecfa7++
         ) {
            BlockPos local10_10_m3a62b30cce1ecfa7 = local3_2_m3a62b30cce1ecfa7.offset(
               local6_5_m3a62b30cce1ecfa7.nextInt(local5_4_m3a62b30cce1ecfa7.spreadWidth)
                  - local6_5_m3a62b30cce1ecfa7.nextInt(local5_4_m3a62b30cce1ecfa7.spreadWidth),
               local6_5_m3a62b30cce1ecfa7.nextInt(local5_4_m3a62b30cce1ecfa7.spreadHeight)
                  - local6_5_m3a62b30cce1ecfa7.nextInt(local5_4_m3a62b30cce1ecfa7.spreadHeight),
               local6_5_m3a62b30cce1ecfa7.nextInt(local5_4_m3a62b30cce1ecfa7.spreadWidth)
                  - local6_5_m3a62b30cce1ecfa7.nextInt(local5_4_m3a62b30cce1ecfa7.spreadWidth)
            );
            BlockState local11_11_m3a62b30cce1ecfa7 = local5_4_m3a62b30cce1ecfa7.stateProvider
               .getState(local6_5_m3a62b30cce1ecfa7, local10_10_m3a62b30cce1ecfa7);
            if (local2_1_m3a62b30cce1ecfa7.isEmptyBlock(local10_10_m3a62b30cce1ecfa7)
               && local10_10_m3a62b30cce1ecfa7.getY() > local2_1_m3a62b30cce1ecfa7.getMinY()
               && local11_11_m3a62b30cce1ecfa7.canSurvive(local2_1_m3a62b30cce1ecfa7, local10_10_m3a62b30cce1ecfa7)) {
               local2_1_m3a62b30cce1ecfa7.setBlock(local10_10_m3a62b30cce1ecfa7, local11_11_m3a62b30cce1ecfa7, 2);
               local8_8_m3a62b30cce1ecfa7++;
            }
         }

         return local8_8_m3a62b30cce1ecfa7 > 0;
      } else {
         return false;
      }
   }
}
