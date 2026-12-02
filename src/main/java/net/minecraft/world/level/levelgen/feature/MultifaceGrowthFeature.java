package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.MultifaceGrowthConfiguration;

public class MultifaceGrowthFeature extends Feature<MultifaceGrowthConfiguration> {
   public MultifaceGrowthFeature(Codec<MultifaceGrowthConfiguration> arg0_m1dc304d8a3dc8f89) {
      super(arg0_m1dc304d8a3dc8f89);
   }

   @Override
   public boolean place(FeaturePlaceContext<MultifaceGrowthConfiguration> arg0_m78a701a9a00a6a0c) {
      WorldGenLevel local2_1_m78a701a9a00a6a0c = arg0_m78a701a9a00a6a0c.level();
      BlockPos local3_2_m78a701a9a00a6a0c = arg0_m78a701a9a00a6a0c.origin();
      RandomSource local4_3_m78a701a9a00a6a0c = arg0_m78a701a9a00a6a0c.random();
      MultifaceGrowthConfiguration local5_4_m78a701a9a00a6a0c = arg0_m78a701a9a00a6a0c.config();
      if (!isAirOrWater(local2_1_m78a701a9a00a6a0c.getBlockState(local3_2_m78a701a9a00a6a0c))) {
         return false;
      }

      List<Direction> local6_6_m78a701a9a00a6a0c = local5_4_m78a701a9a00a6a0c.getShuffledDirections(local4_3_m78a701a9a00a6a0c);
      if (placeGrowthIfPossible(
         local2_1_m78a701a9a00a6a0c,
         local3_2_m78a701a9a00a6a0c,
         local2_1_m78a701a9a00a6a0c.getBlockState(local3_2_m78a701a9a00a6a0c),
         local5_4_m78a701a9a00a6a0c,
         local4_3_m78a701a9a00a6a0c,
         local6_6_m78a701a9a00a6a0c
      )) {
         return true;
      }

      BlockPos.MutableBlockPos local7_8_m78a701a9a00a6a0c = local3_2_m78a701a9a00a6a0c.mutable();

      for (Direction local9_10_m78a701a9a00a6a0c : local6_6_m78a701a9a00a6a0c) {
         local7_8_m78a701a9a00a6a0c.set(local3_2_m78a701a9a00a6a0c);
         List<Direction> local10_11_m78a701a9a00a6a0c = local5_4_m78a701a9a00a6a0c.getShuffledDirectionsExcept(
            local4_3_m78a701a9a00a6a0c, local9_10_m78a701a9a00a6a0c.getOpposite()
         );

         for (int local11_12_m78a701a9a00a6a0c = 0; local11_12_m78a701a9a00a6a0c < local5_4_m78a701a9a00a6a0c.searchRange; local11_12_m78a701a9a00a6a0c++) {
            local7_8_m78a701a9a00a6a0c.setWithOffset(local3_2_m78a701a9a00a6a0c, local9_10_m78a701a9a00a6a0c);
            BlockState local12_13_m78a701a9a00a6a0c = local2_1_m78a701a9a00a6a0c.getBlockState(local7_8_m78a701a9a00a6a0c);
            if (!isAirOrWater(local12_13_m78a701a9a00a6a0c) && !local12_13_m78a701a9a00a6a0c.is(local5_4_m78a701a9a00a6a0c.placeBlock)) {
               break;
            }

            if (placeGrowthIfPossible(
               local2_1_m78a701a9a00a6a0c,
               local7_8_m78a701a9a00a6a0c,
               local12_13_m78a701a9a00a6a0c,
               local5_4_m78a701a9a00a6a0c,
               local4_3_m78a701a9a00a6a0c,
               local10_11_m78a701a9a00a6a0c
            )) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean placeGrowthIfPossible(
      WorldGenLevel arg0_mbd4641163f78b664,
      BlockPos arg1_mbd4641163f78b664,
      BlockState arg2_mbd4641163f78b664,
      MultifaceGrowthConfiguration arg3_mbd4641163f78b664,
      RandomSource arg4_mbd4641163f78b664,
      List<Direction> arg5_mbd4641163f78b664
   ) {
      BlockPos.MutableBlockPos local6_1_mbd4641163f78b664 = arg1_mbd4641163f78b664.mutable();

      for (Direction local8_3_mbd4641163f78b664 : arg5_mbd4641163f78b664) {
         BlockState local9_4_mbd4641163f78b664 = arg0_mbd4641163f78b664.getBlockState(
            local6_1_mbd4641163f78b664.setWithOffset(arg1_mbd4641163f78b664, local8_3_mbd4641163f78b664)
         );
         if (local9_4_mbd4641163f78b664.is(arg3_mbd4641163f78b664.canBePlacedOn)) {
            BlockState local10_5_mbd4641163f78b664 = arg3_mbd4641163f78b664.placeBlock
               .getStateForPlacement(arg2_mbd4641163f78b664, arg0_mbd4641163f78b664, arg1_mbd4641163f78b664, local8_3_mbd4641163f78b664);
            if (local10_5_mbd4641163f78b664 == null) {
               return false;
            }

            arg0_mbd4641163f78b664.setBlock(arg1_mbd4641163f78b664, local10_5_mbd4641163f78b664, 3);
            arg0_mbd4641163f78b664.getChunk(arg1_mbd4641163f78b664).markPosForPostprocessing(arg1_mbd4641163f78b664);
            if (arg4_mbd4641163f78b664.nextFloat() < arg3_mbd4641163f78b664.chanceOfSpreading) {
               arg3_mbd4641163f78b664.placeBlock
                  .getSpreader()
                  .spreadFromFaceTowardRandomDirection(
                     local10_5_mbd4641163f78b664, arg0_mbd4641163f78b664, arg1_mbd4641163f78b664, local8_3_mbd4641163f78b664, arg4_mbd4641163f78b664, true
                  );
            }

            return true;
         }
      }

      return false;
   }

   private static boolean isAirOrWater(BlockState arg0_m4a1b15401cc12274) {
      return arg0_m4a1b15401cc12274.isAir() || arg0_m4a1b15401cc12274.is(Blocks.WATER);
   }
}
