package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundContainerClosePacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundContainerClosePacket> STREAM_CODEC = Packet.codec(
      ClientboundContainerClosePacket::write, ClientboundContainerClosePacket::new
   );
   private final int containerId;

   private ClientboundContainerClosePacket(FriendlyByteBuf arg0_m9566dc1b5c337ebf) {
      this.containerId = arg0_m9566dc1b5c337ebf.readContainerId();
   }

   private void write(FriendlyByteBuf arg0_med999408252c1cd7) {
      arg0_med999408252c1cd7.writeContainerId(this.containerId);
   }

   public void handle(ClientGamePacketListener arg0_m6c4de2ab0546e86b) {
      arg0_m6c4de2ab0546e86b.handleContainerClose(this);
   }

   public ClientboundContainerClosePacket(int arg0_m5db21730bf12dcb8) {
      this.containerId = arg0_m5db21730bf12dcb8;
   }

   @Override
   public PacketType<ClientboundContainerClosePacket> type() {
      return GamePacketTypes.CLIENTBOUND_CONTAINER_CLOSE;
   }

   public int getContainerId() {
      return this.containerId;
   }
}
