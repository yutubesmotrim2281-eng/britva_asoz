package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class Mount {
   private static final int CLOSE_ENOUGH_TO_START_RIDING_DIST = 1;

   public static BehaviorControl<LivingEntity> create(float arg0_me7ba9496c66f36c6) {
      return BehaviorBuilder.create(
         arg1_m58b2f64d9c54f28b -> arg1_m58b2f64d9c54f28b.group(
               arg1_m58b2f64d9c54f28b.registered(MemoryModuleType.LOOK_TARGET),
               arg1_m58b2f64d9c54f28b.absent(MemoryModuleType.WALK_TARGET),
               arg1_m58b2f64d9c54f28b.present(MemoryModuleType.RIDE_TARGET)
            )
            .apply(
               arg1_m58b2f64d9c54f28b,
               (arg2_m45288faaa914a93f, arg3_m45288faaa914a93f, arg4_m45288faaa914a93f) -> (arg5_m6dfca1072336758a, arg6_m6dfca1072336758a, arg7_m6dfca1072336758a) -> {
                  if (arg6_m6dfca1072336758a.isPassenger()) {
                     return false;
                  }

                  Entity local9_2_m6dfca1072336758a = arg1_m58b2f64d9c54f28b.get(arg4_m45288faaa914a93f);
                  if (local9_2_m6dfca1072336758a.closerThan(arg6_m6dfca1072336758a, 1.0)) {
                     arg6_m6dfca1072336758a.startRiding(local9_2_m6dfca1072336758a);
                  } else {
                     arg2_m45288faaa914a93f.set(new EntityTracker(local9_2_m6dfca1072336758a, true));
                     arg3_m45288faaa914a93f.set(new WalkTarget(new EntityTracker(local9_2_m6dfca1072336758a, false), arg0_me7ba9496c66f36c6, 1));
                  }

                  return true;
               }
            )
      );
   }
}
