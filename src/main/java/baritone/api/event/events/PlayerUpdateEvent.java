package baritone.api.event.events;

import baritone.api.event.events.type.EventState;

public final class PlayerUpdateEvent {
   private final EventState state;

   public PlayerUpdateEvent(EventState arg0_m0ee960351874507e) {
      this.state = arg0_m0ee960351874507e;
   }

   public final EventState getState() {
      return this.state;
   }
}
