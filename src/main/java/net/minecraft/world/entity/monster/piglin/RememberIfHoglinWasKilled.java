package net.minecraft.world.entity.monster.piglin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.PiglinAi;

public class RememberIfHoglinWasKilled {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_mb2dbf6887626bd6b -> arg0_mb2dbf6887626bd6b.group(
               arg0_mb2dbf6887626bd6b.present(MemoryModuleType.ATTACK_TARGET), arg0_mb2dbf6887626bd6b.registered(MemoryModuleType.HUNTED_RECENTLY)
            )
            .apply(
               arg0_mb2dbf6887626bd6b,
               (arg1_m27d9e8125a0c2d2c, arg2_m27d9e8125a0c2d2c) -> (arg3_ma24d501d2874a7ce, arg4_ma24d501d2874a7ce, arg5_ma24d501d2874a7ce) -> {
                  LivingEntity local7_1_ma24d501d2874a7ce = arg0_mb2dbf6887626bd6b.get(arg1_m27d9e8125a0c2d2c);
                  if (local7_1_ma24d501d2874a7ce.getType() == EntityType.HOGLIN && local7_1_ma24d501d2874a7ce.isDeadOrDying()) {
                     arg2_m27d9e8125a0c2d2c.setWithExpiry(true, PiglinAi.TIME_BETWEEN_HUNTS.sample(arg4_ma24d501d2874a7ce.level().random));
                  }

                  return true;
               }
            )
      );
   }
}
