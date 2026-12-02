package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundContainerSlotStateChangedPacket(int slotId, int containerId, boolean newState) implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundContainerSlotStateChangedPacket> STREAM_CODEC = Packet.codec(
      ServerboundContainerSlotStateChangedPacket::write, ServerboundContainerSlotStateChangedPacket::new
   );

   @Override
   public PacketType<ServerboundContainerSlotStateChangedPacket> type() {
      return GamePacketTypes.SERVERBOUND_CONTAINER_SLOT_STATE_CHANGED;
   }

   private ServerboundContainerSlotStateChangedPacket(FriendlyByteBuf arg0_mdf7097cbcd723d1e) {
      this(arg0_mdf7097cbcd723d1e.readVarInt(), arg0_mdf7097cbcd723d1e.readContainerId(), arg0_mdf7097cbcd723d1e.readBoolean());
   }

   public void handle(ServerGamePacketListener arg0_ma6f2fd853c269d25) {
      arg0_ma6f2fd853c269d25.handleContainerSlotStateChanged(this);
   }

   private void write(FriendlyByteBuf arg0_maa344a16d2f1dd8c) {
      arg0_maa344a16d2f1dd8c.writeVarInt(this.slotId);
      arg0_maa344a16d2f1dd8c.writeContainerId(this.containerId);
      arg0_maa344a16d2f1dd8c.writeBoolean(this.newState);
   }
}
