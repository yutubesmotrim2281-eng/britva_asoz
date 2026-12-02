package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class SetWalkTargetFromAttackTargetIfTargetOutOfReach {
   private static final int PROJECTILE_ATTACK_RANGE_BUFFER = 1;

   public static BehaviorControl<Mob> create(Function<LivingEntity, Float> arg0_m60a8bbcefe402f0f) {
      return BehaviorBuilder.create(
         arg1_m0deaefe4f2c53d4e -> arg1_m0deaefe4f2c53d4e.group(
               arg1_m0deaefe4f2c53d4e.registered(MemoryModuleType.WALK_TARGET),
               arg1_m0deaefe4f2c53d4e.registered(MemoryModuleType.LOOK_TARGET),
               arg1_m0deaefe4f2c53d4e.present(MemoryModuleType.ATTACK_TARGET),
               arg1_m0deaefe4f2c53d4e.registered(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg1_m0deaefe4f2c53d4e,
               (arg2_m45eccf1edd6381b5, arg3_m45eccf1edd6381b5, arg4_m45eccf1edd6381b5, arg5_m45eccf1edd6381b5) -> (arg6_m5d99b469983e1b84, arg7_m5d99b469983e1b84, arg8_m5d99b469983e1b84) -> {
                  LivingEntity local10_1_m5d99b469983e1b84 = arg1_m0deaefe4f2c53d4e.get(arg4_m45eccf1edd6381b5);
                  Optional<NearestVisibleLivingEntities> local11_2_m5d99b469983e1b84 = arg1_m0deaefe4f2c53d4e.tryGet(arg5_m45eccf1edd6381b5);
                  if (local11_2_m5d99b469983e1b84.isPresent()
                     && local11_2_m5d99b469983e1b84.get().contains(local10_1_m5d99b469983e1b84)
                     && BehaviorUtils.isWithinAttackRange(arg7_m5d99b469983e1b84, local10_1_m5d99b469983e1b84, 1)) {
                     arg2_m45eccf1edd6381b5.erase();
                  } else {
                     arg3_m45eccf1edd6381b5.set(new EntityTracker(local10_1_m5d99b469983e1b84, true));
                     arg2_m45eccf1edd6381b5.set(
                        new WalkTarget(new EntityTracker(local10_1_m5d99b469983e1b84, false), arg0_m60a8bbcefe402f0f.apply(arg7_m5d99b469983e1b84), 0)
                     );
                  }

                  return true;
               }
            )
      );
   }

   public static BehaviorControl<Mob> create(float arg0_m8f10647c88ed021a) {
      return create(arg1_m13b9c66a43b7510d -> arg0_m8f10647c88ed021a);
   }
}
