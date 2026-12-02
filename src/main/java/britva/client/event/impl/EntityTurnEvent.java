package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class EntityTurnEvent extends CancellableEvent {
   private double yawDelta;
   private double pitchDelta;

   @Generated
   public EntityTurnEvent(double yawDelta, double pitchDelta) {
      this.yawDelta = yawDelta;
      this.pitchDelta = pitchDelta;
   }

   @Generated
   public double getPitchDelta() {
      return this.pitchDelta;
   }

   @Generated
   public void setYawDelta(double yawDelta) {
      this.yawDelta = yawDelta;
   }

   @Generated
   public void setPitchDelta(double pitchDelta) {
      this.pitchDelta = pitchDelta;
   }

   @Generated
   public double getYawDelta() {
      return this.yawDelta;
   }
}
