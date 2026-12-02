package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public interface PositionTracker {
   boolean isVisibleBy(LivingEntity var1);

   BlockPos currentBlockPosition();

   Vec3 currentPosition();
}
