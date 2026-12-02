package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundBlockChangedAckPacket(int sequence) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundBlockChangedAckPacket> STREAM_CODEC = Packet.codec(
      ClientboundBlockChangedAckPacket::write, ClientboundBlockChangedAckPacket::new
   );

   private void write(FriendlyByteBuf arg0_mc6f5031f77fb0f60) {
      arg0_mc6f5031f77fb0f60.writeVarInt(this.sequence);
   }

   public void handle(ClientGamePacketListener arg0_m6fe1799ef51f841d) {
      arg0_m6fe1799ef51f841d.handleBlockChangedAck(this);
   }

   private ClientboundBlockChangedAckPacket(FriendlyByteBuf arg0_m5641fc11dabc7ce7) {
      this(arg0_m5641fc11dabc7ce7.readVarInt());
   }

   @Override
   public PacketType<ClientboundBlockChangedAckPacket> type() {
      return GamePacketTypes.CLIENTBOUND_BLOCK_CHANGED_ACK;
   }
}
