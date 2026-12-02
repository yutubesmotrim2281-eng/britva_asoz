package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class ChatScreenClickEvent extends CancellableEvent {
   private final double mouseX;
   private final double mouseY;
   private final int button;

   @Generated
   public double getMouseX() {
      return this.mouseX;
   }

   @Generated
   public int getButton() {
      return this.button;
   }

   @Generated
   public double getMouseY() {
      return this.mouseY;
   }

   @Generated
   public ChatScreenClickEvent(double mouseX, double mouseY, int button) {
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.button = button;
   }
}
