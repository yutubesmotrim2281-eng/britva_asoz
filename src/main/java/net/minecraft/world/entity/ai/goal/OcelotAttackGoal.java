package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class OcelotAttackGoal extends Goal {
   private final Mob mob;
   private LivingEntity target;
   private int attackTime;

   @Override
   public boolean canUse() {
      LivingEntity local1_1_m1bcfa27a4cd5e19f = this.mob.getTarget();
      if (local1_1_m1bcfa27a4cd5e19f == null) {
         return false;
      }

      this.target = local1_1_m1bcfa27a4cd5e19f;
      return true;
   }

   @Override
   public void tick() {
      this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
      double local1_1_mf6d31a8941042b74 = this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F;
      double local3_2_mf6d31a8941042b74 = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
      double local5_3_mf6d31a8941042b74 = 0.8;
      if (local3_2_mf6d31a8941042b74 > local1_1_mf6d31a8941042b74 && local3_2_mf6d31a8941042b74 < 16.0) {
         local5_3_mf6d31a8941042b74 = 1.33;
      } else if (local3_2_mf6d31a8941042b74 < 225.0) {
         local5_3_mf6d31a8941042b74 = 0.6;
      }

      this.mob.getNavigation().moveTo(this.target, local5_3_mf6d31a8941042b74);
      this.attackTime = Math.max(this.attackTime - 1, 0);
      if (!(local3_2_mf6d31a8941042b74 > local1_1_mf6d31a8941042b74) && this.attackTime <= 0) {
         this.attackTime = 20;
         this.mob.doHurtTarget(getServerLevel(this.mob), this.target);
      }
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public boolean canContinueToUse() {
      if (!this.target.isAlive()) {
         return false;
      } else {
         return this.mob.distanceToSqr(this.target) > 225.0 ? false : !this.mob.getNavigation().isDone() || this.canUse();
      }
   }

   @Override
   public void stop() {
      this.target = null;
      this.mob.getNavigation().stop();
   }

   public OcelotAttackGoal(Mob arg0_m5862739ac36c623b) {
      this.mob = arg0_m5862739ac36c623b;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }
}
