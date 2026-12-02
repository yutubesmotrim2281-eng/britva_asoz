package net.minecraft.world.ticks;

import java.util.function.Function;
import net.minecraft.core.BlockPos;

public class WorldGenTickAccess<T> implements LevelTickAccess<T> {
   private final Function<BlockPos, TickContainerAccess<T>> containerGetter;

   @Override
   public int count() {
      return 0;
   }

   @Override
   public boolean willTickThisTick(BlockPos var1, T var2) {
      return false;
   }

   @Override
   public void schedule(ScheduledTick<T> var1) {
      this.containerGetter.apply(var1.pos()).schedule(var1);
   }

   public WorldGenTickAccess(Function<BlockPos, TickContainerAccess<T>> var1) {
      this.containerGetter = var1;
   }

   @Override
   public boolean hasScheduledTick(BlockPos var1, T var2) {
      return this.containerGetter.apply(var1).hasScheduledTick(var1, (T)var2);
   }
}
