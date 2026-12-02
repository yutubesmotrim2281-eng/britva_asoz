package net.minecraft.world.entity.vehicle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public abstract class MinecartBehavior {
   protected final AbstractMinecart minecart;

   public void setDeltaMovement(double arg0_m8797c5e16697ca62, double arg1_m8797c5e16697ca62, double arg2_m8797c5e16697ca62) {
      this.minecart.setDeltaMovement(arg0_m8797c5e16697ca62, arg1_m8797c5e16697ca62, arg2_m8797c5e16697ca62);
   }

   public Vec3 position() {
      return this.minecart.position();
   }

   public Vec3 getDeltaMovement() {
      return this.minecart.getDeltaMovement();
   }

   public float getYRot() {
      return this.minecart.getYRot();
   }

   public void cancelLerp() {
   }

   public void setPos(double arg0_m1e3305a982a64189, double arg1_m1e3305a982a64189, double arg2_m1e3305a982a64189) {
      this.minecart.setPos(arg0_m1e3305a982a64189, arg1_m1e3305a982a64189, arg2_m1e3305a982a64189);
   }

   public Vec3 getKnownMovement(Vec3 arg0_mbe66014e92cde4e7) {
      return arg0_mbe66014e92cde4e7;
   }

   public float getXRot() {
      return this.minecart.getXRot();
   }

   public float lerpTargetXRot() {
      return this.getXRot();
   }

   public double getX() {
      return this.minecart.getX();
   }

   public void lerpMotion(double arg0_m24abc70905d7aed6, double arg1_m24abc70905d7aed6, double arg2_m24abc70905d7aed6) {
      this.setDeltaMovement(arg0_m24abc70905d7aed6, arg1_m24abc70905d7aed6, arg2_m24abc70905d7aed6);
   }

   public abstract double getMaxSpeed(ServerLevel var1);

   public abstract double stepAlongTrack(BlockPos var1, RailShape var2, double var3);

   public double getY() {
      return this.minecart.getY();
   }

   public void lerpTo(
      double arg0_mcec7533832737bd1,
      double arg1_mcec7533832737bd1,
      double arg2_mcec7533832737bd1,
      float arg3_mcec7533832737bd1,
      float arg4_mcec7533832737bd1,
      int arg5_mcec7533832737bd1
   ) {
      this.setPos(arg0_mcec7533832737bd1, arg1_mcec7533832737bd1, arg2_mcec7533832737bd1);
      this.setYRot(arg3_mcec7533832737bd1 % 360.0F);
      this.setXRot(arg4_mcec7533832737bd1 % 360.0F);
   }

   public Level level() {
      return this.minecart.level();
   }

   public float lerpTargetYRot() {
      return this.getYRot();
   }

   public double lerpTargetZ() {
      return this.getZ();
   }

   public void setYRot(float arg0_md5e7adc5833643ec) {
      this.minecart.setYRot(arg0_md5e7adc5833643ec);
   }

   public abstract void moveAlongTrack(ServerLevel var1);

   public void setXRot(float arg0_m804df13cdf091112) {
      this.minecart.setXRot(arg0_m804df13cdf091112);
   }

   public double lerpTargetY() {
      return this.getY();
   }

   public void setDeltaMovement(Vec3 arg0_m4d83fc5bef07e140) {
      this.minecart.setDeltaMovement(arg0_m4d83fc5bef07e140);
   }

   public Direction getMotionDirection() {
      return this.minecart.getDirection();
   }

   public abstract double getSlowdownFactor();

   public abstract boolean pushAndPickupEntities();

   public abstract void tick();

   public double lerpTargetX() {
      return this.getX();
   }

   public void setPos(Vec3 arg0_mb16f1d030e9fcda3) {
      this.minecart.setPos(arg0_mb16f1d030e9fcda3);
   }

   public double getZ() {
      return this.minecart.getZ();
   }

   protected MinecartBehavior(AbstractMinecart arg0_m4fde40cc56459cc9) {
      this.minecart = arg0_m4fde40cc56459cc9;
   }
}
