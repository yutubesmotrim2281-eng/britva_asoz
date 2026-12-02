package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class LookAtTargetSink extends Behavior<Mob> {
   protected boolean canStillUse(ServerLevel arg0_mff2ec3934b53e14f, Mob arg1_mff2ec3934b53e14f, long arg2_mff2ec3934b53e14f) {
      return arg1_mff2ec3934b53e14f.getBrain()
         .getMemory(MemoryModuleType.LOOK_TARGET)
         .filter(arg1_m0d981e30a74ad88e -> arg1_m0d981e30a74ad88e.isVisibleBy(arg1_mff2ec3934b53e14f))
         .isPresent();
   }

   protected void tick(ServerLevel arg0_m8945ea403524971c, Mob arg1_m8945ea403524971c, long arg2_m8945ea403524971c) {
      arg1_m8945ea403524971c.getBrain()
         .getMemory(MemoryModuleType.LOOK_TARGET)
         .ifPresent(arg1_mccb71018c98b2fd5 -> arg1_m8945ea403524971c.getLookControl().setLookAt(arg1_mccb71018c98b2fd5.currentPosition()));
   }

   protected void stop(ServerLevel arg0_m0ec16c098cdb76e1, Mob arg1_m0ec16c098cdb76e1, long arg2_m0ec16c098cdb76e1) {
      arg1_m0ec16c098cdb76e1.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
   }

   public LookAtTargetSink(int arg0_maef54d4e7b18f1a8, int arg1_maef54d4e7b18f1a8) {
      super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_PRESENT), arg0_maef54d4e7b18f1a8, arg1_maef54d4e7b18f1a8);
   }
}
