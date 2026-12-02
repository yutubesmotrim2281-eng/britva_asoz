package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.CoralFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CoralClawFeature extends CoralFeature {
   public CoralClawFeature(Codec<NoneFeatureConfiguration> arg0_md7648175e767d7ba) {
      super(arg0_md7648175e767d7ba);
   }

   @Override
   protected boolean placeFeature(
      LevelAccessor arg0_m6280f9e22f0dd90e, RandomSource arg1_m6280f9e22f0dd90e, BlockPos arg2_m6280f9e22f0dd90e, BlockState arg3_m6280f9e22f0dd90e
   ) {
      if (!this.placeCoralBlock(arg0_m6280f9e22f0dd90e, arg1_m6280f9e22f0dd90e, arg2_m6280f9e22f0dd90e, arg3_m6280f9e22f0dd90e)) {
         return false;
      }

      Direction local5_2_m6280f9e22f0dd90e = Direction.Plane.HORIZONTAL.getRandomDirection(arg1_m6280f9e22f0dd90e);
      int local6_3_m6280f9e22f0dd90e = arg1_m6280f9e22f0dd90e.nextInt(2) + 2;
      List<Direction> local7_4_m6280f9e22f0dd90e = Util.toShuffledList(
         Stream.of(local5_2_m6280f9e22f0dd90e, local5_2_m6280f9e22f0dd90e.getClockWise(), local5_2_m6280f9e22f0dd90e.getCounterClockWise()),
         arg1_m6280f9e22f0dd90e
      );

      for (Direction local9_6_m6280f9e22f0dd90e : local7_4_m6280f9e22f0dd90e.subList(0, local6_3_m6280f9e22f0dd90e)) {
         BlockPos.MutableBlockPos local10_7_m6280f9e22f0dd90e = arg2_m6280f9e22f0dd90e.mutable();
         int local11_8_m6280f9e22f0dd90e = arg1_m6280f9e22f0dd90e.nextInt(2) + 1;
         local10_7_m6280f9e22f0dd90e.move(local9_6_m6280f9e22f0dd90e);
         int local12_10_m6280f9e22f0dd90e;
         Direction local13_9_m6280f9e22f0dd90e;
         if (local9_6_m6280f9e22f0dd90e == local5_2_m6280f9e22f0dd90e) {
            local13_9_m6280f9e22f0dd90e = local5_2_m6280f9e22f0dd90e;
            local12_10_m6280f9e22f0dd90e = arg1_m6280f9e22f0dd90e.nextInt(3) + 2;
         } else {
            local10_7_m6280f9e22f0dd90e.move(Direction.UP);
            Direction[] local14_12_m6280f9e22f0dd90e = new Direction[]{local9_6_m6280f9e22f0dd90e, Direction.UP};
            local13_9_m6280f9e22f0dd90e = Util.getRandom(local14_12_m6280f9e22f0dd90e, arg1_m6280f9e22f0dd90e);
            local12_10_m6280f9e22f0dd90e = arg1_m6280f9e22f0dd90e.nextInt(3) + 3;
         }

         for (int local14_15_m6280f9e22f0dd90e = 0;
            local14_15_m6280f9e22f0dd90e < local11_8_m6280f9e22f0dd90e
               && this.placeCoralBlock(arg0_m6280f9e22f0dd90e, arg1_m6280f9e22f0dd90e, local10_7_m6280f9e22f0dd90e, arg3_m6280f9e22f0dd90e);
            local14_15_m6280f9e22f0dd90e++
         ) {
            local10_7_m6280f9e22f0dd90e.move(local13_9_m6280f9e22f0dd90e);
         }

         local10_7_m6280f9e22f0dd90e.move(local13_9_m6280f9e22f0dd90e.getOpposite());
         local10_7_m6280f9e22f0dd90e.move(Direction.UP);

         for (int local14_17_m6280f9e22f0dd90e = 0; local14_17_m6280f9e22f0dd90e < local12_10_m6280f9e22f0dd90e; local14_17_m6280f9e22f0dd90e++) {
            local10_7_m6280f9e22f0dd90e.move(local5_2_m6280f9e22f0dd90e);
            if (!this.placeCoralBlock(arg0_m6280f9e22f0dd90e, arg1_m6280f9e22f0dd90e, local10_7_m6280f9e22f0dd90e, arg3_m6280f9e22f0dd90e)) {
               break;
            }

            if (arg1_m6280f9e22f0dd90e.nextFloat() < 0.25F) {
               local10_7_m6280f9e22f0dd90e.move(Direction.UP);
            }
         }
      }

      return true;
   }
}
