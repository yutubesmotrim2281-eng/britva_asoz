package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TwistingVinesConfig;

public class TwistingVinesFeature extends Feature<TwistingVinesConfig> {
   public static void placeWeepingVinesColumn(
      LevelAccessor arg0_m3e069e386228de94,
      RandomSource arg1_m3e069e386228de94,
      BlockPos.MutableBlockPos arg2_m3e069e386228de94,
      int arg3_m3e069e386228de94,
      int arg4_m3e069e386228de94,
      int arg5_m3e069e386228de94
   ) {
      for (int local6_1_m3e069e386228de94 = 1; local6_1_m3e069e386228de94 <= arg3_m3e069e386228de94; local6_1_m3e069e386228de94++) {
         if (arg0_m3e069e386228de94.isEmptyBlock(arg2_m3e069e386228de94)) {
            if (local6_1_m3e069e386228de94 == arg3_m3e069e386228de94 || !arg0_m3e069e386228de94.isEmptyBlock(arg2_m3e069e386228de94.above())) {
               arg0_m3e069e386228de94.setBlock(
                  arg2_m3e069e386228de94,
                  Blocks.TWISTING_VINES
                     .defaultBlockState()
                     .setValue(GrowingPlantHeadBlock.AGE, Mth.nextInt(arg1_m3e069e386228de94, arg4_m3e069e386228de94, arg5_m3e069e386228de94)),
                  2
               );
               break;
            }

            arg0_m3e069e386228de94.setBlock(arg2_m3e069e386228de94, Blocks.TWISTING_VINES_PLANT.defaultBlockState(), 2);
         }

         arg2_m3e069e386228de94.move(Direction.UP);
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<TwistingVinesConfig> arg0_m12cedcb4dd0b3f38) {
      WorldGenLevel local2_1_m12cedcb4dd0b3f38 = arg0_m12cedcb4dd0b3f38.level();
      BlockPos local3_2_m12cedcb4dd0b3f38 = arg0_m12cedcb4dd0b3f38.origin();
      if (isInvalidPlacementLocation(local2_1_m12cedcb4dd0b3f38, local3_2_m12cedcb4dd0b3f38)) {
         return false;
      }

      RandomSource local4_4_m12cedcb4dd0b3f38 = arg0_m12cedcb4dd0b3f38.random();
      TwistingVinesConfig local5_5_m12cedcb4dd0b3f38 = arg0_m12cedcb4dd0b3f38.config();
      int local6_6_m12cedcb4dd0b3f38 = local5_5_m12cedcb4dd0b3f38.spreadWidth();
      int local7_7_m12cedcb4dd0b3f38 = local5_5_m12cedcb4dd0b3f38.spreadHeight();
      int local8_8_m12cedcb4dd0b3f38 = local5_5_m12cedcb4dd0b3f38.maxHeight();
      BlockPos.MutableBlockPos local9_9_m12cedcb4dd0b3f38 = new BlockPos.MutableBlockPos();

      for (int local10_10_m12cedcb4dd0b3f38 = 0;
         local10_10_m12cedcb4dd0b3f38 < local6_6_m12cedcb4dd0b3f38 * local6_6_m12cedcb4dd0b3f38;
         local10_10_m12cedcb4dd0b3f38++
      ) {
         local9_9_m12cedcb4dd0b3f38.set(local3_2_m12cedcb4dd0b3f38)
            .move(
               Mth.nextInt(local4_4_m12cedcb4dd0b3f38, -local6_6_m12cedcb4dd0b3f38, local6_6_m12cedcb4dd0b3f38),
               Mth.nextInt(local4_4_m12cedcb4dd0b3f38, -local7_7_m12cedcb4dd0b3f38, local7_7_m12cedcb4dd0b3f38),
               Mth.nextInt(local4_4_m12cedcb4dd0b3f38, -local6_6_m12cedcb4dd0b3f38, local6_6_m12cedcb4dd0b3f38)
            );
         if (findFirstAirBlockAboveGround(local2_1_m12cedcb4dd0b3f38, local9_9_m12cedcb4dd0b3f38)
            && !isInvalidPlacementLocation(local2_1_m12cedcb4dd0b3f38, local9_9_m12cedcb4dd0b3f38)) {
            int local11_11_m12cedcb4dd0b3f38 = Mth.nextInt(local4_4_m12cedcb4dd0b3f38, 1, local8_8_m12cedcb4dd0b3f38);
            if (local4_4_m12cedcb4dd0b3f38.nextInt(6) == 0) {
               local11_11_m12cedcb4dd0b3f38 *= 2;
            }

            if (local4_4_m12cedcb4dd0b3f38.nextInt(5) == 0) {
               local11_11_m12cedcb4dd0b3f38 = 1;
            }

            int local12_14_m12cedcb4dd0b3f38 = 17;
            int local13_15_m12cedcb4dd0b3f38 = 25;
            placeWeepingVinesColumn(local2_1_m12cedcb4dd0b3f38, local4_4_m12cedcb4dd0b3f38, local9_9_m12cedcb4dd0b3f38, local11_11_m12cedcb4dd0b3f38, 17, 25);
         }
      }

      return true;
   }

   private static boolean isInvalidPlacementLocation(LevelAccessor arg0_m05b14e13f6ffc8f0, BlockPos arg1_m05b14e13f6ffc8f0) {
      if (!arg0_m05b14e13f6ffc8f0.isEmptyBlock(arg1_m05b14e13f6ffc8f0)) {
         return true;
      }

      BlockState local2_2_m05b14e13f6ffc8f0 = arg0_m05b14e13f6ffc8f0.getBlockState(arg1_m05b14e13f6ffc8f0.below());
      return !local2_2_m05b14e13f6ffc8f0.is(Blocks.NETHERRACK)
         && !local2_2_m05b14e13f6ffc8f0.is(Blocks.WARPED_NYLIUM)
         && !local2_2_m05b14e13f6ffc8f0.is(Blocks.WARPED_WART_BLOCK);
   }

   private static boolean findFirstAirBlockAboveGround(LevelAccessor arg0_mfc7b9600ed0c1abd, BlockPos.MutableBlockPos arg1_mfc7b9600ed0c1abd) {
      do {
         arg1_mfc7b9600ed0c1abd.move(0, -1, 0);
         if (arg0_mfc7b9600ed0c1abd.isOutsideBuildHeight(arg1_mfc7b9600ed0c1abd)) {
            return false;
         }
      } while (arg0_mfc7b9600ed0c1abd.getBlockState(arg1_mfc7b9600ed0c1abd).isAir());

      arg1_mfc7b9600ed0c1abd.move(0, 1, 0);
      return true;
   }

   public TwistingVinesFeature(Codec<TwistingVinesConfig> arg0_m429af15f9b5b92bb) {
      super(arg0_m429af15f9b5b92bb);
   }
}
