package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.warden.WardenAi;

public class Sniffing<E extends Warden> extends Behavior<E> {
   private static final double ANGER_FROM_SNIFFING_MAX_DISTANCE_XZ = 6.0;
   private static final double ANGER_FROM_SNIFFING_MAX_DISTANCE_Y = 20.0;

   protected void start(ServerLevel arg0_m23b207d0c25827a1, E arg1_m23b207d0c25827a1, long arg2_m23b207d0c25827a1) {
      arg1_m23b207d0c25827a1.playSound(SoundEvents.WARDEN_SNIFF, 5.0F, 1.0F);
   }

   public Sniffing(int arg0_m5c3beac0cd6f6fc1) {
      super(
         ImmutableMap.of(
            MemoryModuleType.IS_SNIFFING,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.NEAREST_ATTACKABLE,
            MemoryStatus.REGISTERED,
            MemoryModuleType.DISTURBANCE_LOCATION,
            MemoryStatus.REGISTERED,
            MemoryModuleType.SNIFF_COOLDOWN,
            MemoryStatus.REGISTERED
         ),
         arg0_m5c3beac0cd6f6fc1
      );
   }

   protected boolean canStillUse(ServerLevel arg0_m2f51a2d0afa932b9, E arg1_m2f51a2d0afa932b9, long arg2_m2f51a2d0afa932b9) {
      return true;
   }

   protected void stop(ServerLevel arg0_m3dfc89960a804707, E arg1_m3dfc89960a804707, long arg2_m3dfc89960a804707) {
      if (arg1_m3dfc89960a804707.hasPose(Pose.SNIFFING)) {
         arg1_m3dfc89960a804707.setPose(Pose.STANDING);
      }

      arg1_m3dfc89960a804707.getBrain().eraseMemory(MemoryModuleType.IS_SNIFFING);
      arg1_m3dfc89960a804707.getBrain()
         .getMemory(MemoryModuleType.NEAREST_ATTACKABLE)
         .filter(arg1_m3dfc89960a804707::canTargetEntity)
         .ifPresent(arg1_m0073ccd2f1760827 -> {
            if (arg1_m3dfc89960a804707.closerThan(arg1_m0073ccd2f1760827, 6.0, 20.0)) {
               arg1_m3dfc89960a804707.increaseAngerAt(arg1_m0073ccd2f1760827);
            }

            if (!arg1_m3dfc89960a804707.getBrain().hasMemoryValue(MemoryModuleType.DISTURBANCE_LOCATION)) {
               WardenAi.setDisturbanceLocation(arg1_m3dfc89960a804707, arg1_m0073ccd2f1760827.blockPosition());
            }
         });
   }
}
