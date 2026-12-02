package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class KeyboardBindEvent extends CancellableEvent {
   public int key;
   public int action;

   @Generated
   public int getAction() {
      return this.action;
   }

   @Generated
   public int getKey() {
      return this.key;
   }

   public KeyboardBindEvent(int key, int action) {
      this.key = key;
      this.action = action;
   }

   public KeyboardBindEvent(int key) {
      this.key = key;
   }

   @Generated
   public void setKey(int key) {
      this.key = key;
   }
}
