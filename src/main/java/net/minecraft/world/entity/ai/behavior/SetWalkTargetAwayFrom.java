package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class SetWalkTargetAwayFrom {
   public static OneShot<PathfinderMob> entity(
      MemoryModuleType<? extends Entity> arg0_mdc5b248475cefca1, float arg1_mdc5b248475cefca1, int arg2_mdc5b248475cefca1, boolean arg3_mdc5b248475cefca1
   ) {
      return create(arg0_mdc5b248475cefca1, arg1_mdc5b248475cefca1, arg2_mdc5b248475cefca1, arg3_mdc5b248475cefca1, Entity::position);
   }

   private static <T> OneShot<PathfinderMob> create(
      MemoryModuleType<T> arg0_m82f18c5bf14b1912,
      float arg1_m82f18c5bf14b1912,
      int arg2_m82f18c5bf14b1912,
      boolean arg3_m82f18c5bf14b1912,
      Function<T, Vec3> arg4_m82f18c5bf14b1912
   ) {
      return BehaviorBuilder.create(
         arg5_med1a77cd7f3254fc -> arg5_med1a77cd7f3254fc.group(
               arg5_med1a77cd7f3254fc.registered(MemoryModuleType.WALK_TARGET), arg5_med1a77cd7f3254fc.present(arg0_m82f18c5bf14b1912)
            )
            .apply(
               arg5_med1a77cd7f3254fc,
               (arg5_m92e679cf1e54b42e, arg6_m92e679cf1e54b42e) -> (arg7_m593810fcf79f2639, arg8_m593810fcf79f2639, arg9_m593810fcf79f2639) -> {
                  Optional<WalkTarget> local11_1_m593810fcf79f2639 = arg5_med1a77cd7f3254fc.tryGet(arg5_m92e679cf1e54b42e);
                  if (local11_1_m593810fcf79f2639.isPresent() && !arg3_m82f18c5bf14b1912) {
                     return false;
                  }

                  Vec3 local12_3_m593810fcf79f2639 = arg8_m593810fcf79f2639.position();
                  Vec3 local13_4_m593810fcf79f2639 = arg4_m82f18c5bf14b1912.apply(arg5_med1a77cd7f3254fc.get(arg6_m92e679cf1e54b42e));
                  if (!local12_3_m593810fcf79f2639.closerThan(local13_4_m593810fcf79f2639, arg2_m82f18c5bf14b1912)) {
                     return false;
                  }

                  if (local11_1_m593810fcf79f2639.isPresent() && local11_1_m593810fcf79f2639.get().getSpeedModifier() == arg1_m82f18c5bf14b1912) {
                     Vec3 local14_6_m593810fcf79f2639 = local11_1_m593810fcf79f2639.get().getTarget().currentPosition().subtract(local12_3_m593810fcf79f2639);
                     Vec3 local15_7_m593810fcf79f2639 = local13_4_m593810fcf79f2639.subtract(local12_3_m593810fcf79f2639);
                     if (local14_6_m593810fcf79f2639.dot(local15_7_m593810fcf79f2639) < 0.0) {
                        return false;
                     }
                  }

                  for (int local14_9_m593810fcf79f2639 = 0; local14_9_m593810fcf79f2639 < 10; local14_9_m593810fcf79f2639++) {
                     Vec3 local15_10_m593810fcf79f2639 = LandRandomPos.getPosAway(arg8_m593810fcf79f2639, 16, 7, local13_4_m593810fcf79f2639);
                     if (local15_10_m593810fcf79f2639 != null) {
                        arg5_m92e679cf1e54b42e.set(new WalkTarget(local15_10_m593810fcf79f2639, arg1_m82f18c5bf14b1912, 0));
                        break;
                     }
                  }

                  return true;
               }
            )
      );
   }

   public static BehaviorControl<PathfinderMob> pos(
      MemoryModuleType<BlockPos> arg0_m7ed3ce33e58435ba, float arg1_m7ed3ce33e58435ba, int arg2_m7ed3ce33e58435ba, boolean arg3_m7ed3ce33e58435ba
   ) {
      return create(arg0_m7ed3ce33e58435ba, arg1_m7ed3ce33e58435ba, arg2_m7ed3ce33e58435ba, arg3_m7ed3ce33e58435ba, Vec3::atBottomCenterOf);
   }
}
