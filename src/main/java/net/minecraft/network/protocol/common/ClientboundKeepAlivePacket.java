package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundKeepAlivePacket implements Packet<ClientCommonPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundKeepAlivePacket> STREAM_CODEC = Packet.codec(
      ClientboundKeepAlivePacket::write, ClientboundKeepAlivePacket::new
   );
   private final long id;

   public long getId() {
      return this.id;
   }

   @Override
   public PacketType<ClientboundKeepAlivePacket> type() {
      return CommonPacketTypes.CLIENTBOUND_KEEP_ALIVE;
   }

   public ClientboundKeepAlivePacket(long arg0_md163c3be62e1f42f) {
      this.id = arg0_md163c3be62e1f42f;
   }

   public void handle(ClientCommonPacketListener arg0_maa3e96a4771f4773) {
      arg0_maa3e96a4771f4773.handleKeepAlive(this);
   }

   private void write(FriendlyByteBuf arg0_mefeb059c71384e3e) {
      arg0_mefeb059c71384e3e.writeLong(this.id);
   }

   private ClientboundKeepAlivePacket(FriendlyByteBuf arg0_m8315025bacf2760f) {
      this.id = arg0_m8315025bacf2760f.readLong();
   }
}
