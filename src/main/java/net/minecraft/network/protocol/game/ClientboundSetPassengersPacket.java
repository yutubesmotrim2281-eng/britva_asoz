package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;

public class ClientboundSetPassengersPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetPassengersPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetPassengersPacket::write, ClientboundSetPassengersPacket::new
   );
   private final int vehicle;
   private final int[] passengers;

   public void handle(ClientGamePacketListener arg0_me2524268623de131) {
      arg0_me2524268623de131.handleSetEntityPassengersPacket(this);
   }

   private ClientboundSetPassengersPacket(FriendlyByteBuf arg0_m702d73bcde856d43) {
      this.vehicle = arg0_m702d73bcde856d43.readVarInt();
      this.passengers = arg0_m702d73bcde856d43.readVarIntArray();
   }

   public int getVehicle() {
      return this.vehicle;
   }

   public ClientboundSetPassengersPacket(Entity arg0_m89f0bb264f48f7d7) {
      this.vehicle = arg0_m89f0bb264f48f7d7.getId();
      List<Entity> local2_1_m89f0bb264f48f7d7 = arg0_m89f0bb264f48f7d7.getPassengers();
      this.passengers = new int[local2_1_m89f0bb264f48f7d7.size()];

      for (int local3_2_m89f0bb264f48f7d7 = 0; local3_2_m89f0bb264f48f7d7 < local2_1_m89f0bb264f48f7d7.size(); local3_2_m89f0bb264f48f7d7++) {
         this.passengers[local3_2_m89f0bb264f48f7d7] = local2_1_m89f0bb264f48f7d7.get(local3_2_m89f0bb264f48f7d7).getId();
      }
   }

   private void write(FriendlyByteBuf arg0_m88cd0e6e022f5d00) {
      arg0_m88cd0e6e022f5d00.writeVarInt(this.vehicle);
      arg0_m88cd0e6e022f5d00.writeVarIntArray(this.passengers);
   }

   @Override
   public PacketType<ClientboundSetPassengersPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_PASSENGERS;
   }

   public int[] getPassengers() {
      return this.passengers;
   }
}
