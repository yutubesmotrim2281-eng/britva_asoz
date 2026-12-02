package net.minecraft.network.protocol.game;

import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;

public record ClientboundTeleportEntityPacket(int id, PositionMoveRotation change, Set<Relative> relatives, boolean onGround)
   implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundTeleportEntityPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundTeleportEntityPacket::id,
      PositionMoveRotation.STREAM_CODEC,
      ClientboundTeleportEntityPacket::change,
      Relative.SET_STREAM_CODEC,
      ClientboundTeleportEntityPacket::relatives,
      ByteBufCodecs.BOOL,
      ClientboundTeleportEntityPacket::onGround,
      ClientboundTeleportEntityPacket::new
   );

   public void handle(ClientGamePacketListener arg0_m8b7e9ef2195d6703) {
      arg0_m8b7e9ef2195d6703.handleTeleportEntity(this);
   }

   public static ClientboundTeleportEntityPacket teleport(
      int arg0_md93febd179be31b4, PositionMoveRotation arg1_md93febd179be31b4, Set<Relative> arg2_md93febd179be31b4, boolean arg3_md93febd179be31b4
   ) {
      return new ClientboundTeleportEntityPacket(arg0_md93febd179be31b4, arg1_md93febd179be31b4, arg2_md93febd179be31b4, arg3_md93febd179be31b4);
   }

   @Override
   public PacketType<ClientboundTeleportEntityPacket> type() {
      return GamePacketTypes.CLIENTBOUND_TELEPORT_ENTITY;
   }
}
