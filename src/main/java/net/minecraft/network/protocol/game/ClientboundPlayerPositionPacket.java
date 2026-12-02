package net.minecraft.network.protocol.game;

import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;

public record ClientboundPlayerPositionPacket(int id, PositionMoveRotation change, Set<Relative> relatives) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerPositionPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundPlayerPositionPacket::id,
      PositionMoveRotation.STREAM_CODEC,
      ClientboundPlayerPositionPacket::change,
      Relative.SET_STREAM_CODEC,
      ClientboundPlayerPositionPacket::relatives,
      ClientboundPlayerPositionPacket::new
   );

   public void handle(ClientGamePacketListener arg0_mf8796b750a765994) {
      arg0_mf8796b750a765994.handleMovePlayer(this);
   }

   @Override
   public PacketType<ClientboundPlayerPositionPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_POSITION;
   }

   public static ClientboundPlayerPositionPacket of(
      int arg0_m153fd58868e94156, PositionMoveRotation arg1_m153fd58868e94156, Set<Relative> arg2_m153fd58868e94156
   ) {
      return new ClientboundPlayerPositionPacket(arg0_m153fd58868e94156, arg1_m153fd58868e94156, arg2_m153fd58868e94156);
   }
}
