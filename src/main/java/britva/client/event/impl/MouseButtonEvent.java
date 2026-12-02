package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MouseButtonEvent extends CancellableEvent {
   private final int button;
   private final int action;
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

   public MouseButtonEvent(int button, int action, double mouseX, double mouseY) {
      this.button = button;
      this.action = action;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
   }

   @Generated
   public int getButton() {
      return this.button;
   }

   @Generated
   public int getAction() {
      return this.action;
   }
}
