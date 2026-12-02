package net.minecraft.world.entity.ai.behavior;

import java.util.function.Function;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class BabyFollowAdult {
   public static OneShot<AgeableMob> create(UniformInt arg0_m0b56e3da4b42d360, Function<LivingEntity, Float> arg1_m0b56e3da4b42d360) {
      return BehaviorBuilder.create(
         arg2_me520646f205ca2e5 -> arg2_me520646f205ca2e5.group(
               arg2_me520646f205ca2e5.present(MemoryModuleType.NEAREST_VISIBLE_ADULT),
               arg2_me520646f205ca2e5.registered(MemoryModuleType.LOOK_TARGET),
               arg2_me520646f205ca2e5.absent(MemoryModuleType.WALK_TARGET)
            )
            .apply(
               arg2_me520646f205ca2e5,
               (arg3_mc27ee003f4c8b386, arg4_mc27ee003f4c8b386, arg5_mc27ee003f4c8b386) -> (arg6_m29e8cf552e407dbb, arg7_m29e8cf552e407dbb, arg8_m29e8cf552e407dbb) -> {
                  if (!arg7_m29e8cf552e407dbb.isBaby()) {
                     return false;
                  } else {
                     AgeableMob local10_2_m29e8cf552e407dbb = arg2_me520646f205ca2e5.get(arg3_mc27ee003f4c8b386);
                     if (arg7_m29e8cf552e407dbb.closerThan(local10_2_m29e8cf552e407dbb, arg0_m0b56e3da4b42d360.getMaxValue() + 1)
                        && !arg7_m29e8cf552e407dbb.closerThan(local10_2_m29e8cf552e407dbb, arg0_m0b56e3da4b42d360.getMinValue())) {
                        WalkTarget local11_3_m29e8cf552e407dbb = new WalkTarget(
                           new EntityTracker(local10_2_m29e8cf552e407dbb, false),
                           arg1_m0b56e3da4b42d360.apply(arg7_m29e8cf552e407dbb),
                           arg0_m0b56e3da4b42d360.getMinValue() - 1
                        );
                        arg4_mc27ee003f4c8b386.set(new EntityTracker(local10_2_m29e8cf552e407dbb, true));
                        arg5_mc27ee003f4c8b386.set(local11_3_m29e8cf552e407dbb);
                        return true;
                     } else {
                        return false;
                     }
                  }
               }
            )
      );
   }

   public static OneShot<AgeableMob> create(UniformInt arg0_m43a55f77edb4bc14, float arg1_m43a55f77edb4bc14) {
      return create(arg0_m43a55f77edb4bc14, arg1_m1e717ef6976de682 -> arg1_m43a55f77edb4bc14);
   }
}
