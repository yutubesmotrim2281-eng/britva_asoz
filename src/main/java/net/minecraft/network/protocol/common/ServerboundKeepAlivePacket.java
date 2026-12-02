package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundKeepAlivePacket implements Packet<ServerCommonPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundKeepAlivePacket> STREAM_CODEC = Packet.codec(
      ServerboundKeepAlivePacket::write, ServerboundKeepAlivePacket::new
   );
   private final long id;

   private void write(FriendlyByteBuf arg0_m8dfa0ebdf0172034) {
      arg0_m8dfa0ebdf0172034.writeLong(this.id);
   }

   private ServerboundKeepAlivePacket(FriendlyByteBuf arg0_mbe3a4643e1c05a0b) {
      this.id = arg0_mbe3a4643e1c05a0b.readLong();
   }

   public void handle(ServerCommonPacketListener arg0_m4cc0ee7e72cd76d3) {
      arg0_m4cc0ee7e72cd76d3.handleKeepAlive(this);
   }

   public long getId() {
      return this.id;
   }

   @Override
   public PacketType<ServerboundKeepAlivePacket> type() {
      return CommonPacketTypes.SERVERBOUND_KEEP_ALIVE;
   }

   public ServerboundKeepAlivePacket(long arg0_mcb727613e4c98039) {
      this.id = arg0_mcb727613e4c98039;
   }
}
