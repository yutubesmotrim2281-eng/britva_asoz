package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public class LeapAtTargetGoal extends Goal {
   private final Mob mob;
   private LivingEntity target;
   private final float yd;

   @Override
   public boolean canContinueToUse() {
      return !this.mob.onGround();
   }

   @Override
   public void start() {
      Vec3 local1_1_mbf081c3ce5e88c57 = this.mob.getDeltaMovement();
      Vec3 local2_2_mbf081c3ce5e88c57 = new Vec3(this.target.getX() - this.mob.getX(), 0.0, this.target.getZ() - this.mob.getZ());
      if (local2_2_mbf081c3ce5e88c57.lengthSqr() > 1.0E-7) {
         local2_2_mbf081c3ce5e88c57 = local2_2_mbf081c3ce5e88c57.normalize().scale(0.4).add(local1_1_mbf081c3ce5e88c57.scale(0.2));
      }

      this.mob.setDeltaMovement(local2_2_mbf081c3ce5e88c57.x, this.yd, local2_2_mbf081c3ce5e88c57.z);
   }

   @Override
   public boolean canUse() {
      if (this.mob.hasControllingPassenger()) {
         return false;
      } else {
         this.target = this.mob.getTarget();
         if (this.target == null) {
            return false;
         } else {
            double local1_3_m9c58a6dec227e38a = this.mob.distanceToSqr(this.target);
            if (!(local1_3_m9c58a6dec227e38a < 4.0) && !(local1_3_m9c58a6dec227e38a > 16.0)) {
               return !this.mob.onGround() ? false : this.mob.getRandom().nextInt(reducedTickDelay(5)) == 0;
            } else {
               return false;
            }
         }
      }
   }

   public LeapAtTargetGoal(Mob arg0_md1495e8ad02e083c, float arg1_md1495e8ad02e083c) {
      this.mob = arg0_md1495e8ad02e083c;
      this.yd = arg1_md1495e8ad02e083c;
      this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
   }
}
