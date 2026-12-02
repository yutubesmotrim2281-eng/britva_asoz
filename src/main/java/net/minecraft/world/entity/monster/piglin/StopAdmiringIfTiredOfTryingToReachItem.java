package net.minecraft.world.entity.monster.piglin;

import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class StopAdmiringIfTiredOfTryingToReachItem {
   public static BehaviorControl<LivingEntity> create(int arg0_mc6b6c1b15eada4e6, int arg1_mc6b6c1b15eada4e6) {
      return BehaviorBuilder.create(
         arg2_m113343425188874c -> arg2_m113343425188874c.group(
               arg2_m113343425188874c.present(MemoryModuleType.ADMIRING_ITEM),
               arg2_m113343425188874c.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM),
               arg2_m113343425188874c.registered(MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM),
               arg2_m113343425188874c.registered(MemoryModuleType.DISABLE_WALK_TO_ADMIRE_ITEM)
            )
            .apply(
               arg2_m113343425188874c,
               (arg3_m58b6e02d0e914b7e, arg4_m58b6e02d0e914b7e, arg5_m58b6e02d0e914b7e, arg6_m58b6e02d0e914b7e) -> (arg6_m934058100eed0759, arg7_m934058100eed0759, arg8_m934058100eed0759) -> {
                  if (!arg7_m934058100eed0759.getOffhandItem().isEmpty()) {
                     return false;
                  }

                  Optional<Integer> local10_2_m934058100eed0759 = arg2_m113343425188874c.tryGet(arg5_m58b6e02d0e914b7e);
                  if (local10_2_m934058100eed0759.isEmpty()) {
                     arg5_m58b6e02d0e914b7e.set(0);
                  } else {
                     int local11_4_m934058100eed0759 = local10_2_m934058100eed0759.get();
                     if (local11_4_m934058100eed0759 > arg0_mc6b6c1b15eada4e6) {
                        arg3_m58b6e02d0e914b7e.erase();
                        arg5_m58b6e02d0e914b7e.erase();
                        arg6_m58b6e02d0e914b7e.setWithExpiry(true, arg1_mc6b6c1b15eada4e6);
                     } else {
                        arg5_m58b6e02d0e914b7e.set(local11_4_m934058100eed0759 + 1);
                     }
                  }

                  return true;
               }
            )
      );
   }
}
