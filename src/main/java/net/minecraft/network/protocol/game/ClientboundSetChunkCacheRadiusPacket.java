package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundSetChunkCacheRadiusPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetChunkCacheRadiusPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetChunkCacheRadiusPacket::write, ClientboundSetChunkCacheRadiusPacket::new
   );
   private final int radius;

   private ClientboundSetChunkCacheRadiusPacket(FriendlyByteBuf arg0_mf7a84af6d486e886) {
      this.radius = arg0_mf7a84af6d486e886.readVarInt();
   }

   @Override
   public PacketType<ClientboundSetChunkCacheRadiusPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_CHUNK_CACHE_RADIUS;
   }

   public void handle(ClientGamePacketListener arg0_me0c4e67bf28740e1) {
      arg0_me0c4e67bf28740e1.handleSetChunkCacheRadius(this);
   }

   public ClientboundSetChunkCacheRadiusPacket(int arg0_m360ced669381d3a1) {
      this.radius = arg0_m360ced669381d3a1;
   }

   public int getRadius() {
      return this.radius;
   }

   private void write(FriendlyByteBuf arg0_m63e66c999448971b) {
      arg0_m63e66c999448971b.writeVarInt(this.radius);
   }
}
