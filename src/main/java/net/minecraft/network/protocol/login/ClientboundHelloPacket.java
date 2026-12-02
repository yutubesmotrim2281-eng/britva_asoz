package net.minecraft.network.protocol.login;

import java.security.PublicKey;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;

public class ClientboundHelloPacket implements Packet<ClientLoginPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundHelloPacket> STREAM_CODEC = Packet.codec(
      ClientboundHelloPacket::write, ClientboundHelloPacket::new
   );
   private final String serverId;
   private final byte[] publicKey;
   private final byte[] challenge;
   private final boolean shouldAuthenticate;

   public PublicKey getPublicKey() throws net.minecraft.util.CryptException {
      return Crypt.byteToPublicKey(this.publicKey);
   }

   public byte[] getChallenge() {
      return this.challenge;
   }

   private ClientboundHelloPacket(FriendlyByteBuf arg0_mbf4169fccc141701) {
      this.serverId = arg0_mbf4169fccc141701.readUtf(20);
      this.publicKey = arg0_mbf4169fccc141701.readByteArray();
      this.challenge = arg0_mbf4169fccc141701.readByteArray();
      this.shouldAuthenticate = arg0_mbf4169fccc141701.readBoolean();
   }

   public ClientboundHelloPacket(String arg0_m879253750c16f0dd, byte[] arg1_m879253750c16f0dd, byte[] arg2_m879253750c16f0dd, boolean arg3_m879253750c16f0dd) {
      this.serverId = arg0_m879253750c16f0dd;
      this.publicKey = arg1_m879253750c16f0dd;
      this.challenge = arg2_m879253750c16f0dd;
      this.shouldAuthenticate = arg3_m879253750c16f0dd;
   }

   @Override
   public PacketType<ClientboundHelloPacket> type() {
      return LoginPacketTypes.CLIENTBOUND_HELLO;
   }

   public void handle(ClientLoginPacketListener arg0_m4234257e9fcd3758) {
      arg0_m4234257e9fcd3758.handleHello(this);
   }

   private void write(FriendlyByteBuf arg0_m1681b1917125a723) {
      arg0_m1681b1917125a723.writeUtf(this.serverId);
      arg0_m1681b1917125a723.writeByteArray(this.publicKey);
      arg0_m1681b1917125a723.writeByteArray(this.challenge);
      arg0_m1681b1917125a723.writeBoolean(this.shouldAuthenticate);
   }

   public String getServerId() {
      return this.serverId;
   }

   public boolean shouldAuthenticate() {
      return this.shouldAuthenticate;
   }
}
