package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;

public class FollowOwnerGoal extends Goal {
   private final TamableAnimal tamable;
   @Nullable
   private LivingEntity owner;
   private final double speedModifier;
   private final PathNavigation navigation;
   private int timeToRecalcPath;
   private final float stopDistance;
   private final float startDistance;
   private float oldWaterCost;

   @Override
   public boolean canContinueToUse() {
      if (this.navigation.isDone()) {
         return false;
      } else {
         return this.tamable.unableToMoveToOwner() ? false : !(this.tamable.distanceToSqr(this.owner) <= this.stopDistance * this.stopDistance);
      }
   }

   public FollowOwnerGoal(TamableAnimal arg0_mb14814ba3959604b, double arg1_mb14814ba3959604b, float arg2_mb14814ba3959604b, float arg3_mb14814ba3959604b) {
      this.tamable = arg0_mb14814ba3959604b;
      this.speedModifier = arg1_mb14814ba3959604b;
      this.navigation = arg0_mb14814ba3959604b.getNavigation();
      this.startDistance = arg2_mb14814ba3959604b;
      this.stopDistance = arg3_mb14814ba3959604b;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      if (!(arg0_mb14814ba3959604b.getNavigation() instanceof GroundPathNavigation)
         && !(arg0_mb14814ba3959604b.getNavigation() instanceof FlyingPathNavigation)) {
         throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
      }
   }

   @Override
   public void tick() {
      boolean local1_1_mbd1d82271a543a49 = this.tamable.shouldTryTeleportToOwner();
      if (!local1_1_mbd1d82271a543a49) {
         this.tamable.getLookControl().setLookAt(this.owner, 10.0F, this.tamable.getMaxHeadXRot());
      }

      if (--this.timeToRecalcPath <= 0) {
         this.timeToRecalcPath = this.adjustedTickDelay(10);
         if (local1_1_mbd1d82271a543a49) {
            this.tamable.tryToTeleportToOwner();
         } else {
            this.navigation.moveTo(this.owner, this.speedModifier);
         }
      }
   }

   @Override
   public void stop() {
      this.owner = null;
      this.navigation.stop();
      this.tamable.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
   }

   @Override
   public void start() {
      this.timeToRecalcPath = 0;
      this.oldWaterCost = this.tamable.getPathfindingMalus(PathType.WATER);
      this.tamable.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   @Override
   public boolean canUse() {
      LivingEntity local1_1_md0e5122ea8fb47e5 = this.tamable.getOwner();
      if (local1_1_md0e5122ea8fb47e5 == null) {
         return false;
      }

      if (this.tamable.unableToMoveToOwner()) {
         return false;
      }

      if (this.tamable.distanceToSqr(local1_1_md0e5122ea8fb47e5) < this.startDistance * this.startDistance) {
         return false;
      }

      this.owner = local1_1_md0e5122ea8fb47e5;
      return true;
   }
}
