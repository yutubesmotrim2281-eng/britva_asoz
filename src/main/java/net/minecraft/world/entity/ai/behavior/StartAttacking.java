package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class StartAttacking {
   public static <E extends Mob> BehaviorControl<E> create(
      StartAttacking.StartAttackingCondition<E> arg0_md65cc9820c4600d4, StartAttacking.TargetFinder<E> arg1_md65cc9820c4600d4
   ) {
      return BehaviorBuilder.create(
         arg2_m092b01f6062d69a0 -> arg2_m092b01f6062d69a0.group(
               arg2_m092b01f6062d69a0.absent(MemoryModuleType.ATTACK_TARGET), arg2_m092b01f6062d69a0.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            )
            .apply(
               arg2_m092b01f6062d69a0,
               (arg2_mdc5281e7e45a11a7, arg3_mdc5281e7e45a11a7) -> (arg4_m3958b8d02c8e2dcb, arg5_m3958b8d02c8e2dcb, arg6_m3958b8d02c8e2dcb) -> {
                  if (!arg0_md65cc9820c4600d4.test(arg4_m3958b8d02c8e2dcb, arg5_m3958b8d02c8e2dcb)) {
                     return false;
                  }

                  Optional<? extends LivingEntity> local8_2_m3958b8d02c8e2dcb = arg1_md65cc9820c4600d4.get(arg4_m3958b8d02c8e2dcb, arg5_m3958b8d02c8e2dcb);
                  if (local8_2_m3958b8d02c8e2dcb.isEmpty()) {
                     return false;
                  }

                  LivingEntity local9_4_m3958b8d02c8e2dcb = local8_2_m3958b8d02c8e2dcb.get();
                  if (!arg5_m3958b8d02c8e2dcb.canAttack(local9_4_m3958b8d02c8e2dcb)) {
                     return false;
                  }

                  arg2_mdc5281e7e45a11a7.set(local9_4_m3958b8d02c8e2dcb);
                  arg3_mdc5281e7e45a11a7.erase();
                  return true;
               }
            )
      );
   }

   public static <E extends Mob> BehaviorControl<E> create(StartAttacking.TargetFinder<E> arg0_me5c659505b90a2b2) {
      return create((arg0_m5831a97582cea701, arg1_m5831a97582cea701) -> true, arg0_me5c659505b90a2b2);
   }

   @FunctionalInterface
   public interface StartAttackingCondition<E> {
      boolean test(ServerLevel var1, E var2);
   }

   @FunctionalInterface
   public interface TargetFinder<E> {
      Optional<? extends LivingEntity> get(ServerLevel var1, E var2);
   }
}
