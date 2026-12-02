package net.minecraft.world.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class EraseMemoryIf {
   public static <E extends LivingEntity> BehaviorControl<E> create(Predicate<E> arg0_m07064a5fd3d7baf4, MemoryModuleType<?> arg1_m07064a5fd3d7baf4) {
      return BehaviorBuilder.create(
         arg2_mfac81dfd8ddf1c0a -> arg2_mfac81dfd8ddf1c0a.group(arg2_mfac81dfd8ddf1c0a.present(arg1_m07064a5fd3d7baf4))
            .apply(arg2_mfac81dfd8ddf1c0a, arg1_m7dffadea8883b195 -> (arg2_me7e88303f0436e95, arg3_me7e88303f0436e95, arg4_me7e88303f0436e95) -> {
               if (arg0_m07064a5fd3d7baf4.test(arg3_me7e88303f0436e95)) {
                  arg1_m7dffadea8883b195.erase();
                  return true;
               } else {
                  return false;
               }
            })
      );
   }
}
