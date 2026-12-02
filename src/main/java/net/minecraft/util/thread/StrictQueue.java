package net.minecraft.util.thread;

import com.google.common.collect.Queues;
import java.util.Locale;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;

public interface StrictQueue<T extends Runnable> {
   boolean isEmpty();

   boolean push(T var1);

   @Nullable
   Runnable pop();

   int size();

   final class FixedPriorityQueue implements StrictQueue<StrictQueue.RunnableWithPriority> {
      private final Queue<Runnable>[] queues;
      private final AtomicInteger size = new AtomicInteger();

      @Nullable
      @Override
      public Runnable pop() {
         for (Queue<Runnable> local4_2_m607d31e866aee6cd : this.queues) {
            Runnable local5_3_m607d31e866aee6cd = local4_2_m607d31e866aee6cd.poll();
            if (local5_3_m607d31e866aee6cd != null) {
               this.size.decrementAndGet();
               return local5_3_m607d31e866aee6cd;
            }
         }

         return null;
      }

      public boolean push(StrictQueue.RunnableWithPriority arg0_m7c20d6d109222c50) {
         int local2_1_m7c20d6d109222c50 = arg0_m7c20d6d109222c50.priority;
         if (local2_1_m7c20d6d109222c50 < this.queues.length && local2_1_m7c20d6d109222c50 >= 0) {
            this.queues[local2_1_m7c20d6d109222c50].add(arg0_m7c20d6d109222c50);
            this.size.incrementAndGet();
            return true;
         } else {
            throw new IndexOutOfBoundsException(
               String.format(Locale.ROOT, "Priority %d not supported. Expected range [0-%d]", local2_1_m7c20d6d109222c50, this.queues.length - 1)
            );
         }
      }

      @Override
      public boolean isEmpty() {
         return this.size.get() == 0;
      }

      @Override
      public int size() {
         return this.size.get();
      }

      public FixedPriorityQueue(int arg0_mb6cf5a6b4ac84fd4) {
         this.queues = new Queue[arg0_mb6cf5a6b4ac84fd4];

         for (int local2_1_mb6cf5a6b4ac84fd4 = 0; local2_1_mb6cf5a6b4ac84fd4 < arg0_mb6cf5a6b4ac84fd4; local2_1_mb6cf5a6b4ac84fd4++) {
            this.queues[local2_1_mb6cf5a6b4ac84fd4] = Queues.newConcurrentLinkedQueue();
         }
      }
   }

   final class QueueStrictQueue implements StrictQueue<Runnable> {
      private final Queue<Runnable> queue;

      @Override
      public boolean isEmpty() {
         return this.queue.isEmpty();
      }

      public QueueStrictQueue(Queue<Runnable> var1) {
         this.queue = var1;
      }

      @Override
      public boolean push(Runnable var1) {
         return this.queue.add(var1);
      }

      @Override
      public int size() {
         return this.queue.size();
      }

      @Nullable
      @Override
      public Runnable pop() {
         return this.queue.poll();
      }
   }

   record RunnableWithPriority(int priority, Runnable task) implements Runnable {
      @Override
      public void run() {
         this.task.run();
      }
   }
}
