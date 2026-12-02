package net.minecraft.world.entity.ai.behavior.warden;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;

public class SetRoarTarget {
   public static <E extends Warden> BehaviorControl<E> create(Function<E, Optional<? extends LivingEntity>> arg0_m531c059a7b004ccc) {
      return BehaviorBuilder.create(
         arg1_m96dc026854e92fa1 -> arg1_m96dc026854e92fa1.group(
               arg1_m96dc026854e92fa1.absent(MemoryModuleType.ROAR_TARGET),
               arg1_m96dc026854e92fa1.absent(MemoryModuleType.ATTACK_TARGET),
               arg1_m96dc026854e92fa1.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            )
            .apply(
               arg1_m96dc026854e92fa1,
               (arg1_m72168aca161ef427, arg2_m72168aca161ef427, arg3_m72168aca161ef427) -> (arg3_m889e3f165f23ce6f, arg4_m889e3f165f23ce6f, arg5_m889e3f165f23ce6f) -> {
                  Optional<? extends LivingEntity> local7_1_m889e3f165f23ce6f = arg0_m531c059a7b004ccc.apply(arg4_m889e3f165f23ce6f);
                  if (local7_1_m889e3f165f23ce6f.filter(arg4_m889e3f165f23ce6f::canTargetEntity).isEmpty()) {
                     return false;
                  }

                  arg1_m72168aca161ef427.set(local7_1_m889e3f165f23ce6f.get());
                  arg3_m72168aca161ef427.erase();
                  return true;
               }
            )
      );
   }
}
