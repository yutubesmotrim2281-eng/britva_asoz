package net.minecraft.world.entity.monster.piglin;

import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.Items;

public class StopHoldingItemIfNoLongerAdmiring {
   public static BehaviorControl<Piglin> create() {
      return BehaviorBuilder.create(
         arg0_mde5d5d5a1bdf411d -> arg0_mde5d5d5a1bdf411d.group(arg0_mde5d5d5a1bdf411d.absent(MemoryModuleType.ADMIRING_ITEM))
            .apply(arg0_mde5d5d5a1bdf411d, arg0_m8689634c4c3f1c14 -> (arg0_m72c9211c039a8973, arg1_m72c9211c039a8973, arg2_m72c9211c039a8973) -> {
               if (!arg1_m72c9211c039a8973.getOffhandItem().isEmpty() && !arg1_m72c9211c039a8973.getOffhandItem().is(Items.SHIELD)) {
                  PiglinAi.stopHoldingOffHandItem(arg0_m72c9211c039a8973, arg1_m72c9211c039a8973, true);
                  return true;
               } else {
                  return false;
               }
            })
      );
   }
}
