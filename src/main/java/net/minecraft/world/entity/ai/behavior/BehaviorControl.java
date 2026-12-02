package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public interface BehaviorControl<E extends LivingEntity> {
   void doStop(ServerLevel var1, E var2, long var3);

   boolean tryStart(ServerLevel var1, E var2, long var3);

   Behavior.Status getStatus();

   String debugString();

   void tickOrStop(ServerLevel var1, E var2, long var3);
}
