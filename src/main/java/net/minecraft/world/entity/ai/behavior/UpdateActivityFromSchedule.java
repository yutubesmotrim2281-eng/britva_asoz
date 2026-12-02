package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;

public class UpdateActivityFromSchedule {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m448a2a147a8a0a57 -> arg0_m448a2a147a8a0a57.point((arg0_md2d507508451119b, arg1_md2d507508451119b, arg2_md2d507508451119b) -> {
            arg1_md2d507508451119b.getBrain().updateActivityFromSchedule(arg0_md2d507508451119b.getDayTime(), arg0_md2d507508451119b.getGameTime());
            return true;
         })
      );
   }
}
