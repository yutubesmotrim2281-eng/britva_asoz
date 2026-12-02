package net.minecraft.world.entity.monster.breeze;

import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class ShootWhenStuck extends Behavior<Breeze> {
   public ShootWhenStuck() {
      super(
         Map.of(
            MemoryModuleType.ATTACK_TARGET,
            MemoryStatus.VALUE_PRESENT,
            MemoryModuleType.BREEZE_JUMP_INHALING,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_JUMP_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.BREEZE_SHOOT,
            MemoryStatus.VALUE_ABSENT
         )
      );
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m4e383e52fe36a891, Breeze arg1_m4e383e52fe36a891) {
      return arg1_m4e383e52fe36a891.isPassenger() || arg1_m4e383e52fe36a891.isInWater() || arg1_m4e383e52fe36a891.getEffect(MobEffects.LEVITATION) != null;
   }

   protected void start(ServerLevel arg0_me04ee244988d3851, Breeze arg1_me04ee244988d3851, long arg2_me04ee244988d3851) {
      arg1_me04ee244988d3851.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 60L);
   }

   protected boolean canStillUse(ServerLevel arg0_m45eb8c26a29e8fae, Breeze arg1_m45eb8c26a29e8fae, long arg2_m45eb8c26a29e8fae) {
      return false;
   }
}
