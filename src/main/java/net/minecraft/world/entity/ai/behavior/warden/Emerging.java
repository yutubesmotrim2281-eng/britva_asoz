package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;

public class Emerging<E extends Warden> extends Behavior<E> {
   protected void start(ServerLevel arg0_m960e553203827de5, E arg1_m960e553203827de5, long arg2_m960e553203827de5) {
      arg1_m960e553203827de5.setPose(Pose.EMERGING);
      arg1_m960e553203827de5.playSound(SoundEvents.WARDEN_EMERGE, 5.0F, 1.0F);
   }

   protected void stop(ServerLevel arg0_me750db0d19720c26, E arg1_me750db0d19720c26, long arg2_me750db0d19720c26) {
      if (arg1_me750db0d19720c26.hasPose(Pose.EMERGING)) {
         arg1_me750db0d19720c26.setPose(Pose.STANDING);
      }
   }

   public Emerging(int arg0_m13a3eabae8900fa6) {
      super(
         ImmutableMap.of(
            MemoryModuleType.IS_EMERGING,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED
         ),
         arg0_m13a3eabae8900fa6
      );
   }

   protected boolean canStillUse(ServerLevel arg0_m4d61faefc06faff9, E arg1_m4d61faefc06faff9, long arg2_m4d61faefc06faff9) {
      return true;
   }
}
