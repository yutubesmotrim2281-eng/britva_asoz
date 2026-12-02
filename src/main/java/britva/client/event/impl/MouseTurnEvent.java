package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MouseTurnEvent extends CancellableEvent {
   private double yawDelta;
   private double pitchDelta;

   @Generated
   public void setPitchDelta(double pitchDelta) {
      this.pitchDelta = pitchDelta;
   }

   @Generated
   public double getYawDelta() {
      return this.yawDelta;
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
   public MouseTurnEvent(double yawDelta, double pitchDelta) {
      this.yawDelta = yawDelta;
      this.pitchDelta = pitchDelta;
   }
}
