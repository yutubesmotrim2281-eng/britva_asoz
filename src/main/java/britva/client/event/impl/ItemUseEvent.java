package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.world.InteractionHand;

public class ItemUseEvent extends CancellableEvent {
   private final InteractionHand hand;

   @Generated
   public InteractionHand getHand() {
      return this.hand;
   }

   public ItemUseEvent(InteractionHand hand) {
      this.hand = hand;
   }
}
