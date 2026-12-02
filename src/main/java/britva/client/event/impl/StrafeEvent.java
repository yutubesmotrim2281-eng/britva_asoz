package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.world.phys.Vec3;

public final class StrafeEvent extends CancellableEvent {
   private float friction;
   private Vec3 relative;
   private float yaw;

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof StrafeEvent;
   }

   @Generated
   public float getFriction() {
      return this.friction;
   }

   @Generated
   @Override
   public boolean equals(Object other) {
      if (other == this) {
         return true;
      } else if (!(other instanceof StrafeEvent otherEvent)) {
         return false;
      } else {
         if (!otherEvent.canEqual(this)) {
            return false;
         }

         if (!super.equals(other)) {
            return false;
         }

         if (Float.compare(this.getFriction(), otherEvent.getFriction()) != 0) {
            return false;
         }

         if (Float.compare(this.getYaw(), otherEvent.getYaw()) != 0) {
            return false;
         }

         Object thisRelative = this.getRelative();
         Object otherRelative = otherEvent.getRelative();
         return thisRelative == null ? otherRelative == null : thisRelative.equals(otherRelative);
      }
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public Vec3 getRelative() {
      return this.relative;
   }

   @Generated
   public StrafeEvent(float friction, Vec3 relative, float yaw) {
      this.friction = friction;
      this.relative = relative;
      this.yaw = yaw;
   }

   @Generated
   public void setFriction(float friction) {
      this.friction = friction;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   @Override
   public String toString() {
      return "StrafeEvent(friction=" + this.getFriction() + ", relative=" + this.getRelative() + ", yaw=" + this.getYaw() + ")";
   }

   @Generated
   @Override
   public int hashCode() {
      int hashMultiplier = 59;
      int result = super.hashCode();
      result = result * 59 + Float.floatToIntBits(this.getFriction());
      result = result * 59 + Float.floatToIntBits(this.getYaw());
      Object relativeValue = this.getRelative();
      return result * 59 + (relativeValue == null ? 43 : relativeValue.hashCode());
   }

   @Generated
   public void setRelative(Vec3 relative) {
      this.relative = relative;
   }
}
