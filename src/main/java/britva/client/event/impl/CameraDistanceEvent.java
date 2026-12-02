package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class CameraDistanceEvent extends CancellableEvent {
   private double distance;

   @Generated
   public CameraDistanceEvent(double distance) {
      this.distance = distance;
   }

   @Generated
   public void setDistance(double distance) {
      this.distance = distance;
   }

   @Generated
   public double getDistance() {
      return this.distance;
   }
}
