package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.thread.TaskScheduler;
import net.minecraft.world.level.ChunkPos;

public class ThrottlingChunkTaskDispatcher extends ChunkTaskDispatcher {
   private final LongSet chunkPositionsInExecution = new LongOpenHashSet();
   private final int maxChunksInExecution;
   private final String executorSchedulerName;

   public ThrottlingChunkTaskDispatcher(TaskScheduler<Runnable> arg0_mffd325a27e0bb4df, Executor arg1_mffd325a27e0bb4df, int arg2_mffd325a27e0bb4df) {
      super(arg0_mffd325a27e0bb4df, arg1_mffd325a27e0bb4df);
      this.maxChunksInExecution = arg2_mffd325a27e0bb4df;
      this.executorSchedulerName = arg0_mffd325a27e0bb4df.name();
   }

   @Override
   protected void onRelease(long arg0_m46b4d8cb067255a1) {
      this.chunkPositionsInExecution.remove(arg0_m46b4d8cb067255a1);
   }

   @VisibleForTesting
   public String getDebugStatus() {
      return this.executorSchedulerName
         + "=["
         + this.chunkPositionsInExecution
            .longStream()
            .mapToObj(arg0_mb8d7e63a2540662d -> arg0_mb8d7e63a2540662d + ":" + new ChunkPos(arg0_mb8d7e63a2540662d))
            .collect(Collectors.joining(","))
         + "], s="
         + this.sleeping;
   }

   @Override
   protected void scheduleForExecution(ChunkTaskPriorityQueue.TasksForChunk arg0_mce06a70700630523) {
      this.chunkPositionsInExecution.add(arg0_mce06a70700630523.chunkPos());
      super.scheduleForExecution(arg0_mce06a70700630523);
   }

   @Nullable
   @Override
   protected ChunkTaskPriorityQueue.TasksForChunk popTasks() {
      return this.chunkPositionsInExecution.size() < this.maxChunksInExecution ? super.popTasks() : null;
   }
}
