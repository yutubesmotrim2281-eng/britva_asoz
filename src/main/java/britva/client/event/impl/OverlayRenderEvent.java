package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class OverlayRenderEvent extends CancellableEvent {
   public final OverlayRenderEvent.OverlayType type;

   @Generated
   public OverlayRenderEvent(OverlayRenderEvent.OverlayType type) {
      this.type = type;
   }

   public enum OverlayType {
      FIRE_OVERLAY,
      BOSS_LINE,
      SCOREBOARD,
      TITLES,
      TOTEM,
      FOG,
      HURT,
      CONTAINER;
   }
}
