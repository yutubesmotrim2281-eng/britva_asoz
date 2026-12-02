package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;

public class SeagrassFeature extends Feature<ProbabilityFeatureConfiguration> {
   @Override
   public boolean place(FeaturePlaceContext<ProbabilityFeatureConfiguration> arg0_mae42eade2a4a6c50) {
      boolean local2_1_mae42eade2a4a6c50 = false;
      RandomSource local3_2_mae42eade2a4a6c50 = arg0_mae42eade2a4a6c50.random();
      WorldGenLevel local4_3_mae42eade2a4a6c50 = arg0_mae42eade2a4a6c50.level();
      BlockPos local5_4_mae42eade2a4a6c50 = arg0_mae42eade2a4a6c50.origin();
      ProbabilityFeatureConfiguration local6_5_mae42eade2a4a6c50 = arg0_mae42eade2a4a6c50.config();
      int local7_6_mae42eade2a4a6c50 = local3_2_mae42eade2a4a6c50.nextInt(8) - local3_2_mae42eade2a4a6c50.nextInt(8);
      int local8_7_mae42eade2a4a6c50 = local3_2_mae42eade2a4a6c50.nextInt(8) - local3_2_mae42eade2a4a6c50.nextInt(8);
      int local9_8_mae42eade2a4a6c50 = local4_3_mae42eade2a4a6c50.getHeight(
         Heightmap.Types.OCEAN_FLOOR,
         local5_4_mae42eade2a4a6c50.getX() + local7_6_mae42eade2a4a6c50,
         local5_4_mae42eade2a4a6c50.getZ() + local8_7_mae42eade2a4a6c50
      );
      BlockPos local10_9_mae42eade2a4a6c50 = new BlockPos(
         local5_4_mae42eade2a4a6c50.getX() + local7_6_mae42eade2a4a6c50,
         local9_8_mae42eade2a4a6c50,
         local5_4_mae42eade2a4a6c50.getZ() + local8_7_mae42eade2a4a6c50
      );
      if (local4_3_mae42eade2a4a6c50.getBlockState(local10_9_mae42eade2a4a6c50).is(Blocks.WATER)) {
         boolean local11_12_mae42eade2a4a6c50 = local3_2_mae42eade2a4a6c50.nextDouble() < local6_5_mae42eade2a4a6c50.probability;
         BlockState local12_15_mae42eade2a4a6c50 = local11_12_mae42eade2a4a6c50
            ? Blocks.TALL_SEAGRASS.defaultBlockState()
            : Blocks.SEAGRASS.defaultBlockState();
         if (local12_15_mae42eade2a4a6c50.canSurvive(local4_3_mae42eade2a4a6c50, local10_9_mae42eade2a4a6c50)) {
            if (local11_12_mae42eade2a4a6c50) {
               BlockState local13_16_mae42eade2a4a6c50 = local12_15_mae42eade2a4a6c50.setValue(TallSeagrassBlock.HALF, DoubleBlockHalf.UPPER);
               BlockPos local14_17_mae42eade2a4a6c50 = local10_9_mae42eade2a4a6c50.above();
               if (local4_3_mae42eade2a4a6c50.getBlockState(local14_17_mae42eade2a4a6c50).is(Blocks.WATER)) {
                  local4_3_mae42eade2a4a6c50.setBlock(local10_9_mae42eade2a4a6c50, local12_15_mae42eade2a4a6c50, 2);
                  local4_3_mae42eade2a4a6c50.setBlock(local14_17_mae42eade2a4a6c50, local13_16_mae42eade2a4a6c50, 2);
               }
            } else {
               local4_3_mae42eade2a4a6c50.setBlock(local10_9_mae42eade2a4a6c50, local12_15_mae42eade2a4a6c50, 2);
            }

            local2_1_mae42eade2a4a6c50 = true;
         }
      }

      return local2_1_mae42eade2a4a6c50;
   }

   public SeagrassFeature(Codec<ProbabilityFeatureConfiguration> arg0_m28361edd3b072ca6) {
      super(arg0_m28361edd3b072ca6);
   }
}
