package britva.client.event;

import britva.client.api.MinecraftAccess;
import lombok.Generated;

public class CancellableEvent implements MinecraftAccess {
   private boolean cancelled;

   public void cancel() {
      this.cancelled = true;
   }

   @Generated
   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }
}
