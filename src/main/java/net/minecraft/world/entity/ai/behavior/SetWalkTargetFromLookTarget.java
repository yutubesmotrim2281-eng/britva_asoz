package net.minecraft.world.entity.ai.behavior;

import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class SetWalkTargetFromLookTarget {
   public static OneShot<LivingEntity> create(
      Predicate<LivingEntity> arg0_me3ed603abd9549e7, Function<LivingEntity, Float> arg1_me3ed603abd9549e7, int arg2_me3ed603abd9549e7
   ) {
      return BehaviorBuilder.create(
         arg3_m4ef1a31bc3ae7cea -> arg3_m4ef1a31bc3ae7cea.group(
               arg3_m4ef1a31bc3ae7cea.absent(MemoryModuleType.WALK_TARGET), arg3_m4ef1a31bc3ae7cea.present(MemoryModuleType.LOOK_TARGET)
            )
            .apply(
               arg3_m4ef1a31bc3ae7cea,
               (arg4_ma3e77f6231a95ef0, arg5_ma3e77f6231a95ef0) -> (arg6_m19311dfc631b8bf9, arg7_m19311dfc631b8bf9, arg8_m19311dfc631b8bf9) -> {
                  if (!arg0_me3ed603abd9549e7.test(arg7_m19311dfc631b8bf9)) {
                     return false;
                  }

                  arg4_ma3e77f6231a95ef0.set(
                     new WalkTarget(
                        arg3_m4ef1a31bc3ae7cea.get(arg5_ma3e77f6231a95ef0), arg1_me3ed603abd9549e7.apply(arg7_m19311dfc631b8bf9), arg2_me3ed603abd9549e7
                     )
                  );
                  return true;
               }
            )
      );
   }

   public static OneShot<LivingEntity> create(float arg0_mc3853fc0c4f6eed1, int arg1_mc3853fc0c4f6eed1) {
      return create(arg0_ma8a95ea3fecac311 -> true, arg1_mae6c5cc69aea817d -> arg0_mc3853fc0c4f6eed1, arg1_mc3853fc0c4f6eed1);
   }
}
