package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;

public class TryFindWaterGoal extends Goal {
   private final PathfinderMob mob;

   @Override
   public boolean canUse() {
      return this.mob.onGround() && !this.mob.level().getFluidState(this.mob.blockPosition()).is(FluidTags.WATER);
   }

   public TryFindWaterGoal(PathfinderMob var1) {
      this.mob = var1;
   }

   @Override
   public void start() {
      BlockPos var1 = null;

      for (BlockPos var3 : BlockPos.betweenClosed(
         Mth.floor(this.mob.getX() - 2.0),
         Mth.floor(this.mob.getY() - 2.0),
         Mth.floor(this.mob.getZ() - 2.0),
         Mth.floor(this.mob.getX() + 2.0),
         this.mob.getBlockY(),
         Mth.floor(this.mob.getZ() + 2.0)
      )) {
         if (this.mob.level().getFluidState(var3).is(FluidTags.WATER)) {
            var1 = var3;
            break;
         }
      }

      if (var1 != null) {
         this.mob.getMoveControl().setWantedPosition(var1.getX(), var1.getY(), var1.getZ(), 1.0);
      }
   }
}
