package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MovementRotationEvent extends CancellableEvent {
   private float yaw;
   private float pitch;

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   public MovementRotationEvent(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }
}
