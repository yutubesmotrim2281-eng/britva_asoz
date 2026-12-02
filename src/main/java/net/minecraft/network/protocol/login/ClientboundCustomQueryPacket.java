package net.minecraft.network.protocol.login;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.login.custom.CustomQueryPayload;
import net.minecraft.network.protocol.login.custom.DiscardedQueryPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundCustomQueryPacket(int transactionId, CustomQueryPayload payload) implements Packet<ClientLoginPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundCustomQueryPacket> STREAM_CODEC = Packet.codec(
      ClientboundCustomQueryPacket::write, ClientboundCustomQueryPacket::new
   );
   private static final int MAX_PAYLOAD_SIZE = 1048576;

   private static DiscardedQueryPayload readUnknownPayload(ResourceLocation arg0_md2bb4fa720dc5424, FriendlyByteBuf arg1_md2bb4fa720dc5424) {
      int local2_1_md2bb4fa720dc5424 = arg1_md2bb4fa720dc5424.readableBytes();
      if (local2_1_md2bb4fa720dc5424 >= 0 && local2_1_md2bb4fa720dc5424 <= 1048576) {
         arg1_md2bb4fa720dc5424.skipBytes(local2_1_md2bb4fa720dc5424);
         return new DiscardedQueryPayload(arg0_md2bb4fa720dc5424);
      } else {
         throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
      }
   }

   @Override
   public PacketType<ClientboundCustomQueryPacket> type() {
      return LoginPacketTypes.CLIENTBOUND_CUSTOM_QUERY;
   }

   public void handle(ClientLoginPacketListener arg0_ma410806bc2e50963) {
      arg0_ma410806bc2e50963.handleCustomQuery(this);
   }

   private static CustomQueryPayload readPayload(ResourceLocation arg0_m6ca6205f6697cd67, FriendlyByteBuf arg1_m6ca6205f6697cd67) {
      return readUnknownPayload(arg0_m6ca6205f6697cd67, arg1_m6ca6205f6697cd67);
   }

   private ClientboundCustomQueryPacket(FriendlyByteBuf arg0_m84ab0d602d48a205) {
      this(arg0_m84ab0d602d48a205.readVarInt(), readPayload(arg0_m84ab0d602d48a205.readResourceLocation(), arg0_m84ab0d602d48a205));
   }

   private void write(FriendlyByteBuf arg0_m54448711868cc03f) {
      arg0_m54448711868cc03f.writeVarInt(this.transactionId);
      arg0_m54448711868cc03f.writeResourceLocation(this.payload.id());
      this.payload.write(arg0_m54448711868cc03f);
   }
}
