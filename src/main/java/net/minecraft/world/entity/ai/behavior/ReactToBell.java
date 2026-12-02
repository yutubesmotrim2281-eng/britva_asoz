package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;

public class ReactToBell {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_me7ee2a55476011c9 -> arg0_me7ee2a55476011c9.group(arg0_me7ee2a55476011c9.present(MemoryModuleType.HEARD_BELL_TIME))
            .apply(arg0_me7ee2a55476011c9, arg0_mea3fbd52e31af073 -> (arg0_mb1e1f3b3dfc3eb2b, arg1_mb1e1f3b3dfc3eb2b, arg2_mb1e1f3b3dfc3eb2b) -> {
               Raid local4_1_mb1e1f3b3dfc3eb2b = arg0_mb1e1f3b3dfc3eb2b.getRaidAt(arg1_mb1e1f3b3dfc3eb2b.blockPosition());
               if (local4_1_mb1e1f3b3dfc3eb2b == null) {
                  arg1_mb1e1f3b3dfc3eb2b.getBrain().setActiveActivityIfPossible(Activity.HIDE);
               }

               return true;
            })
      );
   }
}
