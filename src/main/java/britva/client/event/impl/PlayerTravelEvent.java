package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.world.phys.Vec3;

public class PlayerTravelEvent extends CancellableEvent {
   private final Vec3 travelVector;

   public PlayerTravelEvent(Vec3 travelVector) {
      this.travelVector = travelVector;
   }

   @Generated
   public Vec3 getTravelVector() {
      return this.travelVector;
   }
}
