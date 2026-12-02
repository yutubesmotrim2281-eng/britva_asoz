package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;

public class WaterloggedVegetationPatchFeature extends VegetationPatchFeature {
   @Override
   protected Set<BlockPos> placeGroundPatch(
      WorldGenLevel arg0_m59a6ee4c4819ae5c,
      VegetationPatchConfiguration arg1_m59a6ee4c4819ae5c,
      RandomSource arg2_m59a6ee4c4819ae5c,
      BlockPos arg3_m59a6ee4c4819ae5c,
      Predicate<BlockState> arg4_m59a6ee4c4819ae5c,
      int arg5_m59a6ee4c4819ae5c,
      int arg6_m59a6ee4c4819ae5c
   ) {
      Set<BlockPos> local8_1_m59a6ee4c4819ae5c = super.placeGroundPatch(
         arg0_m59a6ee4c4819ae5c,
         arg1_m59a6ee4c4819ae5c,
         arg2_m59a6ee4c4819ae5c,
         arg3_m59a6ee4c4819ae5c,
         arg4_m59a6ee4c4819ae5c,
         arg5_m59a6ee4c4819ae5c,
         arg6_m59a6ee4c4819ae5c
      );
      Set<BlockPos> local9_2_m59a6ee4c4819ae5c = new HashSet<>();
      BlockPos.MutableBlockPos local10_3_m59a6ee4c4819ae5c = new BlockPos.MutableBlockPos();

      for (BlockPos local12_5_m59a6ee4c4819ae5c : local8_1_m59a6ee4c4819ae5c) {
         if (!isExposed(arg0_m59a6ee4c4819ae5c, local8_1_m59a6ee4c4819ae5c, local12_5_m59a6ee4c4819ae5c, local10_3_m59a6ee4c4819ae5c)) {
            local9_2_m59a6ee4c4819ae5c.add(local12_5_m59a6ee4c4819ae5c);
         }
      }

      for (BlockPos local12_9_m59a6ee4c4819ae5c : local9_2_m59a6ee4c4819ae5c) {
         arg0_m59a6ee4c4819ae5c.setBlock(local12_9_m59a6ee4c4819ae5c, Blocks.WATER.defaultBlockState(), 2);
      }

      return local9_2_m59a6ee4c4819ae5c;
   }

   private static boolean isExposed(
      WorldGenLevel arg0_m1f50c7ed0c7ad0f8,
      Set<BlockPos> arg1_m1f50c7ed0c7ad0f8,
      BlockPos arg2_m1f50c7ed0c7ad0f8,
      BlockPos.MutableBlockPos arg3_m1f50c7ed0c7ad0f8
   ) {
      return isExposedDirection(arg0_m1f50c7ed0c7ad0f8, arg2_m1f50c7ed0c7ad0f8, arg3_m1f50c7ed0c7ad0f8, Direction.NORTH)
         || isExposedDirection(arg0_m1f50c7ed0c7ad0f8, arg2_m1f50c7ed0c7ad0f8, arg3_m1f50c7ed0c7ad0f8, Direction.EAST)
         || isExposedDirection(arg0_m1f50c7ed0c7ad0f8, arg2_m1f50c7ed0c7ad0f8, arg3_m1f50c7ed0c7ad0f8, Direction.SOUTH)
         || isExposedDirection(arg0_m1f50c7ed0c7ad0f8, arg2_m1f50c7ed0c7ad0f8, arg3_m1f50c7ed0c7ad0f8, Direction.WEST)
         || isExposedDirection(arg0_m1f50c7ed0c7ad0f8, arg2_m1f50c7ed0c7ad0f8, arg3_m1f50c7ed0c7ad0f8, Direction.DOWN);
   }

   @Override
   protected boolean placeVegetation(
      WorldGenLevel arg0_m92f1222ca4c0be34,
      VegetationPatchConfiguration arg1_m92f1222ca4c0be34,
      ChunkGenerator arg2_m92f1222ca4c0be34,
      RandomSource arg3_m92f1222ca4c0be34,
      BlockPos arg4_m92f1222ca4c0be34
   ) {
      if (super.placeVegetation(arg0_m92f1222ca4c0be34, arg1_m92f1222ca4c0be34, arg2_m92f1222ca4c0be34, arg3_m92f1222ca4c0be34, arg4_m92f1222ca4c0be34.below())
         )
       {
         BlockState local6_1_m92f1222ca4c0be34 = arg0_m92f1222ca4c0be34.getBlockState(arg4_m92f1222ca4c0be34);
         if (local6_1_m92f1222ca4c0be34.hasProperty(BlockStateProperties.WATERLOGGED) && !local6_1_m92f1222ca4c0be34.getValue(BlockStateProperties.WATERLOGGED)
            )
          {
            arg0_m92f1222ca4c0be34.setBlock(arg4_m92f1222ca4c0be34, local6_1_m92f1222ca4c0be34.setValue(BlockStateProperties.WATERLOGGED, true), 2);
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isExposedDirection(
      WorldGenLevel arg0_m95c76ff2443ff3c9, BlockPos arg1_m95c76ff2443ff3c9, BlockPos.MutableBlockPos arg2_m95c76ff2443ff3c9, Direction arg3_m95c76ff2443ff3c9
   ) {
      arg2_m95c76ff2443ff3c9.setWithOffset(arg1_m95c76ff2443ff3c9, arg3_m95c76ff2443ff3c9);
      return !arg0_m95c76ff2443ff3c9.getBlockState(arg2_m95c76ff2443ff3c9)
         .isFaceSturdy(arg0_m95c76ff2443ff3c9, arg2_m95c76ff2443ff3c9, arg3_m95c76ff2443ff3c9.getOpposite());
   }

   public WaterloggedVegetationPatchFeature(Codec<VegetationPatchConfiguration> arg0_m041e653d39661e13) {
      super(arg0_m041e653d39661e13);
   }
}
