package baritone.api.event.events;

import baritone.api.event.events.type.Cancellable;

public final class TabCompleteEvent extends Cancellable {
   public final String prefix;
   public String[] completions;

   public TabCompleteEvent(String arg0_m022ffefaaef76b5c) {
      this.prefix = arg0_m022ffefaaef76b5c;
      this.completions = null;
   }
}
