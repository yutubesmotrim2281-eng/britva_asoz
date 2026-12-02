package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.network.chat.Component;

public class SystemChatEvent extends CancellableEvent {
   private final Component message;

   @Generated
   public SystemChatEvent(Component message) {
      this.message = message;
   }

   @Generated
   public Component getMessage() {
      return this.message;
   }
}
