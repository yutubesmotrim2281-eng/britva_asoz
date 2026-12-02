package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;

public class BlockPileFeature extends Feature<BlockPileConfiguration> {
   private boolean mayPlaceOn(LevelAccessor arg0_m78a87ffd4a692050, BlockPos arg1_m78a87ffd4a692050, RandomSource arg2_m78a87ffd4a692050) {
      BlockPos local4_1_m78a87ffd4a692050 = arg1_m78a87ffd4a692050.below();
      BlockState local5_2_m78a87ffd4a692050 = arg0_m78a87ffd4a692050.getBlockState(local4_1_m78a87ffd4a692050);
      return local5_2_m78a87ffd4a692050.is(Blocks.DIRT_PATH)
         ? arg2_m78a87ffd4a692050.nextBoolean()
         : local5_2_m78a87ffd4a692050.isFaceSturdy(arg0_m78a87ffd4a692050, local4_1_m78a87ffd4a692050, Direction.UP);
   }

   @Override
   public boolean place(FeaturePlaceContext<BlockPileConfiguration> arg0_m6ff1f92647565fe2) {
      BlockPos local2_1_m6ff1f92647565fe2 = arg0_m6ff1f92647565fe2.origin();
      WorldGenLevel local3_2_m6ff1f92647565fe2 = arg0_m6ff1f92647565fe2.level();
      RandomSource local4_3_m6ff1f92647565fe2 = arg0_m6ff1f92647565fe2.random();
      BlockPileConfiguration local5_4_m6ff1f92647565fe2 = arg0_m6ff1f92647565fe2.config();
      if (local2_1_m6ff1f92647565fe2.getY() < local3_2_m6ff1f92647565fe2.getMinY() + 5) {
         return false;
      }

      int local6_6_m6ff1f92647565fe2 = 2 + local4_3_m6ff1f92647565fe2.nextInt(2);
      int local7_7_m6ff1f92647565fe2 = 2 + local4_3_m6ff1f92647565fe2.nextInt(2);

      for (BlockPos local9_9_m6ff1f92647565fe2 : BlockPos.betweenClosed(
         local2_1_m6ff1f92647565fe2.offset(-local6_6_m6ff1f92647565fe2, 0, -local7_7_m6ff1f92647565fe2),
         local2_1_m6ff1f92647565fe2.offset(local6_6_m6ff1f92647565fe2, 1, local7_7_m6ff1f92647565fe2)
      )) {
         int local10_10_m6ff1f92647565fe2 = local2_1_m6ff1f92647565fe2.getX() - local9_9_m6ff1f92647565fe2.getX();
         int local11_11_m6ff1f92647565fe2 = local2_1_m6ff1f92647565fe2.getZ() - local9_9_m6ff1f92647565fe2.getZ();
         if (local10_10_m6ff1f92647565fe2 * local10_10_m6ff1f92647565fe2 + local11_11_m6ff1f92647565fe2 * local11_11_m6ff1f92647565fe2
            <= local4_3_m6ff1f92647565fe2.nextFloat() * 10.0F - local4_3_m6ff1f92647565fe2.nextFloat() * 6.0F) {
            this.tryPlaceBlock(local3_2_m6ff1f92647565fe2, local9_9_m6ff1f92647565fe2, local4_3_m6ff1f92647565fe2, local5_4_m6ff1f92647565fe2);
         } else if (local4_3_m6ff1f92647565fe2.nextFloat() < 0.031) {
            this.tryPlaceBlock(local3_2_m6ff1f92647565fe2, local9_9_m6ff1f92647565fe2, local4_3_m6ff1f92647565fe2, local5_4_m6ff1f92647565fe2);
         }
      }

      return true;
   }

   private void tryPlaceBlock(
      LevelAccessor arg0_m3b74fc550c1e47b3, BlockPos arg1_m3b74fc550c1e47b3, RandomSource arg2_m3b74fc550c1e47b3, BlockPileConfiguration arg3_m3b74fc550c1e47b3
   ) {
      if (arg0_m3b74fc550c1e47b3.isEmptyBlock(arg1_m3b74fc550c1e47b3)
         && this.mayPlaceOn(arg0_m3b74fc550c1e47b3, arg1_m3b74fc550c1e47b3, arg2_m3b74fc550c1e47b3)) {
         arg0_m3b74fc550c1e47b3.setBlock(
            arg1_m3b74fc550c1e47b3, arg3_m3b74fc550c1e47b3.stateProvider.getState(arg2_m3b74fc550c1e47b3, arg1_m3b74fc550c1e47b3), 4
         );
      }
   }

   public BlockPileFeature(Codec<BlockPileConfiguration> arg0_m44100ffc38625ff4) {
      super(arg0_m44100ffc38625ff4);
   }
}
