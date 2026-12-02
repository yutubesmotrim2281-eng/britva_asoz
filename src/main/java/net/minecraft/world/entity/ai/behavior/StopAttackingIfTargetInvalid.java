package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class StopAttackingIfTargetInvalid {
   private static final int TIMEOUT_TO_GET_WITHIN_ATTACK_RANGE = 200;

   private static boolean isTiredOfTryingToReachTarget(LivingEntity arg0_m6c34fb3e2ea59dd8, Optional<Long> arg1_m6c34fb3e2ea59dd8) {
      return arg1_m6c34fb3e2ea59dd8.isPresent() && arg0_m6c34fb3e2ea59dd8.level().getGameTime() - arg1_m6c34fb3e2ea59dd8.get() > 200L;
   }

   public static <E extends Mob> BehaviorControl<E> create(StopAttackingIfTargetInvalid.TargetErasedCallback<E> arg0_m24a2819698cda6f6) {
      return create((arg0_me5c5409e009e0c6a, arg1_me5c5409e009e0c6a) -> false, arg0_m24a2819698cda6f6, true);
   }

   public static <E extends Mob> BehaviorControl<E> create() {
      return create(
         (arg0_m6602745c19e40344, arg1_m6602745c19e40344) -> false, (arg0_meec167c8b06069ea, arg1_meec167c8b06069ea, arg2_meec167c8b06069ea) -> {}, true
      );
   }

   public static <E extends Mob> BehaviorControl<E> create(
      StopAttackingIfTargetInvalid.StopAttackCondition arg0_mbb83d4321dada675,
      StopAttackingIfTargetInvalid.TargetErasedCallback<E> arg1_mbb83d4321dada675,
      boolean arg2_mbb83d4321dada675
   ) {
      return BehaviorBuilder.create(
         arg3_m65c0ec330a4c8964 -> arg3_m65c0ec330a4c8964.group(
               arg3_m65c0ec330a4c8964.present(MemoryModuleType.ATTACK_TARGET), arg3_m65c0ec330a4c8964.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            )
            .apply(
               arg3_m65c0ec330a4c8964,
               (arg4_m9e21e1b079235904, arg5_m9e21e1b079235904) -> (arg6_m949d49d46698c5a9, arg7_m949d49d46698c5a9, arg8_m949d49d46698c5a9) -> {
                  LivingEntity local10_1_m949d49d46698c5a9 = arg3_m65c0ec330a4c8964.get(arg4_m9e21e1b079235904);
                  if (arg7_m949d49d46698c5a9.canAttack(local10_1_m949d49d46698c5a9)
                     && (
                        !arg2_mbb83d4321dada675 || !isTiredOfTryingToReachTarget(arg7_m949d49d46698c5a9, arg3_m65c0ec330a4c8964.tryGet(arg5_m9e21e1b079235904))
                     )
                     && local10_1_m949d49d46698c5a9.isAlive()
                     && local10_1_m949d49d46698c5a9.level() == arg7_m949d49d46698c5a9.level()
                     && !arg0_mbb83d4321dada675.test(arg6_m949d49d46698c5a9, local10_1_m949d49d46698c5a9)) {
                     return true;
                  }

                  arg1_mbb83d4321dada675.accept(arg6_m949d49d46698c5a9, arg7_m949d49d46698c5a9, local10_1_m949d49d46698c5a9);
                  arg4_m9e21e1b079235904.erase();
                  return true;
               }
            )
      );
   }

   public static <E extends Mob> BehaviorControl<E> create(StopAttackingIfTargetInvalid.StopAttackCondition arg0_m6b77e6efae66c014) {
      return create(arg0_m6b77e6efae66c014, (arg0_m3d8bcf2e1fcb81b0, arg1_m3d8bcf2e1fcb81b0, arg2_m3d8bcf2e1fcb81b0) -> {}, true);
   }

   @FunctionalInterface
   public interface StopAttackCondition {
      boolean test(ServerLevel var1, LivingEntity var2);
   }

   @FunctionalInterface
   public interface TargetErasedCallback<E> {
      void accept(ServerLevel var1, E var2, LivingEntity var3);
   }
}
