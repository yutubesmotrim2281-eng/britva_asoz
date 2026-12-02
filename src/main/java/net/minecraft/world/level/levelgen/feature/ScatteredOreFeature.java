package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class ScatteredOreFeature extends Feature<OreConfiguration> {
   private static final int MAX_DIST_FROM_ORIGIN = 7;

   ScatteredOreFeature(Codec<OreConfiguration> arg0_m3175d91c08e1793b) {
      super(arg0_m3175d91c08e1793b);
   }

   private int getRandomPlacementInOneAxisRelativeToOrigin(RandomSource arg0_m494b1a1ed2f1b3a8, int arg1_m494b1a1ed2f1b3a8) {
      return Math.round((arg0_m494b1a1ed2f1b3a8.nextFloat() - arg0_m494b1a1ed2f1b3a8.nextFloat()) * arg1_m494b1a1ed2f1b3a8);
   }

   @Override
   public boolean place(FeaturePlaceContext<OreConfiguration> arg0_m0d4cc6388a9dcfb9) {
      WorldGenLevel local2_1_m0d4cc6388a9dcfb9 = arg0_m0d4cc6388a9dcfb9.level();
      RandomSource local3_2_m0d4cc6388a9dcfb9 = arg0_m0d4cc6388a9dcfb9.random();
      OreConfiguration local4_3_m0d4cc6388a9dcfb9 = arg0_m0d4cc6388a9dcfb9.config();
      BlockPos local5_4_m0d4cc6388a9dcfb9 = arg0_m0d4cc6388a9dcfb9.origin();
      int local6_5_m0d4cc6388a9dcfb9 = local3_2_m0d4cc6388a9dcfb9.nextInt(local4_3_m0d4cc6388a9dcfb9.size + 1);
      BlockPos.MutableBlockPos local7_6_m0d4cc6388a9dcfb9 = new BlockPos.MutableBlockPos();

      for (int local8_7_m0d4cc6388a9dcfb9 = 0; local8_7_m0d4cc6388a9dcfb9 < local6_5_m0d4cc6388a9dcfb9; local8_7_m0d4cc6388a9dcfb9++) {
         this.offsetTargetPos(local7_6_m0d4cc6388a9dcfb9, local3_2_m0d4cc6388a9dcfb9, local5_4_m0d4cc6388a9dcfb9, Math.min(local8_7_m0d4cc6388a9dcfb9, 7));
         BlockState local9_8_m0d4cc6388a9dcfb9 = local2_1_m0d4cc6388a9dcfb9.getBlockState(local7_6_m0d4cc6388a9dcfb9);

         for (OreConfiguration.TargetBlockState local11_10_m0d4cc6388a9dcfb9 : local4_3_m0d4cc6388a9dcfb9.targetStates) {
            if (OreFeature.canPlaceOre(
               local9_8_m0d4cc6388a9dcfb9,
               local2_1_m0d4cc6388a9dcfb9::getBlockState,
               local3_2_m0d4cc6388a9dcfb9,
               local4_3_m0d4cc6388a9dcfb9,
               local11_10_m0d4cc6388a9dcfb9,
               local7_6_m0d4cc6388a9dcfb9
            )) {
               local2_1_m0d4cc6388a9dcfb9.setBlock(local7_6_m0d4cc6388a9dcfb9, local11_10_m0d4cc6388a9dcfb9.state, 2);
               break;
            }
         }
      }

      return true;
   }

   private void offsetTargetPos(
      BlockPos.MutableBlockPos arg0_md6d660459b99ae61, RandomSource arg1_md6d660459b99ae61, BlockPos arg2_md6d660459b99ae61, int arg3_md6d660459b99ae61
   ) {
      int local5_1_md6d660459b99ae61 = this.getRandomPlacementInOneAxisRelativeToOrigin(arg1_md6d660459b99ae61, arg3_md6d660459b99ae61);
      int local6_2_md6d660459b99ae61 = this.getRandomPlacementInOneAxisRelativeToOrigin(arg1_md6d660459b99ae61, arg3_md6d660459b99ae61);
      int local7_3_md6d660459b99ae61 = this.getRandomPlacementInOneAxisRelativeToOrigin(arg1_md6d660459b99ae61, arg3_md6d660459b99ae61);
      arg0_md6d660459b99ae61.setWithOffset(arg2_md6d660459b99ae61, local5_1_md6d660459b99ae61, local6_2_md6d660459b99ae61, local7_3_md6d660459b99ae61);
   }
}
