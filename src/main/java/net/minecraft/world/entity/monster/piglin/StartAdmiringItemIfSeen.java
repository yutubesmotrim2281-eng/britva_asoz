package net.minecraft.world.entity.monster.piglin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;

public class StartAdmiringItemIfSeen {
   public static BehaviorControl<LivingEntity> create(int arg0_m0d10ad35660fad1f) {
      return BehaviorBuilder.create(
         arg1_mfd4509f185fe400b -> arg1_mfd4509f185fe400b.group(
               arg1_mfd4509f185fe400b.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM),
               arg1_mfd4509f185fe400b.absent(MemoryModuleType.ADMIRING_ITEM),
               arg1_mfd4509f185fe400b.absent(MemoryModuleType.ADMIRING_DISABLED),
               arg1_mfd4509f185fe400b.absent(MemoryModuleType.DISABLE_WALK_TO_ADMIRE_ITEM)
            )
            .apply(
               arg1_mfd4509f185fe400b,
               (arg2_me34d699299c0d581, arg3_me34d699299c0d581, arg4_me34d699299c0d581, arg5_me34d699299c0d581) -> (arg4_m2539c962835eb6f3, arg5_m2539c962835eb6f3, arg6_m2539c962835eb6f3) -> {
                  ItemEntity local8_1_m2539c962835eb6f3 = arg1_mfd4509f185fe400b.get(arg2_me34d699299c0d581);
                  if (!PiglinAi.isLovedItem(local8_1_m2539c962835eb6f3.getItem())) {
                     return false;
                  }

                  arg3_me34d699299c0d581.setWithExpiry(true, arg0_m0d10ad35660fad1f);
                  return true;
               }
            )
      );
   }
}
