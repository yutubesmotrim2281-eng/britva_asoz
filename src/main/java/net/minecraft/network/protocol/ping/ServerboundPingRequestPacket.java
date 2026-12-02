package net.minecraft.network.protocol.ping;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundPingRequestPacket implements Packet<ServerPingPacketListener> {
   public static final StreamCodec<ByteBuf, ServerboundPingRequestPacket> STREAM_CODEC = Packet.codec(
      ServerboundPingRequestPacket::write, ServerboundPingRequestPacket::new
   );
   private final long time;

   private ServerboundPingRequestPacket(ByteBuf arg0_mbd708a330dd4f814) {
      this.time = arg0_mbd708a330dd4f814.readLong();
   }

   @Override
   public PacketType<ServerboundPingRequestPacket> type() {
      return PingPacketTypes.SERVERBOUND_PING_REQUEST;
   }

   private void write(ByteBuf arg0_m20cbeaa59743d7dd) {
      arg0_m20cbeaa59743d7dd.writeLong(this.time);
   }

   public ServerboundPingRequestPacket(long arg0_m0668b61af1977f14) {
      this.time = arg0_m0668b61af1977f14;
   }

   public long getTime() {
      return this.time;
   }

   public void handle(ServerPingPacketListener arg0_mbd2f2f62c10902fd) {
      arg0_mbd2f2f62c10902fd.handlePingRequest(this);
   }
}
