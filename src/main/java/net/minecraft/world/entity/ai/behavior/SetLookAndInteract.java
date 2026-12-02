package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

public class SetLookAndInteract {
   public static BehaviorControl<LivingEntity> create(EntityType<?> arg0_m66c381de7b5d36d5, int arg1_m66c381de7b5d36d5) {
      int local2_1_m66c381de7b5d36d5 = arg1_m66c381de7b5d36d5 * arg1_m66c381de7b5d36d5;
      return BehaviorBuilder.create(
         arg2_m4898f606744e6a81 -> arg2_m4898f606744e6a81.group(
               arg2_m4898f606744e6a81.registered(MemoryModuleType.LOOK_TARGET),
               arg2_m4898f606744e6a81.absent(MemoryModuleType.INTERACTION_TARGET),
               arg2_m4898f606744e6a81.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg2_m4898f606744e6a81,
               (arg3_mbc2838bed5fe184e, arg4_mbc2838bed5fe184e, arg5_mbc2838bed5fe184e) -> (arg6_m4d71b9680b4416cf, arg7_m4d71b9680b4416cf, arg8_m4d71b9680b4416cf) -> {
                  Optional<LivingEntity> local10_1_m4d71b9680b4416cf = arg2_m4898f606744e6a81.<NearestVisibleLivingEntities>get(arg5_mbc2838bed5fe184e)
                     .findClosest(
                        arg3_m7577595e3be6cfc9 -> arg3_m7577595e3be6cfc9.distanceToSqr(arg7_m4d71b9680b4416cf) <= local2_1_m66c381de7b5d36d5
                           && arg0_m66c381de7b5d36d5.equals(arg3_m7577595e3be6cfc9.getType())
                     );
                  if (local10_1_m4d71b9680b4416cf.isEmpty()) {
                     return false;
                  }

                  LivingEntity local11_3_m4d71b9680b4416cf = local10_1_m4d71b9680b4416cf.get();
                  arg4_mbc2838bed5fe184e.set(local11_3_m4d71b9680b4416cf);
                  arg3_mbc2838bed5fe184e.set(new EntityTracker(local11_3_m4d71b9680b4416cf, true));
                  return true;
               }
            )
      );
   }
}
