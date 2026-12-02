package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;
import net.minecraft.network.protocol.Packet;

public class EventPacket extends CancellableEvent {
   private final EventPacket.PacketAction action;
   private Packet<?> packet;

   @Generated
   public EventPacket.PacketAction getAction() {
      return this.action;
   }

   @Generated
   @Override
   public boolean equals(Object other) {
      if (other == this) {
         return true;
      } else if (!(other instanceof EventPacket otherEvent)) {
         return false;
      } else if (!otherEvent.canEqual(this)) {
         return false;
      } else if (!super.equals(other)) {
         return false;
      } else {
         Object thisAction = this.getAction();
         Object otherAction = otherEvent.getAction();
         if (thisAction == null ? otherAction == null : thisAction.equals(otherAction)) {
            Object thisPacket = this.getPacket();
            Object otherPacket = otherEvent.getPacket();
            return thisPacket == null ? otherPacket == null : thisPacket.equals(otherPacket);
         } else {
            return false;
         }
      }
   }

   @Generated
   public Packet<?> getPacket() {
      return this.packet;
   }

   @Generated
   @Override
   public String toString() {
      return "EventPacket(action=" + this.getAction() + ", packet=" + this.getPacket() + ")";
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof EventPacket;
   }

   @Generated
   public void setPacket(Packet<?> packet) {
      this.packet = packet;
   }

   public boolean isSend() {
      return this.getAction().equals(EventPacket.PacketAction.SEND);
   }

   public boolean isReceive() {
      return this.getAction().equals(EventPacket.PacketAction.RECEIVE);
   }

   @Generated
   public EventPacket(EventPacket.PacketAction action, Packet<?> packet) {
      this.action = action;
      this.packet = packet;
   }

   @Generated
   @Override
   public int hashCode() {
      int hashMultiplier = 59;
      int result = super.hashCode();
      Object actionValue = this.getAction();
      result = result * 59 + (actionValue == null ? 43 : actionValue.hashCode());
      Object packetValue = this.getPacket();
      return result * 59 + (packetValue == null ? 43 : packetValue.hashCode());
   }

   public enum PacketAction {
      SEND,
      RECEIVE;
   }
}
