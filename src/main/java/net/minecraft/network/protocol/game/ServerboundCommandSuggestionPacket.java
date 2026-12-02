package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundCommandSuggestionPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundCommandSuggestionPacket> STREAM_CODEC = Packet.codec(
      ServerboundCommandSuggestionPacket::write, ServerboundCommandSuggestionPacket::new
   );
   private final int id;
   private final String command;

   @Override
   public PacketType<ServerboundCommandSuggestionPacket> type() {
      return GamePacketTypes.SERVERBOUND_COMMAND_SUGGESTION;
   }

   public int getId() {
      return this.id;
   }

   public void handle(ServerGamePacketListener arg0_mcc2e2329b20a8ce6) {
      arg0_mcc2e2329b20a8ce6.handleCustomCommandSuggestions(this);
   }

   public String getCommand() {
      return this.command;
   }

   private ServerboundCommandSuggestionPacket(FriendlyByteBuf arg0_m32a4e019d3203ef8) {
      this.id = arg0_m32a4e019d3203ef8.readVarInt();
      this.command = arg0_m32a4e019d3203ef8.readUtf(32500);
   }

   private void write(FriendlyByteBuf arg0_mcb2a7378ebe6bca7) {
      arg0_mcb2a7378ebe6bca7.writeVarInt(this.id);
      arg0_mcb2a7378ebe6bca7.writeUtf(this.command, 32500);
   }

   public ServerboundCommandSuggestionPacket(int arg0_m7b86366f231b8ee9, String arg1_m7b86366f231b8ee9) {
      this.id = arg0_m7b86366f231b8ee9;
      this.command = arg1_m7b86366f231b8ee9;
   }
}
