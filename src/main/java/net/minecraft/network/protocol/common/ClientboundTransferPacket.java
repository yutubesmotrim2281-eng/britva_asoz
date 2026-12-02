package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundTransferPacket(String host, int port) implements Packet<ClientCommonPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundTransferPacket> STREAM_CODEC = Packet.codec(
      ClientboundTransferPacket::write, ClientboundTransferPacket::new
   );

   @Override
   public PacketType<ClientboundTransferPacket> type() {
      return CommonPacketTypes.CLIENTBOUND_TRANSFER;
   }

   public void handle(ClientCommonPacketListener arg0_m3bc484d8d644904d) {
      arg0_m3bc484d8d644904d.handleTransfer(this);
   }

   private ClientboundTransferPacket(FriendlyByteBuf arg0_mf1467a7804f32478) {
      this(arg0_mf1467a7804f32478.readUtf(), arg0_mf1467a7804f32478.readVarInt());
   }

   private void write(FriendlyByteBuf arg0_mfbfc968ebbf1330e) {
      arg0_mfbfc968ebbf1330e.writeUtf(this.host);
      arg0_mfbfc968ebbf1330e.writeVarInt(this.port);
   }
}
