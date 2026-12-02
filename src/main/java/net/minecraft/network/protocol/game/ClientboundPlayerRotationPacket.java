package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundPlayerRotationPacket(float yRot, float xRot) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerRotationPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.FLOAT,
      ClientboundPlayerRotationPacket::yRot,
      ByteBufCodecs.FLOAT,
      ClientboundPlayerRotationPacket::xRot,
      ClientboundPlayerRotationPacket::new
   );

   @Override
   public PacketType<ClientboundPlayerRotationPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_ROTATION;
   }

   public void handle(ClientGamePacketListener arg0_m8ef6f0c8f6dfc2d7) {
      arg0_m8ef6f0c8f6dfc2d7.handleRotatePlayer(this);
   }
}
