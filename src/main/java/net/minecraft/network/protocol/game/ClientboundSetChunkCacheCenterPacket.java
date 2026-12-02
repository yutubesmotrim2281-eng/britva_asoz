package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundSetChunkCacheCenterPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetChunkCacheCenterPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetChunkCacheCenterPacket::write, ClientboundSetChunkCacheCenterPacket::new
   );
   private final int x;
   private final int z;

   private void write(FriendlyByteBuf arg0_med81324b628e520d) {
      arg0_med81324b628e520d.writeVarInt(this.x);
      arg0_med81324b628e520d.writeVarInt(this.z);
   }

   @Override
   public PacketType<ClientboundSetChunkCacheCenterPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_CHUNK_CACHE_CENTER;
   }

   public int getX() {
      return this.x;
   }

   private ClientboundSetChunkCacheCenterPacket(FriendlyByteBuf arg0_me08c55017aa44d62) {
      this.x = arg0_me08c55017aa44d62.readVarInt();
      this.z = arg0_me08c55017aa44d62.readVarInt();
   }

   public ClientboundSetChunkCacheCenterPacket(int arg0_m1ca3d99af61fbaf1, int arg1_m1ca3d99af61fbaf1) {
      this.x = arg0_m1ca3d99af61fbaf1;
      this.z = arg1_m1ca3d99af61fbaf1;
   }

   public void handle(ClientGamePacketListener arg0_mff8ef7f8c7a7db5d) {
      arg0_mff8ef7f8c7a7db5d.handleSetChunkCacheCenter(this);
   }

   public int getZ() {
      return this.z;
   }
}
