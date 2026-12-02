package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundContainerSetDataPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundContainerSetDataPacket> STREAM_CODEC = Packet.codec(
      ClientboundContainerSetDataPacket::write, ClientboundContainerSetDataPacket::new
   );
   private final int containerId;
   private final int id;
   private final int value;

   public int getId() {
      return this.id;
   }

   public int getContainerId() {
      return this.containerId;
   }

   @Override
   public PacketType<ClientboundContainerSetDataPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CONTAINER_SET_DATA;
   }

   private ClientboundContainerSetDataPacket(FriendlyByteBuf arg0_mdc43428006a26b53) {
      this.containerId = arg0_mdc43428006a26b53.readContainerId();
      this.id = arg0_mdc43428006a26b53.readShort();
      this.value = arg0_mdc43428006a26b53.readShort();
   }

   public ClientboundContainerSetDataPacket(int arg0_m1ad0444bcd75073d, int arg1_m1ad0444bcd75073d, int arg2_m1ad0444bcd75073d) {
      this.containerId = arg0_m1ad0444bcd75073d;
      this.id = arg1_m1ad0444bcd75073d;
      this.value = arg2_m1ad0444bcd75073d;
   }

   public void handle(ClientGamePacketListener arg0_mb2e68f730d3e54e5) {
      arg0_mb2e68f730d3e54e5.handleContainerSetData(this);
   }

   private void write(FriendlyByteBuf arg0_md2d9ce505fb16d19) {
      arg0_md2d9ce505fb16d19.writeContainerId(this.containerId);
      arg0_md2d9ce505fb16d19.writeShort(this.id);
      arg0_md2d9ce505fb16d19.writeShort(this.value);
   }

   public int getValue() {
      return this.value;
   }
}
