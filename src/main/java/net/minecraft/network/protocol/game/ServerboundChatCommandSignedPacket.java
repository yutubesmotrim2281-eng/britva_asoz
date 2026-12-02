package net.minecraft.network.protocol.game;

import java.time.Instant;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundChatCommandSignedPacket(
   String command, Instant timeStamp, long salt, ArgumentSignatures argumentSignatures, LastSeenMessages.Update lastSeenMessages
) implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundChatCommandSignedPacket> STREAM_CODEC = Packet.codec(
      ServerboundChatCommandSignedPacket::write, ServerboundChatCommandSignedPacket::new
   );

   private ServerboundChatCommandSignedPacket(FriendlyByteBuf arg0_m89ee29734472eb06) {
      this(
         arg0_m89ee29734472eb06.readUtf(),
         arg0_m89ee29734472eb06.readInstant(),
         arg0_m89ee29734472eb06.readLong(),
         new ArgumentSignatures(arg0_m89ee29734472eb06),
         new LastSeenMessages.Update(arg0_m89ee29734472eb06)
      );
   }

   @Override
   public PacketType<ServerboundChatCommandSignedPacket> type() {
      return GamePacketTypes.SERVERBOUND_CHAT_COMMAND_SIGNED;
   }

   private void write(FriendlyByteBuf arg0_m36adb2cbcb0d8f8e) {
      arg0_m36adb2cbcb0d8f8e.writeUtf(this.command);
      arg0_m36adb2cbcb0d8f8e.writeInstant(this.timeStamp);
      arg0_m36adb2cbcb0d8f8e.writeLong(this.salt);
      this.argumentSignatures.write(arg0_m36adb2cbcb0d8f8e);
      this.lastSeenMessages.write(arg0_m36adb2cbcb0d8f8e);
   }

   public void handle(ServerGamePacketListener arg0_m180c9268e92e7f6d) {
      arg0_m180c9268e92e7f6d.handleSignedChatCommand(this);
   }
}
