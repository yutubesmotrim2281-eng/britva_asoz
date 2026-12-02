package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

public class SetEntityLookTarget {
   public static OneShot<LivingEntity> create(Predicate<LivingEntity> arg0_mbb8ce9793def6784, float arg1_mbb8ce9793def6784) {
      float local2_1_mbb8ce9793def6784 = arg1_mbb8ce9793def6784 * arg1_mbb8ce9793def6784;
      return BehaviorBuilder.create(
         arg2_mec75cd95de67b6e1 -> arg2_mec75cd95de67b6e1.group(
               arg2_mec75cd95de67b6e1.absent(MemoryModuleType.LOOK_TARGET), arg2_mec75cd95de67b6e1.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg2_mec75cd95de67b6e1,
               (arg3_mf3acafb2e71315b7, arg4_mf3acafb2e71315b7) -> (arg5_m840028fdeba8bad2, arg6_m840028fdeba8bad2, arg7_m840028fdeba8bad2) -> {
                  Optional<LivingEntity> local9_1_m840028fdeba8bad2 = arg2_mec75cd95de67b6e1.<NearestVisibleLivingEntities>get(arg4_mf3acafb2e71315b7)
                     .findClosest(
                        arg0_mbb8ce9793def6784.and(
                           arg2_m7c969220bc784d7a -> arg2_m7c969220bc784d7a.distanceToSqr(arg6_m840028fdeba8bad2) <= local2_1_mbb8ce9793def6784
                              && !arg6_m840028fdeba8bad2.hasPassenger(arg2_m7c969220bc784d7a)
                        )
                     );
                  if (local9_1_m840028fdeba8bad2.isEmpty()) {
                     return false;
                  }

                  arg3_mf3acafb2e71315b7.set(new EntityTracker(local9_1_m840028fdeba8bad2.get(), true));
                  return true;
               }
            )
      );
   }

   public static OneShot<LivingEntity> create(float arg0_m36e6ff42c86d7de6) {
      return create(arg0_mf370f6ccb5b531b5 -> true, arg0_m36e6ff42c86d7de6);
   }

   public static BehaviorControl<LivingEntity> create(MobCategory arg0_mdd8cf42593c23f8f, float arg1_mdd8cf42593c23f8f) {
      return create(arg1_m0351e32796d15f74 -> arg0_mdd8cf42593c23f8f.equals(arg1_m0351e32796d15f74.getType().getCategory()), arg1_mdd8cf42593c23f8f);
   }

   public static OneShot<LivingEntity> create(EntityType<?> arg0_me77de70c45caafa7, float arg1_me77de70c45caafa7) {
      return create(arg1_m5d900690ddc3ca15 -> arg0_me77de70c45caafa7.equals(arg1_m5d900690ddc3ca15.getType()), arg1_me77de70c45caafa7);
   }
}
