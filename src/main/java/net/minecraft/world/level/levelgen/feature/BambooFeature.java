package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;

public class BambooFeature extends Feature<ProbabilityFeatureConfiguration> {
   private static final BlockState BAMBOO_TRUNK = Blocks.BAMBOO
      .defaultBlockState()
      .setValue(BambooStalkBlock.AGE, 1)
      .setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE)
      .setValue(BambooStalkBlock.STAGE, 0);
   private static final BlockState BAMBOO_FINAL_LARGE = BAMBOO_TRUNK.setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE).setValue(BambooStalkBlock.STAGE, 1);
   private static final BlockState BAMBOO_TOP_LARGE = BAMBOO_TRUNK.setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE);
   private static final BlockState BAMBOO_TOP_SMALL = BAMBOO_TRUNK.setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL);

   public BambooFeature(Codec<ProbabilityFeatureConfiguration> arg0_mbceca2d4b8cb7c6b) {
      super(arg0_mbceca2d4b8cb7c6b);
   }

   @Override
   public boolean place(FeaturePlaceContext<ProbabilityFeatureConfiguration> arg0_m7e1946ce6083962c) {
      int local2_1_m7e1946ce6083962c = 0;
      BlockPos local3_2_m7e1946ce6083962c = arg0_m7e1946ce6083962c.origin();
      WorldGenLevel local4_3_m7e1946ce6083962c = arg0_m7e1946ce6083962c.level();
      RandomSource local5_4_m7e1946ce6083962c = arg0_m7e1946ce6083962c.random();
      ProbabilityFeatureConfiguration local6_5_m7e1946ce6083962c = arg0_m7e1946ce6083962c.config();
      BlockPos.MutableBlockPos local7_6_m7e1946ce6083962c = local3_2_m7e1946ce6083962c.mutable();
      BlockPos.MutableBlockPos local8_7_m7e1946ce6083962c = local3_2_m7e1946ce6083962c.mutable();
      if (local4_3_m7e1946ce6083962c.isEmptyBlock(local7_6_m7e1946ce6083962c)) {
         if (Blocks.BAMBOO.defaultBlockState().canSurvive(local4_3_m7e1946ce6083962c, local7_6_m7e1946ce6083962c)) {
            int local9_8_m7e1946ce6083962c = local5_4_m7e1946ce6083962c.nextInt(12) + 5;
            if (local5_4_m7e1946ce6083962c.nextFloat() < local6_5_m7e1946ce6083962c.probability) {
               int local10_9_m7e1946ce6083962c = local5_4_m7e1946ce6083962c.nextInt(4) + 1;

               for (int local11_10_m7e1946ce6083962c = local3_2_m7e1946ce6083962c.getX() - local10_9_m7e1946ce6083962c;
                  local11_10_m7e1946ce6083962c <= local3_2_m7e1946ce6083962c.getX() + local10_9_m7e1946ce6083962c;
                  local11_10_m7e1946ce6083962c++
               ) {
                  for (int local12_11_m7e1946ce6083962c = local3_2_m7e1946ce6083962c.getZ() - local10_9_m7e1946ce6083962c;
                     local12_11_m7e1946ce6083962c <= local3_2_m7e1946ce6083962c.getZ() + local10_9_m7e1946ce6083962c;
                     local12_11_m7e1946ce6083962c++
                  ) {
                     int local13_12_m7e1946ce6083962c = local11_10_m7e1946ce6083962c - local3_2_m7e1946ce6083962c.getX();
                     int local14_13_m7e1946ce6083962c = local12_11_m7e1946ce6083962c - local3_2_m7e1946ce6083962c.getZ();
                     if (local13_12_m7e1946ce6083962c * local13_12_m7e1946ce6083962c + local14_13_m7e1946ce6083962c * local14_13_m7e1946ce6083962c
                        <= local10_9_m7e1946ce6083962c * local10_9_m7e1946ce6083962c) {
                        local8_7_m7e1946ce6083962c.set(
                           local11_10_m7e1946ce6083962c,
                           local4_3_m7e1946ce6083962c.getHeight(Heightmap.Types.WORLD_SURFACE, local11_10_m7e1946ce6083962c, local12_11_m7e1946ce6083962c) - 1,
                           local12_11_m7e1946ce6083962c
                        );
                        if (isDirt(local4_3_m7e1946ce6083962c.getBlockState(local8_7_m7e1946ce6083962c))) {
                           local4_3_m7e1946ce6083962c.setBlock(local8_7_m7e1946ce6083962c, Blocks.PODZOL.defaultBlockState(), 2);
                        }
                     }
                  }
               }
            }

            for (int local10_17_m7e1946ce6083962c = 0;
               local10_17_m7e1946ce6083962c < local9_8_m7e1946ce6083962c && local4_3_m7e1946ce6083962c.isEmptyBlock(local7_6_m7e1946ce6083962c);
               local10_17_m7e1946ce6083962c++
            ) {
               local4_3_m7e1946ce6083962c.setBlock(local7_6_m7e1946ce6083962c, BAMBOO_TRUNK, 2);
               local7_6_m7e1946ce6083962c.move(Direction.UP, 1);
            }

            if (local7_6_m7e1946ce6083962c.getY() - local3_2_m7e1946ce6083962c.getY() >= 3) {
               local4_3_m7e1946ce6083962c.setBlock(local7_6_m7e1946ce6083962c, BAMBOO_FINAL_LARGE, 2);
               local4_3_m7e1946ce6083962c.setBlock(local7_6_m7e1946ce6083962c.move(Direction.DOWN, 1), BAMBOO_TOP_LARGE, 2);
               local4_3_m7e1946ce6083962c.setBlock(local7_6_m7e1946ce6083962c.move(Direction.DOWN, 1), BAMBOO_TOP_SMALL, 2);
            }
         }

         local2_1_m7e1946ce6083962c++;
      }

      return local2_1_m7e1946ce6083962c > 0;
   }
}
