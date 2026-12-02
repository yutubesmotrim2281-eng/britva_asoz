package net.minecraft.network.protocol.ping;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundPongResponsePacket(long time) implements Packet<ClientPongPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPongResponsePacket> STREAM_CODEC = Packet.codec(
      ClientboundPongResponsePacket::write, ClientboundPongResponsePacket::new
   );

   @Override
   public PacketType<ClientboundPongResponsePacket> type() {
      return PingPacketTypes.CLIENTBOUND_PONG_RESPONSE;
   }

   public void handle(ClientPongPacketListener arg0_m15249588b5bac7ff) {
      arg0_m15249588b5bac7ff.handlePongResponse(this);
   }

   private void write(FriendlyByteBuf arg0_m50b72f7ecde1e2d5) {
      arg0_m50b72f7ecde1e2d5.writeLong(this.time);
   }

   private ClientboundPongResponsePacket(FriendlyByteBuf arg0_mbcccc5a9a9a19660) {
      this(arg0_mbcccc5a9a9a19660.readLong());
   }
}
