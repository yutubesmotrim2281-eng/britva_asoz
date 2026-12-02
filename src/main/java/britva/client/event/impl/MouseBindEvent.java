package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MouseBindEvent extends CancellableEvent {
   public int key;
   public int action;

   public MouseBindEvent(int key, int action) {
      this.key = key;
      this.action = action;
   }

   @Generated
   public int getAction() {
      return this.action;
   }

   @Generated
   public void setKey(int key) {
      this.key = key;
   }

   @Generated
   public int getKey() {
      return this.key;
   }

   public MouseBindEvent(int key) {
      this.key = key;
      this.action = 1;
   }
}
