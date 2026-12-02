package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundClientCommandPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundClientCommandPacket> STREAM_CODEC = Packet.codec(
      ServerboundClientCommandPacket::write, ServerboundClientCommandPacket::new
   );
   private final ServerboundClientCommandPacket.Action action;

   private ServerboundClientCommandPacket(FriendlyByteBuf var1) {
      this.action = var1.readEnum(ServerboundClientCommandPacket.Action.class);
   }

   public ServerboundClientCommandPacket.Action getAction() {
      return this.action;
   }

   public ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action var1) {
      this.action = var1;
   }

   private void write(FriendlyByteBuf var1) {
      var1.writeEnum(this.action);
   }

   public void handle(ServerGamePacketListener var1) {
      var1.handleClientCommand(this);
   }

   @Override
   public PacketType<ServerboundClientCommandPacket> type() {
      return GamePacketTypes.SERVERBOUND_CLIENT_COMMAND;
   }

   public enum Action {
      PERFORM_RESPAWN,
      REQUEST_STATS;
   }
}
