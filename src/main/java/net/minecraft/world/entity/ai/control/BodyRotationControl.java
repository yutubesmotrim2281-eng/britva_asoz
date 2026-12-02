package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class BodyRotationControl implements Control {
   private final Mob mob;
   private static final int HEAD_STABLE_ANGLE = 15;
   private static final int DELAY_UNTIL_STARTING_TO_FACE_FORWARD = 10;
   private static final int HOW_LONG_IT_TAKES_TO_FACE_FORWARD = 10;
   private int headStableTime;
   private float lastStableYHeadRot;

   private boolean isMoving() {
      double local1_1_mf4df87781d90f16f = this.mob.getX() - this.mob.xo;
      double local3_2_mf4df87781d90f16f = this.mob.getZ() - this.mob.zo;
      return local1_1_mf4df87781d90f16f * local1_1_mf4df87781d90f16f + local3_2_mf4df87781d90f16f * local3_2_mf4df87781d90f16f > 2.5000003E-7F;
   }

   private void rotateHeadIfNecessary() {
      this.mob.yHeadRot = Mth.rotateIfNecessary(this.mob.yHeadRot, this.mob.yBodyRot, this.mob.getMaxHeadYRot());
   }

   private boolean notCarryingMobPassengers() {
      return !(this.mob.getFirstPassenger() instanceof Mob);
   }

   public void clientTick() {
      if (this.isMoving()) {
         this.mob.yBodyRot = this.mob.getYRot();
         this.rotateHeadIfNecessary();
         this.lastStableYHeadRot = this.mob.yHeadRot;
         this.headStableTime = 0;
      } else if (this.notCarryingMobPassengers()) {
         if (Math.abs(this.mob.yHeadRot - this.lastStableYHeadRot) > 15.0F) {
            this.headStableTime = 0;
            this.lastStableYHeadRot = this.mob.yHeadRot;
            this.rotateBodyIfNecessary();
         } else {
            this.headStableTime++;
            if (this.headStableTime > 10) {
               this.rotateHeadTowardsFront();
            }
         }
      }
   }

   private void rotateHeadTowardsFront() {
      int local1_1_m96c0d60f6d218d68 = this.headStableTime - 10;
      float local2_2_m96c0d60f6d218d68 = Mth.clamp(local1_1_m96c0d60f6d218d68 / 10.0F, 0.0F, 1.0F);
      float local3_3_m96c0d60f6d218d68 = this.mob.getMaxHeadYRot() * (1.0F - local2_2_m96c0d60f6d218d68);
      this.mob.yBodyRot = Mth.rotateIfNecessary(this.mob.yBodyRot, this.mob.yHeadRot, local3_3_m96c0d60f6d218d68);
   }

   public BodyRotationControl(Mob arg0_madc19022331aa2cd) {
      this.mob = arg0_madc19022331aa2cd;
   }

   private void rotateBodyIfNecessary() {
      this.mob.yBodyRot = Mth.rotateIfNecessary(this.mob.yBodyRot, this.mob.yHeadRot, this.mob.getMaxHeadYRot());
   }
}
