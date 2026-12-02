package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundChunkBatchFinishedPacket(int batchSize) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundChunkBatchFinishedPacket> STREAM_CODEC = Packet.codec(
      ClientboundChunkBatchFinishedPacket::write, ClientboundChunkBatchFinishedPacket::new
   );

   private void write(FriendlyByteBuf arg0_m864aeb45736c9c3f) {
      arg0_m864aeb45736c9c3f.writeVarInt(this.batchSize);
   }

   public void handle(ClientGamePacketListener arg0_m462e6fa6542a9624) {
      arg0_m462e6fa6542a9624.handleChunkBatchFinished(this);
   }

   @Override
   public PacketType<ClientboundChunkBatchFinishedPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CHUNK_BATCH_FINISHED;
   }

   private ClientboundChunkBatchFinishedPacket(FriendlyByteBuf arg0_m75b225bfb7ea4120) {
      this(arg0_m75b225bfb7ea4120.readVarInt());
   }
}
