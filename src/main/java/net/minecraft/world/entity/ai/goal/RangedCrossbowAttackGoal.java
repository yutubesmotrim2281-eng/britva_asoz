package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;

public class RangedCrossbowAttackGoal<T extends Monster & RangedAttackMob & CrossbowAttackMob> extends Goal {
   public static final UniformInt PATHFINDING_DELAY_RANGE = TimeUtil.rangeOfSeconds(1, 2);
   private final T mob;
   private RangedCrossbowAttackGoal.CrossbowState crossbowState = RangedCrossbowAttackGoal.CrossbowState.UNCHARGED;
   private final double speedModifier;
   private final float attackRadiusSqr;
   private int seeTime;
   private int attackDelay;
   private int updatePathDelay;

   private boolean isHoldingCrossbow() {
      return this.mob.isHolding(Items.CROSSBOW);
   }

   @Override
   public void stop() {
      super.stop();
      this.mob.setAggressive(false);
      this.mob.setTarget(null);
      this.seeTime = 0;
      if (this.mob.isUsingItem()) {
         this.mob.stopUsingItem();
         this.mob.setChargingCrossbow(false);
         this.mob.getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
      }
   }

   @Override
   public boolean canUse() {
      return this.isValidTarget() && this.isHoldingCrossbow();
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   private boolean isValidTarget() {
      return this.mob.getTarget() != null && this.mob.getTarget().isAlive();
   }

   private boolean canRun() {
      return this.crossbowState == RangedCrossbowAttackGoal.CrossbowState.UNCHARGED;
   }

   public RangedCrossbowAttackGoal(T arg0_mc1f21c1d8ce8d0f3, double arg1_mc1f21c1d8ce8d0f3, float arg2_mc1f21c1d8ce8d0f3) {
      this.mob = arg0_mc1f21c1d8ce8d0f3;
      this.speedModifier = arg1_mc1f21c1d8ce8d0f3;
      this.attackRadiusSqr = arg2_mc1f21c1d8ce8d0f3 * arg2_mc1f21c1d8ce8d0f3;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   @Override
   public boolean canContinueToUse() {
      return this.isValidTarget() && (this.canUse() || !this.mob.getNavigation().isDone()) && this.isHoldingCrossbow();
   }

   @Override
   public void tick() {
      LivingEntity local1_1_m66bf8d1e76be88ed = this.mob.getTarget();
      if (local1_1_m66bf8d1e76be88ed != null) {
         boolean local2_2_m66bf8d1e76be88ed = this.mob.getSensing().hasLineOfSight(local1_1_m66bf8d1e76be88ed);
         boolean local3_5_m66bf8d1e76be88ed = this.seeTime > 0;
         if (local2_2_m66bf8d1e76be88ed != local3_5_m66bf8d1e76be88ed) {
            this.seeTime = 0;
         }

         if (local2_2_m66bf8d1e76be88ed) {
            this.seeTime++;
         } else {
            this.seeTime--;
         }

         double local4_9_m66bf8d1e76be88ed = this.mob.distanceToSqr(local1_1_m66bf8d1e76be88ed);
         boolean local6_13_m66bf8d1e76be88ed = (local4_9_m66bf8d1e76be88ed > this.attackRadiusSqr || this.seeTime < 5) && this.attackDelay == 0;
         if (local6_13_m66bf8d1e76be88ed) {
            this.updatePathDelay--;
            if (this.updatePathDelay <= 0) {
               this.mob.getNavigation().moveTo(local1_1_m66bf8d1e76be88ed, this.canRun() ? this.speedModifier : this.speedModifier * 0.5);
               this.updatePathDelay = PATHFINDING_DELAY_RANGE.sample(this.mob.getRandom());
            }
         } else {
            this.updatePathDelay = 0;
            this.mob.getNavigation().stop();
         }

         this.mob.getLookControl().setLookAt(local1_1_m66bf8d1e76be88ed, 30.0F, 30.0F);
         if (this.crossbowState == RangedCrossbowAttackGoal.CrossbowState.UNCHARGED) {
            if (!local6_13_m66bf8d1e76be88ed) {
               this.mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(this.mob, Items.CROSSBOW));
               this.crossbowState = RangedCrossbowAttackGoal.CrossbowState.CHARGING;
               this.mob.setChargingCrossbow(true);
            }
         } else if (this.crossbowState == RangedCrossbowAttackGoal.CrossbowState.CHARGING) {
            if (!this.mob.isUsingItem()) {
               this.crossbowState = RangedCrossbowAttackGoal.CrossbowState.UNCHARGED;
            }

            int local7_20_m66bf8d1e76be88ed = this.mob.getTicksUsingItem();
            ItemStack local8_21_m66bf8d1e76be88ed = this.mob.getUseItem();
            if (local7_20_m66bf8d1e76be88ed >= CrossbowItem.getChargeDuration(local8_21_m66bf8d1e76be88ed, this.mob)) {
               this.mob.releaseUsingItem();
               this.crossbowState = RangedCrossbowAttackGoal.CrossbowState.CHARGED;
               this.attackDelay = 20 + this.mob.getRandom().nextInt(20);
               this.mob.setChargingCrossbow(false);
            }
         } else if (this.crossbowState == RangedCrossbowAttackGoal.CrossbowState.CHARGED) {
            this.attackDelay--;
            if (this.attackDelay == 0) {
               this.crossbowState = RangedCrossbowAttackGoal.CrossbowState.READY_TO_ATTACK;
            }
         } else if (this.crossbowState == RangedCrossbowAttackGoal.CrossbowState.READY_TO_ATTACK && local2_2_m66bf8d1e76be88ed) {
            this.mob.performRangedAttack(local1_1_m66bf8d1e76be88ed, 1.0F);
            this.crossbowState = RangedCrossbowAttackGoal.CrossbowState.UNCHARGED;
         }
      }
   }

   enum CrossbowState {
      UNCHARGED,
      CHARGING,
      CHARGED,
      READY_TO_ATTACK;
   }
}
