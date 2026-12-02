package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.util.Unit;
import net.minecraft.util.thread.PriorityConsecutiveExecutor;
import net.minecraft.util.thread.StrictQueue;
import net.minecraft.util.thread.TaskScheduler;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class ChunkTaskDispatcher implements ChunkHolder.LevelChangeListener, AutoCloseable {
   public static final int DISPATCHER_PRIORITY_COUNT = 4;
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ChunkTaskPriorityQueue queue;
   private final TaskScheduler<Runnable> executor;
   private final PriorityConsecutiveExecutor dispatcher;
   protected boolean sleeping;

   protected void pollTask() {
      this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(3, () -> {
         ChunkTaskPriorityQueue.TasksForChunk local1_1_mce6d18a2d50176a5 = this.popTasks();
         if (local1_1_mce6d18a2d50176a5 == null) {
            this.sleeping = true;
         } else {
            this.scheduleForExecution(local1_1_mce6d18a2d50176a5);
         }
      }));
   }

   @Override
   public void close() {
      this.executor.close();
   }

   public boolean hasWork() {
      return this.dispatcher.hasWork() || this.queue.hasWork();
   }

   public void submit(Runnable arg0_m3fd7b619abd827bc, long arg1_m3fd7b619abd827bc, IntSupplier arg2_m3fd7b619abd827bc) {
      this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(2, () -> {
         int local5_1_m3d6fda52aee89cfb = arg2_m3fd7b619abd827bc.getAsInt();
         this.queue.submit(arg0_m3fd7b619abd827bc, arg1_m3fd7b619abd827bc, local5_1_m3d6fda52aee89cfb);
         if (this.sleeping) {
            this.sleeping = false;
            this.pollTask();
         }
      }));
   }

   protected void onRelease(long arg0_mba9ac4670bfe92b3) {
   }

   public void release(long arg0_m81e2a8dd9c5fd2da, Runnable arg1_m81e2a8dd9c5fd2da, boolean arg2_m81e2a8dd9c5fd2da) {
      this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(1, () -> {
         this.queue.release(arg0_m81e2a8dd9c5fd2da, arg2_m81e2a8dd9c5fd2da);
         this.onRelease(arg0_m81e2a8dd9c5fd2da);
         if (this.sleeping) {
            this.sleeping = false;
            this.pollTask();
         }

         arg1_m81e2a8dd9c5fd2da.run();
      }));
   }

   @Nullable
   protected ChunkTaskPriorityQueue.TasksForChunk popTasks() {
      return this.queue.pop();
   }

   @Override
   public void onLevelChange(
      ChunkPos arg0_m2e14604ca600147d, IntSupplier arg1_m2e14604ca600147d, int arg2_m2e14604ca600147d, IntConsumer arg3_m2e14604ca600147d
   ) {
      this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(0, () -> {
         int local5_1_ma18ff95a757e0a73 = arg1_m2e14604ca600147d.getAsInt();
         this.queue.resortChunkTasks(local5_1_ma18ff95a757e0a73, arg0_m2e14604ca600147d, arg2_m2e14604ca600147d);
         arg3_m2e14604ca600147d.accept(arg2_m2e14604ca600147d);
      }));
   }

   protected void scheduleForExecution(ChunkTaskPriorityQueue.TasksForChunk arg0_m44fd3130eed13888) {
      CompletableFuture.allOf(
            arg0_m44fd3130eed13888.tasks().stream().map(arg0_me3c936bb4bf5aae2 -> this.executor.scheduleWithResult(arg1_m19eeb3b110f3105d -> {
               arg0_me3c936bb4bf5aae2.run();
               arg1_m19eeb3b110f3105d.complete(Unit.INSTANCE);
            })).toArray(CompletableFuture[]::new)
         )
         .thenAccept(arg0_mc727bed941861274 -> this.pollTask());
   }

   public ChunkTaskDispatcher(TaskScheduler<Runnable> arg0_mac0b696adb7a79df, Executor arg1_mac0b696adb7a79df) {
      this.queue = new ChunkTaskPriorityQueue(arg0_mac0b696adb7a79df.name() + "_queue");
      this.executor = arg0_mac0b696adb7a79df;
      this.dispatcher = new PriorityConsecutiveExecutor(4, arg1_mac0b696adb7a79df, "dispatcher");
      this.sleeping = true;
   }
}
