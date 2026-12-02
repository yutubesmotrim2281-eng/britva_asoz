package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class ClientTickEvent extends CancellableEvent {
   private static final ClientTickEvent INSTANCE = new ClientTickEvent();

   @Generated
   public static ClientTickEvent getInstance() {
      return INSTANCE;
   }
}
