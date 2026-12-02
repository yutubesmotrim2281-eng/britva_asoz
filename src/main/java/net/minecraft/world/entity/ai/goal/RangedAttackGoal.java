package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class RangedAttackGoal extends Goal {
   private final Mob mob;
   private final RangedAttackMob rangedAttackMob;
   @Nullable
   private LivingEntity target;
   private int attackTime = -1;
   private final double speedModifier;
   private int seeTime;
   private final int attackIntervalMin;
   private final int attackIntervalMax;
   private final float attackRadius;
   private final float attackRadiusSqr;

   public RangedAttackGoal(
      RangedAttackMob arg0_mefbd4f96ff3e382d,
      double arg1_mefbd4f96ff3e382d,
      int arg2_mefbd4f96ff3e382d,
      int arg3_mefbd4f96ff3e382d,
      float arg4_mefbd4f96ff3e382d
   ) {
      if (!(arg0_mefbd4f96ff3e382d instanceof LivingEntity)) {
         throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
      }

      this.rangedAttackMob = arg0_mefbd4f96ff3e382d;
      this.mob = (Mob)arg0_mefbd4f96ff3e382d;
      this.speedModifier = arg1_mefbd4f96ff3e382d;
      this.attackIntervalMin = arg2_mefbd4f96ff3e382d;
      this.attackIntervalMax = arg3_mefbd4f96ff3e382d;
      this.attackRadius = arg4_mefbd4f96ff3e382d;
      this.attackRadiusSqr = arg4_mefbd4f96ff3e382d * arg4_mefbd4f96ff3e382d;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return true;
   }

   @Override
   public boolean canContinueToUse() {
      return this.canUse() || this.target.isAlive() && !this.mob.getNavigation().isDone();
   }

   @Override
   public void tick() {
      double local1_1_me4433a8ca5eb6cce = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
      boolean local3_2_me4433a8ca5eb6cce = this.mob.getSensing().hasLineOfSight(this.target);
      if (local3_2_me4433a8ca5eb6cce) {
         this.seeTime++;
      } else {
         this.seeTime = 0;
      }

      if (!(local1_1_me4433a8ca5eb6cce > this.attackRadiusSqr) && this.seeTime >= 5) {
         this.mob.getNavigation().stop();
      } else {
         this.mob.getNavigation().moveTo(this.target, this.speedModifier);
      }

      this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
      if (--this.attackTime == 0) {
         if (!local3_2_me4433a8ca5eb6cce) {
            return;
         }

         float local4_8_me4433a8ca5eb6cce = (float)Math.sqrt(local1_1_me4433a8ca5eb6cce) / this.attackRadius;
         float local5_9_me4433a8ca5eb6cce = Mth.clamp(local4_8_me4433a8ca5eb6cce, 0.1F, 1.0F);
         this.rangedAttackMob.performRangedAttack(this.target, local5_9_me4433a8ca5eb6cce);
         this.attackTime = Mth.floor(local4_8_me4433a8ca5eb6cce * (this.attackIntervalMax - this.attackIntervalMin) + this.attackIntervalMin);
      } else if (this.attackTime < 0) {
         this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(local1_1_me4433a8ca5eb6cce) / this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
      }
   }

   public RangedAttackGoal(RangedAttackMob arg0_m41eb29cb5ffbb73e, double arg1_m41eb29cb5ffbb73e, int arg2_m41eb29cb5ffbb73e, float arg3_m41eb29cb5ffbb73e) {
      this(arg0_m41eb29cb5ffbb73e, arg1_m41eb29cb5ffbb73e, arg2_m41eb29cb5ffbb73e, arg2_m41eb29cb5ffbb73e, arg3_m41eb29cb5ffbb73e);
   }

   @Override
   public void stop() {
      this.target = null;
      this.seeTime = 0;
      this.attackTime = -1;
   }

   @Override
   public boolean canUse() {
      LivingEntity local1_1_m5afd2b6925646c7f = this.mob.getTarget();
      if (local1_1_m5afd2b6925646c7f != null && local1_1_m5afd2b6925646c7f.isAlive()) {
         this.target = local1_1_m5afd2b6925646c7f;
         return true;
      } else {
         return false;
      }
   }
}
