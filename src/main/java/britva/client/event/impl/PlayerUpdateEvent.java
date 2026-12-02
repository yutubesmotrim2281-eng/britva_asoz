package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class PlayerUpdateEvent extends CancellableEvent {
   private final float partialTick;

   @Generated
   public float getPartialTick() {
      return this.partialTick;
   }

   public PlayerUpdateEvent(float partialTick) {
      this.partialTick = partialTick;
   }

   public static class PostPlayerTickEvent extends PlayerUpdateEvent {
      public PostPlayerTickEvent(float partialTick) {
         super(partialTick);
      }
   }

   public static class PrePlayerTickEvent extends PlayerUpdateEvent {
      public PrePlayerTickEvent(float partialTick) {
         super(partialTick);
      }
   }
}
