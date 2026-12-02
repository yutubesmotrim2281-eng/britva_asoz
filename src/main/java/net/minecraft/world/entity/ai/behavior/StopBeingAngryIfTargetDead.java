package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.GameRules;

public class StopBeingAngryIfTargetDead {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m8b598c9fca7ea14c -> arg0_m8b598c9fca7ea14c.group(arg0_m8b598c9fca7ea14c.present(MemoryModuleType.ANGRY_AT))
            .apply(
               arg0_m8b598c9fca7ea14c,
               arg1_m9309ac4d14d4d690 -> (arg2_m79557b513cbad37e, arg3_m79557b513cbad37e, arg4_m79557b513cbad37e) -> {
                  Optional.ofNullable(arg2_m79557b513cbad37e.getEntity(arg0_m8b598c9fca7ea14c.get(arg1_m9309ac4d14d4d690)))
                     .map(
                        arg0_m68f455d9bcaf553f -> arg0_m68f455d9bcaf553f instanceof LivingEntity local1_1_m68f455d9bcaf553f ? local1_1_m68f455d9bcaf553f : null
                     )
                     .filter(LivingEntity::isDeadOrDying)
                     .filter(
                        arg1_m0b3b289679f0a074 -> arg1_m0b3b289679f0a074.getType() != EntityType.PLAYER
                           || arg2_m79557b513cbad37e.getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS)
                     )
                     .ifPresent(arg1_m74c1c6e2c0c5ef4d -> arg1_m9309ac4d14d4d690.erase());
                  return true;
               }
            )
      );
   }
}
