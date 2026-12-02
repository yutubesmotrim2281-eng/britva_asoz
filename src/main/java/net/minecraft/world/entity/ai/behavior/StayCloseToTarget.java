package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class StayCloseToTarget {
   public static BehaviorControl<LivingEntity> create(
      Function<LivingEntity, Optional<PositionTracker>> arg0_md66041f799e3a0d4,
      Predicate<LivingEntity> arg1_md66041f799e3a0d4,
      int arg2_md66041f799e3a0d4,
      int arg3_md66041f799e3a0d4,
      float arg4_md66041f799e3a0d4
   ) {
      return BehaviorBuilder.create(
         arg5_m0c0b30105c266afa -> arg5_m0c0b30105c266afa.group(
               arg5_m0c0b30105c266afa.registered(MemoryModuleType.LOOK_TARGET), arg5_m0c0b30105c266afa.registered(MemoryModuleType.WALK_TARGET)
            )
            .apply(
               arg5_m0c0b30105c266afa,
               (arg5_m6542b7018d909910, arg6_m6542b7018d909910) -> (arg7_mddcde5eb621c2b39, arg8_mddcde5eb621c2b39, arg9_mddcde5eb621c2b39) -> {
                  Optional<PositionTracker> local11_1_mddcde5eb621c2b39 = arg0_md66041f799e3a0d4.apply(arg8_mddcde5eb621c2b39);
                  if (!local11_1_mddcde5eb621c2b39.isEmpty() && arg1_md66041f799e3a0d4.test(arg8_mddcde5eb621c2b39)) {
                     PositionTracker local12_2_mddcde5eb621c2b39 = local11_1_mddcde5eb621c2b39.get();
                     if (arg8_mddcde5eb621c2b39.position().closerThan(local12_2_mddcde5eb621c2b39.currentPosition(), arg3_md66041f799e3a0d4)) {
                        return false;
                     }

                     PositionTracker local13_4_mddcde5eb621c2b39 = local11_1_mddcde5eb621c2b39.get();
                     arg5_m6542b7018d909910.set(local13_4_mddcde5eb621c2b39);
                     arg6_m6542b7018d909910.set(new WalkTarget(local13_4_mddcde5eb621c2b39, arg4_md66041f799e3a0d4, arg2_md66041f799e3a0d4));
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
