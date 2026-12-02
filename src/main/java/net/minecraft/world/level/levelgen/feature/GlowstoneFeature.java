package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class GlowstoneFeature extends Feature<NoneFeatureConfiguration> {
   public GlowstoneFeature(Codec<NoneFeatureConfiguration> arg0_m819ccc40017c0698) {
      super(arg0_m819ccc40017c0698);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_m2f2939e2e5676dd6) {
      WorldGenLevel local2_1_m2f2939e2e5676dd6 = arg0_m2f2939e2e5676dd6.level();
      BlockPos local3_2_m2f2939e2e5676dd6 = arg0_m2f2939e2e5676dd6.origin();
      RandomSource local4_3_m2f2939e2e5676dd6 = arg0_m2f2939e2e5676dd6.random();
      if (!local2_1_m2f2939e2e5676dd6.isEmptyBlock(local3_2_m2f2939e2e5676dd6)) {
         return false;
      }

      BlockState local5_5_m2f2939e2e5676dd6 = local2_1_m2f2939e2e5676dd6.getBlockState(local3_2_m2f2939e2e5676dd6.above());
      if (!local5_5_m2f2939e2e5676dd6.is(Blocks.NETHERRACK)
         && !local5_5_m2f2939e2e5676dd6.is(Blocks.BASALT)
         && !local5_5_m2f2939e2e5676dd6.is(Blocks.BLACKSTONE)) {
         return false;
      }

      local2_1_m2f2939e2e5676dd6.setBlock(local3_2_m2f2939e2e5676dd6, Blocks.GLOWSTONE.defaultBlockState(), 2);

      for (int local6_7_m2f2939e2e5676dd6 = 0; local6_7_m2f2939e2e5676dd6 < 1500; local6_7_m2f2939e2e5676dd6++) {
         BlockPos local7_8_m2f2939e2e5676dd6 = local3_2_m2f2939e2e5676dd6.offset(
            local4_3_m2f2939e2e5676dd6.nextInt(8) - local4_3_m2f2939e2e5676dd6.nextInt(8),
            -local4_3_m2f2939e2e5676dd6.nextInt(12),
            local4_3_m2f2939e2e5676dd6.nextInt(8) - local4_3_m2f2939e2e5676dd6.nextInt(8)
         );
         if (local2_1_m2f2939e2e5676dd6.getBlockState(local7_8_m2f2939e2e5676dd6).isAir()) {
            int local8_9_m2f2939e2e5676dd6 = 0;

            for (Direction local12_11_m2f2939e2e5676dd6 : Direction.values()) {
               if (local2_1_m2f2939e2e5676dd6.getBlockState(local7_8_m2f2939e2e5676dd6.relative(local12_11_m2f2939e2e5676dd6)).is(Blocks.GLOWSTONE)) {
                  local8_9_m2f2939e2e5676dd6++;
               }

               if (local8_9_m2f2939e2e5676dd6 > 1) {
                  break;
               }
            }

            if (local8_9_m2f2939e2e5676dd6 == 1) {
               local2_1_m2f2939e2e5676dd6.setBlock(local7_8_m2f2939e2e5676dd6, Blocks.GLOWSTONE.defaultBlockState(), 2);
            }
         }
      }

      return true;
   }
}
