package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class FlyingPathNavigation extends PathNavigation {
   @Override
   protected Vec3 getTempMobPos() {
      return this.mob.position();
   }

   @Override
   public Path createPath(Entity arg0_m6fe2d6d4f6aca4d5, int arg1_m6fe2d6d4f6aca4d5) {
      return this.createPath(arg0_m6fe2d6d4f6aca4d5.blockPosition(), arg1_m6fe2d6d4f6aca4d5);
   }

   @Override
   public void tick() {
      this.tick++;
      if (this.hasDelayedRecomputation) {
         this.recomputePath();
      }

      if (!this.isDone()) {
         if (this.canUpdatePath()) {
            this.followThePath();
         } else if (this.path != null && !this.path.isDone()) {
            Vec3 local1_3_m13d385d0aa813d0c = this.path.getNextEntityPos(this.mob);
            if (this.mob.getBlockX() == Mth.floor(local1_3_m13d385d0aa813d0c.x)
               && this.mob.getBlockY() == Mth.floor(local1_3_m13d385d0aa813d0c.y)
               && this.mob.getBlockZ() == Mth.floor(local1_3_m13d385d0aa813d0c.z)) {
               this.path.advance();
            }
         }

         DebugPackets.sendPathFindingPacket(this.level, this.mob, this.path, this.maxDistanceToWaypoint);
         if (!this.isDone()) {
            Vec3 local1_5_m13d385d0aa813d0c = this.path.getNextEntityPos(this.mob);
            this.mob
               .getMoveControl()
               .setWantedPosition(local1_5_m13d385d0aa813d0c.x, local1_5_m13d385d0aa813d0c.y, local1_5_m13d385d0aa813d0c.z, this.speedModifier);
         }
      }
   }

   @Override
   protected PathFinder createPathFinder(int arg0_md22fdaa5e6c996f5) {
      this.nodeEvaluator = new FlyNodeEvaluator();
      return new PathFinder(this.nodeEvaluator, arg0_md22fdaa5e6c996f5);
   }

   @Override
   public boolean isStableDestination(BlockPos arg0_m42157d6ff563d07d) {
      return this.level.getBlockState(arg0_m42157d6ff563d07d).entityCanStandOn(this.level, arg0_m42157d6ff563d07d, this.mob);
   }

   public FlyingPathNavigation(Mob arg0_mff8168a67450307f, Level arg1_mff8168a67450307f) {
      super(arg0_mff8168a67450307f, arg1_mff8168a67450307f);
   }

   @Override
   protected boolean canMoveDirectly(Vec3 arg0_m89b177ac5a62f871, Vec3 arg1_m89b177ac5a62f871) {
      return isClearForMovementBetween(this.mob, arg0_m89b177ac5a62f871, arg1_m89b177ac5a62f871, true);
   }

   @Override
   protected boolean canUpdatePath() {
      return this.canFloat() && this.mob.isInLiquid() || !this.mob.isPassenger();
   }

   public void setCanOpenDoors(boolean arg0_mfa7184edce1bff54) {
      this.nodeEvaluator.setCanOpenDoors(arg0_mfa7184edce1bff54);
   }
}
