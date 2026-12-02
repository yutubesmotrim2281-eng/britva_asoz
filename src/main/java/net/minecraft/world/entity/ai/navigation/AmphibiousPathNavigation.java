package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class AmphibiousPathNavigation extends PathNavigation {
   public AmphibiousPathNavigation(Mob arg0_md78eee3f93068513, Level arg1_md78eee3f93068513) {
      super(arg0_md78eee3f93068513, arg1_md78eee3f93068513);
   }

   @Override
   protected boolean canMoveDirectly(Vec3 arg0_mf8434d3425b69d4a, Vec3 arg1_mf8434d3425b69d4a) {
      return this.mob.isInLiquid() ? isClearForMovementBetween(this.mob, arg0_mf8434d3425b69d4a, arg1_mf8434d3425b69d4a, false) : false;
   }

   @Override
   protected double getGroundY(Vec3 arg0_m15033e96109d188c) {
      return arg0_m15033e96109d188c.y;
   }

   @Override
   public void setCanFloat(boolean arg0_mdb8e0525b26fefc5) {
   }

   @Override
   protected boolean canUpdatePath() {
      return true;
   }

   @Override
   protected PathFinder createPathFinder(int arg0_mfb423d0ed3190f29) {
      this.nodeEvaluator = new AmphibiousNodeEvaluator(false);
      return new PathFinder(this.nodeEvaluator, arg0_mfb423d0ed3190f29);
   }

   @Override
   protected Vec3 getTempMobPos() {
      return new Vec3(this.mob.getX(), this.mob.getY(0.5), this.mob.getZ());
   }

   @Override
   public boolean isStableDestination(BlockPos arg0_m7d7834c291632464) {
      return !this.level.getBlockState(arg0_m7d7834c291632464.below()).isAir();
   }
}
