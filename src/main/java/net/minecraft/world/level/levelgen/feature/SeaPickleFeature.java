package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;

public class SeaPickleFeature extends Feature<CountConfiguration> {
   public SeaPickleFeature(Codec<CountConfiguration> arg0_mf2d566d6dfa3376c) {
      super(arg0_mf2d566d6dfa3376c);
   }

   @Override
   public boolean place(FeaturePlaceContext<CountConfiguration> arg0_m50d2be5e93bde222) {
      int local2_1_m50d2be5e93bde222 = 0;
      RandomSource local3_2_m50d2be5e93bde222 = arg0_m50d2be5e93bde222.random();
      WorldGenLevel local4_3_m50d2be5e93bde222 = arg0_m50d2be5e93bde222.level();
      BlockPos local5_4_m50d2be5e93bde222 = arg0_m50d2be5e93bde222.origin();
      int local6_5_m50d2be5e93bde222 = arg0_m50d2be5e93bde222.config().count().sample(local3_2_m50d2be5e93bde222);

      for (int local7_6_m50d2be5e93bde222 = 0; local7_6_m50d2be5e93bde222 < local6_5_m50d2be5e93bde222; local7_6_m50d2be5e93bde222++) {
         int local8_7_m50d2be5e93bde222 = local3_2_m50d2be5e93bde222.nextInt(8) - local3_2_m50d2be5e93bde222.nextInt(8);
         int local9_8_m50d2be5e93bde222 = local3_2_m50d2be5e93bde222.nextInt(8) - local3_2_m50d2be5e93bde222.nextInt(8);
         int local10_9_m50d2be5e93bde222 = local4_3_m50d2be5e93bde222.getHeight(
            Heightmap.Types.OCEAN_FLOOR,
            local5_4_m50d2be5e93bde222.getX() + local8_7_m50d2be5e93bde222,
            local5_4_m50d2be5e93bde222.getZ() + local9_8_m50d2be5e93bde222
         );
         BlockPos local11_10_m50d2be5e93bde222 = new BlockPos(
            local5_4_m50d2be5e93bde222.getX() + local8_7_m50d2be5e93bde222,
            local10_9_m50d2be5e93bde222,
            local5_4_m50d2be5e93bde222.getZ() + local9_8_m50d2be5e93bde222
         );
         BlockState local12_11_m50d2be5e93bde222 = Blocks.SEA_PICKLE
            .defaultBlockState()
            .setValue(SeaPickleBlock.PICKLES, local3_2_m50d2be5e93bde222.nextInt(4) + 1);
         if (local4_3_m50d2be5e93bde222.getBlockState(local11_10_m50d2be5e93bde222).is(Blocks.WATER)
            && local12_11_m50d2be5e93bde222.canSurvive(local4_3_m50d2be5e93bde222, local11_10_m50d2be5e93bde222)) {
            local4_3_m50d2be5e93bde222.setBlock(local11_10_m50d2be5e93bde222, local12_11_m50d2be5e93bde222, 2);
            local2_1_m50d2be5e93bde222++;
         }
      }

      return local2_1_m50d2be5e93bde222 > 0;
   }
}
