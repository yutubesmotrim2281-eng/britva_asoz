package britva.client.event.impl;

import britva.client.event.CancellableEvent;

public class KeyPressEvent extends CancellableEvent {
   private final int key;
   private final int scanCode;
   private final int action;
   private final int modifiers;

   public int getAction() {
      return this.action;
   }

   public int getModifiers() {
      return this.modifiers;
   }

   public int getKey() {
      return this.key;
   }

   public KeyPressEvent(int key, int scanCode, int action, int modifiers) {
      this.key = key;
      this.scanCode = scanCode;
      this.action = action;
      this.modifiers = modifiers;
   }

   public int getScanCode() {
      return this.scanCode;
   }
}
