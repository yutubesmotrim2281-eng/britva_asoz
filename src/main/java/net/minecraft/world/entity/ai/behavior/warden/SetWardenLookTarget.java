package net.minecraft.world.entity.ai.behavior.warden;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class SetWardenLookTarget {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m1caef1b30d640be1 -> arg0_m1caef1b30d640be1.group(
               arg0_m1caef1b30d640be1.registered(MemoryModuleType.LOOK_TARGET),
               arg0_m1caef1b30d640be1.registered(MemoryModuleType.DISTURBANCE_LOCATION),
               arg0_m1caef1b30d640be1.registered(MemoryModuleType.ROAR_TARGET),
               arg0_m1caef1b30d640be1.absent(MemoryModuleType.ATTACK_TARGET)
            )
            .apply(
               arg0_m1caef1b30d640be1,
               (arg1_m52fbef5fbb1b9090, arg2_m52fbef5fbb1b9090, arg3_m52fbef5fbb1b9090, arg4_m52fbef5fbb1b9090) -> (arg4_m26f16823f340d084, arg5_m26f16823f340d084, arg6_m26f16823f340d084) -> {
                  Optional<BlockPos> local8_1_m26f16823f340d084 = arg0_m1caef1b30d640be1.<LivingEntity>tryGet(arg3_m52fbef5fbb1b9090)
                     .map(Entity::blockPosition)
                     .or(() -> arg0_m1caef1b30d640be1.tryGet(arg2_m52fbef5fbb1b9090));
                  if (local8_1_m26f16823f340d084.isEmpty()) {
                     return false;
                  }

                  arg1_m52fbef5fbb1b9090.set(new BlockPosTracker(local8_1_m26f16823f340d084.get()));
                  return true;
               }
            )
      );
   }
}
