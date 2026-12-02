package net.minecraft.world.entity.animal.axolotl;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class ValidatePlayDead {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m68752c883a493289 -> arg0_m68752c883a493289.group(
               arg0_m68752c883a493289.present(MemoryModuleType.PLAY_DEAD_TICKS), arg0_m68752c883a493289.registered(MemoryModuleType.HURT_BY_ENTITY)
            )
            .apply(
               arg0_m68752c883a493289,
               (arg1_m69bb19cf4a04a546, arg2_m69bb19cf4a04a546) -> (arg3_m50280f25f9b74e57, arg4_m50280f25f9b74e57, arg5_m50280f25f9b74e57) -> {
                  int local7_1_m50280f25f9b74e57 = arg0_m68752c883a493289.get(arg1_m69bb19cf4a04a546);
                  if (local7_1_m50280f25f9b74e57 <= 0) {
                     arg1_m69bb19cf4a04a546.erase();
                     arg2_m69bb19cf4a04a546.erase();
                     arg4_m50280f25f9b74e57.getBrain().useDefaultActivity();
                  } else {
                     arg1_m69bb19cf4a04a546.set(local7_1_m50280f25f9b74e57 - 1);
                  }

                  return true;
               }
            )
      );
   }
}
