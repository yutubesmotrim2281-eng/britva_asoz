package net.minecraft.world.entity;

import net.minecraft.util.Mth;

public class WalkAnimationState {
   private float speedOld;
   private float speed;
   private float position;
   private float positionScale = 1.0F;

   public float speed() {
      return this.speed;
   }

   public void setSpeed(float arg0_m28671ff453e2fda5) {
      this.speed = arg0_m28671ff453e2fda5;
   }

   public boolean isMoving() {
      return this.speed > 1.0E-5F;
   }

   public float position() {
      return this.position * this.positionScale;
   }

   public void update(float arg0_m7dd8af829b1f8f94, float arg1_m7dd8af829b1f8f94, float arg2_m7dd8af829b1f8f94) {
      this.speedOld = this.speed;
      this.speed = this.speed + (arg0_m7dd8af829b1f8f94 - this.speed) * arg1_m7dd8af829b1f8f94;
      this.position = this.position + this.speed;
      this.positionScale = arg2_m7dd8af829b1f8f94;
   }

   public float position(float arg0_m9c986ff973670cc6) {
      return (this.position - this.speed * (1.0F - arg0_m9c986ff973670cc6)) * this.positionScale;
   }

   public float speed(float arg0_m2cf94e2984f86a92) {
      return Math.min(Mth.lerp(arg0_m2cf94e2984f86a92, this.speedOld, this.speed), 1.0F);
   }

   public void stop() {
      this.speedOld = 0.0F;
      this.speed = 0.0F;
      this.position = 0.0F;
   }
}
