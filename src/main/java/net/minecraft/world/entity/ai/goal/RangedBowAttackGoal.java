package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Items;

public class RangedBowAttackGoal<T extends Monster & RangedAttackMob> extends Goal {
   private final T mob;
   private final double speedModifier;
   private int attackIntervalMin;
   private final float attackRadiusSqr;
   private int attackTime = -1;
   private int seeTime;
   private boolean strafingClockwise;
   private boolean strafingBackwards;
   private int strafingTime = -1;

   public RangedBowAttackGoal(T arg0_m16618b04a2692a5b, double arg1_m16618b04a2692a5b, int arg2_m16618b04a2692a5b, float arg3_m16618b04a2692a5b) {
      this.mob = arg0_m16618b04a2692a5b;
      this.speedModifier = arg1_m16618b04a2692a5b;
      this.attackIntervalMin = arg2_m16618b04a2692a5b;
      this.attackRadiusSqr = arg3_m16618b04a2692a5b * arg3_m16618b04a2692a5b;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   @Override
   public void stop() {
      super.stop();
      this.mob.setAggressive(false);
      this.seeTime = 0;
      this.attackTime = -1;
      this.mob.stopUsingItem();
   }

   @Override
   public void start() {
      super.start();
      this.mob.setAggressive(true);
   }

   @Override
   public boolean canContinueToUse() {
      return (this.canUse() || !this.mob.getNavigation().isDone()) && this.isHoldingBow();
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   protected boolean isHoldingBow() {
      return this.mob.isHolding(Items.BOW);
   }

   @Override
   public boolean canUse() {
      return this.mob.getTarget() == null ? false : this.isHoldingBow();
   }

   @Override
   public void tick() {
      LivingEntity local1_1_mff3f3242eed3e595 = this.mob.getTarget();
      if (local1_1_mff3f3242eed3e595 != null) {
         double local2_2_mff3f3242eed3e595 = this.mob
            .distanceToSqr(local1_1_mff3f3242eed3e595.getX(), local1_1_mff3f3242eed3e595.getY(), local1_1_mff3f3242eed3e595.getZ());
         boolean local4_3_mff3f3242eed3e595 = this.mob.getSensing().hasLineOfSight(local1_1_mff3f3242eed3e595);
         boolean local5_6_mff3f3242eed3e595 = this.seeTime > 0;
         if (local4_3_mff3f3242eed3e595 != local5_6_mff3f3242eed3e595) {
            this.seeTime = 0;
         }

         if (local4_3_mff3f3242eed3e595) {
            this.seeTime++;
         } else {
            this.seeTime--;
         }

         if (!(local2_2_mff3f3242eed3e595 > this.attackRadiusSqr) && this.seeTime >= 20) {
            this.mob.getNavigation().stop();
            this.strafingTime++;
         } else {
            this.mob.getNavigation().moveTo(local1_1_mff3f3242eed3e595, this.speedModifier);
            this.strafingTime = -1;
         }

         if (this.strafingTime >= 20) {
            if (this.mob.getRandom().nextFloat() < 0.3) {
               this.strafingClockwise = !this.strafingClockwise;
            }

            if (this.mob.getRandom().nextFloat() < 0.3) {
               this.strafingBackwards = !this.strafingBackwards;
            }

            this.strafingTime = 0;
         }

         if (this.strafingTime > -1) {
            if (local2_2_mff3f3242eed3e595 > this.attackRadiusSqr * 0.75F) {
               this.strafingBackwards = false;
            } else if (local2_2_mff3f3242eed3e595 < this.attackRadiusSqr * 0.25F) {
               this.strafingBackwards = true;
            }

            this.mob.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
            if (this.mob.getControlledVehicle() instanceof Mob local6_25_mff3f3242eed3e595) {
               local6_25_mff3f3242eed3e595.lookAt(local1_1_mff3f3242eed3e595, 30.0F, 30.0F);
            }

            this.mob.lookAt(local1_1_mff3f3242eed3e595, 30.0F, 30.0F);
         } else {
            this.mob.getLookControl().setLookAt(local1_1_mff3f3242eed3e595, 30.0F, 30.0F);
         }

         if (this.mob.isUsingItem()) {
            if (!local4_3_mff3f3242eed3e595 && this.seeTime < -60) {
               this.mob.stopUsingItem();
            } else if (local4_3_mff3f3242eed3e595) {
               int local6_30_mff3f3242eed3e595 = this.mob.getTicksUsingItem();
               if (local6_30_mff3f3242eed3e595 >= 20) {
                  this.mob.stopUsingItem();
                  this.mob.performRangedAttack(local1_1_mff3f3242eed3e595, BowItem.getPowerForTime(local6_30_mff3f3242eed3e595));
                  this.attackTime = this.attackIntervalMin;
               }
            }
         } else if (--this.attackTime <= 0 && this.seeTime >= -60) {
            this.mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(this.mob, Items.BOW));
         }
      }
   }

   public void setMinAttackInterval(int arg0_mb51c20e8c3001a44) {
      this.attackIntervalMin = arg0_mb51c20e8c3001a44;
   }
}
