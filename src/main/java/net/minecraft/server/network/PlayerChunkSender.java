package net.minecraft.server.network;

import com.google.common.collect.Comparators;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchStartPacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;

public class PlayerChunkSender {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final float MIN_CHUNKS_PER_TICK = 0.01F;
   public static final float MAX_CHUNKS_PER_TICK = 64.0F;
   private static final float START_CHUNKS_PER_TICK = 9.0F;
   private static final int MAX_UNACKNOWLEDGED_BATCHES = 10;
   private final LongSet pendingChunks = new LongOpenHashSet();
   private final boolean memoryConnection;
   private float desiredChunksPerTick = 9.0F;
   private float batchQuota;
   private int unacknowledgedBatches;
   private int maxUnacknowledgedBatches = 1;

   public PlayerChunkSender(boolean arg0_mf4265718d2420079) {
      this.memoryConnection = arg0_mf4265718d2420079;
   }

   public void dropChunk(ServerPlayer arg0_mdc8414da3631dbe7, ChunkPos arg1_mdc8414da3631dbe7) {
      if (!this.pendingChunks.remove(arg1_mdc8414da3631dbe7.toLong()) && arg0_mdc8414da3631dbe7.isAlive()) {
         arg0_mdc8414da3631dbe7.connection.send(new ClientboundForgetLevelChunkPacket(arg1_mdc8414da3631dbe7));
      }
   }

   public void markChunkPendingToSend(LevelChunk arg0_m7726be1b5a3ead9a) {
      this.pendingChunks.add(arg0_m7726be1b5a3ead9a.getPos().toLong());
   }

   public void sendNextChunks(ServerPlayer arg0_m8dab0824305cec3e) {
      if (this.unacknowledgedBatches < this.maxUnacknowledgedBatches) {
         float local2_1_m8dab0824305cec3e = Math.max(1.0F, this.desiredChunksPerTick);
         this.batchQuota = Math.min(this.batchQuota + this.desiredChunksPerTick, local2_1_m8dab0824305cec3e);
         if (!(this.batchQuota < 1.0F) && !this.pendingChunks.isEmpty()) {
            ServerLevel local3_2_m8dab0824305cec3e = arg0_m8dab0824305cec3e.serverLevel();
            ChunkMap local4_3_m8dab0824305cec3e = local3_2_m8dab0824305cec3e.getChunkSource().chunkMap;
            List<LevelChunk> local5_4_m8dab0824305cec3e = this.collectChunksToSend(local4_3_m8dab0824305cec3e, arg0_m8dab0824305cec3e.chunkPosition());
            if (!local5_4_m8dab0824305cec3e.isEmpty()) {
               ServerGamePacketListenerImpl local6_5_m8dab0824305cec3e = arg0_m8dab0824305cec3e.connection;
               this.unacknowledgedBatches++;
               local6_5_m8dab0824305cec3e.send(ClientboundChunkBatchStartPacket.INSTANCE);

               for (LevelChunk local8_7_m8dab0824305cec3e : local5_4_m8dab0824305cec3e) {
                  sendChunk(local6_5_m8dab0824305cec3e, local3_2_m8dab0824305cec3e, local8_7_m8dab0824305cec3e);
               }

               local6_5_m8dab0824305cec3e.send(new ClientboundChunkBatchFinishedPacket(local5_4_m8dab0824305cec3e.size()));
               this.batchQuota = this.batchQuota - local5_4_m8dab0824305cec3e.size();
            }
         }
      }
   }

   public boolean isPending(long arg0_mfaeea7d24e643b51) {
      return this.pendingChunks.contains(arg0_mfaeea7d24e643b51);
   }

   private static void sendChunk(ServerGamePacketListenerImpl arg0_m0be550f1d6655901, ServerLevel arg1_m0be550f1d6655901, LevelChunk arg2_m0be550f1d6655901) {
      arg0_m0be550f1d6655901.send(new ClientboundLevelChunkWithLightPacket(arg2_m0be550f1d6655901, arg1_m0be550f1d6655901.getLightEngine(), null, null));
      ChunkPos local3_1_m0be550f1d6655901 = arg2_m0be550f1d6655901.getPos();
      DebugPackets.sendPoiPacketsForChunk(arg1_m0be550f1d6655901, local3_1_m0be550f1d6655901);
   }

   private List<LevelChunk> collectChunksToSend(ChunkMap arg0_m4957b6f549fa96e9, ChunkPos arg1_m4957b6f549fa96e9) {
      int local3_1_m4957b6f549fa96e9 = Mth.floor(this.batchQuota);
      List<LevelChunk> local4_2_m4957b6f549fa96e9;
      if (!this.memoryConnection && this.pendingChunks.size() > local3_1_m4957b6f549fa96e9) {
         local4_2_m4957b6f549fa96e9 = this.pendingChunks
            .stream()
            .collect(Comparators.least(local3_1_m4957b6f549fa96e9, Comparator.comparingInt(arg1_m4957b6f549fa96e9::distanceSquared)))
            .stream()
            .mapToLong(Long::longValue)
            .mapToObj(arg0_m4957b6f549fa96e9::getChunkToSend)
            .filter(Objects::nonNull)
            .toList();
      } else {
         local4_2_m4957b6f549fa96e9 = this.pendingChunks
            .longStream()
            .mapToObj(arg0_m4957b6f549fa96e9::getChunkToSend)
            .filter(Objects::nonNull)
            .sorted(Comparator.comparingInt(arg1_m334af03a09e0c461 -> arg1_m4957b6f549fa96e9.distanceSquared(arg1_m334af03a09e0c461.getPos())))
            .toList();
      }

      for (LevelChunk local6_6_m4957b6f549fa96e9 : local4_2_m4957b6f549fa96e9) {
         this.pendingChunks.remove(local6_6_m4957b6f549fa96e9.getPos().toLong());
      }

      return local4_2_m4957b6f549fa96e9;
   }

   public void onChunkBatchReceivedByClient(float arg0_m5520d2275da6f0fb) {
      this.unacknowledgedBatches--;
      this.desiredChunksPerTick = Double.isNaN(arg0_m5520d2275da6f0fb) ? 0.01F : Mth.clamp(arg0_m5520d2275da6f0fb, 0.01F, 64.0F);
      if (this.unacknowledgedBatches == 0) {
         this.batchQuota = 1.0F;
      }

      this.maxUnacknowledgedBatches = 10;
   }
}
