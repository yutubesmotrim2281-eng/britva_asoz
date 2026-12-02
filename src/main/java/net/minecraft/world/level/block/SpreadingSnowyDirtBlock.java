package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

public abstract class SpreadingSnowyDirtBlock extends SnowyDirtBlock {
   @Override
   protected abstract MapCodec<? extends SpreadingSnowyDirtBlock> codec();

   protected SpreadingSnowyDirtBlock(BlockBehaviour.Properties arg0_m8f3462986dc5ad25) {
      super(arg0_m8f3462986dc5ad25);
   }

   @Override
   protected void randomTick(
      BlockState arg0_m7d3fceb0f26eec52, ServerLevel arg1_m7d3fceb0f26eec52, BlockPos arg2_m7d3fceb0f26eec52, RandomSource arg3_m7d3fceb0f26eec52
   ) {
      if (!canBeGrass(arg0_m7d3fceb0f26eec52, arg1_m7d3fceb0f26eec52, arg2_m7d3fceb0f26eec52)) {
         arg1_m7d3fceb0f26eec52.setBlockAndUpdate(arg2_m7d3fceb0f26eec52, Blocks.DIRT.defaultBlockState());
      } else if (arg1_m7d3fceb0f26eec52.getMaxLocalRawBrightness(arg2_m7d3fceb0f26eec52.above()) >= 9) {
         BlockState local5_2_m7d3fceb0f26eec52 = this.defaultBlockState();

         for (int local6_3_m7d3fceb0f26eec52 = 0; local6_3_m7d3fceb0f26eec52 < 4; local6_3_m7d3fceb0f26eec52++) {
            BlockPos local7_4_m7d3fceb0f26eec52 = arg2_m7d3fceb0f26eec52.offset(
               arg3_m7d3fceb0f26eec52.nextInt(3) - 1, arg3_m7d3fceb0f26eec52.nextInt(5) - 3, arg3_m7d3fceb0f26eec52.nextInt(3) - 1
            );
            if (arg1_m7d3fceb0f26eec52.getBlockState(local7_4_m7d3fceb0f26eec52).is(Blocks.DIRT)
               && canPropagate(local5_2_m7d3fceb0f26eec52, arg1_m7d3fceb0f26eec52, local7_4_m7d3fceb0f26eec52)) {
               arg1_m7d3fceb0f26eec52.setBlockAndUpdate(
                  local7_4_m7d3fceb0f26eec52,
                  local5_2_m7d3fceb0f26eec52.setValue(SNOWY, isSnowySetting(arg1_m7d3fceb0f26eec52.getBlockState(local7_4_m7d3fceb0f26eec52.above())))
               );
            }
         }
      }
   }

   private static boolean canPropagate(BlockState arg0_mb7c93514c2e125e7, LevelReader arg1_mb7c93514c2e125e7, BlockPos arg2_mb7c93514c2e125e7) {
      BlockPos local3_1_mb7c93514c2e125e7 = arg2_mb7c93514c2e125e7.above();
      return canBeGrass(arg0_mb7c93514c2e125e7, arg1_mb7c93514c2e125e7, arg2_mb7c93514c2e125e7)
         && !arg1_mb7c93514c2e125e7.getFluidState(local3_1_mb7c93514c2e125e7).is(FluidTags.WATER);
   }

   private static boolean canBeGrass(BlockState arg0_m55365e77afc731b9, LevelReader arg1_m55365e77afc731b9, BlockPos arg2_m55365e77afc731b9) {
      BlockPos local3_1_m55365e77afc731b9 = arg2_m55365e77afc731b9.above();
      BlockState local4_2_m55365e77afc731b9 = arg1_m55365e77afc731b9.getBlockState(local3_1_m55365e77afc731b9);
      if (local4_2_m55365e77afc731b9.is(Blocks.SNOW) && local4_2_m55365e77afc731b9.getValue(SnowLayerBlock.LAYERS) == 1) {
         return true;
      }

      if (local4_2_m55365e77afc731b9.getFluidState().getAmount() == 8) {
         return false;
      }

      int local5_5_m55365e77afc731b9 = LightEngine.getLightBlockInto(
         arg0_m55365e77afc731b9, local4_2_m55365e77afc731b9, Direction.UP, local4_2_m55365e77afc731b9.getLightBlock()
      );
      return local5_5_m55365e77afc731b9 < 15;
   }
}
