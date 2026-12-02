package net.minecraft.network.protocol.game;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public record ClientboundChunksBiomesPacket(List<ClientboundChunksBiomesPacket.ChunkBiomeData> chunkBiomeData) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundChunksBiomesPacket> STREAM_CODEC = Packet.codec(
      ClientboundChunksBiomesPacket::write, ClientboundChunksBiomesPacket::new
   );
   private static final int TWO_MEGABYTES = 2097152;

   public static ClientboundChunksBiomesPacket forChunks(List<LevelChunk> var0) {
      return new ClientboundChunksBiomesPacket(var0.stream().map(ClientboundChunksBiomesPacket.ChunkBiomeData::new).toList());
   }

   @Override
   public PacketType<ClientboundChunksBiomesPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CHUNKS_BIOMES;
   }

   private void write(FriendlyByteBuf var1) {
      var1.writeCollection(this.chunkBiomeData, (var0, var1x) -> var1x.write(var0));
   }

   public void handle(ClientGamePacketListener var1) {
      var1.handleChunksBiomes(this);
   }

   private ClientboundChunksBiomesPacket(FriendlyByteBuf var1) {
      this(var1.readList(ClientboundChunksBiomesPacket.ChunkBiomeData::new));
   }

   public record ChunkBiomeData(ChunkPos pos, byte[] buffer) {
      public void write(FriendlyByteBuf arg0_mda58f3ed8be8564c) {
         arg0_mda58f3ed8be8564c.writeChunkPos(this.pos);
         arg0_mda58f3ed8be8564c.writeByteArray(this.buffer);
      }

      public FriendlyByteBuf getReadBuffer() {
         return new FriendlyByteBuf(Unpooled.wrappedBuffer(this.buffer));
      }

      private static int calculateChunkSize(LevelChunk arg0_ma57f2d011c6c2467) {
         int local1_1_ma57f2d011c6c2467 = 0;

         for (LevelChunkSection local5_3_ma57f2d011c6c2467 : arg0_ma57f2d011c6c2467.getSections()) {
            local1_1_ma57f2d011c6c2467 += local5_3_ma57f2d011c6c2467.getBiomes().getSerializedSize();
         }

         return local1_1_ma57f2d011c6c2467;
      }

      public ChunkBiomeData(FriendlyByteBuf arg0_m8258b05dbf9c5655) {
         this(arg0_m8258b05dbf9c5655.readChunkPos(), arg0_m8258b05dbf9c5655.readByteArray(2097152));
      }

      private ByteBuf getWriteBuffer() {
         ByteBuf local1_1_mb8ade83a14bf94ac = Unpooled.wrappedBuffer(this.buffer);
         local1_1_mb8ade83a14bf94ac.writerIndex(0);
         return local1_1_mb8ade83a14bf94ac;
      }

      public static void extractChunkData(FriendlyByteBuf arg0_m8f0b294b6959291b, LevelChunk arg1_m8f0b294b6959291b) {
         for (LevelChunkSection local5_2_m8f0b294b6959291b : arg1_m8f0b294b6959291b.getSections()) {
            local5_2_m8f0b294b6959291b.getBiomes().write(arg0_m8f0b294b6959291b);
         }
      }

      public ChunkBiomeData(LevelChunk arg0_m60f7795225d4a1be) {
         this(arg0_m60f7795225d4a1be.getPos(), new byte[calculateChunkSize(arg0_m60f7795225d4a1be)]);
         extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), arg0_m60f7795225d4a1be);
      }
   }
}
