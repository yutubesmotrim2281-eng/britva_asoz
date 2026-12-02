package net.minecraft.server.level;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;

public class ThreadedLevelLightEngine extends LevelLightEngine implements AutoCloseable {
   public static final int DEFAULT_BATCH_SIZE = 1000;
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ConsecutiveExecutor consecutiveExecutor;
   private final ObjectList<Pair<ThreadedLevelLightEngine.TaskType, Runnable>> lightTasks = new ObjectArrayList<>();
   private final ChunkMap chunkMap;
   private final ChunkTaskDispatcher taskDispatcher;
   private final int taskPerBatch = 1000;
   private final AtomicBoolean scheduled = new AtomicBoolean();

   @Override
   public void checkBlock(BlockPos arg0_me06ebdb62dfdd0fe) {
      BlockPos local2_1_me06ebdb62dfdd0fe = arg0_me06ebdb62dfdd0fe.immutable();
      this.addTask(
         SectionPos.blockToSectionCoord(arg0_me06ebdb62dfdd0fe.getX()),
         SectionPos.blockToSectionCoord(arg0_me06ebdb62dfdd0fe.getZ()),
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(() -> super.checkBlock(local2_1_me06ebdb62dfdd0fe), () -> "checkBlock " + local2_1_me06ebdb62dfdd0fe)
      );
   }

   public CompletableFuture<ChunkAccess> lightChunk(ChunkAccess arg0_m0d4344ddbab90827, boolean arg1_m0d4344ddbab90827) {
      ChunkPos local3_1_m0d4344ddbab90827 = arg0_m0d4344ddbab90827.getPos();
      arg0_m0d4344ddbab90827.setLightCorrect(false);
      this.addTask(local3_1_m0d4344ddbab90827.x, local3_1_m0d4344ddbab90827.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
         if (!arg1_m0d4344ddbab90827) {
            super.propagateLightSources(local3_1_m0d4344ddbab90827);
         }
      }, () -> "lightChunk " + local3_1_m0d4344ddbab90827 + " " + arg1_m0d4344ddbab90827));
      return CompletableFuture.supplyAsync(
         () -> {
            arg0_m0d4344ddbab90827.setLightCorrect(true);
            return arg0_m0d4344ddbab90827;
         },
         arg1_m7f5c4e28ce62d208 -> this.addTask(
            local3_1_m0d4344ddbab90827.x, local3_1_m0d4344ddbab90827.z, ThreadedLevelLightEngine.TaskType.POST_UPDATE, arg1_m7f5c4e28ce62d208
         )
      );
   }

   @Override
   public void queueSectionData(LightLayer arg0_mc54588b1e70be349, SectionPos arg1_mc54588b1e70be349, @Nullable DataLayer arg2_mc54588b1e70be349) {
      this.addTask(
         arg1_mc54588b1e70be349.x(),
         arg1_mc54588b1e70be349.z(),
         () -> 0,
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(
            () -> super.queueSectionData(arg0_mc54588b1e70be349, arg1_mc54588b1e70be349, arg2_mc54588b1e70be349), () -> "queueData " + arg1_mc54588b1e70be349
         )
      );
   }

   public ThreadedLevelLightEngine(
      LightChunkGetter arg0_meb0586b5f7b2d1be,
      ChunkMap arg1_meb0586b5f7b2d1be,
      boolean arg2_meb0586b5f7b2d1be,
      ConsecutiveExecutor arg3_meb0586b5f7b2d1be,
      ChunkTaskDispatcher arg4_meb0586b5f7b2d1be
   ) {
      super(arg0_meb0586b5f7b2d1be, true, arg2_meb0586b5f7b2d1be);
      this.chunkMap = arg1_meb0586b5f7b2d1be;
      this.taskDispatcher = arg4_meb0586b5f7b2d1be;
      this.consecutiveExecutor = arg3_meb0586b5f7b2d1be;
   }

   public void tryScheduleUpdate() {
      if ((!this.lightTasks.isEmpty() || super.hasLightWork()) && this.scheduled.compareAndSet(false, true)) {
         this.consecutiveExecutor.schedule(() -> {
            this.runUpdate();
            this.scheduled.set(false);
         });
      }
   }

   public CompletableFuture<?> waitForPendingTasks(int arg0_mb23e3c6d84eb1fcb, int arg1_mb23e3c6d84eb1fcb) {
      return CompletableFuture.runAsync(
         () -> {},
         arg2_m406c81847d762f33 -> this.addTask(
            arg0_mb23e3c6d84eb1fcb, arg1_mb23e3c6d84eb1fcb, ThreadedLevelLightEngine.TaskType.POST_UPDATE, arg2_m406c81847d762f33
         )
      );
   }

   @Override
   public void setLightEnabled(ChunkPos arg0_m98ba7ae2332a0b01, boolean arg1_m98ba7ae2332a0b01) {
      this.addTask(
         arg0_m98ba7ae2332a0b01.x,
         arg0_m98ba7ae2332a0b01.z,
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(
            () -> super.setLightEnabled(arg0_m98ba7ae2332a0b01, arg1_m98ba7ae2332a0b01),
            () -> "enableLight " + arg0_m98ba7ae2332a0b01 + " " + arg1_m98ba7ae2332a0b01
         )
      );
   }

   @Override
   public void updateSectionStatus(SectionPos arg0_mf211d52c422214b8, boolean arg1_mf211d52c422214b8) {
      this.addTask(
         arg0_mf211d52c422214b8.x(),
         arg0_mf211d52c422214b8.z(),
         () -> 0,
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(
            () -> super.updateSectionStatus(arg0_mf211d52c422214b8, arg1_mf211d52c422214b8),
            () -> "updateSectionStatus " + arg0_mf211d52c422214b8 + " " + arg1_mf211d52c422214b8
         )
      );
   }

   @Override
   public int runLightUpdates() {
      throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Ran automatically on a different thread!"));
   }

   @Override
   public void retainData(ChunkPos arg0_m2c695ea91d683298, boolean arg1_m2c695ea91d683298) {
      this.addTask(
         arg0_m2c695ea91d683298.x,
         arg0_m2c695ea91d683298.z,
         () -> 0,
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(() -> super.retainData(arg0_m2c695ea91d683298, arg1_m2c695ea91d683298), () -> "retainData " + arg0_m2c695ea91d683298)
      );
   }

   private void addTask(
      int arg0_m6aec7322455f3f20,
      int arg1_m6aec7322455f3f20,
      IntSupplier arg2_m6aec7322455f3f20,
      ThreadedLevelLightEngine.TaskType arg3_m6aec7322455f3f20,
      Runnable arg4_m6aec7322455f3f20
   ) {
      this.taskDispatcher.submit(() -> {
         this.lightTasks.add(Pair.of(arg3_m6aec7322455f3f20, arg4_m6aec7322455f3f20));
         if (this.lightTasks.size() >= 1000) {
            this.runUpdate();
         }
      }, ChunkPos.asLong(arg0_m6aec7322455f3f20, arg1_m6aec7322455f3f20), arg2_m6aec7322455f3f20);
   }

   @Override
   public void propagateLightSources(ChunkPos arg0_m1e7f6be434c7ccf9) {
      this.addTask(
         arg0_m1e7f6be434c7ccf9.x,
         arg0_m1e7f6be434c7ccf9.z,
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(() -> super.propagateLightSources(arg0_m1e7f6be434c7ccf9), () -> "propagateLight " + arg0_m1e7f6be434c7ccf9)
      );
   }

   public CompletableFuture<ChunkAccess> initializeLight(ChunkAccess arg0_m94dd725e6272e901, boolean arg1_m94dd725e6272e901) {
      ChunkPos local3_1_m94dd725e6272e901 = arg0_m94dd725e6272e901.getPos();
      this.addTask(local3_1_m94dd725e6272e901.x, local3_1_m94dd725e6272e901.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, Util.name(() -> {
         LevelChunkSection[] local3_1_mf1f5fb7efe0555cd = arg0_m94dd725e6272e901.getSections();

         for (int local4_2_mf1f5fb7efe0555cd = 0; local4_2_mf1f5fb7efe0555cd < arg0_m94dd725e6272e901.getSectionsCount(); local4_2_mf1f5fb7efe0555cd++) {
            LevelChunkSection local5_3_mf1f5fb7efe0555cd = local3_1_mf1f5fb7efe0555cd[local4_2_mf1f5fb7efe0555cd];
            if (!local5_3_mf1f5fb7efe0555cd.hasOnlyAir()) {
               int local6_4_mf1f5fb7efe0555cd = this.levelHeightAccessor.getSectionYFromSectionIndex(local4_2_mf1f5fb7efe0555cd);
               super.updateSectionStatus(SectionPos.of(local3_1_m94dd725e6272e901, local6_4_mf1f5fb7efe0555cd), false);
            }
         }
      }, () -> "initializeLight: " + local3_1_m94dd725e6272e901));
      return CompletableFuture.supplyAsync(
         () -> {
            super.setLightEnabled(local3_1_m94dd725e6272e901, arg1_m94dd725e6272e901);
            super.retainData(local3_1_m94dd725e6272e901, false);
            return arg0_m94dd725e6272e901;
         },
         arg1_mdb21c3833844e074 -> this.addTask(
            local3_1_m94dd725e6272e901.x, local3_1_m94dd725e6272e901.z, ThreadedLevelLightEngine.TaskType.POST_UPDATE, arg1_mdb21c3833844e074
         )
      );
   }

   private void runUpdate() {
      int local1_1_m1ea255b5fe3c5984 = Math.min(this.lightTasks.size(), 1000);
      ObjectListIterator<Pair<ThreadedLevelLightEngine.TaskType, Runnable>> local2_2_m1ea255b5fe3c5984 = this.lightTasks.iterator();

      int local3_3_m1ea255b5fe3c5984;
      for (local3_3_m1ea255b5fe3c5984 = 0;
         local2_2_m1ea255b5fe3c5984.hasNext() && local3_3_m1ea255b5fe3c5984 < local1_1_m1ea255b5fe3c5984;
         local3_3_m1ea255b5fe3c5984++
      ) {
         Pair<ThreadedLevelLightEngine.TaskType, Runnable> local4_4_m1ea255b5fe3c5984 = local2_2_m1ea255b5fe3c5984.next();
         if (local4_4_m1ea255b5fe3c5984.getFirst() == ThreadedLevelLightEngine.TaskType.PRE_UPDATE) {
            local4_4_m1ea255b5fe3c5984.getSecond().run();
         }
      }

      local2_2_m1ea255b5fe3c5984.back(local3_3_m1ea255b5fe3c5984);
      super.runLightUpdates();

      for (int local4_7_m1ea255b5fe3c5984 = 0;
         local2_2_m1ea255b5fe3c5984.hasNext() && local4_7_m1ea255b5fe3c5984 < local1_1_m1ea255b5fe3c5984;
         local4_7_m1ea255b5fe3c5984++
      ) {
         Pair<ThreadedLevelLightEngine.TaskType, Runnable> local5_8_m1ea255b5fe3c5984 = local2_2_m1ea255b5fe3c5984.next();
         if (local5_8_m1ea255b5fe3c5984.getFirst() == ThreadedLevelLightEngine.TaskType.POST_UPDATE) {
            local5_8_m1ea255b5fe3c5984.getSecond().run();
         }

         local2_2_m1ea255b5fe3c5984.remove();
      }
   }

   @Override
   public void close() {
   }

   protected void updateChunkStatus(ChunkPos arg0_mf39cfac2debe1862) {
      this.addTask(
         arg0_mf39cfac2debe1862.x,
         arg0_mf39cfac2debe1862.z,
         () -> 0,
         ThreadedLevelLightEngine.TaskType.PRE_UPDATE,
         Util.name(
            () -> {
               super.retainData(arg0_mf39cfac2debe1862, false);
               super.setLightEnabled(arg0_mf39cfac2debe1862, false);

               for (int local2_1_m04a4330b79d7e65a = this.getMinLightSection();
                  local2_1_m04a4330b79d7e65a < this.getMaxLightSection();
                  local2_1_m04a4330b79d7e65a++
               ) {
                  super.queueSectionData(LightLayer.BLOCK, SectionPos.of(arg0_mf39cfac2debe1862, local2_1_m04a4330b79d7e65a), null);
                  super.queueSectionData(LightLayer.SKY, SectionPos.of(arg0_mf39cfac2debe1862, local2_1_m04a4330b79d7e65a), null);
               }

               for (int local2_3_m04a4330b79d7e65a = this.levelHeightAccessor.getMinSectionY();
                  local2_3_m04a4330b79d7e65a <= this.levelHeightAccessor.getMaxSectionY();
                  local2_3_m04a4330b79d7e65a++
               ) {
                  super.updateSectionStatus(SectionPos.of(arg0_mf39cfac2debe1862, local2_3_m04a4330b79d7e65a), true);
               }
            },
            () -> "updateChunkStatus " + arg0_mf39cfac2debe1862 + " true"
         )
      );
   }

   private void addTask(
      int arg0_mee45629ff77c529f, int arg1_mee45629ff77c529f, ThreadedLevelLightEngine.TaskType arg2_mee45629ff77c529f, Runnable arg3_mee45629ff77c529f
   ) {
      this.addTask(
         arg0_mee45629ff77c529f,
         arg1_mee45629ff77c529f,
         this.chunkMap.getChunkQueueLevel(ChunkPos.asLong(arg0_mee45629ff77c529f, arg1_mee45629ff77c529f)),
         arg2_mee45629ff77c529f,
         arg3_mee45629ff77c529f
      );
   }

   enum TaskType {
      PRE_UPDATE,
      POST_UPDATE;
   }
}
