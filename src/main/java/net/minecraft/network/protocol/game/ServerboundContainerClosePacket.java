package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundContainerClosePacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundContainerClosePacket> STREAM_CODEC = Packet.codec(
      ServerboundContainerClosePacket::write, ServerboundContainerClosePacket::new
   );
   private final int containerId;

   public ServerboundContainerClosePacket(int arg0_me309ad8666242b87) {
      this.containerId = arg0_me309ad8666242b87;
   }

   @Override
   public PacketType<ServerboundContainerClosePacket> type() {
      return GamePacketTypes.SERVERBOUND_CONTAINER_CLOSE;
   }

   public int getContainerId() {
      return this.containerId;
   }

   private void write(FriendlyByteBuf arg0_m071be39d1b07e225) {
      arg0_m071be39d1b07e225.writeContainerId(this.containerId);
   }

   public void handle(ServerGamePacketListener arg0_m9014f1a4cdd6a4b8) {
      arg0_m9014f1a4cdd6a4b8.handleContainerClose(this);
   }

   private ServerboundContainerClosePacket(FriendlyByteBuf arg0_mbae63e6625b4c923) {
      this.containerId = arg0_mbae63e6625b4c923.readContainerId();
   }
}
