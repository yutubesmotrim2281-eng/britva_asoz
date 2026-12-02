package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class VillagerCalmDown {
   private static final int SAFE_DISTANCE_FROM_DANGER = 36;

   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_md5108394c2ed3723 -> arg0_md5108394c2ed3723.group(
               arg0_md5108394c2ed3723.registered(MemoryModuleType.HURT_BY),
               arg0_md5108394c2ed3723.registered(MemoryModuleType.HURT_BY_ENTITY),
               arg0_md5108394c2ed3723.registered(MemoryModuleType.NEAREST_HOSTILE)
            )
            .apply(
               arg0_md5108394c2ed3723,
               (arg1_m6664774df9adb4f7, arg2_m6664774df9adb4f7, arg3_m6664774df9adb4f7) -> (arg4_m55147e92b89ecde0, arg5_m55147e92b89ecde0, arg6_m55147e92b89ecde0) -> {
                  boolean local8_4_m55147e92b89ecde0 = arg0_md5108394c2ed3723.tryGet(arg1_m6664774df9adb4f7).isPresent()
                     || arg0_md5108394c2ed3723.tryGet(arg3_m6664774df9adb4f7).isPresent()
                     || arg0_md5108394c2ed3723.<LivingEntity>tryGet(arg2_m6664774df9adb4f7)
                        .filter(arg1_m10f19ed5a0306dc9 -> arg1_m10f19ed5a0306dc9.distanceToSqr(arg5_m55147e92b89ecde0) <= 36.0)
                        .isPresent();
                  if (!local8_4_m55147e92b89ecde0) {
                     arg1_m6664774df9adb4f7.erase();
                     arg2_m6664774df9adb4f7.erase();
                     arg5_m55147e92b89ecde0.getBrain().updateActivityFromSchedule(arg4_m55147e92b89ecde0.getDayTime(), arg4_m55147e92b89ecde0.getGameTime());
                  }

                  return true;
               }
            )
      );
   }
}
