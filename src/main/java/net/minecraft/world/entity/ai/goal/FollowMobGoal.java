package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;

public class FollowMobGoal extends Goal {
   private final Mob mob;
   private final Predicate<Mob> followPredicate;
   @Nullable
   private Mob followingMob;
   private final double speedModifier;
   private final PathNavigation navigation;
   private int timeToRecalcPath;
   private final float stopDistance;
   private float oldWaterCost;
   private final float areaSize;

   @Override
   public boolean canContinueToUse() {
      return this.followingMob != null && !this.navigation.isDone() && this.mob.distanceToSqr(this.followingMob) > this.stopDistance * this.stopDistance;
   }

   @Override
   public void tick() {
      if (this.followingMob != null && !this.mob.isLeashed()) {
         this.mob.getLookControl().setLookAt(this.followingMob, 10.0F, this.mob.getMaxHeadXRot());
         if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);
            double local1_1_mf0b2a37eb2ec2eb5 = this.mob.getX() - this.followingMob.getX();
            double local3_2_mf0b2a37eb2ec2eb5 = this.mob.getY() - this.followingMob.getY();
            double local5_3_mf0b2a37eb2ec2eb5 = this.mob.getZ() - this.followingMob.getZ();
            double local7_4_mf0b2a37eb2ec2eb5 = local1_1_mf0b2a37eb2ec2eb5 * local1_1_mf0b2a37eb2ec2eb5
               + local3_2_mf0b2a37eb2ec2eb5 * local3_2_mf0b2a37eb2ec2eb5
               + local5_3_mf0b2a37eb2ec2eb5 * local5_3_mf0b2a37eb2ec2eb5;
            if (!(local7_4_mf0b2a37eb2ec2eb5 <= this.stopDistance * this.stopDistance)) {
               this.navigation.moveTo(this.followingMob, this.speedModifier);
            } else {
               this.navigation.stop();
               LookControl local9_6_mf0b2a37eb2ec2eb5 = this.followingMob.getLookControl();
               if (local7_4_mf0b2a37eb2ec2eb5 <= this.stopDistance
                  || local9_6_mf0b2a37eb2ec2eb5.getWantedX() == this.mob.getX()
                     && local9_6_mf0b2a37eb2ec2eb5.getWantedY() == this.mob.getY()
                     && local9_6_mf0b2a37eb2ec2eb5.getWantedZ() == this.mob.getZ()) {
                  double local10_8_mf0b2a37eb2ec2eb5 = this.followingMob.getX() - this.mob.getX();
                  double local12_9_mf0b2a37eb2ec2eb5 = this.followingMob.getZ() - this.mob.getZ();
                  this.navigation
                     .moveTo(this.mob.getX() - local10_8_mf0b2a37eb2ec2eb5, this.mob.getY(), this.mob.getZ() - local12_9_mf0b2a37eb2ec2eb5, this.speedModifier);
               }
            }
         }
      }
   }

   @Override
   public boolean canUse() {
      List<Mob> local1_1_m5210ae8b19bcf462 = this.mob
         .level()
         .getEntitiesOfClass(Mob.class, this.mob.getBoundingBox().inflate(this.areaSize), this.followPredicate);
      if (!local1_1_m5210ae8b19bcf462.isEmpty()) {
         for (Mob local3_3_m5210ae8b19bcf462 : local1_1_m5210ae8b19bcf462) {
            if (!local3_3_m5210ae8b19bcf462.isInvisible()) {
               this.followingMob = local3_3_m5210ae8b19bcf462;
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void start() {
      this.timeToRecalcPath = 0;
      this.oldWaterCost = this.mob.getPathfindingMalus(PathType.WATER);
      this.mob.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   public FollowMobGoal(Mob arg0_ma8914b7435393b1b, double arg1_ma8914b7435393b1b, float arg2_ma8914b7435393b1b, float arg3_ma8914b7435393b1b) {
      this.mob = arg0_ma8914b7435393b1b;
      this.followPredicate = arg1_m4c651be715dade13 -> arg1_m4c651be715dade13 != null && arg0_ma8914b7435393b1b.getClass() != arg1_m4c651be715dade13.getClass();
      this.speedModifier = arg1_ma8914b7435393b1b;
      this.navigation = arg0_ma8914b7435393b1b.getNavigation();
      this.stopDistance = arg2_ma8914b7435393b1b;
      this.areaSize = arg3_ma8914b7435393b1b;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      if (!(arg0_ma8914b7435393b1b.getNavigation() instanceof GroundPathNavigation)
         && !(arg0_ma8914b7435393b1b.getNavigation() instanceof FlyingPathNavigation)) {
         throw new IllegalArgumentException("Unsupported mob type for FollowMobGoal");
      }
   }

   @Override
   public void stop() {
      this.followingMob = null;
      this.navigation.stop();
      this.mob.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
   }
}
