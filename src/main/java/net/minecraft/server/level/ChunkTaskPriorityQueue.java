package net.minecraft.server.level;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.world.level.ChunkPos;

public class ChunkTaskPriorityQueue {
   public static final int PRIORITY_LEVEL_COUNT = ChunkLevel.MAX_LEVEL + 2;
   private final List<Long2ObjectLinkedOpenHashMap<List<Runnable>>> queuesPerPriority = IntStream.range(0, PRIORITY_LEVEL_COUNT)
      .mapToObj(arg0_ma2f94cc115c0f8a2 -> new Long2ObjectLinkedOpenHashMap<List<Runnable>>())
      .toList();
   private volatile int topPriorityQueueIndex = PRIORITY_LEVEL_COUNT;
   private final String name;

   @Override
   public String toString() {
      return this.name + " " + this.topPriorityQueueIndex + "...";
   }

   @Nullable
   public ChunkTaskPriorityQueue.TasksForChunk pop() {
      if (!this.hasWork()) {
         return null;
      }

      int local1_2_m6a3716e80ad6c4dd = this.topPriorityQueueIndex;
      Long2ObjectLinkedOpenHashMap<List<Runnable>> local2_3_m6a3716e80ad6c4dd = this.queuesPerPriority.get(local1_2_m6a3716e80ad6c4dd);
      long local3_4_m6a3716e80ad6c4dd = local2_3_m6a3716e80ad6c4dd.firstLongKey();
      List<Runnable> local5_5_m6a3716e80ad6c4dd = local2_3_m6a3716e80ad6c4dd.removeFirst();

      while (this.hasWork() && this.queuesPerPriority.get(this.topPriorityQueueIndex).isEmpty()) {
         this.topPriorityQueueIndex++;
      }

      return new ChunkTaskPriorityQueue.TasksForChunk(local3_4_m6a3716e80ad6c4dd, local5_5_m6a3716e80ad6c4dd);
   }

   protected void resortChunkTasks(int arg0_m8bdef78334f04241, ChunkPos arg1_m8bdef78334f04241, int arg2_m8bdef78334f04241) {
      if (arg0_m8bdef78334f04241 < PRIORITY_LEVEL_COUNT) {
         Long2ObjectLinkedOpenHashMap<List<Runnable>> local4_1_m8bdef78334f04241 = this.queuesPerPriority.get(arg0_m8bdef78334f04241);
         List<Runnable> local5_2_m8bdef78334f04241 = local4_1_m8bdef78334f04241.remove(arg1_m8bdef78334f04241.toLong());
         if (arg0_m8bdef78334f04241 == this.topPriorityQueueIndex) {
            while (this.hasWork() && this.queuesPerPriority.get(this.topPriorityQueueIndex).isEmpty()) {
               this.topPriorityQueueIndex++;
            }
         }

         if (local5_2_m8bdef78334f04241 != null && !local5_2_m8bdef78334f04241.isEmpty()) {
            this.queuesPerPriority
               .get(arg2_m8bdef78334f04241)
               .computeIfAbsent(arg1_m8bdef78334f04241.toLong(), arg0_m58e095af92175847 -> Lists.newArrayList())
               .addAll(local5_2_m8bdef78334f04241);
            this.topPriorityQueueIndex = Math.min(this.topPriorityQueueIndex, arg2_m8bdef78334f04241);
         }
      }
   }

   protected void submit(Runnable arg0_m708f4e066f9e9869, long arg1_m708f4e066f9e9869, int arg2_m708f4e066f9e9869) {
      this.queuesPerPriority
         .get(arg2_m708f4e066f9e9869)
         .computeIfAbsent(arg1_m708f4e066f9e9869, arg0_m7c84fd4b27159e4f -> Lists.newArrayList())
         .add(arg0_m708f4e066f9e9869);
      this.topPriorityQueueIndex = Math.min(this.topPriorityQueueIndex, arg2_m708f4e066f9e9869);
   }

   public boolean hasWork() {
      return this.topPriorityQueueIndex < PRIORITY_LEVEL_COUNT;
   }

   protected void release(long arg0_m0985a6d2b01c6e6b, boolean arg1_m0985a6d2b01c6e6b) {
      for (Long2ObjectLinkedOpenHashMap<List<Runnable>> local5_2_m0985a6d2b01c6e6b : this.queuesPerPriority) {
         List<Runnable> local6_3_m0985a6d2b01c6e6b = local5_2_m0985a6d2b01c6e6b.get(arg0_m0985a6d2b01c6e6b);
         if (local6_3_m0985a6d2b01c6e6b != null) {
            if (arg1_m0985a6d2b01c6e6b) {
               local6_3_m0985a6d2b01c6e6b.clear();
            }

            if (local6_3_m0985a6d2b01c6e6b.isEmpty()) {
               local5_2_m0985a6d2b01c6e6b.remove(arg0_m0985a6d2b01c6e6b);
            }
         }
      }

      while (this.hasWork() && this.queuesPerPriority.get(this.topPriorityQueueIndex).isEmpty()) {
         this.topPriorityQueueIndex++;
      }
   }

   public ChunkTaskPriorityQueue(String arg0_mdbfc2f2386d47aec) {
      this.name = arg0_mdbfc2f2386d47aec;
   }

   public record TasksForChunk(long chunkPos, List<Runnable> tasks) {
   }
}
