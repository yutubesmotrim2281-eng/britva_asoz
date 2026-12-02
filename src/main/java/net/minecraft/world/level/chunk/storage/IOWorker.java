package net.minecraft.world.level.chunk.storage;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.io.IOException;
import java.nio.file.Path;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.util.Unit;
import net.minecraft.util.thread.PriorityConsecutiveExecutor;
import net.minecraft.util.thread.StrictQueue;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class IOWorker implements AutoCloseable, ChunkScanAccess {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final AtomicBoolean shutdownRequested = new AtomicBoolean();
   private final PriorityConsecutiveExecutor consecutiveExecutor;
   private final RegionFileStorage storage;
   private final SequencedMap<ChunkPos, IOWorker.PendingStore> pendingWrites = new LinkedHashMap<>();
   private final Long2ObjectLinkedOpenHashMap<CompletableFuture<BitSet>> regionCacheForBlender = new Long2ObjectLinkedOpenHashMap<>();
   private static final int REGION_CACHE_SIZE = 1024;

   public CompletableFuture<Void> store(ChunkPos arg0_m07930bec4975b73e, @Nullable CompoundTag arg1_m07930bec4975b73e) {
      return this.store(arg0_m07930bec4975b73e, () -> arg1_m07930bec4975b73e);
   }

   public CompletableFuture<Void> synchronize(boolean arg0_m7ccdcdb6b0472f81) {
      CompletableFuture<Void> local2_1_m7ccdcdb6b0472f81 = this.<CompletableFuture<Void>>submitTask(
            () -> CompletableFuture.allOf(
               this.pendingWrites.values().stream().map(arg0_ma1ef43103661d057 -> arg0_ma1ef43103661d057.result).toArray(CompletableFuture[]::new)
            )
         )
         .thenCompose(Function.identity());
      return arg0_m7ccdcdb6b0472f81 ? local2_1_m7ccdcdb6b0472f81.thenCompose(arg0_m7154d8944c3c8c49 -> this.submitThrowingTask(() -> {
         try {
            this.storage.flush();
            return null;
         } catch (Exception local1_3_me400314898aac626) {
            LOGGER.warn("Failed to synchronize chunks", local1_3_me400314898aac626);
            throw local1_3_me400314898aac626;
         }
      })) : local2_1_m7ccdcdb6b0472f81.thenCompose(arg0_m179134bd2bdb529d -> this.submitTask(() -> null));
   }

   public CompletableFuture<Void> store(ChunkPos arg0_m4820b05efb2f3934, Supplier<CompoundTag> arg1_m4820b05efb2f3934) {
      return this.<CompletableFuture<Void>>submitTask(
            () -> {
               CompoundTag local3_1_m8312f654affe05bb = arg1_m4820b05efb2f3934.get();
               IOWorker.PendingStore local4_2_m8312f654affe05bb = this.pendingWrites
                  .computeIfAbsent(arg0_m4820b05efb2f3934, arg1_ma652c144ada5f3c1 -> new IOWorker.PendingStore(local3_1_m8312f654affe05bb));
               local4_2_m8312f654affe05bb.data = local3_1_m8312f654affe05bb;
               return local4_2_m8312f654affe05bb.result;
            }
         )
         .thenCompose(Function.identity());
   }

   private void runStore(ChunkPos arg0_m7612a4ae7b9cd534, IOWorker.PendingStore arg1_m7612a4ae7b9cd534) {
      try {
         this.storage.write(arg0_m7612a4ae7b9cd534, arg1_m7612a4ae7b9cd534.data);
         arg1_m7612a4ae7b9cd534.result.complete(null);
      } catch (Exception local3_3_m7612a4ae7b9cd534) {
         LOGGER.error("Failed to store chunk {}", arg0_m7612a4ae7b9cd534, local3_3_m7612a4ae7b9cd534);
         arg1_m7612a4ae7b9cd534.result.completeExceptionally(local3_3_m7612a4ae7b9cd534);
      }
   }

   protected IOWorker(RegionStorageInfo arg0_mf535f91322dfe30f, Path arg1_mf535f91322dfe30f, boolean arg2_mf535f91322dfe30f) {
      this.storage = new RegionFileStorage(arg0_mf535f91322dfe30f, arg1_mf535f91322dfe30f, arg2_mf535f91322dfe30f);
      this.consecutiveExecutor = new PriorityConsecutiveExecutor(IOWorker.Priority.values().length, Util.ioPool(), "IOWorker-" + arg0_mf535f91322dfe30f.type());
   }

   public boolean isOldChunkAround(ChunkPos arg0_m22201625689e650e, int arg1_m22201625689e650e) {
      ChunkPos local3_1_m22201625689e650e = new ChunkPos(arg0_m22201625689e650e.x - arg1_m22201625689e650e, arg0_m22201625689e650e.z - arg1_m22201625689e650e);
      ChunkPos local4_2_m22201625689e650e = new ChunkPos(arg0_m22201625689e650e.x + arg1_m22201625689e650e, arg0_m22201625689e650e.z + arg1_m22201625689e650e);

      for (int local5_3_m22201625689e650e = local3_1_m22201625689e650e.getRegionX();
         local5_3_m22201625689e650e <= local4_2_m22201625689e650e.getRegionX();
         local5_3_m22201625689e650e++
      ) {
         for (int local6_4_m22201625689e650e = local3_1_m22201625689e650e.getRegionZ();
            local6_4_m22201625689e650e <= local4_2_m22201625689e650e.getRegionZ();
            local6_4_m22201625689e650e++
         ) {
            BitSet local7_5_m22201625689e650e = this.getOrCreateOldDataForRegion(local5_3_m22201625689e650e, local6_4_m22201625689e650e).join();
            if (!local7_5_m22201625689e650e.isEmpty()) {
               ChunkPos local8_6_m22201625689e650e = ChunkPos.minFromRegion(local5_3_m22201625689e650e, local6_4_m22201625689e650e);
               int local9_7_m22201625689e650e = Math.max(local3_1_m22201625689e650e.x - local8_6_m22201625689e650e.x, 0);
               int local10_8_m22201625689e650e = Math.max(local3_1_m22201625689e650e.z - local8_6_m22201625689e650e.z, 0);
               int local11_9_m22201625689e650e = Math.min(local4_2_m22201625689e650e.x - local8_6_m22201625689e650e.x, 31);
               int local12_10_m22201625689e650e = Math.min(local4_2_m22201625689e650e.z - local8_6_m22201625689e650e.z, 31);

               for (int local13_11_m22201625689e650e = local9_7_m22201625689e650e;
                  local13_11_m22201625689e650e <= local11_9_m22201625689e650e;
                  local13_11_m22201625689e650e++
               ) {
                  for (int local14_12_m22201625689e650e = local10_8_m22201625689e650e;
                     local14_12_m22201625689e650e <= local12_10_m22201625689e650e;
                     local14_12_m22201625689e650e++
                  ) {
                     int local15_13_m22201625689e650e = local14_12_m22201625689e650e * 32 + local13_11_m22201625689e650e;
                     if (local7_5_m22201625689e650e.get(local15_13_m22201625689e650e)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private void storePendingChunk() {
      Entry<ChunkPos, IOWorker.PendingStore> local1_1_m84bc584d0f2334fa = this.pendingWrites.pollFirstEntry();
      if (local1_1_m84bc584d0f2334fa != null) {
         this.runStore(local1_1_m84bc584d0f2334fa.getKey(), local1_1_m84bc584d0f2334fa.getValue());
         this.tellStorePending();
      }
   }

   public CompletableFuture<Optional<CompoundTag>> loadAsync(ChunkPos arg0_m98ce2523b3d2a008) {
      return this.submitThrowingTask(() -> {
         IOWorker.PendingStore local2_1_mbae4d354d16e929e = this.pendingWrites.get(arg0_m98ce2523b3d2a008);
         if (local2_1_mbae4d354d16e929e != null) {
            return Optional.ofNullable(local2_1_mbae4d354d16e929e.copyData());
         }

         try {
            CompoundTag local3_3_mbae4d354d16e929e = this.storage.read(arg0_m98ce2523b3d2a008);
            return Optional.ofNullable(local3_3_mbae4d354d16e929e);
         } catch (Exception local3_6_mbae4d354d16e929e) {
            LOGGER.warn("Failed to read chunk {}", arg0_m98ce2523b3d2a008, local3_6_mbae4d354d16e929e);
            throw local3_6_mbae4d354d16e929e;
         }
      });
   }

   private void waitForShutdown() {
      this.consecutiveExecutor
         .scheduleWithResult(IOWorker.Priority.SHUTDOWN.ordinal(), arg0_mf532719154a90992 -> arg0_mf532719154a90992.complete(Unit.INSTANCE))
         .join();
   }

   @Override
   public void close() throws IOException {
      if (this.shutdownRequested.compareAndSet(false, true)) {
         this.waitForShutdown();
         this.consecutiveExecutor.close();

         try {
            this.storage.close();
         } catch (Exception local1_4_m3900a0754ea11f17) {
            LOGGER.error("Failed to close storage", local1_4_m3900a0754ea11f17);
         }
      }
   }

   private <T> CompletableFuture<T> submitThrowingTask(IOWorker.ThrowingSupplier<T> arg0_me3f478c2fcef1ff3) {
      return this.consecutiveExecutor.scheduleWithResult(IOWorker.Priority.FOREGROUND.ordinal(), arg1_ma171783d313f7340 -> {
         if (!this.shutdownRequested.get()) {
            try {
               arg1_ma171783d313f7340.complete(arg0_me3f478c2fcef1ff3.get());
            } catch (Exception local3_4_ma171783d313f7340) {
               arg1_ma171783d313f7340.completeExceptionally(local3_4_ma171783d313f7340);
            }
         }

         this.tellStorePending();
      });
   }

   @Override
   public CompletableFuture<Void> scanChunk(ChunkPos arg0_m83d22cf1890a7774, StreamTagVisitor arg1_m83d22cf1890a7774) {
      return this.submitThrowingTask(() -> {
         try {
            IOWorker.PendingStore local3_1_m77d2b9e450213634 = this.pendingWrites.get(arg0_m83d22cf1890a7774);
            if (local3_1_m77d2b9e450213634 != null) {
               if (local3_1_m77d2b9e450213634.data != null) {
                  local3_1_m77d2b9e450213634.data.acceptAsRoot(arg1_m83d22cf1890a7774);
               }
            } else {
               this.storage.scanChunk(arg0_m83d22cf1890a7774, arg1_m83d22cf1890a7774);
            }

            return null;
         } catch (Exception local3_6_m77d2b9e450213634) {
            LOGGER.warn("Failed to bulk scan chunk {}", arg0_m83d22cf1890a7774, local3_6_m77d2b9e450213634);
            throw local3_6_m77d2b9e450213634;
         }
      });
   }

   private CompletableFuture<BitSet> getOrCreateOldDataForRegion(int arg0_m455c446d534c1d1a, int arg1_m455c446d534c1d1a) {
      long local3_1_m455c446d534c1d1a = ChunkPos.asLong(arg0_m455c446d534c1d1a, arg1_m455c446d534c1d1a);
      synchronized (this.regionCacheForBlender) {
         CompletableFuture<BitSet> local6_3_m455c446d534c1d1a = this.regionCacheForBlender.getAndMoveToFirst(local3_1_m455c446d534c1d1a);
         if (local6_3_m455c446d534c1d1a == null) {
            local6_3_m455c446d534c1d1a = this.createOldDataForRegion(arg0_m455c446d534c1d1a, arg1_m455c446d534c1d1a);
            this.regionCacheForBlender.putAndMoveToFirst(local3_1_m455c446d534c1d1a, local6_3_m455c446d534c1d1a);
            if (this.regionCacheForBlender.size() > 1024) {
               this.regionCacheForBlender.removeLast();
            }
         }

         return local6_3_m455c446d534c1d1a;
      }
   }

   private CompletableFuture<BitSet> createOldDataForRegion(int arg0_mb607d933ade06f39, int arg1_mb607d933ade06f39) {
      return CompletableFuture.supplyAsync(
         () -> {
            ChunkPos local3_1_m46d8d5c5b2d44f8c = ChunkPos.minFromRegion(arg0_mb607d933ade06f39, arg1_mb607d933ade06f39);
            ChunkPos local4_2_m46d8d5c5b2d44f8c = ChunkPos.maxFromRegion(arg0_mb607d933ade06f39, arg1_mb607d933ade06f39);
            BitSet local5_3_m46d8d5c5b2d44f8c = new BitSet();
            ChunkPos.rangeClosed(local3_1_m46d8d5c5b2d44f8c, local4_2_m46d8d5c5b2d44f8c)
               .forEach(
                  arg1_m3c442c898c521479 -> {
                     CollectFields local3_1_m3c442c898c521479 = new CollectFields(
                        new FieldSelector(IntTag.TYPE, "DataVersion"), new FieldSelector(CompoundTag.TYPE, "blending_data")
                     );

                     try {
                        this.scanChunk(arg1_m3c442c898c521479, local3_1_m3c442c898c521479).join();
                     } catch (Exception local4_4_m3c442c898c521479) {
                        LOGGER.warn("Failed to scan chunk {}", arg1_m3c442c898c521479, local4_4_m3c442c898c521479);
                        return;
                     }

                     if (local3_1_m3c442c898c521479.getResult() instanceof CompoundTag local4_7_m3c442c898c521479
                        && this.isOldChunk(local4_7_m3c442c898c521479)) {
                        int local5_8_m3c442c898c521479 = arg1_m3c442c898c521479.getRegionLocalZ() * 32 + arg1_m3c442c898c521479.getRegionLocalX();
                        local5_3_m46d8d5c5b2d44f8c.set(local5_8_m3c442c898c521479);
                     }
                  }
               );
            return local5_3_m46d8d5c5b2d44f8c;
         },
         Util.backgroundExecutor()
      );
   }

   public RegionStorageInfo storageInfo() {
      return this.storage.info();
   }

   private void tellStorePending() {
      this.consecutiveExecutor.schedule(new StrictQueue.RunnableWithPriority(IOWorker.Priority.BACKGROUND.ordinal(), this::storePendingChunk));
   }

   private <T> CompletableFuture<T> submitTask(Supplier<T> arg0_mdc9b5f44db89c26b) {
      return this.consecutiveExecutor.scheduleWithResult(IOWorker.Priority.FOREGROUND.ordinal(), arg1_m92811caa56863b09 -> {
         if (!this.shutdownRequested.get()) {
            arg1_m92811caa56863b09.complete(arg0_mdc9b5f44db89c26b.get());
         }

         this.tellStorePending();
      });
   }

   private boolean isOldChunk(CompoundTag arg0_meed127cde95849cd) {
      return arg0_meed127cde95849cd.contains("DataVersion", 99) && arg0_meed127cde95849cd.getInt("DataVersion") >= 4185
         ? arg0_meed127cde95849cd.contains("blending_data", 10)
         : true;
   }

   static class PendingStore {
      @Nullable
      CompoundTag data;
      final CompletableFuture<Void> result = new CompletableFuture<>();

      @Nullable
      CompoundTag copyData() {
         CompoundTag var1 = this.data;
         return var1 == null ? null : var1.copy();
      }

      public PendingStore(@Nullable CompoundTag var1) {
         this.data = var1;
      }
   }

   enum Priority {
      FOREGROUND,
      BACKGROUND,
      SHUTDOWN;
   }

   @FunctionalInterface
   interface ThrowingSupplier<T> {
      @Nullable
      T get() throws Exception;
   }
}
