package net.minecraft.world.entity.ai.goal.target;

import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.scores.Team;

public abstract class TargetGoal extends Goal {
   private static final int EMPTY_REACH_CACHE = 0;
   private static final int CAN_REACH_CACHE = 1;
   private static final int CANT_REACH_CACHE = 2;
   protected final Mob mob;
   protected final boolean mustSee;
   private final boolean mustReach;
   private int reachCache;
   private int reachCacheTime;
   private int unseenTicks;
   @Nullable
   protected LivingEntity targetMob;
   protected int unseenMemoryTicks = 60;

   public TargetGoal(Mob arg0_mbbe303bac3c975d3, boolean arg1_mbbe303bac3c975d3, boolean arg2_mbbe303bac3c975d3) {
      this.mob = arg0_mbbe303bac3c975d3;
      this.mustSee = arg1_mbbe303bac3c975d3;
      this.mustReach = arg2_mbbe303bac3c975d3;
   }

   protected double getFollowDistance() {
      return this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
   }

   @Override
   public boolean canContinueToUse() {
      LivingEntity local1_1_m3d655ef06c577919 = this.mob.getTarget();
      if (local1_1_m3d655ef06c577919 == null) {
         local1_1_m3d655ef06c577919 = this.targetMob;
      }

      if (local1_1_m3d655ef06c577919 == null) {
         return false;
      }

      if (!this.mob.canAttack(local1_1_m3d655ef06c577919)) {
         return false;
      }

      Team local2_5_m3d655ef06c577919 = this.mob.getTeam();
      Team local3_6_m3d655ef06c577919 = local1_1_m3d655ef06c577919.getTeam();
      if (local2_5_m3d655ef06c577919 != null && local3_6_m3d655ef06c577919 == local2_5_m3d655ef06c577919) {
         return false;
      }

      double local4_8_m3d655ef06c577919 = this.getFollowDistance();
      if (this.mob.distanceToSqr(local1_1_m3d655ef06c577919) > local4_8_m3d655ef06c577919 * local4_8_m3d655ef06c577919) {
         return false;
      }

      if (this.mustSee) {
         if (this.mob.getSensing().hasLineOfSight(local1_1_m3d655ef06c577919)) {
            this.unseenTicks = 0;
         } else if (++this.unseenTicks > reducedTickDelay(this.unseenMemoryTicks)) {
            return false;
         }
      }

      this.mob.setTarget(local1_1_m3d655ef06c577919);
      return true;
   }

   private boolean canReach(LivingEntity arg0_m93d0a90cc8045251) {
      this.reachCacheTime = reducedTickDelay(10 + this.mob.getRandom().nextInt(5));
      Path local2_1_m93d0a90cc8045251 = this.mob.getNavigation().createPath(arg0_m93d0a90cc8045251, 0);
      if (local2_1_m93d0a90cc8045251 == null) {
         return false;
      }

      Node local3_3_m93d0a90cc8045251 = local2_1_m93d0a90cc8045251.getEndNode();
      if (local3_3_m93d0a90cc8045251 == null) {
         return false;
      }

      int local4_5_m93d0a90cc8045251 = local3_3_m93d0a90cc8045251.x - arg0_m93d0a90cc8045251.getBlockX();
      int local5_6_m93d0a90cc8045251 = local3_3_m93d0a90cc8045251.z - arg0_m93d0a90cc8045251.getBlockZ();
      return local4_5_m93d0a90cc8045251 * local4_5_m93d0a90cc8045251 + local5_6_m93d0a90cc8045251 * local5_6_m93d0a90cc8045251 <= 2.25;
   }

   @Override
   public void start() {
      this.reachCache = 0;
      this.reachCacheTime = 0;
      this.unseenTicks = 0;
   }

   protected boolean canAttack(@Nullable LivingEntity arg0_m7b30cef601818dda, TargetingConditions arg1_m7b30cef601818dda) {
      if (arg0_m7b30cef601818dda == null) {
         return false;
      }

      if (!arg1_m7b30cef601818dda.test(getServerLevel(this.mob), this.mob, arg0_m7b30cef601818dda)) {
         return false;
      }

      if (!this.mob.isWithinRestriction(arg0_m7b30cef601818dda.blockPosition())) {
         return false;
      }

      if (this.mustReach) {
         if (--this.reachCacheTime <= 0) {
            this.reachCache = 0;
         }

         if (this.reachCache == 0) {
            this.reachCache = this.canReach(arg0_m7b30cef601818dda) ? 1 : 2;
         }

         if (this.reachCache == 2) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void stop() {
      this.mob.setTarget(null);
      this.targetMob = null;
   }

   public TargetGoal setUnseenMemoryTicks(int arg0_mf0e6c124877cd74a) {
      this.unseenMemoryTicks = arg0_mf0e6c124877cd74a;
      return this;
   }

   public TargetGoal(Mob arg0_m76bc9d81e70ecf8d, boolean arg1_m76bc9d81e70ecf8d) {
      this(arg0_m76bc9d81e70ecf8d, arg1_m76bc9d81e70ecf8d, false);
   }
}
