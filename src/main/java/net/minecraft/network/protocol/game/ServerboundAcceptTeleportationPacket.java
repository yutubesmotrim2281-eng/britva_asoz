package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundAcceptTeleportationPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundAcceptTeleportationPacket> STREAM_CODEC = Packet.codec(
      ServerboundAcceptTeleportationPacket::write, ServerboundAcceptTeleportationPacket::new
   );
   private final int id;

   @Override
   public PacketType<ServerboundAcceptTeleportationPacket> type() {
      return GamePacketTypes.SERVERBOUND_ACCEPT_TELEPORTATION;
   }

   private void write(FriendlyByteBuf arg0_m1d3add942876c238) {
      arg0_m1d3add942876c238.writeVarInt(this.id);
   }

   private ServerboundAcceptTeleportationPacket(FriendlyByteBuf arg0_mc518a2c24cf5db3b) {
      this.id = arg0_mc518a2c24cf5db3b.readVarInt();
   }

   public ServerboundAcceptTeleportationPacket(int arg0_mc6246c00dd197522) {
      this.id = arg0_mc6246c00dd197522;
   }

   public void handle(ServerGamePacketListener arg0_mee6f51f040c53bea) {
      arg0_mee6f51f040c53bea.handleAcceptTeleportPacket(this);
   }

   public int getId() {
      return this.id;
   }
}
