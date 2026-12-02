package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundPingPacket implements Packet<ClientCommonPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPingPacket> STREAM_CODEC = Packet.codec(ClientboundPingPacket::write, ClientboundPingPacket::new);
   private final int id;

   public void handle(ClientCommonPacketListener arg0_m0298ceaed3fbe22b) {
      arg0_m0298ceaed3fbe22b.handlePing(this);
   }

   @Override
   public PacketType<ClientboundPingPacket> type() {
      return CommonPacketTypes.CLIENTBOUND_PING;
   }

   private ClientboundPingPacket(FriendlyByteBuf arg0_m3a8d8f05fcb6f8ac) {
      this.id = arg0_m3a8d8f05fcb6f8ac.readInt();
   }

   private void write(FriendlyByteBuf arg0_m8144552a82d94a03) {
      arg0_m8144552a82d94a03.writeInt(this.id);
   }

   public int getId() {
      return this.id;
   }

   public ClientboundPingPacket(int arg0_mc892980c8d93130a) {
      this.id = arg0_mc892980c8d93130a;
   }
}
