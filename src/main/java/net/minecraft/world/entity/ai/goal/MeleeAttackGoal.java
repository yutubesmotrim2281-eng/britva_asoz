package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

public class MeleeAttackGoal extends Goal {
   protected final PathfinderMob mob;
   private final double speedModifier;
   private final boolean followingTargetEvenIfNotSeen;
   private Path path;
   private double pathedTargetX;
   private double pathedTargetY;
   private double pathedTargetZ;
   private int ticksUntilNextPathRecalculation;
   private int ticksUntilNextAttack;
   private final int attackInterval = 20;
   private long lastCanUseCheck;
   private static final long COOLDOWN_BETWEEN_CAN_USE_CHECKS = 20L;

   protected void resetAttackCooldown() {
      this.ticksUntilNextAttack = this.adjustedTickDelay(20);
   }

   @Override
   public boolean canContinueToUse() {
      LivingEntity local1_1_m2ed9f3bd119cba57 = this.mob.getTarget();
      if (local1_1_m2ed9f3bd119cba57 == null) {
         return false;
      } else if (!local1_1_m2ed9f3bd119cba57.isAlive()) {
         return false;
      } else if (!this.followingTargetEvenIfNotSeen) {
         return !this.mob.getNavigation().isDone();
      } else {
         return !this.mob.isWithinRestriction(local1_1_m2ed9f3bd119cba57.blockPosition())
            ? false
            : !(local1_1_m2ed9f3bd119cba57 instanceof Player)
               || !local1_1_m2ed9f3bd119cba57.isSpectator() && !((Player)local1_1_m2ed9f3bd119cba57).isCreative();
      }
   }

   @Override
   public void stop() {
      LivingEntity local1_1_mcdf7f982777d0361 = this.mob.getTarget();
      if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(local1_1_mcdf7f982777d0361)) {
         this.mob.setTarget(null);
      }

      this.mob.setAggressive(false);
      this.mob.getNavigation().stop();
   }

   public MeleeAttackGoal(PathfinderMob arg0_m59505f8aa1d7280d, double arg1_m59505f8aa1d7280d, boolean arg2_m59505f8aa1d7280d) {
      this.mob = arg0_m59505f8aa1d7280d;
      this.speedModifier = arg1_m59505f8aa1d7280d;
      this.followingTargetEvenIfNotSeen = arg2_m59505f8aa1d7280d;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   @Override
   public void tick() {
      LivingEntity local1_1_m6d71bc4e7b668caa = this.mob.getTarget();
      if (local1_1_m6d71bc4e7b668caa != null) {
         this.mob.getLookControl().setLookAt(local1_1_m6d71bc4e7b668caa, 30.0F, 30.0F);
         this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
         if ((this.followingTargetEvenIfNotSeen || this.mob.getSensing().hasLineOfSight(local1_1_m6d71bc4e7b668caa))
            && this.ticksUntilNextPathRecalculation <= 0
            && (
               this.pathedTargetX == 0.0 && this.pathedTargetY == 0.0 && this.pathedTargetZ == 0.0
                  || local1_1_m6d71bc4e7b668caa.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0
                  || this.mob.getRandom().nextFloat() < 0.05F
            )) {
            this.pathedTargetX = local1_1_m6d71bc4e7b668caa.getX();
            this.pathedTargetY = local1_1_m6d71bc4e7b668caa.getY();
            this.pathedTargetZ = local1_1_m6d71bc4e7b668caa.getZ();
            this.ticksUntilNextPathRecalculation = 4 + this.mob.getRandom().nextInt(7);
            double local2_5_m6d71bc4e7b668caa = this.mob.distanceToSqr(local1_1_m6d71bc4e7b668caa);
            if (local2_5_m6d71bc4e7b668caa > 1024.0) {
               this.ticksUntilNextPathRecalculation += 10;
            } else if (local2_5_m6d71bc4e7b668caa > 256.0) {
               this.ticksUntilNextPathRecalculation += 5;
            }

            if (!this.mob.getNavigation().moveTo(local1_1_m6d71bc4e7b668caa, this.speedModifier)) {
               this.ticksUntilNextPathRecalculation += 15;
            }

            this.ticksUntilNextPathRecalculation = this.adjustedTickDelay(this.ticksUntilNextPathRecalculation);
         }

         this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
         this.checkAndPerformAttack(local1_1_m6d71bc4e7b668caa);
      }
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   protected int getTicksUntilNextAttack() {
      return this.ticksUntilNextAttack;
   }

   protected int getAttackInterval() {
      return this.adjustedTickDelay(20);
   }

   @Override
   public boolean canUse() {
      long local1_1_m9bc3daf676f3ced9 = this.mob.level().getGameTime();
      if (local1_1_m9bc3daf676f3ced9 - this.lastCanUseCheck < 20L) {
         return false;
      }

      this.lastCanUseCheck = local1_1_m9bc3daf676f3ced9;
      LivingEntity local3_3_m9bc3daf676f3ced9 = this.mob.getTarget();
      if (local3_3_m9bc3daf676f3ced9 == null) {
         return false;
      }

      if (!local3_3_m9bc3daf676f3ced9.isAlive()) {
         return false;
      }

      this.path = this.mob.getNavigation().createPath(local3_3_m9bc3daf676f3ced9, 0);
      return this.path != null ? true : this.mob.isWithinMeleeAttackRange(local3_3_m9bc3daf676f3ced9);
   }

   protected void checkAndPerformAttack(LivingEntity arg0_mebfc07395ba24030) {
      if (this.canPerformAttack(arg0_mebfc07395ba24030)) {
         this.resetAttackCooldown();
         this.mob.swing(InteractionHand.MAIN_HAND);
         this.mob.doHurtTarget(getServerLevel(this.mob), arg0_mebfc07395ba24030);
      }
   }

   protected boolean isTimeToAttack() {
      return this.ticksUntilNextAttack <= 0;
   }

   protected boolean canPerformAttack(LivingEntity arg0_mefd053042b3abdd9) {
      return this.isTimeToAttack() && this.mob.isWithinMeleeAttackRange(arg0_mefd053042b3abdd9) && this.mob.getSensing().hasLineOfSight(arg0_mefd053042b3abdd9);
   }

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.path, this.speedModifier);
      this.mob.setAggressive(true);
      this.ticksUntilNextPathRecalculation = 0;
      this.ticksUntilNextAttack = 0;
   }
}
