package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundSetSimulationDistancePacket(int simulationDistance) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetSimulationDistancePacket> STREAM_CODEC = Packet.codec(
      ClientboundSetSimulationDistancePacket::write, ClientboundSetSimulationDistancePacket::new
   );

   @Override
   public PacketType<ClientboundSetSimulationDistancePacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_SIMULATION_DISTANCE;
   }

   public void handle(ClientGamePacketListener arg0_mece45d7013338665) {
      arg0_mece45d7013338665.handleSetSimulationDistance(this);
   }

   private ClientboundSetSimulationDistancePacket(FriendlyByteBuf arg0_md8456c58bea64730) {
      this(arg0_md8456c58bea64730.readVarInt());
   }

   private void write(FriendlyByteBuf arg0_m847bc60726376865) {
      arg0_m847bc60726376865.writeVarInt(this.simulationDistance);
   }
}
