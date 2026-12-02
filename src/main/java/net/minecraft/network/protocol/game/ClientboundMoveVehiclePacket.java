package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public record ClientboundMoveVehiclePacket(Vec3 position, float yRot, float xRot) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundMoveVehiclePacket> STREAM_CODEC = StreamCodec.composite(
      Vec3.STREAM_CODEC,
      ClientboundMoveVehiclePacket::position,
      ByteBufCodecs.FLOAT,
      ClientboundMoveVehiclePacket::yRot,
      ByteBufCodecs.FLOAT,
      ClientboundMoveVehiclePacket::xRot,
      ClientboundMoveVehiclePacket::new
   );

   public void handle(ClientGamePacketListener arg0_m33b367ebfda0f0c0) {
      arg0_m33b367ebfda0f0c0.handleMoveVehicle(this);
   }

   public static ClientboundMoveVehiclePacket fromEntity(Entity arg0_m0b9728bf89370219) {
      return new ClientboundMoveVehiclePacket(arg0_m0b9728bf89370219.position(), arg0_m0b9728bf89370219.getYRot(), arg0_m0b9728bf89370219.getXRot());
   }

   @Override
   public PacketType<ClientboundMoveVehiclePacket> type() {
      return GamePacketTypes.CLIENTBOUND_MOVE_VEHICLE;
   }
}
