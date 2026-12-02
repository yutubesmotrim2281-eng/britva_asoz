package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.schedule.Activity;

public class WakeUp {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m11d6c6becdd745d8 -> arg0_m11d6c6becdd745d8.point((arg0_m1c9572512b7c3e17, arg1_m1c9572512b7c3e17, arg2_m1c9572512b7c3e17) -> {
            if (!arg1_m1c9572512b7c3e17.getBrain().isActive(Activity.REST) && arg1_m1c9572512b7c3e17.isSleeping()) {
               arg1_m1c9572512b7c3e17.stopSleeping();
               return true;
            } else {
               return false;
            }
         })
      );
   }
}
