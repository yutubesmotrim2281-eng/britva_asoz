package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

public interface TickAccess<T> {
   boolean hasScheduledTick(BlockPos var1, T var2);

   void schedule(ScheduledTick<T> var1);

   int count();
}
