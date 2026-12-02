package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class BecomePassiveIfMemoryPresent {
   public static BehaviorControl<LivingEntity> create(MemoryModuleType<?> arg0_md323bc89cf7e5ac7, int arg1_md323bc89cf7e5ac7) {
      return BehaviorBuilder.create(
         arg2_m5964a4f75c75ea03 -> arg2_m5964a4f75c75ea03.group(
               arg2_m5964a4f75c75ea03.registered(MemoryModuleType.ATTACK_TARGET),
               arg2_m5964a4f75c75ea03.absent(MemoryModuleType.PACIFIED),
               arg2_m5964a4f75c75ea03.present(arg0_md323bc89cf7e5ac7)
            )
            .apply(
               arg2_m5964a4f75c75ea03,
               arg2_m5964a4f75c75ea03.point(
                  () -> "[BecomePassive if " + arg0_md323bc89cf7e5ac7 + " present]",
                  (arg1_me0beace256fc2b17, arg2_me0beace256fc2b17, arg3_me0beace256fc2b17) -> (arg3_m2873bdf1d8b0c253, arg4_m2873bdf1d8b0c253, arg5_m2873bdf1d8b0c253) -> {
                     arg2_me0beace256fc2b17.setWithExpiry(true, arg1_md323bc89cf7e5ac7);
                     arg1_me0beace256fc2b17.erase();
                     return true;
                  }
               )
            )
      );
   }
}
