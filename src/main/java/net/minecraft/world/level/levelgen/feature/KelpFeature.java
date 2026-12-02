package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class KelpFeature extends Feature<NoneFeatureConfiguration> {
   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_m50610a987cca5b24) {
      int local2_1_m50610a987cca5b24 = 0;
      WorldGenLevel local3_2_m50610a987cca5b24 = arg0_m50610a987cca5b24.level();
      BlockPos local4_3_m50610a987cca5b24 = arg0_m50610a987cca5b24.origin();
      RandomSource local5_4_m50610a987cca5b24 = arg0_m50610a987cca5b24.random();
      int local6_5_m50610a987cca5b24 = local3_2_m50610a987cca5b24.getHeight(
         Heightmap.Types.OCEAN_FLOOR, local4_3_m50610a987cca5b24.getX(), local4_3_m50610a987cca5b24.getZ()
      );
      BlockPos local7_6_m50610a987cca5b24 = new BlockPos(local4_3_m50610a987cca5b24.getX(), local6_5_m50610a987cca5b24, local4_3_m50610a987cca5b24.getZ());
      if (local3_2_m50610a987cca5b24.getBlockState(local7_6_m50610a987cca5b24).is(Blocks.WATER)) {
         BlockState local8_7_m50610a987cca5b24 = Blocks.KELP.defaultBlockState();
         BlockState local9_8_m50610a987cca5b24 = Blocks.KELP_PLANT.defaultBlockState();
         int local10_9_m50610a987cca5b24 = 1 + local5_4_m50610a987cca5b24.nextInt(10);

         for (int local11_10_m50610a987cca5b24 = 0; local11_10_m50610a987cca5b24 <= local10_9_m50610a987cca5b24; local11_10_m50610a987cca5b24++) {
            if (local3_2_m50610a987cca5b24.getBlockState(local7_6_m50610a987cca5b24).is(Blocks.WATER)
               && local3_2_m50610a987cca5b24.getBlockState(local7_6_m50610a987cca5b24.above()).is(Blocks.WATER)
               && local9_8_m50610a987cca5b24.canSurvive(local3_2_m50610a987cca5b24, local7_6_m50610a987cca5b24)) {
               if (local11_10_m50610a987cca5b24 == local10_9_m50610a987cca5b24) {
                  local3_2_m50610a987cca5b24.setBlock(
                     local7_6_m50610a987cca5b24, local8_7_m50610a987cca5b24.setValue(KelpBlock.AGE, local5_4_m50610a987cca5b24.nextInt(4) + 20), 2
                  );
                  local2_1_m50610a987cca5b24++;
               } else {
                  local3_2_m50610a987cca5b24.setBlock(local7_6_m50610a987cca5b24, local9_8_m50610a987cca5b24, 2);
               }
            } else if (local11_10_m50610a987cca5b24 > 0) {
               BlockPos local12_13_m50610a987cca5b24 = local7_6_m50610a987cca5b24.below();
               if (local8_7_m50610a987cca5b24.canSurvive(local3_2_m50610a987cca5b24, local12_13_m50610a987cca5b24)
                  && !local3_2_m50610a987cca5b24.getBlockState(local12_13_m50610a987cca5b24.below()).is(Blocks.KELP)) {
                  local3_2_m50610a987cca5b24.setBlock(
                     local12_13_m50610a987cca5b24, local8_7_m50610a987cca5b24.setValue(KelpBlock.AGE, local5_4_m50610a987cca5b24.nextInt(4) + 20), 2
                  );
                  local2_1_m50610a987cca5b24++;
               }
               break;
            }

            local7_6_m50610a987cca5b24 = local7_6_m50610a987cca5b24.above();
         }
      }

      return local2_1_m50610a987cca5b24 > 0;
   }

   public KelpFeature(Codec<NoneFeatureConfiguration> arg0_mf8de3daa9c3591d0) {
      super(arg0_mf8de3daa9c3591d0);
   }
}
