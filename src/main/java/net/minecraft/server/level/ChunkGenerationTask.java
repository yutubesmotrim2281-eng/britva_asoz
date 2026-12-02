package net.minecraft.server.level;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.util.StaticCache2D;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkDependencies;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class ChunkGenerationTask {
   private final GeneratingChunkMap chunkMap;
   private final ChunkPos pos;
   @Nullable
   private ChunkStatus scheduledStatus = null;
   public final ChunkStatus targetStatus;
   private volatile boolean markedForCancellation;
   private final List<CompletableFuture<ChunkResult<ChunkAccess>>> scheduledLayer = new ArrayList<>();
   private final StaticCache2D<GenerationChunkHolder> cache;
   private boolean needsGeneration;

   private boolean canLoadWithoutGeneration() {
      if (this.targetStatus == ChunkStatus.EMPTY) {
         return true;
      }

      ChunkStatus local1_2_m507cf2309e7b9b3c = this.cache.get(this.pos.x, this.pos.z).getPersistedStatus();
      if (local1_2_m507cf2309e7b9b3c != null && !local1_2_m507cf2309e7b9b3c.isBefore(this.targetStatus)) {
         ChunkDependencies local2_3_m507cf2309e7b9b3c = ChunkPyramid.LOADING_PYRAMID.getStepTo(this.targetStatus).accumulatedDependencies();
         int local3_4_m507cf2309e7b9b3c = local2_3_m507cf2309e7b9b3c.getRadius();

         for (int local4_5_m507cf2309e7b9b3c = this.pos.x - local3_4_m507cf2309e7b9b3c;
            local4_5_m507cf2309e7b9b3c <= this.pos.x + local3_4_m507cf2309e7b9b3c;
            local4_5_m507cf2309e7b9b3c++
         ) {
            for (int local5_6_m507cf2309e7b9b3c = this.pos.z - local3_4_m507cf2309e7b9b3c;
               local5_6_m507cf2309e7b9b3c <= this.pos.z + local3_4_m507cf2309e7b9b3c;
               local5_6_m507cf2309e7b9b3c++
            ) {
               int local6_7_m507cf2309e7b9b3c = this.pos.getChessboardDistance(local4_5_m507cf2309e7b9b3c, local5_6_m507cf2309e7b9b3c);
               ChunkStatus local7_8_m507cf2309e7b9b3c = local2_3_m507cf2309e7b9b3c.get(local6_7_m507cf2309e7b9b3c);
               ChunkStatus local8_9_m507cf2309e7b9b3c = this.cache.get(local4_5_m507cf2309e7b9b3c, local5_6_m507cf2309e7b9b3c).getPersistedStatus();
               if (local8_9_m507cf2309e7b9b3c == null || local8_9_m507cf2309e7b9b3c.isBefore(local7_8_m507cf2309e7b9b3c)) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void markForCancellation() {
      this.markedForCancellation = true;
   }

   @Nullable
   private CompletableFuture<?> waitForScheduledLayer() {
      while (!this.scheduledLayer.isEmpty()) {
         CompletableFuture<ChunkResult<ChunkAccess>> local1_1_mdabf76face9f86c7 = this.scheduledLayer.getLast();
         ChunkResult<ChunkAccess> local2_2_mdabf76face9f86c7 = local1_1_mdabf76face9f86c7.getNow(null);
         if (local2_2_mdabf76face9f86c7 == null) {
            return local1_1_mdabf76face9f86c7;
         }

         this.scheduledLayer.removeLast();
         if (!local2_2_mdabf76face9f86c7.isSuccess()) {
            this.markForCancellation();
         }
      }

      return null;
   }

   private int getRadiusForLayer(ChunkStatus arg0_m1a2473661fbdb8a1, boolean arg1_m1a2473661fbdb8a1) {
      ChunkPyramid local3_3_m1a2473661fbdb8a1 = arg1_m1a2473661fbdb8a1 ? ChunkPyramid.GENERATION_PYRAMID : ChunkPyramid.LOADING_PYRAMID;
      return local3_3_m1a2473661fbdb8a1.getStepTo(this.targetStatus).getAccumulatedRadiusOf(arg0_m1a2473661fbdb8a1);
   }

   public static ChunkGenerationTask create(GeneratingChunkMap arg0_m39ca1c0c1bf1d3e9, ChunkStatus arg1_m39ca1c0c1bf1d3e9, ChunkPos arg2_m39ca1c0c1bf1d3e9) {
      int local3_1_m39ca1c0c1bf1d3e9 = ChunkPyramid.GENERATION_PYRAMID.getStepTo(arg1_m39ca1c0c1bf1d3e9).getAccumulatedRadiusOf(ChunkStatus.EMPTY);
      StaticCache2D<GenerationChunkHolder> local4_2_m39ca1c0c1bf1d3e9 = StaticCache2D.create(
         arg2_m39ca1c0c1bf1d3e9.x,
         arg2_m39ca1c0c1bf1d3e9.z,
         local3_1_m39ca1c0c1bf1d3e9,
         (arg1_m854b3f0fc1fb8b75, arg2_m854b3f0fc1fb8b75) -> arg0_m39ca1c0c1bf1d3e9.acquireGeneration(
            ChunkPos.asLong(arg1_m854b3f0fc1fb8b75, arg2_m854b3f0fc1fb8b75)
         )
      );
      return new ChunkGenerationTask(arg0_m39ca1c0c1bf1d3e9, arg1_m39ca1c0c1bf1d3e9, arg2_m39ca1c0c1bf1d3e9, local4_2_m39ca1c0c1bf1d3e9);
   }

   private void scheduleLayer(ChunkStatus arg0_mffe642e34c29d194, boolean arg1_mffe642e34c29d194) {
      try (Zone local3_1_mffe642e34c29d194 = Profiler.get().zone("scheduleLayer")) {
         local3_1_mffe642e34c29d194.addText(arg0_mffe642e34c29d194::getName);
         int local4_2_mffe642e34c29d194 = this.getRadiusForLayer(arg0_mffe642e34c29d194, arg1_mffe642e34c29d194);

         for (int local5_3_mffe642e34c29d194 = this.pos.x - local4_2_mffe642e34c29d194;
            local5_3_mffe642e34c29d194 <= this.pos.x + local4_2_mffe642e34c29d194;
            local5_3_mffe642e34c29d194++
         ) {
            for (int local6_4_mffe642e34c29d194 = this.pos.z - local4_2_mffe642e34c29d194;
               local6_4_mffe642e34c29d194 <= this.pos.z + local4_2_mffe642e34c29d194;
               local6_4_mffe642e34c29d194++
            ) {
               GenerationChunkHolder local7_5_mffe642e34c29d194 = this.cache.get(local5_3_mffe642e34c29d194, local6_4_mffe642e34c29d194);
               if (this.markedForCancellation || !this.scheduleChunkInLayer(arg0_mffe642e34c29d194, arg1_mffe642e34c29d194, local7_5_mffe642e34c29d194)) {
                  return;
               }
            }
         }
      }
   }

   private void scheduleNextLayer() {
      ChunkStatus local1_1_m4a4e730a9a6a3a6e;
      if (this.scheduledStatus == null) {
         local1_1_m4a4e730a9a6a3a6e = ChunkStatus.EMPTY;
      } else if (!this.needsGeneration && this.scheduledStatus == ChunkStatus.EMPTY && !this.canLoadWithoutGeneration()) {
         this.needsGeneration = true;
         local1_1_m4a4e730a9a6a3a6e = ChunkStatus.EMPTY;
      } else {
         local1_1_m4a4e730a9a6a3a6e = ChunkStatus.getStatusList().get(this.scheduledStatus.getIndex() + 1);
      }

      this.scheduleLayer(local1_1_m4a4e730a9a6a3a6e, this.needsGeneration);
      this.scheduledStatus = local1_1_m4a4e730a9a6a3a6e;
   }

   private boolean scheduleChunkInLayer(ChunkStatus arg0_m8c69574bc1fbf0da, boolean arg1_m8c69574bc1fbf0da, GenerationChunkHolder arg2_m8c69574bc1fbf0da) {
      ChunkStatus local4_1_m8c69574bc1fbf0da = arg2_m8c69574bc1fbf0da.getPersistedStatus();
      boolean local5_4_m8c69574bc1fbf0da = local4_1_m8c69574bc1fbf0da != null && arg0_m8c69574bc1fbf0da.isAfter(local4_1_m8c69574bc1fbf0da);
      ChunkPyramid local6_7_m8c69574bc1fbf0da = local5_4_m8c69574bc1fbf0da ? ChunkPyramid.GENERATION_PYRAMID : ChunkPyramid.LOADING_PYRAMID;
      if (local5_4_m8c69574bc1fbf0da && !arg1_m8c69574bc1fbf0da) {
         throw new IllegalStateException("Can't load chunk, but didn't expect to need to generate");
      }

      CompletableFuture<ChunkResult<ChunkAccess>> local7_9_m8c69574bc1fbf0da = arg2_m8c69574bc1fbf0da.applyStep(
         local6_7_m8c69574bc1fbf0da.getStepTo(arg0_m8c69574bc1fbf0da), this.chunkMap, this.cache
      );
      ChunkResult<ChunkAccess> local8_10_m8c69574bc1fbf0da = local7_9_m8c69574bc1fbf0da.getNow(null);
      if (local8_10_m8c69574bc1fbf0da == null) {
         this.scheduledLayer.add(local7_9_m8c69574bc1fbf0da);
         return true;
      }

      if (local8_10_m8c69574bc1fbf0da.isSuccess()) {
         return true;
      }

      this.markForCancellation();
      return false;
   }

   private ChunkGenerationTask(
      GeneratingChunkMap arg0_mbbb77521c5a38ebb,
      ChunkStatus arg1_mbbb77521c5a38ebb,
      ChunkPos arg2_mbbb77521c5a38ebb,
      StaticCache2D<GenerationChunkHolder> arg3_mbbb77521c5a38ebb
   ) {
      this.chunkMap = arg0_mbbb77521c5a38ebb;
      this.targetStatus = arg1_mbbb77521c5a38ebb;
      this.pos = arg2_mbbb77521c5a38ebb;
      this.cache = arg3_mbbb77521c5a38ebb;
   }

   @Nullable
   public CompletableFuture<?> runUntilWait() {
      while (true) {
         CompletableFuture<?> local1_1_ma5d188d55dfa06f0 = this.waitForScheduledLayer();
         if (local1_1_ma5d188d55dfa06f0 != null) {
            return local1_1_ma5d188d55dfa06f0;
         }

         if (this.markedForCancellation || this.scheduledStatus == this.targetStatus) {
            this.releaseClaim();
            return null;
         }

         this.scheduleNextLayer();
      }
   }

   public GenerationChunkHolder getCenter() {
      return this.cache.get(this.pos.x, this.pos.z);
   }

   private void releaseClaim() {
      GenerationChunkHolder local1_1_m951d890ff46f6092 = this.cache.get(this.pos.x, this.pos.z);
      local1_1_m951d890ff46f6092.removeTask(this);
      this.cache.forEach(this.chunkMap::releaseGeneration);
   }
}
