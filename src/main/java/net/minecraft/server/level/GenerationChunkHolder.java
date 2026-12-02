package net.minecraft.server.level;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.util.VisibleForDebug;

public abstract class GenerationChunkHolder {
   private static final List<ChunkStatus> CHUNK_STATUSES = ChunkStatus.getStatusList();
   private static final ChunkResult<ChunkAccess> NOT_DONE_YET = ChunkResult.error("Not done yet");
   public static final ChunkResult<ChunkAccess> UNLOADED_CHUNK = ChunkResult.error("Unloaded chunk");
   public static final CompletableFuture<ChunkResult<ChunkAccess>> UNLOADED_CHUNK_FUTURE = CompletableFuture.completedFuture(UNLOADED_CHUNK);
   protected final ChunkPos pos;
   @Nullable
   private volatile ChunkStatus highestAllowedStatus;
   private final AtomicReference<ChunkStatus> startedWork = new AtomicReference<>();
   private final AtomicReferenceArray<CompletableFuture<ChunkResult<ChunkAccess>>> futures = new AtomicReferenceArray<>(CHUNK_STATUSES.size());
   private final AtomicReference<ChunkGenerationTask> task = new AtomicReference<>();
   private final AtomicInteger generationRefCount = new AtomicInteger();
   private volatile CompletableFuture<Void> generationSaveSyncFuture = CompletableFuture.completedFuture(null);

   @Nullable
   public ChunkAccess getChunkIfPresent(ChunkStatus arg0_m688fc82afa5343e2) {
      return this.isStatusDisallowed(arg0_m688fc82afa5343e2) ? null : this.getChunkIfPresentUnchecked(arg0_m688fc82afa5343e2);
   }

   public void replaceProtoChunk(ImposterProtoChunk arg0_m9d5817e1a2c7fa11) {
      CompletableFuture<ChunkResult<ChunkAccess>> local2_1_m9d5817e1a2c7fa11 = CompletableFuture.completedFuture(ChunkResult.of(arg0_m9d5817e1a2c7fa11));

      for (int local3_2_m9d5817e1a2c7fa11 = 0; local3_2_m9d5817e1a2c7fa11 < this.futures.length() - 1; local3_2_m9d5817e1a2c7fa11++) {
         CompletableFuture<ChunkResult<ChunkAccess>> local4_3_m9d5817e1a2c7fa11 = this.futures.get(local3_2_m9d5817e1a2c7fa11);
         Objects.requireNonNull(local4_3_m9d5817e1a2c7fa11);
         ChunkAccess local5_4_m9d5817e1a2c7fa11 = local4_3_m9d5817e1a2c7fa11.getNow(NOT_DONE_YET).orElse(null);
         if (!(local5_4_m9d5817e1a2c7fa11 instanceof ProtoChunk)) {
            throw new IllegalStateException("Trying to replace a ProtoChunk, but found " + local5_4_m9d5817e1a2c7fa11);
         }

         if (!this.futures.compareAndSet(local3_2_m9d5817e1a2c7fa11, local4_3_m9d5817e1a2c7fa11, local2_1_m9d5817e1a2c7fa11)) {
            throw new IllegalStateException("Future changed by other thread while trying to replace it");
         }
      }
   }

   CompletableFuture<ChunkResult<ChunkAccess>> applyStep(
      ChunkStep arg0_md76cefe8a0604307, GeneratingChunkMap arg1_md76cefe8a0604307, StaticCache2D<GenerationChunkHolder> arg2_md76cefe8a0604307
   ) {
      if (this.isStatusDisallowed(arg0_md76cefe8a0604307.targetStatus())) {
         return UNLOADED_CHUNK_FUTURE;
      } else {
         return this.acquireStatusBump(arg0_md76cefe8a0604307.targetStatus())
            ? arg1_md76cefe8a0604307.applyStep(this, arg0_md76cefe8a0604307, arg2_md76cefe8a0604307)
               .handle((arg1_ma5df371f87e823bb, arg2_ma5df371f87e823bb) -> {
                  if (arg2_ma5df371f87e823bb != null) {
                     CrashReport local4_1_ma5df371f87e823bb = CrashReport.forThrowable(arg2_ma5df371f87e823bb, "Exception chunk generation/loading");
                     MinecraftServer.setFatalException(new ReportedException(local4_1_ma5df371f87e823bb));
                  } else {
                     this.completeFuture(arg0_md76cefe8a0604307.targetStatus(), arg1_ma5df371f87e823bb);
                  }

                  return ChunkResult.of(arg1_ma5df371f87e823bb);
               })
            : this.getOrCreateFuture(arg0_md76cefe8a0604307.targetStatus());
      }
   }

   void removeTask(ChunkGenerationTask arg0_mfcff86a4638911cb) {
      this.task.compareAndSet(arg0_mfcff86a4638911cb, null);
   }

   private boolean acquireStatusBump(ChunkStatus arg0_m1813e9d300038fb5) {
      ChunkStatus local2_3_m1813e9d300038fb5 = arg0_m1813e9d300038fb5 == ChunkStatus.EMPTY ? null : arg0_m1813e9d300038fb5.getParent();
      ChunkStatus local3_4_m1813e9d300038fb5 = this.startedWork.compareAndExchange(local2_3_m1813e9d300038fb5, arg0_m1813e9d300038fb5);
      if (local3_4_m1813e9d300038fb5 == local2_3_m1813e9d300038fb5) {
         return true;
      } else if (local3_4_m1813e9d300038fb5 != null && !arg0_m1813e9d300038fb5.isAfter(local3_4_m1813e9d300038fb5)) {
         return false;
      } else {
         throw new IllegalStateException(
            "Unexpected last startedWork status: " + local3_4_m1813e9d300038fb5 + " while trying to start: " + arg0_m1813e9d300038fb5
         );
      }
   }

   @Nullable
   private ChunkStatus findHighestStatusWithPendingFuture(@Nullable ChunkStatus arg0_me46726012e02310d) {
      if (arg0_me46726012e02310d == null) {
         return null;
      }

      ChunkStatus local2_2_me46726012e02310d = arg0_me46726012e02310d;

      for (ChunkStatus local3_3_me46726012e02310d = this.startedWork.get();
         local3_3_me46726012e02310d == null || local2_2_me46726012e02310d.isAfter(local3_3_me46726012e02310d);
         local2_2_me46726012e02310d = local2_2_me46726012e02310d.getParent()
      ) {
         if (this.futures.get(local2_2_me46726012e02310d.getIndex()) != null) {
            return local2_2_me46726012e02310d;
         }

         if (local2_2_me46726012e02310d == ChunkStatus.EMPTY) {
            break;
         }
      }

      return null;
   }

   @Nullable
   @net.minecraft.util.VisibleForDebug
   public ChunkStatus getLatestStatus() {
      for (int local1_1_m146aef427a58d112 = CHUNK_STATUSES.size() - 1; local1_1_m146aef427a58d112 >= 0; local1_1_m146aef427a58d112--) {
         ChunkStatus local2_2_m146aef427a58d112 = CHUNK_STATUSES.get(local1_1_m146aef427a58d112);
         ChunkAccess local3_3_m146aef427a58d112 = this.getChunkIfPresentUnchecked(local2_2_m146aef427a58d112);
         if (local3_3_m146aef427a58d112 != null) {
            return local2_2_m146aef427a58d112;
         }
      }

      return null;
   }

   public void increaseGenerationRefCount() {
      if (this.generationRefCount.getAndIncrement() == 0) {
         this.generationSaveSyncFuture = new CompletableFuture<>();
         this.addSaveDependency(this.generationSaveSyncFuture);
      }
   }

   @Nullable
   public ChunkStatus getPersistedStatus() {
      CompletableFuture<ChunkResult<ChunkAccess>> local1_1_mbd9705cd992a6105 = this.futures.get(ChunkStatus.EMPTY.getIndex());
      ChunkAccess local2_4_mbd9705cd992a6105 = local1_1_mbd9705cd992a6105 == null ? null : local1_1_mbd9705cd992a6105.getNow(NOT_DONE_YET).orElse(null);
      return local2_4_mbd9705cd992a6105 == null ? null : local2_4_mbd9705cd992a6105.getPersistedStatus();
   }

   private void failAndClearPendingFuturesBetween(@Nullable ChunkStatus arg0_m5a2e157acb3fc1f0, ChunkStatus arg1_m5a2e157acb3fc1f0) {
      int local3_3_m5a2e157acb3fc1f0 = arg0_m5a2e157acb3fc1f0 == null ? 0 : arg0_m5a2e157acb3fc1f0.getIndex() + 1;
      int local4_4_m5a2e157acb3fc1f0 = arg1_m5a2e157acb3fc1f0.getIndex();

      for (int local5_5_m5a2e157acb3fc1f0 = local3_3_m5a2e157acb3fc1f0; local5_5_m5a2e157acb3fc1f0 <= local4_4_m5a2e157acb3fc1f0; local5_5_m5a2e157acb3fc1f0++) {
         CompletableFuture<ChunkResult<ChunkAccess>> local6_6_m5a2e157acb3fc1f0 = this.futures.get(local5_5_m5a2e157acb3fc1f0);
         if (local6_6_m5a2e157acb3fc1f0 != null) {
            this.failAndClearPendingFuture(local5_5_m5a2e157acb3fc1f0, local6_6_m5a2e157acb3fc1f0);
         }
      }
   }

   protected void updateHighestAllowedStatus(ChunkMap arg0_m6bf655b73bdb1478) {
      ChunkStatus local2_1_m6bf655b73bdb1478 = this.highestAllowedStatus;
      ChunkStatus local3_2_m6bf655b73bdb1478 = ChunkLevel.generationStatus(this.getTicketLevel());
      this.highestAllowedStatus = local3_2_m6bf655b73bdb1478;
      boolean local4_6_m6bf655b73bdb1478 = local2_1_m6bf655b73bdb1478 != null
         && (local3_2_m6bf655b73bdb1478 == null || local3_2_m6bf655b73bdb1478.isBefore(local2_1_m6bf655b73bdb1478));
      if (local4_6_m6bf655b73bdb1478) {
         this.failAndClearPendingFuturesBetween(local3_2_m6bf655b73bdb1478, local2_1_m6bf655b73bdb1478);
         if (this.task.get() != null) {
            this.rescheduleChunkTask(arg0_m6bf655b73bdb1478, this.findHighestStatusWithPendingFuture(local3_2_m6bf655b73bdb1478));
         }
      }
   }

   public CompletableFuture<ChunkResult<ChunkAccess>> scheduleChunkGenerationTask(ChunkStatus arg0_m492df4fd739fcd0e, ChunkMap arg1_m492df4fd739fcd0e) {
      if (this.isStatusDisallowed(arg0_m492df4fd739fcd0e)) {
         return UNLOADED_CHUNK_FUTURE;
      }

      CompletableFuture<ChunkResult<ChunkAccess>> local3_2_m492df4fd739fcd0e = this.getOrCreateFuture(arg0_m492df4fd739fcd0e);
      if (local3_2_m492df4fd739fcd0e.isDone()) {
         return local3_2_m492df4fd739fcd0e;
      }

      ChunkGenerationTask local4_4_m492df4fd739fcd0e = this.task.get();
      if (local4_4_m492df4fd739fcd0e == null || arg0_m492df4fd739fcd0e.isAfter(local4_4_m492df4fd739fcd0e.targetStatus)) {
         this.rescheduleChunkTask(arg1_m492df4fd739fcd0e, arg0_m492df4fd739fcd0e);
      }

      return local3_2_m492df4fd739fcd0e;
   }

   public abstract int getTicketLevel();

   private boolean isStatusDisallowed(ChunkStatus arg0_mad8b65ba5d8f8289) {
      ChunkStatus local2_1_mad8b65ba5d8f8289 = this.highestAllowedStatus;
      return local2_1_mad8b65ba5d8f8289 == null || arg0_mad8b65ba5d8f8289.isAfter(local2_1_mad8b65ba5d8f8289);
   }

   public abstract int getQueueLevel();

   @net.minecraft.util.VisibleForDebug
   public List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> getAllFutures() {
      List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> local1_1_mbecbf68f1a078afe = new ArrayList<>();

      for (int local2_2_mbecbf68f1a078afe = 0; local2_2_mbecbf68f1a078afe < CHUNK_STATUSES.size(); local2_2_mbecbf68f1a078afe++) {
         local1_1_mbecbf68f1a078afe.add(Pair.of(CHUNK_STATUSES.get(local2_2_mbecbf68f1a078afe), this.futures.get(local2_2_mbecbf68f1a078afe)));
      }

      return local1_1_mbecbf68f1a078afe;
   }

   private void completeFuture(ChunkStatus arg0_m0f133d0ba1a449f9, ChunkAccess arg1_m0f133d0ba1a449f9) {
      ChunkResult<ChunkAccess> local3_1_m0f133d0ba1a449f9 = ChunkResult.of(arg1_m0f133d0ba1a449f9);
      int local4_2_m0f133d0ba1a449f9 = arg0_m0f133d0ba1a449f9.getIndex();

      while (true) {
         CompletableFuture<ChunkResult<ChunkAccess>> local5_3_m0f133d0ba1a449f9 = this.futures.get(local4_2_m0f133d0ba1a449f9);
         if (local5_3_m0f133d0ba1a449f9 == null) {
            if (this.futures.compareAndSet(local4_2_m0f133d0ba1a449f9, null, CompletableFuture.completedFuture(local3_1_m0f133d0ba1a449f9))) {
               return;
            }
         } else {
            if (local5_3_m0f133d0ba1a449f9.complete(local3_1_m0f133d0ba1a449f9)) {
               return;
            }

            if (local5_3_m0f133d0ba1a449f9.getNow(NOT_DONE_YET).isSuccess()) {
               throw new IllegalStateException("Trying to complete a future but found it to be completed successfully already");
            }

            Thread.yield();
         }
      }
   }

   public void decreaseGenerationRefCount() {
      CompletableFuture<Void> local1_1_m8e255d07aab3481b = this.generationSaveSyncFuture;
      int local2_2_m8e255d07aab3481b = this.generationRefCount.decrementAndGet();
      if (local2_2_m8e255d07aab3481b == 0) {
         local1_1_m8e255d07aab3481b.complete(null);
      }

      if (local2_2_m8e255d07aab3481b < 0) {
         throw new IllegalStateException("More releases than claims. Count: " + local2_2_m8e255d07aab3481b);
      }
   }

   @Nullable
   public ChunkAccess getLatestChunk() {
      ChunkStatus local1_1_m471c68ec4b6b578a = this.startedWork.get();
      if (local1_1_m471c68ec4b6b578a == null) {
         return null;
      }

      ChunkAccess local2_3_m471c68ec4b6b578a = this.getChunkIfPresentUnchecked(local1_1_m471c68ec4b6b578a);
      return local2_3_m471c68ec4b6b578a != null ? local2_3_m471c68ec4b6b578a : this.getChunkIfPresentUnchecked(local1_1_m471c68ec4b6b578a.getParent());
   }

   public FullChunkStatus getFullStatus() {
      return ChunkLevel.fullStatus(this.getTicketLevel());
   }

   public ChunkPos getPos() {
      return this.pos;
   }

   @Nullable
   public ChunkAccess getChunkIfPresentUnchecked(ChunkStatus arg0_mf455a794e4f8a923) {
      CompletableFuture<ChunkResult<ChunkAccess>> local2_1_mf455a794e4f8a923 = this.futures.get(arg0_mf455a794e4f8a923.getIndex());
      return local2_1_mf455a794e4f8a923 == null ? null : local2_1_mf455a794e4f8a923.getNow(NOT_DONE_YET).orElse(null);
   }

   private void failAndClearPendingFuture(int arg0_m5d12fbd12e7455c6, CompletableFuture<ChunkResult<ChunkAccess>> arg1_m5d12fbd12e7455c6) {
      if (arg1_m5d12fbd12e7455c6.complete(UNLOADED_CHUNK) && !this.futures.compareAndSet(arg0_m5d12fbd12e7455c6, arg1_m5d12fbd12e7455c6, null)) {
         throw new IllegalStateException("Nothing else should replace the future here");
      }
   }

   private void rescheduleChunkTask(ChunkMap arg0_m2a5b9a0b658a7647, @Nullable ChunkStatus arg1_m2a5b9a0b658a7647) {
      ChunkGenerationTask local3_1_m2a5b9a0b658a7647;
      if (arg1_m2a5b9a0b658a7647 != null) {
         local3_1_m2a5b9a0b658a7647 = arg0_m2a5b9a0b658a7647.scheduleGenerationTask(arg1_m2a5b9a0b658a7647, this.getPos());
      } else {
         local3_1_m2a5b9a0b658a7647 = null;
      }

      ChunkGenerationTask local4_4_m2a5b9a0b658a7647 = this.task.getAndSet(local3_1_m2a5b9a0b658a7647);
      if (local4_4_m2a5b9a0b658a7647 != null) {
         local4_4_m2a5b9a0b658a7647.markForCancellation();
      }
   }

   public GenerationChunkHolder(ChunkPos arg0_m23db7c3c86b0c1f2) {
      this.pos = arg0_m23db7c3c86b0c1f2;
      if (arg0_m23db7c3c86b0c1f2.getChessboardDistance(ChunkPos.ZERO) > ChunkPos.MAX_COORDINATE_VALUE) {
         throw new IllegalStateException("Trying to create chunk out of reasonable bounds: " + arg0_m23db7c3c86b0c1f2);
      }
   }

   protected abstract void addSaveDependency(CompletableFuture<?> var1);

   private CompletableFuture<ChunkResult<ChunkAccess>> getOrCreateFuture(ChunkStatus arg0_me3c11ddcf3f6d7f5) {
      if (this.isStatusDisallowed(arg0_me3c11ddcf3f6d7f5)) {
         return UNLOADED_CHUNK_FUTURE;
      }

      int local2_2_me3c11ddcf3f6d7f5 = arg0_me3c11ddcf3f6d7f5.getIndex();
      CompletableFuture<ChunkResult<ChunkAccess>> local3_3_me3c11ddcf3f6d7f5 = this.futures.get(local2_2_me3c11ddcf3f6d7f5);

      while (local3_3_me3c11ddcf3f6d7f5 == null) {
         CompletableFuture<ChunkResult<ChunkAccess>> local4_4_me3c11ddcf3f6d7f5 = new CompletableFuture<>();
         local3_3_me3c11ddcf3f6d7f5 = this.futures.compareAndExchange(local2_2_me3c11ddcf3f6d7f5, null, local4_4_me3c11ddcf3f6d7f5);
         if (local3_3_me3c11ddcf3f6d7f5 == null) {
            if (this.isStatusDisallowed(arg0_me3c11ddcf3f6d7f5)) {
               this.failAndClearPendingFuture(local2_2_me3c11ddcf3f6d7f5, local4_4_me3c11ddcf3f6d7f5);
               return UNLOADED_CHUNK_FUTURE;
            }

            return local4_4_me3c11ddcf3f6d7f5;
         }
      }

      return local3_3_me3c11ddcf3f6d7f5;
   }
}
