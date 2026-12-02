package net.minecraft.network.protocol.game;

import java.time.Instant;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundChatPacket(String message, Instant timeStamp, long salt, @Nullable MessageSignature signature, LastSeenMessages.Update lastSeenMessages)
   implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundChatPacket> STREAM_CODEC = Packet.codec(ServerboundChatPacket::write, ServerboundChatPacket::new);

   @Override
   public PacketType<ServerboundChatPacket> type() {
      return GamePacketTypes.SERVERBOUND_CHAT;
   }

   private ServerboundChatPacket(FriendlyByteBuf arg0_me21b9a3088fb31a3) {
      this(
         arg0_me21b9a3088fb31a3.readUtf(256),
         arg0_me21b9a3088fb31a3.readInstant(),
         arg0_me21b9a3088fb31a3.readLong(),
         arg0_me21b9a3088fb31a3.readNullable(MessageSignature::read),
         new LastSeenMessages.Update(arg0_me21b9a3088fb31a3)
      );
   }

   public void handle(ServerGamePacketListener arg0_m1be1f19eba1a94b1) {
      arg0_m1be1f19eba1a94b1.handleChat(this);
   }

   private void write(FriendlyByteBuf arg0_m8ba421837eb021b8) {
      arg0_m8ba421837eb021b8.writeUtf(this.message, 256);
      arg0_m8ba421837eb021b8.writeInstant(this.timeStamp);
      arg0_m8ba421837eb021b8.writeLong(this.salt);
      arg0_m8ba421837eb021b8.writeNullable(this.signature, MessageSignature::write);
      this.lastSeenMessages.write(arg0_m8ba421837eb021b8);
   }
}
