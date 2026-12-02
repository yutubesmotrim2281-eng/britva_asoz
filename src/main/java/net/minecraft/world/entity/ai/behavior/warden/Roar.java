package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.warden.WardenAi;

public class Roar extends Behavior<Warden> {
   private static final int TICKS_BEFORE_PLAYING_ROAR_SOUND = 25;
   private static final int ROAR_ANGER_INCREASE = 20;

   protected void start(ServerLevel arg0_me9c66d0b2a3164d1, Warden arg1_me9c66d0b2a3164d1, long arg2_me9c66d0b2a3164d1) {
      Brain<Warden> local5_1_me9c66d0b2a3164d1 = arg1_me9c66d0b2a3164d1.getBrain();
      local5_1_me9c66d0b2a3164d1.setMemoryWithExpiry(MemoryModuleType.ROAR_SOUND_DELAY, Unit.INSTANCE, 25L);
      local5_1_me9c66d0b2a3164d1.eraseMemory(MemoryModuleType.WALK_TARGET);
      LivingEntity local6_2_me9c66d0b2a3164d1 = arg1_me9c66d0b2a3164d1.getBrain().getMemory(MemoryModuleType.ROAR_TARGET).get();
      BehaviorUtils.lookAtEntity(arg1_me9c66d0b2a3164d1, local6_2_me9c66d0b2a3164d1);
      arg1_me9c66d0b2a3164d1.setPose(Pose.ROARING);
      arg1_me9c66d0b2a3164d1.increaseAngerAt(local6_2_me9c66d0b2a3164d1, 20, false);
   }

   protected void tick(ServerLevel arg0_me8b93c7a4466f017, Warden arg1_me8b93c7a4466f017, long arg2_me8b93c7a4466f017) {
      if (!arg1_me8b93c7a4466f017.getBrain().hasMemoryValue(MemoryModuleType.ROAR_SOUND_DELAY)
         && !arg1_me8b93c7a4466f017.getBrain().hasMemoryValue(MemoryModuleType.ROAR_SOUND_COOLDOWN)) {
         arg1_me8b93c7a4466f017.getBrain().setMemoryWithExpiry(MemoryModuleType.ROAR_SOUND_COOLDOWN, Unit.INSTANCE, WardenAi.ROAR_DURATION - 25);
         arg1_me8b93c7a4466f017.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 1.0F);
      }
   }

   public Roar() {
      super(
         ImmutableMap.of(
            MemoryModuleType.ROAR_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.ROAR_SOUND_COOLDOWN,
            MemoryStatus.REGISTERED,
            MemoryModuleType.ROAR_SOUND_DELAY,
            MemoryStatus.REGISTERED
         ),
         WardenAi.ROAR_DURATION
      );
   }

   protected void stop(ServerLevel arg0_mfef96433b612f538, Warden arg1_mfef96433b612f538, long arg2_mfef96433b612f538) {
      if (arg1_mfef96433b612f538.hasPose(Pose.ROARING)) {
         arg1_mfef96433b612f538.setPose(Pose.STANDING);
      }

      arg1_mfef96433b612f538.getBrain().getMemory(MemoryModuleType.ROAR_TARGET).ifPresent(arg1_mfef96433b612f538::setAttackTarget);
      arg1_mfef96433b612f538.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
   }

   protected boolean canStillUse(ServerLevel arg0_m951272059804bc64, Warden arg1_m951272059804bc64, long arg2_m951272059804bc64) {
      return true;
   }
}
