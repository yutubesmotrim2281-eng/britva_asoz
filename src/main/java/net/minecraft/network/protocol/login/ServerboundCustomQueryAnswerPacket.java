package net.minecraft.network.protocol.login;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import net.minecraft.network.protocol.login.custom.DiscardedQueryAnswerPayload;

public record ServerboundCustomQueryAnswerPacket(int transactionId, @Nullable CustomQueryAnswerPayload payload) implements Packet<ServerLoginPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundCustomQueryAnswerPacket> STREAM_CODEC = Packet.codec(
      ServerboundCustomQueryAnswerPacket::write, ServerboundCustomQueryAnswerPacket::read
   );
   private static final int MAX_PAYLOAD_SIZE = 1048576;

   public void handle(ServerLoginPacketListener arg0_m6a747308f09a9312) {
      arg0_m6a747308f09a9312.handleCustomQueryPacket(this);
   }

   private static ServerboundCustomQueryAnswerPacket read(FriendlyByteBuf arg0_m89fa52d932dee9a0) {
      int local1_1_m89fa52d932dee9a0 = arg0_m89fa52d932dee9a0.readVarInt();
      return new ServerboundCustomQueryAnswerPacket(local1_1_m89fa52d932dee9a0, readPayload(local1_1_m89fa52d932dee9a0, arg0_m89fa52d932dee9a0));
   }

   private static CustomQueryAnswerPayload readUnknownPayload(FriendlyByteBuf arg0_m3acb56d738a486dc) {
      int local1_1_m3acb56d738a486dc = arg0_m3acb56d738a486dc.readableBytes();
      if (local1_1_m3acb56d738a486dc >= 0 && local1_1_m3acb56d738a486dc <= 1048576) {
         arg0_m3acb56d738a486dc.skipBytes(local1_1_m3acb56d738a486dc);
         return DiscardedQueryAnswerPayload.INSTANCE;
      } else {
         throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
      }
   }

   @Override
   public PacketType<ServerboundCustomQueryAnswerPacket> type() {
      return LoginPacketTypes.SERVERBOUND_CUSTOM_QUERY_ANSWER;
   }

   private static CustomQueryAnswerPayload readPayload(int arg0_m64d82b5cae776d9a, FriendlyByteBuf arg1_m64d82b5cae776d9a) {
      return readUnknownPayload(arg1_m64d82b5cae776d9a);
   }

   private void write(FriendlyByteBuf arg0_m39aad5bea9c84cce) {
      arg0_m39aad5bea9c84cce.writeVarInt(this.transactionId);
      arg0_m39aad5bea9c84cce.writeNullable(
         this.payload, (arg0_m692867ca6c187751, arg1_m692867ca6c187751) -> arg1_m692867ca6c187751.write(arg0_m692867ca6c187751)
      );
   }
}
