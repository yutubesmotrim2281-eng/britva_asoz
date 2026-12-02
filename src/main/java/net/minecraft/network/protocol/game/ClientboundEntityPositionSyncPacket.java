package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionMoveRotation;

public record ClientboundEntityPositionSyncPacket(int id, PositionMoveRotation values, boolean onGround) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundEntityPositionSyncPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundEntityPositionSyncPacket::id,
      PositionMoveRotation.STREAM_CODEC,
      ClientboundEntityPositionSyncPacket::values,
      ByteBufCodecs.BOOL,
      ClientboundEntityPositionSyncPacket::onGround,
      ClientboundEntityPositionSyncPacket::new
   );

   public void handle(ClientGamePacketListener arg0_m631ba0fbe1ccde3b) {
      arg0_m631ba0fbe1ccde3b.handleEntityPositionSync(this);
   }

   public static ClientboundEntityPositionSyncPacket of(Entity arg0_m92ba9ef4646332f9) {
      return new ClientboundEntityPositionSyncPacket(
         arg0_m92ba9ef4646332f9.getId(),
         new PositionMoveRotation(
            arg0_m92ba9ef4646332f9.trackingPosition(),
            arg0_m92ba9ef4646332f9.getDeltaMovement(),
            arg0_m92ba9ef4646332f9.getYRot(),
            arg0_m92ba9ef4646332f9.getXRot()
         ),
         arg0_m92ba9ef4646332f9.onGround()
      );
   }

   @Override
   public PacketType<ClientboundEntityPositionSyncPacket> type() {
      return GamePacketTypes.CLIENTBOUND_ENTITY_POSITION_SYNC;
   }
}
