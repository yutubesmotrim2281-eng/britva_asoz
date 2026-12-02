package britva.client.event.impl;

import britva.client.event.CancellableEvent;

public class MotionEvent extends CancellableEvent {
   private double x;
   private double y;
   private double z;
   private float yaw;
   private float pitch;
   private boolean onGround;
   private Runnable postMotion;

   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public void setPostMotion(Runnable postMotion) {
      this.postMotion = postMotion;
   }

   public void setY(double y) {
      this.y = y;
   }

   public float getPitch() {
      return this.pitch;
   }

   public double getZ() {
      return this.z;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public void setX(double x) {
      this.x = x;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setZ(double z) {
      this.z = z;
   }

   public MotionEvent(
      double x,
      double y,
      double z,
      float yaw,
      float pitch,
      boolean onGround,
      Runnable postMotion
   ) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.yaw = yaw;
      this.pitch = pitch;
      this.onGround = onGround;
      this.postMotion = postMotion;
   }

   public void setOnGround(boolean onGround) {
      this.onGround = onGround;
   }

   public double getX() {
      return this.x;
   }

   public Runnable getPostMotion() {
      return this.postMotion;
   }

   public double getY() {
      return this.y;
   }

   public void setYaw(float yaw) {
      this.yaw = yaw;
   }
}
