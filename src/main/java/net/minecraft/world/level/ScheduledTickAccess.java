package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;

public interface ScheduledTickAccess {
   default void scheduleTick(BlockPos arg0_m876ed0523081d911, Fluid arg1_m876ed0523081d911, int arg2_m876ed0523081d911, TickPriority arg3_m876ed0523081d911) {
      this.getFluidTicks().schedule(this.createTick(arg0_m876ed0523081d911, arg1_m876ed0523081d911, arg2_m876ed0523081d911, arg3_m876ed0523081d911));
   }

   default void scheduleTick(BlockPos arg0_m494f4c089cc602d3, Block arg1_m494f4c089cc602d3, int arg2_m494f4c089cc602d3) {
      this.getBlockTicks().schedule(this.createTick(arg0_m494f4c089cc602d3, arg1_m494f4c089cc602d3, arg2_m494f4c089cc602d3));
   }

   <T> ScheduledTick<T> createTick(BlockPos var1, T var2, int var3);

   default void scheduleTick(BlockPos arg0_m340c78be97d9471d, Block arg1_m340c78be97d9471d, int arg2_m340c78be97d9471d, TickPriority arg3_m340c78be97d9471d) {
      this.getBlockTicks().schedule(this.createTick(arg0_m340c78be97d9471d, arg1_m340c78be97d9471d, arg2_m340c78be97d9471d, arg3_m340c78be97d9471d));
   }

   LevelTickAccess<Block> getBlockTicks();

   LevelTickAccess<Fluid> getFluidTicks();

   <T> ScheduledTick<T> createTick(BlockPos var1, T var2, int var3, TickPriority var4);

   default void scheduleTick(BlockPos arg0_m5d5c9dba43f6a36c, Fluid arg1_m5d5c9dba43f6a36c, int arg2_m5d5c9dba43f6a36c) {
      this.getFluidTicks().schedule(this.createTick(arg0_m5d5c9dba43f6a36c, arg1_m5d5c9dba43f6a36c, arg2_m5d5c9dba43f6a36c));
   }
}
