package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.world.entity.Entity;

public class EntityRaytraceEvent extends CancellableEvent {
   private final Entity entity;

   @Generated
   public Entity getEntity() {
      return this.entity;
   }

   @Generated
   public EntityRaytraceEvent(Entity entity) {
      this.entity = entity;
   }
}
