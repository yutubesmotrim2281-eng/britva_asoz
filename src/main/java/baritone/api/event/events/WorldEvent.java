package baritone.api.event.events;

import baritone.api.event.events.type.EventState;
import net.minecraft.client.multiplayer.ClientLevel;

public final class WorldEvent {
   private final ClientLevel world;
   private final EventState state;

   public final EventState getState() {
      return this.state;
   }

   public WorldEvent(ClientLevel arg0_m7483c74c7ff58b6d, EventState arg1_m7483c74c7ff58b6d) {
      this.world = arg0_m7483c74c7ff58b6d;
      this.state = arg1_m7483c74c7ff58b6d;
   }

   public final ClientLevel getWorld() {
      return this.world;
   }
}
