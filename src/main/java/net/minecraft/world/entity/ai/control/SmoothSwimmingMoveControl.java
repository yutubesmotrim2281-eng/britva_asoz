package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class SmoothSwimmingMoveControl extends MoveControl {
   private static final float FULL_SPEED_TURN_THRESHOLD = 10.0F;
   private static final float STOP_TURN_THRESHOLD = 60.0F;
   private final int maxTurnX;
   private final int maxTurnY;
   private final float inWaterSpeedModifier;
   private final float outsideWaterSpeedModifier;
   private final boolean applyGravity;

   private static float getTurningSpeedFactor(float arg0_m93295c68ed0edaaa) {
      return 1.0F - Mth.clamp((arg0_m93295c68ed0edaaa - 10.0F) / 50.0F, 0.0F, 1.0F);
   }

   @Override
   public void tick() {
      if (this.applyGravity && this.mob.isInWater()) {
         this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(0.0, 0.005, 0.0));
      }

      if (this.operation == MoveControl.Operation.MOVE_TO && !this.mob.getNavigation().isDone()) {
         double local1_2_m5752c53de5d03462 = this.wantedX - this.mob.getX();
         double local3_3_m5752c53de5d03462 = this.wantedY - this.mob.getY();
         double local5_4_m5752c53de5d03462 = this.wantedZ - this.mob.getZ();
         double local7_5_m5752c53de5d03462 = local1_2_m5752c53de5d03462 * local1_2_m5752c53de5d03462
            + local3_3_m5752c53de5d03462 * local3_3_m5752c53de5d03462
            + local5_4_m5752c53de5d03462 * local5_4_m5752c53de5d03462;
         if (local7_5_m5752c53de5d03462 < 2.5000003E-7F) {
            this.mob.setZza(0.0F);
         } else {
            float local9_7_m5752c53de5d03462 = (float)(Mth.atan2(local5_4_m5752c53de5d03462, local1_2_m5752c53de5d03462) * 180.0 / (float) Math.PI) - 90.0F;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), local9_7_m5752c53de5d03462, this.maxTurnY));
            this.mob.yBodyRot = this.mob.getYRot();
            this.mob.yHeadRot = this.mob.getYRot();
            float local10_8_m5752c53de5d03462 = (float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            if (this.mob.isInWater()) {
               this.mob.setSpeed(local10_8_m5752c53de5d03462 * this.inWaterSpeedModifier);
               double local11_9_m5752c53de5d03462 = Math.sqrt(
                  local1_2_m5752c53de5d03462 * local1_2_m5752c53de5d03462 + local5_4_m5752c53de5d03462 * local5_4_m5752c53de5d03462
               );
               if (Math.abs(local3_3_m5752c53de5d03462) > 1.0E-5F || Math.abs(local11_9_m5752c53de5d03462) > 1.0E-5F) {
                  float local13_11_m5752c53de5d03462 = -((float)(Mth.atan2(local3_3_m5752c53de5d03462, local11_9_m5752c53de5d03462) * 180.0 / (float) Math.PI));
                  local13_11_m5752c53de5d03462 = Mth.clamp(Mth.wrapDegrees(local13_11_m5752c53de5d03462), -this.maxTurnX, this.maxTurnX);
                  this.mob.setXRot(this.rotateTowards(this.mob.getXRot(), local13_11_m5752c53de5d03462, 5.0F));
               }

               float local13_13_m5752c53de5d03462 = Mth.cos(this.mob.getXRot() * (float) (Math.PI / 180.0));
               float local14_14_m5752c53de5d03462 = Mth.sin(this.mob.getXRot() * (float) (Math.PI / 180.0));
               this.mob.zza = local13_13_m5752c53de5d03462 * local10_8_m5752c53de5d03462;
               this.mob.yya = -local14_14_m5752c53de5d03462 * local10_8_m5752c53de5d03462;
            } else {
               float local11_17_m5752c53de5d03462 = Math.abs(Mth.wrapDegrees(this.mob.getYRot() - local9_7_m5752c53de5d03462));
               float local12_18_m5752c53de5d03462 = getTurningSpeedFactor(local11_17_m5752c53de5d03462);
               this.mob.setSpeed(local10_8_m5752c53de5d03462 * this.outsideWaterSpeedModifier * local12_18_m5752c53de5d03462);
            }
         }
      } else {
         this.mob.setSpeed(0.0F);
         this.mob.setXxa(0.0F);
         this.mob.setYya(0.0F);
         this.mob.setZza(0.0F);
      }
   }

   public SmoothSwimmingMoveControl(
      Mob arg0_me47e5ed8d0be53f5,
      int arg1_me47e5ed8d0be53f5,
      int arg2_me47e5ed8d0be53f5,
      float arg3_me47e5ed8d0be53f5,
      float arg4_me47e5ed8d0be53f5,
      boolean arg5_me47e5ed8d0be53f5
   ) {
      super(arg0_me47e5ed8d0be53f5);
      this.maxTurnX = arg1_me47e5ed8d0be53f5;
      this.maxTurnY = arg2_me47e5ed8d0be53f5;
      this.inWaterSpeedModifier = arg3_me47e5ed8d0be53f5;
      this.outsideWaterSpeedModifier = arg4_me47e5ed8d0be53f5;
      this.applyGravity = arg5_me47e5ed8d0be53f5;
   }
}
