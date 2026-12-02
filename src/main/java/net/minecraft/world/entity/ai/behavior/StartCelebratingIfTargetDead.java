package net.minecraft.world.entity.ai.behavior;

import java.util.function.BiPredicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.GameRules;

public class StartCelebratingIfTargetDead {
   public static BehaviorControl<LivingEntity> create(int arg0_m02d31d3a76ce52cf, BiPredicate<LivingEntity, LivingEntity> arg1_m02d31d3a76ce52cf) {
      return BehaviorBuilder.create(
         arg2_m6adfa0eddf533e10 -> arg2_m6adfa0eddf533e10.group(
               arg2_m6adfa0eddf533e10.present(MemoryModuleType.ATTACK_TARGET),
               arg2_m6adfa0eddf533e10.registered(MemoryModuleType.ANGRY_AT),
               arg2_m6adfa0eddf533e10.absent(MemoryModuleType.CELEBRATE_LOCATION),
               arg2_m6adfa0eddf533e10.registered(MemoryModuleType.DANCING)
            )
            .apply(
               arg2_m6adfa0eddf533e10,
               (arg3_m6088681fef233179, arg4_m6088681fef233179, arg5_m6088681fef233179, arg6_m6088681fef233179) -> (arg7_m9d12a1849b00afea, arg8_m9d12a1849b00afea, arg9_m9d12a1849b00afea) -> {
                  LivingEntity local11_1_m9d12a1849b00afea = arg2_m6adfa0eddf533e10.get(arg3_m6088681fef233179);
                  if (!local11_1_m9d12a1849b00afea.isDeadOrDying()) {
                     return false;
                  }

                  if (arg1_m02d31d3a76ce52cf.test(arg8_m9d12a1849b00afea, local11_1_m9d12a1849b00afea)) {
                     arg6_m6088681fef233179.setWithExpiry(true, arg0_m02d31d3a76ce52cf);
                  }

                  arg5_m6088681fef233179.setWithExpiry(local11_1_m9d12a1849b00afea.blockPosition(), arg0_m02d31d3a76ce52cf);
                  if (local11_1_m9d12a1849b00afea.getType() != EntityType.PLAYER
                     || arg7_m9d12a1849b00afea.getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS)) {
                     arg3_m6088681fef233179.erase();
                     arg4_m6088681fef233179.erase();
                  }

                  return true;
               }
            )
      );
   }
}
