package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import britva.client.util.math.MutableVec2;
import lombok.Generated;
import net.minecraft.world.phys.Vec3;

public class CameraSetupEvent extends CancellableEvent {
   private Vec3 position;
   private MutableVec2 rotation;

   @Generated
   public void setRotation(MutableVec2 rotation) {
      this.rotation = rotation;
   }

   @Generated
   public Vec3 getPosition() {
      return this.position;
   }

   @Generated
   public CameraSetupEvent(Vec3 position, MutableVec2 rotation) {
      this.position = position;
      this.rotation = rotation;
   }

   @Generated
   public void setPosition(Vec3 position) {
      this.position = position;
   }

   @Generated
   public MutableVec2 getRotation() {
      return this.rotation;
   }
}
