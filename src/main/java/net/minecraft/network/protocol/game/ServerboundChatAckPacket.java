package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundChatAckPacket(int offset) implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundChatAckPacket> STREAM_CODEC = Packet.codec(
      ServerboundChatAckPacket::write, ServerboundChatAckPacket::new
   );

   public void handle(ServerGamePacketListener arg0_me1f6f5e5bd79bb4b) {
      arg0_me1f6f5e5bd79bb4b.handleChatAck(this);
   }

   private ServerboundChatAckPacket(FriendlyByteBuf arg0_mbd8c709236e6bd26) {
      this(arg0_mbd8c709236e6bd26.readVarInt());
   }

   @Override
   public PacketType<ServerboundChatAckPacket> type() {
      return GamePacketTypes.SERVERBOUND_CHAT_ACK;
   }

   private void write(FriendlyByteBuf arg0_m815d231a45c0a291) {
      arg0_m815d231a45c0a291.writeVarInt(this.offset);
   }
}
