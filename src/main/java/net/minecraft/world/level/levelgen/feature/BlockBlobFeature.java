package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

public class BlockBlobFeature extends Feature<BlockStateConfiguration> {
   public BlockBlobFeature(Codec<BlockStateConfiguration> arg0_m94a99f9fa0b9b58d) {
      super(arg0_m94a99f9fa0b9b58d);
   }

   @Override
   public boolean place(FeaturePlaceContext<BlockStateConfiguration> arg0_m409a2b1aa637681c) {
      BlockPos local2_1_m409a2b1aa637681c = arg0_m409a2b1aa637681c.origin();
      WorldGenLevel local3_2_m409a2b1aa637681c = arg0_m409a2b1aa637681c.level();
      RandomSource local4_3_m409a2b1aa637681c = arg0_m409a2b1aa637681c.random();
      BlockStateConfiguration local5_4_m409a2b1aa637681c = arg0_m409a2b1aa637681c.config();

      while (local2_1_m409a2b1aa637681c.getY() > local3_2_m409a2b1aa637681c.getMinY() + 3) {
         if (!local3_2_m409a2b1aa637681c.isEmptyBlock(local2_1_m409a2b1aa637681c.below())) {
            BlockState local6_5_m409a2b1aa637681c = local3_2_m409a2b1aa637681c.getBlockState(local2_1_m409a2b1aa637681c.below());
            if (isDirt(local6_5_m409a2b1aa637681c) || isStone(local6_5_m409a2b1aa637681c)) {
               break;
            }
         }

         local2_1_m409a2b1aa637681c = local2_1_m409a2b1aa637681c.below();
      }

      if (local2_1_m409a2b1aa637681c.getY() <= local3_2_m409a2b1aa637681c.getMinY() + 3) {
         return false;
      }

      for (int local6_9_m409a2b1aa637681c = 0; local6_9_m409a2b1aa637681c < 3; local6_9_m409a2b1aa637681c++) {
         int local7_10_m409a2b1aa637681c = local4_3_m409a2b1aa637681c.nextInt(2);
         int local8_11_m409a2b1aa637681c = local4_3_m409a2b1aa637681c.nextInt(2);
         int local9_12_m409a2b1aa637681c = local4_3_m409a2b1aa637681c.nextInt(2);
         float local10_13_m409a2b1aa637681c = (local7_10_m409a2b1aa637681c + local8_11_m409a2b1aa637681c + local9_12_m409a2b1aa637681c) * 0.333F + 0.5F;

         for (BlockPos local12_15_m409a2b1aa637681c : BlockPos.betweenClosed(
            local2_1_m409a2b1aa637681c.offset(-local7_10_m409a2b1aa637681c, -local8_11_m409a2b1aa637681c, -local9_12_m409a2b1aa637681c),
            local2_1_m409a2b1aa637681c.offset(local7_10_m409a2b1aa637681c, local8_11_m409a2b1aa637681c, local9_12_m409a2b1aa637681c)
         )) {
            if (local12_15_m409a2b1aa637681c.distSqr(local2_1_m409a2b1aa637681c) <= local10_13_m409a2b1aa637681c * local10_13_m409a2b1aa637681c) {
               local3_2_m409a2b1aa637681c.setBlock(local12_15_m409a2b1aa637681c, local5_4_m409a2b1aa637681c.state, 3);
            }
         }

         local2_1_m409a2b1aa637681c = local2_1_m409a2b1aa637681c.offset(
            -1 + local4_3_m409a2b1aa637681c.nextInt(2), -local4_3_m409a2b1aa637681c.nextInt(2), -1 + local4_3_m409a2b1aa637681c.nextInt(2)
         );
      }

      return true;
   }
}
