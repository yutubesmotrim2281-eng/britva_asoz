package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class RingBell {
   private static final float BELL_RING_CHANCE = 0.95F;
   public static final int RING_BELL_FROM_DISTANCE = 3;

   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m24223cdba14dfabd -> arg0_m24223cdba14dfabd.group(arg0_m24223cdba14dfabd.present(MemoryModuleType.MEETING_POINT))
            .apply(arg0_m24223cdba14dfabd, arg1_m0f9c0bd7ec201fb4 -> (arg2_m22f132d182fdfb9f, arg3_m22f132d182fdfb9f, arg4_m22f132d182fdfb9f) -> {
               if (arg2_m22f132d182fdfb9f.random.nextFloat() <= 0.95F) {
                  return false;
               }

               BlockPos local6_2_m22f132d182fdfb9f = arg0_m24223cdba14dfabd.get(arg1_m0f9c0bd7ec201fb4).pos();
               if (local6_2_m22f132d182fdfb9f.closerThan(arg3_m22f132d182fdfb9f.blockPosition(), 3.0)) {
                  BlockState local7_3_m22f132d182fdfb9f = arg2_m22f132d182fdfb9f.getBlockState(local6_2_m22f132d182fdfb9f);
                  if (local7_3_m22f132d182fdfb9f.is(Blocks.BELL)) {
                     BellBlock local8_4_m22f132d182fdfb9f = (BellBlock)local7_3_m22f132d182fdfb9f.getBlock();
                     local8_4_m22f132d182fdfb9f.attemptToRing(arg3_m22f132d182fdfb9f, arg2_m22f132d182fdfb9f, local6_2_m22f132d182fdfb9f, null);
                  }
               }

               return true;
            })
      );
   }
}
