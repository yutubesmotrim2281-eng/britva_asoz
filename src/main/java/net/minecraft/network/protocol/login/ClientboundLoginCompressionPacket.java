package net.minecraft.network.protocol.login;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundLoginCompressionPacket implements Packet<ClientLoginPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundLoginCompressionPacket> STREAM_CODEC = Packet.codec(
      ClientboundLoginCompressionPacket::write, ClientboundLoginCompressionPacket::new
   );
   private final int compressionThreshold;

   public ClientboundLoginCompressionPacket(int arg0_m0244ac57d0ac9c87) {
      this.compressionThreshold = arg0_m0244ac57d0ac9c87;
   }

   public int getCompressionThreshold() {
      return this.compressionThreshold;
   }

   private void write(FriendlyByteBuf arg0_mde89f31db8d9af60) {
      arg0_mde89f31db8d9af60.writeVarInt(this.compressionThreshold);
   }

   private ClientboundLoginCompressionPacket(FriendlyByteBuf arg0_mfde47b840da0e0de) {
      this.compressionThreshold = arg0_mfde47b840da0e0de.readVarInt();
   }

   public void handle(ClientLoginPacketListener arg0_m3125ae644cd4d2d5) {
      arg0_m3125ae644cd4d2d5.handleCompression(this);
   }

   @Override
   public PacketType<ClientboundLoginCompressionPacket> type() {
      return LoginPacketTypes.CLIENTBOUND_LOGIN_COMPRESSION;
   }
}
