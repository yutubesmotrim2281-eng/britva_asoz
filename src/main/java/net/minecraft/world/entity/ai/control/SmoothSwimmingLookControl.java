package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class SmoothSwimmingLookControl extends LookControl {
   private final int maxYRotFromCenter;
   private static final int HEAD_TILT_X = 10;
   private static final int HEAD_TILT_Y = 20;

   @Override
   public void tick() {
      if (this.lookAtCooldown > 0) {
         this.lookAtCooldown--;
         this.getYRotD()
            .ifPresent(arg0_m4a4963d5c0f7209f -> this.mob.yHeadRot = this.rotateTowards(this.mob.yHeadRot, arg0_m4a4963d5c0f7209f + 20.0F, this.yMaxRotSpeed));
         this.getXRotD()
            .ifPresent(arg0_m8f4871ed94ad0671 -> this.mob.setXRot(this.rotateTowards(this.mob.getXRot(), arg0_m8f4871ed94ad0671 + 10.0F, this.xMaxRotAngle)));
      } else {
         if (this.mob.getNavigation().isDone()) {
            this.mob.setXRot(this.rotateTowards(this.mob.getXRot(), 0.0F, 5.0F));
         }

         this.mob.yHeadRot = this.rotateTowards(this.mob.yHeadRot, this.mob.yBodyRot, this.yMaxRotSpeed);
      }

      float local1_4_m99602be95d7f830f = Mth.wrapDegrees(this.mob.yHeadRot - this.mob.yBodyRot);
      if (local1_4_m99602be95d7f830f < -this.maxYRotFromCenter) {
         this.mob.yBodyRot -= 4.0F;
      } else if (local1_4_m99602be95d7f830f > this.maxYRotFromCenter) {
         this.mob.yBodyRot += 4.0F;
      }
   }

   public SmoothSwimmingLookControl(Mob arg0_m6ec620c505a7eb72, int arg1_m6ec620c505a7eb72) {
      super(arg0_m6ec620c505a7eb72);
      this.maxYRotFromCenter = arg1_m6ec620c505a7eb72;
   }
}
