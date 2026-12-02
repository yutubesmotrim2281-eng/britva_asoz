package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class FlyingMoveControl extends MoveControl {
   private final int maxTurn;
   private final boolean hoversInPlace;

   @Override
   public void tick() {
      if (this.operation == MoveControl.Operation.MOVE_TO) {
         this.operation = MoveControl.Operation.WAIT;
         this.mob.setNoGravity(true);
         double local1_1_m4b694946b8d3e9e7 = this.wantedX - this.mob.getX();
         double local3_2_m4b694946b8d3e9e7 = this.wantedY - this.mob.getY();
         double local5_3_m4b694946b8d3e9e7 = this.wantedZ - this.mob.getZ();
         double local7_4_m4b694946b8d3e9e7 = local1_1_m4b694946b8d3e9e7 * local1_1_m4b694946b8d3e9e7
            + local3_2_m4b694946b8d3e9e7 * local3_2_m4b694946b8d3e9e7
            + local5_3_m4b694946b8d3e9e7 * local5_3_m4b694946b8d3e9e7;
         if (local7_4_m4b694946b8d3e9e7 < 2.5000003E-7F) {
            this.mob.setYya(0.0F);
            this.mob.setZza(0.0F);
            return;
         }

         float local9_6_m4b694946b8d3e9e7 = (float)(Mth.atan2(local5_3_m4b694946b8d3e9e7, local1_1_m4b694946b8d3e9e7) * 180.0 / (float) Math.PI) - 90.0F;
         this.mob.setYRot(this.rotlerp(this.mob.getYRot(), local9_6_m4b694946b8d3e9e7, 90.0F));
         float local10_7_m4b694946b8d3e9e7;
         if (this.mob.onGround()) {
            local10_7_m4b694946b8d3e9e7 = (float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
         } else {
            local10_7_m4b694946b8d3e9e7 = (float)(this.speedModifier * this.mob.getAttributeValue(Attributes.FLYING_SPEED));
         }

         this.mob.setSpeed(local10_7_m4b694946b8d3e9e7);
         double local11_10_m4b694946b8d3e9e7 = Math.sqrt(
            local1_1_m4b694946b8d3e9e7 * local1_1_m4b694946b8d3e9e7 + local5_3_m4b694946b8d3e9e7 * local5_3_m4b694946b8d3e9e7
         );
         if (Math.abs(local3_2_m4b694946b8d3e9e7) > 1.0E-5F || Math.abs(local11_10_m4b694946b8d3e9e7) > 1.0E-5F) {
            float local13_12_m4b694946b8d3e9e7 = (float)(-(Mth.atan2(local3_2_m4b694946b8d3e9e7, local11_10_m4b694946b8d3e9e7) * 180.0 / (float) Math.PI));
            this.mob.setXRot(this.rotlerp(this.mob.getXRot(), local13_12_m4b694946b8d3e9e7, this.maxTurn));
            this.mob.setYya(local3_2_m4b694946b8d3e9e7 > 0.0 ? local10_7_m4b694946b8d3e9e7 : -local10_7_m4b694946b8d3e9e7);
         }
      } else {
         if (!this.hoversInPlace) {
            this.mob.setNoGravity(false);
         }

         this.mob.setYya(0.0F);
         this.mob.setZza(0.0F);
      }
   }

   public FlyingMoveControl(Mob arg0_m4a4e711dd4312857, int arg1_m4a4e711dd4312857, boolean arg2_m4a4e711dd4312857) {
      super(arg0_m4a4e711dd4312857);
      this.maxTurn = arg1_m4a4e711dd4312857;
      this.hoversInPlace = arg2_m4a4e711dd4312857;
   }
}
