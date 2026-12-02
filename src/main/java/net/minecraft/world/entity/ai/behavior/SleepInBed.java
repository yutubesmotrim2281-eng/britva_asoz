package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SleepInBed extends Behavior<LivingEntity> {
   public static final int COOLDOWN_AFTER_BEING_WOKEN = 100;
   private long nextOkStartTime;

   @Override
   protected boolean timedOut(long arg0_m39887880c37ea9f0) {
      return false;
   }

   @Override
   protected void start(ServerLevel arg0_m28d2464e5f6f8f1b, LivingEntity arg1_m28d2464e5f6f8f1b, long arg2_m28d2464e5f6f8f1b) {
      if (arg2_m28d2464e5f6f8f1b > this.nextOkStartTime) {
         Brain<?> local5_1_m28d2464e5f6f8f1b = arg1_m28d2464e5f6f8f1b.getBrain();
         if (local5_1_m28d2464e5f6f8f1b.hasMemoryValue(MemoryModuleType.DOORS_TO_CLOSE)) {
            Set<GlobalPos> local6_2_m28d2464e5f6f8f1b = local5_1_m28d2464e5f6f8f1b.getMemory(MemoryModuleType.DOORS_TO_CLOSE).get();
            Optional<List<LivingEntity>> local7_3_m28d2464e5f6f8f1b;
            if (local5_1_m28d2464e5f6f8f1b.hasMemoryValue(MemoryModuleType.NEAREST_LIVING_ENTITIES)) {
               local7_3_m28d2464e5f6f8f1b = local5_1_m28d2464e5f6f8f1b.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
            } else {
               local7_3_m28d2464e5f6f8f1b = Optional.empty();
            }

            InteractWithDoor.closeDoorsThatIHaveOpenedOrPassedThrough(
               arg0_m28d2464e5f6f8f1b, arg1_m28d2464e5f6f8f1b, null, null, local6_2_m28d2464e5f6f8f1b, local7_3_m28d2464e5f6f8f1b
            );
         }

         arg1_m28d2464e5f6f8f1b.startSleeping(arg1_m28d2464e5f6f8f1b.getBrain().getMemory(MemoryModuleType.HOME).get().pos());
      }
   }

   @Override
   protected boolean checkExtraStartConditions(ServerLevel arg0_m1c4a55493ca6741c, LivingEntity arg1_m1c4a55493ca6741c) {
      if (arg1_m1c4a55493ca6741c.isPassenger()) {
         return false;
      }

      Brain<?> local3_2_m1c4a55493ca6741c = arg1_m1c4a55493ca6741c.getBrain();
      GlobalPos local4_3_m1c4a55493ca6741c = local3_2_m1c4a55493ca6741c.getMemory(MemoryModuleType.HOME).get();
      if (arg0_m1c4a55493ca6741c.dimension() != local4_3_m1c4a55493ca6741c.dimension()) {
         return false;
      }

      Optional<Long> local5_5_m1c4a55493ca6741c = local3_2_m1c4a55493ca6741c.getMemory(MemoryModuleType.LAST_WOKEN);
      if (local5_5_m1c4a55493ca6741c.isPresent()) {
         long local6_6_m1c4a55493ca6741c = arg0_m1c4a55493ca6741c.getGameTime() - local5_5_m1c4a55493ca6741c.get();
         if (local6_6_m1c4a55493ca6741c > 0L && local6_6_m1c4a55493ca6741c < 100L) {
            return false;
         }
      }

      BlockState local6_8_m1c4a55493ca6741c = arg0_m1c4a55493ca6741c.getBlockState(local4_3_m1c4a55493ca6741c.pos());
      return local4_3_m1c4a55493ca6741c.pos().closerToCenterThan(arg1_m1c4a55493ca6741c.position(), 2.0)
         && local6_8_m1c4a55493ca6741c.is(BlockTags.BEDS)
         && !local6_8_m1c4a55493ca6741c.getValue(BedBlock.OCCUPIED);
   }

   @Override
   protected void stop(ServerLevel arg0_m257150f2c02a8f82, LivingEntity arg1_m257150f2c02a8f82, long arg2_m257150f2c02a8f82) {
      if (arg1_m257150f2c02a8f82.isSleeping()) {
         arg1_m257150f2c02a8f82.stopSleeping();
         this.nextOkStartTime = arg2_m257150f2c02a8f82 + 40L;
      }
   }

   @Override
   protected boolean canStillUse(ServerLevel arg0_m2aec112c81d0e0c7, LivingEntity arg1_m2aec112c81d0e0c7, long arg2_m2aec112c81d0e0c7) {
      Optional<GlobalPos> local5_1_m2aec112c81d0e0c7 = arg1_m2aec112c81d0e0c7.getBrain().getMemory(MemoryModuleType.HOME);
      if (local5_1_m2aec112c81d0e0c7.isEmpty()) {
         return false;
      }

      BlockPos local6_3_m2aec112c81d0e0c7 = local5_1_m2aec112c81d0e0c7.get().pos();
      return arg1_m2aec112c81d0e0c7.getBrain().isActive(Activity.REST)
         && arg1_m2aec112c81d0e0c7.getY() > local6_3_m2aec112c81d0e0c7.getY() + 0.4
         && local6_3_m2aec112c81d0e0c7.closerToCenterThan(arg1_m2aec112c81d0e0c7.position(), 1.14);
   }

   public SleepInBed() {
      super(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_PRESENT, MemoryModuleType.LAST_WOKEN, MemoryStatus.REGISTERED));
   }
}
