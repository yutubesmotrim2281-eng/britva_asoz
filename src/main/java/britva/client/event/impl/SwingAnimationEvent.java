package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public final class SwingAnimationEvent extends CancellableEvent {
   private int animation;

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof SwingAnimationEvent;
   }

   @Generated
   public int getAnimation() {
      return this.animation;
   }

   @Generated
   public SwingAnimationEvent(int animation) {
      this.animation = animation;
   }

   @Generated
   @Override
   public String toString() {
      return "SwingAnimationEvent(animation=" + this.getAnimation() + ")";
   }

   @Generated
   @Override
   public int hashCode() {
      int prime = 59;
      int result = super.hashCode();
      return result * 59 + this.getAnimation();
   }

   @Generated
   public void setAnimation(int animation) {
      this.animation = animation;
   }

   @Generated
   @Override
   public boolean equals(Object other) {
      if (other == this) {
         return true;
      } else if (!(other instanceof SwingAnimationEvent event)) {
         return false;
      } else if (!event.canEqual(this)) {
         return false;
      } else {
         return !super.equals(other) ? false : this.getAnimation() == event.getAnimation();
      }
   }
}
