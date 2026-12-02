package net.minecraft.world.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ElytraAnimationState {
   private static final float DEFAULT_X_ROT = (float) (Math.PI / 12);
   private static final float DEFAULT_Z_ROT = (float) (-Math.PI / 12);
   private float rotX;
   private float rotY;
   private float rotZ;
   private float rotXOld;
   private float rotYOld;
   private float rotZOld;
   private final LivingEntity entity;

   public ElytraAnimationState(LivingEntity arg0_m691f71b0945f9f15) {
      this.entity = arg0_m691f71b0945f9f15;
   }

   public float getRotZ(float arg0_meede1e8d66d16ba4) {
      return Mth.lerp(arg0_meede1e8d66d16ba4, this.rotZOld, this.rotZ);
   }

   public float getRotX(float arg0_m12f5adeda6c9c295) {
      return Mth.lerp(arg0_m12f5adeda6c9c295, this.rotXOld, this.rotX);
   }

   public float getRotY(float arg0_mb66bdfdf0ae8a303) {
      return Mth.lerp(arg0_mb66bdfdf0ae8a303, this.rotYOld, this.rotY);
   }

   public void tick() {
      this.rotXOld = this.rotX;
      this.rotYOld = this.rotY;
      this.rotZOld = this.rotZ;
      float local1_5_me47d291b33af47dd;
      float local2_6_me47d291b33af47dd;
      float local3_7_me47d291b33af47dd;
      if (this.entity.isFallFlying()) {
         float local4_1_me47d291b33af47dd = 1.0F;
         Vec3 local5_2_me47d291b33af47dd = this.entity.getDeltaMovement();
         if (local5_2_me47d291b33af47dd.y < 0.0) {
            Vec3 local6_3_me47d291b33af47dd = local5_2_me47d291b33af47dd.normalize();
            local4_1_me47d291b33af47dd = 1.0F - (float)Math.pow(-local6_3_me47d291b33af47dd.y, 1.5);
         }

         local1_5_me47d291b33af47dd = Mth.lerp(local4_1_me47d291b33af47dd, (float) (Math.PI / 12), (float) (Math.PI / 9));
         local2_6_me47d291b33af47dd = Mth.lerp(local4_1_me47d291b33af47dd, (float) (-Math.PI / 12), (float) (-Math.PI / 2));
         local3_7_me47d291b33af47dd = 0.0F;
      } else if (this.entity.isCrouching()) {
         local1_5_me47d291b33af47dd = (float) (Math.PI * 2.0 / 9.0);
         local2_6_me47d291b33af47dd = (float) (-Math.PI / 4);
         local3_7_me47d291b33af47dd = 0.08726646F;
      } else {
         local1_5_me47d291b33af47dd = (float) (Math.PI / 12);
         local2_6_me47d291b33af47dd = (float) (-Math.PI / 12);
         local3_7_me47d291b33af47dd = 0.0F;
      }

      this.rotX = this.rotX + (local1_5_me47d291b33af47dd - this.rotX) * 0.3F;
      this.rotY = this.rotY + (local3_7_me47d291b33af47dd - this.rotY) * 0.3F;
      this.rotZ = this.rotZ + (local2_6_me47d291b33af47dd - this.rotZ) * 0.3F;
   }
}
