package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class SocializeAtBell {
   private static final float SPEED_MODIFIER = 0.3F;

   public static OneShot<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m6192c6210b270437 -> arg0_m6192c6210b270437.group(
               arg0_m6192c6210b270437.registered(MemoryModuleType.WALK_TARGET),
               arg0_m6192c6210b270437.registered(MemoryModuleType.LOOK_TARGET),
               arg0_m6192c6210b270437.present(MemoryModuleType.MEETING_POINT),
               arg0_m6192c6210b270437.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES),
               arg0_m6192c6210b270437.absent(MemoryModuleType.INTERACTION_TARGET)
            )
            .apply(
               arg0_m6192c6210b270437,
               (arg1_m1dc3bc83e60eb407, arg2_m1dc3bc83e60eb407, arg3_m1dc3bc83e60eb407, arg4_m1dc3bc83e60eb407, arg5_m1dc3bc83e60eb407) -> (arg6_mf964db1c05dd1363, arg7_mf964db1c05dd1363, arg8_mf964db1c05dd1363) -> {
                  GlobalPos local10_1_mf964db1c05dd1363 = arg0_m6192c6210b270437.get(arg3_m1dc3bc83e60eb407);
                  NearestVisibleLivingEntities local11_2_mf964db1c05dd1363 = arg0_m6192c6210b270437.get(arg4_m1dc3bc83e60eb407);
                  if (arg6_mf964db1c05dd1363.getRandom().nextInt(100) == 0
                     && arg6_mf964db1c05dd1363.dimension() == local10_1_mf964db1c05dd1363.dimension()
                     && local10_1_mf964db1c05dd1363.pos().closerToCenterThan(arg7_mf964db1c05dd1363.position(), 4.0)
                     && local11_2_mf964db1c05dd1363.contains(arg0_meb4f0c091abd2277 -> EntityType.VILLAGER.equals(arg0_meb4f0c091abd2277.getType()))) {
                     local11_2_mf964db1c05dd1363.findClosest(
                           arg1_m75921a2ccb488df3 -> EntityType.VILLAGER.equals(arg1_m75921a2ccb488df3.getType())
                              && arg1_m75921a2ccb488df3.distanceToSqr(arg7_mf964db1c05dd1363) <= 32.0
                        )
                        .ifPresent(arg3_mf579b2067d615f42 -> {
                           arg5_m1dc3bc83e60eb407.set(arg3_mf579b2067d615f42);
                           arg2_m1dc3bc83e60eb407.set(new EntityTracker(arg3_mf579b2067d615f42, true));
                           arg1_m1dc3bc83e60eb407.set(new WalkTarget(new EntityTracker(arg3_mf579b2067d615f42, false), 0.3F, 1));
                        });
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
