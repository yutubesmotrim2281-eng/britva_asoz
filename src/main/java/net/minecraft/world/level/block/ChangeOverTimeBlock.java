package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public interface ChangeOverTimeBlock<T extends Enum<T>> {
   int SCAN_DISTANCE = 4;

   Optional<BlockState> getNext(BlockState var1);

   default void changeOverTime(
      BlockState arg0_mb6c805d7adcc1fc6, ServerLevel arg1_mb6c805d7adcc1fc6, BlockPos arg2_mb6c805d7adcc1fc6, RandomSource arg3_mb6c805d7adcc1fc6
   ) {
      float local5_1_mb6c805d7adcc1fc6 = 0.05688889F;
      if (arg3_mb6c805d7adcc1fc6.nextFloat() < 0.05688889F) {
         this.getNextState(arg0_mb6c805d7adcc1fc6, arg1_mb6c805d7adcc1fc6, arg2_mb6c805d7adcc1fc6, arg3_mb6c805d7adcc1fc6)
            .ifPresent(arg2_m2a536beca055e4cb -> arg1_mb6c805d7adcc1fc6.setBlockAndUpdate(arg2_mb6c805d7adcc1fc6, arg2_m2a536beca055e4cb));
      }
   }

   default Optional<BlockState> getNextState(
      BlockState arg0_m71a041b59dd354ce, ServerLevel arg1_m71a041b59dd354ce, BlockPos arg2_m71a041b59dd354ce, RandomSource arg3_m71a041b59dd354ce
   ) {
      int local5_1_m71a041b59dd354ce = this.getAge().ordinal();
      int local6_2_m71a041b59dd354ce = 0;
      int local7_3_m71a041b59dd354ce = 0;

      for (BlockPos local9_5_m71a041b59dd354ce : BlockPos.withinManhattan(arg2_m71a041b59dd354ce, 4, 4, 4)) {
         int local10_6_m71a041b59dd354ce = local9_5_m71a041b59dd354ce.distManhattan(arg2_m71a041b59dd354ce);
         if (local10_6_m71a041b59dd354ce > 4) {
            break;
         }

         if (!local9_5_m71a041b59dd354ce.equals(arg2_m71a041b59dd354ce)
            && arg1_m71a041b59dd354ce.getBlockState(local9_5_m71a041b59dd354ce).getBlock() instanceof ChangeOverTimeBlock<?> local11_8_m71a041b59dd354ce) {
            Enum<?> local12_9_m71a041b59dd354ce = local11_8_m71a041b59dd354ce.getAge();
            if (this.getAge().getClass() == local12_9_m71a041b59dd354ce.getClass()) {
               int local13_10_m71a041b59dd354ce = local12_9_m71a041b59dd354ce.ordinal();
               if (local13_10_m71a041b59dd354ce < local5_1_m71a041b59dd354ce) {
                  return Optional.empty();
               }

               if (local13_10_m71a041b59dd354ce > local5_1_m71a041b59dd354ce) {
                  local7_3_m71a041b59dd354ce++;
               } else {
                  local6_2_m71a041b59dd354ce++;
               }
            }
         }
      }

      float local8_15_m71a041b59dd354ce = (float)(local7_3_m71a041b59dd354ce + 1) / (local7_3_m71a041b59dd354ce + local6_2_m71a041b59dd354ce + 1);
      float local9_16_m71a041b59dd354ce = local8_15_m71a041b59dd354ce * local8_15_m71a041b59dd354ce * this.getChanceModifier();
      return arg3_m71a041b59dd354ce.nextFloat() < local9_16_m71a041b59dd354ce ? this.getNext(arg0_m71a041b59dd354ce) : Optional.empty();
   }

   float getChanceModifier();

   T getAge();
}
