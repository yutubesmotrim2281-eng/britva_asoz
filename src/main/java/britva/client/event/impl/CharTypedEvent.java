package britva.client.event.impl;

import britva.client.event.CancellableEvent;

public class CharTypedEvent extends CancellableEvent {
   private final char character;
   private final int modifiers;

   public CharTypedEvent(char character, int modifiers) {
      this.character = character;
      this.modifiers = modifiers;
   }

   public int getModifiers() {
      return this.modifiers;
   }

   public char getCharacter() {
      return this.character;
   }
}
