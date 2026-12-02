package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class WaterBoundPathNavigation extends PathNavigation {
   private boolean allowBreaching;

   @Override
   protected boolean canMoveDirectly(Vec3 arg0_m89e5d552ebcaf652, Vec3 arg1_m89e5d552ebcaf652) {
      return isClearForMovementBetween(this.mob, arg0_m89e5d552ebcaf652, arg1_m89e5d552ebcaf652, false);
   }

   public WaterBoundPathNavigation(Mob arg0_m1588a274cea6f1a3, Level arg1_m1588a274cea6f1a3) {
      super(arg0_m1588a274cea6f1a3, arg1_m1588a274cea6f1a3);
   }

   @Override
   protected boolean canUpdatePath() {
      return this.allowBreaching || this.mob.isInLiquid();
   }

   @Override
   public boolean isStableDestination(BlockPos arg0_m0c789f9f1af37b05) {
      return !this.level.getBlockState(arg0_m0c789f9f1af37b05).isSolidRender();
   }

   @Override
   protected double getGroundY(Vec3 arg0_mc9609ff190674cd7) {
      return arg0_mc9609ff190674cd7.y;
   }

   @Override
   public void setCanFloat(boolean arg0_m9d12e9ebd37dc1a2) {
   }

   @Override
   protected Vec3 getTempMobPos() {
      return new Vec3(this.mob.getX(), this.mob.getY(0.5), this.mob.getZ());
   }

   @Override
   protected PathFinder createPathFinder(int arg0_m1849f0dfd8d369dc) {
      this.allowBreaching = this.mob.getType() == EntityType.DOLPHIN;
      this.nodeEvaluator = new SwimNodeEvaluator(this.allowBreaching);
      this.nodeEvaluator.setCanPassDoors(false);
      return new PathFinder(this.nodeEvaluator, arg0_m1849f0dfd8d369dc);
   }
}
