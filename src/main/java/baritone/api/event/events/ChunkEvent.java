package baritone.api.event.events;

import baritone.api.event.events.type.EventState;

public final class ChunkEvent {
   private final EventState state;
   private final ChunkEvent.Type type;
   private final int x;
   private final int z;

   public int getZ() {
      return this.z;
   }

   public boolean isPostPopulate() {
      return this.state == EventState.POST && this.type.isPopulate();
   }

   public int getX() {
      return this.x;
   }

   public ChunkEvent(EventState arg0_m4856ed8e70428f74, ChunkEvent.Type arg1_m4856ed8e70428f74, int arg2_m4856ed8e70428f74, int arg3_m4856ed8e70428f74) {
      this.state = arg0_m4856ed8e70428f74;
      this.type = arg1_m4856ed8e70428f74;
      this.x = arg2_m4856ed8e70428f74;
      this.z = arg3_m4856ed8e70428f74;
   }

   public EventState getState() {
      return this.state;
   }

   public ChunkEvent.Type getType() {
      return this.type;
   }

   public enum Type {
      LOAD,
      UNLOAD,
      POPULATE_FULL,
      POPULATE_PARTIAL;

      public final boolean isPopulate() {
         return this == POPULATE_FULL || this == POPULATE_PARTIAL;
      }
   }
}
