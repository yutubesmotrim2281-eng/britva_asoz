package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundChunkBatchReceivedPacket(float desiredChunksPerTick) implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundChunkBatchReceivedPacket> STREAM_CODEC = Packet.codec(
      ServerboundChunkBatchReceivedPacket::write, ServerboundChunkBatchReceivedPacket::new
   );

   private ServerboundChunkBatchReceivedPacket(FriendlyByteBuf arg0_m6a9bc738ca00f0fd) {
      this(arg0_m6a9bc738ca00f0fd.readFloat());
   }

   public void handle(ServerGamePacketListener arg0_mb49014a9334224da) {
      arg0_mb49014a9334224da.handleChunkBatchReceived(this);
   }

   @Override
   public PacketType<ServerboundChunkBatchReceivedPacket> type() {
      return GamePacketTypes.SERVERBOUND_CHUNK_BATCH_RECEIVED;
   }

   private void write(FriendlyByteBuf arg0_m9a55c024445e4828) {
      arg0_m9a55c024445e4828.writeFloat(this.desiredChunksPerTick);
   }
}
