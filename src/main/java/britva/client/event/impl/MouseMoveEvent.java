package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MouseMoveEvent extends CancellableEvent {
   private final double mouseX;
   private final double mouseY;

   @Generated
   public double getMouseX() {
      return this.mouseX;
   }

   @Generated
   public double getMouseY() {
      return this.mouseY;
   }

   public MouseMoveEvent(double mouseX, double mouseY) {
      this.mouseX = mouseX;
      this.mouseY = mouseY;
   }
}
