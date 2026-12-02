package net.minecraft.network.protocol.handshake;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientIntentionPacket(int protocolVersion, String hostName, int port, ClientIntent intention) implements Packet<ServerHandshakePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientIntentionPacket> STREAM_CODEC = Packet.codec(ClientIntentionPacket::write, ClientIntentionPacket::new);
   private static final int MAX_HOST_LENGTH = 255;

   @Override
   public boolean isTerminal() {
      return true;
   }

   @Deprecated
   public ClientIntentionPacket {
   }

   @Override
   public PacketType<ClientIntentionPacket> type() {
      return HandshakePacketTypes.CLIENT_INTENTION;
   }

   public void handle(ServerHandshakePacketListener arg0_mcf307f8914bf069a) {
      arg0_mcf307f8914bf069a.handleIntention(this);
   }

   private ClientIntentionPacket(FriendlyByteBuf arg0_mef4385cd8ec2c1ca) {
      this(
         arg0_mef4385cd8ec2c1ca.readVarInt(),
         arg0_mef4385cd8ec2c1ca.readUtf(255),
         arg0_mef4385cd8ec2c1ca.readUnsignedShort(),
         ClientIntent.byId(arg0_mef4385cd8ec2c1ca.readVarInt())
      );
   }

   private void write(FriendlyByteBuf arg0_md6368d87b144e683) {
      arg0_md6368d87b144e683.writeVarInt(this.protocolVersion);
      arg0_md6368d87b144e683.writeUtf(this.hostName);
      arg0_md6368d87b144e683.writeShort(this.port);
      arg0_md6368d87b144e683.writeVarInt(this.intention.id());
   }
}
