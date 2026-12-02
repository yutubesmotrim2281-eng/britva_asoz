package baritone.api.event.events;

import baritone.api.event.events.type.EventState;
import java.util.function.BiFunction;

public final class TickEvent {
   private static int overallTickCount;
   private final EventState state;
   private final TickEvent.Type type;
   private final int count;

   public int getCount() {
      return this.count;
   }

   public EventState getState() {
      return this.state;
   }

   public TickEvent(EventState arg0_mebec9a078e3d3a28, TickEvent.Type arg1_mebec9a078e3d3a28, int arg2_mebec9a078e3d3a28) {
      this.state = arg0_mebec9a078e3d3a28;
      this.type = arg1_mebec9a078e3d3a28;
      this.count = arg2_mebec9a078e3d3a28;
   }

   public static synchronized BiFunction<EventState, TickEvent.Type, TickEvent> createNextProvider() {
      int local0_0_mcfd4a4885a3a7326 = overallTickCount++;
      return (arg1_mf69c868ca395cd74, arg2_mf69c868ca395cd74) -> new TickEvent(arg1_mf69c868ca395cd74, arg2_mf69c868ca395cd74, local0_0_mcfd4a4885a3a7326);
   }

   public TickEvent.Type getType() {
      return this.type;
   }

   public enum Type {
      IN,
      OUT;
   }
}
